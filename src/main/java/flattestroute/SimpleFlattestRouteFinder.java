package flattestroute;

import graphs.Edge;
import graphs.Graph;
import graphs.shortestpaths.DijkstraSolver;
import org.locationtech.spatial4j.shape.Point;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * {@link FlattestRouteFinder} implementation that applies elevation penalties to edge weights on demand and runs
 * {@link DijkstraSolver} on the resulting weighted graph.
 *
 * @see FlattestRouteFinder
 * @see DijkstraSolver
 */
public class SimpleFlattestRouteFinder implements FlattestRouteFinder {
    /**
     * Meters of effective cost added per meter of uphill climb when flatness preference is {@code 1.0}.
     */
    private static final double CLIMB_PENALTY = 100.0;

    private final Graph<Point> graph;
    private final ElevationModel elevations;
    private double preference;
    private List<Point> lastRoute;

    /**
     * Constructs a route finder for the given graph and elevation model.
     *
     * @param graph      the underlying road network.
     * @param elevations the elevation data for graph vertices.
     */
    public SimpleFlattestRouteFinder(Graph<Point> graph, ElevationModel elevations) {
        this.graph = Objects.requireNonNull(graph);
        this.elevations = Objects.requireNonNull(elevations);
        this.preference = 0.0;
        this.lastRoute = List.of();
    }

    @Override
    public void setFlatnessPreference(double preference) {
        if (preference < 0.0 || preference > 1.0) {
            throw new IllegalArgumentException("preference must be in [0.0, 1.0]");
        }
        this.preference = preference;
    }

    @Override
    public double getFlatnessPreference() {
        return preference;
    }

    @Override
    public List<Point> findRoute(Point start, Point goal) {
        Objects.requireNonNull(start);
        Objects.requireNonNull(goal);

        if (start.equals(goal)) {
            lastRoute = List.of(start);
            return lastRoute;
        }

        List<Point> path = new DijkstraSolver<>(weightedGraph(), start).solution(goal);
        if (path.size() == 1) {
            lastRoute = List.of();
            return lastRoute;
        }

        lastRoute = List.copyOf(path);
        return lastRoute;
    }

    @Override
    public double totalElevationGain(List<Point> route) {
        Objects.requireNonNull(route);
        double gain = 0.0;
        for (int i = 0; i < route.size() - 1; i += 1) {
            gain += Math.max(0.0, elevations.elevation(route.get(i + 1)) - elevations.elevation(route.get(i)));
        }
        return gain;
    }

    @Override
    public List<Point> lastRoute() {
        return lastRoute;
    }

    /**
     * Returns the weight of the given edge under the current flatness preference.
     *
     * @param edge the edge of interest.
     * @return the adjusted edge weight.
     */
    private double weightedCost(Edge<Point> edge) {
        double climb = Math.max(0.0, elevations.elevation(edge.to) - elevations.elevation(edge.from));
        return edge.weight + preference * CLIMB_PENALTY * climb;
    }

    /**
     * Returns a graph view whose edge weights combine distance and uphill elevation penalty.
     *
     * @return a weighted view of the underlying graph.
     */
    private Graph<Point> weightedGraph() {
        return vertex -> {
            List<Edge<Point>> neighbors = graph.neighbors(vertex);
            List<Edge<Point>> weighted = new ArrayList<>(neighbors.size());
            for (Edge<Point> edge : neighbors) {
                weighted.add(new Edge<>(edge.from, edge.to, weightedCost(edge)));
            }
            return weighted;
        };
    }
}
