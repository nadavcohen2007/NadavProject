using System.ComponentModel.DataAnnotations;

namespace DineMasterServer.Models
{
    public class RestaurantSetting
    {
        public int Id { get; set; }

        [Required]
        [MaxLength(100)]
        public string SettingKey { get; set; } = string.Empty;

        public string? SettingValue { get; set; }

        public DateTime UpdatedAt { get; set; } = DateTime.UtcNow;
    }
}
