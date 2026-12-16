package com.qualcomm.hardware.limelightvision;

import com.qualcomm.robotcore.hardware.HardwareDevice;

/**
 * Simulator stand-in for the Limelight 3A camera.
 * The simulator has no camera, so it never sees an AprilTag or a game piece.
 */
public class Limelight3A implements HardwareDevice {

    private boolean running = false;
    private int pipeline = 0;

    public void start() { running = true; }

    public void pause() { running = false; }

    public void stop() { running = false; }

    public boolean isRunning() { return running; }

    public boolean isConnected() { return true; }

    public void setPollRateHz(int rateHz) {}

    public boolean pipelineSwitch(int index) {
        pipeline = index;
        return true;
    }

    public LLResult getLatestResult() {
        return new LLResult(pipeline);
    }
}
