package dtos;

import java.util.List;

public record QueryUsersResponseDTO(long requestId, List<UserDTO> users) implements Response {
    @Override
    public String toString() {
        return "GetUsersResponseDTO[requestId=" + requestId + ", users=" + users.size() + "]";
    }
}
