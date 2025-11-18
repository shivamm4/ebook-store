package com.shivam.ebookstore.repository;

import com.shivam.ebookstore.model.Book;
import com.shivam.ebookstore.model.Cart;
import com.shivam.ebookstore.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUserAndBook(User user, Book book);

    List<Cart> findByUser(User user);

    void deleteByUser(User user);
}
