package autocomplete;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Ternary search tree (TST) implementation of the {@link Autocomplete} interface.
 *
 * @see Autocomplete
 */
public class TernarySearchTreeAutocomplete implements Autocomplete {
    /**
     * The overall root of the tree: the first character of the first autocompletion term added to this tree.
     */
    private Node overallRoot;

    /**
     * Constructs an empty instance.
     */
    public TernarySearchTreeAutocomplete() {
        overallRoot = null;
    }

    /**
     * Constructs an instance containing the given terms.
     */
    public TernarySearchTreeAutocomplete(Collection<? extends CharSequence> terms) {
        this();
        addAll(terms);
    }

    @Override
    public void addAll(Collection<? extends CharSequence> terms) {
        
        for (CharSequence term : terms) {
            overallRoot = insertNode(overallRoot, term, 0);
        }
    }

    // private helper method to recursively insert term into tree
    // requires node to insert into, term to insert, and index of char in term to insert
    private Node insertNode(Node node, CharSequence term, int index) {

        char curr = term.charAt(index);
        // if node is null create new node with current char
        if (node == null) {
            node = new Node(curr);
        }

        // insert to left/mid/right depending on char comparison

        // if left/right, recursively insert into left/right branch with same char index
        if (curr < node.data) {
            node.left = insertNode(node.left, term, index);
        } else if (curr > node.data) {
            node.right = insertNode(node.right, term, index);
        } else {

            // if mid, check if term is complete or if more chars to insert
            if (index >= term.length() - 1) {
                node.isTerm = true;
            } else {
                node.mid = insertNode(node.mid, term, index + 1);
            }
        }
        return node;
    }

    @Override
    public List<CharSequence> allMatches(CharSequence prefix) {
        
        List<CharSequence> prefixMatches = new ArrayList<>();
        // if null or empty return empty list
        if (prefix == null || prefix.length() == 0) {
            return prefixMatches;
        }

        // find node corresponding to last char in prefix
        Node prefixNode = findNode(overallRoot, prefix, 0);
        if (prefixNode == null) {
            return prefixMatches;

        } else if (prefixNode.isTerm) {
            prefixMatches.add(prefix);
        }

        // recursively find all terms with prefix by searching mid branch of prefix node
        collect(prefixNode.mid, new StringBuilder(prefix), prefixMatches);
        return prefixMatches;

    }

    // private helper method to recursively find node corresponding to last char in prefix
    // requires node to search, prefix to search for, and index of char in prefix to search
    private Node findNode(Node node, CharSequence prefix, int index) {

        if (node == null) {
            return null;
        }

        char currentChar = prefix.charAt(index);

        // recurse search left/mid/right depending on char comparison
        if (currentChar < node.data) {
            return findNode(node.left, prefix, index);
        } else if (currentChar > node.data) {
            return findNode(node.right, prefix, index);

        } else {
            // if mid and last char in prefix return node
            if (index >= prefix.length() - 1) {
                return node;
            }
            // else continue searching mid with next char index
            return findNode(node.mid, prefix, index + 1);
        }
    }

    private void collect(Node node, StringBuilder currentPath, List<CharSequence> prefixMatches) {

        // base case: if node is null return
        if (node == null) {
            return;
        }

        // recurse search left (smaller) branch for more matches with current path
        collect(node.left, currentPath, prefixMatches);

        // add current node char to path and if term, then add to result
        currentPath.append(node.data);
        if (node.isTerm) {
            prefixMatches.add(currentPath.toString());
        }

        // recurse search mid branch for more matches with current path
        collect(node.mid, currentPath, prefixMatches);
        currentPath.deleteCharAt(currentPath.length() - 1);

        // recurse search right (larger) branch for more matches with current path
        collect(node.right, currentPath, prefixMatches);
    }   

    /**
     * A search tree node representing a single character in an autocompletion term.
     */
    private static class Node {
        private final char data;
        private boolean isTerm;
        private Node left;
        private Node mid;
        private Node right;

        public Node(char data) {
            this.data = data;
            this.isTerm = false;
            this.left = null;
            this.mid = null;
            this.right = null;
        }
    }
}
