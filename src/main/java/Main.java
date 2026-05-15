import database.Database;
import database.ExpenseDAO;
import models.Expense;

public class Main {
    public static void main(String[] args) {
        Database.initializeDatabase();

        ExpenseDAO dao = new ExpenseDAO();

        dao.addExpense("Alimentação", 50.00);
        dao.addExpense("Transporte", 25.50);

        System.out.println("\n--- Lista de Gastos ---");
        for (Expense e : dao.listExpenses()) {
            System.out.println(e);
        }

        System.out.println("\nTotal gasto: R$" + dao.getTotalExpenses());
    }
}