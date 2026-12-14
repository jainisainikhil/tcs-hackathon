
package com.tcs.sparepartsplanner.workorder;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    private final WorkOrderRepository repository;

    public WorkOrderController(WorkOrderRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public WorkOrder create(@RequestBody WorkOrder workOrder) {
        return repository.save(workOrder);
    }

    @GetMapping
    public List<WorkOrder> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrder> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkOrder> update(
            @PathVariable Long id,
            @RequestBody WorkOrder workOrder) {

        return repository.findById(id).map(existing -> {
            existing.setWorkOrderCode(workOrder.getWorkOrderCode());
            existing.setAssetName(workOrder.getAssetName());
            existing.setDescription(workOrder.getDescription());
            existing.setPriority(workOrder.getPriority());
            existing.setStatus(workOrder.getStatus());
            existing.setPlannedDate(workOrder.getPlannedDate());

            return ResponseEntity.ok(repository.save(existing));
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
