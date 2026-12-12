package dtos;

public sealed interface Response extends Message permits GetBoughtNotesResponseDTO, BuyListingResponseDTO, CreateListingResponseDTO, DeleteListingResponseDTO, ErrorResponseDTO, GetWalletBalanceResponseDTO, LoginResponseDTO, LoginUsingTokenResponseDTO, QueryListingsResponseDTO, RegisterResponseDTO, UploadListingFileResponseDTO {
    long requestId();
}
