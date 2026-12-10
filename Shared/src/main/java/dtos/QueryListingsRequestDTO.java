package dtos;

import utils.ListingQueryOrder;

public record QueryListingsRequestDTO(long requestId, String nameQuery, String sellerUsernameQuery, ListingQueryOrder order) implements Request {

    @Override
    public String toString() {
        return "QueryListingsRequestDTO[requestId=" + requestId + ", nameQuery=" + (nameQuery != null ? nameQuery : "NULL") + ", sellerUsernameQuery=" + (sellerUsernameQuery != null ? sellerUsernameQuery : "NULL") + ", order=" + order + "]";
    }
}
