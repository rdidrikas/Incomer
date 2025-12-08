package com.incomer.budget.repositories;

public interface IRepository<T> {
    T findById(Long id);
}
