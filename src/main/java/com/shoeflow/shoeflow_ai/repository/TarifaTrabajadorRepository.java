package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.TarifaTrabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TarifaTrabajadorRepository extends JpaRepository<TarifaTrabajador, Integer> {
    List<TarifaTrabajador> findByEstadoTrueOrderByTrabajadorApellidosAsc();
    List<TarifaTrabajador> findAllByOrderByEstadoDescFechaInicioDesc();
    List<TarifaTrabajador> findByTrabajadorIdTrabajadorAndEstadoTrue(Integer idTrabajador);
}