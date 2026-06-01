package flattestroute;

import org.locationtech.spatial4j.shape.Point;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * {@link ElevationModel} backed by a {@link Map} from vertices to elevations in meters.
 *
 * @see ElevationModel
 */
public class HashMapElevationModel implements ElevationModel {
    private final Map<Point, Double> elevations;

    /**
     * Constructs an empty elevation model.
     */
    public HashMapElevationModel() {
        this.elevations = new HashMap<>();
    }

    /**
     * Constructs an elevation model containing the given vertex elevations.
     *
     * @param elevations a map from vertices to elevations in meters.
     */
    public HashMapElevationModel(Map<Point, Double> elevations) {
        this.elevations = new HashMap<>(Objects.requireNonNull(elevations));
    }

    /**
     * Associates the given elevation with the given vertex.
     *
     * @param vertex    the vertex of interest.
     * @param elevation the elevation at the vertex, in meters.
     */
    public void put(Point vertex, double elevation) {
        elevations.put(vertex, elevation);
    }

    @Override
    public double elevation(Point vertex) {
        return elevations.getOrDefault(vertex, 0.0);
    }

    @Override
    public boolean contains(Point vertex) {
        return elevations.containsKey(vertex);
    }
}
