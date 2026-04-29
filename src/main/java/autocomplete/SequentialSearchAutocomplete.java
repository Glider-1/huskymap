package autocomplete;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Sequential search implementation of the {@link Autocomplete} interface.
 *
 * @see Autocomplete
 */
public class SequentialSearchAutocomplete implements Autocomplete {
    /**
     * {@link List} of added autocompletion terms.
     */
    private final List<CharSequence> elements;

    /**
     * Constructs an empty instance.
     */
    public SequentialSearchAutocomplete() {
        elements = new ArrayList<>();
    }

    /**
     * Constructs an instance containing the given terms.
     */
    public SequentialSearchAutocomplete(Collection<? extends CharSequence> terms) {
        this();
        addAll(terms);
    }

    @Override
    public void addAll(Collection<? extends CharSequence> terms) {
        
        elements.addAll(terms);
    }

    @Override
    public List<CharSequence> allMatches(CharSequence prefix) {
            
        List<CharSequence> prefixMatches = new ArrayList<>();

        // if null or empty return empty list
        if (prefix == null || prefix.length() == 0) {
            return prefixMatches;
        }

        // check each term for prefix match and add to result if match
        for (CharSequence element : elements) {

            if (Autocomplete.isPrefixOf(prefix, element)) {
                prefixMatches.add(element);
            }
        }
        return prefixMatches;
    }
}
