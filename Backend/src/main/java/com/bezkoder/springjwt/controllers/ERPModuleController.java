package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.models.ERPModule;
import com.bezkoder.springjwt.service.ERPModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/modules-erp")
public class ERPModuleController {

    @Autowired
    private ERPModuleService erpModuleService;

    @PostMapping("/add")
    public ResponseEntity<ERPModule> addERPModule(@RequestBody ERPModule module) {
        try {
            ERPModule newModule = erpModuleService.createERPModule(module);
            return ResponseEntity.ok(newModule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<ERPModule>> getAllERPModules() {
        try {
            List<ERPModule> modules = erpModuleService.getAllERPModules();
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ERPModule> getERPModule(@PathVariable Long id) {
        try {
            ERPModule module = erpModuleService.getERPModuleById(id);
            return ResponseEntity.ok(module);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ERPModule> updateERPModule(@PathVariable Long id, @RequestBody ERPModule module) {
        try {
            ERPModule updatedModule = erpModuleService.updateERPModule(id, module);
            return ResponseEntity.ok(updatedModule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteERPModule(@PathVariable Long id) {
        try {
            erpModuleService.deleteERPModule(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/by-erp/{erpId}")
    public ResponseEntity<List<ERPModule>> getModulesByERP(@PathVariable Long erpId) {
        try {
            List<ERPModule> modules = erpModuleService.getModulesByERP(erpId);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/by-erp/{erpId}/active")
    public ResponseEntity<List<ERPModule>> getActiveModulesByERP(@PathVariable Long erpId) {
        try {
            List<ERPModule> modules = erpModuleService.getActiveModulesByERP(erpId);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/by-type/{typeModule}")
    public ResponseEntity<List<ERPModule>> getModulesByType(@PathVariable String typeModule) {
        try {
            List<ERPModule> modules = erpModuleService.getModulesByType(typeModule);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/by-type/{typeModule}/active")
    public ResponseEntity<List<ERPModule>> getActiveModulesByType(@PathVariable String typeModule) {
        try {
            List<ERPModule> modules = erpModuleService.getActiveModulesByType(typeModule);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<ERPModule>> searchModulesByName(@RequestParam String nom) {
        try {
            List<ERPModule> modules = erpModuleService.searchModulesByName(nom);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/search/active")
    public ResponseEntity<List<ERPModule>> searchActiveModulesByName(@RequestParam String nom) {
        try {
            List<ERPModule> modules = erpModuleService.searchActiveModulesByName(nom);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/count/by-erp/{erpId}")
    public ResponseEntity<Long> countModulesByERP(@PathVariable Long erpId) {
        try {
            long count = erpModuleService.countModulesByERP(erpId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/count/by-erp/{erpId}/active")
    public ResponseEntity<Long> countActiveModulesByERP(@PathVariable Long erpId) {
        try {
            long count = erpModuleService.countActiveModulesByERP(erpId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/with-flux")
    public ResponseEntity<List<ERPModule>> getModulesWithFlux() {
        try {
            List<ERPModule> modules = erpModuleService.getModulesWithFlux();
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/without-flux")
    public ResponseEntity<List<ERPModule>> getModulesWithoutFlux() {
        try {
            List<ERPModule> modules = erpModuleService.getModulesWithoutFlux();
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }


    @PostMapping("/discover/{erpId}")
    public ResponseEntity<List<ERPModule>> discoverModules(@PathVariable Long erpId) {
        try {
            List<ERPModule> modules = erpModuleService.discoverModulesFromERP(erpId);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/test-connection")
    public ResponseEntity<Boolean> testConnection(@PathVariable Long id) {
        try {
            boolean result = erpModuleService.testModuleConnection(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/schema")
    public ResponseEntity<String> getSchema(@PathVariable Long id) {
        try {
            String schema = erpModuleService.getModuleSchema(id);
            return ResponseEntity.ok(schema);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
