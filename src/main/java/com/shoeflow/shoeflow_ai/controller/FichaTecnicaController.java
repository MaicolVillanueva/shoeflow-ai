package com.shoeflow.shoeflow_ai.controller;

import com.shoeflow.shoeflow_ai.entity.FichaTecnica;
import com.shoeflow.shoeflow_ai.service.CatalogoService;
import com.shoeflow.shoeflow_ai.service.FichaTecnicaService;
import com.shoeflow.shoeflow_ai.service.MaterialService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/fichas")
public class FichaTecnicaController {

    private final FichaTecnicaService fichaService;
    private final CatalogoService catalogoService;
    private final MaterialService materialService;

    public FichaTecnicaController(FichaTecnicaService fichaService,
                                  CatalogoService catalogoService,
                                  MaterialService materialService) {
        this.fichaService = fichaService;
        this.catalogoService = catalogoService;
        this.materialService = materialService;
    }

    @GetMapping
    public String verFichas(@RequestParam(required = false) Integer baseFichaId,
                            @RequestParam(required = false) Integer simModeloId,
                            @RequestParam(required = false) Integer simPares,
                            Model model) {
        List<FichaTecnica> fichas = fichaService.listarTodas();
        List<FichaTecnica> fichasActivas = fichaService.listarActivas();

        FichaTecnica fichaBase = (baseFichaId != null)
                ? fichaService.buscarPorId(baseFichaId).orElse(null)
                : null;

        FichaTecnicaService.ResultadoSimulacion simulacion = null;
        String errorSimulacion = null;
        if (simModeloId != null && simPares != null) {
            try {
                simulacion = fichaService.simularProduccion(simModeloId, simPares);
            } catch (IllegalArgumentException e) {
                errorSimulacion = e.getMessage();
            }
        }

        model.addAttribute("modelos", catalogoService.listarModelosActivos());
        model.addAttribute("materiales", materialService.listarMaterialesActivos());
        model.addAttribute("fichas", fichas);
        model.addAttribute("fichasActivas", fichasActivas);
        model.addAttribute("fichaBase", fichaBase);
        model.addAttribute("simulacion", simulacion);
        model.addAttribute("errorSimulacion", errorSimulacion);
        model.addAttribute("simModeloId", simModeloId);
        model.addAttribute("simPares", simPares != null ? simPares : 100);
        return "fichas";
    }

    @PostMapping("/guardar")
    public String guardarFicha(@RequestParam Integer idModelo,
                               @RequestParam(required = false) String observacion,
                               @RequestParam("materialIds") List<Integer> materialIds,
                               @RequestParam("cantidadesPorPar") List<BigDecimal> cantidadesPorPar,
                               RedirectAttributes ra) {
        try {
            fichaService.guardarNuevaVersion(idModelo, observacion, materialIds, cantidadesPorPar);
            ra.addFlashAttribute("exito", "Ficha técnica guardada y activada correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/fichas";
    }
}