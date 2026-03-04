package de.mapeditor;

import de.mapeditor.model.MapDocument;
import de.mapeditor.model.MapLayer;
import de.mapeditor.model.Tileset;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Liest UMF-Dateien und dekodiert die wichtigsten Blöcke für die grafische Darstellung:
 * Hintergrund, Tilesets, Layer_map und Basisdaten.
 */
public final class UmfMapReader {
    public MapDocument read(Path file) throws IOException {
        byte[] all = Files.readAllBytes(file);
        LeDataInput root = new LeDataInput(new ByteArrayInputStream(all));
        MapFileHeader header = MapFileHeader.read(root);

        int[] blockSizes = new int[header.totalBlocks()];
        int[] blockOffsets = new int[header.totalBlocks()];

        int offset = 64 + header.totalBlocks() * 4;
        for (int i = 0; i < header.totalBlocks(); i++) {
            blockSizes[i] = root.readI32();
            blockOffsets[i] = offset;
            offset += blockSizes[i];
        }

        MapDocument doc = new MapDocument();
        MapLayer pendingLayer = null;

        for (int i = 0; i < header.totalBlocks(); i++) {
            LeDataInput in = new LeDataInput(new ByteArrayInputStream(all, blockOffsets[i], blockSizes[i]));
            int code = in.readU8();
            switch (code) {
                case 0 -> {
                    in.readU8(); // visible
                    in.skipFully(12); // image file
                    in.skipFully(2); // para
                    in.skipFully(16); // pos+size
                    int fillMode = in.readU8();
                    int r = in.readU8();
                    int g = in.readU8();
                    int b = in.readU8();
                    if (fillMode == 1) {
                        doc.setBackgroundColor(new Color(r, g, b));
                    }
                }
                case 1 -> {
                    boolean visible = in.readU8() == 1;
                    String name = readFixedAscii(in.readBytes(12));
                    int parallaxX = in.readU8();
                    int parallaxY = in.readU8();
                    int posX = in.readI32();
                    int posY = in.readI32();
                    int width = in.readI32();
                    int height = in.readI32();
                    int tilesetIndex = in.readU16() - 1;
                    boolean masked = in.readU8() == 1;
                    pendingLayer = new MapLayer(visible, name, parallaxX, parallaxY, posX, posY, width, height,
                            tilesetIndex, masked, new int[width * height]);
                    doc.layers().add(pendingLayer);
                }
                case 100 -> {
                    int r = in.readU8();
                    int g = in.readU8();
                    int b = in.readU8();
                    int tileWidth = in.readU16();
                    int tileHeight = in.readU16();
                    int yOffset = in.readU16();
                    int animCount = in.readU16();
                    int frameCount = in.readU16();
                    String imageFile = readFixedAscii(in.readBytes(12));
                    doc.tilesets().add(new Tileset(r, g, b, tileWidth, tileHeight, yOffset, animCount, frameCount, imageFile));
                }
                case 102 -> {
                    int depth = in.readU8();
                    int dataLength = in.readI32();
                    in.skipFully(2);
                    byte[] raw = in.readBytes(dataLength);
                    if (pendingLayer != null) {
                        int[] tiles = decodeTileData(raw, depth, pendingLayer.width() * pendingLayer.height());
                        doc.layers().set(doc.layers().size() - 1,
                                new MapLayer(pendingLayer.visible(), pendingLayer.name(), pendingLayer.parallaxX(),
                                        pendingLayer.parallaxY(), pendingLayer.posX(), pendingLayer.posY(),
                                        pendingLayer.width(), pendingLayer.height(), pendingLayer.tilesetIndex(),
                                        pendingLayer.masked(), tiles));
                        pendingLayer = doc.layers().get(doc.layers().size() - 1);
                    }
                }
                default -> {
                    // andere Blocktypen fürs erste ignorieren
                }
            }
        }

        return doc;
    }

    private static String readFixedAscii(byte[] bytes) {
        return new String(bytes, StandardCharsets.ISO_8859_1).replace("\0", "").trim();
    }

    private static int[] decodeTileData(byte[] raw, int bitDepth, int expectedCount) {
        int[] out = new int[expectedCount];
        if (bitDepth == 8) {
            for (int i = 0; i < expectedCount && i < raw.length; i++) {
                out[i] = raw[i] & 0xFF;
            }
            return out;
        }

        if (bitDepth == 4) {
            int o = 0;
            for (byte value : raw) {
                if (o < expectedCount) out[o++] = value & 0x0F;
                if (o < expectedCount) out[o++] = (value >>> 4) & 0x0F;
            }
            return out;
        }

        if (bitDepth == 12 || bitDepth == 16) {
            int o = 0;
            for (int i = 0; i + 1 < raw.length && o < expectedCount; i += 2) {
                int v = (raw[i] & 0xFF) | ((raw[i + 1] & 0xFF) << 8);
                out[o++] = v;
            }
            return out;
        }

        return out;
    }
}
