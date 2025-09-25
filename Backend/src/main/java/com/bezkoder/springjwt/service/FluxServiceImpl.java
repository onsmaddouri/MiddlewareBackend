package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.exception.ResourceNotFoundException;
import com.bezkoder.springjwt.models.Flux;
import com.bezkoder.springjwt.models.StatutFlux;
import com.bezkoder.springjwt.models.Connecteur;
import com.bezkoder.springjwt.repository.FluxRepository;
import com.bezkoder.springjwt.validation.FluxValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FluxServiceImpl implements IFluxService {

    @Autowired
    private FluxRepository fluxRepository;
    
    @Autowired
    private FluxValidator fluxValidator;
    
    @Autowired
    private ConnecteurService connecteurService;

    @Transactional
    public Flux saveFlux(Flux flux) {
        // Rechercher les connecteurs par nom si nécessaire
        if (flux.getSourceConnecteur() != null && 
            flux.getSourceConnecteur().getId() == null && 
            flux.getSourceConnecteur().getNom() != null) {
            Connecteur sourceConn = connecteurService.getConnecteurByNom(flux.getSourceConnecteur().getNom());
            flux.setSourceConnecteur(sourceConn);
        }
        
        if (flux.getDestinationConnecteur() != null && 
            flux.getDestinationConnecteur().getId() == null && 
            flux.getDestinationConnecteur().getNom() != null) {
            Connecteur destConn = connecteurService.getConnecteurByNom(flux.getDestinationConnecteur().getNom());
            flux.setDestinationConnecteur(destConn);
        }
        
        // Définir la date de création si elle n'est pas définie
        if (flux.getDateCreation() == null) {
            flux.setDateCreation(LocalDateTime.now());
        }
        
        fluxValidator.validateFlux(flux);
        return fluxRepository.save(flux);
    }

    public List<Flux> getAllFlux() {
        return fluxRepository.findAll();
    }

    public Flux getFluxById(Long id) {
        return fluxRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flux", id));
    }

    @Transactional
    public void deleteFlux(Long id) {
        Flux flux = getFluxById(id); // Vérifie l'existence
        fluxRepository.deleteById(id);
    }

    @Transactional
    public void archiveFlux(Long id, String adminName) {
        Flux flux = getFluxById(id);
        flux.setArchived(true);
        flux.setStatut(calculerStatut(flux.isArchived(), flux.isValidated(), flux.isCancelled()));
        flux.setModifiedBy(adminName);
        fluxRepository.save(flux);
    }

    @Transactional
    public void validateFlux(Long id, String adminName) {
        Flux flux = getFluxById(id);
        flux.setValidated(true);
        flux.setStatut(calculerStatut(flux.isArchived(), flux.isValidated(), flux.isCancelled()));
        flux.setModifiedBy(adminName);
        fluxRepository.save(flux);
    }

    @Transactional
    public void cancelFlux(Long id, String adminName) {
        Flux flux = getFluxById(id);
        flux.setCancelled(true);
        flux.setStatut(calculerStatut(flux.isArchived(), flux.isValidated(), flux.isCancelled()));
        flux.setModifiedBy(adminName);
        fluxRepository.save(flux);
    }

    @Transactional
    public void startFlux(Long id, String adminName) {
        Flux flux = getFluxById(id);
        if (flux.isValidated()) {
            flux.setStatut(calculerStatut(flux.isArchived(), flux.isValidated(), flux.isCancelled()));
            flux.setModifiedBy(adminName);
            fluxRepository.save(flux);
        } else {
            throw new RuntimeException("Le flux doit être validé avant d'être démarré");
        }
    }
    
    @Transactional
    public void unarchiveFlux(Long id, String adminName) {
        Flux flux = getFluxById(id);
        flux.setArchived(false);
        flux.setStatut(calculerStatut(flux.isArchived(), flux.isValidated(), flux.isCancelled()));
        flux.setModifiedBy(adminName);
        fluxRepository.save(flux);
    }

    @Transactional
    public void unvalidateFlux(Long id, String adminName) {
        Flux flux = getFluxById(id);
        flux.setValidated(false);
        flux.setStatut(calculerStatut(flux.isArchived(), flux.isValidated(), flux.isCancelled()));
        flux.setModifiedBy(adminName);
        fluxRepository.save(flux);
    }

    @Transactional
    public void uncancelFlux(Long id, String adminName) {
        Flux flux = getFluxById(id);
        flux.setCancelled(false);
        flux.setStatut(calculerStatut(flux.isArchived(), flux.isValidated(), flux.isCancelled()));
        flux.setModifiedBy(adminName);
        fluxRepository.save(flux);
    }
    private StatutFlux calculerStatut(boolean archived, boolean validated, boolean cancelled) {
        if (archived && validated && cancelled) return StatutFlux.ECHEC;
        if (archived && cancelled) return StatutFlux.ECHEC;
        if (validated && cancelled) return StatutFlux.ECHEC;
        if (archived && validated) return StatutFlux.TERMINE;
        if (archived) return StatutFlux.ARCHIVE;
        if (cancelled) return StatutFlux.ECHEC;
        if (validated) return StatutFlux.EN_COURS;
        return StatutFlux.EN_ATTENTE;
    }
    @Transactional
    public Flux updateFlux(Long id, Flux fluxDetails) {
        Flux flux = getFluxById(id);
        flux.setNomFlux(fluxDetails.getNomFlux());
        flux.setTypeFlux(fluxDetails.getTypeFlux());
        flux.setDateCreation(fluxDetails.getDateCreation());
        flux.setArchived(fluxDetails.isArchived());
        flux.setValidated(fluxDetails.isValidated());
        flux.setCancelled(fluxDetails.isCancelled());
        flux.setModifiedBy(fluxDetails.getModifiedBy());
        flux.setGenerateurFlux(fluxDetails.getGenerateurFlux());
        flux.setSourceErpModule(fluxDetails.getSourceErpModule());
        flux.setSourceAppModule(fluxDetails.getSourceAppModule());
        flux.setDestinationErpModule(fluxDetails.getDestinationErpModule());
        flux.setDestinationAppModule(fluxDetails.getDestinationAppModule());
        flux.setSourceConnecteur(fluxDetails.getSourceConnecteur());
        flux.setDestinationConnecteur(fluxDetails.getDestinationConnecteur());
        flux.setTransformationConfig(fluxDetails.getTransformationConfig());
        flux.setStatut(calculerStatut(
                flux.isArchived(),
                flux.isValidated(),
                flux.isCancelled()
        ));
        return saveFlux(flux);
    }
    public long countAllFlux() {
        return fluxRepository.count();
    }
}
