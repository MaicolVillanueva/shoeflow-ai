package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Integer> {
    boolean existsByCodigo(String codigo);
    List<Venta> findByEstadoOrderByFechaDesc(String estado);
    List<Venta> findByClienteIdClienteAndEstadoOrderByFechaDesc(Integer idCliente, String estado);
}