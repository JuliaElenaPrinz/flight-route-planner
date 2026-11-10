package at.hochschule.burgenland.bswe.algo.sorting;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Quick Sort: sortiert die Liste direkt, instabil
// Laufzeit: im Schnitt O(n log n), im schlechtesten Fall O(n²)
public final class QuickSort {

    private QuickSort() {
    }

    public static <T> void sort(List<T> list, Comparator<? super T> comparator) {
        quickSort(list, 0, list.size() - 1, comparator);
    }

    private static <T> void quickSort(List<T> list, int low, int high, Comparator<? super T> comparator) {
        // Teilliste mit 0 oder 1 Element ist schon sortiert
        if (low >= high) {
            return;
        }

        int pivotIndex = partition(list, low, high, comparator);

        // Pivot steht jetzt an der richtigen Stelle, links und rechts davon getrennt weitersortieren
        quickSort(list, low, pivotIndex - 1, comparator);
        quickSort(list, pivotIndex + 1, high, comparator);
    }

    // alles, was kleiner als das Pivot ist, kommt nach links
    private static <T> int partition(List<T> list, int low, int high, Comparator<? super T> comparator) {
        // mittleres Element als Pivot, damit bereits sortierte Listen nicht zum Worst Case O(n²) führen
        int middle = low + (high - low) / 2;
        Collections.swap(list, middle, high);
        T pivot = list.get(high);

        // i = erste Position, an die das nächste kleinere Element kommt
        int i = low;
        for (int j = low; j < high; j++) {
            if (comparator.compare(list.get(j), pivot) < 0) {
                Collections.swap(list, i, j);
                i++;
            }
        }

        // Pivot an seine endgültige Position tauschen
        Collections.swap(list, i, high);
        return i;
    }
}