package dtos;

public sealed interface Response extends Message permits BuyListingResponseDTO, ChangeUserRoleResponseDTO, CreateClassResponseDTO, CreateListingResponseDTO, DeleteClassResponseDTO, DeleteListingResponseDTO, ErrorResponseDTO, GetBoughtNoteFileResponseDTO, GetBoughtNotesResponseDTO, GetCreatedClassesResponseDTO, GetWalletBalanceResponseDTO, LoginResponseDTO, LoginUsingTokenResponseDTO, LogoutResponseDTO, ModeratorDeleteListingResponseDTO, QueryListingsResponseDTO, QueryReportedListingsResponseDTO, QueryUsersResponseDTO, RegisterResponseDTO, ReportListingResponseDTO, ReviewListingResponseDTO, UploadListingFileResponseDTO {
    long requestId();
}
