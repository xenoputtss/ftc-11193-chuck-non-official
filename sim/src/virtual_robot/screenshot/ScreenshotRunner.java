package virtual_robot.screenshot;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.WritableImage;
import javafx.stage.Window;
import virtual_robot.controller.VirtualRobotApplication;

import javax.imageio.ImageIO;
import java.io.File;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

/**
 * Opens the simulator, then for each OpMode named on the command line presses
 * INIT and START like a driver would, and saves a picture of the window after each step.
 *
 * Usage: ScreenshotRunner <output folder> <OpMode class name>...
 */
public class ScreenshotRunner {

    public static void main(String[] args) throws Exception {
        File outDir = new File(args[0]);
        outDir.mkdirs();

        Thread app = new Thread(() -> Application.launch(VirtualRobotApplication.class));
        app.setDaemon(true);
        app.start();

        Scene scene = waitForScene();
        Thread.sleep(1000);
        save(scene, new File(outDir, "simulator.png"));

        for (int i = 1; i < args.length; i++) {
            String opModeName = args[i];
            if (!selectOpMode(scene, opModeName)) {
                System.out.println("No OpMode named " + opModeName);
                continue;
            }
            Thread.sleep(500);

            pressDriverButton(scene); // INIT
            Thread.sleep(1500);
            save(scene, new File(outDir, opModeName + "-init.png"));

            pressDriverButton(scene); // START
            Thread.sleep(3000);
            save(scene, new File(outDir, opModeName + "-running.png"));

            if (onFx(() -> ((Button) scene.lookup("#driverButton")).getText()).equals("STOP")) {
                pressDriverButton(scene); // STOP
            }
            Thread.sleep(1500);
        }

        Platform.exit();
        System.exit(0);
    }

    private static Scene waitForScene() throws Exception {
        for (int tries = 0; tries < 300; tries++) {
            Thread.sleep(100);
            Scene scene;
            try {
                scene = onFx(() -> {
                    for (Window window : Window.getWindows()) {
                        if (window.isShowing() && window.getScene() != null) return window.getScene();
                    }
                    return null;
                });
            } catch (IllegalStateException toolkitNotStartedYet) {
                continue;
            }
            if (scene != null) return scene;
        }
        throw new IllegalStateException("Simulator window did not open");
    }

    @SuppressWarnings("unchecked")
    private static boolean selectOpMode(Scene scene, String name) throws Exception {
        return onFx(() -> {
            ComboBox<Class<?>> opModes = (ComboBox<Class<?>>) scene.lookup("#cbxOpModes");
            for (Class<?> opMode : opModes.getItems()) {
                if (opMode.getSimpleName().equals(name)) {
                    opModes.setValue(opMode);
                    return true;
                }
            }
            return false;
        });
    }

    private static void pressDriverButton(Scene scene) throws Exception {
        onFx(() -> {
            ((Button) scene.lookup("#driverButton")).fire();
            return null;
        });
    }

    private static void save(Scene scene, File file) throws Exception {
        WritableImage image = onFx(() -> scene.snapshot(null));
        ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
        System.out.println("Saved " + file.getPath());
    }

    private static <T> T onFx(Callable<T> work) throws Exception {
        FutureTask<T> task = new FutureTask<>(work);
        if (Platform.isFxApplicationThread()) {
            task.run();
        } else {
            Platform.runLater(task);
        }
        return task.get();
    }
}
