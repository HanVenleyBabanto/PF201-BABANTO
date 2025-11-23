package rentalh;

import Config.config;
import java.util.Scanner;
import java.util.List;
import java.util.Map;

public class RentalH {
    
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            config database = new config();
            int respo;
            
            do {
                System.out.println("\n====================================");
                System.out.println("    HOUSE RENTAL RECORDING SYSTEM");
                System.out.println("====================================");
                System.out.println("1. Login");
                System.out.println("2. Register");
                System.out.println("3. View Available Houses");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");
                
                respo = sc.nextInt();
                sc.nextLine();
                
                switch (respo) {
                    case 1:
                        loginUser(sc, database);
                        break;
                        
                    case 2: 
                        registerUser(sc, database);
                        break;
                        
                    case 3:
                        viewAvailableHouses(database);
                        break;
                        
                    case 4: 
                        System.out.println("Thank you for using the system!");
                        config.closeConnection();
                        break;
                        
                    default:
                        System.out.println("❌ Invalid choice!");
                }
                
            } while (respo != 4);
        }
    }
    
    private static void loginUser(Scanner sc, config database) {
        System.out.print("Enter Username: ");
        String username = sc.nextLine();
        System.out.print("Enter Password: ");
        String password = sc.nextLine();
        
        String hashedPassword = database.hashPassword(password);
        String loginQuery = "SELECT * FROM tbl_users WHERE Username = ? AND Password = ?";
        
        List<Map<String, Object>> users = database.fetchRecords(loginQuery, username, hashedPassword);
        
        if (!users.isEmpty()) {
            Map<String, Object> user = users.get(0);
            int userId = Integer.parseInt(user.get("ID").toString());
            String userType = (String) user.get("UserType");
            String userName = getFullName(user);
            
            System.out.println("✅ LOGIN SUCCESS! Welcome, " + userName + "!");
            
            if ("Admin".equalsIgnoreCase(userType)) {
                Admin admin = new Admin(userId, userName);
            } else {
                Customer customer = new Customer(userId, userName);
            }
        } else {
            System.out.println("❌ LOGIN FAILED! Invalid username or password.");
        }
    }
    
    private static void registerUser(Scanner sc, config database) {
        System.out.println("\n--- User Registration ---");
        System.out.print("Enter Username: ");
        String regUsername = sc.nextLine();
        System.out.print("Enter Password: ");
        String regPassword = sc.nextLine();
        System.out.print("Enter Full Name: ");
        String fullName = sc.nextLine();
        System.out.print("Enter Email: ");
        String regEmail = sc.nextLine();
        System.out.print("Enter Phone: ");
        String phone = sc.nextLine();
        System.out.print("Enter User Type (Customer/Admin): ");
        String userType = sc.nextLine();
        
        
        String checkUser = "SELECT * FROM tbl_users WHERE Username = ?";
        List<Map<String, Object>> existingUsers = database.fetchRecords(checkUser, regUsername);
        
        if (!existingUsers.isEmpty()) {
            System.out.println("❌ Username already exists! Please choose another one.");
            return;
        }
        
        String hashedRegPassword = database.hashPassword(regPassword);
        String insertUser = "INSERT INTO tbl_users (Username, Password, FullName, Email, Phone, UserType) VALUES (?, ?, ?, ?, ?, ?)";
        database.insertRecord(insertUser, regUsername, hashedRegPassword, fullName, regEmail, phone, userType);
        System.out.println("✅ REGISTRATION SUCCESSFUL! You can now login.");
    }
    
    private static void viewAvailableHouses(config database) {
        System.out.println("\n--- Available Houses ---");
        String availableHouses = "SELECT * FROM tbl_houses WHERE Status = 'Available'";
        String[] houseHeaders = {"ID", "Address", "Rent", "Bedrooms", "Status"};
        String[] houseColumns = {"ID", "Address", "Rent", "Bedrooms", "Status"};
        database.viewRecords(availableHouses, houseHeaders, houseColumns);
    }
    
    private static String getFullName(Map<String, Object> user) {
        String fullName = (String) user.get("FullName");
        if (fullName == null || fullName.trim().isEmpty()) {
            fullName = (String) user.get("Username");
        }
        return fullName;
    }
}