package dtos;

public record DeleteClassResponseDTO(long requestId) implements Response {


    @Override
    public String toString() {
        return "DeleteClassResponseDTO[requestId=" + requestId + "]";
    }
}
