package app.beans;

import utils.ListingQueryOrder;

public record QueryListingsBean(String nameQuery, boolean thisUsername, String sellerUsernameQuery, ListingQueryOrder listingQueryOrder) { }
