package com.sit.ipmanager.core.port;

import java.util.List;
import java.util.Optional;

/** Generic CRUD repository port for entities keyed by ID. */
public interface Repository<T, ID> {
    void save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean deleteById(ID id);
}
