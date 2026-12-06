package sic;

import java.io.IOException;
import java.io.Reader;

public class Utils {
    // prebere točno len znakov
    public static String readString(Reader r, int len) throws IOException {
        char[] buf = new char[len];
        for (int i = 0; i < len; i++) {
            int c = r.read();
            if (c == -1) {
                throw new IOException("Nepričakovan konec datoteke");
            }
            buf[i] = (char) c;
        }
        return new String(buf);
    }

    // bajt = 2 šestnajstiški števki
    public static int readByte(Reader r) throws IOException {
        return Integer.parseInt(readString(r, 2), 16);
    }

    // beseda = 6 šestnajstiških števk
    public static int readWord(Reader r) throws IOException {
        return Integer.parseInt(readString(r, 6), 16);
    }

    // preskoči vse do konca vrstice (deluje tudi za \r\n)
    public static void skipLine(Reader r) throws IOException {
        int c;
        do {
            c = r.read();
        } while (c != '\n' && c != -1);
    }
}