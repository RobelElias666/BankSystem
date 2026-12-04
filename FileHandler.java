import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

// This class is the only one that talks to the text files,
// so the rest of the program does not care how data is saved.
public class FileHandler {
    private String accountFile = "accounts.txt";
    private String transactionFile = "transactions.txt";

    public void saveAccounts(ArrayList<Account> accounts) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(accountFile));
            for (Account account : accounts) {
                writer.println(account.toFileLine());
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("Could not save accounts: " + e.getMessage());
        }
    }

    public ArrayList<Account> loadAccounts() {
        ArrayList<Account> accounts = new ArrayList<Account>();
        File file = new File(accountFile);
        if (!file.exists()) {
            return accounts;   // first time running, no file yet
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                String type = parts[0];
                String number = parts[1];
                String name = parts[2];
                String pin = parts[3];
                double balance = Double.parseDouble(parts[4]);

                if (type.equals("SAVINGS")) {
                    accounts.add(new SavingsAccount(number, name, pin, balance));
                } else {
                    accounts.add(new CurrentAccount(number, name, pin, balance));
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Could not read accounts: " + e.getMessage());
        }
        return accounts;
    }

    // Add one new line at the end of the history file
    public void addTransaction(Transaction transaction) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(transactionFile, true));
            writer.println(transaction.toFileLine());
            writer.close();
        } catch (IOException e) {
            System.out.println("Could not save transaction: " + e.getMessage());
        }
    }

    public ArrayList<Transaction> loadTransactions() {
        ArrayList<Transaction> list = new ArrayList<Transaction>();
        File file = new File(transactionFile);
        if (!file.exists()) {
            return list;
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] p = line.split("\\|");
                list.add(new Transaction(p[0], p[1], Double.parseDouble(p[2]),
                        Double.parseDouble(p[3]), p[4]));
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Could not read transactions: " + e.getMessage());
        }
        return list;
    }

    // Used when an account is closed and we remove its history
    public void saveAllTransactions(ArrayList<Transaction> list) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(transactionFile));
            for (Transaction t : list) {
                writer.println(t.toFileLine());
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("Could not save transactions: " + e.getMessage());
        }
    }
}
