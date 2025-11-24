package src.eventos.models;

public class User {

    private int id;
    private String name;
    private String email;
    private String phone;

    // Construtor padrão
    public User() {}

    // Construtor completo
    public User(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Construtor para novos usuários (ID será gerado depois)
    public User(String name, String email, String phone) {
        this(0, name, email, phone);
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return String.format(
            "User{id=%d, name='%s', email='%s', phone='%s'}",
            id, name, email, phone
        );
    }
}
