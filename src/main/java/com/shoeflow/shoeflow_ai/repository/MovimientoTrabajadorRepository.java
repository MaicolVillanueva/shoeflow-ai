package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.MovimientoTrabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoTrabajadorRepository extends JpaRepository<MovimientoTrabajador, Long> {
    List<MovimientoTrabajador> findTop30ByOrderByFechaDesc();
    List<MovimientoTrabajador> findByTrabajadorIdTrabajadorOrderByFechaDesc(Integer idTrabajador);
    List<MovimientoTrabajador> findByAplicadoFalseOrderByFechaDesc();
    List<MovimientoTrabajador> findByTrabajadorIdTrabajadorAndAplicadoFalse(Integer idTrabajador);
}