package dtos;

public sealed interface Response extends Message permits BuyListingResponseDTO, CreateListingResponseDTO, DeleteListingResponseDTO, ErrorResponseDTO, GetBoughtNoteFileResponseDTO, GetBoughtNotesResponseDTO, GetWalletBalanceResponseDTO, LoginResponseDTO, LoginUsingTokenResponseDTO, LogoutResponseDTO, QueryListingsResponseDTO, RegisterResponseDTO, ReportListingResponseDTO, ReviewListingResponseDTO, UploadListingFileResponseDTO {
    long requestId();
}
