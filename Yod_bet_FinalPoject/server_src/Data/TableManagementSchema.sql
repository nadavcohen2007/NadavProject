-- ============================================
-- RESTAURANT TABLE MANAGEMENT SYSTEM
-- Database Schema - Phase 1
-- ============================================

USE DineMasterDB;
GO

-- ============================================
-- RESTAURANT CONFIGURATION
-- ============================================

CREATE TABLE RestaurantSettings (
    Id INT PRIMARY KEY IDENTITY,
    SettingKey NVARCHAR(100) UNIQUE NOT NULL,
    SettingValue NVARCHAR(MAX),
    UpdatedAt DATETIME2 DEFAULT GETDATE()
);

-- ============================================
-- ENHANCED TABLES
-- ============================================

-- Drop existing Tables if needed (careful in production!)
-- DROP TABLE IF EXISTS Tables;

-- Recreate with new fields
CREATE TABLE TablesNew (
    Id INT PRIMARY KEY IDENTITY,
    TableNumber INT NOT NULL UNIQUE,
    Capacity INT NOT NULL,
    Status NVARCHAR(50) DEFAULT 'Available',
    PositionX INT DEFAULT 0, -- For floor plan
    PositionY INT DEFAULT 0,
    Section NVARCHAR(100) DEFAULT 'Main', -- e.g., "Indoor", "Outdoor", "VIP"
    IsActive BIT DEFAULT 1,
    CreatedAt DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT CK_Table_Status CHECK (Status IN ('Available', 'Occupied', 'Reserved', 'NeedsCleaning'))
);

-- ============================================
-- ITEM MODIFIERS
-- ============================================

CREATE TABLE ItemModifiers (
    Id INT PRIMARY KEY IDENTITY,
    MenuItemId INT FOREIGN KEY REFERENCES MenuItems(Id) ON DELETE CASCADE,
    Name NVARCHAR(100) NOT NULL, -- e.g., "Extra Cheese", "No Onions"
    PriceAdjustment DECIMAL(10,2) DEFAULT 0,
    ModifierType NVARCHAR(50) DEFAULT 'Addition', -- 'Addition', 'Removal', 'Substitution'
    IsActive BIT DEFAULT 1
);

-- ============================================
-- ENHANCED ORDERS
-- ============================================

-- Add new columns to existing Orders table
ALTER TABLE Orders ADD OrderNumber NVARCHAR(50);
ALTER TABLE Orders ADD NumberOfGuests INT;
ALTER TABLE Orders ADD Subtotal DECIMAL(10,2) DEFAULT 0;
ALTER TABLE Orders ADD DiscountAmount DECIMAL(10,2) DEFAULT 0;
ALTER TABLE Orders ADD TaxAmount DECIMAL(10,2) DEFAULT 0;

-- Make sure we have unique order numbers
CREATE UNIQUE INDEX IX_Orders_OrderNumber ON Orders(OrderNumber) WHERE OrderNumber IS NOT NULL;

-- ============================================
-- ENHANCED ORDER ITEMS
-- ============================================

-- Add kitchen tracking to OrderItems
ALTER TABLE OrderItems ADD KitchenStatus NVARCHAR(50) DEFAULT 'Pending';
ALTER TABLE OrderItems ADD SentToKitchenAt DATETIME2;
ALTER TABLE OrderItems ADD ReadyAt DATETIME2;
ALTER TABLE OrderItems ADD GuestNumber INT; -- For bill splitting

-- Add constraint
ALTER TABLE OrderItems ADD CONSTRAINT CK_Kitchen_Status 
    CHECK (KitchenStatus IN ('Pending', 'Sent', 'Preparing', 'Ready', 'Served'));

-- ============================================
-- ORDER ITEM MODIFIERS (Junction Table)
-- ============================================

CREATE TABLE OrderItemModifiers (
    Id INT PRIMARY KEY IDENTITY,
    OrderItemId INT FOREIGN KEY REFERENCES OrderItems(Id) ON DELETE CASCADE,
    ModifierId INT FOREIGN KEY REFERENCES ItemModifiers(Id),
    PriceAdjustment DECIMAL(10,2) DEFAULT 0
);

-- ============================================
-- PAYMENT SYSTEM
-- ============================================

CREATE TABLE Payments (
    Id INT PRIMARY KEY IDENTITY,
    OrderId INT FOREIGN KEY REFERENCES Orders(Id),
    PaymentMethod NVARCHAR(50) NOT NULL,
    Amount DECIMAL(10,2) NOT NULL,
    TipAmount DECIMAL(10,2) DEFAULT 0,
    TransactionId NVARCHAR(200), -- For card payments
    ProcessedBy INT FOREIGN KEY REFERENCES Users(Id),
    ProcessedAt DATETIME2 DEFAULT GETDATE(),
    Status NVARCHAR(50) DEFAULT 'Completed',
    CONSTRAINT CK_Payment_Method CHECK (PaymentMethod IN ('Cash', 'CreditCard', 'DebitCard', 'DigitalWallet', 'Other')),
    CONSTRAINT CK_Payment_Status CHECK (Status IN ('Pending', 'Completed', 'Failed', 'Refunded'))
);

CREATE TABLE PaymentSplits (
    Id INT PRIMARY KEY IDENTITY,
    PaymentId INT FOREIGN KEY REFERENCES Payments(Id) ON DELETE CASCADE,
    Amount DECIMAL(10,2) NOT NULL,
    GuestNumber INT,
    SplitType NVARCHAR(50), -- 'Equal', 'ByItems', 'Custom'
    OrderItemIds NVARCHAR(MAX) -- JSON array of item IDs
);

-- ============================================
-- AUDIT LOGGING
-- ============================================

CREATE TABLE AuditLog (
    Id INT PRIMARY KEY IDENTITY,
    UserId INT FOREIGN KEY REFERENCES Users(Id),
    Action NVARCHAR(100) NOT NULL,
    EntityType NVARCHAR(100),
    EntityId INT,
    OldValue NVARCHAR(MAX),
    NewValue NVARCHAR(MAX),
    Timestamp DATETIME2 DEFAULT GETDATE()
);

-- ============================================
-- INDEXES FOR PERFORMANCE
-- ============================================

CREATE INDEX IX_Orders_TableId ON Orders(TableId);
CREATE INDEX IX_Orders_Status ON Orders(Status);
CREATE INDEX IX_Orders_CreatedAt ON Orders(CreatedAt);
CREATE INDEX IX_OrderItems_OrderId ON OrderItems(OrderId);
CREATE INDEX IX_OrderItems_KitchenStatus ON OrderItems(KitchenStatus);
CREATE INDEX IX_Payments_OrderId ON Payments(OrderId);
CREATE INDEX IX_ItemModifiers_MenuItemId ON ItemModifiers(MenuItemId);

-- ============================================
-- SEED DATA
-- ============================================

-- Restaurant Settings
INSERT INTO RestaurantSettings (SettingKey, SettingValue) VALUES
('TableCount', '20'),
('TaxRate', '0.17'), -- 17% VAT
('DefaultTipPercentage', '0.10'),
('CurrencySymbol', '₪'),
('RestaurantName', 'Yod Bet Restaurant'),
('MaxGuestsPerTable', '8');

-- Create 20 tables with positions
DECLARE @i INT = 1;
WHILE @i <= 20
BEGIN
    INSERT INTO TablesNew (TableNumber, Capacity, Section, PositionX, PositionY)
    VALUES (
        @i,
        CASE 
            WHEN @i % 3 = 0 THEN 6 
            WHEN @i % 2 = 0 THEN 4 
            ELSE 2 
        END,
        CASE 
            WHEN @i <= 10 THEN 'Indoor' 
            WHEN @i <= 15 THEN 'Outdoor'
            ELSE 'VIP' 
        END,
        (@i % 5) * 150 + 50,  -- X position
        ((@i - 1) / 5) * 150 + 50  -- Y position
    );
    SET @i = @i + 1;
END

-- Sample modifiers for existing menu items
-- (Assuming you have menu items already)
DECLARE @pizzaId INT = (SELECT TOP 1 Id FROM MenuItems WHERE Name LIKE '%Pizza%');
DECLARE @burgerId INT = (SELECT TOP 1 Id FROM MenuItems WHERE Name LIKE '%Burger%');

IF @pizzaId IS NOT NULL
BEGIN
    INSERT INTO ItemModifiers (MenuItemId, Name, PriceAdjustment, ModifierType) VALUES
    (@pizzaId, 'Extra Cheese', 5.00, 'Addition'),
    (@pizzaId, 'Extra Olives', 3.00, 'Addition'),
    (@pizzaId, 'No Onions', 0.00, 'Removal'),
    (@pizzaId, 'Gluten Free Base', 8.00, 'Substitution');
END

IF @burgerId IS NOT NULL
BEGIN
    INSERT INTO ItemModifiers (MenuItemId, Name, PriceAdjustment, ModifierType) VALUES
    (@burgerId, 'Extra Patty', 12.00, 'Addition'),
    (@burgerId, 'No Pickles', 0.00, 'Removal'),
    (@burgerId, 'Add Bacon', 8.00, 'Addition'),
    (@burgerId, 'Lettuce Wrap', 0.00, 'Substitution');
END

GO

-- ============================================
-- MIGRATION: Copy data from old Tables to TablesNew
-- ============================================

-- If you have existing tables, copy the data
-- INSERT INTO TablesNew (TableNumber, Capacity, Status, IsActive)
-- SELECT TableNumber, Capacity, Status, IsActive FROM Tables;

-- Then rename tables
-- EXEC sp_rename 'Tables', 'Tables_Old';
-- EXEC sp_rename 'TablesNew', 'Tables';

PRINT 'Database schema created successfully!';
