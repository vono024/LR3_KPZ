package com.library.dao;

import com.library.DatabaseConnection;
import com.library.model.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorDAO {
    private Connection connection;

    public AuthorDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Author> getAllAuthors() {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT * FROM authors ORDER BY full_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                authors.add(extractAuthorFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all authors: " + e.getMessage());
        }
        return authors;
    }

    public Author getAuthorById(int id) {
        String query = "SELECT * FROM authors WHERE id_author = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractAuthorFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting author by id: " + e.getMessage());
        }
        return null;
    }

    public boolean insertAuthor(Author author) {
        String query = "INSERT INTO authors (full_name, birth_year, country, biography) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            setAuthorParameters(pstmt, author);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    author.setIdAuthor(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting author: " + e.getMessage());
        }
        return false;
    }

    public boolean updateAuthor(Author author) {
        String query = "UPDATE authors SET full_name = ?, birth_year = ?, country = ?, biography = ? WHERE id_author = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            setAuthorParameters(pstmt, author);
            pstmt.setInt(5, author.getIdAuthor());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating author: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteAuthor(int id) {
        String query = "DELETE FROM authors WHERE id_author = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting author: " + e.getMessage());
        }
        return false;
    }

    public List<Author> searchAuthors(String keyword) {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT * FROM authors WHERE full_name LIKE ? OR country LIKE ? ORDER BY full_name";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                authors.add(extractAuthorFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching authors: " + e.getMessage());
        }
        return authors;
    }

    private Author extractAuthorFromResultSet(ResultSet rs) throws SQLException {
        Author author = new Author();
        author.setIdAuthor(rs.getInt("id_author"));
        author.setFullName(rs.getString("full_name"));
        author.setBirthYear(rs.getObject("birth_year", Integer.class));
        author.setCountry(rs.getString("country"));
        author.setBiography(rs.getString("biography"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            author.setCreatedAt(created.toLocalDateTime());
        }

        return author;
    }

    private void setAuthorParameters(PreparedStatement pstmt, Author author) throws SQLException {
        pstmt.setString(1, author.getFullName());

        if (author.getBirthYear() != null) {
            pstmt.setInt(2, author.getBirthYear());
        } else {
            pstmt.setNull(2, Types.INTEGER);
        }

        pstmt.setString(3, author.getCountry());
        pstmt.setString(4, author.getBiography());
    }
}