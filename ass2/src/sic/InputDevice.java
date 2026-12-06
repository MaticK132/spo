package sic;

import java.io.IOException;
import java.io.InputStream;

public class InputDevice extends Device {
    private final InputStream in;

    public InputDevice(InputStream in) {
        this.in = in;
    }

    @Override 
    public byte read() {
        try {
            int c = in.read();
            return c == -1 ? 0 : (byte) c;   // konec vhoda → 0
        } catch (IOException e) {
            System.err.println("Napaka pri branju: " + e.getMessage());
            return 0;
        }
    }
}
