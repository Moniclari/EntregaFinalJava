package monica.clarisa.tienda.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import monica.clarisa.tienda.model.Categoria;
import monica.clarisa.tienda.model.Producto;
import monica.clarisa.tienda.service.CategoriaService;
import monica.clarisa.tienda.service.ProductoService;

@RestController
@RequestMapping("/categorias")
@CrossOrigin(origins = {"http://127.0.0.1:5500","http://localhost:5500"})
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;

    public CategoriaController(ProductoService productoService, CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
        this.productoService = productoService;
    }

    // GET /categorias/{id}/productos
    @GetMapping("/{id}/productos")
    public ResponseEntity<List<Producto>> listarProductos(@PathVariable int id) {
        return ResponseEntity.ok(productoService.listarPorCategoriaId(id));
    }

    // GET /categorias -> devuelve la lista de categorías ([{id, nombre}, ...])
    // Si no hay categorías devuelve [] con código 200.
    @GetMapping
    public ResponseEntity<List<Categoria>> listar() {
        return ResponseEntity.ok(categoriaService.listarTodas());   // 200
    }

}
