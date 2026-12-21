package dtos;

public sealed interface Response extends Message permits BuyListingResponseDTO, ChangeUserRoleResponseDTO, CreateListingResponseDTO, DeleteListingResponseDTO, ErrorResponseDTO, GetBoughtNoteFileResponseDTO, GetBoughtNotesResponseDTO, GetWalletBalanceResponseDTO, LoginResponseDTO, LoginUsingTokenResponseDTO, LogoutResponseDTO, QueryListingsResponseDTO, QueryUsersResponseDTO, RegisterResponseDTO, ReportListingResponseDTO, ReviewListingResponseDTO, UploadListingFileResponseDTO {
    long requestId();
}
