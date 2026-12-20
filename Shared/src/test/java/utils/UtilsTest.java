package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilsTest {

    @Test
    void isAlphanumeric() {
        assertFalse(Utils.isAlphanumeric("fwjn12431*ùòàò_"));
        assertTrue(Utils.isAlphanumeric("abcdef123"));
    }

    @Test
    void quickSort() {
        Integer[] orderingArray = {5, 2, 9, 1, 7};
        Utils.quickSort(orderingArray, Integer::doubleValue);

        int previous = orderingArray[0];
        for (int i = 1; i < orderingArray.length; i++) {
            assertTrue(previous <= orderingArray[i]);
        }
    }
}