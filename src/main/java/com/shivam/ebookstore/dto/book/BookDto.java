package com.shivam.ebookstore.dto.book;

public class BookDto {
    private Long id;
    private String title;
    private String author;
    private Double price;
    private Integer stock;
    private Double popularityScore;
    private String categoryName;

    private Integer displayNumber;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public Double getPopularityScore() { return popularityScore; }
    public void setPopularityScore(Double popularityScore) { this.popularityScore = popularityScore; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public Integer getDisplayNumber() { return displayNumber; }
    public void setDisplayNumber(Integer displayNumber) { this.displayNumber = displayNumber; }
}
