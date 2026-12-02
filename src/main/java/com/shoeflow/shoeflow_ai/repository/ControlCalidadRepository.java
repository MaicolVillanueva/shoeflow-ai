package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.ControlCalidad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ControlCalidadRepository extends JpaRepository<ControlCalidad, Integer> {
    List<ControlCalidad> findTop30ByOrderByFechaDesc();
}