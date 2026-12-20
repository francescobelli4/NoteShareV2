package dtos;

import java.util.List;

public record GetBoughtNotesResponseDTO(long requestId, List<BoughtNoteDTO> notes) implements Response {
    @Override
    public String toString() {
        return "BoughtNotesResponseDTO[requestId=" + requestId + ", notes=" + notes.size() + "]";
    }
}
