package minpq;

import java.util.*;

/**
 * Optimized binary heap implementation of the {@link MinPQ} interface.
 *
 * @param <E> the type of elements in this priority queue.
 * @see MinPQ
 */
public class OptimizedHeapMinPQ<E> implements MinPQ<E> {
    /**
     * {@link List} of {@link PriorityNode} objects representing the heap of element-priority pairs.
     */
    private final List<PriorityNode<E>> elements;
    /**
     * {@link Map} of each element to its associated index in the {@code elements} heap.
     */
    private final Map<E, Integer> elementsToIndex;

    /**
     * Constructs an empty instance.
     */
    public OptimizedHeapMinPQ() {
        
        // init elements and elementsToIndex
        elements = new ArrayList<>();
        elementsToIndex = new HashMap<>();
        elements.add(null);
    }

    /**
     * Constructs an instance containing all the given elements and their priority values.
     *
     * @param elementsAndPriorities each element and its corresponding priority.
     */
    public OptimizedHeapMinPQ(Map<E, Double> elementsAndPriorities) {

        // init elements and elementsToIndex with appropriate sizes
        elements = new ArrayList<>(elementsAndPriorities.size() + 1);
        elementsToIndex = new HashMap<>(elementsAndPriorities.size());
        elements.add(null);
        elementsAndPriorities.forEach(this::add);
    }

    @Override
    public void add(E element, double priority) {
        if (contains(element)) {
            throw new IllegalArgumentException("Already contains " + element);
        }
        
        // add new node at end of heap
        elements.add(new PriorityNode<>(element, priority));
        int index = size();
        elementsToIndex.put(element, index);

        // swim new node up to restore heap invariant
        swim(index);
    }

    @Override
    public boolean contains(E element) {
        return elementsToIndex.containsKey(element);
    }

    @Override
    public double getPriority(E element) {
        if (!contains(element)) {
            throw new NoSuchElementException(element + " not in priority queue");
        }
        return elements.get(elementsToIndex.get(element)).getPriority();
    }

    @Override
    public E peekMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("PQ is empty");
        }
        return elements.get(1).getElement();
    }

    @Override
    public E removeMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("PQ is empty");
        }
        // store min element to return later
        E min = peekMin();

        // swap last leaf to root; remove old min from heap
        exchange(1, size());
        elements.remove(elements.size() - 1);
        elementsToIndex.remove(min);
        
        // if pq is not empty, sink root to restore heap invariant
        if (!isEmpty()) {
            sink(1);
        }
        return min;
    }

    @Override
    public void changePriority(E element, double priority) {
        if (!contains(element)) {
            throw new NoSuchElementException("PQ does not contain " + element);
        }

        // update priority of element at index
        int index = elementsToIndex.get(element);
        double oldPriority = elements.get(index).getPriority();
        elements.get(index).setPriority(priority);
        
        // if new priority is higher priority
        // swim element at index; otherwise sink element at index
        if (priority < oldPriority) {
            swim(index);
        } else {
            sink(index);
        }
    }

    @Override
    public int size() {
        return elements.size() - 1;
    }

    @Override
    public String toString() {
        return elements + ", " + elementsToIndex;
    }

    // SINK + SWIM HELPER METHODS -----

    // swim element at index k up the heap until heap invariant is restored
    // adapted from swim method in MinPQ.java
    private void swim(int k) {

        // while k has a parent + k has higher priority than its parent
        // exchange k with parent and update k to the parent index
        while (k > 1 && greater(k/2 , k)) {
            exchange(k, k/2);
            k = k/2;
        }
    }

    // sink element at index k down the heap until heap invariant is restored
    // adapted from sink method in MinPQ.java
    private void sink(int k) {

        // we only need to sink while k has at least 1 child
        while (2*k <= size()) {

            // set smaller to the index of the smaller child of k
            int smaller = 2 * k;

            // if smaller is not the last element + smaller has greater priority than right sibling
            // set smaller to the index of the right sibling
            if (smaller < size() && greater(smaller, smaller + 1)) {
                smaller++;
            }

            // if k has smaller priority than smaller, stop sinking
            if (!greater(k, smaller)) {
                break;
            }

            // exchange k with smaller and update k to smaller
            exchange(k, smaller);
            k = smaller;
        }
    }

    // return true if i has greater priority than j
    // adapted from greater method in MinPQ.java
    private boolean greater(int i, int j) {

        // return true if i has greater priority than j
        return elements.get(i).getPriority() > elements.get(j).getPriority();
    }

    // exchange elements at index i and j in elements
    // adapted from exch method in MinPQ.java
    private void exchange(int i, int j) {
        
        // put i in temp, set i to j, set j to temp
        PriorityNode<E> temp = elements.get(i);

        elements.set(i, elements.get(j));
        elements.set(j, temp);

        elementsToIndex.put(elements.get(i).getElement(), i);
        elementsToIndex.put(elements.get(j).getElement(), j);
    }
}
