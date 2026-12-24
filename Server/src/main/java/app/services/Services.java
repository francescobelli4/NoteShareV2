package app.services;

import java.util.Objects;

public record Services(AuthService authService, WalletService walletService, StoreService storeService, ModerationService moderationService) {

    public Services {
        Objects.requireNonNull(authService);
        Objects.requireNonNull(walletService);
        Objects.requireNonNull(storeService);
        Objects.requireNonNull(moderationService);
    }
}
