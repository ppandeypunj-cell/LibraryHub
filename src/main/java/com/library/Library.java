
package com.library;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class Library {

    // Add Book
    public void addBook(Book book) {

        if (book.getBookId() <= 0 ||
                book.getBookName() == null || book.getBookName().trim().isEmpty() ||
                book.getAuthorName() == null || book.getAuthorName().trim().isEmpty()){

            System.out.println("Invalid book details!");
            return;
        }

        String query = "INSERT INTO books VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, book.getBookId());
            ps.setString(2, book.getBookName());
            ps.setString(3, book.getAuthorName());
            ps.setBoolean(4, book.isAvailable());
            ps.executeUpdate();

            System.out.println("Book added successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {

            System.out.println(
                    "Book ID already exists! Please use a different ID.");

        } catch (SQLException e) {

            System.out.println("Error adding book!");
            e.printStackTrace();
        }
    }

    // Display All Books
    public void displayBooks() {

        String query = "SELECT * FROM books";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {

                found = true;

                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("book_name"),
                        rs.getString("author_name")
                );

                book.isAvailable = rs.getBoolean("is_available");
                book.displayBook();

                System.out.println("-------------------");
            }

            if (!found) {
                System.out.println("No books available!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Search Book
    public void searchBook(int id) {

        String query = "SELECT * FROM books WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                System.out.println("Book Found!");

                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("book_name"),
                        rs.getString("author_name")
                );

                book.isAvailable = rs.getBoolean("is_available");
                book.displayBook();

            } else {
                System.out.println("Book not found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update Book
    public void updateBook(int id, String newName, String newAuthor) {

        if (newName == null || newName.trim().isEmpty() ||
                newAuthor == null || newAuthor.trim().isEmpty()) {

            System.out.println("Book name and author cannot be empty!");
            return;
        }

        String query =
                "UPDATE books SET book_name = ?, author_name = ? WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, newName);
            ps.setString(2, newAuthor);
            ps.setInt(3, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Book updated successfully!");
            } else {
                System.out.println("Book not found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete Book
    public void deleteBook(int id) {

        String query = "DELETE FROM books WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Book deleted successfully!");
            } else {
                System.out.println("Book not found!");
            }

        } catch (SQLIntegrityConstraintViolationException e) {

            System.out.println(
                    "Cannot delete this book because it has issue history!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Issue Book (Legacy method)
    public void issueBook(int id) {

        String query =
                "UPDATE books SET is_available = FALSE " +
                        "WHERE book_id = ? AND is_available = TRUE";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Book issued successfully!");
            } else {
                System.out.println("Book not found or already issued!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Return Book (Legacy method)
    public void returnBook(int id) {

        String query =
                "UPDATE books SET is_available = TRUE " +
                        "WHERE book_id = ? AND is_available = FALSE";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Book returned successfully!");
            } else {
                System.out.println("Book not found or was not issued!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
