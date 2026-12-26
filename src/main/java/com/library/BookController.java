
package com.library;

import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.util.*;

@RestController
@RequestMapping("/api/books")
@CrossOrigin
public class BookController {

    // Get all books
    @GetMapping
    public List<Book> getAllBooks() {

        List<Book> books = new ArrayList<>();

        String query = "SELECT * FROM books";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("book_name"),
                        rs.getString("author_name")
                );

                book.setAvailable(rs.getBoolean("is_available"));
                books.add(book);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return books;
    }

    // Add a new book
    @PostMapping
    public String addBook(@RequestBody Book book) {

        if (book.getBookId() <= 0 ||
                book.getBookName() == null ||
                book.getBookName().trim().isEmpty() ||
                book.getAuthorName() == null ||
                book.getAuthorName().trim().isEmpty()) {

            return "Invalid book details!";
        }

        String query =
                "INSERT INTO books (book_id, book_name, author_name, is_available) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, book.getBookId());
            ps.setString(2, book.getBookName());
            ps.setString(3, book.getAuthorName());
            ps.setBoolean(4, true);

            ps.executeUpdate();

            return "Book added successfully!";

        } catch (SQLIntegrityConstraintViolationException e) {
            return "Book ID already exists!";

        } catch (SQLException e) {
            e.printStackTrace();
            return "Error adding book!";
        }
    }
    @PutMapping("/{id}")
    public String updateBook(@PathVariable int id,
                             @RequestBody Book book) {

        if (book.getBookName() == null ||
                book.getBookName().trim().isEmpty() ||
                book.getAuthorName() == null ||
                book.getAuthorName().trim().isEmpty()) {
            return "Invalid book details!";
        }

        String query = "UPDATE books SET book_name = ?, author_name = ? WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, book.getBookName());
            ps.setString(2, book.getAuthorName());
            ps.setInt(3, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                return "Book updated successfully!";
            } else {
                return "Book not found!";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Error updating book!";
        }
    }
    @DeleteMapping("/{id}")
    public String deleteBook(@PathVariable int id) {

        String query = "DELETE FROM books WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                return "Book deleted successfully!";
            } else {
                return "Book not found!";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Error deleting book!";
        }
    }
}
