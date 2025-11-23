package rentalh;

import Config.config;
import java.util.Scanner;
import java.util.List;
import java.util.Map;

public class Admin {
    private Scanner sc = new Scanner(System.in);
    private config database = new config();
    private int userId;
    private String userName;

    public Admin(int userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        adminMenu();
    }

    public void adminMenu() {
        int respo;
        do {
            System.out.println("\n====================================");
            System.out.println("       ADMIN DASHBOARD");
            System.out.println("====================================");
            System.out.println("1. Manage Houses");
            System.out.println("2. Manage Users");
            System.out.println("3. View All Bookings");
            System.out.println("4. Manage Payments");
            System.out.println("5. Manage Maintenance");
            System.out.println("6. View System Reports");
            System.out.println("7. Logout");
            System.out.print("Enter your choice: ");

            respo = sc.nextInt();
            sc.nextLine();

            switch (respo) {
                case 1:
                    manageHouses();
                    break;
                case 2:
                    manageUsers();
                    break;
                case 3:
                    viewAllBookings();
                    break;
                case 4:
                    managePayments();
                    break;
                case 5:
                    manageMaintenance();
                    break;
                case 6:
                    viewSystemReports();
                    break;
                case 7:
                    System.out.println("👋 Logging out... Goodbye, " + userName + "!");
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
            }
        } while (respo != 7);
    }

    private void manageHouses() {
        int choice;
        do {
            System.out.println("\n--- Manage Houses ---");
            System.out.println("1. Add New House");
            System.out.println("2. View All Houses");
            System.out.println("3. Update House");
            System.out.println("4. Delete House");
            System.out.println("5. Back to Main Menu");
            System.out.print("Enter choice: ");
            
            choice = sc.nextInt();
            sc.nextLine();
            
            switch (choice) {
                case 1:
                    addHouse();
                    break;
                case 2:
                    viewAllHouses();
                    break;
                case 3:
                    updateHouse();
                    break;
                case 4:
                    deleteHouse();
                    break;
                case 5:
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
            }
        } while (choice != 5);
    }

    private void addHouse() {
        System.out.println("\n--- Add New House ---");
        System.out.print("Enter Address: ");
        String address = sc.nextLine();
        System.out.print("Enter Rent: ");
        double rent = sc.nextDouble();
        System.out.print("Enter Bedrooms: ");
        int bedrooms = sc.nextInt();
        System.out.print("Enter Bathrooms: ");
        int bathrooms = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Area (sq ft): ");
        int area = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Description: ");
        String description = sc.nextLine();
        System.out.print("Enter Amenities (comma separated): ");
        String amenities = sc.nextLine();
        System.out.print("Enter Features (comma separated): ");
        String features = sc.nextLine();
        
        String sql = "INSERT INTO tbl_houses (Address, Rent, Bedrooms, Bathrooms, AreaSqFt, Description, Amenities, Features) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        database.insertRecord(sql, address, rent, bedrooms, bathrooms, area, description, amenities, features);
        System.out.println("✅ House added successfully!");
    }

    private void viewAllHouses() {
        System.out.println("\n--- All Houses ---");
        String sql = "SELECT ID, Address, Rent, Bedrooms, Bathrooms, AreaSqFt, Status FROM tbl_houses ORDER BY ID";
        String[] headers = {"ID", "Address", "Rent", "Bedrooms", "Bathrooms", "Area", "Status"};
        String[] columns = {"ID", "Address", "Rent", "Bedrooms", "Bathrooms", "AreaSqFt", "Status"};
        database.viewRecords(sql, headers, columns);
    }

    private void updateHouse() {
        viewAllHouses();
        System.out.print("\nEnter House ID to update: ");
        int houseId = sc.nextInt();
        sc.nextLine();
        
        // Check if house exists
        String checkSql = "SELECT ID, Address, Rent, Status FROM tbl_houses WHERE ID = ?";
        List<Map<String, Object>> houses = database.fetchRecords(checkSql, houseId);
        
        if (houses.isEmpty()) {
            System.out.println("❌ House not found!");
            return;
        }
        
        Map<String, Object> house = houses.get(0);
        System.out.println("\nCurrent Information:");
        System.out.println("Address: " + house.get("Address"));
        System.out.println("Current Rent: " + house.get("Rent"));
        System.out.println("Current Status: " + house.get("Status"));
        
        System.out.print("\nEnter New Rent (press Enter to keep current): ");
        String rentInput = sc.nextLine();
        double newRent;
        if (rentInput.trim().isEmpty()) {
            newRent = Double.parseDouble(house.get("Rent").toString());
        } else {
            newRent = Double.parseDouble(rentInput);
        }
        
        System.out.print("Enter New Status (Available/Rented/Maintenance, press Enter to keep current): ");
        String newStatus = sc.nextLine();
        if (newStatus.trim().isEmpty()) {
            newStatus = house.get("Status").toString();
        }
        
        String sql = "UPDATE tbl_houses SET Rent = ?, Status = ? WHERE ID = ?";
        database.updateRecord(sql, newRent, newStatus, houseId);
        System.out.println("✅ House updated successfully!");
    }

    private void deleteHouse() {
        viewAllHouses();
        System.out.print("\nEnter House ID to delete: ");
        int houseId = sc.nextInt();
        sc.nextLine();
        
        // Check if house exists
        String checkSql = "SELECT ID, Address FROM tbl_houses WHERE ID = ?";
        List<Map<String, Object>> houses = database.fetchRecords(checkSql, houseId);
        
        if (houses.isEmpty()) {
            System.out.println("❌ House not found!");
            return;
        }
        
        Map<String, Object> house = houses.get(0);
        System.out.println("\n⚠️ House to be deleted:");
        System.out.println("ID: " + house.get("ID"));
        System.out.println("Address: " + house.get("Address"));
        
        // Check for dependencies
        boolean hasBookings = checkHouseDependencies(houseId);
        if (hasBookings) {
            System.out.println("\n❌ Cannot delete house! This house has existing bookings.");
            System.out.println("Please set status to 'Maintenance' instead.");
            return;
        }
        
        System.out.print("\n🚨 ARE YOU SURE YOU WANT TO DELETE THIS HOUSE? (yes/no): ");
        String confirm = sc.nextLine();
        if ("yes".equalsIgnoreCase(confirm)) {
            String sql = "DELETE FROM tbl_houses WHERE ID = ?";
            database.deleteRecord(sql, houseId);
            System.out.println("✅ House deleted successfully!");
        } else {
            System.out.println("❌ Deletion cancelled.");
        }
    }

    private boolean checkHouseDependencies(int houseId) {
        try {
            String sql = "SELECT COUNT(*) as count FROM tbl_reservations WHERE HouseID = ?";
            List<Map<String, Object>> result = database.fetchRecords(sql, houseId);
            int count = Integer.parseInt(result.get(0).get("count").toString());
            return count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void manageUsers() {
        int choice;
        do {
            System.out.println("\n--- User Management ---");
            System.out.println("1. View All Users");
            System.out.println("2. Update User");
            System.out.println("3. Delete User");
            System.out.println("4. Back to Main Menu");
            System.out.print("Enter your choice: ");
            
            choice = sc.nextInt();
            sc.nextLine();
            
            switch (choice) {
                case 1:
                    viewAllUsers();
                    break;
                case 2:
                    updateUser();
                    break;
                case 3:
                    deleteUser();
                    break;
                case 4:
                    System.out.println("Returning to main menu...");
                    break;
                default:
                    System.out.println("❌ Invalid choice! Please try again.");
            }
        } while (choice != 4);
    }

    private void viewAllUsers() {
        System.out.println("\n--- All Users ---");
        String sql = "SELECT ID, Username, FullName, Email, Phone, Role, Status FROM tbl_users ORDER BY ID";
        String[] headers = {"ID", "Username", "Full Name", "Email", "Phone", "Role", "Status"};
        String[] columns = {"ID", "Username", "FullName", "Email", "Phone", "Role", "Status"};
        database.viewRecords(sql, headers, columns);
    }

    private void updateUser() {
        System.out.println("\n--- Update User ---");
        viewAllUsers();
        
        System.out.print("\nEnter User ID to update: ");
        int userId = sc.nextInt();
        sc.nextLine();
        
        // Check if user exists
        String checkSql = "SELECT ID, Username, FullName, Email, Phone, Role, Status FROM tbl_users WHERE ID = ?";
        List<Map<String, Object>> users = database.fetchRecords(checkSql, userId);
        
        if (users.isEmpty()) {
            System.out.println("❌ User not found!");
            return;
        }
        
        Map<String, Object> user = users.get(0);
        
        // Display current user information
        System.out.println("\n📋 Current User Information:");
        System.out.println("ID: " + user.get("ID"));
        System.out.println("Username: " + user.get("Username"));
        System.out.println("Full Name: " + user.get("FullName"));
        System.out.println("Email: " + user.get("Email"));
        System.out.println("Phone: " + user.get("Phone"));
        System.out.println("Role: " + user.get("Role"));
        System.out.println("Status: " + user.get("Status"));
        
        // Get updated information
        System.out.println("\n✏️ Enter new information (press Enter to keep current value):");
        
        System.out.print("Full Name [" + user.get("FullName") + "]: ");
        String newFullName = sc.nextLine();
        if (newFullName.trim().isEmpty()) {
            newFullName = user.get("FullName").toString();
        }
        
        System.out.print("Email [" + user.get("Email") + "]: ");
        String newEmail = sc.nextLine();
        if (newEmail.trim().isEmpty()) {
            newEmail = user.get("Email").toString();
        }
        
        System.out.print("Phone [" + user.get("Phone") + "]: ");
        String newPhone = sc.nextLine();
        if (newPhone.trim().isEmpty()) {
            newPhone = user.get("Phone") != null ? user.get("Phone").toString() : "";
        }
        
        // Role selection
        System.out.println("\n👤 Select Role:");
        System.out.println("1. Customer");
        System.out.println("2. Admin");
        System.out.print("Choose role [Current: " + user.get("Role") + "]: ");
        String roleInput = sc.nextLine();
        String newRole = user.get("Role").toString();
        
        if (!roleInput.trim().isEmpty()) {
            int roleChoice = Integer.parseInt(roleInput);
            newRole = (roleChoice == 2) ? "Admin" : "Customer";
        }
        
        // Status selection
        System.out.println("\n📊 Select Status:");
        System.out.println("1. Active");
        System.out.println("2. Inactive");
        System.out.print("Choose status [Current: " + user.get("Status") + "]: ");
        String statusInput = sc.nextLine();
        String newStatus = user.get("Status").toString();
        
        if (!statusInput.trim().isEmpty()) {
            int statusChoice = Integer.parseInt(statusInput);
            newStatus = (statusChoice == 1) ? "Active" : "Inactive";
        }
        
        // Confirm update
        System.out.println("\n📝 Update Summary:");
        System.out.println("Full Name: " + newFullName);
        System.out.println("Email: " + newEmail);
        System.out.println("Phone: " + newPhone);
        System.out.println("Role: " + newRole);
        System.out.println("Status: " + newStatus);
        
        System.out.print("\nConfirm update? (yes/no): ");
        String confirm = sc.nextLine();
        
        if ("yes".equalsIgnoreCase(confirm)) {
            try {
                String updateSql = "UPDATE tbl_users SET FullName = ?, Email = ?, Phone = ?, Role = ?, Status = ? WHERE ID = ?";
                database.updateRecord(updateSql, newFullName, newEmail, newPhone, newRole, newStatus, userId);
                System.out.println("✅ User updated successfully!");
            } catch (Exception e) {
                System.out.println("❌ Error updating user: " + e.getMessage());
            }
        } else {
            System.out.println("❌ Update cancelled.");
        }
    }

    private void deleteUser() {
        System.out.println("\n--- Delete User ---");
        viewAllUsers();
        
        System.out.print("\nEnter User ID to delete: ");
        int userId = sc.nextInt();
        sc.nextLine();
        
        // Check if user exists
        String checkSql = "SELECT ID, Username, FullName FROM tbl_users WHERE ID = ?";
        List<Map<String, Object>> users = database.fetchRecords(checkSql, userId);
        
        if (users.isEmpty()) {
            System.out.println("❌ User not found!");
            return;
        }
        
        Map<String, Object> user = users.get(0);
        
        // Display user to be deleted
        System.out.println("\n⚠️ User to be deleted:");
        System.out.println("ID: " + user.get("ID"));
        System.out.println("Username: " + user.get("Username"));
        System.out.println("Full Name: " + user.get("FullName"));
        
        // Check for dependencies
        boolean hasDependencies = checkUserDependencies(userId);
        if (hasDependencies) {
            System.out.println("\n❌ Cannot delete user! This user has existing records in the system.");
            System.out.println("Please deactivate the user instead or contact system administrator.");
            return;
        }
        
        // Confirm deletion
        System.out.print("\n🚨 ARE YOU SURE YOU WANT TO DELETE THIS USER? This action cannot be undone! (yes/no): ");
        String confirm = sc.nextLine();
        
        if ("yes".equalsIgnoreCase(confirm)) {
            try {
                String deleteSql = "DELETE FROM tbl_users WHERE ID = ?";
                database.deleteRecord(deleteSql, userId);
                System.out.println("✅ User deleted successfully!");
            } catch (Exception e) {
                System.out.println("❌ Error deleting user: " + e.getMessage());
            }
        } else {
            System.out.println("❌ Deletion cancelled.");
        }
    }

    private boolean checkUserDependencies(int userId) {
        try {
            // Check reservations
            String reservationsSql = "SELECT COUNT(*) as count FROM tbl_reservations WHERE UserID = ?";
            List<Map<String, Object>> reservations = database.fetchRecords(reservationsSql, userId);
            int resCount = Integer.parseInt(reservations.get(0).get("count").toString());
            
            // Check payments
            String paymentsSql = "SELECT COUNT(*) as count FROM tbl_payments WHERE UserID = ?";
            List<Map<String, Object>> payments = database.fetchRecords(paymentsSql, userId);
            int payCount = Integer.parseInt(payments.get(0).get("count").toString());
            
            // Check maintenance
            String maintenanceSql = "SELECT COUNT(*) as count FROM tbl_maintenance WHERE UserID = ?";
            List<Map<String, Object>> maintenance = database.fetchRecords(maintenanceSql, userId);
            int maintCount = Integer.parseInt(maintenance.get(0).get("count").toString());
            
            return (resCount > 0 || payCount > 0 || maintCount > 0);
        } catch (Exception e) {
            return true; // Assume dependencies exist if there's an error
        }
    }

    private void viewAllBookings() {
        System.out.println("\n--- All Bookings ---");
        String sql = "SELECT r.ID, u.Username, h.Address, r.Status, r.StartDate, r.EndDate " +
                    "FROM tbl_reservations r " +
                    "JOIN tbl_users u ON r.UserID = u.ID " +
                    "JOIN tbl_houses h ON r.HouseID = h.ID " +
                    "ORDER BY r.ID DESC";
        String[] headers = {"Booking ID", "Username", "Address", "Status", "Start Date", "End Date"};
        String[] columns = {"ID", "Username", "Address", "Status", "StartDate", "EndDate"};
        database.viewRecords(sql, headers, columns);
        
        System.out.println("\n--- Manage Bookings ---");
        System.out.print("Enter Booking ID to manage (0 to skip): ");
        int bookingId = sc.nextInt();
        sc.nextLine();
        
        if (bookingId > 0) {
            System.out.print("Enter new status (Pending/Confirmed/Rejected/Cancelled): ");
            String newStatus = sc.nextLine();
            
            // If confirming a booking, update house status
            if ("Confirmed".equalsIgnoreCase(newStatus)) {
                String houseSql = "SELECT HouseID FROM tbl_reservations WHERE ID = ?";
                List<Map<String, Object>> result = database.fetchRecords(houseSql, bookingId);
                if (!result.isEmpty()) {
                    int houseId = Integer.parseInt(result.get(0).get("HouseID").toString());
                    String updateHouseSql = "UPDATE tbl_houses SET Status = 'Rented' WHERE ID = ?";
                    database.updateRecord(updateHouseSql, houseId);
                }
            }
            
            String updateSql = "UPDATE tbl_reservations SET Status = ? WHERE ID = ?";
            database.updateRecord(updateSql, newStatus, bookingId);
            System.out.println("✅ Booking status updated!");
        }
    }

    private void managePayments() {
        System.out.println("\n--- All Payments ---");
        String sql = "SELECT p.ID, u.Username, h.Address, p.Amount, p.PaymentMethod, p.Status, p.PaymentDate " +
                    "FROM tbl_payments p " +
                    "JOIN tbl_users u ON p.UserID = u.ID " +
                    "JOIN tbl_houses h ON p.HouseID = h.ID " +
                    "ORDER BY p.PaymentDate DESC";
        String[] headers = {"Payment ID", "Username", "Address", "Amount", "Method", "Status", "Date"};
        String[] columns = {"ID", "Username", "Address", "Amount", "PaymentMethod", "Status", "PaymentDate"};
        database.viewRecords(sql, headers, columns);
    }

    private void manageMaintenance() {
        System.out.println("\n--- All Maintenance Requests ---");
        String sql = "SELECT m.ID, u.Username, h.Address, m.Description, m.Urgency, m.Status, m.RequestDate " +
                    "FROM tbl_maintenance m " +
                    "JOIN tbl_users u ON m.UserID = u.ID " +
                    "JOIN tbl_houses h ON m.HouseID = h.ID " +
                    "ORDER BY m.RequestDate DESC";
        String[] headers = {"Req ID", "Username", "Address", "Description", "Urgency", "Status", "Request Date"};
        String[] columns = {"ID", "Username", "Address", "Description", "Urgency", "Status", "RequestDate"};
        database.viewRecords(sql, headers, columns);
        
        System.out.println("\n--- Update Maintenance Status ---");
        System.out.print("Enter Maintenance ID to update (0 to skip): ");
        int maintId = sc.nextInt();
        sc.nextLine();
        
        if (maintId > 0) {
            System.out.print("Enter new status (Pending/In Progress/Completed): ");
            String newStatus = sc.nextLine();
            String updateSql = "UPDATE tbl_maintenance SET Status = ? WHERE ID = ?";
            database.updateRecord(updateSql, newStatus, maintId);
            System.out.println("✅ Maintenance status updated!");
        }
    }

    private void viewSystemReports() {
        System.out.println("\n--- System Reports ---");
        
        try {
            String housesSql = "SELECT COUNT(*) as total FROM tbl_houses";
            List<Map<String, Object>> houses = database.fetchRecords(housesSql);
            System.out.println("🏠 Total Houses: " + houses.get(0).get("total"));
            
            String usersSql = "SELECT COUNT(*) as total FROM tbl_users";
            List<Map<String, Object>> users = database.fetchRecords(usersSql);
            System.out.println("👥 Total Users: " + users.get(0).get("total"));
            
            String bookingsSql = "SELECT COUNT(*) as total FROM tbl_reservations";
            List<Map<String, Object>> bookings = database.fetchRecords(bookingsSql);
            System.out.println("📋 Total Bookings: " + bookings.get(0).get("total"));
            
            String revenueSql = "SELECT SUM(Amount) as total FROM tbl_payments WHERE Status = 'Completed'";
            List<Map<String, Object>> revenue = database.fetchRecords(revenueSql);
            Object revenueTotal = revenue.get(0).get("total");
            System.out.printf("💰 Total Revenue: $%.2f%n", revenueTotal != null ? Double.parseDouble(revenueTotal.toString()) : 0.0);
            
            String maintSql = "SELECT COUNT(*) as total FROM tbl_maintenance WHERE Status = 'Pending'";
            List<Map<String, Object>> maintenance = database.fetchRecords(maintSql);
            System.out.println("🔧 Pending Maintenance: " + maintenance.get(0).get("total"));
            
            // Additional statistics
            String availableHousesSql = "SELECT COUNT(*) as total FROM tbl_houses WHERE Status = 'Available'";
            List<Map<String, Object>> availableHouses = database.fetchRecords(availableHousesSql);
            System.out.println("✅ Available Houses: " + availableHouses.get(0).get("total"));
            
            String rentedHousesSql = "SELECT COUNT(*) as total FROM tbl_houses WHERE Status = 'Rented'";
            List<Map<String, Object>> rentedHouses = database.fetchRecords(rentedHousesSql);
            System.out.println("🔴 Rented Houses: " + rentedHouses.get(0).get("total"));
            
        } catch (Exception e) {
            System.out.println("❌ Error generating reports: " + e.getMessage());
        }
    }
}