package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.Modelo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ModeloRepository extends JpaRepository<Modelo, Integer> {
    boolean existsByCodigoIgnoreCase(String codigo);
    List<Modelo> findByEstadoTrueOrderByNombreAsc();
}