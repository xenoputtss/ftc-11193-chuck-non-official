# Simulator

Runs our real TeamCode OpModes on a computer, without the robot, in
[virtual_robot](https://github.com/Beta8397/virtual_robot). You get a top view of the
BIOBUZZ field, the INIT / START / STOP button, the Driver Station telemetry, and a
virtual gamepad.

![RedOpMode running in the simulator](../doc/media/sim/RedOpMode-running.png)

## Run it

```
sim/run.sh                  # open the simulator window
sim/run.sh screenshots      # save pictures of the UI to doc/media/sim/
```

You need `git`, `curl` and Java 17 or newer (the repo pins Java 21). It works on Linux and
macOS (on Windows, use WSL). The first run downloads virtual_robot and JavaFX into `sim/build/`
(this folder is not committed).

In the window:

1. Pick an OpMode (for example `RedOpMode`).
2. Left-click the field to place the robot, right-click to turn it.
3. Press INIT, then START. Use the virtual gamepad at the bottom, or plug in a real gamepad.

## What is real and what is pretend

Real (our code runs unchanged): all TeleOps and autos in `TeamCode`, the drive code,
Pedro Pathing and Ivy commands, the catapult and intake state, the IMU and the Pinpoint.

Pretend (the simulator has no such hardware):

- **Limelight**: it never sees an AprilTag or a game piece. Auto-aim does nothing, and the
  `*_DETECT` autos wait for a tag that never comes.
- **Panels**: there is no Panels web page. Like on the robot, `panelsTelemetry.update(telemetry)`
  also shows the Panels lines on the Driver Station telemetry.
- **Blinkin lights**: the bar at the back of the robot shows the pattern's color.
- The orange or blue catapult arm and the green or red intake roller show when those motors are on.

The stock Pedro tuners (`pedro/procedures`, `pedro/Tuning.java`) are not in the simulator.

## Files

- `run.sh`: downloads, builds and runs everything.
- `src/virtual_robot/robots/classes/ChuckBot.java` and `src/virtual_robot/robots/fxml/chuck_bot.fxml`:
  our robot, with the same hardware names as the Driver Hub configuration.
- `src/com/...`: pretend versions of the Limelight, Blinkin and Panels classes.
- `src/virtual_robot/config/Config.java`: virtual_robot's settings, set to start with our robot.
- `src/virtual_robot/screenshot/ScreenshotRunner.java`: presses INIT and START and saves the pictures.

If you add a new device to the robot, add it with the same name in `ChuckBot.createHardwareMap()`.
