package dtos;

public sealed interface Response extends Message permits CreateListingResponseDTO, ErrorResponseDTO, GetWalletBalanceResponseDTO, LoginResponseDTO, LoginUsingTokenResponseDTO, QueryListingsResponseDTO, RegisterResponseDTO, UploadListingFileResponseDTO {
    long requestId();
}
