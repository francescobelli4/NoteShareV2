package app.entities;

import java.util.Objects;

public record ClassParticipationEntity(String classId, String username) {
    public ClassParticipationEntity {
        Objects.requireNonNull(classId);
        Objects.requireNonNull(username);
    }
}
