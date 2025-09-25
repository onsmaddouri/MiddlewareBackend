package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.models.Connecteur;
import com.bezkoder.springjwt.service.ConnecteurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/connecteurs")
@CrossOrigin(origins = "http://localhost:4200")
public class ConnecteurController {

    @Autowired
    private ConnecteurService connecteurService;

    @PostMapping("/add")
    public Connecteur saveConnecteur(@RequestBody Connecteur connecteur) {
        return connecteurService.saveConnecteur(connecteur);
    }

    @GetMapping("/all")
    public List<Connecteur> getAllConnecteurs() {
        return connecteurService.getAllConnecteurs();
    }

    @GetMapping("/{id}")
    public Connecteur getConnecteurById(@PathVariable Long id) {
        return connecteurService.getConnecteurById(id);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteConnecteur(@PathVariable Long id) {
        connecteurService.deleteConnecteur(id);
    }
    @PutMapping("/{id}")
    public Connecteur updateConnecteur(@PathVariable Long id, @RequestBody Connecteur connecteurDetails) {
        return connecteurService.updateConnecteur(id, connecteurDetails);
    }
    @GetMapping("/count")
    public long countAllConnecteurs() {
        return connecteurService.countAllConnecteurs();
    }


    @PostMapping("/{id}/test")
    public ResponseEntity<Map<String, Object>> testConnecteur(@PathVariable Long id) {
        try {
            Connecteur connecteur = connecteurService.getConnecteurById(id);
            boolean isConnected = connecteurService.testConnection(connecteur);
            
            Map<String, Object> result = new HashMap<>();
            result.put("connecteurId", id);
            result.put("connecteurName", connecteur.getNom());
            result.put("connected", isConnected);
            result.put("message", isConnected ? "Connexion réussie" : "Échec de la connexion");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("connected", false);
            error.put("message", "Erreur lors du test: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Connecteur>> getConnecteursByType(@PathVariable String type) {
        try {
            List<Connecteur> connecteurs = connecteurService.getConnecteursByType(type);
            return ResponseEntity.ok(connecteurs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/active")
    public ResponseEntity<List<Connecteur>> getActiveConnecteurs() {
        try {
            List<Connecteur> connecteurs = connecteurService.getActiveConnecteurs();
            return ResponseEntity.ok(connecteurs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<Map<String, Object>> activateConnecteur(@PathVariable Long id) {
        try {
            Connecteur connecteur = connecteurService.getConnecteurById(id);
            connecteur.setActif(true);
            connecteurService.updateConnecteur(id, connecteur);
            
            Map<String, Object> result = new HashMap<>();
            result.put("message", "Connecteur activé avec succès");
            result.put("active", true);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Erreur lors de l'activation: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateConnecteur(@PathVariable Long id) {
        try {
            Connecteur connecteur = connecteurService.getConnecteurById(id);
            connecteur.setActif(false);
            connecteurService.updateConnecteur(id, connecteur);
            
            Map<String, Object> result = new HashMap<>();
            result.put("message", "Connecteur désactivé avec succès");
            result.put("active", false);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Erreur lors de la désactivation: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

}
