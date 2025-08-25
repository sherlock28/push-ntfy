using FirebaseAdmin;
using FirebaseAdmin.Messaging;
using Google.Apis.Auth.OAuth2;
using FirebasePushApi.Interfaces;

namespace FirebasePushApi.Services;

public class FcmService : IPushNtfyService
{
    private readonly FirebaseMessaging messaging;
    private readonly ILogger<FcmService> logger;

    public FcmService(IConfiguration config, ILogger<FcmService> logger)
    {
        this.logger = logger;
        var serviceAccountPath = config.GetValue<string>("Firebase:ServiceAccountPath");

        if (FirebaseApp.DefaultInstance == null)
        {
            logger.LogInformation("Initializing FirebaseApp with service account: {Path}", serviceAccountPath);
            FirebaseApp.Create(new AppOptions()
            {
                Credential = GoogleCredential.FromFile(serviceAccountPath)
            });
        }
            
        messaging = FirebaseMessaging.DefaultInstance;
    }

    public async Task SendNotificationAsync(IEnumerable<string> tokens, string title, string body)
    {
        var tokenList = tokens.ToList();
        logger.LogInformation("Sending notification to {Count} tokens. Title: {Title}", tokenList.Count, title);

        var message = new MulticastMessage
        {
            Notification = new Notification
            {
                Title = title,
                Body = body
            },
            Tokens = tokenList
        };

        var response = await messaging.SendEachForMulticastAsync(message);

        for (int i = 0; i < response.Responses.Count; i++)
        {
            var result = response.Responses[i];
            var token = tokenList[i];
            if (result.IsSuccess)
            {
                logger.LogInformation("Notification sent successfully to token: {Token}", token);
            }
            else
            {
                logger.LogWarning("Error sending to token: {Token}. Error: {Error}", token, result.Exception?.Message);
            }
        }
    }
}
