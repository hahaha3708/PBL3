package org.example.quanlichitieu.model.repository;

import org.example.quanlichitieu.model.entity.Transaction;
import java.util.List;
import java.util.Map;

public interface ITransaction {
    double getTotalAmountForAllUsers();
    double getTotalIncomeForAllUsers();
    double getTotalExpenseForAllUsers();
    Map<String, Double> getTotalAmountLast6Month();
    Map<String, Double> getTotalIncomeLast6Month();
    Map<String, Double> getTotalExpenseLast6Month();
    List<Transaction> getAllTransactions(int userId);
    double getTotalAmountForAllUsers(int userId);
    double getTotalIncomeForAllUsers(int userId);
    double getTotalExpenseForAllUsers(int userId);
    Map<String, Double> getTotalAmountLast6Month(int userId);
    Map <String, Double> getTotalIncomeLast6Month(int userId);
    Map<String, Double> getTotalExpenseLast6Month(int userId);

    // New methods for monthly calculations
    double getTotalIncomeForUserByMonth(int userId, int year, int month);
    double getTotalExpenseForUserByMonth(int userId, int year, int month);
    double getBalanceBeforeMonth(int userId, int year, int month);

    Map<String, Double> getTotalIncomeLast6Weeks();
    Map<String, Double> getTotalExpenseLast6Weeks();
    Map<String, Double> getTotalIncomeLast6Years();
    Map<String, Double> getTotalExpenseLast6Years();
}
