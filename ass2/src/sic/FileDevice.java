package sic;

import java.io.IOException;
import java.io.RandomAccessFile;

public class FileDevice extends Device {
    private final String fileName;
    private RandomAccessFile file;           // odpre se šele ob prvi uporabi

    public FileDevice(String fileName) {
        this.fileName = fileName;
    }

    private RandomAccessFile file() throws IOException {
        if (file == null) {
            file = new RandomAccessFile(fileName, "rw");
        }
        return file;
    }

    @Override
    public byte read() {
        try {
            int c = file().read();
            return c == -1 ? 0 : (byte) c;   // konec datoteke → 0
        } catch (IOException e) {
            System.err.println("Napaka pri branju " + fileName + ": " + e.getMessage());
            return 0;
        }
    }

    @Override
    public void write(byte value) {
        try {
            file().write(value);
        } catch (IOException e) {
            System.err.println("Napaka pri pisanju " + fileName + ": " + e.getMessage());
        }
    }
}