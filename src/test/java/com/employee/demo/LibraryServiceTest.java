package com.employee.demo;

import com.employee.demo.entity.Library;
import com.employee.demo.repository.LibraryRepository;
import com.employee.demo.service.LibraryService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Library Service Test Class
 * Tests business logic for Library operations
 */
@SpringJUnitConfig
@DataJpaTest
@Slf4j
public class LibraryServiceTest {

    @Autowired
    private LibraryRepository libraryRepository;

    private LibraryService libraryService;
    private Library testBook;

    @BeforeEach
    public void setUp() {
        log.info("Setting up test data for LibraryServiceTest");
        libraryService = new LibraryService();
        
        // Inject repository using reflection for testing
        try {
            java.lang.reflect.Field field = LibraryService.class.getDeclaredField("libraryRepository");
            field.setAccessible(true);
            field.set(libraryService, libraryRepository);
        } catch (Exception e) {
            log.error("Failed to inject repository", e);
        }

        testBook = Library.builder()
                .bookId("BOOK001")
                .name("Spring Boot Guide")
                .author("John Doe")
                .build();
    }

    @Test
    public void testAddBook() {
        log.info("Test: Add Book");
        Library added = libraryService.addBook(testBook);
        
        assertNotNull(added.getId());
        assertEquals("Spring Boot Guide", added.getName());
    }

    @Test
    public void testAddBookDuplicateBookId() {
        log.info("Test: Add Book with Duplicate BookId");
        libraryService.addBook(testBook);
        
        Library duplicate = Library.builder()
                .bookId("BOOK001")
                .name("Different Title")
                .author("Jane Smith")
                .build();
        
        assertThrows(IllegalArgumentException.class, () -> {
            libraryService.addBook(duplicate);
        });
    }

    @Test
    public void testGetAllBooks() {
        log.info("Test: Get All Books");
        libraryService.addBook(testBook);
        Library book2 = Library.builder()
                .bookId("BOOK002")
                .name("Java Fundamentals")
                .author("Mike Johnson")
                .build();
        libraryService.addBook(book2);
        
        List<Library> books = libraryService.getAllBooks();
        
        assertEquals(2, books.size());
    }

    @Test
    public void testGetBookById() {
        log.info("Test: Get Book by ID");
        Library added = libraryService.addBook(testBook);
        
        Optional<Library> found = libraryService.getBookById(added.getId());
        
        assertTrue(found.isPresent());
        assertEquals("Spring Boot Guide", found.get().getName());
    }

    @Test
    public void testGetBookByBookId() {
        log.info("Test: Get Book by BookId");
        libraryService.addBook(testBook);
        
        Optional<Library> found = libraryService.getBookByBookId("BOOK001");
        
        assertTrue(found.isPresent());
        assertEquals("Spring Boot Guide", found.get().getName());
    }

    @Test
    public void testUpdateBook() {
        log.info("Test: Update Book");
        Library added = libraryService.addBook(testBook);
        
        Library updates = Library.builder()
                .bookId("BOOK001")
                .name("Advanced Spring Boot")
                .author("Jane Smith")
                .build();
        
        Library updated = libraryService.updateBook(added.getId(), updates);
        
        assertEquals("Advanced Spring Boot", updated.getName());
        assertEquals("Jane Smith", updated.getAuthor());
    }

    @Test
    public void testUpdateNonExistentBook() {
        log.info("Test: Update Non-existent Book");
        
        assertThrows(RuntimeException.class, () -> {
            libraryService.updateBook(999L, testBook);
        });
    }

    @Test
    public void testDeleteBook() {
        log.info("Test: Delete Book");
        Library added = libraryService.addBook(testBook);
        Long id = added.getId();
        
        libraryService.deleteBook(id);
        
        Optional<Library> found = libraryService.getBookById(id);
        assertFalse(found.isPresent());
    }

    @Test
    public void testDeleteNonExistentBook() {
        log.info("Test: Delete Non-existent Book");
        
        assertThrows(RuntimeException.class, () -> {
            libraryService.deleteBook(999L);
        });
    }

    @Test
    public void testGetBookCount() {
        log.info("Test: Get Book Count");
        libraryService.addBook(testBook);
        Library book2 = Library.builder()
                .bookId("BOOK002")
                .name("Java Fundamentals")
                .author("Mike Johnson")
                .build();
        libraryService.addBook(book2);
        
        long count = libraryService.getBookCount();
        
        assertEquals(2, count);
    }
}
