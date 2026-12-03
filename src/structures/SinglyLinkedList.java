package structures;

public class SinglyLinkedList<T> {
    private class Node {
        T data;
        Node next;

        Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;  
    private Node tail;  
    private int size;

    public SinglyLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }
    public void addFirst(T item) {
        Node newNode = new Node(item);
        newNode.next = head;
        head = newNode;
        if (tail == null) {   
            tail = newNode;
        }
        size++;
    }
    public void addLast(T item) {
        Node newNode = new Node(item);
        if (tail == null) {   
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }
    public T removeFirst() {
        if (head == null) {
            return null;
        }
        T item = head.data;
        head = head.next;
        if (head == null) {   
            tail = null;
        }
        size--;
        return item;
    }
    public T get(int i) {
        if (i < 0 || i >= size) {
            return null;
        }
        Node current = head;
        for (int k = 0; k < i; k++) {
            current = current.next;
        }
        return current.data;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}