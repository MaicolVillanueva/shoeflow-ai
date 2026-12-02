package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.RequerimientoMaterialOp;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequerimientoMaterialOpRepository extends JpaRepository<RequerimientoMaterialOp, Long> {
    void deleteByDetalleOpIdDetalleOp(Integer idDetalleOp);
}