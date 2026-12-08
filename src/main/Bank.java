package main;
import java.util.*;

public class Bank {

    private ArrayList<BankAccount> accounts;
    private HashMap<String, BankAccount> usernames = new HashMap<>();
    private HashMap<String, String> passwords = new HashMap<>();
    private ArrayList<PaymentRequest> paymentRequests = new ArrayList<>();

    private HashMap<String, String> adminAccounts = new HashMap<>();

    public Bank() {
        this.accounts = new ArrayList<BankAccount>();
    }

    public void createAccount() {
        BankAccount newAccount = new BankAccount();
        accounts.add(newAccount);
    }

    public ArrayList<BankAccount> getAccounts() {
        return accounts;
    }

    public double applyInterestToAll() {
        double total = 0;
        for (BankAccount account : accounts) {
            if (account instanceof SavingsAccount && !account.isClosed()) {
                total += ((SavingsAccount) account).applyInterest();
            }
        }
        return total;
    }

    public void addAccount(BankAccount account) {
        accounts.add(account);
    }

    public boolean createUsername(String username, BankAccount account) {
        if (accounts.isEmpty()) {
            throw new IllegalStateException("No accounts exist yet");
        }
        if (account == null || !accounts.contains(account)) {
            throw new IllegalArgumentException("Account not found");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (usernames.containsKey(username) || adminAccounts.containsKey(username) || usernames.containsValue(account)) {
            return false;
        }
        usernames.put(username, account);
        return true;
    }

    public void createPassword(String username, String password) {
        if (!usernames.containsKey(username)) {
            throw new IllegalArgumentException("Create a username first");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
        passwords.put(username, password);
    }

    public BankAccount getAccount(String username) {
        return usernames.get(username);
    }

    public ArrayList<String> getUsernames() {
        ArrayList<String> names = new ArrayList<>(usernames.keySet());
        Collections.sort(names);
        return names;
    }

    //gives someone else their own login to the same account so they share everything
    public void addJointOwner(String ownerUsername, String newUsername, String password) {
        BankAccount account = usernames.get(ownerUsername);
        if (account == null) {
            throw new IllegalArgumentException("We couldn't find that account.");
        }
        if (account.isClosed()) {
            throw new IllegalStateException("This account is closed.");
        }
        if (newUsername == null || newUsername.isBlank()) {
            throw new IllegalArgumentException("Please enter a username.");
        }
        if (usernames.containsKey(newUsername) || adminAccounts.containsKey(newUsername)) {
            throw new IllegalArgumentException("Sorry, that username is already taken.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Passwords need to be at least 8 characters.");
        }
        usernames.put(newUsername, account);
        passwords.put(newUsername, password);
    }

    //every username that can log in to this account
    public ArrayList<String> getOwners(BankAccount account) {
        ArrayList<String> owners = new ArrayList<>();
        for (Map.Entry<String, BankAccount> entry : usernames.entrySet()) {
            if (entry.getValue() == account) {
                owners.add(entry.getKey());
            }
        }
        Collections.sort(owners);
        return owners;
    }

    //true when more than one person shares the account
    public boolean isJointAccount(BankAccount account) {
        return getOwners(account).size() > 1;
    }

    public boolean login(String username, String password) {
        return passwords.containsKey(username) && passwords.get(username).equals(password);
    }

    public PaymentRequest sendPaymentRequest(String requesterUsername, String payerUsername, double amount) {
        BankAccount requester = usernames.get(requesterUsername);
        BankAccount payer = usernames.get(payerUsername);
        if (requester == null || payer == null || requester.isClosed() || payer.isClosed()) {
            throw new IllegalArgumentException("No open account with that username");
        }
        if (requester == payer) {
            throw new IllegalArgumentException("You cannot request money from yourself");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        PaymentRequest request = new PaymentRequest(requesterUsername, payerUsername, amount);
        paymentRequests.add(request);
        return request;
    }

    public ArrayList<PaymentRequest> getPendingRequestsFor(String payerUsername) {
        ArrayList<PaymentRequest> pending = new ArrayList<>();
        for (PaymentRequest request : paymentRequests) {
            if (request.isPending() && request.getPayerUsername().equals(payerUsername)) {
                pending.add(request);
            }
        }
        return pending;
    }

    public void acceptRequest(PaymentRequest request) {
        if (!request.isPending()) {
            throw new IllegalStateException("Request has already been handled");
        }
        BankAccount payer = usernames.get(request.getPayerUsername());
        BankAccount requester = usernames.get(request.getRequesterUsername());
        if (requester.isClosed()) {
            throw new IllegalStateException("The requester's account is closed");
        }
        payer.transferTo(requester, request.getAmount());   // throws if funds are insufficient, request stays pending
        request.setStatus(PaymentRequest.Status.ACCEPTED);
    }

    public void declineRequest(PaymentRequest request) {
        if (!request.isPending()) {
            throw new IllegalStateException("Request has already been handled");
        }
        request.setStatus(PaymentRequest.Status.DECLINED);
    }

    public void addAdmin(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
        if (adminAccounts.containsKey(username) || usernames.containsKey(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        adminAccounts.put(username, password);
    }
    
    public boolean adminLogin(String username, String password) {
        return adminAccounts.containsKey(username) && adminAccounts.get(username).equals(password);
    }

}
