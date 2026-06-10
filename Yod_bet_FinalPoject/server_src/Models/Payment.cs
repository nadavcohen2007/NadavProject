using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace DineMasterServer.Models
{
    public class Payment
    {
        public int Id { get; set; }

        [Required]
        public int OrderId { get; set; }

        [Required]
        [MaxLength(50)]
        public string PaymentMethod { get; set; } = "Cash"; // Cash, CreditCard, DebitCard, DigitalWallet, Other

        [Required]
        [Column(TypeName = "decimal(10, 2)")]
        public decimal Amount { get; set; }

        [Column(TypeName = "decimal(10, 2)")]
        public decimal TipAmount { get; set; } = 0;

        [MaxLength(200)]
        public string? TransactionId { get; set; } // For card payments

        public int ProcessedBy { get; set; } // User ID who processed payment

        public DateTime ProcessedAt { get; set; } = DateTime.UtcNow;

        [MaxLength(50)]
        public string Status { get; set; } = "Completed"; // Pending, Completed, Failed, Refunded

        // Navigation Properties
        public Order? Order { get; set; }
        public User? ProcessedByUser { get; set; }
        public List<PaymentSplit> PaymentSplits { get; set; } = new List<PaymentSplit>();
    }
}
