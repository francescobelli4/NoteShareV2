package dtos;

public sealed interface Request extends Message permits CreateListingRequestDTO, GetWalletBalanceRequestDTO, LoginRequestDTO, LoginUsingTokenRequestDTO, RegisterRequestDTO, UploadListingFileRequestDTO {
    long requestId();
}
