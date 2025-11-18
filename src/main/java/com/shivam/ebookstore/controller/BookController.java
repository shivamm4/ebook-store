package com.shivam.ebookstore.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shivam.ebookstore.dto.book.*;
import com.shivam.ebookstore.service.BookService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;
@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    private final BookService bookService;
    private final ObjectMapper objectMapper;

    public BookController(BookService bookService, ObjectMapper objectMapper) {
        this.bookService = bookService;
        this.objectMapper = objectMapper;
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<Page<BookDto>> getAllBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
                bookService.searchBooks(title, author, category, minPrice, maxPrice, sort, pageable)
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<BookDto> getBook(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    // ADD ONE BOOK 
    @PostMapping
    public ResponseEntity<BookDto> addBook(
            @Valid @RequestBody CreateBookRequest req) {
        return ResponseEntity.ok(bookService.addBook(req));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBookOrStock(
            @PathVariable Long id,
            @RequestBody JsonNode payload) {

        try {
            if (payload.has("stock") && payload.size() == 1) {
                int stock = payload.get("stock").asInt();
                return ResponseEntity.ok(bookService.updateStock(id, stock));
            }

            UpdateBookRequest req = objectMapper.treeToValue(payload, UpdateBookRequest.class);
            return ResponseEntity.ok(bookService.updateBook(id, req));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid update payload");
        }
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok("Deleted");
    }

    // LOW STOCK
    @GetMapping("/admin/low-stock")
    public ResponseEntity<List<BookDto>> lowStock(
            @RequestParam(defaultValue = "5") int threshold) {
        return ResponseEntity.ok(bookService.lowStock(threshold));
    }
}
