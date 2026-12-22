package app.entities;

import utils.ReportReason;

import java.util.Map;

public final class ReportedListingEntity extends ExplorerItemEntity {

    private final String id;
    private final String sellerUsername;
    private final int price;
    private final int ratingsNumber;
    private final double averageRating;
    private final String description;
    private final int reports;
    private final Map<ReportReason, Integer> reportReasons;

    public ReportedListingEntity(String id, String name, String sellerUsername, int price, int ratingsNumber, double averageRating, String description, int reports, Map<ReportReason, Integer> reportReasons) {
        super(name);
        this.id = id;
        this.sellerUsername = sellerUsername;
        this.price = price;
        this.ratingsNumber = ratingsNumber;
        this.averageRating = averageRating;
        this.description = description;

        this.reports = reports;
        this.reportReasons = reportReasons;
    }

    public String getId() {
        return id;
    }

    public String getSellerUsername() {
        return sellerUsername;
    }

    public int getPrice() {
        return price;
    }

    public int getRatingsNumber() {
        return ratingsNumber;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public String getDescription() {
        return description;
    }

    public int getReports() {
        return reports;
    }

    public Map<ReportReason, Integer> getReportReasons() {
        return reportReasons;
    }
}
