package system;

import model.Request;
import structures.ArrayQueue;

public class RequestQueue {

    private ArrayQueue<Request> queue;

    public RequestQueue() {
        queue = new ArrayQueue<>();
    }

    public void submit(Request request) {
        queue.enqueue(request);
    }

    public Request next() {
        return queue.dequeue();
    }

    public Request peek() {
        return queue.peek();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }
}
