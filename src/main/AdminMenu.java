package main;

import java.util.*;

public class AdminMenu {

    private static final int OPTIONS = 8;

    private MainMenu mainMenu;
    private Bank bank;
    private Scanner keyboardInput;

    private boolean loggedIn = true;
    private boolean exitRequested = false;

    public AdminMenu(MainMenu mainMenu, Bank bank, Scanner keyboardInput) {
        this.mainMenu = mainMenu;
        this.bank = bank;
        this.keyboardInput = keyboardInput;
    }

    public boolean run() {
        while (loggedIn) {
            displayOptions();
            processInput(mainMenu.getUserSelection(OPTIONS));
        }
        return exitRequested;
    }

    public void displayOptions() {
        System.out.println("\nAdministrator menu");
        System.out.println("1. View all accounts");
        System.out.println("2. Create an account");
        System.out.println("3. Modify an account");
        System.out.println("4. Close an account");
        System.out.println("5. Apply interest to savings accounts");
        System.out.println("6. Add an administrator");
        System.out.println("7. Log out");
        System.out.println("8. Exit the app");
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1:
                displayAllAccounts();
                break;
            case 2:
                performAdminCreateAccount();
                break;
            case 3:
                performAdminModifyAccount();
                break;
            case 4:
                performAdminCloseAccount();
                break;
            case 5:
                performApplyInterest();
                break;
            case 6:
                performAddAdmin();
                break;
            case 7:
                loggedIn = false;
                System.out.println("Logged out.");
                break;
            case 8:
                loggedIn = false;
                exitRequested = true;
                break;
        }
    }

    public void performApplyInterest() {
        double total = bank.applyInterestToAll();
        System.out.println("Applied " + String.format("%.2f", total) + " in interest to all open savings accounts.");
    }

    public void performAdminCreateAccount() {
        String username = mainMenu.performCreateAccount();
        System.out.println("Account created for " + username + ".");
    }

    public void performAddAdmin() {
        System.out.print("New administrator username: ");
        String username = keyboardInput.nextLine();
        System.out.print("New administrator password (at least 8 characters): ");
        String password = keyboardInput.nextLine();

        try {
            bank.addAdmin(username, password);
            System.out.println("Administrator " + username + " added.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void displayAllAccounts() {
        ArrayList<String> names = bank.getUsernames();
        if (names.isEmpty()) {
            System.out.println("There are no customer accounts yet.");
            return;
        }
        for (String username : names) {
            BankAccount account = bank.getAccount(username);
            System.out.println(username + " - " + describeAccountType(account)
                    + " - balance " + String.format("%.2f", account.getBalance())
                    + ", loan " + String.format("%.2f", account.getLoanBalance())
                    + describeAccountStatus(account));
        }
    }

    //adds who shares the account and whether it's closed
    private String describeAccountStatus(BankAccount account) {
        String status = "";
        if (bank.isJointAccount(account)) {
            status += " - shared by " + String.join(", ", bank.getOwners(account));
        }
        if (account.isClosed()) {
            status += " - CLOSED";
        }
        return status;
    }

    private String describeAccountType(BankAccount account) {
        if (account instanceof SavingsAccount) {
            return "Savings (" + (((SavingsAccount) account).getInterestRate() * 100) + "% interest)";
        }
        if (account instanceof CheckingAccount) {
            return "Checking (overdraft limit " + String.format("%.2f", ((CheckingAccount) account).getOverdraftLimit()) + ")";
        }
        return "Basic";
    }

    private String promptForCustomerUsername() {
        System.out.print("Username of the account: ");
        String username = keyboardInput.nextLine();
        if (bank.getAccount(username) == null) {
            System.out.println("No account with that username.");
            return null;
        }
        return username;
    }

    public void performAdminModifyAccount() {
        String username = promptForCustomerUsername();
        if (username == null) {
            return;
        }
        BankAccount account = bank.getAccount(username);
        System.out.println(username + " - " + describeAccountType(account));
        System.out.println("What would you like to change?");
        System.out.println("1. Password");
        boolean hasSetting = account instanceof SavingsAccount || account instanceof CheckingAccount;
        if (hasSetting) {
            System.out.println(account instanceof SavingsAccount ? "2. Interest rate" : "2. Overdraft limit");
        }

        try {
            applyAccountChange(username, account, mainMenu.getUserSelection(hasSetting ? 2 : 1));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void applyAccountChange(String username, BankAccount account, int choice) {
        if (choice == 1) {
            System.out.print("New password: ");
            bank.createPassword(username, keyboardInput.nextLine());
            System.out.println("Password updated.");
        } else if (account instanceof SavingsAccount) {
            System.out.print("New interest rate as a percentage: ");
            double percent = keyboardInput.nextDouble();
            keyboardInput.nextLine();
            ((SavingsAccount) account).setInterestRate(percent / 100);
            System.out.println("Interest rate updated.");
        } else {
            System.out.print("New overdraft limit: ");
            double limit = keyboardInput.nextDouble();
            keyboardInput.nextLine();
            ((CheckingAccount) account).setOverdraftLimit(limit);
            System.out.println("Overdraft limit updated.");
        }
    }

    public void performAdminCloseAccount() {
        String username = promptForCustomerUsername();
        if (username == null) {
            return;
        }
        BankAccount account = bank.getAccount(username);
        if (account.isClosed()) {
            System.out.println("That account is already closed.");
            return;
        }
        System.out.print("Are you sure you want to close " + username + "'s account? (y/n): ");
        if (!keyboardInput.nextLine().equalsIgnoreCase("y")) {
            System.out.println("Account was not closed.");
            return;
        }
        tryCloseAccount(account);
    }

    private void tryCloseAccount(BankAccount account) {
        try {
            account.close();
            System.out.println("Account closed.");
        } catch (IllegalStateException e) {
            System.out.println("An account can only be closed with a 0 balance, no outstanding loan and no foreign balances.");
            System.out.println("Balance: " + String.format("%.2f", account.getBalance()));
            System.out.println("Outstanding loan: " + String.format("%.2f", account.getLoanBalance()));
        }
    }
}
