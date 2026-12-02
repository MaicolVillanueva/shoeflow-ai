package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.UnidadMedida;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UnidadMedidaRepository extends JpaRepository<UnidadMedida, Integer> {
    List<UnidadMedida> findByEstadoTrueOrderByNombreAsc();
}