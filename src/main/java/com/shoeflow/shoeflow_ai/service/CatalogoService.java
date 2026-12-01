package com.shoeflow.shoeflow_ai.service;

import com.shoeflow.shoeflow_ai.entity.*;
import com.shoeflow.shoeflow_ai.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CatalogoService {

    private final ModeloRepository modeloRepo;
    private final TallaRepository tallaRepo;
    private final ColorRepository colorRepo;
    private final ProductoVarianteRepository varianteRepo;
    private final InventarioProductoRepository inventarioRepo;
    private final MovimientoProductoRepository movimientoRepo;
    private final UsuarioRepository usuarioRepo;

    public CatalogoService(ModeloRepository modeloRepo,
                           TallaRepository tallaRepo,
                           ColorRepository colorRepo,
                           ProductoVarianteRepository varianteRepo,
                           InventarioProductoRepository inventarioRepo,
                           MovimientoProductoRepository movimientoRepo,
                           UsuarioRepository usuarioRepo) {
        this.modeloRepo = modeloRepo;
        this.tallaRepo = tallaRepo;
        this.colorRepo = colorRepo;
        this.varianteRepo = varianteRepo;
        this.inventarioRepo = inventarioRepo;
        this.movimientoRepo = movimientoRepo;
        this.usuarioRepo = usuarioRepo;
    }

    public List<Modelo> listarModelosActivos() {
        return modeloRepo.findByEstadoTrueOrderByNombreAsc();
    }

    public List<Talla> listarTallasActivas() {
        return tallaRepo.findByEstadoTrueOrderByOrdenAsc();
    }

    public List<Color> listarColoresActivos() {
        return colorRepo.findByEstadoTrueOrderByNombreAsc();
    }

    public List<InventarioProducto> listarInventario() {
        return inventarioRepo.findAllByOrderByVarianteModeloNombreAscVarianteTallaOrdenAsc();
    }

    public List<MovimientoProducto> listarUltimosMovimientos() {
        return movimientoRepo.findTop20ByOrderByFechaDesc();
    }

    @Transactional
    public void crearModelo(String codigo, String nombre, String descripcion, BigDecimal precioBase) {
        String codLimpio = codigo.trim().toUpperCase();
        if (modeloRepo.existsByCodigoIgnoreCase(codLimpio)) {
            throw new IllegalArgumentException("Ya existe un modelo con el código " + codLimpio);
        }
        if (precioBase == null || precioBase.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio base no puede ser negativo.");
        }

        Modelo modelo = new Modelo();
        modelo.setCodigo(codLimpio);
        modelo.setNombre(nombre.trim());
        modelo.setDescripcion(descripcion != null ? descripcion.trim() : null);
        modelo.setPrecioBase(precioBase);
        modelo.setEstado(true);
        modeloRepo.save(modelo);
    }

    @Transactional
    public void crearVariante(Integer idModelo, Integer idTalla, Integer idColor,
                              String codigoSku, BigDecimal precioVenta, Integer stockMinimo) {
        if (varianteRepo.existsByModeloIdModeloAndTallaIdTallaAndColorIdColor(idModelo, idTalla, idColor)) {
            throw new IllegalArgumentException("Esa combinación de Modelo + Talla + Color ya existe.");
        }
        if (precioVenta != null && precioVenta.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio de venta no puede ser negativo.");
        }
        int minimo = (stockMinimo != null) ? stockMinimo : 0;
        if (minimo < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo.");
        }

        Modelo modelo = modeloRepo.findById(idModelo)
                .orElseThrow(() -> new IllegalArgumentException("Modelo no encontrado."));
        Talla talla = tallaRepo.findById(idTalla)
                .orElseThrow(() -> new IllegalArgumentException("Talla no encontrada."));
        Color color = colorRepo.findById(idColor)
                .orElseThrow(() -> new IllegalArgumentException("Color no encontrado."));

        String sku = (codigoSku != null && !codigoSku.isBlank())
                ? codigoSku.trim().toUpperCase()
                : generarSkuAutomatico(modelo, talla, color);

        if (varianteRepo.existsByCodigoSkuIgnoreCase(sku)) {
            throw new IllegalArgumentException("Ya existe una variante con el SKU " + sku);
        }

        ProductoVariante variante = new ProductoVariante();
        variante.setModelo(modelo);
        variante.setTalla(talla);
        variante.setColor(color);
        variante.setCodigoSku(sku);
        variante.setPrecioVenta(precioVenta);
        variante.setEstado(true);
        variante = varianteRepo.save(variante);

        InventarioProducto inv = new InventarioProducto();
        inv.setVariante(variante);
        inv.setStockActual(0);
        inv.setStockMinimo(minimo);
        inv.setFechaActualizacion(LocalDateTime.now());
        inventarioRepo.save(inv);
    }

    @Transactional
    public void registrarMovimiento(Integer idVariante, String tipoMovimiento,
                                    Integer cantidad, String motivo, String nombreUsuario) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        InventarioProducto inv = inventarioRepo.findByVarianteIdVariante(idVariante)
                .orElseThrow(() -> new IllegalArgumentException("Inventario no encontrado para esa variante."));

        Usuario usuario = usuarioRepo.findByNombreUsuarioOrCorreo(nombreUsuario, nombreUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        int stockAnterior = inv.getStockActual();
        int stockNuevo;

        if ("SALIDA_AJUSTE".equals(tipoMovimiento)) {
            if (stockAnterior < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente. Disponible actual: " + stockAnterior + " pares.");
            }
            stockNuevo = stockAnterior - cantidad;
        } else if ("ENTRADA_PRODUCCION".equals(tipoMovimiento) || "ENTRADA_AJUSTE".equals(tipoMovimiento)) {
            stockNuevo = stockAnterior + cantidad;
        } else {
            throw new IllegalArgumentException("Tipo de movimiento no válido.");
        }

        inv.setStockActual(stockNuevo);
        inv.setFechaActualizacion(LocalDateTime.now());
        inventarioRepo.save(inv);

        MovimientoProducto mov = new MovimientoProducto();
        mov.setVariante(inv.getVariante());
        mov.setUsuario(usuario);
        mov.setTipoMovimiento(tipoMovimiento);
        mov.setCantidad(cantidad);
        mov.setStockAnterior(stockAnterior);
        mov.setStockNuevo(stockNuevo);
        mov.setMotivo(motivo != null && !motivo.isBlank() ? motivo.trim() : "Movimiento manual");
        mov.setTipoReference("MANUAL");
        movimientoRepo.save(mov);
    }

    private String generarSkuAutomatico(Modelo modelo, Talla talla, Color color) {
        String colorLimpio = color.getNombre().replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        String prefijoColor = colorLimpio.length() > 3 ? colorLimpio.substring(0, 3) : colorLimpio;
        return modelo.getCodigo().toUpperCase() + "-" + talla.getNombre() + "-" + prefijoColor;
    }
}