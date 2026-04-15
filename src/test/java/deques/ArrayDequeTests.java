package deques;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link ArrayDeque} class.
 *
 * @see ArrayDeque
 */
public class ArrayDequeTests extends DequeTests {
    @Override
    public <E> Deque<E> createDeque() {
        return new ArrayDeque<>();
    }

    // You may write additional tests here if you only want them to run for ArrayDeque
    @Test
    public void resizeTest() {

        // init new AD length 8
        // front pointer at index 0, back pointer at index 1
        Deque<Integer> d = new ArrayDeque<>();
        // [_,_,_,_,_,_,_,_]

        // init capacity is 8, first 8 elements are added
        // at 9th element, size == data.length and triggers 2x resize to 16
        // front is moved to newData.length - 1 = 16-1 = 15
        // back is incremented up to 9
        for (int i = 0; i < 9; i++) {
            d.addLast(i);
        }
        // [0,1,2,3,4,5,6,7,8,_,_,_,_,_,_,_]
        // now data.length = 16, size = 9
        // front = 15, back = 9

        // if we add first now since front is at 15 elements are added to end
        d.addFirst(9);
        d.addFirst(10);
        // [0,1,2,3,4,5,6,7,8,_,_,_,_,_,10,9]
        // data.length = 16, size = 11
        // front = 13, back = 9

        System.out.println(d);

        // remove from back; back pointer is at 9 so these remove elements
        // starting from the 8 and moving backward
        for (int i = 0; i < 9; i++) {
            d.removeLast();
            System.out.println(d);
        }
        // this is fine the first 7 times, but then we're removing down to 3 elements
        // and 3/16 < 0.25 triggers the needsDownSize condition so we have to cut in half
        // from 16 elements to 8 elements, resize(16/2)
        // [0,_,_,_,_,_,_,_,_,_,_,_,_,_,10,9]
        // data.length = 16->8, size = 3
        // front = 13, back = 2

        // during resize the increment() method takes in index and length
        // initially line 168: int i = increment(front, size); so increment(13,3)
        // only check is if front is at size - 1 (to know to loop back around to 0)
        // problem is that our front pointer is at 13,14,15
        // none of these values will satisfy the loop-around conditional of size - 1 = 3-1 = 2
        // so when downsizing in this scenario you're never going to loop back and eventually
        // your index will be out of bounds, which it does at front = 15
        // 15 != (3-1), so it increments up to front = 16, to which code calls for data[16]
        // and now our index has broken containment and we're out of bounds

        // if instead of using size in our conditional we used data.length, we could fix this
        // because now when we're at index 15, we want to check if it's equal to 16-1, not 3-1
        // 16 is the data.length (length of full array), while 3 is only the span of the # of elements

        // so we should switch size to data.length in increment methods in lines 168 and 173

        assertDoesNotThrow(() -> d.removeLast(), "resize out of bounds");
    }

    public static void main(String[] args) {
        runtimeExperiments(ArrayDeque::new);
    }
}
