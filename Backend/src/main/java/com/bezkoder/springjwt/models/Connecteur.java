package com.bezkoder.springjwt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
public class Connecteur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    
    @Enumerated(EnumType.STRING)
    private TypeConnecteur type;
    
    private String configuration;
    private String statut;
    
    // Configuration de connexion
    private String urlEndpoint;
    private String protocole; 
    private String authentification; 
    private String credentials; 
    
    // Paramètres de performance
    private Integer timeout;
    private Integer maxRetries;
    private Boolean actif;
    
    // Métadonnées
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    private String versionConnecteur;
    
    // Relations
    @ManyToOne
    private ApplicationOpenSource applicationOpenSource;

    @ManyToOne
    private ERP erp;

    @OneToMany(mappedBy = "sourceConnecteur", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<Flux> fluxSource = new HashSet<>();
    
    @OneToMany(mappedBy = "destinationConnecteur", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<Flux> fluxDestination = new HashSet<>();
    

    @PrePersist
    protected void onCreate() {
        this.dateCreation = LocalDateTime.now();
        this.dateModification = LocalDateTime.now();
        if (this.actif == null) {
            this.actif = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.dateModification = LocalDateTime.now();
    }
}
