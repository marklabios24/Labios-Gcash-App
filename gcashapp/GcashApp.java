// GcashApp.java (Main class for testing UserAuthentication)
package gcashapp;

import java.util.Scanner;

public class GcashApp {
    public static void main(String[] args) {
        UserAuthentication auth = new UserAuthentication();
        CashOut cashOut = new CashOut();
        Scanner scanner = new Scanner(System.in);
        int currentUserId = -1;

        while (true) {
            System.out.println("Welcome to GcashApp");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Change PIN");
            System.out.println("4. Cash Out");
            System.out.println("5. Logout");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter number: ");
                    String number = scanner.nextLine();
                    System.out.print("Enter 4-digit PIN: ");
                    String pin = scanner.nextLine();
                    auth.register(name, email, number, pin);
                    break;

                case 2:
                    System.out.print("Enter email: ");
                    String loginEmail = scanner.nextLine();
                    System.out.print("Enter PIN: ");
                    String loginPin = scanner.nextLine();
                    currentUserId = auth.login(loginEmail, loginPin);
                    break;

                case 3:
                    if (currentUserId != -1) {
                        System.out.print("Enter new PIN: ");
                        String newPin = scanner.nextLine();
                        auth.changePin(currentUserId, newPin);
                    } else {
                        System.out.println("You must login first.");
                    }
                    break;

                case 4:
                    if (currentUserId != -1) {
                        System.out.print("Enter amount to cash out: ");
                        double amount = scanner.nextDouble();
                        scanner.nextLine();
                        cashOut.cashOut(currentUserId, amount);
                    } else {
                        System.out.println("You must login first.");
                    }
                    break;

                case 5:
                    auth.logout();
                    currentUserId = -1;
                    break;

                case 6:
                    System.out.println("Exiting GcashApp. Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid option. Try again.");
            }

            System.out.println();
        }
    }
}
