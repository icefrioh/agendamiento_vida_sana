package cl.vidasana.dao;

import cl.vidasana.model.Paciente;

import java.util.List;

public interface PacienteDAO {

    List<Paciente> obtenerTodos() throws PersistenciaException;

    Paciente buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Paciente paciente) throws PersistenciaException;

    void actualizar(Paciente paciente) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    boolean tieneAtenciones(int idPaciente) throws PersistenciaException;
}
