package com.amincars.controller;

import com.amincars.dto.catalog.MakeView;
import com.amincars.dto.catalog.ModelView;
import com.amincars.service.VehicleCatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/vehicle-catalog")
public class VehicleCatalogController {

    private final VehicleCatalogService catalogService;

    public VehicleCatalogController(VehicleCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/makes")
    public ResponseEntity<List<MakeView>> makes() {
        return ResponseEntity.ok(catalogService.listMakes());
    }

    @GetMapping("/makes/{makeId}/models")
    public ResponseEntity<List<ModelView>> models(@PathVariable Long makeId) {
        return ResponseEntity.ok(catalogService.listModelsByMake(makeId));
    }
}