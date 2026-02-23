import service.BankService;
import model.Account;
import exception.AccountNotFoundException;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        BankService bs = new BankService();

        boolean running = true;

        while (running) {
            System.out.println("\n===== Smart Banking System =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check Balance");
            System.out.println("5. View Transactions");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            try {
                int choice = sc.nextInt();
                switch (choice) {

                    case 1:
                        sc.nextLine(); // consume newline
                        System.out.print("Enter Account Holder Name: ");
                        String name = sc.nextLine();
                        Account account = bs.createAccount(name);
                        System.out.println("Account created successfully!");
                        System.out.println("Account Number: " + account.getAccountNumber());
                        break;

                    case 2:
                        System.out.print("Enter Account Number: ");
                        long depositAcc = sc.nextLong();
                        System.out.print("Enter Amount to Deposit: ");
                        double depositAmount = sc.nextDouble();
                        bs.deposit(depositAcc, depositAmount);
                        System.out.println("Deposit successful!");
                        break;

                    case 3:
                        System.out.print("Enter Account Number: ");
                        long withdrawAcc = sc.nextLong();
                        System.out.print("Enter Amount to Withdraw: ");
                        double withdrawAmount = sc.nextDouble();
                        bs.withdraw(withdrawAcc, withdrawAmount);
                        System.out.println("Withdrawal successful!");
                        break;

                    case 4:
                        System.out.print("Enter Account Number: ");
                        long checkAcc = sc.nextLong();
                        Account acc = bs.getAccount(checkAcc);
                        System.out.println("Current Balance: " + acc.getBalance());
                        break;

                    case 5:
                        System.out.print("Enter Account Number: ");
                        long txnAcc = sc.nextLong();
                        System.out.println("Transaction History:");
                        bs.getTransactions(txnAcc)
                          .forEach(System.out::println);
                        break;

                    case 6:
                        running = false;
                        System.out.println("Thank you for using Smart Banking System.");
                        break;

                    default:
                        System.out.println("Invalid option. Please try again.");
                }

            } catch (AccountNotFoundException |
                     InsufficientBalanceException |
                     InvalidAmountException e) {

                System.out.println("Error: " + e.getMessage());

            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter numeric values where required.");
                sc.nextLine(); // clear buffer

            } catch (Exception e) {
                if (isDbConnectionError(e)) {
                    System.out.println("Database connection failed. Please check configuration.");
                } else {
                    System.out.println("Unexpected error occurred.");
                }
                sc.nextLine(); // clear buffer
            }
        }

        sc.close();
    }

    private static boolean isDbConnectionError(Exception e) {
        Throwable current = e;
        while (current != null) {
            String message = current.getMessage();
            if (message != null && message.contains("Database connection failed")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
