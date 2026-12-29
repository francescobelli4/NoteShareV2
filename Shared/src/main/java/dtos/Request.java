package dtos;

public sealed interface Request extends Message permits AddClassNoteRequestDTO, BuyListingRequestDTO, ChangeUserRoleRequestDTO, CreateClassRequestDTO, CreateListingRequestDTO, DeleteClassNoteRequestDTO, DeleteClassRequestDTO, DeleteListingRequestDTO, GetBoughtNoteFileRequestDTO, GetBoughtNotesRequestDTO, GetClassDataRequestDTO, GetCreatedClassesRequestDTO, GetWalletBalanceRequestDTO, LoginRequestDTO, LoginUsingTokenRequestDTO, LogoutRequestDTO, ModeratorDeleteListingRequestDTO, QueryListingsRequestDTO, QueryReportedListingsRequestDTO, QueryUsersRequestDTO, RegisterRequestDTO, ReportListingRequestDTO, ReviewListingRequestDTO, UploadListingFileRequestDTO {
    long requestId();
}
