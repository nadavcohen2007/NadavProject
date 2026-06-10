using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace DineMasterServer.Models
{
    public class OrderItemModifier
    {
        public int Id { get; set; }

        [Required]
        public int OrderItemId { get; set; }

        [Required]
        public int ModifierId { get; set; }

        [Column(TypeName = "decimal(10, 2)")]
        public decimal PriceAdjustment { get; set; } = 0;

        // Navigation Properties
        public OrderItem? OrderItem { get; set; }
        public ItemModifier? Modifier { get; set; }
    }
}
