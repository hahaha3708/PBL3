package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import org.example.quanlichitieu.model.entity.Role;
import org.example.quanlichitieu.model.service.SearchService;
import org.example.quanlichitieu.model.service.Service;

public class RoleManagementViewModel {
    @Getter
    private final ObservableList<Role> listRoles = FXCollections.observableArrayList();
    private final StringProperty totalRecords = new SimpleStringProperty("");
    private final StringProperty keyword = new SimpleStringProperty("");

    private final Service service;
    private final SearchService searchService;

    public RoleManagementViewModel() {
        this.service = new Service();
        this.searchService = new SearchService();
        loadDataToList();
    }

    public void loadDataToList() {
        listRoles.clear();
        listRoles.addAll(service.listOfRoles());
        totalRecords.set(String.valueOf(listRoles.size()));
    }

    public StringProperty totalRecordsProperty() {
        return totalRecords;
    }

    public StringProperty keywordProperty() {
        return keyword;
    }

    public void searchProcess() {
        String keyword = this.keyword.get().trim();
        listRoles.clear();
        listRoles.addAll(searchService.searchRole(keyword));
        totalRecords.set(String.valueOf(listRoles.size()));
    }

    public void refreshRoleList() {
        loadDataToList();
    }

    public boolean deleteRole(Role role) {
        return service.deleteRole(role.getRoleId());
    }

    public void addRole(Role role) {
        service.addRole(role);
        loadDataToList();
    }

    public void editRole(Role role) {
        service.updateRole(role);
        loadDataToList();
    }
}
