package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.TipoDefecto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TipoDefectoRepository extends JpaRepository<TipoDefecto, Integer> {
    List<TipoDefecto> findByEstadoTrueOrderByNombreAsc();
}