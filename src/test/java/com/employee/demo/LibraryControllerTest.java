package com.employee.demo;

import com.employee.demo.controller.LibraryController;
import com.employee.demo.entity.Library;
import com.employee.demo.service.LibraryService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Library Controller Test Class
 * Tests REST API endpoints for Library operations
 */
@SpringBootTest
@AutoConfigureMockMvc
@Slf4j
public class LibraryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LibraryService libraryService;

    private Library testBook;

    @BeforeEach
    public void setUp() {
        log.info("Setting up test data for LibraryControllerTest");
        testBook = Library.builder()
                .id(1L)
                .bookId("BOOK001")
                .name("Spring Boot Guide")
                .author("John Doe")
                .build();
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetAllBooks() throws Exception {
        log.info("Test: GET /api/library");
        when(libraryService.getAllBooks())
                .thenReturn(Arrays.asList(testBook));

        mockMvc.perform(get("/api/library")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Spring Boot Guide"));

        verify(libraryService, times(1)).getAllBooks();
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetBookById() throws Exception {
        log.info("Test: GET /api/library/1");
        when(libraryService.getBookById(1L))
                .thenReturn(Optional.of(testBook));

        mockMvc.perform(get("/api/library/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Spring Boot Guide"));

        verify(libraryService, times(1)).getBookById(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetBookByIdNotFound() throws Exception {
        log.info("Test: GET /api/library/999 - Not Found");
        when(libraryService.getBookById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/library/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetBookByBookId() throws Exception {
        log.info("Test: GET /api/library/bookid/BOOK001");
        when(libraryService.getBookByBookId("BOOK001"))
                .thenReturn(Optional.of(testBook));

        mockMvc.perform(get("/api/library/bookid/BOOK001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookId").value("BOOK001"));

        verify(libraryService, times(1)).getBookByBookId("BOOK001");
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testAddBook() throws Exception {
        log.info("Test: POST /api/library");
        when(libraryService.addBook(any(Library.class)))
                .thenReturn(testBook);

        mockMvc.perform(post("/api/library")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Spring Boot Guide"));

        verify(libraryService, times(1)).addBook(any(Library.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testUpdateBook() throws Exception {
        log.info("Test: PUT /api/library/1");
        when(libraryService.updateBook(eq(1L), any(Library.class)))
                .thenReturn(testBook);

        mockMvc.perform(put("/api/library/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Spring Boot Guide"));

        verify(libraryService, times(1)).updateBook(eq(1L), any(Library.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testDeleteBook() throws Exception {
        log.info("Test: DELETE /api/library/1");
        doNothing().when(libraryService).deleteBook(1L);

        mockMvc.perform(delete("/api/library/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(libraryService, times(1)).deleteBook(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetBookCount() throws Exception {
        log.info("Test: GET /api/library/count/total");
        when(libraryService.getBookCount()).thenReturn(1L);

        mockMvc.perform(get("/api/library/count/total")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1));

        verify(libraryService, times(1)).getBookCount();
    }

    @Test
    public void testUnauthorizedAccess() throws Exception {
        log.info("Test: Unauthorized Access");
        mockMvc.perform(get("/api/library")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
