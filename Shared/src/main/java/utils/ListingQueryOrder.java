package utils;

public enum ListingQueryOrder {
    BY_AVERAGE_RATING_DOWN,
    BY_AVERAGE_RATING_UP,
    BY_NUMBER_OF_RATINGS_DOWN,
    BY_NUMBER_OF_RATINGS_UP,
    BY_PRICE_DOWN,
    BY_PRICE_UP;

    /**
     *
     * <a href="https://stackoverflow.com/questions/17006239/whats-the-best-way-to-implement-next-and-previous-on-an-enum-type">Info</a>
     * @return next ListingQueryOrder value
     */
    public ListingQueryOrder next() {
        ListingQueryOrder[] orders = values();
        return orders[(ordinal() + 1) % orders.length];
    }
}
