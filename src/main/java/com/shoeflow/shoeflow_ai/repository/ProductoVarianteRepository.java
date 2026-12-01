package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.ProductoVariante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoVarianteRepository extends JpaRepository<ProductoVariante, Integer> {
    boolean existsByModeloIdModeloAndTallaIdTallaAndColorIdColor(Integer idModelo, Integer idTalla, Integer idColor);
    boolean existsByCodigoSkuIgnoreCase(String codigoSku);
}