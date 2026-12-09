package structures;

public class AVLTree<K extends Comparable<K>, V> {

    private class Node {
        K key;
        V value;
        Node left;
        Node right;
        int height;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.height = 1;  
        }
    }

    private Node root;
    private int size;

    public AVLTree() {
        root = null;
        size = 0;
    }

    public V search(K key) {
        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) {
                return current.value;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    public boolean contains(K key) {
        return search(key) != null;
    }

    public int size() {
        return size;
    }

    public int height() {
        return height(root);
    }

    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        return node.height;
    }

    public boolean insert(K key, V value) {
        if (key == null || contains(key)) {
            return false;
        }
        root = insert(root, key, value);
        size++;
        return true;
    }

    private Node insert(Node node, K key, V value) {
        if (node == null){
            return new Node(key, value);   
        }
        if (key.compareTo(node.key) < 0){
            node.left = insert(node.left, key, value); 
        } else {
            node.right = insert(node.right, key, value);     
        }
        return rebalance(node);                              
    }

    public V delete(K key) {
        if (key == null) {
            return null;
        }
        V removed = search(key);
        if (removed == null) {
            return null;
        }
        root = delete(root, key);
        size--;
        return removed;
    }

    private Node delete(Node node, K key) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = delete(node.left, key);
        } else if (cmp > 0) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) {       
                return node.right;
            }
            if (node.right == null) {      
                return node.left;
            }
            Node successor = minNode(node.right);
            node.key = successor.key;
            node.value = successor.value;
            node.right = delete(node.right, successor.key);
        }
        return rebalance(node);
    }

    private Node minNode(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private void inOrder(Node node, SinglyLinkedList<V> result) {
        if (node == null) {
            return;
        }
        inOrder(node.left, result);
        result.addLast(node.value);
        inOrder(node.right, result);
    }

    public SinglyLinkedList<V> inOrder() {
        SinglyLinkedList<V> result = new SinglyLinkedList<>();
        inOrder(root, result);
        return result;
    }

    private void rangeSearch(Node node, K low, K high, SinglyLinkedList<V> result) {
        if (node == null) {
            return;                                                  
        }
        if (low.compareTo(node.key) < 0) {                           
            rangeSearch(node.left, low, high, result);
        }
        if (low.compareTo(node.key) <= 0 && high.compareTo(node.key) >= 0) {   
            result.addLast(node.value);
        }
        if (high.compareTo(node.key) > 0) {                          
            rangeSearch(node.right, low, high, result);
        }
    }

    public SinglyLinkedList<V> rangeSearch(K low, K high) {
        SinglyLinkedList<V> result = new SinglyLinkedList<>();   
        rangeSearch(root, low, high, result);                    
        return result;                                           
    }

    private int balance(Node node) {
        return height(node.left) - height(node.right);
    }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node b = x.right;
        x.right = y;
        y.left = b;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node a = y.left;
        y.left = x;
        x.right = a;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node rebalance(Node node) {
        updateHeight(node);
        int b = balance(node);
        if (b > 1) {
            if (balance(node.left) < 0) { 
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (b < -1) {
            if (balance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

}


