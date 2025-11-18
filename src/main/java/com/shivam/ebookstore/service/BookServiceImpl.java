package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.book.*;
import com.shivam.ebookstore.exception.ResourceNotFoundException;
import com.shivam.ebookstore.model.Book;
import com.shivam.ebookstore.model.Category;
import com.shivam.ebookstore.repository.BookRepository;
import com.shivam.ebookstore.repository.CategoryRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookServiceImpl(BookRepository bookRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    // Add a new book
    @Override
    public BookDto addBook(CreateBookRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock());
        book.setPopularityScore(request.getPopularityScore());
        book.setCategory(category);

        return toDto(bookRepository.save(book));
    }

    // Update a book
    @Override
    public BookDto updateBook(Long id, UpdateBookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (request.getTitle() != null) book.setTitle(request.getTitle());
        if (request.getAuthor() != null) book.setAuthor(request.getAuthor());
        if (request.getPrice() != null) book.setPrice(request.getPrice());
        if (request.getStock() != null) book.setStock(request.getStock());
        if (request.getPopularityScore() != null) book.setPopularityScore(request.getPopularityScore());
        if (request.getCategoryId() != null) {
            Category cat = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            book.setCategory(cat);
        }

        return toDto(bookRepository.save(book));
    }

    //  Delete a book
    @Override
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found");
        }
        bookRepository.deleteById(id);
    }

    //  Get a single book by ID
    @Override
    public BookDto getBookById(Long id) {
        return bookRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
    }

    // Filter + Sort + Pagination
    @Override
    public Page<BookDto> searchBooks(String title, String author, String category,
                                     Double minPrice, Double maxPrice, String sort, Pageable pageable) {

        Specification<Book> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (title != null && !title.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }
            if (author != null && !author.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("author")), "%" + author.toLowerCase() + "%"));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category").get("name")), category.toLowerCase()));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // Sorting
        Sort sorting = switch (sort == null ? "" : sort.toLowerCase()) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "popularity_desc" -> Sort.by("popularityScore").descending();
            case "popularity_asc" -> Sort.by("popularityScore").ascending();
            case "title_desc" -> Sort.by("title").descending();
            default -> Sort.by("title").ascending();
        };

        Page<Book> books = bookRepository.findAll(
                spec,
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sorting)
        );

        return books.map(this::toDto);
    }

    //  Update stock
    @Override
    public BookDto updateStock(Long id, int stock) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        book.setStock(stock);
        return toDto(bookRepository.save(book));
    }

    //  Low-stock books
    @Override
    public List<BookDto> lowStock(int threshold) {
        List<Book> books = bookRepository.findAll();
        List<BookDto> dtos = new ArrayList<>();
        int counter = 1;
        for (Book book : books) {
            if (book.getStock() != null && book.getStock() <= threshold) {
                BookDto dto = toDto(book);
                dto.setDisplayNumber(counter++);
                dtos.add(dto);
            }
        }
        return dtos;
    }

    //  Entity → DTO
    private BookDto toDto(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setPrice(book.getPrice());
        dto.setStock(book.getStock());
        dto.setPopularityScore(book.getPopularityScore());
        dto.setCategoryName(book.getCategory() != null ? book.getCategory().getName() : null);
        return dto;
    }
}
