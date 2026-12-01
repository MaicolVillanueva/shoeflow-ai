package com.shoeflow.shoeflow_ai.controller;

import com.shoeflow.shoeflow_ai.entity.InventarioProducto;
import com.shoeflow.shoeflow_ai.service.CatalogoService;
import com.shoeflow.shoeflow_ai.service.PedidoService;
import com.shoeflow.shoeflow_ai.service.VentaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AuthController {

    private final CatalogoService catalogoService;
    private final PedidoService pedidoService;
    private final VentaService ventaService;

    public AuthController(CatalogoService catalogoService,
                          PedidoService pedidoService,
                          VentaService ventaService) {
        this.catalogoService = catalogoService;
        this.pedidoService = pedidoService;
        this.ventaService = ventaService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        List<InventarioProducto> inventarios = catalogoService.listarInventario();
        int paresEnStock = inventarios.stream().mapToInt(InventarioProducto::getStockActual).sum();
        long alertasStockBajo = inventarios.stream()
                .filter(i -> i.getStockActual() <= i.getStockMinimo()).count();

        long pedidosPendientes = pedidoService.listarPedidos().stream()
                .filter(p -> !"ENTREGADO".equals(p.getEstado()) && !"CANCELADO".equals(p.getEstado()))
                .count();

        model.addAttribute("totalVendido", ventaService.calcularTotalVendido());
        model.addAttribute("totalPorCobrar", ventaService.calcularTotalPorCobrar());
        model.addAttribute("paresEnStock", paresEnStock);
        model.addAttribute("alertasStockBajo", alertasStockBajo);
        model.addAttribute("pedidosPendientes", pedidosPendientes);
        model.addAttribute("ventasConSaldo", ventaService.listarVentasConSaldo().size());
        return "dashboard";
    }
}