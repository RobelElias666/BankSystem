// A savings account: must keep at least 100 in the account, earns interest,
// and has a limit for one withdrawal.
public class SavingsAccount extends Account {
    private static final double INTEREST_RATE = 0.02;      // 2%
    private static final double WITHDRAW_LIMIT = 5000;

    public SavingsAccount(String accountNumber, String ownerName, String pin, double balance) {
        super(accountNumber, ownerName, pin, balance);
    }

    public String getAccountType() {
        return "Savings";
    }

    public double getMinimumBalance() {
        return 100;
    }

    public double getMinimumOpening() {
        return 100;
    }

    // Same method as the parent, but we add one extra rule first
    public void withdraw(double amount) throws exception {
        if (amount > WITHDRAW_LIMIT) {
            throw new exception("Savings accounts can only withdraw up to "
                    + String.format("%.2f", WITHDRAW_LIMIT) + " at one time.");
        }
        super.withdraw(amount);
    }

    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }
}
