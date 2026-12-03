package monica.clarisa.tienda.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import monica.clarisa.tienda.dto.ProductoConCategoria;
import monica.clarisa.tienda.model.Producto;
import monica.clarisa.tienda.service.ProductoService;

@RestController
@RequestMapping("/productos") // prefijo común para todas las rutas de este controlador
@CrossOrigin(origins = {"http://127.0.0.1:5501","http://localhost:5501"})
public class ProductoController {

    private final ProductoService productoService;

    // Inyección por constructor. Con un único constructor, @Autowired es
    // opcional (el PDF lo muestra con @Autowired; ambas versiones funcionan).
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // GET /productos -> devuelve la lista de productos
    @GetMapping
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(productoService.listarTodos());
    }

    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<Producto>> listarPorCategoria(@PathVariable String categoria){
        return ResponseEntity.ok(productoService.listarPorCategoria(categoria));// 200
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtener(@PathVariable int id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    // POST /productos -> @RequestBody convierte el JSON del cuerpo en un Producto.
    @PostMapping
    public ResponseEntity<Producto> crear(@RequestBody Producto p) {
        Producto nuevo = productoService.guardar(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}") // PUT /productos/{id} -> actualiza un producto existente
    public ResponseEntity<Producto> actualizar(@PathVariable int id, @RequestBody Producto datos) {
        return ResponseEntity.ok(productoService.actualizar(id, datos));
    }

    @DeleteMapping("/{id}") // DELETE /productos/{id} -> elimina un producto existente
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(params = "nombre")
    public ResponseEntity<List<Producto>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }

    // GET /productos?min=5000&max=20000
    @GetMapping(params = {"min", "max"})
    public ResponseEntity<List<Producto>> buscarPorPrecio(@RequestParam BigDecimal min,
                                                        @RequestParam BigDecimal max) {
        return ResponseEntity.ok(productoService.buscarPorPrecio(min, max));
    }

    // GET /productos?orden=precio
    @GetMapping(params = "orden")
    public ResponseEntity<List<Producto>> listarOrdenados(@RequestParam String orden) {
        if (!orden.equals("precio")) {
            throw new IllegalArgumentException("Orden no soportado: " + orden);
        }
        return ResponseEntity.ok(productoService.listarPorPrecioDescendente());
    }

    // GET /productos/valor-inventario
    @GetMapping("/valor-inventario")
    public ResponseEntity<BigDecimal> valorInventario() {
        return ResponseEntity.ok(productoService.calcularValorInventario());
    }

    // GET /productos/con-categoria
    @GetMapping("/con-categoria")
    public ResponseEntity<List<ProductoConCategoria>> listarConCategoria() {
        return ResponseEntity.ok(productoService.listarConCategoria());
    }
}
