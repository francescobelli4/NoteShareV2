package dtos;

public record OnBalanceUpdatedEventDTO(int balance, boolean showNotification) implements Event {
}
