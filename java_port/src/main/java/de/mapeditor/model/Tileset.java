package de.mapeditor.model;

public record Tileset(
        int maskR,
        int maskG,
        int maskB,
        int tileWidth,
        int tileHeight,
        int yOffset,
        int animCount,
        int frameCount,
        String imageFile) {
}
