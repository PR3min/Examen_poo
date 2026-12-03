package duoc.cl.examen_restaurante.dao;


import duoc.cl.examen_restaurante.conexion.ConexionBD;
import duoc.cl.examen_restaurante.model.Pedido;
import duoc.cl.examen_restaurante.model.PedidoDomicilio;
import duoc.cl.examen_restaurante.model.PedidoLlevar;
import duoc.cl.examen_restaurante.model.PedidoSalón;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoBDImp implements PedidoBD {

    @Override
    public List<Pedido> obtenerTodo() throws PersistenciaException {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT * FROM pedido";

        try (Connection conn = ConexionBD.getConnection();
             Statement sentencia = conn.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                String codigo = resultado.getString("codigo");
                String nombrePlato = resultado.getString("nombrePlato");
                int precioBase = resultado.getInt("precioBase");
                int cantidadPorciones = resultado.getInt("cantidadPorciones");
                String tipoDieta = resultado.getString("tipoDieta");
                String estado = resultado.getString("estado");
                String nombreCliente = resultado.getString("nombreCliente");
                String rut = resultado.getString("rut");
                int telfono = resultado.getInt("telfono");

                if (codigo.startsWith("SAL")) {
                    int numMesa = resultado.getInt("numMesa");
                    String zonaLocal = resultado.getString("zonaLocal");
                    pedidos.add(new PedidoSalón(codigo, nombrePlato, precioBase, cantidadPorciones, tipoDieta, estado, nombreCliente, rut, telfono, numMesa, zonaLocal));
                } else if (codigo.startsWith("LLE")) {
                    String tipoEmpaque = resultado.getString("tipoEmpaque");
                    int minRetiro = resultado.getInt("minRetiro");
                    pedidos.add(new PedidoLlevar(codigo, nombrePlato, precioBase, cantidadPorciones, tipoDieta, estado, nombreCliente, rut, telfono, minRetiro, tipoEmpaque));
                } else {
                    int envioKm = resultado.getInt("envioKm");
                    String tipoPrioridad = resultado.getString("tipoPrioridad");
                    pedidos.add(new PedidoDomicilio(codigo, nombrePlato, precioBase, cantidadPorciones, tipoDieta, estado, nombreCliente, rut, telfono, envioKm, tipoPrioridad));
                }
            }
            return pedidos;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener pedidos: " + e.getMessage());
        }
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        String sql = "INSERT INTO pedido (codigo, nombrePlato, precioBase, cantidadPorciones, tipoDieta, estado, " +
                "nombreCliente, rut, telfono, numMesa, zonaLocal, tipoEmpaque, minRetiro, envioKm, tipoPrioridad) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)) {

            sentencia.setString(1, pedido.getCodigo());
            sentencia.setString(2, pedido.getNombrePlato());
            sentencia.setInt(3, pedido.getPrecioBase());
            sentencia.setInt(4, pedido.getCantidadPorciones());
            sentencia.setString(5, pedido.getTipoDieta());
            sentencia.setString(6, pedido.getEstado());
            sentencia.setString(7, pedido.getNombreCliente());
            sentencia.setString(8, pedido.getRut());
            sentencia.setInt(9, pedido.getTelfono());

            if (pedido instanceof PedidoSalón pSAL) {
                sentencia.setInt(10, pSAL.getNumMesa());
                sentencia.setString(11, pSAL.getZonaLocal());
                sentencia.setString(12, "");
                sentencia.setInt(13, 0);
                sentencia.setInt(14, 0);
                sentencia.setString(15, "");
            } else if (pedido instanceof PedidoLlevar pLLE) {
                sentencia.setInt(10, 0);
                sentencia.setString(11, "");
                sentencia.setString(12, pLLE.getTipoEmpaque());
                sentencia.setInt(13, pLLE.getMinRetiro());
                sentencia.setInt(14, 0);
                sentencia.setString(15, "");
            } else {
                PedidoDomicilio pDOM = (PedidoDomicilio) pedido;
                sentencia.setInt(10, 0);
                sentencia.setString(11, "");
                sentencia.setString(12, "");
                sentencia.setInt(13, 0);
                sentencia.setInt(14, pDOM.getEnvioKm());
                sentencia.setString(15, pDOM.getTipoPrioridad());
            }

            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar pedido: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        String sql = "UPDATE pedido SET nombrePlato=?, precioBase=?, cantidadPorciones=?, tipoDieta=?, estado=?, " +
                "nombreCliente=?, rut=?, telfono=?, numMesa=?, zonaLocal=?, tipoEmpaque=?, minRetiro=?, envioKm=?, tipoPrioridad=? " +
                "WHERE codigo=?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)) {

            sentencia.setString(1, pedido.getNombrePlato());
            sentencia.setInt(2, pedido.getPrecioBase());
            sentencia.setInt(3, pedido.getCantidadPorciones());
            sentencia.setString(4, pedido.getTipoDieta());
            sentencia.setString(5, pedido.getEstado());
            sentencia.setString(6, pedido.getNombreCliente());
            sentencia.setString(7, pedido.getRut());
            sentencia.setInt(8, pedido.getTelfono());

            if (pedido instanceof PedidoSalón pSAL) {
                sentencia.setInt(9, pSAL.getNumMesa());
                sentencia.setString(10, pSAL.getZonaLocal());
                sentencia.setString(11, "");
                sentencia.setInt(12, 0);
                sentencia.setInt(13, 0);
                sentencia.setString(14, "");
            } else if (pedido instanceof PedidoLlevar pLLE) {
                sentencia.setInt(9, 0);
                sentencia.setString(10, "");
                sentencia.setString(11, pLLE.getTipoEmpaque());
                sentencia.setInt(12, pLLE.getMinRetiro());
                sentencia.setInt(13, 0);
                sentencia.setString(14, "");
            } else {
                PedidoDomicilio pDOM = (PedidoDomicilio) pedido;
                sentencia.setInt(9, 0);
                sentencia.setString(10, "");
                sentencia.setString(11, "");
                sentencia.setInt(12, 0);
                sentencia.setInt(13, pDOM.getEnvioKm());
                sentencia.setString(14, pDOM.getTipoPrioridad());
            }

            sentencia.setString(15, pedido.getCodigo());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar pedido: " + e.getMessage());
        }
    }
    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM pedido WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)) {

            sentencia.setString(1, codigo);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar pedido: " + e.getMessage());
        }
    }
}