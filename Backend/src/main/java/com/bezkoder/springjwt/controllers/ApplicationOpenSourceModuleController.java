package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.models.ApplicationOpenSourceModule;
import com.bezkoder.springjwt.service.ApplicationOpenSourceModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/modules-apps")
public class ApplicationOpenSourceModuleController {
    
    @Autowired
    private ApplicationOpenSourceModuleService applicationOpenSourceModuleService;
    
    // CRUD des modules d'applications open source
    @PostMapping("/add")
    public ResponseEntity<ApplicationOpenSourceModule> addModule(@RequestBody ApplicationOpenSourceModule module) {
        try {
            ApplicationOpenSourceModule newModule = applicationOpenSourceModuleService.createModule(module);
            return ResponseEntity.ok(newModule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<ApplicationOpenSourceModule>> getAllModules() {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.getAllModules();
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationOpenSourceModule> getModule(@PathVariable Long id) {
        try {
            ApplicationOpenSourceModule module = applicationOpenSourceModuleService.getModuleById(id);
            return ResponseEntity.ok(module);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApplicationOpenSourceModule> updateModule(@PathVariable Long id, @RequestBody ApplicationOpenSourceModule module) {
        try {
            ApplicationOpenSourceModule updatedModule = applicationOpenSourceModuleService.updateModule(id, module);
            return ResponseEntity.ok(updatedModule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id) {
        try {
            applicationOpenSourceModuleService.deleteModule(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Méthodes spécialisées
    @GetMapping("/by-application/{applicationId}")
    public ResponseEntity<List<ApplicationOpenSourceModule>> getModulesByApplication(@PathVariable Long applicationId) {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.getModulesByApplication(applicationId);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/by-application/{applicationId}/active")
    public ResponseEntity<List<ApplicationOpenSourceModule>> getActiveModulesByApplication(@PathVariable Long applicationId) {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.getActiveModulesByApplication(applicationId);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/by-type/{typeModule}")
    public ResponseEntity<List<ApplicationOpenSourceModule>> getModulesByType(@PathVariable String typeModule) {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.getModulesByType(typeModule);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/by-type/{typeModule}/active")
    public ResponseEntity<List<ApplicationOpenSourceModule>> getActiveModulesByType(@PathVariable String typeModule) {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.getActiveModulesByType(typeModule);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<ApplicationOpenSourceModule>> searchModulesByName(@RequestParam String nom) {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.searchModulesByName(nom);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/search/active")
    public ResponseEntity<List<ApplicationOpenSourceModule>> searchActiveModulesByName(@RequestParam String nom) {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.searchActiveModulesByName(nom);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/count/by-application/{applicationId}")
    public ResponseEntity<Long> countModulesByApplication(@PathVariable Long applicationId) {
        try {
            long count = applicationOpenSourceModuleService.countModulesByApplication(applicationId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/count/by-application/{applicationId}/active")
    public ResponseEntity<Long> countActiveModulesByApplication(@PathVariable Long applicationId) {
        try {
            long count = applicationOpenSourceModuleService.countActiveModulesByApplication(applicationId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/with-flux")
    public ResponseEntity<List<ApplicationOpenSourceModule>> getModulesWithFlux() {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.getModulesWithFlux();
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/without-flux")
    public ResponseEntity<List<ApplicationOpenSourceModule>> getModulesWithoutFlux() {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.getModulesWithoutFlux();
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    
    
    // Découverte automatique des modules
    @PostMapping("/discover/{appId}")
    public ResponseEntity<List<ApplicationOpenSourceModule>> discoverModules(@PathVariable Long appId) {
        try {
            List<ApplicationOpenSourceModule> modules = applicationOpenSourceModuleService.discoverModulesFromApp(appId);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Test de connexion
    @PostMapping("/{id}/test-connection")
    public ResponseEntity<Boolean> testConnection(@PathVariable Long id) {
        try {
            boolean result = applicationOpenSourceModuleService.testModuleConnection(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Schéma de données
    @GetMapping("/{id}/schema")
    public ResponseEntity<String> getSchema(@PathVariable Long id) {
        try {
            String schema = applicationOpenSourceModuleService.getModuleSchema(id);
            return ResponseEntity.ok(schema);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
