package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.MetaVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MetaVentaRepository extends JpaRepository<MetaVenta, Integer> {
    Optional<MetaVenta> findByAnioAndMes(Integer anio, Integer mes);
    List<MetaVenta> findAllByOrderByAnioDescMesDesc();
}