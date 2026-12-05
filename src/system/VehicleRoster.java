package system;

import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import structures.DoublyLinkedList;

public class VehicleRoster {

    private DoublyLinkedList<Vehicle> vehicles;

    public VehicleRoster() {
        vehicles = new DoublyLinkedList<>();
    }

    public boolean add(Vehicle vehicle) {
        if (vehicle == null || findById(vehicle.getId()) != null) {
            return false;
        }
        vehicles.addLast(vehicle);
        return true;
    }

    public Vehicle remove(String id) {
        DoublyLinkedList.Node<Vehicle> node = findNode(id);
        if (node == null) {
            return null;
        }
        return vehicles.remove(node);
    }

    public Vehicle findById(String id) {
        DoublyLinkedList.Node<Vehicle> node = findNode(id);
        if (node == null) {
            return null;
        }
        return node.getData();
    }

    public Vehicle findAvailable(VehicleType type) {
        DoublyLinkedList.Node<Vehicle> node = vehicles.getFirstNode();
        while (node != null) {
            Vehicle v = node.getData();
            if (v.getType() == type && v.getStatus() == VehicleStatus.AVAILABLE) {
                return v;
            }
            node = node.getNext();
        }
        return null;
    }

    public Vehicle[] findAll() {
        Vehicle[] result = new Vehicle[vehicles.size()];
        DoublyLinkedList.Node<Vehicle> node = vehicles.getFirstNode();
        int i = 0;
        while (node != null) {
            result[i] = node.getData();
            i++;
            node = node.getNext();
        }
        return result;
    }

    public int size() {
        return vehicles.size();
    }

    private DoublyLinkedList.Node<Vehicle> findNode(String id) {
        DoublyLinkedList.Node<Vehicle> node = vehicles.getFirstNode();
        while (node != null) {
            if (node.getData().getId().equals(id)) {
                return node;
            }
            node = node.getNext();
        }
        return null;
    }
}