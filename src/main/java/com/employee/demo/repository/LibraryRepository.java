package com.employee.demo.repository;

import com.employee.demo.entity.Library;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Library Repository Interface
 * Provides CRUD operations for Library entity
 */
@Repository
public interface LibraryRepository extends JpaRepository<Library, Long> {
    Optional<Library> findByBookId(String bookId);
    boolean existsByBookId(String bookId);
}
