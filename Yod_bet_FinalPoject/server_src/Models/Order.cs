using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace DineMasterServer.Models
{
    public class Order
    {
        public int Id { get; set; }

        public int UserId { get; set; }

        [MaxLength(50)]
        public string? OrderNumber { get; set; } // e.g., "ORD-20260214-001"

        public int? TableId { get; set; } // Foreign key to Tables

        public int? TableNumber { get; set; } // Deprecated - use TableId instead

        public int? NumberOfGuests { get; set; }

        [Required]
        [MaxLength(50)]
        public string Status { get; set; } = "Open"; // Open, Preparing, Ready, Served, Closed, Cancelled

        [Column(TypeName = "decimal(10, 2)")]
        public decimal Subtotal { get; set; } = 0;

        [Column(TypeName = "decimal(10, 2)")]
        public decimal DiscountAmount { get; set; } = 0;

        [Column(TypeName = "decimal(10, 2)")]
        public decimal TaxAmount { get; set; } = 0;

        [Column(TypeName = "decimal(10, 2)")]
        public decimal TotalPrice { get; set; } = 0;

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;

        public DateTime? ClosedAt { get; set; }

        // Navigation Properties
        public User? User { get; set; }
        public Table? Table { get; set; }
        public List<OrderItem> OrderItems { get; set; } = new List<OrderItem>();
        public List<Payment> Payments { get; set; } = new List<Payment>();
    }
}
