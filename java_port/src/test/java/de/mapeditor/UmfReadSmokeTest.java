package de.mapeditor;

import de.mapeditor.model.MapDocument;

import java.nio.file.Path;

public final class UmfReadSmokeTest {
    private UmfReadSmokeTest() {
    }

    public static void main(String[] args) throws Exception {
        MapDocument doc = new UmfMapReader().read(Path.of("samples/Rpg/Data/Jan1.map"));
        assert !doc.layers().isEmpty();
        assert !doc.tilesets().isEmpty();
        System.out.println("UmfReadSmokeTest passed: layers=" + doc.layers().size() + ", tilesets=" + doc.tilesets().size());
    }
}
