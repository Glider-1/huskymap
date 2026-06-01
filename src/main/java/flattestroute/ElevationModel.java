package flattestroute;

import org.locationtech.spatial4j.shape.Point;

/**
 * Provides elevation data for vertices in a road network.
 *
 * @see HashMapElevationModel
 * @see FlattestRouteFinder
 */
public interface ElevationModel {

    /**
     * Returns the elevation at the given vertex, in meters above sea level.
     *
     * @param vertex the vertex of interest.
     * @return the elevation at the given vertex, in meters.
     */
    double elevation(Point vertex);

    /**
     * Returns true if elevation data is available for the given vertex.
     *
     * @param vertex the vertex of interest.
     * @return true if elevation data is available for the given vertex.
     */
    boolean contains(Point vertex);
}
