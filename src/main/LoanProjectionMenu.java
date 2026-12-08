package main;

import java.util.*;

public class LoanProjectionMenu {

    private Scanner keyboardInput;
    private BankAccount userAccount;

    public LoanProjectionMenu(Scanner keyboardInput, BankAccount userAccount) {
        this.keyboardInput = keyboardInput;
        this.userAccount = userAccount;
    }

    public void run() {
        double amount = askForAmount();

        System.out.printf("What interest rate should we use? Our usual rate is %.1f%%. Enter a number like 5: ",
                LoanProjection.USUAL_RATE * 100);
        double percent = keyboardInput.nextDouble();
        keyboardInput.nextLine();

        System.out.print("How many months would you take to pay it back? ");
        int months = keyboardInput.nextInt();
        keyboardInput.nextLine();

        try {
            showProjection(new LoanProjection(amount, percent / 100, months));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private double askForAmount() {
        double currentLoan = userAccount.getLoanBalance();
        if (currentLoan > 0) {
            System.out.printf("Would you like to use your current loan of $%,.2f? (y/n): ", currentLoan);
            if (keyboardInput.nextLine().equalsIgnoreCase("y")) {
                return currentLoan;
            }
        }
        System.out.print("How much do you want to borrow? $");
        double amount = keyboardInput.nextDouble();
        keyboardInput.nextLine();
        return amount;
    }

    private void showProjection(LoanProjection loan) {
        System.out.printf("%nHere's how a $%,.2f loan at %.2f%% over %d months would look:%n",
                loan.getLoanAmount(), loan.getYearlyRate() * 100, loan.getMonths());
        System.out.printf("You'd pay $%,.2f a month.%n", loan.getMonthlyPayment());
        System.out.printf("That's $%,.2f in total, including $%,.2f in interest.%n",
                loan.getTotalPaid(), loan.getTotalInterest());

        System.out.println("What you'd still owe:");
        for (int month = 12; month < loan.getMonths(); month += 12) {
            System.out.printf("  After %d months: $%,.2f%n", month, loan.getRemainingBalanceAfter(month));
        }
        System.out.printf("  After %d months: $0.00 (paid off!)%n", loan.getMonths());

        System.out.printf("If you didn't make any payments you'd owe $%,.2f after %d months.%n",
                loan.getBalanceIfUnpaid(loan.getMonths()), loan.getMonths());
    }
}