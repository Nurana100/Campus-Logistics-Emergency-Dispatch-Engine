package algorithms;

import model.Shift;

public class IntervalScheduler {

    public static Shift[] schedule(Shift[] candidates) {

        Shift[] sorted = candidates.clone();
        MergeSort.sort(sorted);
        Shift[] selected = new Shift[sorted.length];
        int count = 0;
        int lastEnd = Integer.MIN_VALUE;

        for (Shift shift : sorted) {
            if (shift.getStart() >= lastEnd) {
                selected[count] = shift;
                count++;
                lastEnd = shift.getEnd();
            }
        }

        Shift[] result = new Shift[count];

        for (int i = 0; i < count; i++) {
            result[i] = selected[i];
        }

        return result;
    }
}