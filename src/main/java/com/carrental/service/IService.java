/*
 * File: IService.java
 * Purpose: Generic interface defining standard CRUD operations for the application's services.
 * Implementation: Defines methods for getAll, getById, add, update, and delete operations using generics.
 */
package com.carrental.service;

import java.util.List;
import java.util.Optional;

public interface IService<T> {
    List<T> getAll();

    Optional<T> getById(String id);

    void add(T item);

    void update(T item);

    void delete(String id);
}
