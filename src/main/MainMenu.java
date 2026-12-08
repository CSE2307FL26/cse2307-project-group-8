package main;

import java.util.*;

public class MainMenu {

    private static final int START_OPTIONS = 3;
    private static final double CHECKING_OVERDRAFT_LIMIT = 100;
    private static final double SAVINGS_INTEREST_RATE = 0.02;
    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_PASSWORD = "12345678";

    private Bank bank;
    private Scanner keyboardInput;

    private boolean running = true;

    public MainMenu() {
        this.bank = new Bank();
        this.bank.addAdmin(DEFAULT_ADMIN_USERNAME, DEFAULT_ADMIN_PASSWORD);
        this.keyboardInput = new Scanner(System.in);
    }

    public void displayStartOptions() {
        System.out.println("\nWelcome to the 237 Bank App!");
        System.out.println("1. Log in");
        System.out.println("2. Create an account");
        System.out.println("3. Exit the app");
    }

    public int getUserSelection(int max) {
        int selection = -1;
        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            selection = keyboardInput.nextInt();
            keyboardInput.nextLine();
        }
        return selection;
    }

    public void processStartInput(int selection) {
        switch (selection) {
            case 1:
                performLogin();
                break;
            case 2:
                performCreateAccount();
                System.out.println("Account created! You can now log in.");
                break;
            case 3:
                running = false;
                break;
        }
    }

    public String performCreateAccount() {
        System.out.println("What type of account would you like?");
        System.out.println("1. Checking (overdraft up to " + CHECKING_OVERDRAFT_LIMIT + ")");
        System.out.println("2. Savings (" + (SAVINGS_INTEREST_RATE * 100) + "% interest)");
        BankAccount account = getUserSelection(2) == 1 ? new CheckingAccount(CHECKING_OVERDRAFT_LIMIT) : new SavingsAccount(SAVINGS_INTEREST_RATE);
        bank.addAccount(account);
        String username = chooseUsername(account);

        while (true) {
            System.out.print("Choose a password (at least 8 characters): ");
            try {
                bank.createPassword(username, keyboardInput.nextLine());
                return username;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private String chooseUsername(BankAccount account) {
        String username = null;
        while (username == null) {
            System.out.print("Choose a username: ");
            String input = keyboardInput.nextLine();
            try {
                if (bank.createUsername(input, account)) {
                    username = input;
                } else {
                    System.out.println("That username is taken.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        return username;
    }

    public void performLogin() {
        System.out.print("Username: ");
        String username = keyboardInput.nextLine();
        System.out.print("Password: ");
        String password = keyboardInput.nextLine();

        if (bank.adminLogin(username, password)) {
            System.out.println("Logged in as administrator.");
            if (new AdminMenu(this, bank, keyboardInput).run()) {
                running = false;
            }
            return;
        }
        if (bank.login(username, password)) {
            startCustomerSession(username);
        } else {
            System.out.println("Incorrect username or password.");
        }
    }

    private void startCustomerSession(String username) {
        if (bank.getAccount(username).isClosed()) {
            System.out.println("This account has been closed.");
            return;
        }
        System.out.println("Login successful!");
        if (new CustomerMenu(this, bank, keyboardInput, username).run()) {
            running = false;
        }
    }

    public void run() {
        while (running) {
            displayStartOptions();
            processStartInput(getUserSelection(START_OPTIONS));
        }
        System.out.println("Goodbye!");
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }
}
