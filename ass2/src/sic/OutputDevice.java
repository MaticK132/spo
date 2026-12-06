package sic;

import java.io.IOException;
import java.io.OutputStream;

public class OutputDevice extends Device {
    private final OutputStream out;

    public OutputDevice(OutputStream out) {
        this.out = out;
    }

    @Override
    public void write(byte value) {
        try {
            out.write(value);
            out.flush();                     // da se znak takoj pokaže
        } catch (IOException e) {
            System.err.println("Napaka pri pisanju: " + e.getMessage());
        }
    }
}
