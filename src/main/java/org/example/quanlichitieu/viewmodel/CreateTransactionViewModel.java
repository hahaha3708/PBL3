package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import org.example.quanlichitieu.constant.TransactionType;
import org.example.quanlichitieu.model.entity.Category;
import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.service.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class CreateTransactionViewModel {
    private final ObjectProperty<TransactionType> transactionType = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> date = new SimpleObjectProperty<>(LocalDate.now());
    private final StringProperty hour = new SimpleStringProperty("00");
    private final StringProperty minute = new SimpleStringProperty("00");
    private final StringProperty second = new SimpleStringProperty("00");
    private final StringProperty amount = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final ObjectProperty<User> selectedUser = new SimpleObjectProperty<>();
    private final ObjectProperty<Category> selectedCategory = new SimpleObjectProperty<>();

    @Getter
    private final ObservableList<TransactionType> transactionTypes = FXCollections.observableArrayList();

    @Getter
    private final ObservableList<User> users = FXCollections.observableArrayList();

    @Getter
    private final ObservableList<Category> categories = FXCollections.observableArrayList();

    private final Service service;

    public CreateTransactionViewModel() {
        service = new Service();
        transactionTypes.setAll(TransactionType.values());
        users.setAll(service.listOfUsers());
        categories.setAll(service.getAllCategories());
    }

    public boolean createTransactionProcess() {
        TransactionType type = this.transactionType.get();
        LocalDate selectedDate = this.date.get();
        int hourValue = Integer.parseInt(hour.get());
        int minuteValue = Integer.parseInt(minute.get());
        int secondValue = Integer.parseInt(second.get());
        LocalTime time = LocalTime.of(hourValue, minuteValue, secondValue);
        LocalDateTime dateTime = LocalDateTime.of(selectedDate, time);
        double amountValue;
        try {
            amountValue = Double.parseDouble(amount.get());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Số tiền phải là một số hợp lệ!");
        }

        String desc = this.description.get();
        User user = this.selectedUser.get();
        Category category = this.selectedCategory.get();
        int userIdValue = user.getUserId();
        int categoryId = category.getCategoryId();

        if (type == null || desc == null || desc.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng điền đầy đủ thông tin!");
        }

        Transaction transaction = new Transaction(0, type, dateTime, amountValue, desc, userIdValue, categoryId, user.getFullName());
        return service.addTransaction(transaction);
    }

    public void updateTransaction(Transaction transaction) {
        service.updateTransaction(transaction);
    }

    public ObjectProperty<TransactionType> transactionTypeProperty() {
        return transactionType;
    }

    public ObjectProperty<LocalDate> dateProperty() {
        return date;
    }

    public StringProperty hourProperty() {
        return hour;
    }

    public StringProperty minuteProperty() {
        return minute;
    }

    public StringProperty secondProperty() {
        return second;
    }

    public StringProperty amountProperty() {
        return amount;
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    public ObjectProperty<User> selectedUserProperty() {
        return selectedUser;
    }

    public ObjectProperty<Category> categoryIdProperty() {
        return selectedCategory;
    }
}

