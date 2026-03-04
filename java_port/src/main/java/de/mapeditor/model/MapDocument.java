package de.mapeditor.model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class MapDocument {
    private final List<Tileset> tilesets = new ArrayList<>();
    private final List<MapLayer> layers = new ArrayList<>();
    private Color backgroundColor = Color.BLACK;

    public List<Tileset> tilesets() {
        return tilesets;
    }

    public List<MapLayer> layers() {
        return layers;
    }

    public Color backgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
