package org.example.vintagerecords.dao;

import org.example.vintagerecords.database.DatabaseConnection;
import org.example.vintagerecords.model.Estado;
import org.example.vintagerecords.model.Juego;
import org.example.vintagerecords.model.Media;
import org.example.vintagerecords.model.Pelicula;
import org.example.vintagerecords.model.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MediaDao implements MetodosDao {

    @Override
    public List<Media> listarTodos() throws PersistenciaException {
        DatabaseConnection.probarConexion();
        List<Media> lista = new ArrayList<>();
        String sql = "SELECT m.*, e.nombre, e.apellido, e.run, e.dv, e.correo "
                + "FROM media m INNER JOIN encargado e ON m.id_encargado = e.id_encargado "
                + "ORDER BY m.id";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("RS creado");
            while (rs.next()) {
                lista.add(crearMedia(rs));
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron cargar los ítems desde la base de datos"+e.getMessage());
            throw new PersistenciaException("No se pudieron cargar los ítems desde la base de datos", e);
        } catch (ValidacionException e) {
            System.out.println("Hay datos inválidos en la base de datos: " + e.getMessage());
            throw new PersistenciaException("Hay datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void insertar(Media media) throws PersistenciaException {
        String sql = "INSERT INTO media (titulo, anio, caja_original, precio_costo, estado, id_tipo, "
                + "director, duracion, plataforma, multijugador, id_encargado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            asignarDatos(ps, media);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    media.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el ítem", e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("No se pudo asignar el identificador: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Media media) throws PersistenciaException {
        String sql = "UPDATE media SET titulo = ?, anio = ?, caja_original = ?, precio_costo = ?, estado = ?, "
                + "id_tipo = ?, director = ?, duracion = ?, plataforma = ?, multijugador = ?, id_encargado = ? "
                + "WHERE id = ?";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            asignarDatos(ps, media);
            ps.setInt(12, media.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un ítem con el ID " + media.getId());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el ítem", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM media WHERE id = ?";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un ítem con el ID " + id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el ítem", e);
        }
    }

    private void asignarDatos(PreparedStatement ps, Media media) throws SQLException, PersistenciaException {
        if (media.getEncargado() == null) {
            throw new PersistenciaException("El ítem no tiene un encargado de restauración asignado");
        }
        ps.setString(1, media.getTitulo());
        ps.setInt(2, media.getAnio());
        ps.setBoolean(3, media.isCajaOriginal());
        ps.setInt(4, media.getPrecioCosto());
        ps.setString(5, media.getEstado());
        ps.setInt(6, media.getIdTipo());

        if (media instanceof Pelicula) {
            Pelicula pelicula = (Pelicula) media;
            ps.setString(7, pelicula.getDirector());
            ps.setInt(8, pelicula.getDuracion());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.BOOLEAN);
        } else {
            Juego juego = (Juego) media;
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setString(9, juego.getPlataforma());
            ps.setBoolean(10, juego.isMultijugador());
        }
        ps.setInt(11, media.getEncargado().getIdEncargado());
    }

    // Regla R2: cuántos ítems sin vender tiene un encargado.
    // idExcluido es el ítem que se está editando, para no contarlo (0 si es nuevo).
    @Override
    public int contarActivosPorEncargado(int idEncargado, int idExcluido) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM media WHERE id_encargado = ? AND estado <> ? AND id <> ?";

        try (Connection con = DatabaseConnection.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEncargado);
            ps.setString(2, Estado.VENDIDO.toString());
            ps.setInt(3, idExcluido);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo revisar la carga del encargado", e);
        }
    }

    private Media crearMedia(ResultSet rs) throws SQLException, ValidacionException {
        int id = rs.getInt("id");
        String titulo = rs.getString("titulo");
        int anio = rs.getInt("anio");
        boolean cajaOriginal = rs.getBoolean("caja_original");
        int precioCosto = rs.getInt("precio_costo");
        Estado estado = Estado.fromString(rs.getString("estado"));
        //cambiado devalueOf(rs.getString("estado"));

        Media media;
        if (rs.getInt("id_tipo") == Media.ID_TIPO_PELICULA) {
            media = new Pelicula(id, titulo, anio, cajaOriginal, precioCosto, estado,
                    rs.getString("director"), rs.getInt("duracion"));
        } else {
            media = new Juego(id, titulo, anio, cajaOriginal, precioCosto, estado,
                    rs.getString("plataforma"), rs.getBoolean("multijugador"));
        }
        // Gracias al JOIN, los datos del encargado vienen en la misma fila
        media.setEncargado(EncargadoDao.crearEncargado(rs));
        return media;
    }
}