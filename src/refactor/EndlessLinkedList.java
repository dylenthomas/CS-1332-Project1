package refactor;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class EndlessLinkedList<T> extends StaticEndlessLinkedList<T> {
    private Node<T> tail;
    /**
     * Constructs new {@link EndlessLinkedList}, which is implemented as a
     * circularly linked list
     */
    public EndlessLinkedList() {
        this.head = new Node<T>();
        this.tail = this.head;
        this.size = 0;
    }
    /**
     * Adds the element to the front of the list.
     *
     * @param data the data to add to the front of the list
     * @throws IllegalArgumentException if data is null
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public void addFirst(T data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null!");
        }

        if (this.size == 0) {
            this.head.setData(data);
        } else {
            this.head = new Node<T>(data, this.head);
            this.tail.setNext(this.head);
        }

        this.size++;
    }

    /**
     * Adds the element to the back of the list.
     *
     * @param data the data to add to the back of the list
     * @throws IllegalArgumentException if data is null
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public void addLast(T data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null!");
        }

        Node<T> newTail = new Node<T>(data, this.head);

        if (this.size == 0) {
            this.head = newTail;
        } else {
            this.tail.setNext(newTail);
        }
        this.tail = newTail;

        this.size++;
    }

    /**
     * Removes and returns the first element of the list.
     *
     * @return the data formerly located at the front of the list
     * @throws NoSuchElementException if the list is empty
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public T removeFirst() {
        T oldHeadData = this.head.getData();

        if (this.size == 0) {
            throw new NoSuchElementException("The LinkedList is empty!");
        } else if (this.head.getNext() == null) {
            this.head = new Node<T>();
            this.tail = this.head;
            this.tail.setNext(this.head);
        } else {
            this.head = this.head.getNext();
        }

        this.size--;

        return oldHeadData;
    }

    /**
     * Removes and returns the last element of the list.
     *
     * @return the data formerly located at the back of the list
     * @throws NoSuchElementException if the list is empty
     * @implSpec {@code O(n)} runtime
     */
    @Override
    public T removeLast() {
        if (this.size == 0) {
            throw new NoSuchElementException("The LinkedList is empty!");
        }

        T oldTailData = this.tail.getData();

        if (this.head == this.tail) {
            this.head = new Node<T>();
            this.size = 0;
            return oldTailData;
        }

        // Traverse until we reach the node right before the tail
        Node<T> current = this.head;
        while (current.getNext() != this.tail) {
            current = current.getNext();
        }

        current.setNext(this.head);
        this.tail = current;
        this.size--;

        return oldTailData;
    }

    /**
     * Locates the first occurrence of the specified data and removes it.
     *
     * @param data the data to remove
     * @return the index of the data that was removed
     * @throws IllegalArgumentException if {@code data} is null
     * @throws NoSuchElementException   if {@code data} is not in the list
     * @implSpec {@code O(n)} runtime
     */
    @Override
    public int removeValue(T data) {
        if (data == null) {
            throw new IllegalArgumentException("The data cannot be null!");
        }

        // Check the head and tail first
        if (this.head.getData() == data) {
            removeFirst();
            return 0;
        }
        if (this.tail.getData() == data) {
            removeLast();
            return this.size - 1;
        }

        // Traverse until we reach the data or the tail
        int currentIndex = 0;
        Node<T> current = this.head;
        while (current.getNext() != this.tail && current.getNext().getData() != data) {
            current = current.getNext();
            currentIndex++;
        }

        if (current.getNext().getData() == data) {
            current.setNext(current.getNext().getNext());
            return currentIndex + 1;
        } else {
            throw new NoSuchElementException("The data was not found in the LinkedList!");
        }
    }

    /**
     * Returns the element at the specified index.
     *
     * @param index the index of the element to get
     * @return the data stored at the index in the list
     * @throws IndexOutOfBoundsException if index < 0 or index >= size
     * @implSpec <p> {@code O(1)} runtime for index 0
     * <p> {@code O(n)} runtime for all other cases
     */
    @Override
    public T get(int index) {
        if (index < 0) {
            throw new IndexOutOfBoundsException("Index must not be < 0.");
        }
        if (index == 0) {
            return this.head.getData();
        }
        if (index >= size) {
            throw new IndexOutOfBoundsException("Index is larger than the size of the LinkedList.");
        }

        Node<T> current = this.head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }

        return current.getData();
    }

    /**
     * Reverses the linked list.
     * <p>
     * This should modify the linked list in place, such that iterating
     * through it from the head would be traversed in reversed.
     *
     * @implSpec <p> {@code O(n)} runtime
     * <p> {@code O(1)} auxiliary space
     */
    @Override
    public void reverse() {
        Node<T> newHead = new Node<T>(this.tail.getData());
        removeLast();
        Node<T> newLLPointer = newHead;
        int reversedSize = 1;

        // Loop until the head node is deleted
        while (this.size > 0) {
            // Traverse until the node is the tail
            Node<T> current = this.head;
            while (current != this.tail) {
                current = current.getNext();
            }

            newLLPointer.setNext(current);
            newLLPointer = newLLPointer.getNext();
            newLLPointer.setNext(newHead);
            reversedSize++;
            removeLast();
        }

        this.head = newHead;
        this.tail = newLLPointer;
        this.tail.setNext(this.head);
        this.size = reversedSize;
    }

    /**
     * Retrieves your implementation of an iterator for
     * {@link StaticEndlessLinkedList}.
     * <p>
     * Unless the list is empty, your implementation should iterate
     * through the list in the order of front to back, then wrap
     * around to the beginning of the list. Follow {@link Iterator}
     * documentation for exception handling.
     *
     * @return an implementation of iterator
     * @implSpec <p> All methods – {@code O(1)} auxiliary space
     * <p> {@link Iterator#next() next()} – {@code O(1)} runtime
     * <p> {@link Iterator#hasNext() hasNext()} – {@code O(1)} runtime
     * <p> Default methods – do not override
     */
    @Override
    public Iterator<T> iterator() {
        return new EndlessLinkedListIterator(this.head);
    }

    private class EndlessLinkedListIterator implements Iterator<T> {
        private Node<T> currentNode;
        /**
         * Create new instance of the iterator
         *
         * @param head the head node of the linked list
         */
        public EndlessLinkedListIterator(Node<T> head) {
            this.currentNode = head;
        }
        /**
         * Returns {@code true} if the iteration has more elements.
         * (In other words, returns {@code true} if {@link #next} would
         * return an element rather than throwing an exception.)
         *
         * @return {@code true} if the iteration has more elements
         */
        @Override
        public boolean hasNext() {
            return size > 0;
        }

        /**
         * Returns the next element in the iteration.
         *
         * @return the next element in the iteration
         * @throws NoSuchElementException if the iteration has no more elements
         */
        @Override
        public T next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException("There are no elements in the LinkedList!");
            }

            T returnData = this.currentNode.getData();
            this.currentNode = this.currentNode.getNext();
            return returnData;
        }
    }
}
