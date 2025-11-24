package src.eventos.controllers;

import java.sql.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DBHelper {
    private final String dbUrl;
    private Connection conn;

    public DBHelper(String dbFilePath) {
        // Nessa parte eu garanto que existe uma pasta chamada "data".
        // Caso ela não exista, eu crio. Isso evita erros ao salvar o arquivo do banco.
        try {
            Path dbDir = Paths.get("data");
            if (!Files.exists(dbDir)) Files.createDirectories(dbDir);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Aqui eu preparo a URL do banco de dados SQLite
        // Usando o caminho que foi passado ao construtor.
        this.dbUrl = "jdbc:sqlite:" + dbFilePath;
    }

    public void initialize() {
        // Nessa função eu inicializo o banco de dados.
        // Primeiro eu confirmo que o driver do SQLite está carregado.
        // Depois eu abro a conexão e finalmente chamo a função
        // que cria as tabelas caso ainda não existam.
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(dbUrl);
            createTablesIfNeeded();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao abrir DB: " + e.getMessage());
        }
    }

    private void createTablesIfNeeded() throws SQLException {
        // Nesta função eu crio todas as tabelas do sistema,
        // caso ainda não existam. Isso garante que o banco
        // está pronto para uso mesmo na primeira execução.

        // Tabela de usuários: guarda nome, email, telefone.
        String usersSql =
            "CREATE TABLE IF NOT EXISTS users (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "email TEXT UNIQUE NOT NULL, " +
            "phone TEXT" +
            ");";

        // Tabela de eventos: cada evento tem nome, endereço,
        // categoria, horário de início e duração.
        String eventsSql =
            "CREATE TABLE IF NOT EXISTS events (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "address TEXT NOT NULL, " +
            "category TEXT NOT NULL, " +
            "start TEXT NOT NULL, " +
            "duration_minutes INTEGER NOT NULL, " +
            "description TEXT, " +
            "creator_email TEXT" +
            ");";

        // Tabela de participações:
        // Relaciona usuários com eventos.
        // Também impede que o mesmo usuário confirme 2 vezes o mesmo evento.
        String participationSql =
            "CREATE TABLE IF NOT EXISTS participations (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "user_id INTEGER NOT NULL, " +
            "event_id INTEGER NOT NULL, " +
            "confirmed_at TEXT NOT NULL, " +
            "UNIQUE(user_id, event_id), " +
            "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE, " +
            "FOREIGN KEY(event_id) REFERENCES events(id) ON DELETE CASCADE" +
            ");";

        // Aqui eu executo realmente os comandos SQL acima.
        try (Statement st = conn.createStatement()) {
            st.execute(usersSql);
            st.execute(eventsSql);
            st.execute(participationSql);
        }
    }

    public Connection getConnection() {
        // Esta função apenas retorna a conexão aberta com o banco,
        // para que outras classes possam executar consultas SQL.
        return conn;
    }

    public void close() {
        // Nesta função eu fecho a conexão com o banco de forma segura.
        // É importante fechar a conexão para evitar travamento do arquivo.
        try { 
            if (conn != null && !conn.isClosed()) 
                conn.close(); 
        }
        catch (SQLException e) { 
            e.printStackTrace(); 
        }
    }
}
