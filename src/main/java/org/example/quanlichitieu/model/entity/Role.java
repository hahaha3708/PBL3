package org.example.quanlichitieu.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {
    private int roleId;
    private String roleName;
    private double maxChiRole;
    private boolean save;
    private boolean beSpent;

    public boolean isSpent() {
        return beSpent;
    }

    public void setSpent(boolean spent) {
        beSpent = spent;
    }

    @Override
    public String toString() {
        return roleName;
    }
}
