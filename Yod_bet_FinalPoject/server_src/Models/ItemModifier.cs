using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace DineMasterServer.Models
{
    public class ItemModifier
    {
        public int Id { get; set; }

        [Required]
        public int MenuItemId { get; set; }

        [Required]
        [MaxLength(100)]
        public string Name { get; set; } = string.Empty; // e.g., "Extra Cheese", "No Onions"

        [Column(TypeName = "decimal(10, 2)")]
        public decimal PriceAdjustment { get; set; } = 0;

        [MaxLength(50)]
        public string ModifierType { get; set; } = "Addition"; // Addition, Removal, Substitution

        public bool IsActive { get; set; } = true;

        // Navigation Properties
        public MenuItem? MenuItem { get; set; }
        public List<OrderItemModifier> OrderItemModifiers { get; set; } = new List<OrderItemModifier>();
    }
}
