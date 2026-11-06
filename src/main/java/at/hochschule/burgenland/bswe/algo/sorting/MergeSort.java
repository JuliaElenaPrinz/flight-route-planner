package at.hochschule.burgenland.bswe.algo.sorting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MergeSort {
    public static <T> void sort(List<T> list, Comparator<? super T> comparator) {
        List<T> sorted = mergeSort(list, comparator);

        for (int i = 0; i < list.size(); i++) {
            list.set(i, sorted.get(i));
        }
    }

    private static <T> List<T> mergeSort(List<T> list, Comparator<? super T> comparator) {
        if (list.size() <= 1) {
            return list;
        }
        int middle = list.size() / 2;
        List<T> left = mergeSort(new ArrayList<>(list.subList(0, middle)), comparator);
        List<T> right = mergeSort(new ArrayList<>(list.subList(middle, list.size())), comparator);
        return merge(left, right, comparator);
    }

    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<? super T> comparator) {
        List<T> result = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;

        while (i < left.size() && j < right.size()) {
            // "≤ 0": bei Gleichstand wird das linke Element zuerst genommen → stabil
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size()) {
            result.add(left.get(i++));
        }
        while (j < right.size()) {
            result.add(right.get(j++));
        }
        return result;
    }

}
