# 💰 Assistente Financeiro IA (Ollama + Qwen2.5 + SQLite)

## 🎯 Objetivo
Assistente financeiro em linha de comando (CLI) construído em Java. O usuário conversa naturalmente com o modelo de IA (Qwen 2.5), que é capaz de invocar funções (Tool Calling) para registrar, listar e calcular gastos reais em um banco de dados SQLite.

## 🚀 Tecnologias
* **Java 17+**
* **Maven** (Gerenciamento de dependências)
* **SQLite** (Persistência de dados local)
* **Ollama (Qwen 2.5)** (LLM rodando localmente)
* **Ollama4j** (Integração Java-Ollama)

## 🏗️ Arquitetura e Divisão
O projeto foi estruturado em 3 pilares principais:
1. **Banco de Dados & CRUD:** Lógica de persistência e Modelos (`/database`, `/models`).
2. **Business Rules & Tools:** Funções expostas para a inteligência artificial (`/tools`).
3. **Chatbot & Integração:** Conexão com Ollama, Prompt de Sistema e Loop do Chat (`/chatbot`).

## ⚙️ Como Rodar

1. **Clone o repositório:**
   ```bash
   git clone [https://github.com/seu-usuario/assistente-financeiro.git](https://github.com/seu-usuario/assistente-financeiro.git)
   cd assistente-financeiro