package de.mapeditor;

import de.mapeditor.model.MapDocument;
import de.mapeditor.ui.MapCanvas;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.nio.file.Path;

/**
 * Desktop-Preview für UMF-Karten mit Java Swing.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::startUi);
    }

    private static void startUi() {
        JFrame frame = new JFrame("LGPL Mapeditor - Java Port Preview");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        MapCanvas canvas = new MapCanvas();
        frame.setLayout(new BorderLayout());
        frame.add(new JScrollPane(canvas), BorderLayout.CENTER);

        JToolBar toolbar = new JToolBar();
        JButton open = new JButton("Open .map");
        JButton zoomIn = new JButton("+");
        JButton zoomOut = new JButton("-");

        toolbar.add(open);
        toolbar.add(zoomIn);
        toolbar.add(zoomOut);

        frame.add(toolbar, BorderLayout.NORTH);
        frame.add(new JPanel(), BorderLayout.SOUTH);

        final double[] zoom = {1.0};
        zoomIn.addActionListener(e -> {
            zoom[0] += 0.25;
            canvas.setZoom(zoom[0]);
        });
        zoomOut.addActionListener(e -> {
            zoom[0] -= 0.25;
            canvas.setZoom(zoom[0]);
        });

        open.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(Path.of("samples").toFile());
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                Path file = chooser.getSelectedFile().toPath();
                try {
                    MapDocument doc = new UmfMapReader().read(file);
                    canvas.setDocument(doc, file.getParent());
                    frame.setTitle("LGPL Mapeditor - " + file.getFileName());
                } catch (Exception ex) {
                    frame.setTitle("Fehler: " + ex.getMessage());
                }
            }
        });

        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) canvas.moveCamera(-32, 0);
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) canvas.moveCamera(32, 0);
                if (e.getKeyCode() == KeyEvent.VK_UP) canvas.moveCamera(0, -32);
                if (e.getKeyCode() == KeyEvent.VK_DOWN) canvas.moveCamera(0, 32);
            }
        });

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
