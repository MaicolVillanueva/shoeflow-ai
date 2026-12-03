package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.Talla;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TallaRepository extends JpaRepository<Talla, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    Optional<Talla> findTopByOrderByOrdenDesc();
    List<Talla> findByEstadoTrueOrderByOrdenAsc();
}