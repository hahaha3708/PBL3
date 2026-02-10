package org.example.quanlichitieu.constant;

import lombok.Getter;

@Getter
public enum UserRole {
    ADMIN(1, "ADMIN", 1000000000),
    USER_BRONZE(2, "USER_BRONZE", 1000000),
    USER_SILVER(3, "USER_SILVER", 5000000),
    USER_GOLD(4, "USER_GOLD", 10000000),
    USER_PLATINUM(5, "USER_PLATINUM", 50000000),
    USER_DIAMOND(6, "USER_DIAMOND", 100000000);

    private final int id;
    private final String roleName;
    private final double transactionLimit;

    UserRole(int id, String roleName, double transactionLimit) {
        this.id = id;
        this.roleName = roleName;
        this.transactionLimit = transactionLimit;
    }

    @Override
    public String toString() {
        return roleName;
    }
}
