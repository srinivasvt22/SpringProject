package com.employee.demo.service;

import com.employee.demo.entity.Library;
import com.employee.demo.repository.LibraryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Library Service Class
 * Handles business logic for Library entity
 */
@Service
@Transactional
@Slf4j
public class LibraryService {

    @Autowired
    private LibraryRepository libraryRepository;

    /**
     * Get all books in library
     * @return List of all books
     */
    public List<Library> getAllBooks() {
        log.info("Fetching all books from library");
        return libraryRepository.findAll();
    }

    /**
     * Get book by ID
     * @param id Book ID (database)
     * @return Optional containing book if found
     */
    public Optional<Library> getBookById(Long id) {
        log.info("Fetching book with id: {}", id);
        return libraryRepository.findById(id);
    }

    /**
     * Get book by book ID
     * @param bookId Book identifier
     * @return Optional containing book if found
     */
    public Optional<Library> getBookByBookId(String bookId) {
        log.info("Fetching book with bookId: {}", bookId);
        return libraryRepository.findByBookId(bookId);
    }

    /**
     * Add new book to library
     * @param library Library object to add
     * @return Added book
     */
    public Library addBook(Library library) {
        log.info("Adding new book with bookId: {}", library.getBookId());
        
        if (libraryRepository.existsByBookId(library.getBookId())) {
            log.error("Book with bookId {} already exists", library.getBookId());
            throw new IllegalArgumentException("Book with this bookId already exists");
        }
        
        library.setCreatedAt(System.currentTimeMillis());
        library.setUpdatedAt(System.currentTimeMillis());
        return libraryRepository.save(library);
    }

    /**
     * Update existing book
     * @param id Book ID (database)
     * @param libraryDetails Updated book details
     * @return Updated book
     */
    public Library updateBook(Long id, Library libraryDetails) {
        log.info("Updating book with id: {}", id);
        
        Library library = libraryRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Book with id {} not found", id);
                    return new RuntimeException("Book not found");
                });

        library.setBookId(libraryDetails.getBookId());
        library.setName(libraryDetails.getName());
        library.setAuthor(libraryDetails.getAuthor());
        library.setUpdatedAt(System.currentTimeMillis());

        return libraryRepository.save(library);
    }

    /**
     * Delete book from library
     * @param id Book ID (database)
     */
    public void deleteBook(Long id) {
        log.info("Deleting book with id: {}", id);
        
        if (!libraryRepository.existsById(id)) {
            log.error("Book with id {} not found", id);
            throw new RuntimeException("Book not found");
        }
        
        libraryRepository.deleteById(id);
    }

    /**
     * Get total number of books
     * @return Count of books
     */
    public long getBookCount() {
        log.info("Counting total books");
        return libraryRepository.count();
    }
}
