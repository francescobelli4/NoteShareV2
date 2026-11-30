package dtos;

public sealed interface Response extends Message permits CreateListingResponseDTO, ErrorResponseDTO, GetWalletBalanceResponseDTO, LoginResponseDTO, LoginUsingTokenResponseDTO, RegisterResponseDTO, UploadListingFileResponseDTO {
    long requestId();
}
