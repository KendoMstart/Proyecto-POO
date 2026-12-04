package ProyectoPOO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:registro_adaptativo.db";

    // Obtener una conexión con la base de datos SQLite
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Crear la tabla donde se guardarán las decisiones adaptativas
    public static void crearTabla() {

        String sql = """
            CREATE TABLE IF NOT EXISTS decisiones_adaptativas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fecha TEXT NOT NULL,
                rendimiento TEXT NOT NULL,
                estrategia TEXT NOT NULL,
                motivo TEXT NOT NULL
            )
            """;

        try (Connection conexion = conectar();
            Statement statement = conexion.createStatement()) {

            statement.executeUpdate(sql);

            System.out.println("Tabla de decisiones adaptativas preparada");

        } catch (SQLException e) {
            System.err.println("Error al crear la tabla: " + e.getMessage());
        }
    }

    // Guardar una decisión adaptativa en SQLite mediante JDBC
    public static void guardarDecision(
            String rendimiento,
            String estrategia,
            String motivo) {

        String sql = """
            INSERT INTO decisiones_adaptativas
            (fecha, rendimiento, estrategia, motivo)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conexion = conectar();
            PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, LocalDateTime.now().toString());
            sentencia.setString(2, rendimiento);
            sentencia.setString(3, estrategia);
            sentencia.setString(4, motivo);

            sentencia.executeUpdate();

            System.out.println("Decisión adaptativa guardada en SQLite");

        } catch (SQLException e) {
            System.err.println("Error al guardar decisión: " + e.getMessage());
        }
    }

   // Consultar las decisiones guardadas en SQLite
    public static void main(String[] args) {

        crearTabla();

        String sql = "SELECT * FROM decisiones_adaptativas ORDER BY id";

        try (Connection conexion = conectar();
            Statement sentencia = conexion.createStatement();
            ResultSet resultados = sentencia.executeQuery(sql)) {

            while (resultados.next()) {

                System.out.println(
                    "ID: " + resultados.getInt("id")
                    + " | Fecha: " + resultados.getString("fecha")
                    + " | Rendimiento: " + resultados.getString("rendimiento")
                    + " | Estrategia: " + resultados.getString("estrategia")
                    + " | Motivo: " + resultados.getString("motivo")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error al consultar decisiones: " + e.getMessage());
        }
    }

}