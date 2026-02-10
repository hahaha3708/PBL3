package org.example.quanlichitieu.model.repository;

import java.util.List;

public interface ISearch<T> {
    List<T> findAll();
    List<T> searchItem(String keyword);
}
