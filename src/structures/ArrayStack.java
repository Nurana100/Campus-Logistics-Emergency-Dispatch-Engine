package structures;

public class ArrayStack<T> {

    private Object[] data;
    private int size;

    public ArrayStack() {
        data = new Object[16];
        size = 0;
    }

    public void push(T item) {
        if (size == data.length) {
            resize();
        }
        data[size] = item;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (size == 0) {
            return null;
        }
        T item = (T) data[size - 1];
        data[size - 1] = null;
        size--;
        return item;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (size == 0) {
            return null;
        }
        return (T) data[size - 1];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }

    private void resize() {
        Object[] newData = new Object[data.length * 2];

        for (int i = 0; i < size; i++) {
            newData[i] = data[i];
        }
        data = newData;
    }
}