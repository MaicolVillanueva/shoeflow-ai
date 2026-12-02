package com.shoeflow.shoeflow_ai.repository;

import com.shoeflow.shoeflow_ai.entity.ModalidadPago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ModalidadPagoRepository extends JpaRepository<ModalidadPago, Integer> {
    List<ModalidadPago> findByEstadoTrueOrderByIdModalidadAsc();
}