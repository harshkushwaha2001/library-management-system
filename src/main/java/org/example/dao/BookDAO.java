package org.example.dao;

import org.example.model.Book;
import org.example.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    private int penaltyRate = 10;
    private int dueDuration = 7;

    public int getPenaltyRate() {
        return penaltyRate;
    }

    public void setPenaltyRate(int penaltyRate) {
        this.penaltyRate = penaltyRate;
    }

    public int getDueDuration() {
        return dueDuration;
    }

    public void setDueDuration(int dueDuration) {
        this.dueDuration = dueDuration;
    }



    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                books.add(new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getBoolean("available")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return books;
    }

    public boolean borrowBook(int userId, int bookId) throws SQLException {
        String sql = "INSERT INTO borrowed_books (user_id, book_id, due_date) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            LocalDate dueDate = LocalDate.now().plusDays(dueDuration);
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            ps.setDate(3, java.sql.Date.valueOf(dueDate));
            ps.executeUpdate();

            // mark book unavailable
            conn.prepareStatement("UPDATE books SET available=false WHERE id=" + bookId).executeUpdate();
            System.out.println("✅ Book borrowed. Due date: " + dueDate);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void returnBook(int userId, int bookId) throws SQLException {
        String sql = "SELECT * FROM borrowed_books WHERE user_id=? AND book_id=? AND return_date IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                LocalDate dueDate = rs.getDate("due_date").toLocalDate();
                LocalDate today = LocalDate.now();
                long daysLate = ChronoUnit.DAYS.between(dueDate, today);

                double penalty = daysLate > 0 ? daysLate * penaltyRate : 0;
                String update = "UPDATE borrowed_books SET return_date=?, penalty=? WHERE id=?";
                try (PreparedStatement ps2 = conn.prepareStatement(update)) {
                    ps2.setDate(1, java.sql.Date.valueOf(today));
                    ps2.setDouble(2, penalty);
                    ps2.setInt(3, rs.getInt("id"));
                    ps2.executeUpdate();
                }
                if (penalty > 0) {
                    System.out.println("⚠️ Returned late, Contact to Admin. Penalty = ₹" + penalty);
                } else {
                    conn.prepareStatement("UPDATE books SET available=true WHERE id=" + bookId).executeUpdate();
                    System.out.println("✅ Book returned on time!");
                }
            } else {
                System.out.println("❌ No borrowed record found!");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void viewHistory(int userId) throws SQLException {
        String sql = "SELECT b.title, bb.borrow_date, bb.return_date, bb.penalty " +
                "FROM borrowed_books bb JOIN books b ON bb.book_id=b.id " +
                "WHERE bb.user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n📖 Borrow History:");
            while (rs.next()) {
                System.out.printf("- %s | Borrowed: %s | Returned: %s | Penalty: ₹%.2f\n",
                        rs.getString("title"),
                        rs.getTimestamp("borrow_date"),
                        rs.getTimestamp("return_date"),
                        rs.getDouble("penalty"));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
