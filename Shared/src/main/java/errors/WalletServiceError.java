package errors;

public enum WalletServiceError implements ProfileError {
    COULD_NOT_GET_BALANCE,
    WALLET_ALREADY_EXISTS,
    NOT_LOGGED_IN,
    COULD_NOT_FIND_WALLET
}