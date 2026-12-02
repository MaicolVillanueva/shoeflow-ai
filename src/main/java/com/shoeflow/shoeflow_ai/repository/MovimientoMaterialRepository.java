package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.MovimientoMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoMaterialRepository extends JpaRepository<MovimientoMaterial, Long> {
    List<MovimientoMaterial> findTop30ByOrderByFechaDesc();
}