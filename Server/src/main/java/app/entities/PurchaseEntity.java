package app.entities;

import utils.ReportReason;

import java.time.Instant;
import java.util.Objects;

public record PurchaseEntity(String username, String listingId, Integer price, Instant date, Integer rating, ReportReason reportReason) {

    public PurchaseEntity {
        Objects.requireNonNull(username);
        Objects.requireNonNull(listingId);
        Objects.requireNonNull(price);
    }

    public PurchaseEntity(String username, String listingId, Integer price) {
        this(username, listingId, price, Instant.now(), null, null);
    }

    public PurchaseEntity setRating(Integer value) {
        return new PurchaseEntity(username, listingId, price, date, value, reportReason);
    }

    public PurchaseEntity setReport(ReportReason report) {
        return new PurchaseEntity(username, listingId, price, date, rating, report);
    }
}
