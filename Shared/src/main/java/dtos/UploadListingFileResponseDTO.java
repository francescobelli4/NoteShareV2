package dtos;

public record UploadListingFileResponseDTO(long requestId) implements Response {
    @Override
    public String toString() {
        return "CreateListingResponseDTO[requestId=" + requestId + "]";
    }
}
