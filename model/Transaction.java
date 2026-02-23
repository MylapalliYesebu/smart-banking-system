package model;

import java.io.Serializable;
import java.time.LocalDateTime;


public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;
    private static long transactionCounter = 1;

    private String transactionId;
    private TransactionType type;
    private double amount;
    private LocalDateTime dateTime;

    public Transaction(TransactionType type, double amount) {
        this.transactionId = "TXN-" + System.currentTimeMillis() + "-" + (transactionCounter++);
        this.type = type;
        this.amount = amount;
        this.dateTime = LocalDateTime.now();
    }

    // Getters only (No setters for security)
    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    @Override
    public String toString() {
        return "Transaction ID: " + transactionId +
                ", Type: " + type +
                ", Amount: " + amount +
                ", Date: " + dateTime;
    }
}
