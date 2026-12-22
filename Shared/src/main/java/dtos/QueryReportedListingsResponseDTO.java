package dtos;

import java.util.List;

public record QueryReportedListingsResponseDTO(long requestId, List<ReportedListingDTO> listings) implements Response {

    @Override
    public String toString() {
        return "QueryReportedListingsResponseDTO[requestId=" + requestId + ", listings=" + listings.size() + "]";
    }
}
