package algorithms;

public class MergeSort {

    public static <T extends Comparable<T>> void sort(T[] items) {
        if (items.length <= 1) {
            return;
        }
        T[] temp = items.clone();
        mergeSort(items, temp, 0, items.length - 1);
    }

    private static <T extends Comparable<T>> void mergeSort(
            T[] items, T[] temp, int left, int right) {

        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;

        mergeSort(items, temp, left, mid);
        mergeSort(items, temp, mid + 1, right);
        merge(items, temp, left, mid, right);
    }

    private static <T extends Comparable<T>> void merge(
            T[] items, T[] temp, int left, int mid, int right) {

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (items[i].compareTo(items[j]) <= 0) {
                temp[k++] = items[i++];
            } else {
                temp[k++] = items[j++];
            }
        }

        while (i <= mid) {
            temp[k++] = items[i++];
        }

        while (j <= right) {
            temp[k++] = items[j++];
        }

        for (int p = left; p <= right; p++) {
            items[p] = temp[p];
        }
    }
}