package seamfinding;

import seamfinding.energy.EnergyFunction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dynamic programming implementation of the {@link SeamFinder} interface.
 *
 * @see SeamFinder
 */
public class DynamicProgrammingSeamFinder implements SeamFinder {

    @Override
    public List<Integer> findHorizontal(Picture picture, EnergyFunction f) {
        int width = picture.width();
        int height = picture.height();

        double[][] distTo = new double[width][height];

        // Fill the leftmost column.
        for (int y = 0; y < height; y++) {
            distTo[0][y] = f.apply(picture, 0, y);
        }

        // Fill the rest of the table from left to right.
        for (int x = 1; x < width; x++) {
            for (int y = 0; y < height; y++) {
                double bestPrevious = distTo[x - 1][y];

                if (y > 0) {
                    bestPrevious = Math.min(bestPrevious, distTo[x - 1][y - 1]);
                }

                if (y < height - 1) {
                    bestPrevious = Math.min(bestPrevious, distTo[x - 1][y + 1]);
                }

                distTo[x][y] = bestPrevious + f.apply(picture, x, y);
            }
        }

        // Find the lowest-energy pixel in the rightmost column.
        int bestY = 0;
        for (int y = 1; y < height; y++) {
            if (distTo[width - 1][y] < distTo[width - 1][bestY]) {
                bestY = y;
            }
        }

        // Backtrack from right to left.
        List<Integer> result = new ArrayList<>();
        result.add(bestY);

        for (int x = width - 1; x > 0; x--) {
            int y = bestY;
            int previousY = y;
            double bestPrevious = distTo[x - 1][y];

            if (y > 0 && distTo[x - 1][y - 1] < bestPrevious) {
                bestPrevious = distTo[x - 1][y - 1];
                previousY = y - 1;
            }

            if (y < height - 1 && distTo[x - 1][y + 1] < bestPrevious) {
                previousY = y + 1;
            }

            bestY = previousY;
            result.add(bestY);
        }

        Collections.reverse(result);
        return result;
    }
}