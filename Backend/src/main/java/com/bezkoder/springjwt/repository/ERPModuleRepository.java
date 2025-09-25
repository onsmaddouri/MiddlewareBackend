package com.bezkoder.springjwt.repository;

import com.bezkoder.springjwt.models.ERPModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ERPModuleRepository extends JpaRepository<ERPModule, Long> {
    
    List<ERPModule> findByErpId(Long erpId);
    
    List<ERPModule> findByErpIdAndActifTrue(Long erpId);
    
    List<ERPModule> findByTypeModule(String typeModule);
    
    List<ERPModule> findByTypeModuleAndActifTrue(String typeModule);
    
    List<ERPModule> findByNomContainingIgnoreCase(String nom);
    
    List<ERPModule> findByNomContainingIgnoreCaseAndActifTrue(String nom);
    
    long countByErpId(Long erpId);
    
    long countByErpIdAndActifTrue(Long erpId);
    
    boolean existsByNomAndErpId(String nom, Long erpId);
    
    Optional<ERPModule> findByNomAndErpId(String nom, Long erpId);
    
    @Query("SELECT em FROM ERPModule em WHERE em.fluxSource IS NOT EMPTY OR em.fluxDestination IS NOT EMPTY")
    List<ERPModule> findModulesWithFlux();
    
    @Query("SELECT em FROM ERPModule em WHERE em.fluxSource IS EMPTY AND em.fluxDestination IS EMPTY")
    List<ERPModule> findModulesWithoutFlux();
    
}
