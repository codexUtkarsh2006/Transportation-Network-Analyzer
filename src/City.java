/**
 * Represents a city (node) in the transportation network.
 * Stores name and screen position for visualization.
 */
public class City {
    String name;
    int x, y; // position on the canvas for drawing

    public City(String name, int x, int y) {
        this.name = name;
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return name;
    }
}
