package com.example.engine_center.controller;

import com.example.engine_center.common.Result;
import com.example.engine_center.entity.metadata.Metadata;
import com.example.engine_center.enums.MetadataCategory;
import com.example.engine_center.service.metadata.MetadataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metadata")
@RequiredArgsConstructor
public class MetadataController {

    private final MetadataService metadataService;

    @PostMapping
    public Result<Metadata> create(@RequestBody Metadata metadata) {
        return Result.success(metadataService.createMetadata(metadata));
    }

    @PutMapping("/{id}")
    public Result<Metadata> update(@PathVariable Long id, @RequestBody Metadata metadata) {
        return Result.success(metadataService.updateMetadata(id, metadata));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        metadataService.deleteMetadata(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Metadata> getById(@PathVariable Long id) {
        return Result.success(metadataService.getMetadataById(id));
    }

    @GetMapping
    public Result<List<Metadata>> listAll() {
        return Result.success(metadataService.listAllMetadata());
    }

    @GetMapping("/category/{category}")
    public Result<List<Metadata>> listByCategory(@PathVariable MetadataCategory category) {
        return Result.success(metadataService.listMetadataByCategory(category));
    }

    @GetMapping("/scene/{sceneCode}")
    public Result<List<Metadata>> listBySceneCode(@PathVariable String sceneCode) {
        return Result.success(metadataService.listMetadataBySceneCode(sceneCode));
    }
}
