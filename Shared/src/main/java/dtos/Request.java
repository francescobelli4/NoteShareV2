package dtos;

public sealed interface Request extends Message permits BuyListingRequestDTO, CreateListingRequestDTO, DeleteListingRequestDTO, GetBoughtNotesRequestDTO, GetWalletBalanceRequestDTO, LoginRequestDTO, LoginUsingTokenRequestDTO, LogoutRequestDTO, QueryListingsRequestDTO, RegisterRequestDTO, ReportListingRequestDTO, ReviewListingRequestDTO, UploadListingFileRequestDTO {
    long requestId();
}
