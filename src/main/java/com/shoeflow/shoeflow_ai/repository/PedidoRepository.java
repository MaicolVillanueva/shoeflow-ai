package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    boolean existsByCodigo(String codigo);
    List<Pedido> findAllByOrderByFechaPedidoDesc();
}