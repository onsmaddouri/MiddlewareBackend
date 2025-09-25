package com.bezkoder.springjwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bezkoder.springjwt.models.Connecteur;
import com.bezkoder.springjwt.models.TypeConnecteur;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConnecteurRepository extends JpaRepository<Connecteur, Long> {
    List<Connecteur> findByType(TypeConnecteur type);
    List<Connecteur> findByActifTrue();
    Optional<Connecteur> findByNom(String nom);
}
