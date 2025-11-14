package vallegrade.edu.pe.model;

import vallegrade.edu.pe.database.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IncidenciaDAO {

    public boolean registrar(Incidencia i) {
        String sql = "INSERT INTO incidencia (tipo, aula, fecha, estado, descripcion) VALUES (?,?,?,?,?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, i.getTipo());
            ps.setString(2, i.getAula());
            ps.setDate(3, Date.valueOf(i.getFecha())); // espera yyyy-MM-dd
            ps.setString(4, i.getEstado());
            ps.setString(5, i.getDescripcion());
            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            System.out.println("Error registrar: " + e.getMessage());
            return false;
        }
    }

    public List<Incidencia> listar() {
        List<Incidencia> lista = new ArrayList<>();
        String sql = "SELECT * FROM incidencia ORDER BY fecha DESC, id DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Incidencia i = new Incidencia(
                        rs.getInt("id"),
                        rs.getString("tipo"),
                        rs.getString("aula"),
                        rs.getDate("fecha").toString(),
                        rs.getString("estado"),
                        rs.getString("descripcion")
                );
                lista.add(i);
            }

        } catch (Exception e) {
            System.out.println("Error listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean modificar(Incidencia i) {
        String sql = "UPDATE incidencia SET tipo=?, aula=?, fecha=?, estado=?, descripcion=? WHERE id=?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, i.getTipo());
            ps.setString(2, i.getAula());
            ps.setDate(3, Date.valueOf(i.getFecha()));
            ps.setString(4, i.getEstado());
            ps.setString(5, i.getDescripcion());
            ps.setInt(6, i.getId());
            int r = ps.executeUpdate();
            return r > 0;

        } catch (Exception e) {
            System.out.println("Error modificar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM incidencia WHERE id=?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            int r = ps.executeUpdate();
            return r > 0;

        } catch (Exception e) {
            System.out.println("Error eliminar: " + e.getMessage());
            return false;
        }
    }

    // Buscar por campo: "tipo", "aula" o "estado"
    public List<Incidencia> buscar(String campo, String valor) {
        List<Incidencia> lista = new ArrayList<>();
        // validar campo para evitar SQL injection simple
        if (!campo.equals("tipo") && !campo.equals("aula") && !campo.equals("estado")) {
            return lista;
        }

        String sql = "SELECT * FROM incidencia WHERE " + campo + " LIKE ? ORDER BY fecha DESC, id DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Incidencia i = new Incidencia(
                            rs.getInt("id"),
                            rs.getString("tipo"),
                            rs.getString("aula"),
                            rs.getDate("fecha").toString(),
                            rs.getString("estado"),
                            rs.getString("descripcion")
                    );
                    lista.add(i);
                }
            }

        } catch (Exception e) {
            System.out.println("Error buscar: " + e.getMessage());
        }
        return lista;
    }

    // Listar solo pendientes (reporte)
    public List<Incidencia> listarPendientes() {
        List<Incidencia> lista = new ArrayList<>();
        String sql = "SELECT * FROM incidencia WHERE estado = 'Pendiente' ORDER BY fecha DESC, id DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Incidencia i = new Incidencia(
                        rs.getInt("id"),
                        rs.getString("tipo"),
                        rs.getString("aula"),
                        rs.getDate("fecha").toString(),
                        rs.getString("estado"),
                        rs.getString("descripcion")
                );
                lista.add(i);
            }

        } catch (Exception e) {
            System.out.println("Error listarPendientes: " + e.getMessage());
        }
        return lista;
    }
}