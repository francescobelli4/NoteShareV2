package dtos;

import utils.ReportReason;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ReportedListingDTO(ListingDTO listingDTO, Map<ReportReason, Integer> reportReasons) implements Serializable {

    public ReportedListingDTO {
        Objects.requireNonNull(listingDTO);
        Objects.requireNonNull(reportReasons);
    }
}
