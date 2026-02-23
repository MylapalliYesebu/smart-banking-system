package service;

import exception.AccountNotFoundException;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import model.Account;
import repository.AccountRepository;
import repository.TransactionRepository;
import util.DBConnection;

import java.sql.Connection;
import java.util.List;

public class BankService {

    private final AccountRepository accountRepo = new AccountRepository();
    private final TransactionRepository txnRepo = new TransactionRepository();

    // ===============================
    // CREATE ACCOUNT
    // ===============================
    public Account createAccount(String name) {

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                long accountNumber = accountRepo.insertAccount(conn, name);

                conn.commit();

                return new Account(accountNumber, name, 0.0);

            } catch (Exception e) {
                conn.rollback();
                throw e;
            }

        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Error creating account", e);
        }
    }

    // ===============================
    // DEPOSIT
    // ===============================
    public void deposit(long accountNumber, double amount)
            throws AccountNotFoundException, InvalidAmountException {

        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be positive");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int rows = accountRepo.updateBalanceForDeposit(conn, accountNumber, amount);

                if (rows == 0) {
                    throw new AccountNotFoundException("Account not found");
                }

                txnRepo.insert(conn, accountNumber, "DEPOSIT", amount);

                conn.commit();

            } catch (Exception e) {
                conn.rollback();
                throw e;
            }

        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Deposit failed", e);
        }
    }

    // ===============================
    // WITHDRAW
    // ===============================
    public void withdraw(long accountNumber, double amount)
            throws AccountNotFoundException,
                   InsufficientBalanceException,
                   InvalidAmountException {

        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be positive");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int rows = accountRepo.updateBalanceForWithdraw(conn, accountNumber, amount);

                if (rows == 0) {

                    Account account = accountRepo.findById(conn, accountNumber);

                    if (account == null) {
                        throw new AccountNotFoundException("Account not found");
                    } else {
                        throw new InsufficientBalanceException("Insufficient balance");
                    }
                }

                txnRepo.insert(conn, accountNumber, "WITHDRAW", amount);

                conn.commit();

            } catch (Exception e) {
                conn.rollback();
                throw e;
            }

        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Withdrawal failed", e);
        }
    }

    // ===============================
    // GET ACCOUNT
    // ===============================
    public Account getAccount(long accountNumber)
            throws AccountNotFoundException {

        try (Connection conn = DBConnection.getConnection()) {

            Account account = accountRepo.findById(conn, accountNumber);

            if (account == null) {
                throw new AccountNotFoundException("Account not found");
            }

            return account;

        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Error fetching account", e);
        }
    }

    // ===============================
    // GET Transactions
    // ===============================
    public List<String> getTransactions(long accountNumber)
            throws AccountNotFoundException {

        try (Connection conn = DBConnection.getConnection()) {

            Account account = accountRepo.findById(conn, accountNumber);

            if (account == null) {
                throw new AccountNotFoundException("Account not found");
            }

            return txnRepo.findByAccountId(conn, accountNumber);

        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Error fetching transactions", e);
        }
    }  

}
