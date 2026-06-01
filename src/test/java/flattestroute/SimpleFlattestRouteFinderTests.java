package flattestroute;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.locationtech.spatial4j.shape.Point;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the {@link SimpleFlattestRouteFinder} class.
 *
 * @see SimpleFlattestRouteFinder
 */
class SimpleFlattestRouteFinderTests {
    private TestGraphs.HillScenario hill;
    private SimpleFlattestRouteFinder finder;

    @BeforeEach
    void setUp() {
        hill = TestGraphs.hillScenario();
        finder = new SimpleFlattestRouteFinder(hill.graph(), hill.elevations());
    }

    @Test
    void preferenceOutOfRangeThrows() {
        assertThrows(IllegalArgumentException.class, () -> finder.setFlatnessPreference(-0.1));
        assertThrows(IllegalArgumentException.class, () -> finder.setFlatnessPreference(1.1));
    }

    @Test
    void startEqualsGoal() {
        List<Point> route = finder.findRoute(hill.a(), hill.a());

        assertEquals(List.of(hill.a()), route);
        assertEquals(List.of(hill.a()), finder.lastRoute());
    }

    @Test
    void noPathReturnsEmptyList() {
        TestGraphs.DisconnectedScenario disconnected = TestGraphs.disconnectedScenario();
        SimpleFlattestRouteFinder disconnectedFinder = new SimpleFlattestRouteFinder(
                disconnected.graph(),
                disconnected.elevations()
        );

        List<Point> route = disconnectedFinder.findRoute(disconnected.start(), disconnected.goal());

        assertTrue(route.isEmpty());
        assertTrue(disconnectedFinder.lastRoute().isEmpty());
    }

    @Test
    void totalElevationGainHandCalculation() {
        Point low = TestGraphs.point(47.30, -122.30);
        Point mid = TestGraphs.point(47.30, -122.31);
        Point high = TestGraphs.point(47.30, -122.32);

        HashMapElevationModel elevations = new HashMapElevationModel();
        elevations.put(low, 0.0);
        elevations.put(mid, 10.0);
        elevations.put(high, 25.0);

        SimpleFlattestRouteFinder gainFinder = new SimpleFlattestRouteFinder(
                vertex -> List.of(),
                elevations
        );

        assertEquals(25.0, gainFinder.totalElevationGain(List.of(low, mid, high)));
    }

    @Test
    void highPreferenceAvoidsSteepUphillRoute() {
        finder.setFlatnessPreference(1.0);

        List<Point> route = finder.findRoute(hill.a(), hill.d());

        assertEquals(List.of(hill.a(), hill.c(), hill.d()), route);
    }

    @Test
    void lastRouteReturnsMostRecentRoute() {
        finder.setFlatnessPreference(0.0);
        finder.findRoute(hill.a(), hill.d());

        List<Point> shortestRoute = finder.lastRoute();

        finder.setFlatnessPreference(1.0);
        finder.findRoute(hill.a(), hill.d());

        assertEquals(List.of(hill.a(), hill.b(), hill.d()), shortestRoute);
        assertEquals(List.of(hill.a(), hill.c(), hill.d()), finder.lastRoute());
    }
}
