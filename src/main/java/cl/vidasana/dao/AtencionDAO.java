package cl.vidasana.dao;

import cl.vidasana.model.Atencion;
import cl.vidasana.model.EstadoAtencion;

import java.util.List;

public interface AtencionDAO {

    List<Atencion> obtenerTodas() throws PersistenciaException;

    void insertar(Atencion atencion) throws PersistenciaException;

    void actualizar(Atencion atencion) throws PersistenciaException;

    void cambiarEstado(int id, EstadoAtencion estado) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
