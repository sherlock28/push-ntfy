using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using FirebasePushApi.Dtos;
using FirebasePushApi.Entities;
using FirebasePushApi.Interfaces;
using FirebasePushApi.Persistence;

namespace FirebasePushApi.Controllers;

[ApiController]
[Route("api/[controller]")]
public class NotificationsController(AppDbContext dbContext, IPushNtfyService pushNtfyService, ILogger<NotificationsController> logger) : ControllerBase
{
    // POST /api/notifications/register-token
    [HttpPost("register-token")]
    public async Task<IActionResult> RegisterToken([FromBody] TokenRequestDto req)
    {
        logger.LogInformation("Registering device token for UserId: {UserId}", req.UserId);

        var user = await dbContext.Users.Include(u => u.Tokens)
                                  .FirstOrDefaultAsync(u => u.Id == req.UserId);

        if (user == null)
        {
            return NotFound(new
            {
                success = false,
                message = "User not found",
                userId = req.UserId
            });
        }

        if (!user.Tokens.Any(t => t.Token == req.DeviceToken))
        {
            var deviceToken = new DeviceToken
            {
                Id = Guid.CreateVersion7(),
                Token = req.DeviceToken,
                UserId = req.UserId
            };

            dbContext.DeviceTokens.Add(deviceToken);

            LogChangeTrackerInfo();

            await dbContext.SaveChangesAsync();
        }

        return Ok(new
        {
            success = true,
            message = "Token registered",
            userId = req.UserId,
            deviceToken = req.DeviceToken
        });
    }

    // POST /api/notifications/send
    [HttpPost("send")]
    public async Task<IActionResult> SendMessage([FromBody] MessageRequestDto req)
    {
        logger.LogInformation("Sending notification to UserId: {UserId} with Title: {Title}", req.UserId, req.Title);

        var tokens = await dbContext.DeviceTokens
            .Where(t => t.UserId == req.UserId)
            .Select(t => t.Token)
            .ToListAsync();

        if (!tokens.Any())
        {
            logger.LogWarning("No device tokens found for UserId: {UserId}", req.UserId);
            return NotFound("No tokens found for user");
        }

        await pushNtfyService.SendNotificationAsync(tokens, req.Title, req.Body);

        return Ok(new
        {
            success = true,
            message = "Notification sent",
            userId = req.UserId,
            sentTokens = tokens
        });
    }

    private void LogChangeTrackerInfo()
    {
        dbContext.ChangeTracker.DetectChanges();
        foreach (var entry in dbContext.ChangeTracker.Entries())
        {
            logger.LogDebug($"Entity: {entry.Entity.GetType().Name}, State: {entry.State}");
        }
    }
}
