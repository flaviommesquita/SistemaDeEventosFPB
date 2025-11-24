package src.eventos;



import src.eventos.controllers.DBHelper;
import src.eventos.controllers.EventController;
import src.eventos.controllers.UserController;
import src.eventos.views.ConsoleView;

public class Main {
    public static void main(String[] args) {
        // Caminho do DB dentro da pasta do projeto
        String dbPath = "data/events.db";

        DBHelper db = new DBHelper(dbPath);
        db.initialize(); // cria tabelas se necessário

        UserController userController = new UserController(db);
        EventController eventController = new EventController(db, userController);

        ConsoleView view = new ConsoleView(userController, eventController);
        view.start(); // loop principal do console

        db.close();
        System.out.println("Aplicação finalizada. Até logo!");
    }
}
