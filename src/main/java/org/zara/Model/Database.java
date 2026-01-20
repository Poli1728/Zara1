package org.zara.Model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String DB_FILE_PATH = "db/zara.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE_PATH;

    private static Database INSTANCE;
    private Connection connection;

    private Database() {
        try {
            initDatabase();
        } catch (SQLException e) {
            System.err.println("[Database] ERRORE inizializzazione DB");
            e.printStackTrace();
        }
    }


    private static synchronized Database getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new Database();
        }
        return INSTANCE;
    }


    public static Connection getConnection() {
        return getInstance().getOrCreateConnection();
    }


    private synchronized Connection getOrCreateConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(JDBC_URL);

                System.out.println("[Database] Connessione SQLite aperta: " + JDBC_URL);
            }
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



    private void initDatabase() throws SQLException {
        getOrCreateConnection();
    }


    public static void close() {
        if (INSTANCE != null && INSTANCE.connection != null) {
            try {
                INSTANCE.connection.close();
                System.out.println("[Database] Connessione chiusa.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}