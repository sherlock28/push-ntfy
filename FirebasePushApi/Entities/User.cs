namespace FirebasePushApi.Entities;

public class User
{
    public Guid Id { get; set; }
    public string Username { get; set; } = string.Empty;
    public ICollection<DeviceToken> Tokens { get; set; } = new List<DeviceToken>();
}
