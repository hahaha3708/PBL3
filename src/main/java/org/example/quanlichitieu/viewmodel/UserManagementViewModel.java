package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.service.SearchService;
import org.example.quanlichitieu.model.service.Service;
import org.example.quanlichitieu.session.UserSession;

public class UserManagementViewModel {
    @Getter
    private final ObservableList<User> listUsers = FXCollections.observableArrayList();
    private final StringProperty totalRecords = new SimpleStringProperty("");
    private final StringProperty keyword = new SimpleStringProperty("");

    private final Service service;
    private final SearchService searchService;

    public UserManagementViewModel() {
        this.service = new Service();
        this.searchService = new SearchService();
        loadDataToList();
    }

    public void loadDataToList() {
        listUsers.clear();
        if (UserSession.getUserSessionInstance().isAdmin()) {
            listUsers.addAll(service.listOfUsers());
        } else {
            User currentUser = UserSession.getUserSessionInstance().getUser();
            if (currentUser != null) {
                listUsers.add(currentUser);
            }
        }
        totalRecords.set(String.valueOf(listUsers.size()));
    }

    public StringProperty totalRecordsProperty() {
        return totalRecords;
    }

    public void refreshUserList() {
        loadDataToList();
    }

    public void deleteUser(User user) {
        service.deleteUser(user.getUserId());
        loadDataToList();
    }

    public void searchProcess() {
        if (!UserSession.getUserSessionInstance().isAdmin()) {
            // Non-admin users cannot search for other users, so just refresh their own data
            loadDataToList();
            return;
        }

        String keyword = this.keyword.get().trim();
        listUsers.clear();
        listUsers.addAll(searchService.searchUser(keyword));
        totalRecords.set(String.valueOf(listUsers.size()));
    }

    public StringProperty keywordProperty() {
        return keyword;
    }
}
