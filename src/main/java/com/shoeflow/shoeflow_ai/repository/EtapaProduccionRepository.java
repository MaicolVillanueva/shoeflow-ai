package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.EtapaProduccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EtapaProduccionRepository extends JpaRepository<EtapaProduccion, Integer> {
    List<EtapaProduccion> findByEstadoTrueOrderByOrdenAsc();
}