package org.example.quanlichitieu.model.repository.impl;

import org.example.quanlichitieu.config.DatabaseConnector;
import org.example.quanlichitieu.model.entity.Role;
import org.example.quanlichitieu.model.repository.ICommon;
import org.example.quanlichitieu.model.repository.ISearch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class RoleRepositoryImpl implements ICommon<Role>, ISearch<Role> {

    private final DatabaseConnector instance = DatabaseConnector.getInstance();
    private final List<Role> roles = new ArrayList<>();

    @Override
    public List<Role> getAllList() {
        List<Role> roles = new ArrayList<>();
        String sql = "SELECT * FROM role";
        try (Connection conn = instance.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Role role = new Role();
                role.setRoleId(rs.getInt("role_id"));
                role.setRoleName(rs.getString("role_name"));
                role.setMaxChiRole(rs.getDouble("transaction_limit"));
                role.setSave(rs.getBoolean("is_save"));
                role.setSpent(rs.getBoolean("be_spent"));
                roles.add(role);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return roles;
    }

    @Override
    public boolean add(Role role) {
        String sql = "INSERT INTO role (role_name, transaction_limit, is_save, be_spent) VALUES (?, ?, ?, ?)";
        try (Connection conn = instance.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, role.getRoleName());
            stmt.setDouble(2, role.getMaxChiRole());
            stmt.setBoolean(3, role.isSave());
            stmt.setBoolean(4, role.isSpent());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Role role) {
        String sql = "UPDATE role SET role_name = ?, transaction_limit = ?, is_save = ?, be_spent = ? WHERE role_id = ?";
        try (Connection conn = instance.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, role.getRoleName());
            stmt.setDouble(2, role.getMaxChiRole());
            stmt.setBoolean(3, role.isSave());
            stmt.setBoolean(4, role.isSpent());
            stmt.setInt(5, role.getRoleId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        // Không cho phép xóa role ADMIN (id = 1)
        if (id == 1) {
            return false;
        }

        try (Connection conn = instance.getConnection()) {
            // Kiểm tra xem có user nào đang sử dụng role này không
            String checkUsersSql = "SELECT COUNT(*) FROM user WHERE roleId = ?";
            try (PreparedStatement stmt = conn.prepareStatement(checkUsersSql)) {
                stmt.setInt(1, id);
                ResultSet rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    // Có user đang sử dụng role này, không cho phép xóa
                    return false;
                }
            }

            // Nếu không có user nào sử dụng, tiến hành xóa role
            String deleteRoleSql = "DELETE FROM role WHERE role_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteRoleSql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Role getObjectById(int id) {
        String sql = "SELECT * FROM role WHERE role_id = ?";
        try (Connection conn = instance.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Role role = new Role();
                role.setRoleId(rs.getInt("role_id"));
                role.setRoleName(rs.getString("role_name"));
                role.setMaxChiRole(rs.getDouble("transaction_limit"));
                role.setSave(rs.getBoolean("is_save"));
                role.setSpent(rs.getBoolean("be_spent"));
                return role;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public int getMaxId() {
        return 0;
    }

    @Override
    public List<Role> findAll() {
        return roles;
    }

    @Override
    public List<Role> searchItem(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllList();
        }
        return getAllList().stream()
                .filter(role -> role.getRoleName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }
}
