package com.dotech.intenciondevoto.db.service;

import java.util.List;

interface IDBService<T> {
    void deleteAll();
    List<T> getAll();
    int addAll(List<T> list);
    int add(T t);

    T getById(int id);
    boolean deleteById(int id);

}
