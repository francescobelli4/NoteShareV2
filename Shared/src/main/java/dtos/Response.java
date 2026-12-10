package dtos;

public sealed interface Response extends Message permits CreateListingResponseDTO, DeleteListingResponseDTO, ErrorResponseDTO, GetWalletBalanceResponseDTO, LoginResponseDTO, LoginUsingTokenResponseDTO, QueryListingsResponseDTO, RegisterResponseDTO, UploadListingFileResponseDTO {
    long requestId();
}
