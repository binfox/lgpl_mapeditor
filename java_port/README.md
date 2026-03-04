# Java-Port (Swing + Map-Rendering)

Ich habe den Port deutlich erweitert: statt nur Header-Parsing gibt es jetzt eine **Desktop-App mit grafischer Kartenanzeige**.

## Enthaltene Portierung

- **Little-endian UMF Reader** (`LeDataInput`), passend zum BlitzBasic-Binärformat.
- **Header-Portierung** (`MapFileHeader`) inkl. Version/Subversion/Blockzähler.
- **Block-Parser** (`UmfMapReader`) für:
  - Hintergrundblock (`code 0`)
  - Map-Layer (`code 1`)
  - Tileset (`code 100`)
  - Basisdaten (`code 102`)
- **Swing UI**:
  - `Main` startet Desktop-Fenster mit Toolbar
  - `MapCanvas` rendert die Map über Java2D
  - Zoom (+/-) und Kamera-Bewegung per Pfeiltasten

Damit wird die grafische Anzeige einer `.map` Datei bereits in Java dargestellt.

## Build & Run

```bash
javac -d out $(find java_port/src/main/java java_port/src/test/java -name '*.java')
java -ea -cp out de.mapeditor.UmfReadSmokeTest
java -cp out de.mapeditor.Main
```

Dann in der UI über **Open .map** z. B. `samples/Rpg/Data/Jan1.map` laden.

## Nächste Schritte bis zum vollständigen Editor

1. Weitere Layer-Typen rendern (iso/hex/clone/image/block/geo).
2. Datenlayer (`103`), Meta (`104`), Variablen (`105`) vollständig mappen.
3. Tile- und Layer-Editing (Malen, Selektion, Undo/Redo).
4. Speichern/Export (inkl. Kompatibilität zu Original-UMF).
