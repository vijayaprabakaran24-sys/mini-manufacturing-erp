package com.example.mini_erp;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ErpController {
    private final ErpService service;
    public ErpController(ErpService service) { this.service = service; }

    record Purchase(Long productId, int quantity) {}
    record Production(Long rawId, Long finishedId, int units, int rawPerUnit) {}

    @GetMapping("/products") public List<Product> all() { return service.all(); }
    @GetMapping("/products/low-stock") public List<Product> low() { return service.lowStock(); }
    @PostMapping("/products") public Product create(@Valid @RequestBody Product p) { return service.create(p); }
    @PutMapping("/products/{id}") public Product update(@PathVariable("id") Long id, @Valid @RequestBody Product p) {
        return service.update(id, p);
    }
    @DeleteMapping("/products/{id}") public void delete(@PathVariable("id") Long id) { service.delete(id); }
    @PostMapping("/purchases") public void purchase(@RequestBody Purchase r) {
        service.purchase(r.productId(), r.quantity());
    }
    @PostMapping("/production") public void produce(@RequestBody Production r) {
        service.produce(r.rawId(), r.finishedId(), r.units(), r.rawPerUnit());
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> error(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
    }
}
