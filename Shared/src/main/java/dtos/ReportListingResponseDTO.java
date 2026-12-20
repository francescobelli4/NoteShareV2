package dtos;

public record ReportListingResponseDTO(long requestId, String listingId) implements Response {
    @Override
    public String toString() {
        return "ReportListingResponseDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
