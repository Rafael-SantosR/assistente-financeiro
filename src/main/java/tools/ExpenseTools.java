package tools;

import dao.ExpenseDAO;
import database.Database;
import models.Expense;

import java.util.List;
import java.util.Locale;

/**
 * ExpenseTools — Pessoa 2
 *
 * Esta classe funciona como a camada de "Tools" (funções) que o modelo Qwen
 * poderá chamar via tool calling. Cada método recebe parâmetros simples,
 * executa a operação no banco via ExpenseDAO e devolve uma String amigável
 * para ser exibida ao usuário ou enviada de volta ao modelo.
 */
public class ExpenseTools {

    private final ExpenseDAO dao;

    public ExpenseTools() {
        this.dao = new ExpenseDAO();
    }

    /**
     * Registra um novo gasto no banco de dados.
     *
     * @param category Categoria do gasto (ex: "alimentação", "transporte").
     * @param value    Valor do gasto em reais.
     * @return Mensagem de confirmação para o usuário.
     */
    public String addExpense(String category, double value) {
        if (value <= 0) {
            return "❌ Valor inválido. Por favor, informe um valor maior que zero.";
        }
        if (category == null || category.isBlank()) {
            return "❌ Categoria inválida. Por favor, informe uma categoria.";
        }

        dao.addExpense(category.trim().toLowerCase(Locale.ROOT), value);
        return String.format("✅ Gasto registrado com sucesso! Categoria: %s | Valor: R$ %.2f",
                capitalize(category.trim()), value);
    }

    /**
     * Lista todos os gastos salvos no banco.
     *
     * @return String formatada com todos os gastos, ou mensagem informando que
     *         não há registros.
     */
    public String listExpenses() {
        List<Expense> expenses = dao.listExpenses();

        if (expenses.isEmpty()) {
            return "📭 Nenhum gasto registrado ainda.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("📋 Lista de Gastos:\n");
        sb.append("─".repeat(50)).append("\n");

        for (Expense e : expenses) {
            sb.append(String.format(
                    "  [%d] %-20s R$ %8.2f  (%s)%n",
                    e.getId(),
                    capitalize(e.getCategory()),
                    e.getValue(),
                    e.getCreatedAt()
            ));
        }

        sb.append("─".repeat(50)).append("\n");
        sb.append(String.format("  Total: %d gasto(s) registrado(s).%n", expenses.size()));

        return sb.toString();
    }

    /**
     * Retorna o total gasto somando todos os registros do banco.
     *
     * @return String formatada com o valor total.
     */
    public String getTotalExpenses() {
        double total = dao.getTotalExpenses();
        return String.format("💰 Total gasto até agora: R$ %.2f", total);
    }

    /**
     * Remove um gasto específico pelo seu ID.
     *
     * @param id ID do gasto a ser removido.
     * @return Mensagem de confirmação ou erro.
     */
    public String deleteExpense(int id) {
        if (id <= 0) {
            return "❌ ID inválido. Informe um número inteiro positivo.";
        }
        dao.deleteExpense(id);
        return String.format("🗑️ Solicitação de remoção do gasto ID %d processada.", id);
    }

    /**
     * Gera um resumo agrupado por categoria mostrando o total gasto em cada uma.
     *
     * @return Relatório formatado por categoria.
     */
    public String getMonthlySummary() {
        List<Expense> expenses = dao.listExpenses();

        if (expenses.isEmpty()) {
            return "📭 Nenhum gasto registrado para gerar o resumo.";
        }

        // Agrupa os valores por categoria usando um mapa simples
        java.util.Map<String, Double> totaisPorCategoria = new java.util.TreeMap<>();
        for (Expense e : expenses) {
            String cat = capitalize(e.getCategory());
            totaisPorCategoria.merge(cat, e.getValue(), Double::sum);
        }

        double totalGeral = totaisPorCategoria.values().stream()
                .mapToDouble(Double::doubleValue).sum();

        StringBuilder sb = new StringBuilder();
        sb.append("📊 Resumo por Categoria:\n");
        sb.append("─".repeat(40)).append("\n");

        totaisPorCategoria.forEach((cat, total) ->
                sb.append(String.format("  %-20s R$ %8.2f%n", cat + ":", total))
        );

        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("  %-20s R$ %8.2f%n", "TOTAL GERAL:", totalGeral));

        return sb.toString();
    }

    // ─── Utilitário interno ────────────────────────────────────────────────────

    private String capitalize(String text) {
        if (text == null || text.isBlank()) return text;
        return Character.toUpperCase(text.charAt(0)) + text.substring(1).toLowerCase(Locale.ROOT);
    }
}
