package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.book.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface BookService {

    BookDto addBook(CreateBookRequest request);
    BookDto updateBook(Long id, UpdateBookRequest request);
    void deleteBook(Long id);
    BookDto getBookById(Long id);

    // Dynamic Filter + Sort + Pagination
    Page<BookDto> searchBooks(
            String title,
            String author,
            String category,
            Double minPrice,
            Double maxPrice,
            String sort,
            Pageable pageable
    );

    // Inventory management
    BookDto updateStock(Long id, int stock);
    List<BookDto> lowStock(int threshold);
}
