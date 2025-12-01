package com.incomer.budget.repositories;

public interface IRepository<T> {
    void save(T entity);
    T findById(long id);
}
