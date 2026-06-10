using Microsoft.EntityFrameworkCore;
using DineMasterServer.Models;

namespace DineMasterServer.Data
{
    public class AppDbContext : DbContext
    {
        public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

        // Existing DbSets
        public DbSet<User> Users { get; set; }
        public DbSet<Category> Categories { get; set; }
        public DbSet<MenuItem> MenuItems { get; set; }
        public DbSet<Order> Orders { get; set; }
        public DbSet<OrderItem> OrderItems { get; set; }

        // New DbSets for Table Management
        public DbSet<Table> Tables { get; set; }
        public DbSet<ItemModifier> ItemModifiers { get; set; }
        public DbSet<OrderItemModifier> OrderItemModifiers { get; set; }
        public DbSet<Payment> Payments { get; set; }
        public DbSet<PaymentSplit> PaymentSplits { get; set; }
        public DbSet<RestaurantSetting> RestaurantSettings { get; set; }

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            base.OnModelCreating(modelBuilder);

            // Configure Relationships
            modelBuilder.Entity<User>()
                .HasIndex(u => u.Email)
                .IsUnique();

            // Table configuration
            modelBuilder.Entity<Table>()
                .HasIndex(t => t.TableNumber)
                .IsUnique();

            // Order configuration
            modelBuilder.Entity<Order>()
                .HasIndex(o => o.OrderNumber)
                .IsUnique();

            modelBuilder.Entity<Order>()
                .HasOne(o => o.Table)
                .WithMany(t => t.Orders)
                .HasForeignKey(o => o.TableId)
                .OnDelete(DeleteBehavior.SetNull);

            // RestaurantSetting configuration
            modelBuilder.Entity<RestaurantSetting>()
                .HasIndex(s => s.SettingKey)
                .IsUnique();

            // Payment configuration
            modelBuilder.Entity<Payment>()
                .HasOne(p => p.ProcessedByUser)
                .WithMany()
                .HasForeignKey(p => p.ProcessedBy)
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}
