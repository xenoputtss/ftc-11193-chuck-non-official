package com.qualcomm.hardware.limelightvision;

import java.util.ArrayList;
import java.util.List;

/**
 * Simulator stand-in for a Limelight result. It is always "no target".
 */
public class LLResult {

    private final int pipelineIndex;

    LLResult(int pipelineIndex) {
        this.pipelineIndex = pipelineIndex;
    }

    public boolean isValid() { return false; }

    public int getPipelineIndex() { return pipelineIndex; }

    public double getTx() { return 0.0; }

    public double getTy() { return 0.0; }

    public double getTa() { return 0.0; }

    public List<LLResultTypes.FiducialResult> getFiducialResults() { return new ArrayList<>(); }

    public List<LLResultTypes.DetectorResult> getDetectorResults() { return new ArrayList<>(); }
}
