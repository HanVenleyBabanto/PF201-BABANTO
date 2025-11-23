package rentalh;

import Config.config;
import java.util.Scanner;
import java.util.List;
import java.util.Map;

public class Customer {
    private Scanner sc = new Scanner(System.in);
    private config database = new config();
    private int userId;
    private String userName;

    public Customer(int userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        customerMenu();
    }

    public void customerMenu() {
        int respo;
        do {
            System.out.println("\n====================================");
            System.out.println("       CUSTOMER DASHBOARD");
            System.out.println("====================================");
            System.out.println("👤 Welcome, " + userName + "!");
            System.out.println("1. View Available Houses");
            System.out.println("2. View All Houses (With Status)");
            System.out.println("3. View House Details");
            System.out.println("4. Make a Booking");
            System.out.println("5. View My Bookings");
            System.out.println("6. Make Payments");
            System.out.println("7. View Payment History");
            System.out.println("8. Request Maintenance");
            System.out.println("9. View Maintenance Requests");
            System.out.println("10. Cancel Booking");
            System.out.println("11. Update Profile");
            System.out.println("12. Logout");
            System.out.print("Enter your choice: ");

            respo = sc.nextInt();
            sc.nextLine();

            switch (respo) {
                case 1:
                    viewAvailableHouses();
                    break;
                case 2:
                    viewAllHousesWithStatus();
                    break;
                case 3:
                    viewHouseDetails();
                    break;
                case 4:
                    makeBooking();
                    break;
                case 5:
                    viewMyBookings();
                    break;
                case 6:
                    makePayment();
                    break;
                case 7:
                    viewPaymentHistory();
                    break;
                case 8:
                    requestMaintenance();
                    break;
                case 9:
                    viewMaintenanceRequests();
                    break;
                case 10:
                    cancelBooking();
                    break;
                case 11:
                    updateProfile();
                    break;
                case 12:
                    System.out.println("👋 Logging out... Goodbye, " + userName + "!");
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
            }
        } while (respo != 12);
    }

    private void viewAvailableHouses() {
        System.out.println("\n--- Available Houses ---");
        
        try {
            String sql = "SELECT h.ID, h.Address, h.Rent, h.Bedrooms, h.Bathrooms, h.AreaSqFt, h.Status, " +
                        "h.Description, h.Amenities " +
                        "FROM tbl_houses h " +
                        "WHERE h.Status = 'Available' " +
                        "AND NOT EXISTS ( " +
                        "   SELECT 1 FROM tbl_reservations r " +
                        "   WHERE r.HouseID = h.ID AND r.Status = 'Confirmed' AND r.EndDate >= DATE('now') " +
                        ") " +
                        "ORDER BY h.Rent ASC";
            
            List<Map<String, Object>> houses = database.fetchRecords(sql);
            
            if (houses.isEmpty()) {
                System.out.println("No available houses found.");
                System.out.println("Please check back later or contact the administrator.");
                return;
            }
            
            System.out.println("============================================================================================================");
            System.out.println("| ID | Address               | Rent     | Beds | Baths | Area  | Status  | Description           |");
            System.out.println("============================================================================================================");
            
            for (Map<String, Object> house : houses) {
                String address = getSafeString(house.get("Address"));
                String rent = formatCurrency(getSafeDouble(house.get("Rent")));
                String bedrooms = getSafeString(house.get("Bedrooms"));
                String bathrooms = getSafeString(house.get("Bathrooms"));
                String area = getSafeString(house.get("AreaSqFt"));
                String description = getSafeString(house.get("Description"));
                String status = "✅ Available";
                
                System.out.printf("| %-2s | %-21s | %-8s | %-4s | %-5s | %-5s | %-7s | %-20s |\n",
                    getSafeString(house.get("ID")),
                    truncateString(address, 21),
                    rent,
                    bedrooms,
                    bathrooms,
                    area,
                    status,
                    truncateString(description, 20));
            }
            System.out.println("============================================================================================================");
            
            displayAvailabilityStats();
            
        } catch (Exception e) {
            System.out.println("❌ Error loading available houses: " + e.getMessage());
        }
    }

    private void viewAllHousesWithStatus() {
        System.out.println("\n--- All Houses (With Availability Status) ---");
        
        try {
            String sql = "SELECT h.ID, h.Address, h.Rent, h.Bedrooms, h.Bathrooms, h.AreaSqFt, h.Status, " +
                        "h.Description, h.Amenities, " +
                        "CASE " +
                        "   WHEN h.Status = 'Rented' THEN 'Rented' " +
                        "   WHEN h.Status = 'Maintenance' THEN 'Maintenance' " +
                        "   WHEN EXISTS (SELECT 1 FROM tbl_reservations r WHERE r.HouseID = h.ID AND r.Status = 'Confirmed' AND r.EndDate >= DATE('now')) THEN 'Rented' " +
                        "   ELSE 'Available' " +
                        "END as Availability " +
                        "FROM tbl_houses h " +
                        "ORDER BY h.Status, h.Address";
            
            List<Map<String, Object>> houses = database.fetchRecords(sql);
            
            if (houses.isEmpty()) {
                System.out.println("No houses found in the system.");
                return;
            }
            
            System.out.println("==========================================================================================================");
            System.out.println("| ID | Address               | Rent     | Beds | Baths | Area  | Status      | Description       |");
            System.out.println("==========================================================================================================");
            
            int availableCount = 0;
            int rentedCount = 0;
            int maintenanceCount = 0;
            
            for (Map<String, Object> house : houses) {
                String address = getSafeString(house.get("Address"));
                String rent = formatCurrency(getSafeDouble(house.get("Rent")));
                String bedrooms = getSafeString(house.get("Bedrooms"));
                String bathrooms = getSafeString(house.get("Bathrooms"));
                String area = getSafeString(house.get("AreaSqFt"));
                String description = getSafeString(house.get("Description"));
                String availability = getSafeString(house.get("Availability"));
                
                String statusDisplay;
                switch (availability) {
                    case "Available":
                        statusDisplay = "✅ Available";
                        availableCount++;
                        break;
                    case "Rented":
                        statusDisplay = "🔴 Rented";
                        rentedCount++;
                        break;
                    case "Maintenance":
                        statusDisplay = "🛠️ Maintenance";
                        maintenanceCount++;
                        break;
                    default:
                        statusDisplay = "❓ " + availability;
                }
                
                System.out.printf("| %-2s | %-21s | %-8s | %-4s | %-5s | %-5s | %-11s | %-17s |\n",
                    getSafeString(house.get("ID")),
                    truncateString(address, 21),
                    rent,
                    bedrooms,
                    bathrooms,
                    area,
                    statusDisplay,
                    truncateString(description, 17));
            }
            System.out.println("==========================================================================================================");
            
            System.out.println("\n📊 House Availability Summary:");
            System.out.println("✅ Available: " + availableCount + " houses");
            System.out.println("🔴 Rented: " + rentedCount + " houses");
            System.out.println("🛠️ Under Maintenance: " + maintenanceCount + " houses");
            if (houses.size() > 0) {
                double occupancyRate = (double) rentedCount / houses.size() * 100;
                System.out.println("📈 Occupancy Rate: " + String.format("%.1f%%", occupancyRate));
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error loading houses: " + e.getMessage());
        }
    }

    private void viewHouseDetails() {
        System.out.println("\n--- View House Details ---");
        viewAvailableHouses();
        
        System.out.print("\nEnter House ID to view details: ");
        int houseId = sc.nextInt();
        sc.nextLine();
        
        try {
            String sql = "SELECT h.ID, h.Address, h.Rent, h.Bedrooms, h.Bathrooms, h.AreaSqFt, h.Status, " +
                        "h.Description, h.Amenities, h.Features, " +
                        "CASE " +
                        "   WHEN h.Status = 'Rented' THEN 'Rented' " +
                        "   WHEN h.Status = 'Maintenance' THEN 'Maintenance' " +
                        "   WHEN EXISTS (SELECT 1 FROM tbl_reservations r WHERE r.HouseID = h.ID AND r.Status = 'Confirmed' AND r.EndDate >= DATE('now')) THEN 'Rented' " +
                        "   ELSE 'Available' " +
                        "END as Availability " +
                        "FROM tbl_houses h " +
                        "WHERE h.ID = ?";
            
            List<Map<String, Object>> houses = database.fetchRecords(sql, houseId);
            
            if (houses.isEmpty()) {
                System.out.println("❌ House not found!");
                return;
            }
            
            Map<String, Object> house = houses.get(0);
            
            System.out.println("\n" + "=");
            System.out.println("🏠 HOUSE DETAILS");
            System.out.println("=");
            
            // Basic Information
            String address = getSafeString(house.get("Address"));
            double rent = getSafeDouble(house.get("Rent"));
            String bedrooms = getSafeString(house.get("Bedrooms"));
            String bathrooms = getSafeString(house.get("Bathrooms"));
            String area = getSafeString(house.get("AreaSqFt"));
            String availability = getSafeString(house.get("Availability"));
            
            System.out.println("📍 Address: " + address);
            System.out.println("💰 Monthly Rent: " + formatCurrency(rent));
            System.out.println("🛏️  Bedrooms: " + bedrooms);
            System.out.println("🚿 Bathrooms: " + bathrooms);
            System.out.println("📐 Area: " + area + " sq ft");
            
            // Availability Status
            String statusDisplay;
            switch (availability) {
                case "Available":
                    statusDisplay = "✅ AVAILABLE - Ready for booking!";
                    break;
                case "Rented":
                    statusDisplay = "🔴 CURRENTLY RENTED";
                    break;
                case "Maintenance":
                    statusDisplay = "🛠️ UNDER MAINTENANCE";
                    break;
                default:
                    statusDisplay = "❓ " + availability;
            }
            System.out.println("📊 Status: " + statusDisplay);
            
            // Description
            String description = getSafeString(house.get("Description"));
            System.out.println("\n📝 Description:");
            System.out.println("  " + formatMultilineText(description, 78));
            
            // Amenities
            String amenities = getSafeString(house.get("Amenities"));
            if (!amenities.isEmpty() && !amenities.equals("No amenities")) {
                System.out.println("\n🏅 Amenities Included:");
                String[] amenityList = amenities.split(",");
                for (String amenity : amenityList) {
                    if (!amenity.trim().isEmpty()) {
                        System.out.println("  ✓ " + amenity.trim());
                    }
                }
            }
            
            // Features
            String features = getSafeString(house.get("Features"));
            if (!features.isEmpty() && !features.equals("No features")) {
                System.out.println("\n⭐ Special Features:");
                String[] featureList = features.split(",");
                for (String feature : featureList) {
                    if (!feature.trim().isEmpty()) {
                        System.out.println("  ★ " + feature.trim());
                    }
                }
            }
            
            System.out.println("=");
            
            // Show booking option if available
            if ("Available".equals(availability)) {
                System.out.print("\nWould you like to book this house? (yes/no): ");
                String response = sc.nextLine();
                if ("yes".equalsIgnoreCase(response)) {
                    makeBookingForHouse(houseId);
                }
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error loading house details: " + e.getMessage());
        }
    }

    private void makeBookingForHouse(int houseId) {
        try {
            // Get house details for confirmation
            String houseSql = "SELECT Address, Rent FROM tbl_houses WHERE ID = ?";
            List<Map<String, Object>> houses = database.fetchRecords(houseSql, houseId);
            
            if (houses.isEmpty()) {
                System.out.println("❌ House not found!");
                return;
            }
            
            Map<String, Object> house = houses.get(0);
            String address = getSafeString(house.get("Address"));
            double rent = getSafeDouble(house.get("Rent"));
            
            System.out.println("\n📅 Booking for: " + address);
            System.out.printf("💰 Monthly Rent: $%.2f%n", rent);
            
            System.out.print("Enter Start Date (YYYY-MM-DD): ");
            String startDate = sc.nextLine();
            System.out.print("Enter End Date (YYYY-MM-DD): ");
            String endDate = sc.nextLine();
            
            System.out.print("Enter any special requests or notes: ");
            String notes = sc.nextLine();
            
            System.out.print("Confirm booking? (yes/no): ");
            String confirm = sc.nextLine();
            
            if ("yes".equalsIgnoreCase(confirm)) {
                String insertSql = "INSERT INTO tbl_reservations (UserID, HouseID, Status, StartDate, EndDate, Notes) VALUES (?, ?, ?, ?, ?, ?)";
                database.insertRecord(insertSql, userId, houseId, "Pending", startDate, endDate, notes);
                
                System.out.println("✅ Booking request submitted successfully!");
                System.out.println("🏠 House: " + address);
                System.out.printf("💰 Rent: $%.2f%n", rent);
                System.out.println("📅 Period: " + startDate + " to " + endDate);
                System.out.println("📋 Status: Pending Approval");
                if (!notes.isEmpty()) {
                    System.out.println("📝 Notes: " + notes);
                }
            } else {
                System.out.println("❌ Booking cancelled.");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error creating booking: " + e.getMessage());
        }
    }

    private void makeBooking() {
        System.out.println("\n--- Make a Booking ---");
        viewAvailableHouses();
        
        System.out.print("Enter House ID to book: ");
        int houseId = sc.nextInt();
        sc.nextLine();
        
        // Enhanced availability check
        String checkSql = "SELECT h.ID, h.Address, h.Rent, h.Description, " +
                         "CASE " +
                         "   WHEN h.Status = 'Rented' THEN 'House is currently rented' " +
                         "   WHEN h.Status = 'Maintenance' THEN 'House is under maintenance' " +
                         "   WHEN EXISTS (SELECT 1 FROM tbl_reservations r WHERE r.HouseID = h.ID AND r.Status = 'Confirmed' AND r.EndDate >= DATE('now')) THEN 'House has active bookings' " +
                         "   ELSE 'Available' " +
                         "END as Availability " +
                         "FROM tbl_houses h " +
                         "WHERE h.ID = ?";
        
        List<Map<String, Object>> houses = database.fetchRecords(checkSql, houseId);
        
        if (houses.isEmpty()) {
            System.out.println("❌ House not found!");
            return;
        }
        
        Map<String, Object> house = houses.get(0);
        String availability = getSafeString(house.get("Availability"));
        
        if (!"Available".equals(availability)) {
            System.out.println("❌ Cannot book this house: " + availability);
            return;
        }
        
        // Show house details before booking
        String address = getSafeString(house.get("Address"));
        double rent = getSafeDouble(house.get("Rent"));
        String description = getSafeString(house.get("Description"));
        
        System.out.println("\n📋 Booking Summary:");
        System.out.println("🏠 Address: " + address);
        System.out.printf("💰 Monthly Rent: $%.2f%n", rent);
        System.out.println("📝 Description: " + truncateString(description, 50));
        
        System.out.print("Enter Start Date (YYYY-MM-DD): ");
        String startDate = sc.nextLine();
        System.out.print("Enter End Date (YYYY-MM-DD): ");
        String endDate = sc.nextLine();
        
        System.out.print("Enter any special requests: ");
        String notes = sc.nextLine();
        
        String insertSql = "INSERT INTO tbl_reservations (UserID, HouseID, Status, StartDate, EndDate, Notes) VALUES (?, ?, ?, ?, ?, ?)";
        database.insertRecord(insertSql, userId, houseId, "Pending", startDate, endDate, notes);
        
        System.out.println("✅ Booking request submitted!");
        System.out.println("📋 Status: Pending Approval");
    }

    private void viewMyBookings() {
        System.out.println("\n--- My Bookings ---");
        String sql = "SELECT r.ID, h.Address, h.Rent, r.Status, r.StartDate, r.EndDate " +
                    "FROM tbl_reservations r " +
                    "JOIN tbl_houses h ON r.HouseID = h.ID " +
                    "WHERE r.UserID = ? ORDER BY r.ID DESC";
        
        List<Map<String, Object>> bookings = database.fetchRecords(sql, userId);
        
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        
        System.out.println("==========================================================================================");
        System.out.println("| ID  | Address                     | Rent     | Status    | Start Date | End Date   |");
        System.out.println("==========================================================================================");
        
        for (Map<String, Object> booking : bookings) {
            String address = getSafeString(booking.get("Address"));
            String rent = formatCurrency(getSafeDouble(booking.get("Rent")));
            String status = getSafeString(booking.get("Status"));
            String startDate = getSafeString(booking.get("StartDate"));
            String endDate = getSafeString(booking.get("EndDate"));
            
            System.out.printf("| %-3s | %-25s | %-8s | %-9s | %-10s | %-10s |\n",
                getSafeString(booking.get("ID")),
                truncateString(address, 25),
                rent,
                status,
                startDate,
                endDate);
        }
        System.out.println("==========================================================================================");
    }

    private void makePayment() {
        System.out.println("\n--- Make Payment ---");
        
        String pendingPaymentsSql = "SELECT r.ID, h.Address, h.Rent " +
                                   "FROM tbl_reservations r " +
                                   "JOIN tbl_houses h ON r.HouseID = h.ID " +
                                   "WHERE r.UserID = ? AND UPPER(r.Status) = 'CONFIRMED' " +
                                   "AND r.ID NOT IN (SELECT ReservationID FROM tbl_payments WHERE Status = 'Completed')";
        
        List<Map<String, Object>> pendingPayments = database.fetchRecords(pendingPaymentsSql, userId);
        
        if (pendingPayments.isEmpty()) {
            System.out.println("No pending payments found.");
            return;
        }
        
        System.out.println("💰 Pending Payments:");
        System.out.println("----------------------------------------");
        for (Map<String, Object> booking : pendingPayments) {
            String address = getSafeString(booking.get("Address"));
            double rent = getSafeDouble(booking.get("Rent"));
            
            System.out.println("Booking ID: " + getSafeString(booking.get("ID")));
            System.out.println("Address: " + address);
            System.out.println("Amount: " + formatCurrency(rent));
            System.out.println("----------------------------------------");
        }
        
        System.out.print("Enter Booking ID to pay: ");
        int bookingId = sc.nextInt();
        sc.nextLine();
        
        // Verify the selected booking exists in pending payments
        Map<String, Object> selectedBooking = null;
        for (Map<String, Object> booking : pendingPayments) {
            if (Integer.parseInt(getSafeString(booking.get("ID"))) == bookingId) {
                selectedBooking = booking;
                break;
            }
        }
        
        if (selectedBooking == null) {
            System.out.println("❌ Invalid Booking ID or booking already paid!");
            return;
        }
        
        double amount = getSafeDouble(selectedBooking.get("Rent"));
        int houseId = getHouseIdFromBooking(bookingId);
        
        System.out.printf("Payment Amount: $%.2f%n", amount);
        
        // Payment method selection
        System.out.println("\n--- Select Payment Method ---");
        System.out.println("1. Cash");
        System.out.println("2. E-Wallet");
        System.out.print("Choose payment method (1-2): ");
        
        int paymentMethod = sc.nextInt();
        sc.nextLine();
        
        String paymentType = "";
        String paymentDetails = "";
        
        switch (paymentMethod) {
            case 1:
                paymentType = "Cash";
                System.out.println("💵 Cash Payment Selected");
                System.out.println("Please prepare the exact amount for the agent.");
                paymentDetails = "Cash payment - To be collected by agent";
                System.out.println("✅ Cash payment recorded!");
                break;
                
            case 2:
                paymentType = "E-Wallet";
                System.out.println("📱 E-Wallet Payment Selected");
                System.out.println("Select E-Wallet Provider:");
                System.out.println("1. GCash");
                System.out.println("2. PayMaya");
                System.out.println("3. GrabPay");
                System.out.print("Choose provider (1-3): ");
                
                int walletChoice = sc.nextInt();
                sc.nextLine();
                
                String provider = "";
                switch (walletChoice) {
                    case 1: provider = "GCash"; break;
                    case 2: provider = "PayMaya"; break;
                    case 3: provider = "GrabPay"; break;
                    default: 
                        System.out.println("❌ Invalid provider selection!");
                        return;
                }
                
                System.out.print("Enter your " + provider + " mobile number: ");
                String walletNumber = sc.nextLine();
                
                System.out.println("\n📋 Payment Instructions:");
                System.out.println("1. Open your " + provider + " app");
                System.out.println("2. Send $" + amount + " to: 0917-123-4567");
                System.out.println("3. Use Booking ID '" + bookingId + "' as reference");
                
                System.out.print("\nHave you completed the payment? (yes/no): ");
                String confirmation = sc.nextLine();
                
                if ("yes".equalsIgnoreCase(confirmation)) {
                    paymentDetails = provider + " - " + walletNumber;
                    System.out.println("✅ " + provider + " payment confirmed!");
                } else {
                    System.out.println("❌ Payment cancelled.");
                    return;
                }
                break;
                
            default:
                System.out.println("❌ Invalid payment method!");
                return;
        }
        
        // Insert payment record
        String insertPayment = "INSERT INTO tbl_payments (UserID, ReservationID, HouseID, Amount, PaymentMethod, PaymentDetails, Status) " +
                             "VALUES (?, ?, ?, ?, ?, ?, 'Completed')";
        database.insertRecord(insertPayment, userId, bookingId, houseId, amount, paymentType, paymentDetails);
        
        System.out.println("✅ Payment completed successfully!");
        System.out.println("📄 Payment Method: " + paymentType);
        System.out.printf("💰 Amount Paid: $%.2f%n", amount);
    }

    private void viewPaymentHistory() {
        System.out.println("\n--- Payment History ---");
        
        try {
            String sql = "SELECT p.ID, h.Address, p.Amount, p.PaymentMethod, p.Status, p.PaymentDate " +
                        "FROM tbl_payments p " +
                        "JOIN tbl_houses h ON p.HouseID = h.ID " +
                        "WHERE p.UserID = ? ORDER BY p.PaymentDate DESC";
            
            List<Map<String, Object>> payments = database.fetchRecords(sql, userId);
            
            if (payments.isEmpty()) {
                System.out.println("No payment history found.");
                return;
            }
            
            System.out.println("==========================================================================");
            System.out.println("| ID  | Address                     | Amount   | Method    | Date       |");
            System.out.println("==========================================================================");
            
            for (Map<String, Object> payment : payments) {
                String paymentId = getSafeString(payment.get("ID"));
                String address = getSafeString(payment.get("Address"));
                String amount = formatCurrency(getSafeDouble(payment.get("Amount")));
                String method = getSafeString(payment.get("PaymentMethod"));
                String date = "N/A";
                
                if (payment.get("PaymentDate") != null) {
                    String fullDate = payment.get("PaymentDate").toString();
                    date = fullDate.length() >= 10 ? fullDate.substring(0, 10) : fullDate;
                }
                
                System.out.printf("| %-3s | %-25s | %-8s | %-9s | %-10s |\n",
                    paymentId,
                    truncateString(address, 25),
                    amount,
                    method,
                    date);
            }
            System.out.println("==========================================================================");
            
            // Show payment summary
            double totalPaid = 0.0;
            int cashCount = 0;
            int ewalletCount = 0;
            
            for (Map<String, Object> payment : payments) {
                if ("Completed".equals(payment.get("Status"))) {
                    totalPaid += getSafeDouble(payment.get("Amount"));
                }
                
                if ("Cash".equals(payment.get("PaymentMethod"))) {
                    cashCount++;
                } else if ("E-Wallet".equals(payment.get("PaymentMethod"))) {
                    ewalletCount++;
                }
            }
            
            System.out.println("\n📊 Payment Summary:");
            System.out.printf("💰 Total Amount Paid: $%.2f%n", totalPaid);
            System.out.println("💵 Cash Payments: " + cashCount);
            System.out.println("📱 E-Wallet Payments: " + ewalletCount);
            System.out.println("📄 Total Transactions: " + payments.size());
            
        } catch (Exception e) {
            System.out.println("❌ Error loading payment history: " + e.getMessage());
        }
    }

    private void requestMaintenance() {
        System.out.println("\n--- Request Maintenance ---");
        
        String housesSql = "SELECT r.HouseID, h.Address " +
                          "FROM tbl_reservations r " +
                          "JOIN tbl_houses h ON r.HouseID = h.ID " +
                          "WHERE r.UserID = ? AND UPPER(r.Status) = 'CONFIRMED' " +
                          "AND r.EndDate >= DATE('now')";
        
        List<Map<String, Object>> houses = database.fetchRecords(housesSql, userId);
        
        if (houses.isEmpty()) {
            System.out.println("No confirmed bookings found.");
            System.out.println("You need a confirmed booking to request maintenance.");
            return;
        }
        
        System.out.println("Your Houses:");
        for (Map<String, Object> house : houses) {
            String address = getSafeString(house.get("Address"));
            System.out.println("House ID: " + getSafeString(house.get("HouseID")) + " - " + address);
        }
        
        System.out.print("Enter House ID: ");
        int houseId = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter maintenance description: ");
        String description = sc.nextLine();
        System.out.print("Enter urgency (Low/Medium/High): ");
        String urgency = sc.nextLine();
        
        String sql = "INSERT INTO tbl_maintenance (UserID, HouseID, Description, Urgency, Status) VALUES (?, ?, ?, ?, ?)";
        database.insertRecord(sql, userId, houseId, description, urgency, "Pending");
        System.out.println("✅ Maintenance request submitted!");
    }

    private void viewMaintenanceRequests() {
        System.out.println("\n--- My Maintenance Requests ---");
        String sql = "SELECT m.ID, h.Address, m.Description, m.Urgency, m.Status, m.RequestDate " +
                    "FROM tbl_maintenance m " +
                    "JOIN tbl_houses h ON m.HouseID = h.ID " +
                    "WHERE m.UserID = ? ORDER BY m.RequestDate DESC";
        
        List<Map<String, Object>> requests = database.fetchRecords(sql, userId);
        
        if (requests.isEmpty()) {
            System.out.println("No maintenance requests found.");
            return;
        }
        
        System.out.println("================================================================================");
        System.out.println("| ID  | Address                     | Description         | Urgency | Status  |");
        System.out.println("================================================================================");
        
        for (Map<String, Object> request : requests) {
            String address = getSafeString(request.get("Address"));
            String description = getSafeString(request.get("Description"));
            String urgency = getSafeString(request.get("Urgency"));
            String status = getSafeString(request.get("Status"));
            
            System.out.printf("| %-3s | %-25s | %-19s | %-7s | %-8s |\n",
                getSafeString(request.get("ID")),
                truncateString(address, 25),
                truncateString(description, 19),
                urgency,
                status);
        }
        System.out.println("================================================================================");
    }

    private void cancelBooking() {
        System.out.println("\n--- Cancel Booking ---");
        viewMyBookings();
        
        System.out.print("Enter Booking ID to cancel: ");
        int bookingId = sc.nextInt();
        sc.nextLine();
        
        System.out.print("Are you sure? (yes/no): ");
        String confirm = sc.nextLine();
        
        if ("yes".equalsIgnoreCase(confirm)) {
            String sql = "UPDATE tbl_reservations SET Status = 'Cancelled' WHERE ID = ? AND UserID = ?";
            database.updateRecord(sql, bookingId, userId);
            System.out.println("✅ Booking cancelled successfully!");
        } else {
            System.out.println("Cancellation cancelled.");
        }
    }

    private void updateProfile() {
        System.out.println("\n--- Update Profile ---");
        
        String userSql = "SELECT FullName, Email, Phone FROM tbl_users WHERE ID = ?";
        List<Map<String, Object>> users = database.fetchRecords(userSql, userId);
        
        if (users.isEmpty()) {
            System.out.println("❌ User not found!");
            return;
        }
        
        Map<String, Object> user = users.get(0);
        
        System.out.println("Current Information:");
        System.out.println("Name: " + getSafeString(user.get("FullName")));
        System.out.println("Email: " + getSafeString(user.get("Email")));
        System.out.println("Phone: " + getSafeString(user.get("Phone")));
        
        System.out.println("\nEnter new information:");
        System.out.print("Full Name: ");
        String newName = sc.nextLine();
        System.out.print("Email: ");
        String newEmail = sc.nextLine();
        System.out.print("Phone: ");
        String newPhone = sc.nextLine();
        
        String updateSql = "UPDATE tbl_users SET FullName = ?, Email = ?, Phone = ? WHERE ID = ?";
        database.updateRecord(updateSql, newName, newEmail, newPhone, userId);
        
        this.userName = newName;
        System.out.println("✅ Profile updated successfully!");
    }

    // Helper methods for safe data handling
    private String getSafeString(Object value) {
        if (value == null) return "";
        return value.toString().trim();
    }
    
    private double getSafeDouble(Object value) {
        if (value == null) return 0.0;
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    private int getSafeInt(Object value) {
        if (value == null) return 0;
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    private String formatCurrency(double amount) {
        return String.format("$%.2f", amount);
    }
    
    private String formatMultilineText(String text, int maxWidth) {
        if (text == null || text.isEmpty()) return "No description available.";
        
        StringBuilder formatted = new StringBuilder();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        
        for (String word : words) {
            if (line.length() + word.length() + 1 > maxWidth) {
                formatted.append(line.toString().trim()).append("\n  ");
                line = new StringBuilder();
            }
            line.append(word).append(" ");
        }
        formatted.append(line.toString().trim());
        
        return formatted.toString();
    }

    private void displayAvailabilityStats() {
        try {
            String statsSql = "SELECT " +
                            "COUNT(*) as total_houses, " +
                            "SUM(CASE WHEN Status = 'Available' THEN 1 ELSE 0 END) as available_houses, " +
                            "SUM(CASE WHEN Status = 'Rented' THEN 1 ELSE 0 END) as rented_houses, " +
                            "SUM(CASE WHEN Status = 'Maintenance' THEN 1 ELSE 0 END) as maintenance_houses " +
                            "FROM tbl_houses";
            
            List<Map<String, Object>> stats = database.fetchRecords(statsSql);
            
            if (!stats.isEmpty()) {
                Map<String, Object> stat = stats.get(0);
                int total = getSafeInt(stat.get("total_houses"));
                int available = getSafeInt(stat.get("available_houses"));
                int rented = getSafeInt(stat.get("rented_houses"));
                int maintenance = getSafeInt(stat.get("maintenance_houses"));
                
                System.out.println("\n📊 System Overview:");
                System.out.println("🏠 Total Houses: " + total);
                System.out.println("✅ Currently Available: " + available);
                System.out.println("🔴 Currently Rented: " + rented);
                System.out.println("🛠️ Under Maintenance: " + maintenance);
            }
        } catch (Exception e) {
            System.out.println("❌ Error loading statistics: " + e.getMessage());
        }
    }

    private int getHouseIdFromBooking(int bookingId) {
        try {
            String sql = "SELECT HouseID FROM tbl_reservations WHERE ID = ? AND UserID = ?";
            List<Map<String, Object>> result = database.fetchRecords(sql, bookingId, userId);
            return result.isEmpty() ? -1 : Integer.parseInt(getSafeString(result.get(0).get("HouseID")));
        } catch (Exception e) {
            return -1;
        }
    }

    private String truncateString(String str, int length) {
        if (str == null) return "";
        return str.length() > length ? str.substring(0, length - 3) + "..." : str;
    }
}