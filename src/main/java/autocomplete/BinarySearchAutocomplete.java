package autocomplete;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import java.util.Collections;

/**
 * Binary search implementation of the {@link Autocomplete} interface.
 *
 * @see Autocomplete
 */
public class BinarySearchAutocomplete implements Autocomplete {
    /**
     * {@link List} of added autocompletion terms.
     */
    private final List<CharSequence> elements;

    /**
     * Constructs an empty instance.
     */
    public BinarySearchAutocomplete() {
        elements = new ArrayList<>();
    }

    /**
     * Constructs an instance containing the given terms.
     */
    public BinarySearchAutocomplete(Collection<? extends CharSequence> terms) {
        this();
        addAll(terms);
    }

    @Override
    public void addAll(Collection<? extends CharSequence> terms) {
        
        // add and sort elements to setup binary search
        elements.addAll(terms);
        Collections.sort(elements, CharSequence::compare);
        
    }

    @Override
    public List<CharSequence> allMatches(CharSequence prefix) {

        List<CharSequence> prefixMatches = new ArrayList<>();

        // if null or empty return empty list
        if (prefix == null || prefix.length() == 0) {
            return prefixMatches;
        }

        // find start index for first match
        int index = Collections.binarySearch(elements, prefix, CharSequence::compare);

        // if no exact match binary search returns (-(insertion point) - 1)
        if (index < 0) {
            index = (-1*index) - 1;
        }

        // check each term for prefix match and add to result if match
        for (int i = index; i < elements.size(); i++) {

            CharSequence element = elements.get(i);

            // if prefix matches add to result
            // else break and return because there aren't any more matches; the list is sorted
            if (Autocomplete.isPrefixOf(prefix, element)) {
                prefixMatches.add(element);
            } else {
                break;
            }
        }
        return prefixMatches;
    }
}
