package com.shoeflow.shoeflow_ai.controller;

import com.shoeflow.shoeflow_ai.service.CatalogoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/catalogo")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    public String verCatalogo(Model model) {
        model.addAttribute("modelos", catalogoService.listarModelosActivos());
        model.addAttribute("tallas", catalogoService.listarTallasActivas());
        model.addAttribute("colores", catalogoService.listarColoresActivos());
        model.addAttribute("inventarios", catalogoService.listarInventario());
        model.addAttribute("matrices", catalogoService.construirMatricesPorModelo());
        model.addAttribute("movimientos", catalogoService.listarUltimosMovimientos());
        return "catalogo";
    }

    @PostMapping("/tallas")
    public String crearTallas(@RequestParam(required = false) String nombre,
                              @RequestParam(required = false) Integer rangoDesde,
                              @RequestParam(required = false) Integer rangoHasta,
                              RedirectAttributes ra) {
        try {
            String msg = catalogoService.crearTallas(nombre, rangoDesde, rangoHasta);
            ra.addFlashAttribute("exito", msg);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/catalogo";
    }

    @PostMapping("/colores")
    public String crearColor(@RequestParam String nombre,
                             @RequestParam(defaultValue = "1") Integer cantidadTonos,
                             @RequestParam(defaultValue = "#000000") String hex1,
                             @RequestParam(required = false) String hex2,
                             @RequestParam(required = false) String hex3,
                             RedirectAttributes ra) {
        try {
            catalogoService.crearColor(nombre, cantidadTonos, hex1, hex2, hex3);
            ra.addFlashAttribute("exito", "Color registrado correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/catalogo";
    }

    @PostMapping("/modelos")
    public String crearModelo(@RequestParam String codigo,
                              @RequestParam String nombre,
                              @RequestParam(required = false) String descripcion,
                              @RequestParam BigDecimal precioBase,
                              @RequestParam(required = false) MultipartFile imagen,
                              RedirectAttributes ra) {
        try {
            catalogoService.crearModelo(codigo, nombre, descripcion, precioBase, imagen);
            ra.addFlashAttribute("exito", "Modelo registrado correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/catalogo";
    }

    @PostMapping("/variantes")
    public String crearVariantes(@RequestParam Integer idModelo,
                                 @RequestParam(name = "tallaIds", required = false) List<Integer> tallaIds,
                                 @RequestParam Integer idColor,
                                 @RequestParam(required = false) String codigoSku,
                                 @RequestParam(required = false) BigDecimal precioVenta,
                                 @RequestParam(defaultValue = "5") Integer stockMinimo,
                                 @RequestParam(defaultValue = "0") Integer stockInicial,
                                 @RequestParam(required = false) MultipartFile imagen,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        try {
            String usuario = auth != null ? auth.getName() : null;
            String msg = catalogoService.crearVariantes(
                    idModelo, tallaIds, idColor, codigoSku, precioVenta, stockMinimo, stockInicial, imagen, usuario);
            ra.addFlashAttribute("exito", msg);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/catalogo";
    }

    @PostMapping("/movimientos")
    public String registrarMovimiento(@RequestParam Integer idVariante,
                                      @RequestParam String tipoMovimiento,
                                      @RequestParam Integer cantidad,
                                      @RequestParam(required = false) String motivo,
                                      Authentication auth,
                                      RedirectAttributes ra) {
        try {
            catalogoService.registrarMovimiento(idVariante, tipoMovimiento, cantidad, motivo, auth.getName());
            ra.addFlashAttribute("exito", "Stock actualizado y movimiento registrado.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/catalogo";
    }
}