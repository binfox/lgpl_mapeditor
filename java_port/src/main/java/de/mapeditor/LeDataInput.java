package de.mapeditor;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

/** Little-endian Reader für das UMF-Format aus BlitzBasic. */
public final class LeDataInput {
    private final InputStream in;

    public LeDataInput(InputStream in) {
        this.in = in;
    }

    public int readU8() throws IOException {
        int b = in.read();
        if (b < 0) {
            throw new EOFException();
        }
        return b;
    }

    public int readU16() throws IOException {
        int b0 = readU8();
        int b1 = readU8();
        return b0 | (b1 << 8);
    }

    public int readI32() throws IOException {
        int b0 = readU8();
        int b1 = readU8();
        int b2 = readU8();
        int b3 = readU8();
        return b0 | (b1 << 8) | (b2 << 16) | (b3 << 24);
    }

    public byte[] readBytes(int length) throws IOException {
        byte[] data = new byte[length];
        int read = 0;
        while (read < length) {
            int r = in.read(data, read, length - read);
            if (r < 0) {
                throw new EOFException();
            }
            read += r;
        }
        return data;
    }

    public void skipFully(int length) throws IOException {
        int remaining = length;
        while (remaining > 0) {
            long skipped = in.skip(remaining);
            if (skipped <= 0) {
                if (in.read() < 0) {
                    throw new EOFException();
                }
                skipped = 1;
            }
            remaining -= (int) skipped;
        }
    }
}
