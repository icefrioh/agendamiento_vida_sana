package cl.vidasana.dao;

public final class FabricaDAO {

    private FabricaDAO() {
    }

    public static PacienteDAO pacienteDAO() {
        return new PacienteDAOMySQL();
    }

    public static MedicoDAO medicoDAO() {
        return new MedicoDAOMySQL();
    }

    public static AtencionDAO atencionDAO() {
        return new AtencionDAOMySQL();
    }
}
