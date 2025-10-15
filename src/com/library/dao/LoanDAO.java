package com.library.dao;

import com.library.DatabaseConnection;
import com.library.model.Loan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {
    private Connection connection;

    public LoanDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Loan> getAllLoans() {
        List<Loan> loans = new ArrayList<>();
        String query = "SELECT l.*, b.title as book_title, " +
                "CONCAT(r.last_name, ' ', r.first_name) as reader_name " +
                "FROM loans l " +
                "JOIN books b ON l.id_book = b.id_book " +
                "JOIN readers r ON l.id_reader = r.id_reader " +
                "ORDER BY l.loan_date DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all loans: " + e.getMessage());
        }
        return loans;
    }

    public Loan getLoanById(int id) {
        String query = "SELECT l.*, b.title as book_title, " +
                "CONCAT(r.last_name, ' ', r.first_name) as reader_name " +
                "FROM loans l " +
                "JOIN books b ON l.id_book = b.id_book " +
                "JOIN readers r ON l.id_reader = r.id_reader " +
                "WHERE l.id_loan = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractLoanFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting loan by id: " + e.getMessage());
        }
        return null;
    }

    public boolean insertLoan(Loan loan) {
        String query = "INSERT INTO loans (id_book, id_reader, loan_date, due_date, " +
                "return_date, status, fine_amount, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            setLoanParameters(pstmt, loan);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    loan.setIdLoan(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting loan: " + e.getMessage());
        }
        return false;
    }

    public boolean updateLoan(Loan loan) {
        String query = "UPDATE loans SET id_book = ?, id_reader = ?, loan_date = ?, " +
                "due_date = ?, return_date = ?, status = ?, fine_amount = ?, notes = ? " +
                "WHERE id_loan = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            setLoanParameters(pstmt, loan);
            pstmt.setInt(9, loan.getIdLoan());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating loan: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteLoan(int id) {
        String query = "DELETE FROM loans WHERE id_loan = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting loan: " + e.getMessage());
        }
        return false;
    }

    public boolean returnBook(int loanId) {
        String query = "UPDATE loans SET return_date = CURDATE(), status = 'returned' WHERE id_loan = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, loanId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
        }
        return false;
    }

    public List<Loan> getActiveLoans() {
        List<Loan> loans = new ArrayList<>();
        String query = "SELECT l.*, b.title as book_title, " +
                "CONCAT(r.last_name, ' ', r.first_name) as reader_name " +
                "FROM loans l " +
                "JOIN books b ON l.id_book = b.id_book " +
                "JOIN readers r ON l.id_reader = r.id_reader " +
                "WHERE l.status = 'active' ORDER BY l.due_date";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting active loans: " + e.getMessage());
        }
        return loans;
    }

    public List<Loan> getOverdueLoans() {
        List<Loan> loans = new ArrayList<>();
        String query = "SELECT l.*, b.title as book_title, " +
                "CONCAT(r.last_name, ' ', r.first_name) as reader_name " +
                "FROM loans l " +
                "JOIN books b ON l.id_book = b.id_book " +
                "JOIN readers r ON l.id_reader = r.id_reader " +
                "WHERE l.status = 'overdue' ORDER BY l.due_date";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting overdue loans: " + e.getMessage());
        }
        return loans;
    }

    public List<Loan> searchLoans(String keyword) {
        List<Loan> loans = new ArrayList<>();
        String query = "SELECT l.*, b.title as book_title, " +
                "CONCAT(r.last_name, ' ', r.first_name) as reader_name " +
                "FROM loans l " +
                "JOIN books b ON l.id_book = b.id_book " +
                "JOIN readers r ON l.id_reader = r.id_reader " +
                "WHERE b.title LIKE ? OR r.last_name LIKE ? OR r.first_name LIKE ? " +
                "ORDER BY l.loan_date DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching loans: " + e.getMessage());
        }
        return loans;
    }

    private Loan extractLoanFromResultSet(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setIdLoan(rs.getInt("id_loan"));
        loan.setIdBook(rs.getInt("id_book"));
        loan.setIdReader(rs.getInt("id_reader"));

        Date loanDate = rs.getDate("loan_date");
        if (loanDate != null) {
            loan.setLoanDate(loanDate.toLocalDate());
        }

        Date dueDate = rs.getDate("due_date");
        if (dueDate != null) {
            loan.setDueDate(dueDate.toLocalDate());
        }

        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            loan.setReturnDate(returnDate.toLocalDate());
        }

        loan.setStatus(Loan.LoanStatus.fromString(rs.getString("status")));
        loan.setFineAmount(rs.getBigDecimal("fine_amount"));
        loan.setNotes(rs.getString("notes"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            loan.setCreatedAt(created.toLocalDateTime());
        }

        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            loan.setUpdatedAt(updated.toLocalDateTime());
        }

        loan.setBookTitle(rs.getString("book_title"));
        loan.setReaderName(rs.getString("reader_name"));

        return loan;
    }

    private void setLoanParameters(PreparedStatement pstmt, Loan loan) throws SQLException {
        pstmt.setInt(1, loan.getIdBook());
        pstmt.setInt(2, loan.getIdReader());

        if (loan.getLoanDate() != null) {
            pstmt.setDate(3, Date.valueOf(loan.getLoanDate()));
        } else {
            pstmt.setDate(3, Date.valueOf(java.time.LocalDate.now()));
        }

        if (loan.getDueDate() != null) {
            pstmt.setDate(4, Date.valueOf(loan.getDueDate()));
        } else {
            pstmt.setNull(4, Types.DATE);
        }

        if (loan.getReturnDate() != null) {
            pstmt.setDate(5, Date.valueOf(loan.getReturnDate()));
        } else {
            pstmt.setNull(5, Types.DATE);
        }

        pstmt.setString(6, loan.getStatus().getValue());
        pstmt.setBigDecimal(7, loan.getFineAmount());
        pstmt.setString(8, loan.getNotes());
    }
}