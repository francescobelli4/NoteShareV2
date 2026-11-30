package utils;

import errors.CreateListingError;
import errors.LibraryError;
import errors.StoreError;

import java.util.Optional;

public class StoreRules {
    public static final int NAME_MAX = 20;
    public static final int NAME_MIN = 5;
    public static final int PRICE_MAX = 5000;
    public static final int PRICE_MIN = 0;

    private StoreRules() {
        // Nothing to do :D
    }

    public static Optional<CreateListingError> isNameValid(String name) {
        if (name == null) return Optional.of(CreateListingError.NAME_NOT_VALID);

        int length = name.length();

        if (length > NAME_MAX) return Optional.of(CreateListingError.NAME_TOO_LONG);
        if (length < NAME_MIN) return Optional.of(CreateListingError.NAME_TOO_SHORT);

        if (!Utils.isAlphanumeric(name)) return Optional.of(CreateListingError.NAME_NOT_VALID);

        return Optional.empty();
    }

    public static Optional<CreateListingError> isPriceValid(Integer price) {
        if (price == null) return Optional.of(CreateListingError.PRICE_NOT_VALID);

        if (price > PRICE_MAX) return Optional.of(CreateListingError.PRICE_TOO_HIGH);
        if (price < PRICE_MIN) return Optional.of(CreateListingError.PRICE_TOO_LOW);

        return Optional.empty();
    }
}
