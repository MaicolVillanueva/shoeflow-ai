package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.Color;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ColorRepository extends JpaRepository<Color, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    List<Color> findByEstadoTrueOrderByNombreAsc();
}