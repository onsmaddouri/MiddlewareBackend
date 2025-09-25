package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.models.Flux;
import com.bezkoder.springjwt.service.FluxServiceImpl;
import com.bezkoder.springjwt.service.IntegrationService;
import com.bezkoder.springjwt.service.ConnecteurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/flux")
@CrossOrigin(origins = "http://localhost:4200")
public class FluxController {

    @Autowired
    private FluxServiceImpl fluxService;
    
    @Autowired
    private IntegrationService integrationService;
    
    @Autowired
    private ConnecteurService connecteurIntegrationService;


    @GetMapping("/all")
    public List<Flux> getAll() {
        return fluxService.getAllFlux(); // problème possible ici
    }

    @PostMapping("/addflux")
    public Flux createFlux(@RequestBody Flux flux) {
        return fluxService.saveFlux(flux);
    }

    @GetMapping("/{id}")
    public Flux getFluxById(@PathVariable Long id) {
        return fluxService.getFluxById(id);
    }

    @PutMapping("/{id}")
    public Flux updateFlux(@PathVariable Long id, @RequestBody Flux fluxDetails) {
        return fluxService.updateFlux(id, fluxDetails);
    }

    @DeleteMapping("/{id}")
    public void deleteFlux(@PathVariable Long id) {
        fluxService.deleteFlux(id);
    }

    @PutMapping("/{id}/archive")
    public void archiveFlux(@PathVariable Long id, @RequestParam String adminName) {
        fluxService.archiveFlux(id, adminName);
    }

    @PutMapping("/{id}/validate")
    public void validateFlux(@PathVariable Long id, @RequestParam String adminName) {
        fluxService.validateFlux(id, adminName);
    }

    @PutMapping("/{id}/cancel")
    public void cancelFlux(@PathVariable Long id, @RequestParam String adminName) {
        fluxService.cancelFlux(id, adminName);
    }

    @PutMapping("/{id}/start")
    public void startFlux(@PathVariable Long id, @RequestParam String adminName) {
        fluxService.startFlux(id, adminName);
    }
    @PutMapping("/{id}/unarchive")
    @PreAuthorize("hasRole('ADMIN')")
    public void unarchiveFlux(@PathVariable Long id, @RequestParam String adminName) {
        fluxService.unarchiveFlux(id, adminName);
    }

    @PutMapping("/{id}/unvalidate")
    @PreAuthorize("hasRole('ADMIN')")
    public void unvalidateFlux(@PathVariable Long id, @RequestParam String adminName) {
        fluxService.unvalidateFlux(id, adminName);
    }

    @PutMapping("/{id}/uncancel")
    @PreAuthorize("hasRole('ADMIN')")
    public void uncancelFlux(@PathVariable Long id, @RequestParam String adminName) {
        fluxService.uncancelFlux(id, adminName);
    }
    @GetMapping("/count")
    public long countAllFlux() {
        return fluxService.countAllFlux();
    }


    // Nouveaux endpoints pour l'intégration
    
    @PostMapping("/{id}/execute")
    public ResponseEntity<Map<String, Object>> executeFlux(@PathVariable Long id) {
        try {
            long startTime = System.currentTimeMillis();
            IntegrationService.IntegrationResult result = integrationService.executeFlux(id);
            long executionTime = System.currentTimeMillis() - startTime;
            
            Map<String, Object> response = new HashMap<>();
            response.put("successCount", result.getSuccessCount());
            response.put("errorCount", result.getErrorCount());
            response.put("errors", result.getErrors());
            response.put("executionTimeMs", executionTime);
            response.put("success", result.isSuccess());
            response.put("message", "Flux exécuté avec succès");
            response.put("fluxId", id);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("successCount", 0);
            errorResponse.put("errorCount", 1);
            errorResponse.put("errors", List.of(e.getMessage()));
            errorResponse.put("success", false);
            errorResponse.put("message", "Erreur lors de l'exécution du flux");
            errorResponse.put("fluxId", id);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> getFluxStatus(@PathVariable Long id) {
        try {
            Flux flux = fluxService.getFluxById(id);
            Map<String, Object> status = new HashMap<>();
            status.put("id", flux.getIdFlux());
            status.put("nom", flux.getNomFlux());
            status.put("statut", flux.getStatut());
            status.put("validated", flux.isValidated());
            status.put("archived", flux.isArchived());
            status.put("cancelled", flux.isCancelled());
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/test-connection")
    public ResponseEntity<Map<String, Object>> testFluxConnection(@PathVariable Long id) {
        try {
            Flux flux = fluxService.getFluxById(id);
            Map<String, Object> result = new HashMap<>();
            
            // Test de connexion source
            boolean sourceConnected = false;
            String sourceError = null;
            if (flux.getSourceConnecteur() != null) {
                try {
                    sourceConnected = connecteurIntegrationService.testConnection(flux.getSourceConnecteur());
                } catch (Exception e) {
                    sourceError = e.getMessage();
                }
            } else {
                sourceError = "Aucun connecteur source configuré";
            }
            result.put("sourceConnected", sourceConnected);
            if (sourceError != null) {
                result.put("sourceError", sourceError);
            }
            
            // Test de connexion destination
            boolean destinationConnected = false;
            String destinationError = null;
            if (flux.getDestinationConnecteur() != null) {
                try {
                    destinationConnected = connecteurIntegrationService.testConnection(flux.getDestinationConnecteur());
                } catch (Exception e) {
                    destinationError = e.getMessage();
                }
            } else {
                destinationError = "Aucun connecteur destination configuré";
            }
            result.put("destinationConnected", destinationConnected);
            if (destinationError != null) {
                result.put("destinationError", destinationError);
            }
            
            result.put("overallStatus", sourceConnected && destinationConnected ? "OK" : "ERROR");
            result.put("message", "Test de connexion effectué");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("overallStatus", "ERROR");
            error.put("message", "Erreur lors du test: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
