using Microsoft.AspNetCore.Mvc;
using FirebasePushApi.Dtos;
using FirebasePushApi.Entities;
using FirebasePushApi.Persistence;

namespace FirebasePushApi.Controllers;

[Route("api/[controller]")]
[ApiController]
public class UsersController(AppDbContext dbContext, ILogger<NotificationsController> logger) : ControllerBase
{
    [HttpPost]
    public async Task<IActionResult> CreateUser([FromBody] CreateUserDto userDto)
    {
        logger.LogInformation("Creating a new user with params: {@User}", userDto);

        var user = new User {
            Id = Guid.CreateVersion7(),
            Username = userDto.Username
        };
        dbContext.Users.Add(user);
        await dbContext.SaveChangesAsync();

        logger.LogInformation("User created successfully with ID: {UserId}", user.Id);

        return CreatedAtAction(nameof(GetUserById), new { id = user.Id }, user);
    }

    [HttpDelete("{id:guid}")]
    public async Task<IActionResult> DeleteUser(Guid id)
    {
        logger.LogInformation("Attempting to delete user with ID: {UserId}", id);

        var user = await dbContext.Users.FindAsync(id);
        if (user == null)
        {
            return NotFound("User not found");
        }

        dbContext.Users.Remove(user);
        await  dbContext.SaveChangesAsync();

        logger.LogInformation("User with ID {UserId} deleted successfully", id);

        return NoContent();
    }

    [HttpGet("{id:guid}")]
    public async Task<IActionResult> GetUserById(Guid id)
    {
        var user = await dbContext.Users.FindAsync(id);
        if (user == null)
        {
            logger.LogWarning("User with ID {UserId} not found", id);
            return NotFound();
        }

        return Ok(user);
    }
}
