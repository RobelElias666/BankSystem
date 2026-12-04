// Base class for every bank account (like the "Course" class in the example).
// The details are private so other classes cannot change them directly.
public abstract class Account{
    private String accountNumber;
    private String ownerName;
    private String pin;
    private double balance;

    public Account(String accountNumber, String ownerName, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.pin = pin;
        this.balance = balance;
    }

    // Each type of account answers these in its own way
    public abstract String getAccountType();
    public abstract double getMinimumBalance();
    public abstract double getMinimumOpening();

    public void deposit(double amount) throws exception {
        if (amount <= 0) {
            throw new exception("Deposit amount must be more than zero.");
        }
        balance = balance + amount;
    }

    public void withdraw(double amount) throws exception {
        if (amount <= 0) {
            throw new exception("Withdraw amount must be more than zero.");
        }
        if (balance - amount < getMinimumBalance()) {
            throw new exception("Not enough money. Your balance cannot go below "
                    + String.format("%.2f", getMinimumBalance()) + ".");
        }
        balance = balance - amount;
    }

    public boolean checkPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public void setPin(String newPin) {
        this.pin = newPin;
    }

    // One line of text used when we save the account in the file
    public String toFileLine() {
        return getAccountType().toUpperCase() + "|" + accountNumber + "|" + ownerName + "|" + pin + "|" + balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBalance() {
        return balance;
    }
}
