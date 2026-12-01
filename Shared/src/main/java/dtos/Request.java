package dtos;

public sealed interface Request extends Message permits CreateListingRequestDTO, GetWalletBalanceRequestDTO, LoginRequestDTO, LoginUsingTokenRequestDTO, QueryListingsRequestDTO, RegisterRequestDTO, UploadListingFileRequestDTO {
    long requestId();
}
