package utils;

import errors.CreateListingError;
import errors.ReviewListingError;
import errors.UploadListingError;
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

    @Test
    void isFileValid() {
        byte[] file = {'%', 'P', 'D', 'F', 'x'};
        assertTrue(StoreRules.isFileValid(file).isEmpty());
    }

    @Test
    void isFileValid_FileNotValid() {
        Optional<UploadListingError> nullErr = StoreRules.isFileValid(null);
        assertTrue(nullErr.isPresent());
        assertEquals(UploadListingError.FILE_NON_VALID, nullErr.get());

        byte[] file = {};
        Optional<UploadListingError> lenErr = StoreRules.isFileValid(file);
        assertTrue(lenErr.isPresent());
        assertEquals(UploadListingError.FILE_NON_VALID, lenErr.get());
    }

    @Test
    void isFileValid_FileNotAPDF() {
        byte[] file = {'%', 'A', 'B', 'C', 'x'};
        Optional<UploadListingError> err = StoreRules.isFileValid(file);
        assertTrue(err.isPresent());
        assertEquals(UploadListingError.FILE_NOT_A_PDF, err.get());

        byte[] shortFile = {'%', 'P', 'D'};
        Optional<UploadListingError> lenErr = StoreRules.isFileValid(shortFile);
        assertTrue(lenErr.isPresent());
        assertEquals(UploadListingError.FILE_NOT_A_PDF, lenErr.get());
    }

    @Test
    void isFileValid_FileTooLarge() {
        byte[] file = new byte[61 * 1024 * 1024];
        file[0] = '%';
        file[1] = 'P';
        file[2] = 'D';
        file[3] = 'F';
        Optional<UploadListingError> lenErr = StoreRules.isFileValid(file);
        assertTrue(lenErr.isPresent());
        assertEquals(UploadListingError.FILE_TOO_LARGE, lenErr.get());
    }
}