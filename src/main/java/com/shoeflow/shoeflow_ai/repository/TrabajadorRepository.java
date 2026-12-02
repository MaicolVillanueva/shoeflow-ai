package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.Trabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Integer> {
    Optional<Trabajador> findByNumeroDocumento(String numeroDocumento);
    List<Trabajador> findByEstadoTrueOrderByApellidosAscNombresAsc();
    List<Trabajador> findAllByOrderByEstadoDescApellidosAscNombresAsc();
}