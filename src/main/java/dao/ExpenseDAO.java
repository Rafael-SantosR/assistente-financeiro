package dao;

import models.Expense;
import database.Database;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {

    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public void addExpense(String category, double value) {
        String sql = "INSERT INTO expenses(category, value, created_at) VALUES(?,?,?)";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, category);
            pstmt.setDouble(2, value);
            pstmt.setString(3, getCurrentTimestamp());
            pstmt.executeUpdate();
            System.out.println("Gasto adicionado ao banco!");
        } catch (SQLException e) {
            System.out.println("Erro ao adicionar gasto: " + e.getMessage());
        }
    }

    public List<Expense> listExpenses() {
        String sql = "SELECT * FROM expenses";
        List<Expense> expenses = new ArrayList<>();

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                expenses.add(new Expense(
                        rs.getInt("id"),
                        rs.getString("category"),
                        rs.getDouble("value"),
                        rs.getString("created_at")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar gastos: " + e.getMessage());
        }
        return expenses;
    }

    public void deleteExpense(int id) {
        String sql = "DELETE FROM expenses WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            if(affectedRows > 0) System.out.println("Gasto removido com sucesso.");
            else System.out.println("Nenhum gasto encontrado com este ID.");
        } catch (SQLException e) {
            System.out.println("Erro ao deletar gasto: " + e.getMessage());
        }
    }

    public double getTotalExpenses() {
        String sql = "SELECT SUM(value) as total FROM expenses";
        double total = 0;

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                total = rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao calcular total: " + e.getMessage());
        }
        return total;
    }
}