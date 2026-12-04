import java.util.ArrayList;
import java.util.Scanner;

// The simple screen of the program: a text menu in the console.
public class Main {
    static Scanner input = new Scanner(System.in);
    static Bank bank = new Bank();

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("      Welcome to Simple Bank System");
        System.out.println("=====================================");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Create new account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            String choice = ask("Choose: ");

            if (choice.equals("1")) {
                createAccount();
            } else if (choice.equals("2")) {
                login();
            } else if (choice.equals("3")) {
                running = false;
            } else {
                System.out.println("Please choose 1, 2 or 3.");
            }
        }
        System.out.println("Thank you for using Simple Bank. Goodbye!");
    }

    static void createAccount() {
        try {
            System.out.println("1. Savings account (minimum 100, earns interest)");
            System.out.println("2. Current account (can go down to -500)");
            String type = ask("Account type: ");
            String name = ask("Your full name: ");
            String pin = ask("Choose a 4-digit PIN: ");
            double opening = askAmount("Opening amount: ");

            Account account = bank.createAccount(type, name, pin, opening);
            System.out.println("Account created! Your account number is " + account.getAccountNumber()
                    + ". Please remember it.");
        } catch (exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void login() {
        try {
            String number = ask("Account number: ");
            String pin = ask("PIN: ");
            Account account = bank.login(number, pin);
            System.out.println("Welcome, " + account.getOwnerName() + "!");
            accountMenu(account);
        } catch (exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void accountMenu(Account account) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("--- " + account.getAccountType() + " account " + account.getAccountNumber() + " ---");
            System.out.println("1. Check balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer money");
            System.out.println("5. Transaction history");
            System.out.println("6. Change PIN");
            System.out.println("7. Add interest (savings only)");
            System.out.println("8. Close account");
            System.out.println("9. Logout");
            String choice = ask("Choose: ");

            try {
                if (choice.equals("1")) {
                    System.out.println("Your balance is " + String.format("%.2f", account.getBalance()));
                } else if (choice.equals("2")) {
                    bank.deposit(account, askAmount("Amount to deposit: "));
                    System.out.println("Done. New balance: " + String.format("%.2f", account.getBalance()));
                } else if (choice.equals("3")) {
                    bank.withdraw(account, askAmount("Amount to withdraw: "));
                    System.out.println("Done. New balance: " + String.format("%.2f", account.getBalance()));
                } else if (choice.equals("4")) {
                    String toNumber = ask("Receiver account number: ");
                    bank.transfer(account, toNumber, askAmount("Amount to transfer: "));
                    System.out.println("Transfer done. New balance: " + String.format("%.2f", account.getBalance()));
                } else if (choice.equals("5")) {
                    showHistory(account);
                } else if (choice.equals("6")) {
                    String oldPin = ask("Old PIN: ");
                    String newPin = ask("New 4-digit PIN: ");
                    bank.changePin(account, oldPin, newPin);
                    System.out.println("PIN changed.");
                } else if (choice.equals("7")) {
                    double interest = bank.addInterest(account);
                    System.out.println("Interest added: " + String.format("%.2f", interest));
                } else if (choice.equals("8")) {
                    String pin = ask("Enter your PIN to confirm: ");
                    double money = account.getBalance();
                    bank.closeAccount(account, pin);
                    System.out.println("Account closed. Please take your money: " + String.format("%.2f", money));
                    loggedIn = false;
                } else if (choice.equals("9")) {
                    System.out.println("You are logged out.");
                    loggedIn = false;
                } else {
                    System.out.println("Please choose a number from 1 to 9.");
                }
            } catch (exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void showHistory(Account account) {
        ArrayList<Transaction> history = bank.getHistory(account.getAccountNumber());
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println("---- Transaction history ----");
        for (Transaction t : history) {
            System.out.println(t);
        }
    }

    // Show a question and return what the user typed
    static String ask(String question) {
        System.out.print(question);
        return input.nextLine().trim();
    }

    // Same as ask, but the answer must be a number
    static double askAmount(String question) throws exception {
        String text = ask(question);
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new exception("Please enter a valid number.");
        }
    }
}
