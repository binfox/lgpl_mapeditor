package de.mapeditor.model;

public record MapLayer(
        boolean visible,
        String name,
        int parallaxX,
        int parallaxY,
        int posX,
        int posY,
        int width,
        int height,
        int tilesetIndex,
        boolean masked,
        int[] tileData) {
}
