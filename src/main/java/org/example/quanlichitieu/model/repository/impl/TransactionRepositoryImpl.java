package org.example.quanlichitieu.model.repository.impl;

import org.example.quanlichitieu.config.DatabaseConnector;
import org.example.quanlichitieu.constant.TransactionType;
import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.repository.ICommon;
import org.example.quanlichitieu.model.repository.ISearch;
import org.example.quanlichitieu.model.repository.ITransaction;
import org.example.quanlichitieu.session.UserSession;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransactionRepositoryImpl implements ICommon<Transaction>, ITransaction, ISearch<Transaction> {
    private final DatabaseConnector instance = DatabaseConnector.getInstance();

    @Override
    public List<Transaction> getAllList() {
        List<Transaction> transactions = new ArrayList<>();
        Connection connection = instance.getConnection();
        String sql = """
                        SELECT transaction_id, transaction_type, date, amount, description, user_id, category_id
                        FROM transaction
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                transactions.add(setUpTransaction(resultSet));
            }
            return transactions;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return transactions;
    }

    @Override
    public Transaction getObjectById(int transactionId) {
        Connection connection = instance.getConnection();
        String sql = "SELECT  transaction_id, transaction_type, date, amount, description, user_id, category_id " +
                     "FROM transaction WHERE transaction_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, transactionId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
               return setUpTransaction(resultSet);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private Transaction setUpTransaction(ResultSet resultSet) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(resultSet.getInt("transaction_id"));
        String typeStr = resultSet.getString("transaction_type");
        for (TransactionType type : TransactionType.values()) {
            if (type.getType().equals(typeStr)) {
                transaction.setTransactionType(type);
                break;
            }
        }
        transaction.setDateTime(resultSet.getTimestamp("date").toLocalDateTime());
        transaction.setAmount(resultSet.getDouble("amount"));
        transaction.setDescription(resultSet.getString("description"));
        transaction.setUserId(resultSet.getInt("user_id"));
        transaction.setCategoryId(resultSet.getInt("category_id"));
        return transaction;
    }

    @Override
    public boolean add(Transaction object) {
        Connection connection = instance.getConnection();
        String sql = """
                    INSERT INTO transaction (date, amount, category_id, transaction_type , user_id, description)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            setParameters(object, preparedStatement);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean update(Transaction object) {
        Connection connection = instance.getConnection();
        String sql = """
                        UPDATE transaction
                        SET date = ?, amount = ?, category_id = ?, transaction_type = ?, user_id = ?, description = ?
                        WHERE transaction_id = ?
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setTimestamp(1, Timestamp.valueOf(object.getDateTime()));
            preparedStatement.setDouble(2, object.getAmount());
            preparedStatement.setInt(3, object.getCategoryId());
            if (object.getTransactionType() != null) {
                preparedStatement.setString(4, object.getTransactionType().getType());
            } else {
                preparedStatement.setNull(4, Types.VARCHAR);
            }
            preparedStatement.setInt(5, object.getUserId());
            preparedStatement.setString(6, object.getDescription());
            preparedStatement.setInt(7, object.getTransactionId());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void setParameters(Transaction object, PreparedStatement preparedStatement) throws SQLException {
        preparedStatement.setTimestamp(1, Timestamp.valueOf(object.getDateTime()));
        preparedStatement.setDouble(2, object.getAmount());
        preparedStatement.setInt(3, object.getCategoryId());
        if (object.getTransactionType() != null) {
            preparedStatement.setString(4, object.getTransactionType().getType());
        } else {
            preparedStatement.setNull(4, Types.VARCHAR);
        }
        preparedStatement.setInt(5, object.getUserId());
        preparedStatement.setString(6, object.getDescription());
    }

    @Override
    public boolean delete(int id) {
        Connection connection = instance.getConnection();
        String sql = "DELETE FROM transaction WHERE transaction_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public int getMaxId() {
        return 0;
    }


    @Override
    public double getTotalAmountForAllUsers() {
        double totalAmount = 0;
        Connection connection = instance.getConnection();
        String sql = """
                     SELECT SUM(amount) AS total_amount
                     FROM transaction
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return totalAmount = resultSet.getDouble("total_amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public double getTotalIncomeForAllUsers() {
        Connection connection = instance.getConnection();
        String sql = """
                    SELECT SUM(amount) AS total_income
                    FROM transaction
                    WHERE transaction_type = ?
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, TransactionType.INCOME.getType());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getDouble("total_income");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public double getTotalExpenseForAllUsers() {
        Connection connection = instance.getConnection();
        String sql = """
                        SELECT SUM(amount) AS total_expense
                        FROM transaction
                        WHERE transaction_type = ?
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, TransactionType.EXPENSE.getType());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getDouble("total_expense");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public Map<String, Double> getTotalAmountLast6Month() {
        Connection connection = instance.getConnection();
        String sql = """
                    
                    WITH RECURSIVE last_6_months AS (
                        SELECT DATE_FORMAT(CURDATE() - INTERVAL 5 MONTH, '%Y-%m') AS month_year
                        UNION ALL
                        SELECT DATE_FORMAT(STR_TO_DATE(CONCAT(month_year,'-01'), '%Y-%m-%d') + INTERVAL 1 MONTH, '%Y-%m')
                        FROM last_6_months
                        WHERE month_year < DATE_FORMAT(CURDATE(), '%Y-%m')
                    )
                    SELECT
                        m.month_year as month_year,
                        IF(SUM(amount) IS NULL, 0, SUM(amount)) AS total_amount
                    FROM transaction as t RIGHT JOIN last_6_months as m ON DATE_FORMAT(t.date, '%Y-%m') = m.month_year
                    GROUP BY m.month_year
                    ORDER BY m.month_year;
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet resultSet = preparedStatement.executeQuery();
            Map<String, Double> totalAmountMap = new java.util.HashMap<>();
            while (resultSet.next()) {
                totalAmountMap.put(resultSet.getString("month_year"), resultSet.getDouble("total_amount"));
            }
            return totalAmountMap;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new java.util.HashMap<>();
    }

    @Override
    public Map<String, Double> getTotalIncomeLast6Month() {
        Connection connection = instance.getConnection();
        String sql = """
                    WITH RECURSIVE last_6_months AS (
                        SELECT DATE_FORMAT(CURDATE() - INTERVAL 5 MONTH, '%Y-%m') AS month_year
                        UNION ALL
                        SELECT DATE_FORMAT(STR_TO_DATE(CONCAT(month_year,'-01'), '%Y-%m-%d') + INTERVAL 1 MONTH, '%Y-%m')
                        FROM last_6_months
                        WHERE month_year < DATE_FORMAT(CURDATE(), '%Y-%m')
                    )
                    SELECT
                        m.month_year as month_year,
                        IF(SUM(amount) IS NULL, 0, SUM(amount)) AS total_income
                    FROM transaction as t RIGHT JOIN last_6_months as m ON DATE_FORMAT(t.date, '%Y-%m') = m.month_year and t.transaction_type = 'INCOME'
                    GROUP BY m.month_year
                    ORDER BY m.month_year;
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet resultSet = preparedStatement.executeQuery();
            Map<String, Double> totalIncomeMap = new java.util.HashMap<>();
            while (resultSet.next()) {
                totalIncomeMap.put(resultSet.getString("month_year"), resultSet.getDouble("total_income"));
            }
            return totalIncomeMap;
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return new java.util.HashMap<>();
    }

    @Override
    public Map<String, Double> getTotalExpenseLast6Month() {
        Connection connection = instance.getConnection();
        String sql = """
                    
                    WITH RECURSIVE last_6_months AS (
                        SELECT DATE_FORMAT(CURDATE() - INTERVAL 5 MONTH, '%Y-%m') AS month_year
                        UNION ALL
                        SELECT DATE_FORMAT(STR_TO_DATE(CONCAT(month_year,'-01'), '%Y-%m-%d') + INTERVAL 1 MONTH, '%Y-%m')
                        FROM last_6_months
                        WHERE month_year < DATE_FORMAT(CURDATE(), '%Y-%m')
                    )
                    SELECT
                        m.month_year as month_year,
                        IF(SUM(amount) IS NULL, 0, SUM(amount)) AS total_expense
                    FROM transaction as t RIGHT JOIN last_6_months as m ON DATE_FORMAT(t.date, '%Y-%m') = m.month_year and t.transaction_type = 'EXPENSE'
                    GROUP BY m.month_year
                    ORDER BY m.month_year;
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet resultSet = preparedStatement.executeQuery();
            Map<String, Double> totalExpenseMap = new java.util.HashMap<>();
            while (resultSet.next()) {
                totalExpenseMap.put(resultSet.getString("month_year"), resultSet.getDouble("total_expense"));
            }
            return totalExpenseMap;
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return new java.util.HashMap<>();
    }


    @Override
    public List<Transaction> getAllTransactions(int userId) {
        List<Transaction> transactions = new ArrayList<>();
        Connection connection = instance.getConnection();
        String sql = """
                        SELECT transaction_id, transaction_type, date, amount, description, T.user_id, category_id, full_name
                        FROM transaction as T JOIN user as U ON T.user_id = U.user_id
                        WHERE T.user_id = ?
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                transactions.add(setUpTransaction(resultSet));
            }
            return transactions;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }


    @Override
    public double getTotalAmountForAllUsers(int userId) {
        Connection connection = instance.getConnection();
        String sql = """
                        SELECT SUM(amount) AS total_amount
                        FROM transaction
                        WHERE user_id = ?
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getDouble("total_amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public double getTotalIncomeForAllUsers(int userId) {
        Connection connection = instance.getConnection();
        String sql = """
                        SELECT SUM(amount) AS total_income
                        FROM transaction
                        WHERE transaction_type = ? AND user_id = ?
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, TransactionType.INCOME.getType());
            preparedStatement.setInt(2, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getDouble("total_income");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public double getTotalExpenseForAllUsers(int userId) {
        Connection connection = instance.getConnection();
        String sql = """
                        SELECT SUM(amount) AS total_expense
                        FROM transaction
                        WHERE transaction_type = ? AND user_id = ?
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, TransactionType.EXPENSE.getType());
            preparedStatement.setInt(2, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getDouble("total_expense");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public Map<String, Double> getTotalAmountLast6Month(int userId) {
        Map<String, Double> totalAmounts = new HashMap<>();
        Connection connection = instance.getConnection();
        String sql = """
                    
                    WITH RECURSIVE last_6_months AS (
                        SELECT DATE_FORMAT(CURDATE() - INTERVAL 5 MONTH, '%Y-%m') AS month_year
                        UNION ALL
                        SELECT DATE_FORMAT(STR_TO_DATE(CONCAT(month_year,'-01'), '%Y-%m-%d') + INTERVAL 1 MONTH, '%Y-%m')
                        FROM last_6_months
                        WHERE month_year < DATE_FORMAT(CURDATE(), '%Y-%m')
                    )
                    SELECT
                        m.month_year as month_year,
                        IF(SUM(amount) IS NULL, 0, SUM(amount)) AS total_amount
                    FROM transaction as t RIGHT JOIN last_6_months as m ON DATE_FORMAT(t.date, '%Y-%m') = m.month_year AND t.user_id = ?
                    GROUP BY m.month_year
                    ORDER BY m.month_year;
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                totalAmounts.put(resultSet.getString("month_year"), resultSet.getDouble("total_amount"));
            }
            return totalAmounts;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return totalAmounts;
    }

    @Override
    public Map<String, Double> getTotalIncomeLast6Month(int userId) {
        Map<String, Double> totalIncome = new HashMap<>();
        Connection connection = instance.getConnection();
        String sql = """
                    WITH RECURSIVE last_6_months AS (
                        SELECT DATE_FORMAT(CURDATE() - INTERVAL 5 MONTH, '%Y-%m') AS month_year
                        UNION ALL
                        SELECT DATE_FORMAT(STR_TO_DATE(CONCAT(month_year,'-01'), '%Y-%m-%d') + INTERVAL 1 MONTH, '%Y-%m')
                        FROM last_6_months
                        WHERE month_year < DATE_FORMAT(CURDATE(), '%Y-%m')
                    )
                    SELECT
                        m.month_year as month_year,
                        IF(SUM(amount) IS NULL, 0, SUM(amount)) AS total_income
                    FROM transaction as t RIGHT JOIN last_6_months as m ON DATE_FORMAT(t.date, '%Y-%m') = m.month_year AND t.user_id = ? AND t.transaction_type = ?
                    GROUP BY m.month_year
                    ORDER BY m.month_year;
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            preparedStatement.setString(2, TransactionType.INCOME.getType());
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                totalIncome.put(resultSet.getString("month_year"), resultSet.getDouble("total_income"));
            }
            return totalIncome;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return totalIncome;
    }

    @Override
    public Map<String, Double> getTotalExpenseLast6Month(int userId) {
        return getMonthlyAmounts(userId, "EXPENSE");
    }

    @Override
    public double getTotalIncomeForUserByMonth(int userId, int year, int month) {
        return getTotalAmountForTypeByMonth(userId, year, month, "INCOME");
    }

    @Override
    public double getTotalExpenseForUserByMonth(int userId, int year, int month) {
        return getTotalAmountForTypeByMonth(userId, year, month, "EXPENSE");
    }

    @Override
    public double getBalanceBeforeMonth(int userId, int year, int month) {
        Connection connection = instance.getConnection();
        double balance = 0;
        String sql = """
                        SELECT SUM(CASE WHEN transaction_type = 'INCOME' THEN amount ELSE -amount END)
                        FROM transaction
                        WHERE user_id = ? AND (date < ? OR (YEAR(date) = ? AND MONTH(date) < ?))
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            preparedStatement.setString(2, String.format("%d-%02d-01 00:00:00", year, month)); // Start of the month
            preparedStatement.setInt(3, year);
            preparedStatement.setInt(4, month);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                balance = resultSet.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return balance;
    }

    private double getTotalAmountForTypeByMonth(int userId, int year, int month, String type) {
        Connection connection = instance.getConnection();
        double total = 0;
        String sql = """
                        SELECT SUM(amount)
                        FROM transaction
                        WHERE user_id = ? AND YEAR(date) = ? AND MONTH(date) = ? AND transaction_type = ?
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            preparedStatement.setInt(2, year);
            preparedStatement.setInt(3, month);
            preparedStatement.setString(4, type);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                total = resultSet.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    @Override
    public List<Transaction> searchItem(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllList();
        }

        String searchKeyword = keyword.trim().toLowerCase();
        List<Transaction> allTransactions = getAllList();
        
        return allTransactions.stream()
                .filter(transaction -> {
                    // Kiểm tra mô tả
                    String description = transaction.getDescription() != null ? 
                        transaction.getDescription().toLowerCase() : "";
                    if (description.contains(searchKeyword)) {
                        return true;
                    }

                    // Kiểm tra loại giao dịch
                    String type = transaction.getTransactionType() != null ? 
                        transaction.getTransactionType().getType().toLowerCase() : "";
                    if (type.contains(searchKeyword)) {
                        return true;
                    }

                    // Kiểm tra số tiền
                    String amount = String.valueOf(transaction.getAmount()).toLowerCase();
                    if (amount.contains(searchKeyword)) {
                        return true;
                    }

                    // Kiểm tra ngày giờ
                    String dateTime = transaction.getDateTime() != null ? 
                        transaction.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")).toLowerCase() : "";
                    if (dateTime.contains(searchKeyword)) {
                        return true;
                    }

                    return false;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findAll() {
        return getAllList();
    }

    private Map<String, Double> getMonthlyAmounts(int userId, String type) {
        Map<String, Double> monthlyAmounts = new HashMap<>();
        Connection connection = instance.getConnection();
        String sql = """
                    WITH RECURSIVE last_6_months AS (
                                SELECT DATE_FORMAT(CURDATE() - INTERVAL 5 MONTH, '%Y-%m') AS month_year
                                UNION ALL
                                SELECT DATE_FORMAT(STR_TO_DATE(CONCAT(month_year,'-01'), '%Y-%m-%d') + INTERVAL 1 MONTH, '%Y-%m')
                                FROM last_6_months
                                WHERE month_year < DATE_FORMAT(CURDATE(), '%Y-%m')
                            )
                            SELECT
                                m.month_year as month_year,
                                IF(SUM(amount) IS NULL, 0, SUM(amount)) AS total_amount
                            FROM transaction as t RIGHT JOIN last_6_months as m ON DATE_FORMAT(t.date, '%Y-%m') = m.month_year AND t.user_id = ? AND t.transaction_type = ?
                            GROUP BY m.month_year
                            ORDER BY m.month_year;
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            preparedStatement.setString(2, type);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                monthlyAmounts.put(resultSet.getString("month_year"), resultSet.getDouble("total_amount"));
            }
            return monthlyAmounts;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return monthlyAmounts;
    }

    @Override
    public Map<String, Double> getTotalIncomeLast6Weeks() {
        return getWeeklyAmounts(UserSession.getUserSessionInstance().getUser().getUserId(), TransactionType.INCOME.name());
    }

    @Override
    public Map<String, Double> getTotalExpenseLast6Weeks() {
        return getWeeklyAmounts(UserSession.getUserSessionInstance().getUser().getUserId(), TransactionType.EXPENSE.name());
    }

    @Override
    public Map<String, Double> getTotalIncomeLast6Years() {
        return getYearlyAmounts(UserSession.getUserSessionInstance().getUser().getUserId(), TransactionType.INCOME.name());
    }

    @Override
    public Map<String, Double> getTotalExpenseLast6Years() {
        return getYearlyAmounts(UserSession.getUserSessionInstance().getUser().getUserId(), TransactionType.EXPENSE.name());
    }

    private Map<String, Double> getWeeklyAmounts(int userId, String type) {
        Map<String, Double> weeklyAmounts = new HashMap<>();
        Connection connection = instance.getConnection();
        String sql = """
                    WITH RECURSIVE last_6_weeks AS (
                        SELECT DATE_FORMAT(CURDATE() - INTERVAL 5 WEEK, '%Y-%u') AS week_year
                        UNION ALL
                        SELECT DATE_FORMAT(STR_TO_DATE(CONCAT(week_year,'-1'), '%Y-%u-%w') + INTERVAL 1 WEEK, '%Y-%u')
                        FROM last_6_weeks
                        WHERE week_year < DATE_FORMAT(CURDATE(), '%Y-%u')
                    )
                    SELECT
                        CONCAT('Tuần ', WEEK(STR_TO_DATE(CONCAT(w.week_year,'-1'), '%Y-%u-%w'))) as week_label,
                        IF(SUM(amount) IS NULL, 0, SUM(amount)) AS total_amount
                    FROM transaction as t RIGHT JOIN last_6_weeks as w ON DATE_FORMAT(t.date, '%Y-%u') = w.week_year AND t.user_id = ? AND t.transaction_type = ?
                    GROUP BY w.week_year
                    ORDER BY w.week_year;
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            preparedStatement.setString(2, type);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                weeklyAmounts.put(resultSet.getString("week_label"), resultSet.getDouble("total_amount"));
            }
            return weeklyAmounts;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return weeklyAmounts;
    }

    private Map<String, Double> getYearlyAmounts(int userId, String type) {
        Map<String, Double> yearlyAmounts = new HashMap<>();
        Connection connection = instance.getConnection();
        String sql = """
                    WITH RECURSIVE last_6_years AS (
                        SELECT DATE_FORMAT(CURDATE() - INTERVAL 5 YEAR, '%Y') AS year
                        UNION ALL
                        SELECT DATE_FORMAT(STR_TO_DATE(CONCAT(year,'-01-01'), '%Y-%m-%d') + INTERVAL 1 YEAR, '%Y')
                        FROM last_6_years
                        WHERE year < DATE_FORMAT(CURDATE(), '%Y')
                    )
                    SELECT
                        y.year as year_label,
                        IF(SUM(amount) IS NULL, 0, SUM(amount)) AS total_amount
                    FROM transaction as t RIGHT JOIN last_6_years as y ON DATE_FORMAT(t.date, '%Y') = y.year AND t.user_id = ? AND t.transaction_type = ?
                    GROUP BY y.year
                    ORDER BY y.year ASC;
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            preparedStatement.setString(2, type);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                yearlyAmounts.put(resultSet.getString("year_label"), resultSet.getDouble("total_amount"));
            }
            return yearlyAmounts;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return yearlyAmounts;
    }
}
