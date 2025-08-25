namespace FirebasePushApi.Interfaces;

public interface IPushNtfyService
{
    Task SendNotificationAsync(IEnumerable<string> tokens, string title, string body);
}
