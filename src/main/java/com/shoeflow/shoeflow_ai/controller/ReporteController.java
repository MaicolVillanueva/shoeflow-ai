package com.shoeflow.shoeflow_ai.controller;

import com.shoeflow.shoeflow_ai.service.ReporteService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping
    public String verReportes(Model model) {
        model.addAttribute("resumen", reporteService.obtenerResumenEjecutivo());
        return "reportes";
    }

    @GetMapping("/export/ventas")
    public ResponseEntity<byte[]> exportarVentas() {
        return descargarCsv("ventas_shoeflow.csv", reporteService.generarCsvVentas());
    }

    @GetMapping("/export/cobranzas")
    public ResponseEntity<byte[]> exportarCobranzas() {
        return descargarCsv("cobranzas_shoeflow.csv", reporteService.generarCsvCobranzas());
    }

    @GetMapping("/export/materiales")
    public ResponseEntity<byte[]> exportarMateriales() {
        return descargarCsv("materiales_shoeflow.csv", reporteService.generarCsvMateriales());
    }

    @GetMapping("/export/produccion")
    public ResponseEntity<byte[]> exportarProduccion() {
        return descargarCsv("produccion_shoeflow.csv", reporteService.generarCsvProduccion());
    }

    private ResponseEntity<byte[]> descargarCsv(String nombreArchivo, String contenido) {
        byte[] bytes = contenido.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombreArchivo)
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }
}