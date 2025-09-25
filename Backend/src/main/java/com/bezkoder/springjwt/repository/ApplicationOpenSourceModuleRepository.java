package com.bezkoder.springjwt.repository;

import com.bezkoder.springjwt.models.ApplicationOpenSourceModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationOpenSourceModuleRepository extends JpaRepository<ApplicationOpenSourceModule, Long> {
    
    List<ApplicationOpenSourceModule> findByApplicationOpenSourceId(Long applicationOpenSourceId);
    
    List<ApplicationOpenSourceModule> findByApplicationOpenSourceIdAndActifTrue(Long applicationOpenSourceId);
    
    List<ApplicationOpenSourceModule> findByTypeModule(String typeModule);
    
    List<ApplicationOpenSourceModule> findByTypeModuleAndActifTrue(String typeModule);
    
    List<ApplicationOpenSourceModule> findByNomContainingIgnoreCase(String nom);
    
    List<ApplicationOpenSourceModule> findByNomContainingIgnoreCaseAndActifTrue(String nom);
    
    long countByApplicationOpenSourceId(Long applicationOpenSourceId);
    
    long countByApplicationOpenSourceIdAndActifTrue(Long applicationOpenSourceId);
    
    boolean existsByNomAndApplicationOpenSourceId(String nom, Long applicationOpenSourceId);
    
    Optional<ApplicationOpenSourceModule> findByNomAndApplicationOpenSourceId(String nom, Long applicationOpenSourceId);
    
    @Query("SELECT aosm FROM ApplicationOpenSourceModule aosm WHERE aosm.fluxSource IS NOT EMPTY OR aosm.fluxDestination IS NOT EMPTY")
    List<ApplicationOpenSourceModule> findModulesWithFlux();
    
    @Query("SELECT aosm FROM ApplicationOpenSourceModule aosm WHERE aosm.fluxSource IS EMPTY AND aosm.fluxDestination IS EMPTY")
    List<ApplicationOpenSourceModule> findModulesWithoutFlux();
    
    
}
