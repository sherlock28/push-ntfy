namespace FirebasePushApi.Dtos;

public class TokenRequestDto
{
    public Guid UserId { get; set; }
    public string DeviceToken { get; set; } = string.Empty;
}
