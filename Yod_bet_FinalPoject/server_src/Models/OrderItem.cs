using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace DineMasterServer.Models
{
    public class OrderItem
    {
        public int Id { get; set; }

        public int OrderId { get; set; }

        public int MenuItemId { get; set; }

        public int Quantity { get; set; }

        public string? Note { get; set; } // e.g. "No onions"

        [Column(TypeName = "decimal(10, 2)")]
        public decimal PriceAtOrder { get; set; }

        [MaxLength(50)]
        public string KitchenStatus { get; set; } = "Pending"; // Pending, Sent, Preparing, Ready, Served

        public DateTime? SentToKitchenAt { get; set; }

        public DateTime? ReadyAt { get; set; }

        public int? GuestNumber { get; set; } // For bill splitting

        // Navigation Properties
        public Order? Order { get; set; }
        public MenuItem? MenuItem { get; set; }
        public List<OrderItemModifier> OrderItemModifiers { get; set; } = new List<OrderItemModifier>();
    }
}
