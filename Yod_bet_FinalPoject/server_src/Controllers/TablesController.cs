using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.Authorization;
using DineMasterServer.Data;
using DineMasterServer.Models;
using DineMasterServer.DTOs;

namespace DineMasterServer.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize]
    public class TablesController : ControllerBase
    {
        private readonly AppDbContext _context;

        public TablesController(AppDbContext context)
        {
            _context = context;
        }

        // GET: api/tables
        // Get all tables with their current status
        [HttpGet]
        public async Task<ActionResult<List<TableDto>>> GetTables()
        {
            var tables = await _context.Tables
                .Where(t => t.IsActive)
                .OrderBy(t => t.TableNumber)
                .ToListAsync();

            var tableDtos = new List<TableDto>();

            foreach (var table in tables)
            {
                // Get active order for this table
                var activeOrder = await _context.Orders
                    .Where(o => o.TableId == table.Id && o.Status != "Closed" && o.Status != "Cancelled")
                    .FirstOrDefaultAsync();

                tableDtos.Add(new TableDto
                {
                    Id = table.Id,
                    TableNumber = table.TableNumber,
                    Capacity = table.Capacity,
                    Status = table.Status,
                    Section = table.Section,
                    PositionX = table.PositionX,
                    PositionY = table.PositionY,
                    ActiveOrderId = activeOrder?.Id,
                    CurrentTotal = activeOrder?.TotalPrice,
                    NumberOfGuests = activeOrder?.NumberOfGuests
                });
            }

            return Ok(tableDtos);
        }

        // GET: api/tables/5
        // Get specific table with details
        [HttpGet("{id}")]
        public async Task<ActionResult<TableDto>> GetTable(int id)
        {
            var table = await _context.Tables.FindAsync(id);

            if (table == null || !table.IsActive)
            {
                return NotFound();
            }

            var activeOrder = await _context.Orders
                .Where(o => o.TableId == table.Id && o.Status != "Closed" && o.Status != "Cancelled")
                .FirstOrDefaultAsync();

            var tableDto = new TableDto
            {
                Id = table.Id,
                TableNumber = table.TableNumber,
                Capacity = table.Capacity,
                Status = table.Status,
                Section = table.Section,
                PositionX = table.PositionX,
                PositionY = table.PositionY,
                ActiveOrderId = activeOrder?.Id,
                CurrentTotal = activeOrder?.TotalPrice,
                NumberOfGuests = activeOrder?.NumberOfGuests
            };

            return Ok(tableDto);
        }

        // POST: api/tables
        // Create new table (Admin only)
        [HttpPost]
        [Authorize(Roles = "Admin")]
        public async Task<ActionResult<Table>> CreateTable(CreateTableDto dto)
        {
            // Check if table number already exists
            if (await _context.Tables.AnyAsync(t => t.TableNumber == dto.TableNumber))
            {
                return BadRequest("Table number already exists");
            }

            var table = new Table
            {
                TableNumber = dto.TableNumber,
                Capacity = dto.Capacity,
                Section = dto.Section,
                PositionX = dto.PositionX,
                PositionY = dto.PositionY,
                Status = "Available"
            };

            _context.Tables.Add(table);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetTable), new { id = table.Id }, table);
        }

        // PUT: api/tables/5
        // Update table details (Admin/Manager only)
        [HttpPut("{id}")]
        [Authorize(Roles = "Admin,Manager")]
        public async Task<ActionResult> UpdateTable(int id, UpdateTableDto dto)
        {
            var table = await _context.Tables.FindAsync(id);

            if (table == null)
            {
                return NotFound();
            }

            // Update only provided fields
            if (dto.Capacity.HasValue)
                table.Capacity = dto.Capacity.Value;

            if (!string.IsNullOrEmpty(dto.Section))
                table.Section = dto.Section;

            if (dto.PositionX.HasValue)
                table.PositionX = dto.PositionX.Value;

            if (dto.PositionY.HasValue)
                table.PositionY = dto.PositionY.Value;

            await _context.SaveChangesAsync();

            return NoContent();
        }

        // PUT: api/tables/5/status
        // Update table status
        [HttpPut("{id}/status")]
        public async Task<ActionResult> UpdateTableStatus(int id, [FromBody] string status)
        {
            var table = await _context.Tables.FindAsync(id);

            if (table == null)
            {
                return NotFound();
            }

            // Validate status
            var validStatuses = new[] { "Available", "Occupied", "Reserved", "NeedsCleaning" };
            if (!validStatuses.Contains(status))
            {
                return BadRequest("Invalid status");
            }

            table.Status = status;
            await _context.SaveChangesAsync();

            // TODO: Broadcast via SignalR
            // await _hubContext.Clients.All.SendAsync("TableUpdated", table);

            return NoContent();
        }

        // DELETE: api/tables/5
        // Soft delete table (Admin only)
        [HttpDelete("{id}")]
        [Authorize(Roles = "Admin")]
        public async Task<ActionResult> DeleteTable(int id)
        {
            var table = await _context.Tables.FindAsync(id);

            if (table == null)
            {
                return NotFound();
            }

            // Check if table has active orders
            var hasActiveOrders = await _context.Orders
                .AnyAsync(o => o.TableId == id && o.Status != "Closed" && o.Status != "Cancelled");

            if (hasActiveOrders)
            {
                return BadRequest("Cannot delete table with active orders");
            }

            // Soft delete
            table.IsActive = false;
            await _context.SaveChangesAsync();

            return NoContent();
        }

        // GET: api/tables/sections
        // Get list of all sections
        [HttpGet("sections")]
        public async Task<ActionResult<List<string>>> GetSections()
        {
            var sections = await _context.Tables
                .Where(t => t.IsActive)
                .Select(t => t.Section)
                .Distinct()
                .ToListAsync();

            return Ok(sections);
        }
    }
}
