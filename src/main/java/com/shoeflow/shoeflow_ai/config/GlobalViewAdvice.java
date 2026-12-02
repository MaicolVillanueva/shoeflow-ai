package com.shoeflow.shoeflow_ai.config;

import com.shoeflow.shoeflow_ai.service.PedidoService;
import com.shoeflow.shoeflow_ai.service.VentaService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalViewAdvice {

    private final PedidoService pedidoService;
    private final VentaService ventaService;

    public GlobalViewAdvice(PedidoService pedidoService, VentaService ventaService) {
        this.pedidoService = pedidoService;
        this.ventaService = ventaService;
    }

    @ModelAttribute("usuarioActual")
    public String usuarioActual(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            return auth.getName();
        }
        return "Administrador";
    }

    @ModelAttribute("badgePedidos")
    public long badgePedidos() {
        return pedidoService.listarPedidos().stream()
                .filter(p -> !"ENTREGADO".equals(p.getEstado()) && !"CANCELADO".equals(p.getEstado()))
                .count();
    }

    @ModelAttribute("badgeDeudas")
    public long badgeDeudas() {
        return ventaService.listarVentasConSaldo().size();
    }
}