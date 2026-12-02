package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.PagoTrabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PagoTrabajadorRepository extends JpaRepository<PagoTrabajador, Long> {
    List<PagoTrabajador> findTop30ByOrderByFechaDesc();
    List<PagoTrabajador> findByLiquidacionTrabajadorIdTrabajadorOrderByFechaDesc(Integer idTrabajador);
}