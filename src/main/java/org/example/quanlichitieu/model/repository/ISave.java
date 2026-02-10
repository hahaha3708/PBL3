package org.example.quanlichitieu.model.repository;

import org.example.quanlichitieu.model.entity.Save;

import java.util.List;

public interface ISave extends ICommon<Save> {
    List<Save> getAllSaving(int userId);
    double getTotalSaveForUser(int userId);
    double getTotalSaveForAllUsers();
    Save getSaveById(int saveId);
    List<Save> getAllSavesForUser(int userId);
    double getTotalSavingsAddedForUserByMonth(int userId, int year, int month);
}
