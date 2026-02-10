package org.example.quanlichitieu.model.repository;

import java.util.List;

public interface ICommon <T>{
    List<T> getAllList();
    T getObjectById(int id);
    boolean add(T object);
    boolean update(T object);
    boolean delete(int id);
    int getMaxId();
}
