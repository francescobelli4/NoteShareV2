package dtos;

public sealed interface Request extends Message permits BuyListingRequestDTO, ChangeUserRoleRequestDTO, CreateListingRequestDTO, DeleteListingRequestDTO, GetBoughtNoteFileRequestDTO, GetBoughtNotesRequestDTO, GetWalletBalanceRequestDTO, LoginRequestDTO, LoginUsingTokenRequestDTO, LogoutRequestDTO, QueryListingsRequestDTO, QueryUsersRequestDTO, RegisterRequestDTO, ReportListingRequestDTO, ReviewListingRequestDTO, UploadListingFileRequestDTO {
    long requestId();
}
