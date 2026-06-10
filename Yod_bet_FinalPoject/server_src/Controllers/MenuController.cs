using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using DineMasterServer.Data;
using DineMasterServer.Models;

namespace DineMasterServer.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class MenuController : ControllerBase
    {
        private readonly AppDbContext _context;

        public MenuController(AppDbContext context)
        {
            _context = context;
        }

        [HttpGet("categories")]
        public async Task<ActionResult<List<Category>>> GetCategories()
        {
            return await _context.Categories.ToListAsync();
        }

        [HttpGet("items")]
        public async Task<ActionResult<List<MenuItem>>> GetMenuItems([FromQuery] int? categoryId)
        {
            var query = _context.MenuItems.AsQueryable();

            if (categoryId.HasValue)
            {
                query = query.Where(m => m.CategoryId == categoryId.Value);
            }

            return await query.ToListAsync();
        }
    }
}
