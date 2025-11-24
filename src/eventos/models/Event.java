package src.eventos.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Event {

    private int id;
    private String name;
    private String address;
    private Category category;
    private LocalDateTime start;
    private int durationMinutes; // duração em minutos
    private String description;
    private String creatorEmail;

    public static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Construtor padrão
    public Event() {}

    // Construtor completo
    public Event(int id, String name, String address, Category category, LocalDateTime start,
                 int durationMinutes, String description, String creatorEmail) {

        this.id = id;
        this.name = name;
        this.address = address;
        this.category = category;
        this.start = start;
        this.durationMinutes = durationMinutes;
        this.description = description;
        this.creatorEmail = creatorEmail;
    }

    // Construtor para novos eventos (sem ID manual)
    public Event(String name, String address, Category category, LocalDateTime start,
                 int durationMinutes, String description, String creatorEmail) {

        this(0, name, address, category, start, durationMinutes, description, creatorEmail);
    }

    // Getters e setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public String getAddress() { return address; }
    public Category getCategory() { return category; }
    public LocalDateTime getStart() { return start; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getDescription() { return description; }
    public String getCreatorEmail() { return creatorEmail; }

    // Obtém horário de término do evento
    public LocalDateTime getEnd() {
        return start.plusMinutes(durationMinutes);
    }

    // Verifica se está ocorrendo agora
    public boolean isHappeningNow() {
        LocalDateTime now = LocalDateTime.now();
        return (now.isEqual(start) || now.isAfter(start)) && now.isBefore(getEnd());
    }

    // Verifica se o evento já acabou
    public boolean hasAlreadyOccurred() {
        return LocalDateTime.now().isAfter(getEnd());
    }

    // Data formatada para exibição
    public String formattedStart() {
        return start.format(FORMATTER);
    }

    @Override
    public String toString() {
        return String.format(
            "Event{id=%d, name='%s', category=%s, start=%s, duration=%dmin, address='%s'}",
            id, name, category, formattedStart(), durationMinutes, address
        );
    }
}
