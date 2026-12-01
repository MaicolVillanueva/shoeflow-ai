package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.MovimientoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoProductoRepository extends JpaRepository<MovimientoProducto, Long> {
    List<MovimientoProducto> findTop20ByOrderByFechaDesc();
}