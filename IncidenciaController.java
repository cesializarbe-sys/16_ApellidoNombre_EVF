package vallegrade.edu.pe.controller;

import vallegrade.edu.pe.model.Incidencia;
import vallegrade.edu.pe.model.IncidenciaDAO;

import java.util.List;

public class IncidenciaController {

    private IncidenciaDAO dao;

    public IncidenciaController() {
        this.dao = new IncidenciaDAO();
    }

    public boolean registrar(String tipo, String aula, String fecha, String estado, String descripcion) {
        Incidencia i = new Incidencia(tipo, aula, fecha, estado, descripcion);
        return dao.registrar(i);
    }

    public List<Incidencia> listar() {
        return dao.listar();
    }

    public boolean modificar(int id, String tipo, String aula, String fecha, String estado, String descripcion) {
        Incidencia i = new Incidencia(id, tipo, aula, fecha, estado, descripcion);
        return dao.modificar(i);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public List<Incidencia> buscar(String campo, String valor) {
        return dao.buscar(campo, valor);
    }

    public List<Incidencia> listarPendientes() {
        return dao.listarPendientes();
    }
}