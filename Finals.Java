package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;


public class Finals {

    static int currentUserId = -1;

    public static void main(String[] args) {
        final String url  = "jdbc:mysql://localhost:3306/bill_tracker";
        final String user = "root";
        final String pass = "iacademy1$";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, user, pass);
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
        System.out.print("Username: "); String u = sc.nextLine();
        System.out.print("Password: "); String p = sc.nextLine();
        currentUserId = 1;   // stub: always succeed so we can see the menu
        System.out.println("[login stub: " + u + " / " + p + " → pretending user_id=1]");
        return true;
    }

    static void register(Scanner sc) {
        System.out.println("\n--- Register ---");
        System.out.print("Username: "); sc.nextLine();
        System.out.print("Password: "); sc.nextLine();
        System.out.print("Address: ");  sc.nextLine();
        System.out.println("[register stub]");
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

    // --- stubs: every feature prints this until we implement it ---
    static void viewProfile(Scanner sc)        { System.out.println("[viewProfile - stub]"); }
    static void editPassword(Scanner sc)       { System.out.println("[editPassword - stub]"); }
    static void editAddress(Scanner sc)        { System.out.println("[editAddress - stub]"); }
    static void addEmail(Scanner sc)           { System.out.println("[addEmail - stub]"); }
    static void addPhone(Scanner sc)           { System.out.println("[addPhone - stub]"); }
    static void addCreditCard(Scanner sc)      { System.out.println("[addCreditCard - stub]"); }
    static void listCreditCards(Scanner sc)    { System.out.println("[listCreditCards - stub]"); }
    static void addFixedSub(Scanner sc)        { System.out.println("[addFixedSub - stub]"); }
    static void listFixedSubs(Scanner sc)      { System.out.println("[listFixedSubs - stub]"); }
    static void deleteFixedSub(Scanner sc)     { System.out.println("[deleteFixedSub - stub]"); }
    static void changeSubCard(Scanner sc)      { System.out.println("[changeSubCard - stub]"); }
    static void addVariableSub(Scanner sc)     { System.out.println("[addVariableSub - stub]"); }
    static void addVariablePayment(Scanner sc) { System.out.println("[addVariablePayment - stub]"); }
    static void toggleVariableActive(Scanner sc){ System.out.println("[toggleVariableActive - stub]"); }
    static void deleteVariableSub(Scanner sc)  { System.out.println("[deleteVariableSub - stub]"); }
    static void yearlyReport(Scanner sc)       { System.out.println("[yearlyReport - stub]"); }

}