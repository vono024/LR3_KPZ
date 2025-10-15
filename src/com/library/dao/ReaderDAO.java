package com.library.dao;

import com.library.DatabaseConnection;
import com.library.model.Reader;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReaderDAO {
    private Connection connection;

    public ReaderDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Reader> getAllReaders() {
        List<Reader> readers = new ArrayList<>();
        String query = "SELECT * FROM readers ORDER BY last_name, first_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                readers.add(extractReaderFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all readers: " + e.getMessage());
        }
        return readers;
    }

    public Reader getReaderById(int id) {
        String query = "SELECT * FROM readers WHERE id_reader = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractReaderFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting reader by id: " + e.getMessage());
        }
        return null;
    }

    public boolean insertReader(Reader reader) {
        String query = "INSERT INTO readers (last_name, first_name, middle_name, birth_date, " +
                "address, phone, email, registration_date, is_active, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            setReaderParameters(pstmt, reader);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    reader.setIdReader(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting reader: " + e.getMessage());
        }
        return false;
    }

    public boolean updateReader(Reader reader) {
        String query = "UPDATE readers SET last_name = ?, first_name = ?, middle_name = ?, " +
                "birth_date = ?, address = ?, phone = ?, email = ?, " +
                "registration_date = ?, is_active = ?, notes = ? " +
                "WHERE id_reader = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            setReaderParameters(pstmt, reader);
            pstmt.setInt(11, reader.getIdReader());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reader: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteReader(int id) {
        String query = "DELETE FROM readers WHERE id_reader = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting reader: " + e.getMessage());
        }
        return false;
    }

    public List<Reader> searchReaders(String keyword) {
        List<Reader> readers = new ArrayList<>();
        String query = "SELECT * FROM readers WHERE last_name LIKE ? OR first_name LIKE ? " +
                "OR phone LIKE ? OR email LIKE ? ORDER BY last_name, first_name";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                readers.add(extractReaderFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching readers: " + e.getMessage());
        }
        return readers;
    }

    public List<Reader> getActiveReaders() {
        List<Reader> readers = new ArrayList<>();
        String query = "SELECT * FROM readers WHERE is_active = true ORDER BY last_name, first_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                readers.add(extractReaderFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting active readers: " + e.getMessage());
        }
        return readers;
    }

    private Reader extractReaderFromResultSet(ResultSet rs) throws SQLException {
        Reader reader = new Reader();
        reader.setIdReader(rs.getInt("id_reader"));
        reader.setLastName(rs.getString("last_name"));
        reader.setFirstName(rs.getString("first_name"));
        reader.setMiddleName(rs.getString("middle_name"));

        Date birthDate = rs.getDate("birth_date");
        if (birthDate != null) {
            reader.setBirthDate(birthDate.toLocalDate());
        }

        reader.setAddress(rs.getString("address"));
        reader.setPhone(rs.getString("phone"));
        reader.setEmail(rs.getString("email"));

        Date regDate = rs.getDate("registration_date");
        if (regDate != null) {
            reader.setRegistrationDate(regDate.toLocalDate());
        }

        reader.setActive(rs.getBoolean("is_active"));
        reader.setNotes(rs.getString("notes"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            reader.setCreatedAt(created.toLocalDateTime());
        }

        return reader;
    }

    private void setReaderParameters(PreparedStatement pstmt, Reader reader) throws SQLException {
        pstmt.setString(1, reader.getLastName());
        pstmt.setString(2, reader.getFirstName());
        pstmt.setString(3, reader.getMiddleName());

        if (reader.getBirthDate() != null) {
            pstmt.setDate(4, Date.valueOf(reader.getBirthDate()));
        } else {
            pstmt.setNull(4, Types.DATE);
        }

        pstmt.setString(5, reader.getAddress());
        pstmt.setString(6, reader.getPhone());
        pstmt.setString(7, reader.getEmail());

        if (reader.getRegistrationDate() != null) {
            pstmt.setDate(8, Date.valueOf(reader.getRegistrationDate()));
        } else {
            pstmt.setDate(8, Date.valueOf(java.time.LocalDate.now()));
        }

        pstmt.setBoolean(9, reader.isActive());
        pstmt.setString(10, reader.getNotes());
    }
}