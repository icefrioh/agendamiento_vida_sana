package cl.vidasana.dao;

import cl.vidasana.model.Medico;

import java.util.List;

public interface MedicoDAO {

    List<Medico> obtenerTodos() throws PersistenciaException;
}
