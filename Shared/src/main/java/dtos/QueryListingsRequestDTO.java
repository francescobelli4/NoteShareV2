package dtos;

import utils.ListingQueryOrder;

public record QueryListingsRequestDTO(long requestId, String nameQuery, ListingQueryOrder order) implements Request {


    @Override
    public String toString() {
        return "PopulateListingsRequestDTO[requestId=" + requestId + ", nameQuery=" + nameQuery != null ? nameQuery : "NULL, order=" + order + "]";
    }
}
