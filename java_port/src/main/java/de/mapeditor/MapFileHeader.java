package de.mapeditor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Header-Portierung aus map_load() (BlitzBasic), little-endian. */
public record MapFileHeader(
        int version,
        int checksum,
        boolean crypted,
        boolean proVersion,
        int subversion,
        String passwordHash,
        int totalBlocks,
        int layerBlocks,
        int imageBlocks,
        int geoBlocks,
        int tileBlocks,
        int animBlocks,
        int baseBlocks,
        int dataBlocks,
        int metaBlocks,
        int varBlocks,
        int reservedSize) {

    public static MapFileHeader read(LeDataInput in) throws IOException {
        if (in.readU8() != 'U' || in.readU8() != 'M' || in.readU8() != 'F') {
            throw new IOException("Ungültiger UMF-Header (Magic fehlt)");
        }

        int version = in.readU8();
        int checksum = in.readI32();
        boolean crypted = (version & 128) != 0;
        boolean proVersion = (version & 64) != 0;
        int subversion = version & 63;

        String passwordHash = new String(in.readBytes(20), StandardCharsets.ISO_8859_1);

        int totalBlocks = in.readU16();
        int layerBlocks = in.readU16();
        int imageBlocks = in.readU16();
        int geoBlocks = in.readU16();
        int tileBlocks = in.readU16();
        int animBlocks = in.readU16();
        int baseBlocks = in.readU16();
        int dataBlocks = in.readU16();
        int metaBlocks = in.readU16();

        int varBlocks = 0;
        int reservedSize = 18;
        if (subversion >= 3) {
            varBlocks = in.readU16();
            reservedSize = 16;
        }

        in.skipFully(reservedSize);
        return new MapFileHeader(version, checksum, crypted, proVersion, subversion, passwordHash,
                totalBlocks, layerBlocks, imageBlocks, geoBlocks, tileBlocks, animBlocks,
                baseBlocks, dataBlocks, metaBlocks, varBlocks, reservedSize);
    }
}
