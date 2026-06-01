package flattestroute;

import graphs.Edge;
import graphs.Graph;
import org.locationtech.spatial4j.context.SpatialContext;
import org.locationtech.spatial4j.shape.Point;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Synthetic {@link Graph} fixtures for {@link SimpleFlattestRouteFinder} tests.
 */
final class TestGraphs {
    private static final SpatialContext CONTEXT = SpatialContext.GEO;

    private TestGraphs() {
    }

    /**
     * Returns a geographic point with the given latitude and longitude.
     *
     * @param lat latitude.
     * @param lon longitude.
     * @return a new point.
     */
    static Point point(double lat, double lon) {
        return CONTEXT.getShapeFactory().pointLatLon(lat, lon);
    }

    /**
     * Returns a graph backed by the given adjacency list.
     *
     * @param adjacency outgoing edges keyed by vertex.
     * @return a graph view of the adjacency list.
     */
    static Graph<Point> fromAdjacency(Map<Point, List<Edge<Point>>> adjacency) {
        return vertex -> adjacency.getOrDefault(vertex, List.of());
    }

    /**
     * Graph where the shortest-distance route climbs a steep hill and a longer detour stays flat.
     *
     * <pre>
     *   A --1--> B --1--> D
     *   |                 ^
     *   +----3--> C --1---+
     * </pre>
     *
     * <p>{@code B} sits on a hill ({@code 100 m}); {@code A}, {@code C}, and {@code D} are flat.
     */
    static HillScenario hillScenario() {
        Point a = point(47.00, -122.00);
        Point b = point(47.00, -122.01);
        Point c = point(47.01, -122.00);
        Point d = point(47.01, -122.01);

        Map<Point, List<Edge<Point>>> adjacency = new HashMap<>();
        adjacency.put(a, List.of(new Edge<>(a, b, 1.0), new Edge<>(a, c, 3.0)));
        adjacency.put(b, List.of(new Edge<>(b, d, 1.0)));
        adjacency.put(c, List.of(new Edge<>(c, d, 1.0)));

        HashMapElevationModel elevations = new HashMapElevationModel();
        elevations.put(a, 0.0);
        elevations.put(b, 100.0);
        elevations.put(c, 0.0);
        elevations.put(d, 0.0);

        return new HillScenario(a, b, c, d, fromAdjacency(adjacency), elevations);
    }

    /**
     * Graph with two disconnected components.
     */
    static DisconnectedScenario disconnectedScenario() {
        Point a = point(47.10, -122.10);
        Point b = point(47.10, -122.11);
        Point c = point(47.20, -122.20);
        Point d = point(47.20, -122.21);

        Map<Point, List<Edge<Point>>> adjacency = new HashMap<>();
        adjacency.put(a, List.of(new Edge<>(a, b, 1.0)));
        adjacency.put(c, List.of(new Edge<>(c, d, 1.0)));

        HashMapElevationModel elevations = new HashMapElevationModel();
        elevations.put(a, 0.0);
        elevations.put(b, 0.0);
        elevations.put(c, 0.0);
        elevations.put(d, 0.0);

        return new DisconnectedScenario(a, d, fromAdjacency(adjacency), elevations);
    }

    /**
     * A small graph with a steep shortcut and a flat detour.
     */
    record HillScenario(
            Point a,
            Point b,
            Point c,
            Point d,
            Graph<Point> graph,
            ElevationModel elevations
    ) {
    }

    /**
     * A graph with no route between {@code start} and {@code goal}.
     */
    record DisconnectedScenario(
            Point start,
            Point goal,
            Graph<Point> graph,
            ElevationModel elevations
    ) {
    }
}
