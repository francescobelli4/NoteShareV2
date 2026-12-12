package dtos;

public sealed interface Request extends Message permits GetBoughtNotesRequestDTO, BuyListingRequestDTO, CreateListingRequestDTO, DeleteListingRequestDTO, GetWalletBalanceRequestDTO, LoginRequestDTO, LoginUsingTokenRequestDTO, QueryListingsRequestDTO, RegisterRequestDTO, UploadListingFileRequestDTO {
    long requestId();
}
