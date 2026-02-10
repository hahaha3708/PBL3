package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import org.example.quanlichitieu.model.entity.Save;
import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.model.service.Service;
import org.example.quanlichitieu.session.UserSession;
import java.util.List;

public class SaveManagementViewModel {
    private final ObjectProperty<Save> selectedValue = new SimpleObjectProperty<>();
    @Getter
    private final ObservableList<Save> listSaves = FXCollections.observableArrayList();
    private final StringProperty totalRecords = new SimpleStringProperty("");
    private final BooleanProperty visible = new SimpleBooleanProperty(true);
    private final StringProperty keyword = new SimpleStringProperty("");
    private final Service service;

    public SaveManagementViewModel() {
        this.service = new Service();
        if (!UserSession.getUserSessionInstance().isAdmin()) {
            visible.set(false);
        }
        loadDataToList();
    }

    public void refreshSavingList() {
        loadDataToList();
    }

    private void loadDataToList() {
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        List<Save> saves = service.getAllSavesForUser(userId);
        listSaves.clear();
        listSaves.addAll(saves);
        totalRecords.set(String.format("Tổng số: %d", saves.size()));
    }

    public StringProperty keywordProperty() {
        return keyword;
    }

    public void searchProcess() {
        String searchKeyword = this.keyword.get();
        if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
            loadDataToList();
            return;
        }
        
        List<Save> searchResults = service.getAllSavesForUser(UserSession.getUserSessionInstance().getUser().getUserId())
            .stream()
            .filter(save -> save.getSavingName().toLowerCase().contains(searchKeyword.toLowerCase()))
            .toList();
            
        listSaves.clear();
        listSaves.addAll(searchResults);
        totalRecords.set(String.format("Tổng số: %d", searchResults.size()));
    }

    public void deleteSave(int saveId) {
        service.deleteSaving(saveId);
    }

    public void updateSave(Save save) {
        service.updateSaving(save);
    }

    public void addSave(Save save) {
        service.addSaving(save);
    }

    public void addTransaction(Transaction transaction) {
        service.addTransaction(transaction);
    }

    public ObjectProperty<Save> selectedValueProperty() {
        return selectedValue;
    }

    public StringProperty totalRecordsProperty() {
        return totalRecords;
    }

    public BooleanProperty visibleProperty() {
        return visible;
    }

    public ObservableList<Save> getListSaves() {
        return listSaves;
    }
}
