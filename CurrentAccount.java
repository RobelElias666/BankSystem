// A current account: no minimum to open it, and the owner may go
// a little bit negative (overdraft of 500).
public class CurrentAccount extends Account {

    public CurrentAccount(String accountNumber, String ownerName, String pin, double balance) {
        super(accountNumber, ownerName, pin, balance);
    }

    public String getAccountType() {
        return "Current";
    }

    public double getMinimumBalance() {
        return -500;
    }

    public double getMinimumOpening() {
        return 0;
    }
}
