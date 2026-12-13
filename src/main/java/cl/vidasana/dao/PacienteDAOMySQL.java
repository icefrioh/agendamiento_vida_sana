package cl.vidasana.dao;

import cl.vidasana.conexion.ConexionBD;
import cl.vidasana.model.Paciente;
import cl.vidasana.model.Prevision;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Implementación MySQL de PacienteDAO: aquí está todo el SQL de la tabla paciente.
public class PacienteDAOMySQL implements PacienteDAO {

    // Las sentencias SQL. Los ? se llenan después con PreparedStatement (nunca se concatenan valores).
    private static final String SQL_SELECT =
            "SELECT id, rut, nombre, fecha_nacimiento, id_prevision, telefono FROM paciente";

    private static final String SQL_INSERT =
            "INSERT INTO paciente (rut, nombre, fecha_nacimiento, id_prevision, telefono)" +
            " VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE paciente SET rut = ?, nombre = ?, fecha_nacimiento = ?, " +
            "id_prevision = ?, telefono = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM paciente WHERE id = ?";

    // En el UPDATE el id va en el último ?, después de todas las columnas.
    private static final int INDICE_ID_UPDATE = 6;

    // Trae todos los registros. Cada fila del ResultSet se convierte en un objeto con mapear.
    @Override
    public List<Paciente> obtenerTodos() throws PersistenciaException {
        List<Paciente> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_SELECT + " ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs, ""));
            }
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar los registros: " + e.getMessage(), e);
        }
    }

    // Guarda un registro nuevo. El id lo genera la base de datos (AUTO_INCREMENT) y se recupera al final.
    @Override
    public void insertar(Paciente paciente) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            cargarParametros(ps, paciente);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    paciente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar el registro: " + e.getMessage(), e);
        }
    }

    // Modifica el registro con el mismo id. Si no cambió ninguna fila, ese id ya no existe.
    @Override
    public void actualizar(Paciente paciente) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {
            cargarParametros(ps, paciente);
            ps.setInt(INDICE_ID_UPDATE, paciente.getId());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró el registro a modificar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible modificar el registro: " + e.getMessage(), e);
        }
    }

    // Elimina el registro con ese id y confirma que se borró exactamente una fila.
    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró el registro a eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el registro: " + e.getMessage(), e);
        }
    }

    // Busca un registro por rut. Devuelve null si no existe.
    @Override
    public Paciente buscarPorRut(String valor) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_SELECT + " WHERE rut = ?")) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs, "") : null;
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible buscar el registro: " + e.getMessage(), e);
        }
    }

    // Revisa si existe al menos un registro en atencion que apunte a este id (clave foránea id_paciente).
    @Override
    public boolean tieneAtenciones(int id) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM atencion WHERE id_paciente = ? LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible revisar los registros relacionados: " + e.getMessage(), e);
        }
    }

    // Llena los ? del INSERT y del UPDATE en el orden de las columnas.
    private void cargarParametros(PreparedStatement ps, Paciente paciente) throws SQLException {
        ps.setString(1, paciente.getRut());
        ps.setString(2, paciente.getNombre());
        ps.setObject(3, paciente.getFechaNacimiento());
        ps.setInt(4, paciente.getPrevision().getId());
        ps.setString(5, paciente.getTelefono());
    }

    // Convierte la fila actual del ResultSet en un Paciente. Es static para que otros DAO la reutilicen
    // en sus JOIN: p es el prefijo de las columnas ("" aquí, por ejemplo "p_" desde otro DAO).
    static Paciente mapear(ResultSet rs, String p) throws SQLException {
        Paciente paciente = new Paciente(
                rs.getString(p + "rut"),
                rs.getString(p + "nombre"),
                rs.getObject(p + "fecha_nacimiento", LocalDate.class),
                Prevision.desdeId(rs.getInt(p + "id_prevision")),
                rs.getString(p + "telefono"));
        paciente.setId(rs.getInt(p + "id"));
        return paciente;
    }
}
