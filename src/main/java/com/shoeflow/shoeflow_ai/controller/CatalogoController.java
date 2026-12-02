package com.shoeflow.shoeflow_ai.controller;

import com.shoeflow.shoeflow_ai.service.CatalogoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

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
        model.addAttribute("movimientos", catalogoService.listarUltimosMovimientos());
        return "catalogo";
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
    public String crearVariante(@RequestParam Integer idModelo,
                                @RequestParam Integer idTalla,
                                @RequestParam Integer idColor,
                                @RequestParam(required = false) String codigoSku,
                                @RequestParam(required = false) BigDecimal precioVenta,
                                @RequestParam(defaultValue = "5") Integer stockMinimo,
                                @RequestParam(required = false) MultipartFile imagen,
                                RedirectAttributes ra) {
        try {
            catalogoService.crearVariante(idModelo, idTalla, idColor, codigoSku, precioVenta, stockMinimo, imagen);
            ra.addFlashAttribute("exito", "Variante creada y lista en inventario.");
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

    @PostMapping("/variantes/{id}/imagen")
    public String actualizarImagenVariante(@PathVariable Integer id,
                                           @RequestParam MultipartFile imagen,
                                           RedirectAttributes ra) {
        try {
            catalogoService.actualizarImagenVariante(id, imagen);
            ra.addFlashAttribute("exito", "Foto actualizada desde tu dispositivo.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/catalogo";
    }
}