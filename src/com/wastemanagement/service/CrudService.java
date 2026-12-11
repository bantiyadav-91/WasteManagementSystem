package com.wastemanagement.service;

import com.wastemanagement.exception.ValidationException;

import java.sql.SQLException;
import java.util.List;

/**
 * The three master and operational services share this contract.
 * The screens do not depend on the concrete class, only on these operations.
 */
public interface CrudService<T> {

    void add(T item) throws ValidationException, SQLException;

    void update(T item) throws ValidationException, SQLException;

    void delete(int id) throws ValidationException, SQLException;

    List<T> findAll() throws SQLException;
}
