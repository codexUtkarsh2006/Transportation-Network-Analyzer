/**
        * Represents a road (edge) between two cities with a distance (weight).
        */
public class Road {
    City from, to;
    int distance;

    public Road(City from, City to, int distance) {
        this.from = from;
        this.to = to;
        this.distance = distance;
    }

    @Override
    public String toString() {
        return from.name + " <--> " + to.name + " [" + distance + "]";
    }
}