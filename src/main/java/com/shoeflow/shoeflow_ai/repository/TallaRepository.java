package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.Talla;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TallaRepository extends JpaRepository<Talla, Integer> {
    List<Talla> findByEstadoTrueOrderByOrdenAsc();
}