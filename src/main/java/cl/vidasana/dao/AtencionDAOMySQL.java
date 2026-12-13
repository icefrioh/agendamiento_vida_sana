package cl.vidasana.dao;

import cl.vidasana.conexion.ConexionBD;
import cl.vidasana.model.Atencion;
import cl.vidasana.model.AtencionAdulto;
import cl.vidasana.model.AtencionPediatrica;
import cl.vidasana.model.EstadoAtencion;
import cl.vidasana.model.Medico;
import cl.vidasana.model.Paciente;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Implementación MySQL de AtencionDAO: aquí está todo el SQL de la tabla atencion.
public class AtencionDAOMySQL implements AtencionDAO {

    // Valores de id_tipo (tabla catálogo del script) para saber qué subclase crear.
    private static final int TIPO_ATENCION_PEDIATRICA = 1;
    private static final int TIPO_ATENCION_ADULTO = 2;

    // Las sentencias SQL. Los ? se llenan después con PreparedStatement (nunca se concatenan valores).
    private static final String SQL_SELECT =
            "SELECT a.id, a.id_tipo, a.id_paciente, a.id_medico, a.fecha_hora, a.motivo, " +
            "a.id_estado, a.control_nino_sano, a.requiere_vacuna, a.requiere_examen, " +
            "a.es_urgencia, p.id AS p_id, p.rut AS p_rut, p.nombre AS p_nombre, " +
            "p.fecha_nacimiento AS p_fecha_nacimiento, p.id_prevision AS p_id_prevision, " +
            "p.telefono AS p_telefono, m.id AS m_id, m.nombre AS m_nombre, " +
            "m.especialidad AS m_especialidad, m.id_publico AS m_id_publico FROM atencion a" +
            " JOIN paciente p ON p.id = a.id_paciente JOIN medico m ON m.id = a.id_medico";

    private static final String SQL_INSERT =
            "INSERT INTO atencion (id_tipo, id_paciente, id_medico, fecha_hora, motivo, " +
            "id_estado, control_nino_sano, requiere_vacuna, requiere_examen, es_urgencia)" +
            " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE atencion SET id_tipo = ?, id_paciente = ?, id_medico = ?, " +
            "fecha_hora = ?, motivo = ?, id_estado = ?, control_nino_sano = ?, " +
            "requiere_vacuna = ?, requiere_examen = ?, es_urgencia = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM atencion WHERE id = ?";

    // En el UPDATE el id va en el último ?, después de todas las columnas.
    private static final int INDICE_ID_UPDATE = 11;

    // Trae todos los registros. Cada fila del ResultSet se convierte en un objeto con mapear.
    @Override
    public List<Atencion> obtenerTodas() throws PersistenciaException {
        List<Atencion> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_SELECT + " ORDER BY a.fecha_hora");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar los registros: " + e.getMessage(), e);
        }
    }

    // Guarda un registro nuevo. El id lo genera la base de datos (AUTO_INCREMENT) y se recupera al final.
    @Override
    public void insertar(Atencion atencion) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            cargarParametros(ps, atencion);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    atencion.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar el registro: " + e.getMessage(), e);
        }
    }

    // Modifica el registro con el mismo id. Si no cambió ninguna fila, ese id ya no existe.
    @Override
    public void actualizar(Atencion atencion) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {
            cargarParametros(ps, atencion);
            ps.setInt(INDICE_ID_UPDATE, atencion.getId());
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

    // Cambia solo la columna id_estado del registro con ese id.
    @Override
    public void cambiarEstado(int id, EstadoAtencion valor) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE atencion SET id_estado = ? WHERE id = ?")) {
            ps.setInt(1, valor.getId());
            ps.setInt(2, id);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró el registro a modificar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible modificar el registro: " + e.getMessage(), e);
        }
    }

    // Llena los ? del INSERT y del UPDATE en el orden de las columnas.
    private void cargarParametros(PreparedStatement ps, Atencion atencion) throws SQLException {
        if (atencion instanceof AtencionPediatrica atencionPediatrica) {
            ps.setInt(1, TIPO_ATENCION_PEDIATRICA);
            ps.setBoolean(7, atencionPediatrica.isControlNinoSano());
            ps.setBoolean(8, atencionPediatrica.isRequiereVacuna());
            ps.setNull(9, Types.BOOLEAN);
            ps.setNull(10, Types.BOOLEAN);
        } else if (atencion instanceof AtencionAdulto atencionAdulto) {
            ps.setInt(1, TIPO_ATENCION_ADULTO);
            ps.setNull(7, Types.BOOLEAN);
            ps.setNull(8, Types.BOOLEAN);
            ps.setBoolean(9, atencionAdulto.isRequiereExamen());
            ps.setBoolean(10, atencionAdulto.isUrgencia());
        } else {
            throw new SQLException("Tipo no soportado: " + atencion.getClass().getSimpleName());
        }
        ps.setInt(2, atencion.getPaciente().getId());
        ps.setInt(3, atencion.getMedico().getId());
        ps.setObject(4, atencion.getFechaHora());
        ps.setString(5, atencion.getMotivo());
        ps.setInt(6, atencion.getEstado().getId());
    }

    // Convierte la fila actual del ResultSet en un Atencion, creando la subclase que indica id_tipo.
    // Los objetos relacionados se arman con el mapear de su propio DAO, usando el alias del JOIN.
    private Atencion mapear(ResultSet rs) throws SQLException, PersistenciaException {
        Paciente paciente = PacienteDAOMySQL.mapear(rs, "p_");
        Medico medico = MedicoDAOMySQL.mapear(rs, "m_");
        int tipo = rs.getInt("id_tipo");
        Atencion atencion;
        if (tipo == TIPO_ATENCION_PEDIATRICA) {
            atencion = new AtencionPediatrica(
                    paciente,
                    medico,
                    rs.getObject("fecha_hora", LocalDateTime.class),
                    rs.getString("motivo"),
                    rs.getBoolean("control_nino_sano"),
                    rs.getBoolean("requiere_vacuna"));
        } else if (tipo == TIPO_ATENCION_ADULTO) {
            atencion = new AtencionAdulto(
                    paciente,
                    medico,
                    rs.getObject("fecha_hora", LocalDateTime.class),
                    rs.getString("motivo"),
                    rs.getBoolean("requiere_examen"),
                    rs.getBoolean("es_urgencia"));
        } else {
            throw new PersistenciaException("Tipo desconocido en id_tipo: " + tipo);
        }
        atencion.setEstado(EstadoAtencion.desdeId(rs.getInt("id_estado")));
        atencion.setId(rs.getInt("id"));
        return atencion;
    }
}
