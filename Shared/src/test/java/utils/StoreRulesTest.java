package utils;

import errors.CreateListingError;
import errors.ReviewListingError;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class StoreRulesTest {

    @Test
    void isNameValid() {
        assertFalse(StoreRules.isNameValid("AnnuncioIncredibile").isPresent());
    }

    @Test
    void isNameValid_NameNotValid() {

        Optional<CreateListingError> error = StoreRules.isNameValid(null);

        assertTrue(error.isPresent());
        assertEquals(CreateListingError.NAME_NOT_VALID, error.get());

        error = StoreRules.isNameValid("*daçàùà+è");

        assertTrue(error.isPresent());
        assertEquals(CreateListingError.NAME_NOT_VALID, error.get());
    }

    @Test
    void isNameValid_NameTooLong() {

        Optional<CreateListingError> error = StoreRules.isNameValid("fnwernfwjeknfwoiewfwfwdsdfsd");

        assertTrue(error.isPresent());
        assertEquals(CreateListingError.NAME_TOO_LONG, error.get());
    }

    @Test
    void isNameValid_NameTooShort() {

        Optional<CreateListingError> error = StoreRules.isNameValid("fn");

        assertTrue(error.isPresent());
        assertEquals(CreateListingError.NAME_TOO_SHORT, error.get());
    }

    @Test
    void isPriceValid() {
        assertFalse(StoreRules.isPriceValid(150).isPresent());
    }

    @Test
    void isPriceValid_PriceNotValid() {
        Optional<CreateListingError> error = StoreRules.isPriceValid(null);

        assertTrue(error.isPresent());
        assertEquals(CreateListingError.PRICE_NOT_VALID, error.get());
    }

    @Test
    void isPriceValid_PriceTooHigh() {
        Optional<CreateListingError> error = StoreRules.isPriceValid(99999999);

        assertTrue(error.isPresent());
        assertEquals(CreateListingError.PRICE_TOO_HIGH, error.get());
    }

    @Test
    void isPriceValid_PriceTooLow() {
        Optional<CreateListingError> error = StoreRules.isPriceValid(-100);

        assertTrue(error.isPresent());
        assertEquals(CreateListingError.PRICE_TOO_LOW, error.get());
    }

    @Test
    void isReviewValid() {
        assertFalse(StoreRules.isReviewValid(2).isPresent());
    }

    @Test
    void isReviewValid_ReviewNotValid() {
        Optional<ReviewListingError> error = StoreRules.isReviewValid(null);

        assertTrue(error.isPresent());
        assertEquals(ReviewListingError.REVIEW_VALUE_NULL, error.get());
    }

    @Test
    void isReviewValid_ReviewTooHigh() {
        Optional<ReviewListingError> error = StoreRules.isReviewValid(99999999);

        assertTrue(error.isPresent());
        assertEquals(ReviewListingError.REVIEW_TOO_HIGH, error.get());
    }

    @Test
    void isReviewValid_ReviewTooLow() {
        Optional<ReviewListingError> error = StoreRules.isReviewValid(-100);

        assertTrue(error.isPresent());
        assertEquals(ReviewListingError.REVIEW_TOO_LOW, error.get());
    }
}