package structures;

public class DoublyLinkedList<T> {

    public static class Node<T> {
        private T data;
        private Node<T> prev;
        private Node<T> next;

        private Node(T data){
            this.data = data;
        }

        public T getData(){ 
            return data; 
        }
        public Node<T> getNext(){ 
            return next; 
        }
        public Node<T> getPrev(){ 
            return prev; 
        }
    }

    private Node<T> head;  
    private Node<T> tail;  
    private int size;

    public DoublyLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    public Node<T> addFirst(T item) {
        Node<T> newNode = new Node<>(item);
        if (head == null) {          
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        size++;
        return newNode;
    }

    public Node<T> addLast(T item){
        Node<T> newNode = new Node<>(item);
        if (tail == null) {          
            head = newNode;
            tail = newNode;
        } else {
            newNode.prev = tail;
            tail.next = newNode;
            tail = newNode;
        }
        size++;
        return newNode;
    }

    public T remove(Node<T> node){
        if (node == null) {
            return null;
        }
        if (node.prev == null) {     
            head = node.next;
        } else {
            node.prev.next = node.next;
        }
        if (node.next == null) {     
            tail = node.prev;
        } else {
            node.next.prev = node.prev;
        }
        node.prev = null;
        node.next = null;
        size--;
        return node.data;
    }

    public T removeFirst(){
        if (head == null) {
            return null;
        }
        return remove(head);
    }

    public T removeLast(){
        if (tail == null) {
            return null;
        }
        return remove(tail);
    }

    public T getFirst(){
        if (head == null) {
            return null;
        }
        return head.data;
    }

    public T getLast(){
        if (tail == null) {
            return null;
        }
        return tail.data;
    }

    public Node<T> getFirstNode(){
        return head;
    }

    public int size(){
        return size;
    }

    public boolean isEmpty(){
        return size == 0;
    }
}