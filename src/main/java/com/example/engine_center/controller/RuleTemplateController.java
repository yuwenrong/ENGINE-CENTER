package com.example.engine_center.controller;

import com.example.engine_center.common.Result;
import com.example.engine_center.entity.template.RuleTemplate;
import com.example.engine_center.service.template.RuleTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/template")
@RequiredArgsConstructor
public class RuleTemplateController {

    private final RuleTemplateService templateService;

    @PostMapping
    public Result<RuleTemplate> create(@RequestBody RuleTemplate template) {
        return Result.success(templateService.createTemplate(template));
    }

    @PutMapping("/{id}")
    public Result<RuleTemplate> update(@PathVariable Long id, @RequestBody RuleTemplate template) {
        return Result.success(templateService.updateTemplate(id, template));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        templateService.deleteTemplate(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<RuleTemplate> getById(@PathVariable Long id) {
        return Result.success(templateService.getTemplateById(id));
    }

    @GetMapping
    public Result<List<RuleTemplate>> listAll() {
        return Result.success(templateService.listAllTemplates());
    }

    @GetMapping("/scene/{sceneCode}")
    public Result<List<RuleTemplate>> listBySceneCode(@PathVariable String sceneCode) {
        return Result.success(templateService.listTemplatesBySceneCode(sceneCode));
    }

    @PostMapping("/{id}/offline")
    public Result<Void> offline(@PathVariable Long id) {
        templateService.offlineTemplate(id);
        return Result.success();
    }
}
