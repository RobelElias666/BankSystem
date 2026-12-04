import java.util.ArrayList;

// The "brain" of the program. Main only asks questions and shows answers,
// all the real banking rules are here.
public class Bank {
    private ArrayList<Account> accounts;
    private FileHandler fileHandler;

    public Bank() {
        fileHandler = new FileHandler();
        accounts = fileHandler.loadAccounts();
    }

    // 1. Create a new account
    public Account createAccount(String type, String name, String pin, double opening) throws exception {
        if (name.isEmpty() || name.contains("|")) {
            throw new exception("Please enter a valid name (the | sign is not allowed).");
        }
        if (!pin.matches("\\d{4}")) {
            throw new exception("PIN must be exactly 4 digits.");
        }

        String number = makeAccountNumber();
        Account account;
        if (type.equals("1")) {
            account = new SavingsAccount(number, name, pin, opening);
        } else if (type.equals("2")) {
            account = new CurrentAccount(number, name, pin, opening);
        } else {
            throw new exception("Unknown account type.");
        }

        if (opening < account.getMinimumOpening()) {
            throw new exception("A " + account.getAccountType() + " account needs at least "
                    + String.format("%.2f", account.getMinimumOpening()) + " to open.");
        }

        accounts.add(account);
        fileHandler.saveAccounts(accounts);
        fileHandler.addTransaction(new Transaction(number, "Opening", opening, opening));
        return account;
    }

    // 2. Login
    public Account login(String number, String pin) throws exception {
        Account account = findAccount(number);
        if (account == null || !account.checkPin(pin)) {
            throw new exception("Wrong account number or PIN.");
        }
        return account;
    }

    // 3. Deposit
    public void deposit(Account account, double amount) throws exception {
        account.deposit(amount);
        save(account, "Deposit", amount);
    }

    // 4. Withdraw
    public void withdraw(Account account, double amount) throws exception {
        account.withdraw(amount);
        save(account, "Withdraw", amount);
    }

    // 5. Transfer money to another account
    public void transfer(Account from, String toNumber, double amount) throws exception {
        Account to = findAccount(toNumber);
        if (to == null) {
            throw new exception("The receiver account does not exist.");
        }
        if (to == from) {
            throw new exception("You cannot transfer money to your own account.");
        }
        from.withdraw(amount);      // if this fails, nothing is sent
        to.deposit(amount);
        save(from, "Transfer out", amount);
        save(to, "Transfer in", amount);
    }

    // 6. Check balance is done with account.getBalance() in Main

    // 7. Transaction history of one account
    public ArrayList<Transaction> getHistory(String accountNumber) {
        ArrayList<Transaction> result = new ArrayList<Transaction>();
        for (Transaction t : fileHandler.loadTransactions()) {
            if (t.getAccountNumber().equals(accountNumber)) {
                result.add(t);
            }
        }
        return result;
    }

    // 8. Change PIN
    public void changePin(Account account, String oldPin, String newPin) throws exception {
        if (!account.checkPin(oldPin)) {
            throw new exception("Old PIN is wrong.");
        }
        if (!newPin.matches("\\d{4}")) {
            throw new exception("New PIN must be exactly 4 digits.");
        }
        account.setPin(newPin);
        fileHandler.saveAccounts(accounts);
    }

    // 9. Add interest (only savings accounts have it)
    public double addInterest(Account account) throws exception {
        if (!(account instanceof SavingsAccount)) {
            throw new exception("Only savings accounts earn interest.");
        }
        SavingsAccount savings = (SavingsAccount) account;
        double interest = savings.calculateInterest();
        account.deposit(interest);
        save(account, "Interest", interest);
        return interest;
    }

    // 10. Close account
    public void closeAccount(Account account, String pin) throws exception {
        if (!account.checkPin(pin)) {
            throw new exception("Wrong PIN.");
        }
        if (account.getBalance() < 0) {
            throw new exception("Pay back your negative balance before closing the account.");
        }
        accounts.remove(account);
        fileHandler.saveAccounts(accounts);

        // remove the history of this account too
        ArrayList<Transaction> keep = new ArrayList<Transaction>();
        for (Transaction t : fileHandler.loadTransactions()) {
            if (!t.getAccountNumber().equals(account.getAccountNumber())) {
                keep.add(t);
            }
        }
        fileHandler.saveAllTransactions(keep);
    }

    // ---------- small helper methods ----------

    private Account findAccount(String number) {
        for (Account account : accounts) {
            if (account.getAccountNumber().equals(number)) {
                return account;
            }
        }
        return null;
    }

    private String makeAccountNumber() {
        int biggest = 1000;
        for (Account account : accounts) {
            int current = Integer.parseInt(account.getAccountNumber());
            if (current > biggest) {
                biggest = current;
            }
        }
        return String.valueOf(biggest + 1);
    }

    // Save the new balance and write one line in the history
    private void save(Account account, String type, double amount) {
        fileHandler.saveAccounts(accounts);
        fileHandler.addTransaction(new Transaction(account.getAccountNumber(), type, amount, account.getBalance()));
    }
}
