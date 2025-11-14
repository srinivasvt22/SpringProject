package com.employee.demo.controller;

import com.employee.demo.entity.Library;
import com.employee.demo.service.LibraryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Library Controller
 * REST endpoints for Library CRUD operations
 */
@RestController
@RequestMapping("/library")
@Slf4j
public class LibraryController {

    @Autowired
    private LibraryService libraryService;

    /**
     * Get all books
     * @return List of books
     */
    @GetMapping
    public ResponseEntity<List<Library>> getAllBooks() {
        log.info("GET /api/library - Fetching all books");
        List<Library> books = libraryService.getAllBooks();
        return ResponseEntity.ok(books);
    }

    /**
     * Get book by ID
     * @param id Book ID
     * @return Book details
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id) {
        log.info("GET /api/library/{} - Fetching book by id", id);
        return libraryService.getBookById(id)
                .map(book -> ResponseEntity.ok((Object) book))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Book not found with id: " + id));
    }

    /**
     * Get book by book ID
     * @param bookId Book identifier
     * @return Book details
     */
    @GetMapping("/bookid/{bookId}")
    public ResponseEntity<?> getBookByBookId(@PathVariable String bookId) {
        log.info("GET /api/library/bookid/{} - Fetching book by bookId", bookId);
        return libraryService.getBookByBookId(bookId)
                .map(book -> ResponseEntity.ok((Object) book))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Book not found with bookId: " + bookId));
    }

    /**
     * Add new book
     * @param library Book details
     * @return Added book
     */
    @PostMapping
    public ResponseEntity<?> addBook(@RequestBody Library library) {
        log.info("POST /api/library - Adding new book");
        try {
            Library addedBook = libraryService.addBook(library);
            return ResponseEntity.status(HttpStatus.CREATED).body(addedBook);
        } catch (IllegalArgumentException e) {
            log.error("Error adding book: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Update book
     * @param id Book ID
     * @param libraryDetails Updated book details
     * @return Updated book
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBook(@PathVariable Long id, @RequestBody Library libraryDetails) {
        log.info("PUT /api/library/{} - Updating book", id);
        try {
            Library updatedBook = libraryService.updateBook(id, libraryDetails);
            return ResponseEntity.ok(updatedBook);
        } catch (RuntimeException e) {
            log.error("Error updating book: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Delete book
     * @param id Book ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        log.info("DELETE /api/library/{} - Deleting book", id);
        try {
            libraryService.deleteBook(id);
            return ResponseEntity.ok("Book deleted successfully");
        } catch (RuntimeException e) {
            log.error("Error deleting book: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get total number of books
     * @return Book count
     */
    @GetMapping("/count/total")
    public ResponseEntity<Long> getBookCount() {
        log.info("GET /api/library/count/total - Fetching book count");
        long count = libraryService.getBookCount();
        return ResponseEntity.ok(count);
    }
}
