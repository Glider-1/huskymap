package deques;

/**
 * An array implementation of the {@link Deque} interface.
 *
 * @see Deque
 */
public class ArrayDeque<E> implements Deque<E> {

    // ArrayDeque BUG HYPOTHESIS:

    // We should switch {size} to {data.length} in the increment methods in lines 219 and 224.

    // There is a problem regarding the inputs to the called increment()
    // method utilized in the resize() method. The problem is that under specific circumstances
    // the method will be calling for an index outside the bounds of the array, and that this
    // is caused by the {length} parameter in increment being set to the size of the deque
    // (# of entries in the deque), rather than the total length of the array (# of entries
    // in full array capacity)

    // The bug can been seen when you need to downsize an array the method is looking to call
    // indices to copy elements over. In the test resizeTest() made in ArrayDequeTests, we implemented
    // the following procedure that fails when increment()'s length param is set to size, but passes
    // when set to data.length:

    // THIS IS ANALYZED IN FURTHER DEPTH IN ArrayDepthTests.java AS A TEST METHOD:

    // 1. init new array (which by default is data.length = 8)
            // [_,_,_,_,_,_,_,_]
            // size = 0, data.length = 8
            // front = 0, back = 1
    // 2. addLast() 9 elements (array fills and thus we double size to 16 allocate room)
            // [0,1,2,3,4,5,6,7,8,_,_,_,_,_,_,_]
            // size = 9, data.length = 16
            // front = 15, back = 9
    // 3. addFirst() (array forces front pointer to loop back around to back, index 13-14)
            // [0,1,2,3,4,5,6,7,8,_,_,_,_,_,10,9]
            // size = 11, data.length = 16
            // front = 13, back = 9
    // 4. removeLast() from the back until the size of deque is < 1/4 of the whole array
        // forcing array to downsize (in this case, until 3 entries for 3/16 < 0.25)
            // [0,_,_,_,_,_,_,_,_,_,_,_,_,_,10,9]
            // size = 3, data.length = 16->8
            // front = 13, back = 2
    // 5. Downsizing requires copying of elements, which involves incrementing the index and calling
        // the element at that index. The problem is that they don't properly loop around because
        // the bounds check parameter is set to {size} (# of elements in array), rather than
        // {data.length} (# of elements in the WHOLE array's capacity, which is what we need).
        // This means the index checked on the loop-back condition in this case will be way larger than {length} 
        // parameter provided to increment(), so the index will never loop back around to 0
        // and keep increasing until it's past the bounds of the array and the program bricks.

            // private static int increment(int i, int length) {
            //     if (i == length - 1) {
            //         return 0;
            //     }
            //     return i + 1;
            // }

    // If instead of using {size} in our conditional we used {data.length}, we could fix this
    // because now when we incremented up to index 15, on the loop-around check, 
    // we want to check if it's equal to 16-1 (data.length - 1), not 3-1 (size - 1)
    // 16 is the data.length (length of full array), while 3 is only the span of the # of elements.

    // So again, we should switch {size} to {data.length} in increment methods in lines 219 and 224. 

    /**
     * The initial capacity for the underlying array of elements.
     */
    private static final int INITIAL_CAPACITY = 8;
    /**
     * The underlying array of elements stored in this deque.
     */
    private E[] data;
    /**
     * The index for the next element to be inserted by addFirst.
     */
    private int front;
    /**
     * The index for the next element to be inserted by addLast.
     */
    private int back;
    /**
     * The number of elements in this deque.
     */
    private int size;

    /**
     * Constructs an empty deque.
     */
    @SuppressWarnings("unchecked")
    public ArrayDeque() {
        data = (E[]) new Object[INITIAL_CAPACITY];
        front = 0;
        back = 1;
        size = 0;
    }

    @Override
    public void addFirst(E element) {
        if (size == data.length) {
            resize(data.length * 2);
        }
        data[front] = element;
        front = decrement(front, data.length);
        size += 1;
    }

    @Override
    public void addLast(E element) {
        if (size == data.length) {
            resize(data.length * 2);
        }
        data[back] = element;
        back = increment(back, data.length);
        size += 1;
    }

    @Override
    public E removeFirst() {
        if (size == 0) {
            return null;
        }
        front = increment(front, data.length);
        E result = data[front];
        data[front] = null;
        size -= 1;
        if (needsDownsize()) {
            resize(data.length / 2);
        }
        return result;
    }

    @Override
    public E removeLast() {
        if (size == 0) {
            return null;
        }
        back = decrement(back, data.length);
        E result = data[back];
        data[back] = null;
        size -= 1;
        if (needsDownsize()) {
            // The logs narrow the error down to the resize method!
            resize(data.length / 2);
        }
        return result;
    }

    @Override
    public E get(int index) {
        if ((index >= size) || (index < 0)) {
            return null;
        }
        int place = front + 1 + index;
        return data[place % data.length];
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder result = new StringBuilder();
        result.append('[');
        for (int i = 0; i < size; i += 1) {
            result.append(get(i));
            if (i < size - 1) {
                result.append(", ");
            }
        }
        result.append(']');
        return result.toString();
    }

    /**
     * Increments the given index i, wrapping back to 0 if it is equal to length - 1.
     *
     * @param i the given index
     * @param length the wrap limit
     * @return the incremented index
     */
    private static int increment(int i, int length) {
        if (i == length - 1) {
            return 0;
        }
        return i + 1;
    }

    /**
     * Decrements the given index i, wrapping back to length - 1 if it is equal to 0.
     *
     * @param i the given index
     * @param length the wrap limit
     * @return the decremented index
     */
    private static int decrement(int i, int length) {
        if (i == 0) {
            return length - 1;
        }
        return i - 1;
    }

    /**
     * Updates the length of the underlying element data array to the given capacity, copying over
     * elements as necessary.
     *
     * @param capacity the length of the new element data array
     */
    @SuppressWarnings("unchecked")
    private void resize(int capacity) {
        E[] newData = (E[]) new Object[capacity];

        int i = increment(front, data.length); //originally was: int i = increment(front, size);

        for (int newIndex = 0; newIndex < size; newIndex += 1) {
            newData[newIndex] = data[i];

            i = increment(i, data.length); //originally was: i = increment(i, size);
        }
        front = newData.length - 1;
        back = size;
        data = newData;
    }

    /**
     * Returns true if and only if the underlying element data array needs to be downsized. This
     * helps minimize unused memory when many elements are removed from the deque.
     *
     * @return true if an element data downsize is necessary
     */
    private boolean needsDownsize() {
        return ((double) size) / data.length < 0.25 && data.length > INITIAL_CAPACITY;
    }
}
