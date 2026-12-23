package com.example.mini_erp;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ErpService {
    private final ProductRepository repo;
    public ErpService(ProductRepository repo) { this.repo = repo; }

    public List<Product> all() { return repo.findAll(); }

    public List<Product> lowStock() {
        return repo.findAll().stream().filter(p -> p.getStock() <= p.getReorderLevel()).toList();
    }

    public Product create(Product p) { p.setId(null); return repo.save(p); }

    // stock is changed only by purchase and production
    public Product update(Long id, Product in) {
        Product p = find(id);
        p.setName(in.getName());
        p.setType(in.getType());
        p.setReorderLevel(in.getReorderLevel());
        return p;
    }

    public void delete(Long id) { repo.delete(find(id)); }

    public void purchase(Long id, int qty) {
        Product p = find(id);
        check(qty > 0, "Quantity must be more than 0");
        check(p.getType().equals("RAW"), "Purchase is only for raw materials");
        p.setStock(Math.addExact(p.getStock(), qty));
    }

    public void produce(Long rawId, Long finishedId, int units, int rawPerUnit) {
        check(units > 0 && rawPerUnit > 0, "Quantities must be more than 0");
        Product raw = find(rawId);
        Product done = find(finishedId);
        check(raw.getType().equals("RAW") && done.getType().equals("FINISHED"),
                "Choose a raw material and a finished product");
        long needed = (long) units * rawPerUnit;
        check(needed <= raw.getStock(), "Not enough raw material. Need " + needed + ", have " + raw.getStock());
        raw.setStock(raw.getStock() - (int) needed);
        done.setStock(Math.addExact(done.getStock(), units));
    }

    private Product find(Long id) {
        return repo.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private void check(boolean ok, String message) {
        if (!ok) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
