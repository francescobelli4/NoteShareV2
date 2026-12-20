package dtos;

import utils.ReportReason;

import java.util.Objects;

public record ReportListingRequestDTO(long requestId, String listingId, ReportReason reportReason) implements Request {

    public ReportListingRequestDTO {
        Objects.requireNonNull(listingId);
        Objects.requireNonNull(reportReason);
    }

    @Override
    public String toString() {
        return "ReportListingRequestDTO[requestId=" + requestId + ", listingId=" + listingId + ", reportReason = " + reportReason + "]";
    }
}
