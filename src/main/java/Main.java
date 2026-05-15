import chatbot.Chatbot;
import database.Database;

public class Main {
    public static void main(String[] args) {
        Database.initializeDatabase();
        Chatbot chatbot = new Chatbot();
        chatbot.iniciar();
    }
}
