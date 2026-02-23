package repository;

import model.Account;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountRepository {

    public long insertAccount(Connection conn, String name) throws SQLException {

        String sql = "INSERT INTO accounts (account_holder_name, balance) VALUES (?, 0.0)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();

            if (rs.next()) {
                return rs.getLong(1);
            }
        }

        throw new SQLException("Failed to insert account");
    }

    public Account findById(Connection conn, long accountNumber) throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, accountNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("account_holder_name");
                double balance = rs.getDouble("balance");

                return new Account(accountNumber, name, balance);
            }
        }

        return null;
    }

    public int updateBalanceForDeposit(Connection conn, long accountNumber, double amount) throws SQLException {

        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, amount);
            stmt.setLong(2, accountNumber);

            return stmt.executeUpdate();
        }
    }

    public int updateBalanceForWithdraw(Connection conn, long accountNumber, double amount) throws SQLException {

        String sql = "UPDATE accounts SET balance = balance - ? " + "WHERE account_number = ? AND balance >= ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, amount);
            stmt.setLong(2, accountNumber);
            stmt.setDouble(3, amount);

            return stmt.executeUpdate();
        }
    }
}