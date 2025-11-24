package src.eventos.controllers;

import src.eventos.models.Category;
import src.eventos.models.Event;
import src.eventos.models.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventController {
    private final DBHelper db;
    private final UserController userController;

    public EventController(DBHelper db, UserController userController) {
        // Aqui eu recebo o DBHelper e o UserController.
        // O DBHelper me dá acesso ao banco de dados.
        // O UserController pode ser usado para interações envolvendo usuários.
        this.db = db;
        this.userController = userController;
    }

    public Event createEvent(Event event) {
        // Nessa função eu cadastro um novo evento no banco.
        // Eu preparo um INSERT com todos os campos do evento.
        String sql = "INSERT INTO events(name, address, category, start, duration_minutes, description, creator_email) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Aqui eu passo os valores do objeto "Event" para a query.
            ps.setString(1, event.getName());
            ps.setString(2, event.getAddress());
            ps.setString(3, event.getCategory().name());
            ps.setString(4, event.getStart().format(Event.FORMATTER));
            ps.setInt(5, event.getDurationMinutes());
            ps.setString(6, event.getDescription());
            ps.setString(7, event.getCreatorEmail());

            // Executo o INSERT.
            ps.executeUpdate();

            // Aqui eu recupero o ID gerado automaticamente pelo SQLite.
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    event.setId(id); // Atualizo o objeto
                    return event;   // Retorno o evento criado
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Event> allEvents() {
        // Nessa função eu pego todos os eventos cadastrados no banco.
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM events";

        try (Statement st = db.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            // Aqui eu percorro cada linha e transformo em um objeto Event.
            while (rs.next()) {
                list.add(mapRowToEvent(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Ordeno por data de início
        list.sort(Comparator.comparing(Event::getStart));
        return list;
    }

    private Event mapRowToEvent(ResultSet rs) throws SQLException {
        // Nessa função eu converto uma linha do banco em um objeto Event.
        // Isso evita repetição de código.
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String address = rs.getString("address");
        Category category = Category.fromString(rs.getString("category"));
        LocalDateTime start = LocalDateTime.parse(rs.getString("start"), Event.FORMATTER);
        int duration = rs.getInt("duration_minutes");
        String desc = rs.getString("description");
        String creatorEmail = rs.getString("creator_email");

        return new Event(id, name, address, category, start, duration, desc, creatorEmail);
    }

    public Event findById(int id) {
        // Nessa função eu procuro um evento específico pelo ID.
        String sql = "SELECT * FROM events WHERE id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                // Se encontrou o evento, eu converto e retorno.
                if (rs.next()) return mapRowToEvent(rs);
            }

        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
        return null;
    }

    // =============================================================
    // PARTICIPAÇÕES (usuário participa/cancela participação)
    // =============================================================

    public boolean joinEvent(int userId, int eventId) {
        // Nessa função eu adiciono a participação do usuário em um evento.
        // O "INSERT OR IGNORE" impede duplicados (usuário não entra 2x).
        String sql = "INSERT OR IGNORE INTO participations(user_id, event_id, confirmed_at) VALUES (?, ?, datetime('now'))";

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, eventId);

            int changed = ps.executeUpdate(); // se mudou algo, a inserção ocorreu
            return changed > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean cancelParticipation(int userId, int eventId) {
        // Nessa função eu removo a participação do usuário no evento.
        String sql = "DELETE FROM participations WHERE user_id = ? AND event_id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, eventId);

            int changed = ps.executeUpdate();
            return changed > 0; // só é true se algo realmente foi apagado

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Event> eventsOfUser(int userId) {
        // Nessa função eu retorno todos os eventos que o usuário está participando.
        List<Event> list = new ArrayList<>();

        String sql = "SELECT e.* FROM events e JOIN participations p ON e.id = p.event_id WHERE p.user_id = ?";

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToEvent(rs));
            }

        } catch (SQLException e) { 
            e.printStackTrace(); 
        }

        list.sort(Comparator.comparing(Event::getStart));
        return list;
    }

    // =============================================================
    // FILTROS: eventos futuros, acontecendo agora, e já passados
    // =============================================================

    public List<Event> upcomingEvents() {
        // Nessa função eu retorno apenas os eventos futuros.
        List<Event> all = allEvents();
        List<Event> upcoming = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Event e : all) {
            if (e.getStart().isAfter(now) && !e.hasAlreadyOccurred())
                upcoming.add(e);
        }

        return upcoming;
    }

    public List<Event> happeningNow() {
        // Aqui eu retorno eventos que estão acontecendo nesse momento.
        List<Event> all = allEvents();
        List<Event> happening = new ArrayList<>();

        for (Event e : all)
            if (e.isHappeningNow())
                happening.add(e);

        return happening;
    }

    public List<Event> alreadyOccurred() {
        // Aqui eu retorno os eventos que já terminaram.
        List<Event> all = allEvents();
        List<Event> occurred = new ArrayList<>();

        for (Event e : all)
            if (e.hasAlreadyOccurred())
                occurred.add(e);

        return occurred;
    }
}
