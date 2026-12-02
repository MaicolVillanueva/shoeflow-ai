package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.OrdenProduccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrdenProduccionRepository extends JpaRepository<OrdenProduccion, Integer> {
    List<OrdenProduccion> findAllByOrderByFechaCreacionDesc();
    Optional<OrdenProduccion> findTopByOrderByIdOrdenProduccionDesc();
}