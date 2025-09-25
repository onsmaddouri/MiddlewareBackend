package com.bezkoder.springjwt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
@Getter
@Setter
@Entity
public class Flux {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFlux;
    @Column(unique = true)
    private String nomFlux;
    private String typeFlux;
    @DateTimeFormat
    private LocalDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    private StatutFlux statut;

    private boolean archived;
    private boolean validated;
    private boolean cancelled;

    private String modifiedBy;


    @ManyToOne
    private GenerateurFlux generateurFlux;

    @OneToMany(mappedBy = "flux", cascade = CascadeType.ALL)
    @JsonManagedReference
    private Set<Notification> notifications = new HashSet<>();
    
    @OneToMany(mappedBy = "flux", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<Log> logs = new HashSet<>();

    @OneToMany(mappedBy = "flux", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<GestionErreur> erreurs = new HashSet<>();

    // Relations avec les modules source et destination
    @ManyToOne
    private ERPModule sourceErpModule;
    
    @ManyToOne
    private ApplicationOpenSourceModule sourceAppModule;
    
    @ManyToOne
    private ERPModule destinationErpModule;
    
    @ManyToOne
    private ApplicationOpenSourceModule destinationAppModule;
    
    
    @ManyToOne
    private Connecteur sourceConnecteur;
    
    @ManyToOne
    private Connecteur destinationConnecteur;
    
    
    @Column(columnDefinition = "TEXT")
    private String transformationConfig;


    public Long getIdFlux() {
        return idFlux;
    }

    public void setIdFlux(Long idFlux) {
        this.idFlux = idFlux;
    }

    public String getNomFlux() {
        return nomFlux;
    }

    public void setNomFlux(String nomFlux) {
        this.nomFlux = nomFlux;
    }

    public String getTypeFlux() {
        return typeFlux;
    }

    public void setTypeFlux(String typeFlux) {
        this.typeFlux = typeFlux;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public StatutFlux getStatut() {
        return statut;
    }

    public void setStatut(StatutFlux statut) {
        this.statut = statut;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public boolean isValidated() {
        return validated;
    }

    public void setValidated(boolean validated) {
        this.validated = validated;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public Set<Notification> getNotifications() {
        return notifications;
    }

    public void setNotifications(Set<Notification> notifications) {
        this.notifications = notifications;
    }

    public Set<Log> getLogs() {
        return logs;
    }

    public void setLogs(Set<Log> logs) {
        this.logs = logs;
    }

    public Set<GestionErreur> getErreurs() {
        return erreurs;
    }

    public void setErreurs(Set<GestionErreur> erreurs) {
        this.erreurs = erreurs;
    }

   
    public ERPModule getSourceErpModule() {
        return sourceErpModule;
    }

    public void setSourceErpModule(ERPModule sourceErpModule) {
        this.sourceErpModule = sourceErpModule;
    }

    public ApplicationOpenSourceModule getSourceAppModule() {
        return sourceAppModule;
    }

    public void setSourceAppModule(ApplicationOpenSourceModule sourceAppModule) {
        this.sourceAppModule = sourceAppModule;
    }

    public ERPModule getDestinationErpModule() {
        return destinationErpModule;
    }

    public void setDestinationErpModule(ERPModule destinationErpModule) {
        this.destinationErpModule = destinationErpModule;
    }

    public ApplicationOpenSourceModule getDestinationAppModule() {
        return destinationAppModule;
    }

    public void setDestinationAppModule(ApplicationOpenSourceModule destinationAppModule) {
        this.destinationAppModule = destinationAppModule;
    }

    public Connecteur getSourceConnecteur() {
        return sourceConnecteur;
    }

    public void setSourceConnecteur(Connecteur sourceConnecteur) {
        this.sourceConnecteur = sourceConnecteur;
    }

    public Connecteur getDestinationConnecteur() {
        return destinationConnecteur;
    }

    public void setDestinationConnecteur(Connecteur destinationConnecteur) {
        this.destinationConnecteur = destinationConnecteur;
    }

    public String getTransformationConfig() {
        return transformationConfig;
    }

    public void setTransformationConfig(String transformationConfig) {
        this.transformationConfig = transformationConfig;
    }

    public GenerateurFlux getGenerateurFlux() {
        return generateurFlux;
    }

    public void setGenerateurFlux(GenerateurFlux generateurFlux) {
        this.generateurFlux = generateurFlux;
    }
}
