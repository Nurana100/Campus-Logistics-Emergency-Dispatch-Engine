package structures;

public class MinHeap<T extends Comparable<T>> {

    private Object[] data;
    private int size;

    public MinHeap() {
        data = new Object[16];
        size = 0;
    }

    public void insert(T item) {
        if (size == data.length) {
            resize();
        }
        data[size] = item;
        siftUp(size);
        size++;
    }

    public T extractMin() {
        if (size == 0) {
            return null;
        }
        T answer = get(0);
        data[0] = data[size - 1];
        data[size - 1] = null;
        size--;
        if (size > 0) {
            siftDown(0);
        }
        return answer;
    }

    public T peek() {
        if (size == 0) {
            return null;
        }
        return get(0);
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (get(p).compareTo(get(i)) <= 0) {
                break;
            }
            swap(p, i);
            i = p;
        }
    }

    private void siftDown(int i) {
        while (2 * i + 1 < size) {
            int c = 2 * i + 1;
            if (c + 1 < size && get(c + 1).compareTo(get(c)) < 0) {
                c = c + 1;
            }
            if (get(i).compareTo(get(c)) <= 0) {
                break;
            }
            swap(i, c);
            i = c;
        }
    }

    private T get(int i) {
        return (T) data[i];
    }

    private void swap(int a, int b) {
        Object temp = data[a];
        data[a] = data[b];
        data[b] = temp;
    }

    private void resize() {
        Object[] newData = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newData[i] = data[i];
        }
        data = newData;
    }
}
