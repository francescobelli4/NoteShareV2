package dtos;

public sealed interface Response extends Message permits BuyListingResponseDTO, CreateListingResponseDTO, DeleteListingResponseDTO, ErrorResponseDTO, GetBoughtNotesResponseDTO, GetWalletBalanceResponseDTO, LoginResponseDTO, LoginUsingTokenResponseDTO, QueryListingsResponseDTO, RegisterResponseDTO, ReportListingResponseDTO, ReviewListingResponseDTO, UploadListingFileResponseDTO {
    long requestId();
}
