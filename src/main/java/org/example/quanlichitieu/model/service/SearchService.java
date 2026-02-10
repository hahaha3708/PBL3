package org.example.quanlichitieu.model.service;

import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.entity.Role;
import org.example.quanlichitieu.model.entity.Save;
import org.example.quanlichitieu.model.repository.ISearch;
import org.example.quanlichitieu.model.repository.impl.TransactionRepositoryImpl;
import org.example.quanlichitieu.model.repository.impl.UserRepositoryImpl;
import org.example.quanlichitieu.model.repository.impl.RoleRepositoryImpl;
import org.example.quanlichitieu.model.repository.impl.SaveRepositoryImpl;

import java.util.List;
import java.util.stream.Collectors;

public class SearchService {

    private final ISearch<Transaction> searchRepository = new TransactionRepositoryImpl();
    private final ISearch<User> userSearchRepository = new UserRepositoryImpl(); // Assuming User search is implemented similarly
    private final ISearch<Role> roleRepository = new RoleRepositoryImpl();
    private final ISearch<Save> saveRepository = new SaveRepositoryImpl();

    public List<Transaction> searchTransaction(String keyword) {
        return searchRepository.searchItem(keyword);
    }

    public List<User> searchUser(String keyword) {
        return userSearchRepository.searchItem(keyword);
    }

    public List<Role> searchRole(String keyword) {
        return roleRepository.searchItem(keyword);
    }

    public List<Save> searchSave(String keyword) {
        return saveRepository.searchItem(keyword);
    }
}
