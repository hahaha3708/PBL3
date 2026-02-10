package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.model.entity.Category;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.service.SearchService;
import org.example.quanlichitieu.model.service.Service;
import org.example.quanlichitieu.session.UserSession;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TransactionManagementViewModel {
    @Getter
    private final ObservableList<Transaction> listTransactions = FXCollections.observableArrayList();
    private final StringProperty totalRecords = new SimpleStringProperty("");
    private final StringProperty keyword = new SimpleStringProperty("");
    private final BooleanProperty visible = new SimpleBooleanProperty(true);

    private final Service service;
    private final SearchService searchService;
    private Map<Integer, String> categoryNameMap;
    private Map<Integer, String> userNameMap;

    private List<Transaction> originalList = new ArrayList<>();
    private String currentFilter = null;

    public TransactionManagementViewModel() {
        this.service = new Service();
        this.searchService = new SearchService();
        if (UserSession.getUserSessionInstance().isAdmin()) {
            visible.set(false);
        }
        loadCategoryAndUserNames();
        loadDataToList();
    }

    private void loadCategoryAndUserNames() {
        List<Category> categories = service.listOfCategories();
        List<User> users = service.listOfUsers();
        
        categoryNameMap = categories.stream()
                .collect(Collectors.toMap(Category::getCategoryId, Category::getCategoryName));
        
        userNameMap = users.stream()
                .collect(Collectors.toMap(User::getUserId, User::getFullName));
    }

    public String getCategoryName(int categoryId) {
        return categoryNameMap.getOrDefault(categoryId, "Unknown");
    }

    public String getUserName(int userId) {
        return userNameMap.getOrDefault(userId, "Unknown");
    }

    public void loadDataToList() {
        originalList.clear();
        if (UserSession.getUserSessionInstance().isAdmin()) {
            originalList.addAll(service.listOfTransaction());
        } else {
            originalList.addAll(service.listOfTransactionForUser(UserSession.getUserSessionInstance().getUser().getUserId()));
        }
        applyCurrentFilter();
    }

    private void applyCurrentFilter() {
        listTransactions.clear();
        if (currentFilter == null) {
            listTransactions.addAll(originalList);
        } else {
            List<Transaction> filteredList = originalList.stream()
                    .filter(transaction -> {
                        if (transaction.getTransactionType() == null) {
                            return false;
                        }
                        return transaction.getTransactionType().getType().equals(currentFilter);
                    })
                    .collect(Collectors.toList());
            listTransactions.addAll(filteredList);
        }
        totalRecords.set(String.valueOf(listTransactions.size()));
    }

    public void filterByType(String type) {
        System.out.println("Filtering by type: " + type);
        System.out.println("Current filter: " + currentFilter);
        System.out.println("Original list size: " + originalList.size());
        
        if (currentFilter != null && currentFilter.equals(type)) {
            System.out.println("Resetting filter");
            resetFilter();
        } else {
            System.out.println("Setting new filter");
            currentFilter = type;
            applyCurrentFilter();
        }
        
        System.out.println("Filtered list size: " + listTransactions.size());
    }

    public void resetFilter() {
        System.out.println("Resetting filter");
        currentFilter = null;
        applyCurrentFilter();
    }

    public StringProperty totalRecordsProperty() {
        return totalRecords;
    }

    public void searchProcess() {
        String keyword = this.keyword.get().trim();
        
        if (keyword.isEmpty()) {
            applyCurrentFilter();
            return;
        }

        String searchKeyword = keyword.toLowerCase();
        List<Transaction> searchResults = originalList.stream()
                .filter(transaction -> {
                    // Kiểm tra mô tả
                    if (transaction.getDescription() != null && 
                        transaction.getDescription().toLowerCase().contains(searchKeyword)) {
                        return true;
                    }

                    // Kiểm tra loại giao dịch
                    if (transaction.getTransactionType() != null && 
                        transaction.getTransactionType().getType().toLowerCase().contains(searchKeyword)) {
                        return true;
                    }

                    // Kiểm tra số tiền
                    if (String.valueOf(transaction.getAmount()).toLowerCase().contains(searchKeyword)) {
                        return true;
                    }

                    // Kiểm tra ngày giờ
                    if (transaction.getDateTime() != null && 
                        transaction.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                            .toLowerCase().contains(searchKeyword)) {
                        return true;
                    }

                    // Kiểm tra tên danh mục
                    if (getCategoryName(transaction.getCategoryId()).toLowerCase().contains(searchKeyword)) {
                        return true;
                    }

                    // Kiểm tra tên người dùng
                    if (getUserName(transaction.getUserId()).toLowerCase().contains(searchKeyword)) {
                        return true;
                    }

                    return false;
                })
                .collect(Collectors.toList());

        // Áp dụng bộ lọc hiện tại nếu có
        if (currentFilter != null) {
            searchResults = searchResults.stream()
                    .filter(transaction -> {
                        if (transaction.getTransactionType() == null) {
                            return false;
                        }
                        return transaction.getTransactionType().getType().equals(currentFilter);
                    })
                    .collect(Collectors.toList());
        }
        
        listTransactions.clear();
        listTransactions.addAll(searchResults);
        totalRecords.set(String.valueOf(listTransactions.size()));
    }

    public StringProperty keywordProperty() {
        return keyword;
    }

    public BooleanProperty visibleProperty() {
        return visible;
    }

    public void editTransaction(Transaction transaction) {
        service.updateTransaction(transaction);
        loadDataToList();
    }

    public void deleteTransaction(Transaction transaction) {
        service.deleteTransaction(transaction.getTransactionId());
        loadDataToList();
    }

    public void refreshTransactionList() {
        loadCategoryAndUserNames();
        loadDataToList();
    }

    public boolean addTransaction(Transaction transaction) {
        return service.addTransaction(transaction);
    }

    public void updateTransaction(Transaction transaction) {
        service.updateTransaction(transaction);
        loadDataToList();
    }
}
