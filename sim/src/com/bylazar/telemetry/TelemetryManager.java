package com.bylazar.telemetry;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;
import java.util.List;

/**
 * Simulator stand-in for the Panels TelemetryManager.
 * There is no Panels web dashboard in the simulator. Like the real update(telemetry),
 * this copies the Panels lines onto the Driver Station telemetry.
 */
public class TelemetryManager {

    private final List<String> captions = new ArrayList<>();
    private final List<Object> values = new ArrayList<>();

    public void addData(String caption, Object value) {
        captions.add(caption);
        values.add(value);
    }

    public void addLine(String line) {
        addData(line, "");
    }

    public void debug(Object... lines) {
        for (Object line : lines) {
            addLine(String.valueOf(line));
        }
    }

    public void update(Telemetry telemetry) {
        if (telemetry != null) {
            for (int i = 0; i < captions.size(); i++) {
                telemetry.addData(captions.get(i), values.get(i));
            }
            telemetry.update();
        }
        captions.clear();
        values.clear();
    }

    public void update() {
        update(null);
    }
}
