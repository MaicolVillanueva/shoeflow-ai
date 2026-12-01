package com.shoeflow.shoeflow_ai.service;

import com.shoeflow.shoeflow_ai.entity.Cliente;
import com.shoeflow.shoeflow_ai.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepo;

    public ClienteService(ClienteRepository clienteRepo) {
        this.clienteRepo = clienteRepo;
    }

    public List<Cliente> listarTodos() {
        return clienteRepo.findAllByOrderByEstadoDescNombreRazonSocialAsc();
    }

    public List<Cliente> listarActivos() {
        return clienteRepo.findByEstadoTrueOrderByNombreRazonSocialAsc();
    }

    public Optional<Cliente> buscarPorId(Integer id) {
        return clienteRepo.findById(id);
    }

    @Transactional
    public void guardarCliente(Integer idCliente, String tipoDocumento, String numeroDocumento,
                               String nombreRazonSocial, String telefono, String correo,
                               String direccion, BigDecimal limiteCredito, Integer diasCredito) {
        String docLimpio = numeroDocumento.trim();
        BigDecimal limite = limiteCredito != null ? limiteCredito : BigDecimal.ZERO;
        int dias = diasCredito != null ? diasCredito : 0;

        if (limite.compareTo(BigDecimal.ZERO) < 0 || dias < 0) {
            throw new IllegalArgumentException("El límite y los días de crédito no pueden ser negativos.");
        }

        Optional<Cliente> existente = clienteRepo.findByNumeroDocumento(docLimpio);
        if (existente.isPresent() && !existente.get().getIdCliente().equals(idCliente)) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el documento " + docLimpio);
        }

        Cliente cliente = (idCliente != null)
                ? clienteRepo.findById(idCliente)
                    .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."))
                : new Cliente();

        cliente.setTipoDocumento(tipoDocumento.trim().toUpperCase());
        cliente.setNumeroDocumento(docLimpio);
        cliente.setNombreRazonSocial(nombreRazonSocial.trim());
        cliente.setTelefono(telefono != null && !telefono.isBlank() ? telefono.trim() : null);
        cliente.setCorreo(correo != null && !correo.isBlank() ? correo.trim() : null);
        cliente.setDireccion(direccion != null && !direccion.isBlank() ? direccion.trim() : null);
        cliente.setLimiteCredito(limite);
        cliente.setDiasCredito(dias);

        clienteRepo.save(cliente);
    }

    @Transactional
    public void cambiarEstado(Integer idCliente) {
        Cliente cliente = clienteRepo.findById(idCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));
        cliente.setEstado(!Boolean.TRUE.equals(cliente.getEstado()));
        clienteRepo.save(cliente);
    }
}