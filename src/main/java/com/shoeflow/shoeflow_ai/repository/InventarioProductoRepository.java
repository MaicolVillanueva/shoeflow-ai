package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.InventarioProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InventarioProductoRepository extends JpaRepository<InventarioProducto, Integer> {
    Optional<InventarioProducto> findByVarianteIdVariante(Integer idVariante);
    List<InventarioProducto> findAllByOrderByVarianteModeloNombreAscVarianteTallaOrdenAsc();
}