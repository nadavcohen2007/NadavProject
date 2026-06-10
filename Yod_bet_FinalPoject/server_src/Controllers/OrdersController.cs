using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using DineMasterServer.Data;
using DineMasterServer.Models;
using DineMasterServer.DTOs;
using System.Security.Claims;
using Microsoft.AspNetCore.Authorization;

namespace DineMasterServer.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class OrdersController : ControllerBase
    {
        private readonly AppDbContext _context;

        public OrdersController(AppDbContext context)
        {
            _context = context;
        }

        [HttpPost]
        [Authorize] // Requires JWT Token
        public async Task<ActionResult<Order>> PlaceOrder(CreateOrderDto request)
        {
            var userId = int.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);
            
            // Calculate Total Price
            decimal totalPrice = 0;
            var orderItems = new List<OrderItem>();

            foreach(var itemDto in request.Items)
            {
                var menuItem = await _context.MenuItems.FindAsync(itemDto.MenuItemId);
                if (menuItem == null) return BadRequest($"Item {itemDto.MenuItemId} not found");

                var orderItem = new OrderItem
                {
                    MenuItemId = menuItem.Id,
                    Quantity = itemDto.Quantity,
                    Note = itemDto.Note,
                    PriceAtOrder = menuItem.Price
                };
                
                totalPrice += menuItem.Price * itemDto.Quantity;
                orderItems.Add(orderItem);
            }

            var order = new Order
            {
                UserId = userId,
                TableNumber = request.TableNumber,
                TotalPrice = totalPrice,
                Status = "Pending",
                OrderItems = orderItems
            };

            _context.Orders.Add(order);
            await _context.SaveChangesAsync();

            return Ok(new { OrderId = order.Id, TotalPrice = order.TotalPrice, Status = order.Status });
        }

        [HttpGet]
        [Authorize]
        public async Task<ActionResult<List<Order>>> GetMyOrders()
        {
            var userIdStr = User.FindFirstValue(ClaimTypes.NameIdentifier);
            if(string.IsNullOrEmpty(userIdStr)) return Unauthorized();

            var userId = int.Parse(userIdStr);
            var role = User.FindFirstValue(ClaimTypes.Role);

            if (role == "Admin" || role == "Kitchen")
            {
                // Return all active orders for staff
                return await _context.Orders
                    .Include(o => o.OrderItems)
                    .ThenInclude(oi => oi.MenuItem)
                    .Where(o => o.Status != "Paid")
                    .OrderByDescending(o => o.CreatedAt)
                    .ToListAsync();
            }
            else
            {
                // Return only my orders
                return await _context.Orders
                    .Include(o => o.OrderItems)
                    .ThenInclude(oi => oi.MenuItem)
                    .Where(o => o.UserId == userId)
                    .OrderByDescending(o => o.CreatedAt)
                    .ToListAsync();
            }
        }
    }
}
