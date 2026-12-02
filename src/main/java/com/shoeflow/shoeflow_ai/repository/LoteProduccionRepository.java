package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.LoteProduccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LoteProduccionRepository extends JpaRepository<LoteProduccion, Integer> {
    List<LoteProduccion> findAllByOrderByIdLoteDesc();
    List<LoteProduccion> findByEstadoOrderByIdLoteDesc(String estado);
    Optional<LoteProduccion> findTopByOrderByIdLoteDesc();
}