package org.example.quanlichitieu.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.quanlichitieu.constant.PeriodTerm;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Save {
    private int saveId;
    private String description;
    private double amount;
    private int userId;
    private String fullName;
    private double targetAmount;
    private PeriodTerm periodTerm;
    private LocalDateTime dateTime;
    private String savingName;
    private int categoryId;
    private String categoryName;

    public Save(int saveId, double amountSave, int userId, PeriodTerm periodTerm, LocalDateTime dateTime, String savingName) {
        this.saveId = saveId;
        this.amount = amountSave;
        this.userId = userId;
        this.periodTerm = periodTerm;
        this.dateTime = dateTime;
        this.savingName = savingName;
        this.targetAmount = amountSave;
    }
}
