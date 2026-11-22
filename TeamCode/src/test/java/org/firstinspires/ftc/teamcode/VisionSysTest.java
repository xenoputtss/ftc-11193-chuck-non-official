package org.firstinspires.ftc.teamcode;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.subsystems.VisionSys;
import org.junit.Test;

import java.util.Collections;

public class VisionSysTest {

    // Bug: auto-aim stops turning when the tag is 5 degrees off center (on purpose),
    // but the "on target" check wants the tag within 2 degrees of center.
    @Test
    public void whenAutoAimIsDoneTheTagIsOnTarget() {
        // Fake camera that sees tag 36 at 5 degrees.
        LLResultTypes.FiducialResult tag = mock(LLResultTypes.FiducialResult.class);
        when(tag.getFiducialId()).thenReturn(36);
        when(tag.getTargetXDegrees()).thenReturn(5.0);

        LLResult result = mock(LLResult.class);
        when(result.isValid()).thenReturn(true);
        when(result.getFiducialResults()).thenReturn(Collections.singletonList(tag));

        Limelight3A limelight = mock(Limelight3A.class);
        when(limelight.getLatestResult()).thenReturn(result);

        HardwareMap hardwareMap = mock(HardwareMap.class);
        when(hardwareMap.get(Limelight3A.class, "limelight")).thenReturn(limelight);
        when(hardwareMap.get(Servo.class, "leftLimelightServo")).thenReturn(mock(Servo.class));
        when(hardwareMap.get(Servo.class, "rightLimelightServo")).thenReturn(mock(Servo.class));

        VisionSys visionSys = new VisionSys();
        visionSys.init(hardwareMap);
        visionSys.periodic();

        // Auto-aim says "stop turning"...
        assertEquals(0.0, visionSys.getTagAimRotation(36), 0.001);
        // ...so the robot should also say it is on target.
        assertTrue(visionSys.isTagOnTarget(36));
    }
}
