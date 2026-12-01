package system;

import model.Incident;
import structures.MinHeap;

public class EmergencyDispatcher {

    private MinHeap<Incident> heap;

    public EmergencyDispatcher() {
        heap = new MinHeap<>();
    }

    public int priorityOf(Incident incident) {
        return Config.W1 * incident.getUrgency() + Config.W2 * incident.getDistance();
    }

    public void report(Incident incident) {
        incident.setPriority(priorityOf(incident));
        heap.insert(incident);
    }

    public Incident dispatchNext() {
        return heap.extractMin();
    }

    public Incident peekNext() {
        return heap.peek();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }
}
