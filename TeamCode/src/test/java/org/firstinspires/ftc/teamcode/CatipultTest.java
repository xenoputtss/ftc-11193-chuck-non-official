package org.firstinspires.ftc.teamcode;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.subsystems.Catipult;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class CatipultTest {

    // Bug: holding the shoot button restarts the shot timer every loop,
    // so the arm keeps pushing forward and never pulls back.
    @Test
    public void holdingShootButtonStillPullsTheArmBack() throws InterruptedException {
        // Fake motors, so no robot is needed.
        DcMotor leftArm = mock(DcMotor.class);
        DcMotor rightArm = mock(DcMotor.class);
        HardwareMap hardwareMap = mock(HardwareMap.class);
        when(hardwareMap.get(DcMotor.class, "left_arm")).thenReturn(leftArm);
        when(hardwareMap.get(DcMotor.class, "right_arm")).thenReturn(rightArm);

        Catipult catipult = new Catipult();
        catipult.init(hardwareMap);

        // The driver holds the shoot button for 0.7 seconds.
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < 700) {
            catipult.shootCatipult();
            catipult.periodic();
            Thread.sleep(10);
        }

        // After 0.5 seconds the arm should be pulling back (-1.0).
        ArgumentCaptor<Double> power = ArgumentCaptor.forClass(Double.class);
        verify(leftArm, atLeastOnce()).setPower(power.capture());
        assertEquals(-1.0, power.getValue(), 0.001);
    }
}
