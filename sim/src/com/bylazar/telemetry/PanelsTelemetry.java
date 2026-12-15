package com.bylazar.telemetry;

/**
 * Simulator stand-in for Panels. On the robot, PanelsTelemetry is a Kotlin object,
 * so Java code reaches it through PanelsTelemetry.INSTANCE.
 */
public class PanelsTelemetry {

    public static final PanelsTelemetry INSTANCE = new PanelsTelemetry();

    private final TelemetryManager telemetry = new TelemetryManager();

    public TelemetryManager getTelemetry() {
        return telemetry;
    }
}
