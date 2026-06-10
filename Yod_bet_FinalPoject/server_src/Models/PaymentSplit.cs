using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace DineMasterServer.Models
{
    public class PaymentSplit
    {
        public int Id { get; set; }

        [Required]
        public int PaymentId { get; set; }

        [Required]
        [Column(TypeName = "decimal(10, 2)")]
        public decimal Amount { get; set; }

        public int? GuestNumber { get; set; }

        [MaxLength(50)]
        public string? SplitType { get; set; } // Equal, ByItems, Custom

        public string? OrderItemIds { get; set; } // JSON array of item IDs for ByItems split

        // Navigation Properties
        public Payment? Payment { get; set; }
    }
}
