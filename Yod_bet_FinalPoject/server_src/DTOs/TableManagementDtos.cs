namespace DineMasterServer.DTOs
{
    // ============================================
    // TABLE DTOs
    // ============================================

    public class TableDto
    {
        public int Id { get; set; }
        public int TableNumber { get; set; }
        public int Capacity { get; set; }
        public string Status { get; set; } = "Available";
        public string Section { get; set; } = "Main";
        public int PositionX { get; set; }
        public int PositionY { get; set; }
        public int? ActiveOrderId { get; set; }
        public decimal? CurrentTotal { get; set; }
        public int? NumberOfGuests { get; set; }
    }

    public class CreateTableDto
    {
        public int TableNumber { get; set; }
        public int Capacity { get; set; }
        public string Section { get; set; } = "Main";
        public int PositionX { get; set; }
        public int PositionY { get; set; }
    }

    public class UpdateTableDto
    {
        public int? Capacity { get; set; }
        public string? Section { get; set; }
        public int? PositionX { get; set; }
        public int? PositionY { get; set; }
    }

    // ============================================
    // ORDER DTOs
    // ============================================

    public class CreateOrderDto
    {
        public int TableId { get; set; }
        public int NumberOfGuests { get; set; }
        public List<AddOrderItemDto>? InitialItems { get; set; }
    }

    public class AddOrderItemDto
    {
        public int MenuItemId { get; set; }
        public int Quantity { get; set; }
        public string? Note { get; set; }
        public List<int>? ModifierIds { get; set; }
        public int? GuestNumber { get; set; }
    }

    public class UpdateOrderItemDto
    {
        public int? Quantity { get; set; }
        public string? Note { get; set; }
        public int? GuestNumber { get; set; }
    }

    public class OrderSummaryDto
    {
        public int Id { get; set; }
        public string OrderNumber { get; set; } = string.Empty;
        public int? TableId { get; set; }
        public int? TableNumber { get; set; }
        public string Status { get; set; } = "Open";
        public decimal TotalPrice { get; set; }
        public int NumberOfItems { get; set; }
        public DateTime CreatedAt { get; set; }
    }

    public class OrderDetailDto
    {
        public int Id { get; set; }
        public string OrderNumber { get; set; } = string.Empty;
        public int? TableId { get; set; }
        public int? NumberOfGuests { get; set; }
        public string Status { get; set; } = "Open";
        public decimal Subtotal { get; set; }
        public decimal DiscountAmount { get; set; }
        public decimal TaxAmount { get; set; }
        public decimal TotalPrice { get; set; }
        public DateTime CreatedAt { get; set; }
        public List<OrderItemDetailDto> Items { get; set; } = new List<OrderItemDetailDto>();
    }

    public class OrderItemDetailDto
    {
        public int Id { get; set; }
        public int MenuItemId { get; set; }
        public string MenuItemName { get; set; } = string.Empty;
        public int Quantity { get; set; }
        public string? Note { get; set; }
        public decimal PriceAtOrder { get; set; }
        public string KitchenStatus { get; set; } = "Pending";
        public int? GuestNumber { get; set; }
        public List<ModifierDto> Modifiers { get; set; } = new List<ModifierDto>();
    }

    public class ModifierDto
    {
        public int Id { get; set; }
        public string Name { get; set; } = string.Empty;
        public decimal PriceAdjustment { get; set; }
    }

    // ============================================
    // PAYMENT DTOs
    // ============================================

    public class ProcessPaymentDto
    {
        public int OrderId { get; set; }
        public string PaymentMethod { get; set; } = "Cash";
        public decimal Amount { get; set; }
        public decimal TipAmount { get; set; }
    }

    public class SplitPaymentDto
    {
        public int OrderId { get; set; }
        public string SplitType { get; set; } = "Equal"; // Equal, ByItems, Custom
        public List<PaymentSplitDetailDto> Splits { get; set; } = new List<PaymentSplitDetailDto>();
    }

    public class PaymentSplitDetailDto
    {
        public decimal Amount { get; set; }
        public int? GuestNumber { get; set; }
        public List<int>? OrderItemIds { get; set; }
        public string PaymentMethod { get; set; } = "Cash";
        public decimal TipAmount { get; set; }
    }

    public class PaymentResultDto
    {
        public int PaymentId { get; set; }
        public bool Success { get; set; }
        public string Message { get; set; } = string.Empty;
        public decimal AmountPaid { get; set; }
    }

    public class ReceiptDto
    {
        public string OrderNumber { get; set; } = string.Empty;
        public int? TableNumber { get; set; }
        public DateTime OrderDate { get; set; }
        public List<ReceiptItemDto> Items { get; set; } = new List<ReceiptItemDto>();
        public decimal Subtotal { get; set; }
        public decimal TaxAmount { get; set; }
        public decimal TotalAmount { get; set; }
        public List<ReceiptPaymentDto> Payments { get; set; } = new List<ReceiptPaymentDto>();
    }

    public class ReceiptItemDto
    {
        public string Name { get; set; } = string.Empty;
        public int Quantity { get; set; }
        public decimal Price { get; set; }
        public decimal Total { get; set; }
        public List<string> Modifiers { get; set; } = new List<string>();
    }

    public class ReceiptPaymentDto
    {
        public string Method { get; set; } = string.Empty;
        public decimal Amount { get; set; }
        public decimal Tip { get; set; }
    }
}
