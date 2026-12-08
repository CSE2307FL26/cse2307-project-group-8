package main;

import java.util.*;

public class JointAccountMenu {

    private Bank bank;
    private Scanner keyboardInput;
    private BankAccount userAccount;
    private String currentUsername;

    public JointAccountMenu(Bank bank, Scanner keyboardInput, String currentUsername) {
        this.bank = bank;
        this.keyboardInput = keyboardInput;
        this.currentUsername = currentUsername;
        this.userAccount = bank.getAccount(currentUsername);
    }

    //shows who shares the account then lets the user add someone
    public void run() {
        showOwners();
        System.out.print("Do you want to add someone to your account? (y/n): ");
        if (keyboardInput.nextLine().equalsIgnoreCase("y")) {
            addOwner();
        }
    }

    public void showOwners() {
        if (!bank.isJointAccount(userAccount)) {
            System.out.println("You're the only one on this account right now.");
            return;
        }
        //leave out the person who is logged in
        ArrayList<String> others = bank.getOwners(userAccount);
        others.remove(currentUsername);
        System.out.println("You share this account with: " + String.join(", ", others));
    }

    private void addOwner() {
        System.out.println("They'll get their own username and password, and full access to this account.");
        System.out.print("Their username: ");
        String newUsername = keyboardInput.nextLine();
        System.out.print("Their password (at least 8 characters): ");
        String password = keyboardInput.nextLine();

        try {
            bank.addJointOwner(currentUsername, newUsername, password);
            System.out.println("All set! " + newUsername + " can now log in and use this account.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}