package monica.clarisa.tienda.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import monica.clarisa.tienda.dto.ProductoConCategoria;
import monica.clarisa.tienda.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByNombreContainingIgnoreCase(String texto);
    List<Producto> findByPrecioBetween(BigDecimal min, BigDecimal max);
    List<Producto> findAllByOrderByPrecioDesc();
    List<Producto> findByCategoriaNombre(String nombre);
    List<Producto> findByCategoriaId(int categoriaId);
    boolean existsByNombreIgnoreCase(String nombre);
    @Query("SELECT SUM(p.precio * p.stock) FROM Producto p")
    BigDecimal calcularValorInventario();
    @Query("SELECT new monica.clarisa.tienda.dto.ProductoConCategoria(p.id, p.nombre, p.precio, p.stock, c.nombre) "
     + "FROM Producto p JOIN p.categoria c")
    List<ProductoConCategoria> listarConCategoria();
}