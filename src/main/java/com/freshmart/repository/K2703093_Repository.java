package com.freshmart.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic storage contract (Repository pattern). Services depend on this
 * shape rather than on SQL, so the storage could change without touching them.
 *
 * @param <T>  the stored type
 * @param <ID> the type of its key
 */
public interface K2703093_Repository<T, ID> {

    Optional<T> findById(ID id);

    List<T> findAll();

    /** Inserts a new record or updates the existing one with the same key. */
    void save(T item);

    void delete(ID id);
}
