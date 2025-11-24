package src.eventos.controllers;

import src.eventos.models.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserController {
    private final DBHelper db;

    public UserController(DBHelper db) {
        // Aqui eu recebo o DBHelper, que é responsável pela conexão com o banco.
        // Guardo ele para usar em todas as operações com usuários.
        this.db = db;
    }

    public User createUser(String name, String email, String phone) {
        // Nessa função eu faço o cadastro de um novo usuário no banco.
        // Eu uso um INSERT e depois recupero o ID gerado automaticamente.
        String sql = "INSERT INTO users(name, email, phone) VALUES (?, ?, ?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Aqui eu passo os valores recebidos pelo método para a query.
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);

            // Executo o comando no banco.
            ps.executeUpdate();

            // Agora recupero o ID gerado pelo SQLite.
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);

                    // Aqui eu retorno um objeto User preenchido com os dados.
                    return new User(id, name, email, phone);
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao criar usuário: " + e.getMessage());
        }

        return null;
    }

    public User findByEmail(String email) {
        // Nessa função eu busco um usuário no banco através do email.
        // Esse método é útil para login ou validações.
        String sql = "SELECT id, name, email, phone FROM users WHERE email = ?";

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                // Se encontrar o usuário, eu retorno um objeto User.
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Se não encontrou, retorno null.
        return null;
    }

    public User findById(int id) {
        // Nessa função eu busco um usuário pelo ID.
        // Serve para pegar informações do usuário logado, por exemplo.
        String sql = "SELECT id, name, email, phone FROM users WHERE id = ?";

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<User> allUsers() {
        // Nessa função eu retorno todos os usuários cadastrados no sistema.
        // Pode ser útil para administradores ou depuração.
        List<User> list = new ArrayList<>();
        String sql = "SELECT id, name, email, phone FROM users";

        try (Statement st = db.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            // Aqui eu percorro todos os resultados e crio um objeto User para cada um.
            while (rs.next()) {
                list.add(new User(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
