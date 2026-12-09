package cl.duoc.textilsur.dao;

import cl.duoc.textilsur.model.OrdenTextil;
import java.util.List;

public interface OrdenTextilDAO {
    void guardar(OrdenTextil ordenTextil);
    void actualizar(OrdenTextil ordenTextil);
    void eliminar(String codigo);

    List<OrdenTextil> listarTodos();
    OrdenTextil buscarPorCodigo(String codigo);

    int contadorActivosTipo(String tipo);

}
