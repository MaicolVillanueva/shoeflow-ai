package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.RecepcionCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecepcionCompraRepository extends JpaRepository<RecepcionCompra, Integer> {
    List<RecepcionCompra> findTop25ByOrderByFechaRecepcionDesc();
}