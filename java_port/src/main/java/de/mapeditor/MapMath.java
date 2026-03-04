package de.mapeditor;

/**
 * Direkte Portierung der BlitzBasic-Funktionen map_getcoord/map_getscreen aus mapengine/map.bb.
 */
public final class MapMath {
    private MapMath() {
    }

    /**
     * screen: screen coordinate
     * para: parallax value (0-200)
     * scroll: scroll position
     * RETURN: global coordinate
     */
    public static int getCoord(int screen, int para, int scroll) {
        if (para == 100) {
            return screen + scroll;
        } else if (para == 0) {
            return screen;
        } else {
            return screen + scroll * para / 100;
        }
    }

    /**
     * coord: global coordinate
     * para: parallax value (0-200)
     * scroll: scroll position
     * RETURN: screen coordinate
     */
    public static int getScreen(int coord, int para, int scroll) {
        if (para == 100) {
            return coord - scroll;
        } else if (para == 0) {
            return coord;
        } else {
            return coord - scroll * para / 100;
        }
    }
}
