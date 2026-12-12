package org.example.vintagerecords.dao;

import org.example.vintagerecords.database.DatabaseConnection;
import org.example.vintagerecords.model.Encargado;
import org.example.vintagerecords.model.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EncargadoDao implements MetodosEncargadoDao {

    @Override
    public List<Encargado> listarEncargados() throws PersistenciaException {
        List<Encargado> lista = new ArrayList<>();
        String sql = "SELECT * FROM encargado ORDER BY apellido, nombre";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearEncargado(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los encargados", e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un encargado con datos inválidos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Encargado encontrarEncargado(int idEncargado) throws PersistenciaException {
        String sql = "SELECT * FROM encargado WHERE id_encargado = ?";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEncargado);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearEncargado(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el encargado", e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un encargado con datos inválidos: " + e.getMessage(), e);
        }
    }

    // Busca por "Nombre Apellido", tal como lo muestra el ComboBox (getNombreCompleto()).
    @Override
    public Encargado encontrarEncargadoPorNombre(String nombreCompleto) throws PersistenciaException {
        String sql = "SELECT * FROM encargado WHERE CONCAT(nombre, ' ', apellido) = ?";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombreCompleto);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearEncargado(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el encargado", e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un encargado con datos inválidos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Encargado encargado) throws PersistenciaException {
        String sql = "INSERT INTO encargado (nombre, apellido, run, dv, correo) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, encargado.getNombre());
            ps.setString(2, encargado.getApellido());
            ps.setInt(3, encargado.getRun());
            ps.setString(4, encargado.getDv());
            ps.setString(5, encargado.getCorreo());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    encargado.setIdEncargado(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(mensajeDeDuplicado(e), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("No se pudo asignar el identificador: " + e.getMessage(), e);
        }
    }

    // Traduce el error de MySQL (1062 = valor duplicado) a un mensaje que entienda el usuario
    private static String mensajeDeDuplicado(SQLException e) {
        String detalle = e.getMessage() == null ? "" : e.getMessage();
        if (e.getErrorCode() == 1062) {
            if (detalle.contains("uk_encargado_run")) {
                return "Ya existe un encargado con ese RUN";
            }
            if (detalle.contains("uk_encargado_correo")) {
                return "Ya existe un encargado con ese correo";
            }
            if (detalle.contains("uk_encargado_nombre_apellido")) {
                return "Ya existe un encargado con ese nombre y apellido (agregue el segundo nombre para distinguirlos)";
            }
            return "Ya existe un encargado con esos datos";
        }
        return "No se pudo guardar el encargado";
    }

    // Convierte la fila actual del ResultSet en un objeto Encargado.
    // Sin "private" para que MediaDao también la use al leer el JOIN.
    static Encargado crearEncargado(ResultSet rs) throws SQLException, ValidacionException {
        return new Encargado(
                rs.getInt("id_encargado"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getInt("run"),
                rs.getString("dv"),
                rs.getString("correo"));
    }
}