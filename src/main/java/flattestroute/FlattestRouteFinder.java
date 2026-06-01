package flattestroute;

import org.locationtech.spatial4j.shape.Point;

import java.util.List;

/**
 * Finds routes that balance geographic distance against elevation gain.
 *
 * <p>A {@code preference} of {@code 0.0} prioritizes the shortest distance. A {@code preference} of {@code 1.0}
 * prioritizes minimizing uphill travel. Intermediate values trade off between the two objectives.
 *
 * @see ElevationModel
 * @see HashMapElevationModel
 */
public interface FlattestRouteFinder {

    /**
     * Sets the trade-off between distance and elevation gain.
     *
     * @param preference a value in {@code [0.0, 1.0]} where {@code 0.0} favors distance and {@code 1.0} favors
     *                   flatness.
     * @throws IllegalArgumentException if {@code preference} is not in {@code [0.0, 1.0]}.
     */
    void setFlatnessPreference(double preference);

    /**
     * Returns the current trade-off between distance and elevation gain.
     *
     * @return a value in {@code [0.0, 1.0]}.
     */
    double getFlatnessPreference();

    /**
     * Returns a route from {@code start} to {@code goal} according to the current flatness preference.
     *
     * <p>The returned route includes both {@code start} and {@code goal}. If no route exists, returns an empty list.
     *
     * @param start the start vertex.
     * @param goal  the goal vertex.
     * @return a list of vertices representing the route from {@code start} to {@code goal}.
     */
    List<Point> findRoute(Point start, Point goal);

    /**
     * Returns the total elevation gain along the given route, in meters.
     *
     * <p>Only uphill segments contribute to the total. Downhill and level segments add {@code 0}.
     *
     * @param route an ordered list of vertices representing a route.
     * @return the total elevation gain along the route, in meters.
     */
    double totalElevationGain(List<Point> route);

    /**
     * Returns the route computed by the most recent call to {@link #findRoute(Point, Point)}.
     *
     * @return the most recently computed route, or an empty list if {@code findRoute} has not been called.
     */
    List<Point> lastRoute();
}
