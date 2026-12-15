package com.healthcare.healthcaremanagement;

import java.util.List;

// Abstraction: generic interface defining standard CRUD contract for all services
public interface ManagementService<T> {
    // CRUD: Read (all records)
    List<T> getAll();

    // CRUD: Create (persist new record)
    void save(T item);

    // CRUD: Update (modify existing record by ID)
    void update(String id, T item);

    // CRUD: Delete (remove record by ID)
    void delete(String id);

    // CRUD: Read (single record by ID)
    T getById(String id);
}
