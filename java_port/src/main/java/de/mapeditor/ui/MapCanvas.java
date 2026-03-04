package de.mapeditor.ui;

import de.mapeditor.model.MapDocument;
import de.mapeditor.model.MapLayer;
import de.mapeditor.model.Tileset;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class MapCanvas extends JPanel {
    private final Map<Integer, BufferedImage> tilesetImages = new HashMap<>();
    private MapDocument document;
    private Path assetBase;
    private double zoom = 1.0;
    private int camX;
    private int camY;

    public void setDocument(MapDocument document, Path assetBase) {
        this.document = document;
        this.assetBase = assetBase;
        tilesetImages.clear();
        for (int i = 0; i < document.tilesets().size(); i++) {
            Tileset t = document.tilesets().get(i);
            Path file = assetBase.resolve(t.imageFile());
            try {
                tilesetImages.put(i, ImageIO.read(file.toFile()));
            } catch (IOException ignored) {
            }
        }
        revalidate();
        repaint();
    }

    public void setZoom(double zoom) {
        this.zoom = Math.max(0.25, Math.min(4.0, zoom));
        repaint();
    }

    public void moveCamera(int dx, int dy) {
        camX += dx;
        camY += dy;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1024, 768);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setColor(document == null ? Color.DARK_GRAY : document.backgroundColor());
        g.fillRect(0, 0, getWidth(), getHeight());

        if (document == null) {
            return;
        }

        AffineTransform old = g.getTransform();
        g.scale(zoom, zoom);
        g.translate(-camX, -camY);

        for (MapLayer layer : document.layers()) {
            if (!layer.visible() || layer.tilesetIndex() < 0 || layer.tilesetIndex() >= document.tilesets().size()) {
                continue;
            }
            drawLayer(g, layer, document.tilesets().get(layer.tilesetIndex()), tilesetImages.get(layer.tilesetIndex()));
        }

        g.setTransform(old);
    }

    private void drawLayer(Graphics2D g, MapLayer layer, Tileset tileset, BufferedImage tilesetImage) {
        if (tilesetImage == null) {
            return;
        }
        int cols = Math.max(1, tilesetImage.getWidth() / tileset.tileWidth());

        for (int y = 0; y < layer.height(); y++) {
            for (int x = 0; x < layer.width(); x++) {
                int tile = layer.tileData()[y * layer.width() + x];
                if (tile <= 0) {
                    continue;
                }

                int tileIndex = tile - 1;
                int srcX = (tileIndex % cols) * tileset.tileWidth();
                int srcY = (tileIndex / cols) * tileset.tileHeight();

                if (srcY + tileset.tileHeight() > tilesetImage.getHeight()) {
                    continue;
                }

                int dstX = layer.posX() + x * tileset.tileWidth();
                int dstY = layer.posY() + y * tileset.tileHeight() - tileset.yOffset();

                Image part = tilesetImage.getSubimage(srcX, srcY, tileset.tileWidth(), tileset.tileHeight());
                g.drawImage(part, dstX, dstY, null);
            }
        }
    }
}
