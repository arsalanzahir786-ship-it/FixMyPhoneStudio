package contracts;

import devices.Device;

public interface Diagnosable {
    // Interface variable (always public static final)
    String DEFAULT_FAULT = "General problem (needs checking)";

    void diagnose(Device d, String fault);
}
