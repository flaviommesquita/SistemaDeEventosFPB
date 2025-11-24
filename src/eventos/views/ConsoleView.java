package src.eventos.views;

import src.eventos.controllers.EventController;
import src.eventos.controllers.UserController;
import src.eventos.models.Category;
import src.eventos.models.Event;
import src.eventos.models.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleView {

    // Nessa variável guardamos o controller responsável pelos usuários.
    private final UserController userController;

    // Nessa variável guardamos o controller responsável pelos eventos.
    private final EventController eventController;

    // Nessa variável guardamos o scanner para ler entradas do console.
    private final Scanner scanner = new Scanner(System.in);

    // Nessa variável armazenamos o usuário que está logado no momento.
    private User currentUser = null;

    // Nessa função serve para inicializar a classe ConsoleView recebendo os controllers.
    public ConsoleView(UserController userController, EventController eventController) {
        this.userController = userController;
        this.eventController = eventController;
    }

    // Nessa função serve para iniciar o menu principal e controlar o fluxo da aplicação.
    public void start() {
        System.out.println("=== Bem-vindo ao Sistema de Eventos (Console) ===");
        boolean running = true;

        while (running) {
            if (currentUser == null) showGuestMenu();
            else showUserMenu();

            System.out.print("Escolha uma opção: ");
            String opt = scanner.nextLine().trim();

            switch (opt) {
                case "0": running = false; break;
                case "1": if (currentUser == null) registerUser(); else listAllEvents(); break;
                case "2": if (currentUser == null) login(); else createEvent(); break;
                case "3": if (currentUser == null) listAllEvents(); else viewMyEvents(); break;
                case "4": if (currentUser != null) joinEvent(); else System.out.println("Opção inválida."); break;
                case "5": if (currentUser != null) cancelParticipation(); else System.out.println("Opção inválida."); break;
                case "6": if (currentUser != null) showHappeningNow(); else System.out.println("Opção inválida."); break;
                case "7": if (currentUser != null) showAlreadyOccurred(); else System.out.println("Opção inválida."); break;
                case "8": if (currentUser != null) logout(); else System.out.println("Opção inválida."); break;
                default: System.out.println("Opção inválida."); break;
            }
        }
    }

    // Nessa função serve para mostrar no console o menu de opções do visitante.
    private void showGuestMenu() {
        System.out.println("\n--- Menu (Visitante) ---");
        System.out.println("1) Cadastrar usuário");
        System.out.println("2) Login");
        System.out.println("3) Listar eventos");
        System.out.println("0) Sair");
    }

    // Nessa função serve para mostrar o menu de opções quando um usuário está logado.
    private void showUserMenu() {
        System.out.println("\n--- Menu (Logado: " + currentUser.getName() + ") ---");
        System.out.println("1) Listar eventos (ordenados por horário)");
        System.out.println("2) Criar evento");
        System.out.println("3) Meus eventos (confirmados)");
        System.out.println("4) Confirmar presença em um evento");
        System.out.println("5) Cancelar participação");
        System.out.println("6) Eventos ocorrendo agora");
        System.out.println("7) Eventos já ocorridos");
        System.out.println("8) Logout");
        System.out.println("0) Sair");
    }

    // Nessa função serve para registrar um novo usuário no sistema.
    private void registerUser() {
        System.out.println("\n--- Cadastro de Usuário ---");
        System.out.print("Nome: "); 
        String name = scanner.nextLine().trim();

        System.out.print("Email: "); 
        String email = scanner.nextLine().trim();

        System.out.print("Telefone: "); 
        String phone = scanner.nextLine().trim();

        User existing = userController.findByEmail(email);
        if (existing != null) {
            System.out.println("Email já cadastrado. Faça login.");
            return;
        }

        User u = userController.createUser(name, email, phone);
        if (u != null) System.out.println("Usuário criado com sucesso. Faça login para continuar.");
        else System.out.println("Erro ao criar usuário.");
    }

    // Nessa função serve para realizar o login do usuário pelo email.
    private void login() {
        System.out.println("\n--- Login ---");
        System.out.print("Email: ");

        String email = scanner.nextLine().trim();
        User u = userController.findByEmail(email);

        if (u == null) {
            System.out.println("Usuário não encontrado. Cadastre-se primeiro.");
        } else {
            currentUser = u;
            System.out.println("Bem-vindo, " + u.getName() + "!");
        }
    }

    // Nessa função serve para criar um novo evento preenchendo todas as informações.
    private void createEvent() {
        System.out.println("\n--- Criar Evento ---");

        System.out.print("Nome: "); 
        String name = scanner.nextLine().trim();

        System.out.print("Endereço: "); 
        String address = scanner.nextLine().trim();

        System.out.println("Categorias disponíveis: " + Category.listAll());

        System.out.print("Categoria: "); 
        String catStr = scanner.nextLine().trim();

        Category category = Category.fromString(catStr);

        System.out.print("Horário de início (dd/MM/yyyy HH:mm): ");
        String startStr = scanner.nextLine().trim();

        LocalDateTime start;
        try {
            start = LocalDateTime.parse(startStr, Event.FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Formato de data inválido.");
            return;
        }

        System.out.print("Duração (minutos): ");
        int dur;

        try {
            dur = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Duração inválida.");
            return;
        }

        System.out.print("Descrição: "); 
        String desc = scanner.nextLine().trim();

        Event ev = new Event(name, address, category, start, dur, desc, currentUser.getEmail());
        Event created = eventController.createEvent(ev);

        if (created != null) System.out.println("Evento criado: " + created);
        else System.out.println("Erro ao criar evento.");
    }

    // Nessa função serve para listar todos os eventos cadastrados no sistema.
    private void listAllEvents() {
        System.out.println("\n--- Eventos (ordenados) ---");

        List<Event> events = eventController.allEvents();

        if (events.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }

        for (Event e : events) {
            String status = 
                e.isHappeningNow() ? "[OCORRENDO AGORA]" :
                e.hasAlreadyOccurred() ? "[JÁ OCORREU]" : "[AGENDADO]";

            System.out.printf("ID:%d %s %s - %s (%s) - %s\n",
                e.getId(), status, e.getName(), e.getCategory(), e.formattedStart(), e.getAddress()
            );
        }
    }

    // Nessa função serve para mostrar no console apenas os eventos que o usuário confirmou presença.
    private void viewMyEvents() {
        if (currentUser == null) { 
            System.out.println("Faça login primeiro."); 
            return; 
        }

        System.out.println("\n--- Seus eventos confirmados ---");
        List<Event> mine = eventController.eventsOfUser(currentUser.getId());

        if (mine.isEmpty()) {
            System.out.println("Você não confirmou presença em nenhum evento.");
            return;
        }

        for (Event e : mine) {
            String status =
                e.isHappeningNow() ? "[OCORRENDO]" :
                e.hasAlreadyOccurred() ? "[JÁ OCORREU]" : "[AGENDADO]";

            System.out.printf("ID:%d %s - %s (%s) - %s\n",
                e.getId(), status, e.getName(), e.getCategory(), e.formattedStart()
            );
        }
    }

    // Nessa função serve para confirmar presença em um evento.
    private void joinEvent() {
        if (currentUser == null) { 
            System.out.println("Faça login primeiro."); 
            return; 
        }

        listAllEvents();
        System.out.print("Digite o ID do evento para confirmar presença: ");

        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Event e = eventController.findById(id);

            if (e == null) {
                System.out.println("Evento não encontrado.");
                return;
            }

            boolean ok = eventController.joinEvent(currentUser.getId(), id);

            if (ok) System.out.println("Presença confirmada no evento: " + e.getName());
            else System.out.println("Você já está inscrito ou ocorreu um erro.");

        } catch (NumberFormatException ex) {
            System.out.println("ID inválido.");
        }
    }

    // Nessa função serve para cancelar uma participação previamente confirmada.
    private void cancelParticipation() {
        if (currentUser == null) { 
            System.out.println("Faça login primeiro."); 
            return; 
        }

        viewMyEvents();
        System.out.print("Digite o ID do evento para cancelar presença: ");

        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            boolean ok = eventController.cancelParticipation(currentUser.getId(), id);

            if (ok) System.out.println("Cancelamento realizado.");
            else System.out.println("Você não estava inscrito nesse evento ou ID inválido.");

        } catch (NumberFormatException ex) {
            System.out.println("ID inválido.");
        }
    }

    // Nessa função serve para listar apenas os eventos que estão ocorrendo exatamente agora.
    private void showHappeningNow() {
        System.out.println("\n--- Eventos ocorrendo agora ---");

        List<Event> now = eventController.happeningNow();

        if (now.isEmpty()) {
            System.out.println("Nenhum evento ocorrendo no momento.");
            return;
        }

        for (Event e : now) {
            System.out.printf("ID:%d %s - %s (%s) - até %s\n",
                e.getId(), e.getName(), e.getCategory(), e.formattedStart(),
                e.getEnd().format(Event.FORMATTER)
            );
        }
    }

    // Nessa função serve para mostrar no console os eventos que já terminaram.
    private void showAlreadyOccurred() {
        System.out.println("\n--- Eventos já ocorridos ---");

        List<Event> occurred = eventController.alreadyOccurred();

        if (occurred.isEmpty()) {
            System.out.println("Nenhum evento já ocorreu.");
            return;
        }

        for (Event e : occurred) {
            System.out.printf("ID:%d %s - %s (%s) - terminou em %s\n",
                e.getId(), e.getName(), e.getCategory(),
                e.getDescription(), e.getEnd().format(Event.FORMATTER)
            );
        }
    }

    // Nessa função serve para deslogar o usuário atual.
    private void logout() {
        System.out.println("Você saiu da conta: " + currentUser.getName());
        currentUser = null;
    }
}
