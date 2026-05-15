package tools;

import database.Database;

/**
 * Teste manual das ExpenseTools (sem IA).
 * Execute este arquivo para verificar se as tools estão funcionando
 * corretamente antes de integrá-las ao ChatService (Pessoa 3).
 */
public class ExpenseToolsTest {

    public static void main(String[] args) {
        // Inicializa o banco antes de qualquer operação
        Database.initializeDatabase();

        ExpenseTools tools = new ExpenseTools();

        System.out.println("=== TESTE DAS EXPENSE TOOLS ===\n");

        // 1. Adicionar gastos
        System.out.println(tools.addExpense("Alimentação", 50.00));
        System.out.println(tools.addExpense("Transporte", 12.50));
        System.out.println(tools.addExpense("Lazer", 80.00));
        System.out.println(tools.addExpense("Alimentação", 35.90));

        // 2. Listar todos os gastos
        System.out.println("\n" + tools.listExpenses());

        // 3. Ver total
        System.out.println(tools.getTotalExpenses());

        // 4. Resumo por categoria
        System.out.println("\n" + tools.getMonthlySummary());

        // 5. Remover um gasto
        System.out.println("\n" + tools.deleteExpense(2));

        // 6. Listar novamente para confirmar remoção
        System.out.println("\n" + tools.listExpenses());

        // 7. Testar valores inválidos (validação)
        System.out.println("--- Teste de Validação ---");
        System.out.println(tools.addExpense("", 100.00));
        System.out.println(tools.addExpense("Alimentação", -5.00));
        System.out.println(tools.deleteExpense(-1));
    }
}
