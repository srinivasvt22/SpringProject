package com.employee.demo;

import com.employee.demo.entity.Library;
import com.employee.demo.repository.LibraryRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Library Repository Test Class
 * Tests CRUD operations at repository level
 */
@DataJpaTest
@Slf4j
public class LibraryRepositoryTest {

    @Autowired
    private LibraryRepository libraryRepository;

    private Library testBook;

    @BeforeEach
    public void setUp() {
        log.info("Setting up test data for LibraryRepositoryTest");
        testBook = Library.builder()
                .bookId("BOOK001")
                .name("Spring Boot Guide")
                .author("John Doe")
                .build();
    }

    @Test
    public void testSaveBook() {
        log.info("Test: Save Book");
        Library saved = libraryRepository.save(testBook);
        
        assertNotNull(saved.getId());
        assertEquals("BOOK001", saved.getBookId());
        assertEquals("Spring Boot Guide", saved.getName());
        assertEquals("John Doe", saved.getAuthor());
    }

    @Test
    public void testFindBookById() {
        log.info("Test: Find Book by ID");
        Library saved = libraryRepository.save(testBook);
        
        Optional<Library> found = libraryRepository.findById(saved.getId());
        
        assertTrue(found.isPresent());
        assertEquals("Spring Boot Guide", found.get().getName());
    }

    @Test
    public void testFindBookByBookId() {
        log.info("Test: Find Book by BookId");
        libraryRepository.save(testBook);
        
        Optional<Library> found = libraryRepository.findByBookId("BOOK001");
        
        assertTrue(found.isPresent());
        assertEquals("Spring Boot Guide", found.get().getName());
    }

    @Test
    public void testUpdateBook() {
        log.info("Test: Update Book");
        Library saved = libraryRepository.save(testBook);
        saved.setName("Advanced Spring Boot");
        saved.setAuthor("Jane Smith");
        
        Library updated = libraryRepository.save(saved);
        
        assertEquals("Advanced Spring Boot", updated.getName());
        assertEquals("Jane Smith", updated.getAuthor());
    }

    @Test
    public void testDeleteBook() {
        log.info("Test: Delete Book");
        Library saved = libraryRepository.save(testBook);
        Long id = saved.getId();
        
        libraryRepository.deleteById(id);
        
        Optional<Library> found = libraryRepository.findById(id);
        assertFalse(found.isPresent());
    }

    @Test
    public void testExistsByBookId() {
        log.info("Test: Check Book Exists by BookId");
        libraryRepository.save(testBook);
        
        assertTrue(libraryRepository.existsByBookId("BOOK001"));
        assertFalse(libraryRepository.existsByBookId("BOOK999"));
    }

    @Test
    public void testFindAll() {
        log.info("Test: Find All Books");
        libraryRepository.save(testBook);
        Library book2 = Library.builder()
                .bookId("BOOK002")
                .name("Java Fundamentals")
                .author("Mike Johnson")
                .build();
        libraryRepository.save(book2);
        
        var all = libraryRepository.findAll();
        
        assertEquals(2, all.size());
    }
}
