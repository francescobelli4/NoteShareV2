package utils;

import java.util.function.ToDoubleFunction;

public class Utils {

    private Utils() { }

    public static boolean isAlphanumeric(String str) {

        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (!Character.isLetterOrDigit(c)) return false;
        }

        return true;
    }

    public static <T> void quickSort(T[] list, ToDoubleFunction<T> comparingKey) {
        quickSort(list, 0, list.length - 1, comparingKey);
    }

    private static <T> void quickSort(T[] list, int start, int end, ToDoubleFunction<T> comparingKey) {

        if (start >= end) return;

        T pivotItem = list[end];
        double pivot = comparingKey.applyAsDouble(pivotItem);

        int j = start;
        for (int i = start; i < end; i++) {

            T iItem = list[i];
            double iKey = comparingKey.applyAsDouble(iItem);

            if (iKey < pivot) {
                swap(list, i, j);
                j++;
            }
        }
        swap(list, end, j);

        quickSort(list, start, j-1, comparingKey);
        quickSort(list, j+1, end, comparingKey);
    }

    private static <T> void swap(T[] list, int a, int b) {
        T temp = list[a];
        list[a] = list[b];
        list[b] = temp;
    }
}
