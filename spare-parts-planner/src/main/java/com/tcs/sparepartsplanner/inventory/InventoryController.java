
package com.tcs.sparepartsplanner.inventory;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tcs.sparepartsplanner.part.SparePartRepository;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryRepository repository;
    private final SparePartRepository partRepository;

    public InventoryController(
            InventoryRepository repository,
            SparePartRepository partRepository) {
        this.repository = repository;
        this.partRepository = partRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Inventory inventory) {

        Long partId = inventory.getSparePart().getId();

        return partRepository.findById(partId)
                .<ResponseEntity<?>>map(part -> {
                    inventory.setSparePart(part);
                    return ResponseEntity.ok(repository.save(inventory));
                })
                .orElse(ResponseEntity.badRequest().body("Part not found"));
    }

    @GetMapping
    public List<Inventory> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Inventory> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-part/{partId}")
    public List<Inventory> getByPart(@PathVariable Long partId) {
        return repository.findBySparePart_Id(partId);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Inventory> update(
            @PathVariable Long id,
            @RequestBody Inventory updated) {

        return repository.findById(id).map(inventory -> {

            inventory.setQuantityAvailable(
                    updated.getQuantityAvailable());

            inventory.setReservedQuantity(
                    updated.getReservedQuantity());

            inventory.setReorderLevel(
                    updated.getReorderLevel());

            inventory.setWarehouseLocation(
                    updated.getWarehouseLocation());

            return ResponseEntity.ok(repository.save(inventory));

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
