package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.ApplicationOpenSourceModule;
import com.bezkoder.springjwt.repository.ApplicationOpenSourceModuleRepository;
import com.bezkoder.springjwt.repository.ApplicationOpenSourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ApplicationOpenSourceModuleService {
    
    @Autowired
    private ApplicationOpenSourceModuleRepository applicationOpenSourceModuleRepository;
    
    @Autowired
    private ApplicationOpenSourceRepository applicationOpenSourceRepository;
    
    // CRUD des modules d'applications open source
    public ApplicationOpenSourceModule createModule(ApplicationOpenSourceModule module) {
        // Vérifier que l'application open source existe
        if (module.getApplicationOpenSource() != null && module.getApplicationOpenSource().getId() != null) {
            if (!applicationOpenSourceRepository.existsById(module.getApplicationOpenSource().getId())) {
                throw new RuntimeException("Application Open Source non trouvée avec l'ID: " + module.getApplicationOpenSource().getId());
            }
        }
        
        // Vérifier l'unicité du nom dans l'application
        if (module.getApplicationOpenSource() != null && module.getApplicationOpenSource().getId() != null) {
            if (applicationOpenSourceModuleRepository.existsByNomAndApplicationOpenSourceId(module.getNom(), module.getApplicationOpenSource().getId())) {
                throw new RuntimeException("Un module avec ce nom existe déjà dans cette application");
            }
        }
        
        return applicationOpenSourceModuleRepository.save(module);
    }
    
    public ApplicationOpenSourceModule updateModule(Long id, ApplicationOpenSourceModule module) {
        Optional<ApplicationOpenSourceModule> existingModule = applicationOpenSourceModuleRepository.findById(id);
        if (existingModule.isPresent()) {
            ApplicationOpenSourceModule moduleToUpdate = existingModule.get();
            
            // Mettre à jour les champs
            moduleToUpdate.setNom(module.getNom());
            moduleToUpdate.setDescription(module.getDescription());
            moduleToUpdate.setTypeModule(module.getTypeModule());
            moduleToUpdate.setSchema(module.getSchema());
            moduleToUpdate.setEndpoints(module.getEndpoints());
            moduleToUpdate.setConfiguration(module.getConfiguration());
            moduleToUpdate.setActif(module.getActif());
            
            return applicationOpenSourceModuleRepository.save(moduleToUpdate);
        } else {
            throw new RuntimeException("Module Application Open Source non trouvé avec l'ID: " + id);
        }
    }
    
    public void deleteModule(Long id) {
        if (applicationOpenSourceModuleRepository.existsById(id)) {
            applicationOpenSourceModuleRepository.deleteById(id);
        } else {
            throw new RuntimeException("Module Application Open Source non trouvé avec l'ID: " + id);
        }
    }
    
    public List<ApplicationOpenSourceModule> getAllModules() {
        return applicationOpenSourceModuleRepository.findAll();
    }
    
    public ApplicationOpenSourceModule getModuleById(Long id) {
        Optional<ApplicationOpenSourceModule> module = applicationOpenSourceModuleRepository.findById(id);
        if (module.isPresent()) {
            return module.get();
        } else {
            throw new RuntimeException("Module Application Open Source non trouvé avec l'ID: " + id);
        }
    }
    
    // Méthodes spécialisées
    public List<ApplicationOpenSourceModule> getModulesByApplication(Long applicationId) {
        return applicationOpenSourceModuleRepository.findByApplicationOpenSourceId(applicationId);
    }
    
    public List<ApplicationOpenSourceModule> getActiveModulesByApplication(Long applicationId) {
        return applicationOpenSourceModuleRepository.findByApplicationOpenSourceIdAndActifTrue(applicationId);
    }
    
    public List<ApplicationOpenSourceModule> getModulesByType(String typeModule) {
        return applicationOpenSourceModuleRepository.findByTypeModule(typeModule);
    }
    
    public List<ApplicationOpenSourceModule> getActiveModulesByType(String typeModule) {
        return applicationOpenSourceModuleRepository.findByTypeModuleAndActifTrue(typeModule);
    }
    
    public List<ApplicationOpenSourceModule> searchModulesByName(String nom) {
        return applicationOpenSourceModuleRepository.findByNomContainingIgnoreCase(nom);
    }
    
    public List<ApplicationOpenSourceModule> searchActiveModulesByName(String nom) {
        return applicationOpenSourceModuleRepository.findByNomContainingIgnoreCaseAndActifTrue(nom);
    }
    
    public long countModulesByApplication(Long applicationId) {
        return applicationOpenSourceModuleRepository.countByApplicationOpenSourceId(applicationId);
    }
    
    public long countActiveModulesByApplication(Long applicationId) {
        return applicationOpenSourceModuleRepository.countByApplicationOpenSourceIdAndActifTrue(applicationId);
    }
    
    public List<ApplicationOpenSourceModule> getModulesWithFlux() {
        return applicationOpenSourceModuleRepository.findModulesWithFlux();
    }
    
    public List<ApplicationOpenSourceModule> getModulesWithoutFlux() {
        return applicationOpenSourceModuleRepository.findModulesWithoutFlux();
    }
    
    
    
    // Découverte automatique des modules (simulation)
    public List<ApplicationOpenSourceModule> discoverModulesFromApp(Long appId) {
        // Cette méthode simule la découverte automatique des modules
        // Dans une vraie implémentation, elle ferait appel à l'API de l'application
        
        // Vérifier que l'application existe
        if (!applicationOpenSourceRepository.existsById(appId)) {
            throw new RuntimeException("Application Open Source non trouvée avec l'ID: " + appId);
        }
        
        // Récupérer l'application pour déterminer le type de modules à découvrir
        var app = applicationOpenSourceRepository.findById(appId).orElse(null);
        if (app == null) {
            throw new RuntimeException("Application Open Source non trouvée avec l'ID: " + appId);
        }
        
        List<ApplicationOpenSourceModule> modulesDecouverts;
        
        // Modules selon le type d'application
        if ("ODOO".equalsIgnoreCase(app.getNom())) {
            modulesDecouverts = List.of(
                new ApplicationOpenSourceModule("Partners", "Gestion des partenaires (clients/fournisseurs)", "PARTNERS"),
                new ApplicationOpenSourceModule("Products", "Gestion des produits", "PRODUCTS"),
                new ApplicationOpenSourceModule("Sales", "Gestion des ventes", "SALES"),
                new ApplicationOpenSourceModule("Purchase", "Gestion des achats", "PURCHASE"),
                new ApplicationOpenSourceModule("Inventory", "Gestion de l'inventaire", "INVENTORY"),
                new ApplicationOpenSourceModule("Accounting", "Gestion comptable", "ACCOUNTING")
            );
        } else if ("ERP_NEXT".equalsIgnoreCase(app.getNom())) {
            modulesDecouverts = List.of(
                new ApplicationOpenSourceModule("Customer", "Gestion des clients", "CUSTOMER"),
                new ApplicationOpenSourceModule("Item", "Gestion des articles", "ITEM"),
                new ApplicationOpenSourceModule("Sales Invoice", "Facturation des ventes", "SALES_INVOICE"),
                new ApplicationOpenSourceModule("Purchase Invoice", "Facturation des achats", "PURCHASE_INVOICE"),
                new ApplicationOpenSourceModule("Stock Entry", "Mouvements de stock", "STOCK_ENTRY"),
                new ApplicationOpenSourceModule("GL Entry", "Écritures comptables", "GL_ENTRY")
            );
        } else {
            // Modules génériques pour autres applications
            modulesDecouverts = List.of(
                new ApplicationOpenSourceModule("Contacts", "Gestion des contacts", "CONTACTS"),
                new ApplicationOpenSourceModule("Products", "Gestion des produits", "PRODUCTS"),
                new ApplicationOpenSourceModule("Orders", "Gestion des commandes", "ORDERS"),
                new ApplicationOpenSourceModule("Inventory", "Gestion de l'inventaire", "INVENTORY")
            );
        }
        
        // Associer les modules à l'application
        modulesDecouverts.forEach(module -> {
            module.setApplicationOpenSource(app);
        });
        
        return modulesDecouverts;
    }
    
    // Test de connexion aux modules (simulation)
    public boolean testModuleConnection(Long moduleId) {
        // Cette méthode simule le test de connexion
        // Dans une vraie implémentation, elle testerait la connexion au module
        
        if (!applicationOpenSourceModuleRepository.existsById(moduleId)) {
            throw new RuntimeException("Module Application Open Source non trouvé avec l'ID: " + moduleId);
        }
        
        // Simulation d'un test de connexion réussi
        return true;
    }
    
    // Récupération du schéma de données (simulation)
    public String getModuleSchema(Long moduleId) {
        if (!applicationOpenSourceModuleRepository.existsById(moduleId)) {
            throw new RuntimeException("Module Application Open Source non trouvé avec l'ID: " + moduleId);
        }
        
        // Simulation d'un schéma de données
        return """
            {
                "fields": {
                    "id": "Integer",
                    "name": "Char",
                    "email": "Char",
                    "phone": "Char",
                    "street": "Char",
                    "city": "Char",
                    "zip": "Char",
                    "create_date": "Datetime",
                    "active": "Boolean"
                },
                "required": ["name"],
                "unique": ["email"]
            }
            """;
    }
}
