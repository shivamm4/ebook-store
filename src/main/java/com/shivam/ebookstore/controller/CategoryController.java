package com.shivam.ebookstore.controller;

import com.shivam.ebookstore.dto.book.BookDto;
import com.shivam.ebookstore.dto.category.CategoryDto;
import com.shivam.ebookstore.model.Category;
import com.shivam.ebookstore.repository.BookRepository;
import com.shivam.ebookstore.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    public CategoryController(CategoryRepository categoryRepository, BookRepository bookRepository) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
    }

    //  Add new Category (ADMIN only)
    @PostMapping
    public ResponseEntity<CategoryDto> addCategory(@Valid @RequestBody Category category) {
        Category saved = categoryRepository.save(category);
        CategoryDto dto = new CategoryDto(saved.getId(), saved.getName());
        return ResponseEntity.ok(dto);
    }

    //  Get all Categories (public for all users)
    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        List<CategoryDto> categories = categoryRepository.findAll()
                .stream()
                .map(cat -> new CategoryDto(cat.getId(), cat.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(categories);
    }

    //  Get all Books under a Category
    @GetMapping("/{id}/books")
    public ResponseEntity<List<BookDto>> getBooksByCategory(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        List<BookDto> books = bookRepository.findByCategory_Id(id)
                .stream()
                .map(book -> {
                    BookDto dto = new BookDto();
                    dto.setId(book.getId());
                    dto.setTitle(book.getTitle());
                    dto.setAuthor(book.getAuthor());
                    dto.setPrice(book.getPrice());
                    dto.setStock(book.getStock());
                    dto.setPopularityScore(book.getPopularityScore());
                    dto.setCategoryName(category.getName());
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(books);
    }

    //  Delete Category by ID (ADMIN only)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Prevent deletion if books exist in this category
        if (!bookRepository.findByCategory_Id(id).isEmpty()) {
            throw new RuntimeException("Cannot delete category. Books are linked with it.");
        }

        categoryRepository.delete(category);
        return ResponseEntity.ok("Category deleted successfully");
    }
}
