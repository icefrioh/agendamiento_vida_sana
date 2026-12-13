package cl.vidasana.dao;

import cl.vidasana.conexion.ConexionBD;
import cl.vidasana.model.Medico;
import cl.vidasana.model.PublicoMedico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Implementación MySQL de MedicoDAO: aquí está todo el SQL de la tabla medico.
public class MedicoDAOMySQL implements MedicoDAO {

    // Las sentencias SQL. Los ? se llenan después con PreparedStatement (nunca se concatenan valores).
    private static final String SQL_SELECT =
            "SELECT id, nombre, especialidad, id_publico FROM medico";

    // Trae todos los registros. Cada fila del ResultSet se convierte en un objeto con mapear.
    @Override
    public List<Medico> obtenerTodos() throws PersistenciaException {
        List<Medico> lista = new ArrayList<>();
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

    // Convierte la fila actual del ResultSet en un Medico. Es static para que otros DAO la reutilicen
    // en sus JOIN: p es el prefijo de las columnas ("" aquí, por ejemplo "p_" desde otro DAO).
    static Medico mapear(ResultSet rs, String p) throws SQLException {
        Medico medico = new Medico(
                rs.getString(p + "nombre"),
                rs.getString(p + "especialidad"),
                PublicoMedico.desdeId(rs.getInt(p + "id_publico")));
        medico.setId(rs.getInt(p + "id"));
        return medico;
    }
}
