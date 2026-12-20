package app.entities.note;

public record PurchasedNote(String listingId, String path) implements NoteMetadata { }
