package com.dotech.intenciondevoto.db.service;

import java.util.List;

interface IDBService<T> {
    void deleteAll();
    List<T> getAll();
    boolean addAll(List<T> list);
    boolean add(T t);

    T getById(int id);
    boolean deleteById(int id);

}
