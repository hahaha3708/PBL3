package org.example.quanlichitieu.session;

import lombok.Getter;
import org.example.quanlichitieu.constant.UserRole;
import org.example.quanlichitieu.model.entity.User;

@Getter
public class UserSession {
    private static volatile UserSession instance = null;
    private User user;
    private UserRole userRole;

    private UserSession() {
    }

    public static synchronized UserSession getUserSessionInstance() {
        if (instance == null)
        {
            instance = new UserSession();
        }
        return instance;
    }

    public void setUser(User user) {
        this.user = user;
        System.out.println("User Role ID: " + user.getUserName());
        switch (user.getRoleId()) {
            case 1 -> this.userRole = UserRole.ADMIN;
            case 2 -> this.userRole = UserRole.USER_BRONZE;
            case 3 -> this.userRole = UserRole.USER_SILVER;
            case 4 -> this.userRole = UserRole.USER_GOLD;
            case 5 -> this.userRole = UserRole.USER_PLATINUM;
            case 6 -> this.userRole = UserRole.USER_DIAMOND;
            default -> this.userRole = null;
        }
        System.out.println("User Role ID: " + user.getRoleId());
    }

    public boolean isAdmin() {
        return userRole == UserRole.ADMIN;
    }

    public boolean isUser() {
        return  userRole != UserRole.ADMIN && userRole != null;
    }

    public synchronized void clearSession() {
        this.user = null;
        this.userRole = null;
    }

}
