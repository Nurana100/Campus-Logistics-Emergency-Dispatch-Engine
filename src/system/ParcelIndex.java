package system;

import model.Parcel;
import structures.AVLTree;
import structures.SinglyLinkedList;

public class ParcelIndex {

    private AVLTree<String, Parcel> tree;

    public ParcelIndex() {
        tree = new AVLTree<>();
    }

    public boolean add(Parcel parcel) {
        if (parcel == null) {
            return false;
        }
        return tree.insert(parcel.getId(), parcel);
    }

    public Parcel remove(String id) {
        return tree.delete(id);
    }

    public Parcel findById(String id) {
        if (id == null) {
            return null;
        }
        return tree.search(id);
    }

    public Parcel[] findAll() {
        SinglyLinkedList<Parcel> list = tree.inOrder();
        Parcel[] result = new Parcel[list.size()];
        int i = 0;
        while (!list.isEmpty()) {
            result[i] = list.removeFirst();
            i++;
        }
        return result;
    }

    public int size() {
        return tree.size();
    }
}