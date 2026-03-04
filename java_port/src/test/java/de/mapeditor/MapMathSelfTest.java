package de.mapeditor;

public final class MapMathSelfTest {
    private MapMathSelfTest() {
    }

    public static void main(String[] args) {
        assert MapMath.getCoord(100, 100, 25) == 125;
        assert MapMath.getCoord(100, 0, 25) == 100;
        assert MapMath.getCoord(100, 50, 25) == 112;

        assert MapMath.getScreen(125, 100, 25) == 100;
        assert MapMath.getScreen(100, 0, 25) == 100;
        assert MapMath.getScreen(112, 50, 25) == 100;

        System.out.println("MapMathSelfTest passed");
    }
}
