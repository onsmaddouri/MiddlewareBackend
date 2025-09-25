package com.bezkoder.springjwt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "application_open_source_modules")
public class ApplicationOpenSourceModule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(max = 100)
    @Column(name = "nom")
    private String nom;
    
    @Size(max = 500)
    @Column(name = "description")
    private String description;
    
    @NotBlank
    @Size(max = 50)
    @Column(name = "type_module")
    private String typeModule; // "PARTNERS", "PRODUCTS", "SALES", "PURCHASE"
    
    @Column(name = "`schema`", columnDefinition = "TEXT")
    private String schema; // JSON avec structure des données
    
    @Column(name = "endpoints", columnDefinition = "TEXT")
    private String endpoints; // JSON avec endpoints disponibles
    
    @Column(name = "configuration", columnDefinition = "TEXT")
    private String configuration; // JSON avec config spécifique
    
    @Column(name = "actif")
    private Boolean actif = true;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    @Column(name = "date_modification")
    private LocalDateTime dateModification;
    
    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_open_source_id")
    @JsonIgnore
    private ApplicationOpenSource applicationOpenSource;
    
    @OneToMany(mappedBy = "sourceAppModule", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Flux> fluxSource = new HashSet<>();
    
    @OneToMany(mappedBy = "destinationAppModule", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Flux> fluxDestination = new HashSet<>();
    
    // Constructeurs
    public ApplicationOpenSourceModule() {
        this.dateCreation = LocalDateTime.now();
        this.dateModification = LocalDateTime.now();
    }
    
    public ApplicationOpenSourceModule(String nom, String description, String typeModule) {
        this();
        this.nom = nom;
        this.description = description;
        this.typeModule = typeModule;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
        this.dateModification = LocalDateTime.now();
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
        this.dateModification = LocalDateTime.now();
    }
    
    public String getTypeModule() {
        return typeModule;
    }
    
    public void setTypeModule(String typeModule) {
        this.typeModule = typeModule;
        this.dateModification = LocalDateTime.now();
    }
    
    public String getSchema() {
        return schema;
    }
    
    public void setSchema(String schema) {
        this.schema = schema;
        this.dateModification = LocalDateTime.now();
    }
    
    public String getEndpoints() {
        return endpoints;
    }
    
    public void setEndpoints(String endpoints) {
        this.endpoints = endpoints;
        this.dateModification = LocalDateTime.now();
    }
    
    public String getConfiguration() {
        return configuration;
    }
    
    public void setConfiguration(String configuration) {
        this.configuration = configuration;
        this.dateModification = LocalDateTime.now();
    }
    
    public Boolean getActif() {
        return actif;
    }
    
    public void setActif(Boolean actif) {
        this.actif = actif;
        this.dateModification = LocalDateTime.now();
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public LocalDateTime getDateModification() {
        return dateModification;
    }
    
    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }
    
    public ApplicationOpenSource getApplicationOpenSource() {
        return applicationOpenSource;
    }
    
    public void setApplicationOpenSource(ApplicationOpenSource applicationOpenSource) {
        this.applicationOpenSource = applicationOpenSource;
    }
    
    public Set<Flux> getFluxSource() {
        return fluxSource;
    }
    
    public void setFluxSource(Set<Flux> fluxSource) {
        this.fluxSource = fluxSource;
    }
    
    public Set<Flux> getFluxDestination() {
        return fluxDestination;
    }
    
    public void setFluxDestination(Set<Flux> fluxDestination) {
        this.fluxDestination = fluxDestination;
    }
}
