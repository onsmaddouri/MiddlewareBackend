package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.ERPModule;
import com.bezkoder.springjwt.repository.ERPModuleRepository;
import com.bezkoder.springjwt.repository.ERPRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ERPModuleService {
    
    @Autowired
    private ERPModuleRepository erpModuleRepository;
    
    @Autowired
    private ERPRepository erpRepository;
    
    // CRUD des modules ERP
    public ERPModule createERPModule(ERPModule module) {
        // Vérifier que l'ERP existe
        if (module.getErp() != null && module.getErp().getId() != null) {
            if (!erpRepository.existsById(module.getErp().getId())) {
                throw new RuntimeException("ERP non trouvé avec l'ID: " + module.getErp().getId());
            }
        }
        
        // Vérifier l'unicité du nom dans l'ERP
        if (module.getErp() != null && module.getErp().getId() != null) {
            if (erpModuleRepository.existsByNomAndErpId(module.getNom(), module.getErp().getId())) {
                throw new RuntimeException("Un module avec ce nom existe déjà dans cet ERP");
            }
        }
        
        return erpModuleRepository.save(module);
    }
    
    public ERPModule updateERPModule(Long id, ERPModule module) {
        Optional<ERPModule> existingModule = erpModuleRepository.findById(id);
        if (existingModule.isPresent()) {
            ERPModule moduleToUpdate = existingModule.get();
            
            // Mettre à jour les champs
            moduleToUpdate.setNom(module.getNom());
            moduleToUpdate.setDescription(module.getDescription());
            moduleToUpdate.setTypeModule(module.getTypeModule());
            moduleToUpdate.setSchema(module.getSchema());
            moduleToUpdate.setEndpoints(module.getEndpoints());
            moduleToUpdate.setConfiguration(module.getConfiguration());
            moduleToUpdate.setActif(module.getActif());
            
            return erpModuleRepository.save(moduleToUpdate);
        } else {
            throw new RuntimeException("Module ERP non trouvé avec l'ID: " + id);
        }
    }
    
    public void deleteERPModule(Long id) {
        if (erpModuleRepository.existsById(id)) {
            erpModuleRepository.deleteById(id);
        } else {
            throw new RuntimeException("Module ERP non trouvé avec l'ID: " + id);
        }
    }
    
    public List<ERPModule> getAllERPModules() {
        return erpModuleRepository.findAll();
    }
    
    public ERPModule getERPModuleById(Long id) {
        Optional<ERPModule> module = erpModuleRepository.findById(id);
        if (module.isPresent()) {
            return module.get();
        } else {
            throw new RuntimeException("Module ERP non trouvé avec l'ID: " + id);
        }
    }
    
    // Méthodes spécialisées
    public List<ERPModule> getModulesByERP(Long erpId) {
        return erpModuleRepository.findByErpId(erpId);
    }
    
    public List<ERPModule> getActiveModulesByERP(Long erpId) {
        return erpModuleRepository.findByErpIdAndActifTrue(erpId);
    }
    
    public List<ERPModule> getModulesByType(String typeModule) {
        return erpModuleRepository.findByTypeModule(typeModule);
    }
    
    public List<ERPModule> getActiveModulesByType(String typeModule) {
        return erpModuleRepository.findByTypeModuleAndActifTrue(typeModule);
    }
    
    public List<ERPModule> searchModulesByName(String nom) {
        return erpModuleRepository.findByNomContainingIgnoreCase(nom);
    }
    
    public List<ERPModule> searchActiveModulesByName(String nom) {
        return erpModuleRepository.findByNomContainingIgnoreCaseAndActifTrue(nom);
    }
    
    public long countModulesByERP(Long erpId) {
        return erpModuleRepository.countByErpId(erpId);
    }
    
    public long countActiveModulesByERP(Long erpId) {
        return erpModuleRepository.countByErpIdAndActifTrue(erpId);
    }
    
    public List<ERPModule> getModulesWithFlux() {
        return erpModuleRepository.findModulesWithFlux();
    }
    
    public List<ERPModule> getModulesWithoutFlux() {
        return erpModuleRepository.findModulesWithoutFlux();
    }
    
    
    // Découverte automatique des modules (simulation)
    public List<ERPModule> discoverModulesFromERP(Long erpId) {
        // Cette méthode simule la découverte automatique des modules
        // Dans une vraie implémentation, elle ferait appel à l'API de l'ERP
        
        // Vérifier que l'ERP existe
        if (!erpRepository.existsById(erpId)) {
            throw new RuntimeException("ERP non trouvé avec l'ID: " + erpId);
        }
        
        // Modules par défaut à découvrir
        List<ERPModule> modulesDecouverts = List.of(
            new ERPModule("Module Ventes", "Gestion des ventes et commandes", "SALES"),
            new ERPModule("Module Achats", "Gestion des achats et fournisseurs", "PURCHASE"),
            new ERPModule("Module Stock", "Gestion de l'inventaire", "INVENTORY"),
            new ERPModule("Module Comptabilité", "Gestion comptable", "ACCOUNTING"),
            new ERPModule("Module RH", "Gestion des ressources humaines", "HR")
        );
        
        // Associer les modules à l'ERP
        modulesDecouverts.forEach(module -> {
            module.setErp(erpRepository.findById(erpId).orElse(null));
        });
        
        return modulesDecouverts;
    }
    
    // Test de connexion aux modules (simulation)
    public boolean testModuleConnection(Long moduleId) {
        // Cette méthode simule le test de connexion
        // Dans une vraie implémentation, elle testerait la connexion au module
        
        if (!erpModuleRepository.existsById(moduleId)) {
            throw new RuntimeException("Module ERP non trouvé avec l'ID: " + moduleId);
        }
        
        // Simulation d'un test de connexion réussi
        return true;
    }
    
    // Récupération du schéma de données (simulation)
    public String getModuleSchema(Long moduleId) {
        if (!erpModuleRepository.existsById(moduleId)) {
            throw new RuntimeException("Module ERP non trouvé avec l'ID: " + moduleId);
        }
        
        // Simulation d'un schéma de données
        return """
            {
                "fields": {
                    "id": "Integer",
                    "nom": "String",
                    "email": "String",
                    "telephone": "String",
                    "adresse": "String",
                    "ville": "String",
                    "code_postal": "String",
                    "date_creation": "DateTime",
                    "actif": "Boolean"
                },
                "required": ["nom", "email"],
                "unique": ["email"]
            }
            """;
    }
}
