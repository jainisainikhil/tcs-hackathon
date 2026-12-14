
package com.tcs.sparepartsplanner.part;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parts")
public class SparePartController {

    private final SparePartRepository repository;

    public SparePartController(SparePartRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public SparePart create(@RequestBody SparePart part) {
        return repository.save(part);
    }

    @GetMapping
    public List<SparePart> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SparePart> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SparePart> update(
            @PathVariable Long id,
            @RequestBody SparePart newPart) {

        return repository.findById(id).map(part -> {
            part.setPartCode(newPart.getPartCode());
            part.setPartName(newPart.getPartName());
            part.setCategory(newPart.getCategory());
            part.setUnitPrice(newPart.getUnitPrice());
            part.setCurrentStock(newPart.getCurrentStock());
            part.setMinimumStock(newPart.getMinimumStock());
            part.setLeadTimeDays(newPart.getLeadTimeDays());

            return ResponseEntity.ok(repository.save(part));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
