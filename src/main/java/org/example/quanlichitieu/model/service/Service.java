package org.example.quanlichitieu.model.service;

import org.example.quanlichitieu.constant.TransactionType;
import org.example.quanlichitieu.model.entity.*;
import org.example.quanlichitieu.model.repository.*;
import org.example.quanlichitieu.model.repository.impl.*;
import org.example.quanlichitieu.session.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.XYChart;

public class Service {
    private final IAccount userAccountRepository = new UserRepositoryImpl();
    private final ICommon<User> userRepository;
    private final ICommon<AnswerQuestion> answerQuestionRepository = new AnswerQuestionRepositoryImpl();
    private final ICommon<Question> questionRepository = new QuestionRepositoryImpl();
    private final QuestionRepositoryImpl questionRepositoryImpl = new QuestionRepositoryImpl();
    private final UserRepositoryImpl userRepositoryImpl = new UserRepositoryImpl();
    private final ICommon<Transaction> transactionRepository;
    private final ISave saveRepository;
    private final ICommon<Role> roleRepository;
    private final ICommon<Category> categoryRepository;

    public Service() {
        this.userRepository = new UserRepositoryImpl();
        this.categoryRepository = new CategoryRepositoryImpl();
        this.transactionRepository = new TransactionRepositoryImpl();
        this.saveRepository = new SaveRepositoryImpl();
        this.roleRepository = new RoleRepositoryImpl();
    }

    // Method for an account
    public boolean userLogin(String username, String password){
        return userAccountRepository.login(username, password);
    }

    public boolean userRegister(String username){
        return userAccountRepository.register(username);
    }

    public boolean userForgotPassword(String username, int questionId, String answer){
        return userAccountRepository.forgotPassword(username, questionId, answer);
    }

    // Method for user
    public boolean deleteUser(int userId){
        return userRepository.delete(userId);
    }
    public boolean addUser(User user){
        return userRepository.add(user);
    }

    public boolean updateUser(User user){
        return userRepository.update(user);
    }

    public List<User> listOfUsers(){
        return userRepository.getAllList();
    }
    public int getMaxUserId(){
        return userRepository.getMaxId();
    }

    public User getUserAuthenticated(String username) {
        return userRepositoryImpl.getUserByUsername(username);
    }
    public User getUserById(int userId) {
        return userRepository.getObjectById(userId);
    }
    public boolean changPassword(int userId, String password) {
        return userAccountRepository.changePassword(userId, password);
    }
    // Method for Transaction
    public boolean addTransaction(Transaction transaction){
        return transactionRepository.add(transaction);
    }

    public List<Transaction> listOfTransaction(){
        return transactionRepository.getAllList();
    }

    public List<Transaction> listOfTransactionForUser(int userId) {
        return ((ITransaction) transactionRepository).getAllTransactions(userId);
    }

    public boolean updateTransaction(Transaction transaction) {
        return transactionRepository.update(transaction);
    }

    public boolean deleteTransaction(int transactionId) {
        return transactionRepository.delete(transactionId);
    }

    public int getMaxTransactionId() {
        return transactionRepository.getMaxId();
    }

    public Transaction getTransactionById(int transactionId) {
        return transactionRepository.getObjectById(transactionId);
    }

    public double getTotalAmountForAllUsers() {
        return ((ITransaction) transactionRepository).getTotalAmountForAllUsers();
    }
    public double getTotalIncomeForAllUsers() {
        return ((ITransaction) transactionRepository).getTotalIncomeForAllUsers();
    }

    public double getTotalExpenseForAllUsers() {
        return ((ITransaction) transactionRepository).getTotalExpenseForAllUsers();
    }

    public double getTotalSaveForUser(int userId) {
        return saveRepository.getTotalSaveForUser(userId);
    }

    public double getTotalSaveForAllUsers() {
        return saveRepository.getTotalSaveForAllUsers();
    }

    public Map<String, Double> getTotalAmountLast6Month() {
        Map<String, Double> result = new TreeMap<>();
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        Map<String, Double> incomeData = getTotalIncomeLast6Month();
        Map<String, Double> expenseData = getTotalExpenseLast6Month();
        
        // Sắp xếp theo thứ tự thời gian
        for (String month : incomeData.keySet()) {
            double income = incomeData.get(month);
            double expense = expenseData.getOrDefault(month, 0.0);
            result.put(month, income - expense);
        }
        return result;
    }

    public Map<String, Double> getTotalIncomeLast6Month() {
        Map<String, Double> result = new TreeMap<>();
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        java.time.LocalDate now = java.time.LocalDate.now();
        
        for (int i = 5; i >= 0; i--) {
            java.time.LocalDate date = now.minusMonths(i);
            String monthKey = String.format("%02d/%d", date.getMonthValue(), date.getYear());
            double total = getTotalIncomeForUserByMonth(userId, date.getYear(), date.getMonthValue());
            result.put(monthKey, total);
        }
        return result;
    }

    public Map<String, Double> getTotalExpenseLast6Month() {
        Map<String, Double> result = new TreeMap<>();
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        java.time.LocalDate now = java.time.LocalDate.now();
        
        for (int i = 5; i >= 0; i--) {
            java.time.LocalDate date = now.minusMonths(i);
            String monthKey = String.format("%02d/%d", date.getMonthValue(), date.getYear());
            double total = getTotalExpenseForUserByMonth(userId, date.getYear(), date.getMonthValue());
            result.put(monthKey, total);
        }
        return result;
    }

    public double getTotalAmountForUser(int userId) {
        return ((ITransaction) transactionRepository).getTotalAmountForAllUsers(userId);
    }

    public double getTotalIncomeForUser(int userId) {
        return ((ITransaction) transactionRepository).getTotalIncomeForAllUsers(userId);
    }

    public double getTotalExpenseForUser(int userId) {
        return ((ITransaction) transactionRepository).getTotalExpenseForAllUsers(userId);
    }

    // New methods for monthly calculations
    public double getTotalIncomeForUserByMonth(int userId, int year, int month) {
        return ((ITransaction) transactionRepository).getTotalIncomeForUserByMonth(userId, year, month);
    }

    public double getTotalExpenseForUserByMonth(int userId, int year, int month) {
        return ((ITransaction) transactionRepository).getTotalExpenseForUserByMonth(userId, year, month);
    }

    public double getTotalSavingsAddedForUserByMonth(int userId, int year, int month) {
        return saveRepository.getTotalSavingsAddedForUserByMonth(userId, year, month);
    }

    public double getBalanceBeforeMonth(int userId, int year, int month) {
        return ((ITransaction) transactionRepository).getBalanceBeforeMonth(userId, year, month);
    }

    // Method for AnswerQuestion
    public void addAnswerQuestion(AnswerQuestion answerQuestion){
        answerQuestionRepository.add(answerQuestion);
    }

    // Method for Question
    public int getQuestionIdByContent(String questionContent) {
        return questionRepositoryImpl.getQuestionIdByContent(questionContent);
    }

    public List<Question> getAllQuestion() {
        return questionRepository.getAllList();
    }

    // Method for Save
    public List<Save> listOfSaving() {
        return saveRepository.getAllList();
    }

    public List<Save> listOfSavingForUser(int userId) {
        return saveRepository.getAllSaving(userId);
    }

    public void addSaving(Save save) {
        saveRepository.add(save);
    }

    public void updateSaving(Save save) {
        saveRepository.update(save);
    }

    public void deleteSaving(int saveId) {
        saveRepository.delete(saveId);
    }

    public Save getSavingById(int saveId) {
        return saveRepository.getObjectById(saveId);
    }

    // Method for Roles
    public List<Role> getAllRoles() {
        return roleRepository.getAllList();
    }
    public boolean addRole(Role role) {
        return roleRepository.add(role);
    }
    public boolean updateRole(Role role) {
        return roleRepository.update(role);
    }
    public boolean deleteRole(int roleId) {
       return roleRepository.delete(roleId);
    }
    // Method for Category
    public List<Category> getAllCategories() {
        return categoryRepository.getAllList();
    }

    public List<Category> listOfCategories() {
        return categoryRepository.getAllList();
    }

    // New methods for Dashboard
    public Map<String, Double> getDataToPanel() {
        Map<String, Double> data = new HashMap<>();
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        
        // Tính tổng số tiền giao dịch (không bao gồm tiết kiệm)
        double totalIncome = getTotalIncomeForUser(userId);
        double totalExpense = getTotalExpenseForUser(userId);
        double totalAmount = totalIncome - totalExpense;
        
        // Lấy tổng tiết kiệm từ tất cả các khoản tiết kiệm
        double totalSave = getTotalSaveForUser(userId);

        data.put("totalAmount", totalAmount);
        data.put("totalIncome", totalIncome);
        data.put("totalExpense", totalExpense);
        data.put("totalSave", totalSave);

        return data;
    }

    public ObservableList<XYChart.Series<String, Number>> getDataToChart() {
        ObservableList<XYChart.Series<String, Number>> seriesList = FXCollections.observableArrayList();
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();

        // Tạo series cho tổng tiền
        XYChart.Series<String, Number> totalSeries = new XYChart.Series<>();
        totalSeries.setName("Tổng tiền");
        Map<String, Double> incomeData = getTotalIncomeLast6Month();
        Map<String, Double> expenseData = getTotalExpenseLast6Month();
        for (String month : incomeData.keySet()) {
            double income = incomeData.get(month);
            double expense = expenseData.getOrDefault(month, 0.0);
            totalSeries.getData().add(new XYChart.Data<>(month, income - expense));
        }
        seriesList.add(totalSeries);

        // Tạo series cho thu nhập
        XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();
        incomeSeries.setName("Thu nhập");
        for (Map.Entry<String, Double> entry : incomeData.entrySet()) {
            incomeSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        seriesList.add(incomeSeries);

        // Tạo series cho chi tiêu
        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        expenseSeries.setName("Chi tiêu");
        for (Map.Entry<String, Double> entry : expenseData.entrySet()) {
            expenseSeries.getData().add(new XYChart.Data<>(entry.getKey(), Math.abs(entry.getValue())));
        }
        seriesList.add(expenseSeries);

        return seriesList;
    }

    public ObservableList<XYChart.Series<String, Number>> getDataToChartByPeriod(String period) {
        ObservableList<XYChart.Series<String, Number>> seriesList = FXCollections.observableArrayList();
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();

        switch (period.toLowerCase()) {
            case "week":
                // Tạo series cho tổng tiền theo tuần
                XYChart.Series<String, Number> totalWeekSeries = new XYChart.Series<>();
                totalWeekSeries.setName("Tổng tiền");
                Map<String, Double> incomeWeekData = getTotalIncomeLast6Weeks();
                Map<String, Double> expenseWeekData = getTotalExpenseLast6Weeks();
                for (String week : incomeWeekData.keySet()) {
                    double income = incomeWeekData.get(week);
                    double expense = expenseWeekData.getOrDefault(week, 0.0);
                    totalWeekSeries.getData().add(new XYChart.Data<>(week, income - expense));
                }
                seriesList.add(totalWeekSeries);

                // Tạo series cho thu nhập theo tuần
                XYChart.Series<String, Number> incomeWeekSeries = new XYChart.Series<>();
                incomeWeekSeries.setName("Thu nhập");
                for (Map.Entry<String, Double> entry : incomeWeekData.entrySet()) {
                    incomeWeekSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                }
                seriesList.add(incomeWeekSeries);

                // Tạo series cho chi tiêu theo tuần
                XYChart.Series<String, Number> expenseWeekSeries = new XYChart.Series<>();
                expenseWeekSeries.setName("Chi tiêu");
                for (Map.Entry<String, Double> entry : expenseWeekData.entrySet()) {
                    expenseWeekSeries.getData().add(new XYChart.Data<>(entry.getKey(), Math.abs(entry.getValue())));
                }
                seriesList.add(expenseWeekSeries);
                break;

            case "month":
                // Tạo series cho tổng tiền theo tháng
                XYChart.Series<String, Number> totalMonthSeries = new XYChart.Series<>();
                totalMonthSeries.setName("Tổng tiền");
                Map<String, Double> incomeMonthData = getTotalIncomeLast6Month();
                Map<String, Double> expenseMonthData = getTotalExpenseLast6Month();
                for (String month : incomeMonthData.keySet()) {
                    double income = incomeMonthData.get(month);
                    double expense = expenseMonthData.getOrDefault(month, 0.0);
                    totalMonthSeries.getData().add(new XYChart.Data<>(month, income - expense));
                }
                seriesList.add(totalMonthSeries);

                // Tạo series cho thu nhập theo tháng
                XYChart.Series<String, Number> incomeMonthSeries = new XYChart.Series<>();
                incomeMonthSeries.setName("Thu nhập");
                for (Map.Entry<String, Double> entry : incomeMonthData.entrySet()) {
                    incomeMonthSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                }
                seriesList.add(incomeMonthSeries);

                // Tạo series cho chi tiêu theo tháng
                XYChart.Series<String, Number> expenseMonthSeries = new XYChart.Series<>();
                expenseMonthSeries.setName("Chi tiêu");
                for (Map.Entry<String, Double> entry : expenseMonthData.entrySet()) {
                    expenseMonthSeries.getData().add(new XYChart.Data<>(entry.getKey(), Math.abs(entry.getValue())));
                }
                seriesList.add(expenseMonthSeries);
                break;

            case "year":
                // Tạo series cho tổng tiền theo năm
                XYChart.Series<String, Number> totalYearSeries = new XYChart.Series<>();
                totalYearSeries.setName("Tổng tiền");
                Map<String, Double> incomeYearData = getTotalIncomeLast6Years();
                Map<String, Double> expenseYearData = getTotalExpenseLast6Years();
                java.util.List<String> sortedYears = new java.util.ArrayList<>(incomeYearData.keySet());
                java.util.Collections.sort(sortedYears); // Sắp xếp tăng dần
                for (String year : sortedYears) {
                    double income = incomeYearData.get(year);
                    double expense = expenseYearData.getOrDefault(year, 0.0);
                    totalYearSeries.getData().add(new XYChart.Data<>(year, income - expense));
                }
                seriesList.add(totalYearSeries);

                // Tạo series cho thu nhập theo năm
                XYChart.Series<String, Number> incomeYearSeries = new XYChart.Series<>();
                incomeYearSeries.setName("Thu nhập");
                for (String year : sortedYears) {
                    incomeYearSeries.getData().add(new XYChart.Data<>(year, incomeYearData.get(year)));
                }
                seriesList.add(incomeYearSeries);

                // Tạo series cho chi tiêu theo năm
                XYChart.Series<String, Number> expenseYearSeries = new XYChart.Series<>();
                expenseYearSeries.setName("Chi tiêu");
                for (String year : sortedYears) {
                    expenseYearSeries.getData().add(new XYChart.Data<>(year, Math.abs(expenseYearData.getOrDefault(year, 0.0))));
                }
                seriesList.add(expenseYearSeries);
                break;
        }

        return seriesList;
    }

    public Map<String, Double> getTotalIncomeLast6Weeks() {
        return ((ITransaction) transactionRepository).getTotalIncomeLast6Weeks();
    }

    public Map<String, Double> getTotalExpenseLast6Weeks() {
        return ((ITransaction) transactionRepository).getTotalExpenseLast6Weeks();
    }

    public Map<String, Double> getTotalIncomeLast6Years() {
        return ((ITransaction) transactionRepository).getTotalIncomeLast6Years();
    }

    public Map<String, Double> getTotalExpenseLast6Years() {
        return ((ITransaction) transactionRepository).getTotalExpenseLast6Years();
    }

    public List<Role> listOfRoles() {
        return roleRepository.getAllList();
    }

    public List<Save> getAllSavesForUser(int userId) {
        return saveRepository.getAllSavesForUser(userId);
    }

    public Role getRoleById(int roleId) {
        return roleRepository.getObjectById(roleId);
    }

    public boolean updateSecurityQuestion(int userId, int questionId, String answer) {
        return userAccountRepository.updateSecurityQuestion(userId, questionId, answer);
    }

    public Map<String, Double> getTotalAmountLast6Weeks() {
        Map<String, Double> result = new TreeMap<>();
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        Map<String, Double> incomeData = getTotalIncomeLast6Weeks();
        Map<String, Double> expenseData = getTotalExpenseLast6Weeks();
        
        for (String week : incomeData.keySet()) {
            double income = incomeData.get(week);
            double expense = expenseData.getOrDefault(week, 0.0);
            result.put(week, income - expense);
        }
        return result;
    }

    public Map<String, Double> getTotalAmountLast6Years() {
        Map<String, Double> result = new TreeMap<>();
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        Map<String, Double> incomeData = getTotalIncomeLast6Years();
        Map<String, Double> expenseData = getTotalExpenseLast6Years();
        
        for (String year : incomeData.keySet()) {
            double income = incomeData.get(year);
            double expense = expenseData.getOrDefault(year, 0.0);
            result.put(year, income - expense);
        }
        return result;
    }
}
