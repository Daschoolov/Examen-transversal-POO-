package cl.duoc.textilsur.repository;

import cl.duoc.textilsur.dao.*;
import cl.duoc.textilsur.model.*;
import java.util.List;

public class TextilSurRepository {

    private final OrdenTextilDAO ordenTextilDAO;
    private final ClienteDAO clienteDAO;

    public TextilSurRepository() {
        this.ordenTextilDAO = new OrdenTextilDAOMySQL();
        this.clienteDAO = new ClienteDAOMySQL();
    }

    public void registrarCliente(Cliente c) { clienteDAO.guardar(c); }
    public Cliente obtenerClientes(String codigo) { return clienteDAO.buscarPorCodigo(codigo);}
    public List<Cliente> obtenerTodosClientes() {return clienteDAO.listarTodos(); }


    public void registrarOrdenTextil(OrdenTextil o) {
        if (o instanceof OrdenTextilBordado) {
            int activos = ordenTextilDAO.contadorActivosTipo("BORDADO");
            if (activos >= 10) {
                throw new IllegalStateException("Límite de 10 solicitudes de Bordado activas");
            }
        } else if (o instanceof OrdenTextilEstampado) {
            int activos = ordenTextilDAO.contadorActivosTipo("ESTAMPADO");
            if (activos >= 8) {
                throw new IllegalStateException("Límite de 8 solicitudes de Estampado activas");
            }
        }
        ordenTextilDAO.guardar(o);
    }

    public List<OrdenTextil> obtenerTodosOrdenTextils() {
        return ordenTextilDAO.listarTodos();
    }

    public void actualizarOrden(OrdenTextil o){
        ordenTextilDAO.actualizar(o);
    }

    public void eliminarOrden(String codigo){
        ordenTextilDAO.eliminar(codigo);
    }

    public OrdenTextil buscarOrden(String codigo) {
        return ordenTextilDAO.buscarPorCodigo(codigo);
    }

}
