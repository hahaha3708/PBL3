package org.example.quanlichitieu.constant;


import lombok.Getter;

@Getter
public enum TransactionType {
    INCOME("INCOME"),
    EXPENSE( "EXPENSE");

    private final String type;

    TransactionType( String type) {
        this.type = type;
    }
}
