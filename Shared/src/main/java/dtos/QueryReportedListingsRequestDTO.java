package dtos;

public record QueryReportedListingsRequestDTO(long requestId, String nameQuery) implements Request {

    @Override
    public String toString() {
        return "QueryReportedListingsRequestDTO[requestId=" + requestId + ", nameQuery=" + (nameQuery != null ? nameQuery : "NULL") + "]";
    }
}
