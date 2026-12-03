package monica.clarisa.tienda.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import monica.clarisa.tienda.dto.ProductoConCategoria;
import monica.clarisa.tienda.exception.ProductoDuplicadoException;
import monica.clarisa.tienda.exception.ProductoNoEncontradoException;
import monica.clarisa.tienda.model.Categoria;
import monica.clarisa.tienda.model.Producto;
import monica.clarisa.tienda.repository.CategoriaRepository;
import monica.clarisa.tienda.repository.ProductoRepository;
import monica.clarisa.tienda.util.Validador;

@Service
public class ProductoService {

    private final ProductoRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    // GET /productos
    public List<Producto> listarTodos() {
        return repository.findAll();
    }

    // GET /productos/{id}
    public Producto obtenerPorId(int id) {
        Optional<Producto> resultado = repository.findById(id);
        if (resultado.isEmpty()) {
            throw new ProductoNoEncontradoException("No se encontro un producto con el id " + id);
        }
        return resultado.get();
    }

    // POST /productos
    // La regla de nombre repetido se vuelve a agregar en el paso 18.
    public Producto guardar(Producto p) {
        Validador.validarNombre(p.getNombre());
        Validador.validarPrecio(p.getPrecio());
        Validador.validarStock(p.getStock());
        validarNombreUnico(p.getNombre());

        // El id lo asigna la base: se ignora el que envíe el cliente.
        // Con id 0, save() hace un INSERT.
        p.setId(0);
        p.setCategoria(obtenerCategoria(p));
        return repository.save(p);
    }

    // Lanza ProductoDuplicadoException si ya existe un producto con ese nombre
    private void validarNombreUnico(String nombre) {
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ProductoDuplicadoException("Ya existe un producto con el nombre: " + nombre);
        }
    }

    // PUT /productos/{id}
    public Producto actualizar(int id, Producto datos) {
        // Si el id no existe, obtenerPorId lanza la excepción y no se modifica nada
        Producto p = obtenerPorId(id);

        Validador.validarNombre(datos.getNombre());
        Validador.validarPrecio(datos.getPrecio());
        Validador.validarStock(datos.getStock());

        p.setNombre(datos.getNombre());
        p.setPrecio(datos.getPrecio());
        p.setStock(datos.getStock());
        p.setCategoria(obtenerCategoria(datos));

        // Como p ya tiene un id existente, save() hace un UPDATE
        return repository.save(p);
    }

    // DELETE /productos/{id}
    public void eliminar(int id) {
        // Primero se busca, así un id inexistente responde 404
        Producto p = obtenerPorId(id);
        repository.delete(p);
    }

    // GET /productos/categoria/{categoria}
    // GET /productos/categoria/{categoria}
    public List<Producto> listarPorCategoria(String categoria) {
        return repository.findByCategoriaNombre(categoria);
    }

    // Comprueba que la categoría enviada exista en la base y la devuelve completa
    private Categoria obtenerCategoria(Producto p) {
        if (p.getCategoria() == null) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
        int idCategoria = p.getCategoria().getId();
        Optional<Categoria> resultado = categoriaRepository.findById(idCategoria);
        if (resultado.isEmpty()) {
            throw new IllegalArgumentException("No existe la categoría con id " + idCategoria);
        }
        return resultado.get();
    }
    

    // GET /productos?nombre=cafe
    public List<Producto> buscarPorNombre(String texto) {
        return repository.findByNombreContainingIgnoreCase(texto);
    }

    // GET /productos?min=5000&max=20000
    public List<Producto> buscarPorPrecio(BigDecimal min, BigDecimal max) {
        return repository.findByPrecioBetween(min, max);
    }

    // GET /productos?orden=precio
    public List<Producto> listarPorPrecioDescendente() {
        return repository.findAllByOrderByPrecioDesc();
    }

    // GET /categorias/{id}/productos
    public List<Producto> listarPorCategoriaId(int id) {
        return repository.findByCategoriaId(id);
    }

    // GET /productos/valor-inventario
    public BigDecimal calcularValorInventario() {
        BigDecimal valor = repository.calcularValorInventario();
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        return valor;
    }

    // GET /productos/con-categoria
    public List<ProductoConCategoria> listarConCategoria() {
        return repository.listarConCategoria();
    }
}
