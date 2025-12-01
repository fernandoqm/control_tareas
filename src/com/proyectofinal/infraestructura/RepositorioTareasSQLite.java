package com.proyectofinal.infraestructura;

import com.proyectofinal.dominio.Tarea;
import com.proyectofinal.repositorio.RepositorioTareas;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioTareasSQLite implements RepositorioTareas {
    private static final String URL = "jdbc:sqlite:tareas.db";

    public RepositorioTareasSQLite() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Error cargando driver SQLite: " + e.getMessage());
        }
        crearTablaSiNoExiste();
    }

    private void crearTablaSiNoExiste() {
        String drop = "DROP TABLE IF EXISTS tareas";
        String sql = "CREATE TABLE IF NOT EXISTS tareas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "titulo TEXT NOT NULL," +
                "descripcion TEXT," +
                "estado TEXT DEFAULT 'PENDIENTE')";
        try (Connection conn = DriverManager.getConnection(URL);
                Statement stmt = conn.createStatement()) {
            try {
                // Verifica si existe la columna antigua 'completada'
                ResultSet rs = stmt.executeQuery("SELECT completada FROM tareas LIMIT 1");
                // Si existe, elimina la tabla para recrearla con el nuevo esquema
                stmt.executeUpdate(drop);
            } catch (SQLException e) {
                // La columna 'completada' no existe, la tabla ya tiene el esquema correcto o no
                // existe
            }
            // Crea la tabla con el esquema correcto
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al inicializar BD: " + e.getMessage());
        }
    }

    @Override
    public void guardar(Tarea tarea) {
        String sql = "INSERT INTO tareas(titulo, descripcion, estado) VALUES(?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tarea.getTitulo());
            pstmt.setString(2, tarea.getDescripcion());
            pstmt.setString(3, tarea.getEstado());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar tarea: " + e.getMessage());
        }
    }

    @Override
    public List<Tarea> listar() {
        List<Tarea> tareas = new ArrayList<>();
        String sql = "SELECT id, titulo, descripcion, estado FROM tareas";
        try (Connection conn = DriverManager.getConnection(URL);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tareas.add(new Tarea(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("descripcion"),
                        rs.getString("estado")));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar tareas: " + e.getMessage());
        }
        return tareas;
    }

    @Override
    public Tarea buscar(int id) {
        String sql = "SELECT id, titulo, descripcion, estado FROM tareas WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Tarea(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("descripcion"),
                        rs.getString("estado"));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar tarea: " + e.getMessage());
        }
        return null;
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM tareas WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al eliminar tarea: " + e.getMessage());
        }
    }

    @Override
    public void actualizarEstado(int id, String estado) {
        String sql = "UPDATE tareas SET estado = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, estado);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar tarea: " + e.getMessage());
        }
    }
}
