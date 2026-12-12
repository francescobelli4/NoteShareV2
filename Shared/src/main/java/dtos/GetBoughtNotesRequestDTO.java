package dtos;

public record GetBoughtNotesRequestDTO(long requestId) implements Request {

    @Override
    public String toString() {
        return "BoughtNotesRequestDTO[requestId=" + requestId + "]";
    }
}
