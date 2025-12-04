// MongoDB initialization script for redemption catalog
db = db.getSiblingDB('loyalty_program_db');

// Insert sample catalog items
db.redemption_catalog.insertMany([
    {
        catalogItemId: "ITEM-001",
        name: "$10 Gift Card",
        description: "Redeem for a $10 gift card at participating retailers",
        category: "Gift Cards",
        pointsCost: 1000.0,
        imageUrl: "https://example.com/images/gift-card-10.jpg",
        available: true,
        stockQuantity: 1000
    },
    {
        catalogItemId: "ITEM-002",
        name: "$25 Gift Card",
        description: "Redeem for a $25 gift card at participating retailers",
        category: "Gift Cards",
        pointsCost: 2500.0,
        imageUrl: "https://example.com/images/gift-card-25.jpg",
        available: true,
        stockQuantity: 500
    },
    {
        catalogItemId: "ITEM-003",
        name: "$50 Gift Card",
        description: "Redeem for a $50 gift card at participating retailers",
        category: "Gift Cards",
        pointsCost: 5000.0,
        imageUrl: "https://example.com/images/gift-card-50.jpg",
        available: true,
        stockQuantity: 250
    },
    {
        catalogItemId: "ITEM-004",
        name: "Free Coffee",
        description: "Redeem for a free coffee at participating cafes",
        category: "Food & Beverage",
        pointsCost: 500.0,
        imageUrl: "https://example.com/images/coffee.jpg",
        available: true,
        stockQuantity: 2000
    },
    {
        catalogItemId: "ITEM-005",
        name: "Movie Ticket",
        description: "Redeem for a movie ticket at participating theaters",
        category: "Entertainment",
        pointsCost: 1500.0,
        imageUrl: "https://example.com/images/movie-ticket.jpg",
        available: true,
        stockQuantity: 300
    },
    {
        catalogItemId: "ITEM-006",
        name: "Premium Subscription (1 Month)",
        description: "One month of premium subscription service",
        category: "Subscriptions",
        pointsCost: 3000.0,
        imageUrl: "https://example.com/images/premium-sub.jpg",
        available: true,
        stockQuantity: 100
    },
    {
        catalogItemId: "ITEM-007",
        name: "Cashback $20",
        description: "$20 cashback to your account",
        category: "Cashback",
        pointsCost: 2000.0,
        imageUrl: "https://example.com/images/cashback.jpg",
        available: true,
        stockQuantity: 500
    },
    {
        catalogItemId: "ITEM-008",
        name: "Charity Donation $50",
        description: "$50 donation to charity of your choice",
        category: "Charity",
        pointsCost: 5000.0,
        imageUrl: "https://example.com/images/charity.jpg",
        available: true,
        stockQuantity: 1000
    }
]);

print("Redemption catalog created successfully!");
