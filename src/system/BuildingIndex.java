package system;

import model.Building;
import structures.AVLTree;
import structures.SinglyLinkedList;

public class BuildingIndex {

    private AVLTree<Integer, Building> tree;

    public BuildingIndex() {
        tree = new AVLTree<>();
    }

    public boolean add(Building building) {
        if (building == null) {
            return false;
        }
        return tree.insert(building.getId(), building);
    }

    public Building findById(int id) {
        return tree.search(id);
    }

    public Building[] findInRange(int lowId, int highId) {
        return toArray(tree.rangeSearch(lowId, highId));
    }

    public Building[] findAll() {
        return toArray(tree.inOrder());
    }

    public int size() {
        return tree.size();
    }

    private Building[] toArray(SinglyLinkedList<Building> list) {
        Building[] result = new Building[list.size()];
        int i = 0;
        while (!list.isEmpty()) {
            result[i] = list.removeFirst();
            i++;
        }
        return result;
    }
}