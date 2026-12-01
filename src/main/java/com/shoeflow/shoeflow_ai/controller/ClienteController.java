package com.shoeflow.shoeflow_ai.controller;

import com.shoeflow.shoeflow_ai.entity.Cliente;
import com.shoeflow.shoeflow_ai.service.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Integer editar, Model model) {
        model.addAttribute("clientes", clienteService.listarTodos());
        Cliente form = (editar != null)
                ? clienteService.buscarPorId(editar).orElse(new Cliente())
                : new Cliente();
        model.addAttribute("clienteForm", form);
        return "clientes";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Integer idCliente,
                          @RequestParam String tipoDocumento,
                          @RequestParam String numeroDocumento,
                          @RequestParam String nombreRazonSocial,
                          @RequestParam(required = false) String telefono,
                          @RequestParam(required = false) String correo,
                          @RequestParam(required = false) String direccion,
                          @RequestParam(defaultValue = "0") BigDecimal limiteCredito,
                          @RequestParam(defaultValue = "0") Integer diasCredito,
                          RedirectAttributes ra) {
        try {
            clienteService.guardarCliente(idCliente, tipoDocumento, numeroDocumento,
                    nombreRazonSocial, telefono, correo, direccion, limiteCredito, diasCredito);
            ra.addFlashAttribute("exito", idCliente == null
                    ? "Cliente registrado correctamente."
                    : "Cliente actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clientes";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            clienteService.cambiarEstado(id);
            ra.addFlashAttribute("exito", "Estado del cliente actualizado.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clientes";
    }
}