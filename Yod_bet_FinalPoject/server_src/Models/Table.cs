using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace DineMasterServer.Models
{
    public class Table
    {
        public int Id { get; set; }

        [Required]
        public int TableNumber { get; set; }

        [Required]
        public int Capacity { get; set; }

        [Required]
        [MaxLength(50)]
        public string Status { get; set; } = "Available"; // Available, Occupied, Reserved, NeedsCleaning

        public int PositionX { get; set; } = 0; // For floor plan visualization

        public int PositionY { get; set; } = 0;

        [MaxLength(100)]
        public string Section { get; set; } = "Main"; // Indoor, Outdoor, VIP, etc.

        public bool IsActive { get; set; } = true;

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;

        // Navigation Properties
        public List<Order> Orders { get; set; } = new List<Order>();
    }
}
