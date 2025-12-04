// MongoDB initialization script for sample customers
db = db.getSiblingDB('loyalty_program_db');

// Insert sample customers
db.customers.insertMany([
    {
        customerId: "CUST-SAMPLE01",
        firstName: "John",
        lastName: "Doe",
        email: "john.doe@example.com",
        phoneNumber: "+1-555-0101",
        tier: "BRONZE",
        status: "ACTIVE",
        totalPointsEarned: 0.0,
        totalPointsRedeemed: 0.0,
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        customerId: "CUST-SAMPLE02",
        firstName: "Jane",
        lastName: "Smith",
        email: "jane.smith@example.com",
        phoneNumber: "+1-555-0102",
        tier: "SILVER",
        status: "ACTIVE",
        totalPointsEarned: 0.0,
        totalPointsRedeemed: 0.0,
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        customerId: "CUST-SAMPLE03",
        firstName: "Bob",
        lastName: "Johnson",
        email: "bob.johnson@example.com",
        phoneNumber: "+1-555-0103",
        tier: "GOLD",
        status: "ACTIVE",
        totalPointsEarned: 0.0,
        totalPointsRedeemed: 0.0,
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        customerId: "CUST-SAMPLE04",
        firstName: "Alice",
        lastName: "Williams",
        email: "alice.williams@example.com",
        phoneNumber: "+1-555-0104",
        tier: "PLATINUM",
        status: "ACTIVE",
        totalPointsEarned: 0.0,
        totalPointsRedeemed: 0.0,
        createdAt: new Date(),
        updatedAt: new Date()
    }
]);

print("Sample customers created successfully!");
