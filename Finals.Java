import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Scanner;
import java.sql.ResultSet;


public class Finals {

    static Connection con;
    static int currentUserId = -1;

    public static void main(String[] args) {
        final String url  = "jdbc:mysql://localhost:3306/bill_tracker";
        final String user = "root";
        final String pass = "iacademy1$";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, pass);
            System.out.println("Connected to: " + con.getCatalog());

            Scanner sc = new Scanner(System.in);
            boolean appRunning = true;

            while (appRunning) {
                System.out.println("\n===== Welcome =====");
                System.out.println("1 - Login");
                System.out.println("2 - Register");
                System.out.println("0 - Exit");
                System.out.print("Choose: ");
                int c = sc.nextInt(); sc.nextLine();

                switch (c) {
                    case 1: if (login(sc)) mainMenu(sc); break;
                    case 2: register(sc); break;
                    case 0: appRunning = false; break;
                    default: System.out.println("Invalid choice.");
                }
            }
            System.out.println("Goodbye.");
            con.close();
            sc.close();
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }

    }

    static boolean login(Scanner sc) {
        System.out.println("\n--- Login ---");
        System.out.print("Username: "); String username = sc.nextLine();
        System.out.print("Password: "); String password = sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT user_id FROM users WHERE username = ? AND password = ? AND is_deleted = 0"
            );
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                currentUserId = rs.getInt("user_id");
                System.out.println("Login successful. Welcome, " + username + ".");
                return true;
            } else {
                System.out.println("Invalid username or password.");
                return false;
            }
        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }

    static void register(Scanner sc) {
        System.out.println("\n--- Register ---");
        System.out.print("Username: "); String username = sc.nextLine();
        System.out.print("Password: "); String password = sc.nextLine();
        System.out.print("Address: ");  String address  = sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (username, password, address) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, address);
            ps.executeUpdate();

            var keys = ps.getGeneratedKeys();
            if (keys.next()) {
                System.out.println("Account created. user_id = " + keys.getInt(1));
            }
        } catch (Exception e) {
            System.out.println("Register failed: " + e.getMessage());
        }
    }

    static void mainMenu(Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== Main Menu (user_id " + currentUserId + ") =====");
            System.out.println("1  - View profile");
            System.out.println("2  - Edit password");
            System.out.println("3  - Edit address");
            System.out.println("4  - Add email");
            System.out.println("5  - Add phone");
            System.out.println("6  - Add credit card");
            System.out.println("7  - List credit cards");
            System.out.println("8  - Add fixed subscription");
            System.out.println("9  - List fixed subscriptions");
            System.out.println("10 - Delete fixed subscription");
            System.out.println("11 - Change fixed subscription's card");
            System.out.println("12 - Add variable subscription");
            System.out.println("13 - Add variable payment");
            System.out.println("14 - Toggle variable active flag");
            System.out.println("15 - Delete variable subscription");
            System.out.println("16 - Yearly expense report");
            System.out.println("0  - Logout");
            System.out.print("Choose: ");
            choice = sc.nextInt(); sc.nextLine();

            switch (choice) {
                case 1:  viewProfile(sc);      break;
                case 2:  editPassword(sc);     break;
                case 3:  editAddress(sc);      break;
                case 4:  addEmail(sc);         break;
                case 5:  addPhone(sc);         break;
                case 6:  addCreditCard(sc);    break;
                case 7:  listCreditCards(sc);  break;
                case 8:  addFixedSub(sc);      break;
                case 9:  listFixedSubs(sc);    break;
                case 10: deleteFixedSub(sc);   break;
                case 11: changeSubCard(sc);    break;
                case 12: addVariableSub(sc);   break;
                case 13: addVariablePayment(sc); break;
                case 14: toggleVariableActive(sc); break;
                case 15: deleteVariableSub(sc); break;
                case 16: yearlyReport(sc);     break;
                case 0:  currentUserId = -1; System.out.println("Logged out."); break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    static void viewProfile(Scanner sc) {
        System.out.println("\n--- My Profile ---");

        try {
            // Part 1: the user's own row
            PreparedStatement ps1 = con.prepareStatement(
                    "SELECT username, password, address FROM users " +
                            "WHERE user_id = ? AND is_deleted = 0"
            );
            ps1.setInt(1, currentUserId);
            ResultSet rs1 = ps1.executeQuery();

            if (!rs1.next()) {
                System.out.println("Profile not found.");
                return;
            }

            System.out.println("Username : " + rs1.getString("username"));
            System.out.println("Password : " + rs1.getString("password"));
            System.out.println("Address  : " + rs1.getString("address"));

            // Part 2: emails — JOIN users with contact_details filtered to EMAIL
            System.out.println("\nEmails:");
            PreparedStatement ps2 = con.prepareStatement(
                    "SELECT c.value " +
                            "FROM users u JOIN contact_details c ON u.user_id = c.user_id " +
                            "WHERE u.user_id = ? AND c.type = 'EMAIL' " +
                            "AND u.is_deleted = 0 AND c.is_deleted = 0"
            );
            ps2.setInt(1, currentUserId);
            ResultSet rs2 = ps2.executeQuery();

            boolean anyEmail = false;
            while (rs2.next()) {
                System.out.println("  - " + rs2.getString("value"));
                anyEmail = true;
            }
            if (!anyEmail) System.out.println("  (none)");

            // Part 3: phones — same JOIN, filtered to PHONE
            System.out.println("\nPhones:");
            PreparedStatement ps3 = con.prepareStatement(
                    "SELECT c.value " +
                            "FROM users u JOIN contact_details c ON u.user_id = c.user_id " +
                            "WHERE u.user_id = ? AND c.type = 'PHONE' " +
                            "AND u.is_deleted = 0 AND c.is_deleted = 0"
            );
            ps3.setInt(1, currentUserId);
            ResultSet rs3 = ps3.executeQuery();

            boolean anyPhone = false;
            while (rs3.next()) {
                System.out.println("  - " + rs3.getString("value"));
                anyPhone = true;
            }
            if (!anyPhone) System.out.println("  (none)");

        } catch (Exception e) {
            System.out.println("Error loading profile: " + e.getMessage());
        }
    }

    static void editPassword(Scanner sc) {
        System.out.println("\n--- Edit Password ---");
        System.out.print("Current password: "); String current = sc.nextLine();
        System.out.print("New password: ");     String newPass = sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE users SET password = ? WHERE user_id = ? AND password = ? AND is_deleted = 0"
            );
            ps.setString(1, newPass);
            ps.setInt(2, currentUserId);
            ps.setString(3, current);

            int rows = ps.executeUpdate();
            if (rows == 1) System.out.println("Password updated.");
            else           System.out.println("Current password is wrong. No change.");
        } catch (Exception e) {
            System.out.println("Error updating password: " + e.getMessage());
        }
    }

    static void editAddress(Scanner sc) {
        System.out.println("\n--- Edit Address ---");
        System.out.print("New address: "); String newAddress = sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE users SET address = ? WHERE user_id = ? AND is_deleted = 0"
            );
            ps.setString(1, newAddress);
            ps.setInt(2, currentUserId);

            int rows = ps.executeUpdate();
            if (rows == 1) System.out.println("Address updated.");
            else           System.out.println("No change made.");
        } catch (Exception e) {
            System.out.println("Error updating address: " + e.getMessage());
        }
    }

    static void addEmail(Scanner sc) {
        System.out.println("\n--- Add Email ---");
        System.out.print("Email: "); String email = sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO contact_details (user_id, type, value) VALUES (?, 'EMAIL', ?)"
            );
            ps.setInt(1, currentUserId);
            ps.setString(2, email);
            ps.executeUpdate();
            System.out.println("Email added.");
        } catch (Exception e) {
            System.out.println("Error adding email: " + e.getMessage());
        }
    }

    static void addPhone(Scanner sc) {
        System.out.println("\n--- Add Phone ---");
        System.out.print("Phone: "); String phone = sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO contact_details (user_id, type, value) VALUES (?, 'PHONE', ?)"
            );
            ps.setInt(1, currentUserId);
            ps.setString(2, phone);
            ps.executeUpdate();
            System.out.println("Phone added.");
        } catch (Exception e) {
            System.out.println("Error adding phone: " + e.getMessage());
        }
    }

    static void addCreditCard(Scanner sc) {
        System.out.println("\n--- Add Credit Card ---");
        System.out.print("Card name: "); String cardName = sc.nextLine();
        System.out.print("Card number (20 characters pls!): "); String cardNumber = sc.nextLine();
        System.out.print("Bank: "); String bank = sc.nextLine();
        System.out.print("Expiry date (yyyy-mm-dd): "); String expiry = sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO credit_cards(user_id, card_name, card_number, bank, expiry_date) " +
                            "VALUES (?, ?, ?, ?, ?)"
            );
            ps.setInt(1, currentUserId);
            ps.setString(2, cardName);
            ps.setString(3, cardNumber);
            ps.setString(4, bank);
            ps.setString(5, expiry);
            ps.executeUpdate();
            System.out.println("Credit Card Added.");
        } catch (Exception e) {
            System.out.println("ERROR ADDING CREDIT CARD: " + e.getMessage());
        }
    }

    static void listCreditCards(Scanner sc) {
        System.out.println("\n--- CREDIT CARDS ---");

        try {
            PreparedStatement ps = con.prepareStatement (
                    "SELECT card_id, card_name, card_number, bank, expiry_date " +
                            "FROM credit_cards WHERE user_id = ? AND is_deleted = 0"
            );
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            boolean anyCard = false;
            while (rs.next()) {
                System.out.println("Card ID : " + rs.getInt("card_id"));
                System.out.println("Card Name : " + rs.getString("card_name"));
                System.out.println("Card Number : " + rs.getString("card_number"));
                System.out.println("Bank : " + rs.getString("bank"));
                System.out.println("Expiry Date : " + rs.getString("expiry_date"));
                System.out.println();
                anyCard = true;
            }
            if (!anyCard)System.out.println("   [null]");
        }catch (Exception e) {
            System.out.println("Error loading credit cards: " + e.getMessage());
        }
    }

    static void addFixedSub(Scanner sc) {
        System.out.println("\n--- ADD A FIXED SUBSCRIPTION ---");
        System.out.print("Subscription name: "); String name = sc.nextLine();
        System.out.println("1 = [WORK] || 2 = [HOUSEHOLD] || 3 = [LEISURE]");
        System.out.print("Choose Category: "); int category = sc.nextInt(); sc.nextLine();
        System.out.print("Cost: "); double cost = Double.parseDouble(sc.nextLine());
        System.out.println("RATE TYPE: 1 = [MONTHLY] || 2 = [YEARLY]");
        System.out.print("Choose: "); int rate = sc.nextInt(); sc.nextLine();
        String rateType = (rate == 1) ? "MONTHLY" : "YEARLY"; // imma be fr, i winged this shit
        System.out.print("Start Date [YYYY - MM - DD]: "); String startDate = sc.nextLine();
        System.out.print("Contract Duration (months): "); int duration = sc.nextInt(); sc.nextLine();
        System.out.print ("Minimum Term (months: "); int minTerm = sc.nextInt(); sc.nextLine();

        listCreditCards(sc);
        System.out.print("Credit Card ID to use: "); int cardId = sc.nextInt(); sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement (
                    "INSERT INTO fixed_subscriptions (user_id, name, category_id, cost, rate_type, "
                            + "start_date, duration_months, minum_term_months, card_id) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setInt(1, currentUserId);
            ps.setString(2, name);
            ps.setInt(3, category);
            ps.setDouble(4, cost);
            ps.setString(5, rateType);
            ps.setString(6, startDate);
            ps.setInt(7, duration);
            ps.setInt(8, minTerm);
            ps.setInt(9, cardId);
            ps.executeUpdate();
            System.out.println("FIXED SUBSCRIPTION ADDED!!");
        } catch (Exception e) {
            System.out.println("Error adding fixed subscription " + e.getMessage());
        }
    }

    static void listFixedSubs(Scanner sc) {
        System.out.println("\n--- FIXED SUBSCRIPTION ---");

        try {
            PreparedStatement ps = con.prepareStatement (
                    "SELECT f.fixed_id, f.name, cat.name AS category, f.cost, f.rate_type, "
                            + "f.start_date, f.duration_months, f.minum_term_months, cc.card_name "
                            + "FROM fixed_subscriptions f "
                            + "JOIN categories cat ON cat.category_id = f.category_id "
                            + "JOIN credit_cards cc ON cc.card_id = f.card_id "
                            + "WHERE f.user_id = ? AND f.is_deleted = 0 AND cc.is_deleted = 0"
            );
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            boolean anySub = false;
            while (rs.next()) {
                System.out.println("Subscription ID : " + rs.getInt("fixed_id"));
                System.out.println("Name : " + rs.getString("name"));
                System.out.println("Category : " + rs.getString("category"));
                System.out.println("Cost : " + rs.getDouble("cost") + " (" + rs.getString("rate_type") + ")");
                System.out.println("Start Date : " + rs.getString("start_date"));
                System.out.println("Duration : " + rs.getInt("duration_months")+ " months");
                System.out.println("Minimum Term : " + rs.getInt("minum_term_months") + " months");
                System.out.println("Credit Card : " + rs.getString("card_name"));
                System.out.println();
                anySub = true;
            }
            if (!anySub) System.out.println("   [NULL]");
        } catch (Exception e) {
            System.out.println("ERROR LOADING FIXED SUBSCRIPTION!!!!: " + e.getMessage());
        }
    }

    static void deleteFixedSub(Scanner sc){
        System.out.println("\n--- DELETE FIXED SUBSCRIPTION ---");
        listFixedSubs(sc);
        System.out.print("Subscription ID to delete: "); int fixedId = sc.nextInt(); sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE fixed_subscriptions SET is_deleted = 1 " + "WHERE fixed_id = ? AND user_id = ? AND is_deleted = 0"
            );
            ps.setInt(1, fixedId);
            ps.setInt(2, currentUserId);

            int rows =  ps.executeUpdate();
            if (rows == 1) System.out.println("FIXED SUBSCRIPTION DELETED!!!!");
            else System.out.println("SUBSCRIPTION NOT FOUND, SYSTEM CANT MAKE A CHANGE!!!!");
        } catch (Exception e) {
            System.out.println("Error deleting fixed Subscription: " + e.getMessage());
        }
    }

    static void changeSubCard(Scanner sc) {
        System.out.println("\n--- CHANGE FIXED SUBSCRIPTION'S CARD ---");
        listFixedSubs(sc);
        System.out.print("Subscription ID: "); int fixedId = sc.nextInt(); sc.nextLine();
        listCreditCards(sc);
        System.out.print("new credit card ID: "); int cardId = sc.nextInt(); sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE fixed_subscriptions SET card_id = ? " +
                            "WHERE fixed_id = ? AND user_id = ? AND is_deleted = 0"
            );
            ps.setInt(1, cardId);
            ps.setInt(2, fixedId);
            ps.setInt(3, currentUserId);

            int rows = ps.executeUpdate();
            if (rows == 1) System.out.println("Credit card Update");
            else System.out.println("SUBSCRIPTION NOT FOUND, NO CHANGES CAN BE MADE");
        } catch (Exception e) {
            System.out.println("ERROR CHANGING CREDIT CARD: " + e.getMessage());
        }
    }

    static void addVariableSub(Scanner sc) {
        System.out.println("\n--- Add Variable Subscription ---");
        System.out.print("Subscription name: "); String name = sc.nextLine();
        System.out.println("Category: 1 = Work, 2 = Household, 3 = Leisure");
        System.out.print("Choose: "); int category = sc.nextInt(); sc.nextLine();
        System.out.print("Start date (yyyy-mm-dd): "); String startDate = sc.nextLine();

        listCreditCards(sc);
        System.out.print("Credit card ID to use: "); int cardId = sc.nextInt(); sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO variable_subscriptions " +
                            "(user_id, name, category_id, start_date, card_id) " +
                            "VALUES (?, ?, ?, ?, ?)"
            );
            ps.setInt(1, currentUserId);
            ps.setString(2, name);
            ps.setInt(3, category);
            ps.setString(4, startDate);
            ps.setInt(5, cardId);
            ps.executeUpdate();
            System.out.println("Variable subscription added.");
        } catch (Exception e) {
            System.out.println("Error adding variable subscription: " + e.getMessage());
        }
    }

    static void addVariablePayment(Scanner sc) {
        System.out.println("\n--- Add Variable Payment ---");

        System.out.println("Your variable subscriptions:");
        try {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT var_id, name FROM variable_subscriptions " +
                            "WHERE user_id = ? AND is_deleted = 0"
            );
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            boolean any = false;
            while (rs.next()) {
                System.out.println("  var_id " + rs.getInt("var_id") + " : " + rs.getString("name"));
                any = true;
            }
            if (!any) {
                System.out.println("  (none — add a variable subscription first)");
                return;
            }
        } catch (Exception e) {
            System.out.println("Error loading variable subscriptions: " + e.getMessage());
            return;
        }

        System.out.print("Variable subscription ID: "); int varId = sc.nextInt(); sc.nextLine();
        System.out.print("Payment year: "); int year = sc.nextInt(); sc.nextLine();
        System.out.print("Payment month (1-12): ");     int month = sc.nextInt(); sc.nextLine();
        System.out.print("Amount paid: ");              double amount = Double.parseDouble(sc.nextLine());

        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO variable_entries (var_id, pay_year, pay_month, amount) " +
                            "VALUES (?, ?, ?, ?)"
            );
            ps.setInt(1, varId);
            ps.setInt(2, year);
            ps.setInt(3, month);
            ps.setDouble(4, amount);
            ps.executeUpdate();
            System.out.println("Variable payment added.");
        } catch (Exception e) {
            System.out.println("Error adding variable payment: " + e.getMessage());
        }
    }

    static void toggleVariableActive(Scanner sc) {
        System.out.println("\n--- Toggle Variable Subscription Active Flag ---");

        try {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT var_id, name, is_active FROM variable_subscriptions " +
                            "WHERE user_id = ? AND is_deleted = 0"
            );
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            boolean any = false;
            while (rs.next()) {
                String status = rs.getInt("is_active") == 1 ? "ACTIVE" : "INACTIVE";
                System.out.println("  var_id " + rs.getInt("var_id") + " : "
                        + rs.getString("name") + " [" + status + "]");
                any = true;
            }
            if (!any) {
                System.out.println("  (no variable subscriptions)");
                return;
            }
        } catch (Exception e) {
            System.out.println("Error loading: " + e.getMessage());
            return;
        }

        System.out.print("Variable subscription ID to toggle: "); int varId = sc.nextInt(); sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE variable_subscriptions SET is_active = NOT is_active " +
                            "WHERE var_id = ? AND user_id = ? AND is_deleted = 0"
            );
            ps.setInt(1, varId);
            ps.setInt(2, currentUserId);
            int rows = ps.executeUpdate();
            if (rows == 1) System.out.println("Active flag toggled.");
            else System.out.println("Variable subscription not found. No change.");
        } catch (Exception e) {
            System.out.println("Error toggling: " + e.getMessage());
        }
    }

    static void deleteVariableSub(Scanner sc) {
        System.out.println("\n--- Delete Variable Subscription ---");

        // List the user's active (non-deleted) variable subs so they know which id to enter
        try {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT var_id, name, is_active FROM variable_subscriptions " +
                            "WHERE user_id = ? AND is_deleted = 0"
            );
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            boolean any = false;
            while (rs.next()) {
                String status = rs.getInt("is_active") == 1 ? "ACTIVE" : "INACTIVE";
                System.out.println("  var_id " + rs.getInt("var_id") + " : "
                        + rs.getString("name") + " [" + status + "]");
                any = true;
            }
            if (!any) {
                System.out.println("  (no variable subscriptions)");
                return;
            }
        } catch (Exception e) {
            System.out.println("Error loading: " + e.getMessage());
            return;
        }

        System.out.print("Variable subscription ID to delete: ");
        int varId = sc.nextInt(); sc.nextLine();

        try {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE variable_subscriptions SET is_deleted = 1 " +
                            "WHERE var_id = ? AND user_id = ? AND is_deleted = 0"
            );
            ps.setInt(1, varId);
            ps.setInt(2, currentUserId);
            int rows = ps.executeUpdate();
            if (rows == 1) System.out.println("Variable subscription deleted.");
            else System.out.println("Variable subscription not found. No change.");
        } catch (Exception e) {
            System.out.println("Error deleting: " + e.getMessage());
        }
    }

    static void yearlyReport(Scanner sc) {
        System.out.println("\n--- Yearly Expense Report ---");
        System.out.print("Year to report: ");
        int year = sc.nextInt(); sc.nextLine();

        try {
            // UNION ALL combines fixed and variable into one rowset, then outer
            // GROUP BY category aggregates both sources per category.
            String sql =
                    "SELECT category, SUM(amount) AS total FROM ( " +
                            "  SELECT cat.name AS category, " +
                            "         CASE WHEN f.rate_type = 'MONTHLY' THEN f.cost * 12 ELSE f.cost END AS amount " +
                            "  FROM fixed_subscriptions f " +
                            "  JOIN categories cat ON cat.category_id = f.category_id " +
                            "  WHERE f.user_id = ? AND f.is_deleted = 0 " +
                            "  UNION ALL " +
                            "  SELECT cat.name AS category, vp.amount AS amount " +
                            "  FROM variable_entries vp " +
                            "  JOIN variable_subscriptions vs ON vs.var_id = vp.var_id " +
                            "  JOIN categories cat ON cat.category_id = vs.category_id " +
                            "  WHERE vs.user_id = ? AND vp.pay_year = ? " +
                            "    AND vp.is_deleted = 0 AND vs.is_deleted = 0 " +
                            ") t " +
                            "GROUP BY category " +
                            "ORDER BY category";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ps.setInt(2, currentUserId);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();

            System.out.println();
            System.out.printf("%-15s %12s%n", "Category", "Total");
            System.out.println("-------------------------");
            double grand = 0;
            boolean any = false;
            while (rs.next()) {
                String cat  = rs.getString("category");
                double tot  = rs.getDouble("total");
                System.out.printf("%-15s %12.2f%n", cat, tot);
                grand += tot;
                any = true;
            }
            System.out.println("-------------------------");
            if (!any) System.out.println("(no expenses recorded for " + year + ")");
            System.out.printf("%-15s %12.2f%n", "GRAND TOTAL", grand);

        } catch (Exception e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }
}