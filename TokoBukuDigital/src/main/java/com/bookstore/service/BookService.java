package com.bookstore.service;

import com.bookstore.model.Book;

import java.util.ArrayList;
import java.util.List;

public class BookService {

    public static List<Book> getBooks() {
        List<Book> books = new ArrayList<>();

        books.add(new Book(
                1,
                "Atomic Habits",
                "James Clear",
                120000,
                "/com/bookstore/images/atomic-habits.jpg"
        ));

        books.add(new Book(
                2,
                "Clean Code",
                "Robert C. Martin",
                150000,
                "/com/bookstore/images/clean-code.jpg"
        ));

        books.add(new Book(
                3,
                "Filosofi Teras",
                "Henry Manampiring",
                95000,
                "/com/bookstore/images/filosofi-teras.jpg"
        ));

        books.add(new Book(
                4,
                "Laut Bercerita",
                "Leila S. Chudori",
                110000,
                "/com/bookstore/images/laut-bercerita.jpg"
        ));

        books.add(new Book(
                5,
                "Rich Dad Poor Dad",
                "Robert Kiyosaki",
                105000,
                "/com/bookstore/images/rich-dad.jpg"
        ));

        books.add(new Book(
                6,
                "Sapiens",
                "Yuval Noah Harari",
                175000,
                "/com/bookstore/images/sapiens.jpg"
        ));

        return books;
    }
}