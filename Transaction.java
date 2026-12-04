import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// One record in the history (for example: "Deposit 100 on 2026-11-30 14:05")
public class Transaction {
    private String accountNumber;
    private String type;
    private double amount;
    private double balanceAfter;
    private String dateTime;

    // Used when a new transaction happens now
    public Transaction(String accountNumber, String type, double amount, double balanceAfter) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    // Used when we read an old transaction from the file
    public Transaction(String accountNumber, String type, double amount, double balanceAfter, String dateTime) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.dateTime = dateTime;
    }

    public String toFileLine() {
        return accountNumber + "|" + type + "|" + amount + "|" + balanceAfter + "|" + dateTime;
    }

    public String toString() {
        return dateTime + "  " + String.format("%-14s", type)
                + String.format("%10.2f", amount) + "   balance: " + String.format("%.2f", balanceAfter);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getDateTime() {
        return dateTime;
    }
}