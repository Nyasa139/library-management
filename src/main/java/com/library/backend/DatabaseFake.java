package com.library.backend;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseFake {

    // Roles
    public static final String ADMIN_ROLE = "ADMIN";
    public static final String USER_ROLE = "USER";

    public static class User {
        public String username;
        public String password;
        public String role;

        public User(String username, String password, String role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }

    public static class Book {
        public String isbn;
        public String title;
        public String author;
        public boolean available;
        public String borrowedBy; // Username string
        public String returnDate; // ISO-8601 string or formatted string

        public Book(String isbn, String title, String author, boolean available) {
            this.isbn = isbn;
            this.title = title;
            this.author = author;
            this.available = available;
            this.borrowedBy = "";
            this.returnDate = "";
        }
        
        // Constructor for a borrowed book
        public Book(String isbn, String title, String author, boolean available, String borrowedBy, String returnDate) {
            this.isbn = isbn;
            this.title = title;
            this.author = author;
            this.available = available;
            this.borrowedBy = borrowedBy;
            this.returnDate = returnDate;
        }

        public String getIsbn() { return isbn; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public boolean isAvailable() { return available; }
        public String getBorrowedBy() { return borrowedBy; }
        public String getReturnDate() { return returnDate; }
    }

    // Storage
    private static Map<String, User> users;
    private static List<Book> books;
    public static User loggedInUser = null;

    static {
        users = new HashMap<>();
        users.put("admin", new User("admin", "admin123", ADMIN_ROLE));
        users.put("user", new User("user", "user123", USER_ROLE));

        books = new ArrayList<>();
        books.add(new Book("978-0134685991", "Effective Java", "Joshua Bloch", true));
        books.add(new Book("978-0596009205", "Head First Java", "Kathy Sierra", true));
        
        // Let's have a book already borrowed by 'user'
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String futureDate = LocalDate.now().plusDays(10).format(formatter);
        books.add(new Book("978-0201633610", "Design Patterns", "Erich Gamma", false, "user", futureDate));
        
        books.add(new Book("978-0132350884", "Clean Code", "Robert C. Martin", true));
    }

    public static User authenticate(String username, String password) {
        User u = users.get(username);
        if (u != null && u.password.equals(password)) {
            loggedInUser = u;
            return u;
        }
        return null;
    }

    public static void logout() {
        loggedInUser = null;
    }

    public static List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }
    
    public static String getNextReturnDate() {
        return LocalDate.now().plusDays(14).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public static void addBook(Book b) {
        books.add(b);
    }
    
    public static void removeBook(Book b) {
        books.remove(b);
    }
}
