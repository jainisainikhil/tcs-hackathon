
package com.tcs.sparepartsplanner.asset;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetRepository repository;

    public AssetController(AssetRepository repository) {
        this.repository = repository;
    }

    // CREATE
    @PostMapping
    public Asset createAsset(@RequestBody Asset asset) {
        return repository.save(asset);
    }

    // READ ALL
    @GetMapping
    public List<Asset> getAllAssets() {
        return repository.findAll();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Asset> getAsset(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Asset> updateAsset(
            @PathVariable Long id,
            @RequestBody Asset newAsset) {

        return repository.findById(id).map(asset -> {
            asset.setAssetCode(newAsset.getAssetCode());
            asset.setAssetName(newAsset.getAssetName());
            asset.setLocation(newAsset.getLocation());
            asset.setCriticality(newAsset.getCriticality());
            asset.setProductionStatus(newAsset.getProductionStatus());
            asset.setHealthStatus(newAsset.getHealthStatus());

            return ResponseEntity.ok(repository.save(asset));

        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
