package virtual_robot.robots.classes;

import com.qualcomm.hardware.bosch.BNO055IMUImpl;
import com.qualcomm.hardware.bosch.BNO055IMUNew;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriverInternal;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevBlinkinLedDriver;
import com.qualcomm.robotcore.hardware.DcMotorExDynImpl;
import com.qualcomm.robotcore.hardware.DcMotorExImpl;
import com.qualcomm.robotcore.hardware.ServoImpl;
import com.qualcomm.robotcore.hardware.configuration.MotorType;
import javafx.fxml.FXML;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import virtual_robot.controller.BotConfig;

/**
 * Team 11193 robot for the virtual_robot simulator.
 *
 * The hardware names match the Driver Hub configuration used by TeamCode
 * (ArcadeDriveSys, Catipult, Intake, VisionSys, LightSys and pedro/Constants).
 * The base class also needs its own drive motor names, so each drive motor is
 * registered under both names.
 */
@BotConfig(name = "Chuck (11193)", filename = "chuck_bot")
public class ChuckBot extends DynamicMecanumBase {

    private DcMotorExImpl leftArm, rightArm, intake;
    private RevBlinkinLedDriver blinkin;

    @FXML private Rectangle lightBar;
    @FXML private Rectangle catapultArm;
    @FXML private Rectangle intakeRoller;

    private volatile Color lightColor = Color.BLACK;
    private volatile double catapultPower = 0;
    private volatile double intakePower = 0;

    public ChuckBot() {
        super();
    }

    public void initialize() {
        super.initialize();
        hardwareMap.setActive(true);
        leftArm = (DcMotorExImpl) hardwareMap.dcMotor.get("left_arm");
        rightArm = (DcMotorExImpl) hardwareMap.dcMotor.get("right_arm");
        intake = (DcMotorExImpl) hardwareMap.dcMotor.get("intake");
        blinkin = hardwareMap.get(RevBlinkinLedDriver.class, "blinken");
        hardwareMap.setActive(false);
    }

    protected void createHardwareMap() {
        hardwareMap = new com.qualcomm.robotcore.hardware.HardwareMap();

        // On the real robot only the front left motor turns the other way from the rest
        // (see pedro/Constants). A reversed motor type reproduces that here.
        DcMotorExDynImpl backLeft = new DcMotorExDynImpl(MotorType.Gobilda192, motorController0, 0);
        DcMotorExDynImpl frontLeft = new DcMotorExDynImpl(MotorType.NeverestOrbital20, motorController0, 1);
        DcMotorExDynImpl frontRight = new DcMotorExDynImpl(MotorType.NeverestOrbital20, motorController0, 2);
        DcMotorExDynImpl backRight = new DcMotorExDynImpl(MotorType.NeverestOrbital20, motorController0, 3);

        hardwareMap.put("back_left_motor", backLeft);
        hardwareMap.put("front_left_motor", frontLeft);
        hardwareMap.put("front_right_motor", frontRight);
        hardwareMap.put("back_right_motor", backRight);
        hardwareMap.put("RL_drive_motor", backLeft);
        hardwareMap.put("FL_drive_motor", frontLeft);
        hardwareMap.put("FR_drive_motor", frontRight);
        hardwareMap.put("RR_drive_motor", backRight);

        String[] distNames = new String[]{"front_distance", "left_distance", "back_distance", "right_distance"};
        for (String name : distNames) hardwareMap.put(name, controller.new DistanceSensorImpl());
        hardwareMap.put("color_sensor", controller.new ColorSensorImpl());
        hardwareMap.put("imu", new BNO055IMUImpl(this, 10));
        hardwareMap.put("imu", new BNO055IMUNew(this, 10));
        hardwareMap.put("pinpoint", new GoBildaPinpointDriverInternal());

        hardwareMap.put("left_arm", new DcMotorExImpl(MotorType.Gobilda192, motorController1, 0));
        hardwareMap.put("right_arm", new DcMotorExImpl(MotorType.Gobilda192, motorController1, 1));
        hardwareMap.put("intake", new DcMotorExImpl(MotorType.Gobilda192, motorController1, 2));

        hardwareMap.put("left_flower", new ServoImpl());
        hardwareMap.put("right_flower", new ServoImpl());
        hardwareMap.put("leftLimelightServo", new ServoImpl());
        hardwareMap.put("rightLimelightServo", new ServoImpl());

        hardwareMap.put("limelight", new Limelight3A());
        hardwareMap.put("blinken", new RevBlinkinLedDriver());
    }

    public synchronized void updateStateAndSensors(double millis) {
        super.updateStateAndSensors(millis);
        leftArm.update(millis);
        rightArm.update(millis);
        intake.update(millis);
        catapultPower = leftArm.getPower();
        intakePower = intake.getPower();
        lightColor = colorForPattern(blinkin.getPattern());
    }

    public synchronized void updateDisplay() {
        super.updateDisplay();
        lightBar.setFill(lightColor);
        if (catapultPower > 0.05) {
            catapultArm.setFill(Color.ORANGERED);
        } else if (catapultPower < -0.05) {
            catapultArm.setFill(Color.DODGERBLUE);
        } else {
            catapultArm.setFill(Color.SILVER);
        }
        if (intakePower > 0.05) {
            intakeRoller.setFill(Color.LIMEGREEN);
        } else if (intakePower < -0.05) {
            intakeRoller.setFill(Color.RED);
        } else {
            intakeRoller.setFill(Color.DIMGRAY);
        }
    }

    public void powerDownAndReset() {
        super.powerDownAndReset();
        leftArm.stopAndReset();
        rightArm.stopAndReset();
        intake.stopAndReset();
        blinkin.setPattern(RevBlinkinLedDriver.BlinkinPattern.BLACK);
    }

    // Turns a Blinkin pattern name like STROBE_GOLD or HOT_PINK into a solid color.
    private static Color colorForPattern(RevBlinkinLedDriver.BlinkinPattern pattern) {
        String name = pattern.name();
        if (name.contains("FOREST")) return Color.FORESTGREEN;
        if (name.startsWith("CP2")) return Color.MEDIUMPURPLE;
        if (name.startsWith("CP1")) return Color.ORANGE;
        String[] prefixes = {"STROBE_", "BREATH_", "HEARTBEAT_", "SHOT_", "LIGHT_CHASE_", "LARSON_SCANNER_"};
        for (String prefix : prefixes) {
            if (name.startsWith(prefix)) name = name.substring(prefix.length());
        }
        try {
            return Color.web(name.replace("_", "").toLowerCase());
        } catch (IllegalArgumentException e) {
            return Color.DIMGRAY;
        }
    }
}
