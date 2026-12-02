package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.LoteEtapa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoteEtapaRepository extends JpaRepository<LoteEtapa, Long> {
    Optional<LoteEtapa> findFirstByLoteIdLoteAndEstadoOrderByIdLoteEtapaDesc(Integer idLote, String estado);
}