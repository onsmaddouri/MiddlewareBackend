package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.Flux;
import java.util.List;

public interface IFluxService {
    Flux saveFlux(Flux flux);
    List<Flux> getAllFlux();
    Flux getFluxById(Long id);
    void deleteFlux(Long id);
    Flux updateFlux(Long id, Flux fluxDetails);
    long countAllFlux();
    void archiveFlux(Long id, String adminName);
    void validateFlux(Long id, String adminName);
    void cancelFlux(Long id, String adminName);
    void startFlux(Long id, String adminName);
    void unarchiveFlux(Long id, String adminName);
    void unvalidateFlux(Long id, String adminName);
    void uncancelFlux(Long id, String adminName);
}
