import java.util.*;
/**
 * Core graph class.
 * Stores all cities and roads, and implements:
 *   - Dijkstra's Algorithm (shortest paths)
 *   - BFS (traversal order)
 *   - Reachability check
 *   - Prim's Algorithm (Minimum Spanning Tree)
 */
public class Graph {

    // All cities and roads in the network
    List<City> cities = new ArrayList<>();
    List<Road> roads = new ArrayList<>();

    // Results stored after running algorithms (used by UI)
    Map<City, Integer> shortestDistances = new LinkedHashMap<>();
    List<City> bfsOrder = new ArrayList<>();
    Set<City> reachableCities = new HashSet<>();
    List<Road> mstEdges = new ArrayList<>();
    int mstTotalCost = 0;

    // ─── Add / Remove ────────────────────────────────────────────

    public void addCity(String name, int x, int y) {
        cities.add(new City(name, x, y));
    }

    public void removeCity(String name) {
        City target = getCityByName(name);
        if (target == null) return;
        // Remove all roads connected to this city first
        roads.removeIf(r -> r.from == target || r.to == target);
        cities.remove(target);
    }

    public boolean addRoad(String from, String to, int distance) {
        City c1 = getCityByName(from);
        City c2 = getCityByName(to);
        if (c1 == null || c2 == null || c1 == c2) return false;
        // Prevent duplicate roads
        for (Road r : roads)
            if ((r.from == c1 && r.to == c2) || (r.from == c2 && r.to == c1))
                return false;
        roads.add(new Road(c1, c2, distance));
        return true;
    }

    public void removeRoad(String from, String to) {
        City c1 = getCityByName(from);
        City c2 = getCityByName(to);
        roads.removeIf(r ->
                (r.from == c1 && r.to == c2) || (r.from == c2 && r.to == c1));
    }

    public City getCityByName(String name) {
        for (City c : cities)
            if (c.name.equalsIgnoreCase(name)) return c;
        return null;
    }

    // Build adjacency list for a given city
    public List<Road> getNeighbourRoads(City city) {
        List<Road> result = new ArrayList<>();
        for (Road r : roads) {
            if (r.from == city || r.to == city) result.add(r);
        }
        return result;
    }

    // Get the city on the other end of a road
    public City getOther(Road road, City current) {
        return road.from == current ? road.to : road.from;
    }

    // ─── ALGORITHM 1: Dijkstra's Shortest Path ───────────────────

    /**
     * Finds shortest distance from source to ALL other cities.
     * Uses a priority queue (min-heap) for efficiency.
     * Result stored in shortestDistances map.
     */
    public void runDijkstra(City source) {
        shortestDistances.clear();

        // Initialize all distances to infinity
        Map<City, Integer> dist = new HashMap<>();
        for (City c : cities) dist.put(c, Integer.MAX_VALUE);
        dist.put(source, 0);

        // Priority queue: [distance, city] — always processes nearest city first
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, cities.indexOf(source)});

        Set<City> visited = new HashSet<>();

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int currDist = curr[0];
            City currCity = cities.get(curr[1]);

            if (visited.contains(currCity)) continue;
            visited.add(currCity);

            for (Road road : getNeighbourRoads(currCity)) {
                City neighbour = getOther(road, currCity);
                int newDist = currDist + road.distance;
                if (newDist < dist.get(neighbour)) {
                    dist.put(neighbour, newDist);
                    pq.offer(new int[]{newDist, cities.indexOf(neighbour)});
                }
            }
        }

        // Store result in order
        for (City c : cities)
            shortestDistances.put(c, dist.get(c));
    }

    // ─── ALGORITHM 2: BFS Traversal ──────────────────────────────

    /**
     * Performs Breadth-First Search from source city.
     * Records the order in which cities are visited.
     * Also marks reachable cities.
     */
    public void runBFS(City source) {
        bfsOrder.clear();
        reachableCities.clear();

        Set<City> visited = new HashSet<>();
        Queue<City> queue = new LinkedList<>();

        queue.add(source);
        visited.add(source);

        while (!queue.isEmpty()) {
            City current = queue.poll();
            bfsOrder.add(current);
            reachableCities.add(current);

            // Add all unvisited neighbours
            for (Road road : getNeighbourRoads(current)) {
                City neighbour = getOther(road, current);
                if (!visited.contains(neighbour)) {
                    visited.add(neighbour);
                    queue.add(neighbour);
                }
            }
        }
    }

    // ─── ALGORITHM 3: Prim's MST ─────────────────────────────────

    /**
     * Builds the Minimum Spanning Tree using Prim's Algorithm.
     * Always picks the cheapest road connecting a new city to the tree.
     * Result stored in mstEdges and mstTotalCost.
     */
    public void runPrims(City source) {
        mstEdges.clear();
        mstTotalCost = 0;

        Set<City> inTree = new HashSet<>();
        inTree.add(source);

        // Keep adding roads until all cities are in the tree
        while (inTree.size() < cities.size()) {
            Road cheapest = null;

            // Scan all roads — find cheapest one that connects tree to non-tree
            for (Road road : roads) {
                boolean fromInTree = inTree.contains(road.from);
                boolean toInTree = inTree.contains(road.to);

                // Exactly one endpoint should be in the tree
                if (fromInTree != toInTree) {
                    if (cheapest == null || road.distance < cheapest.distance) {
                        cheapest = road;
                    }
                }
            }

            if (cheapest == null) break; // Graph is disconnected

            mstEdges.add(cheapest);
            mstTotalCost += cheapest.distance;
            inTree.add(inTree.contains(cheapest.from) ? cheapest.to : cheapest.from);
        }
    }
}