package chatbot;

import database.ExpenseDAO;
import io.github.ollama4j.OllamaAPI;
import io.github.ollama4j.models.chat.OllamaChatMessage;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatResult;
import models.Expense;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Chatbot {

    private static final String MODEL = "qwen2.5";
    private static final String OLLAMA_URL = "http://localhost:11434";

    private final OllamaAPI api;
    private final ExpenseDAO dao;
    private final List<OllamaChatMessage> historico;

    private static final String SYSTEM_PROMPT =
            "Você é um assistente financeiro pessoal simpático e objetivo. " +
                    "Você ajuda o usuário a registrar, listar e analisar os gastos dele.\n\n" +
                    "Quando o usuário quiser registrar um gasto, extraia a categoria e o valor da mensagem " +
                    "e responda com o seguinte formato exato (sem mais nada antes ou depois):\n" +
                    "REGISTRAR_GASTO|categoria|valor\n\n" +
                    "Quando o usuário quiser ver os gastos, responda exatamente:\n" +
                    "LISTAR_GASTOS\n\n" +
                    "Quando o usuário quiser saber o total gasto, responda exatamente:\n" +
                    "TOTAL_GASTOS\n\n" +
                    "Quando o usuário quiser deletar um gasto pelo ID, responda exatamente:\n" +
                    "DELETAR_GASTO|id\n\n" +
                    "Para qualquer outra conversa, responda normalmente em português. Seja breve e direto.";

    public Chatbot() {
        this.api = new OllamaAPI(OLLAMA_URL);
        this.api.setRequestTimeoutSeconds(120);
        this.dao = new ExpenseDAO();
        this.historico = new ArrayList<>();

        historico.add(new OllamaChatMessage(OllamaChatMessageRole.SYSTEM, SYSTEM_PROMPT));
    }

    public void iniciar() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("===========================================");
        System.out.println("   Assistente Financeiro IA (Qwen2.5)     ");
        System.out.println("===========================================");
        System.out.println("Digite 'sair' para encerrar.\n");

        while (true) {
            System.out.print("Voce: ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("sair")) {
                System.out.println("Assistente: Ate mais! Cuide bem das suas financas!");
                break;
            }

            if (input.isEmpty()) continue;

            String resposta = processarMensagem(input);
            System.out.println("Assistente: " + resposta + "\n");
        }

        scanner.close();
    }

    private String processarMensagem(String mensagemUsuario) {
        try {
            historico.add(new OllamaChatMessage(OllamaChatMessageRole.USER, mensagemUsuario));

            // Metodo correto para ollama4j 1.0.79
            OllamaChatResult result = api.chat(MODEL, historico);
            String respostaIA = result.getResponseModel().getMessage().getContent().trim();

            historico.add(new OllamaChatMessage(OllamaChatMessageRole.ASSISTANT, respostaIA));

            return interpretarResposta(respostaIA);

        } catch (Exception e) {
            return "Erro ao conectar com o modelo: " + e.getMessage() +
                    "\nVerifique se o Ollama esta rodando.";
        }
    }

    private String interpretarResposta(String resposta) {
        if (resposta.startsWith("REGISTRAR_GASTO|")) {
            String[] partes = resposta.split("\\|");
            if (partes.length == 3) {
                try {
                    String categoria = partes[1].trim();
                    double valor = Double.parseDouble(partes[2].trim().replace(",", "."));
                    dao.addExpense(categoria, valor);
                    return String.format("Gasto registrado! Categoria: %s | Valor: R$ %.2f", categoria, valor);
                } catch (NumberFormatException e) {
                    return "Nao consegui interpretar o valor. Tente: 'gastei 50 reais em alimentacao'.";
                }
            }
        }

        if (resposta.equals("LISTAR_GASTOS")) {
            List<Expense> gastos = dao.listExpenses();
            if (gastos.isEmpty()) {
                return "Nenhum gasto registrado ainda.";
            }
            StringBuilder sb = new StringBuilder("Seus gastos:\n");
            for (Expense e : gastos) {
                sb.append("  ").append(e.toString()).append("\n");
            }
            return sb.toString().trim();
        }

        if (resposta.equals("TOTAL_GASTOS")) {
            double total = dao.getTotalExpenses();
            return String.format("Total gasto: R$ %.2f", total);
        }

        if (resposta.startsWith("DELETAR_GASTO|")) {
            String[] partes = resposta.split("\\|");
            if (partes.length == 2) {
                try {
                    int id = Integer.parseInt(partes[1].trim());
                    dao.deleteExpense(id);
                    return "Gasto removido com sucesso!";
                } catch (NumberFormatException e) {
                    return "ID invalido para remocao.";
                }
            }
        }

        return resposta;
    }
}