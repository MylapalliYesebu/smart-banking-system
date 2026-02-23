package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {

    public long insert(Connection conn, long accountNumber, String type, double amount) throws SQLException {

        String sql = "INSERT INTO transactions " + "(account_number, type, amount, transaction_time) " + "VALUES (?, ?, ?, NOW())";

        try (PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, accountNumber);
            stmt.setString(2, type);
            stmt.setDouble(3, amount);

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();

            if (rs.next()) {
                return rs.getLong(1);
            }
        }

        throw new SQLException("Failed to insert transaction");
    }

    public List<String> findByAccountId(Connection conn, long accountNumber)
            throws Exception {

        String sql = "SELECT * FROM transactions " + "WHERE account_number = ? " + "ORDER BY transaction_time DESC";

        List<String> transactions = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, accountNumber);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String record =
                        "Transaction ID: " + rs.getLong("transaction_id") +
                        ", Type: " + rs.getString("type") +
                        ", Amount: " + rs.getDouble("amount") +
                        ", Time: " + rs.getTimestamp("transaction_time");

                transactions.add(record);
            }
        }

        return transactions;
    }
}