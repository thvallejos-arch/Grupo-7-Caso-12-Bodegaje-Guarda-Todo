package cl.guardatodo.repository;

import cl.guardatodo.dao.BodegaDao;
import cl.guardatodo.dao.ClienteDao;
import cl.guardatodo.model.Bodega;
import cl.guardatodo.model.Cliente;
import cl.guardatodo.model.EstadoArriendo;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BodegaRepository {
    private final BodegaDao bodegaDao;
    private final ClienteDao clienteDao;

    public BodegaRepository(BodegaDao bodegaDao, ClienteDao clienteDao) {
        this.bodegaDao = bodegaDao;
        this.clienteDao = clienteDao;
    }

    public List<Bodega> listar() throws SQLException { return bodegaDao.findAll(); }
    public List<Bodega> buscar(String criterio) throws SQLException { return bodegaDao.search(criterio); }
    public Optional<Bodega> buscarPorId(int id) throws SQLException { return bodegaDao.findById(id); }
    public void crear(Bodega bodega) throws SQLException { bodegaDao.insert(bodega); }
    public boolean actualizar(Bodega bodega) throws SQLException { return bodegaDao.update(bodega); }
    public boolean eliminar(int id) throws SQLException { return bodegaDao.delete(id); }
    public boolean avanzarEstado(Bodega bodega) throws SQLException {
        if (!bodega.getEstado().puedeAvanzar()) {
            return false;
        }
        EstadoArriendo siguiente = bodega.getEstado().siguiente();
        return bodegaDao.advanceStatus(bodega.getId(), bodega.getEstado(), siguiente);
    }
    public List<Cliente> listarClientes() throws SQLException { return clienteDao.findAll(); }
}
