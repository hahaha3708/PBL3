package org.example.quanlichitieu.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.quanlichitieu.constant.TransactionType;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    private int transactionId;
    private TransactionType transactionType;
    private LocalDateTime dateTime;
    private double amount;
    private String description;
    private int userId;
    private int categoryId;
    private String fullName;
}
