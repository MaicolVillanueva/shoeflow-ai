package com.shoeflow.shoeflow_ai.service;

import com.shoeflow.shoeflow_ai.entity.*;
import com.shoeflow.shoeflow_ai.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class CatalogoService {

    private static final Set<String> FORMATOS_IMAGEN = Set.of("image/jpeg", "image/png", "image/webp");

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
    public void crearColor(String nombre, Integer cantidadTonos, String hex1, String hex2, String hex3) {
        String nombreLimpio = nombre.trim();
        if (nombreLimpio.isEmpty()) {
            throw new IllegalArgumentException("El nombre del color es obligatorio.");
        }
        if (colorRepo.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe un color llamado " + nombreLimpio);
        }

        int tonos = (cantidadTonos != null && cantidadTonos >= 1 && cantidadTonos <= 3) ? cantidadTonos : 1;
        StringBuilder hex = new StringBuilder(limpiarHex(hex1));
        if (tonos >= 2) {
            hex.append(",").append(limpiarHex(hex2));
        }
        if (tonos == 3) {
            hex.append(",").append(limpiarHex(hex3));
        }

        Color color = new Color();
        color.setNombre(nombreLimpio);
        color.setCodigoHex(hex.toString());
        color.setEstado(true);
        colorRepo.save(color);
    }

    @Transactional
    public void crearModelo(String codigo, String nombre, String descripcion,
                            BigDecimal precioBase, MultipartFile imagen) {
        String codLimpio = codigo.trim().toUpperCase();
        if (modeloRepo.existsByCodigoIgnoreCase(codLimpio)) {
            throw new IllegalArgumentException("Ya existe un modelo con el código " + codLimpio);
        }
        if (precioBase == null || precioBase.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio base no puede ser negativo.");
        }

        String rutaImagen = guardarImagenSiExiste(imagen);

        Modelo modelo = new Modelo();
        modelo.setCodigo(codLimpio);
        modelo.setNombre(nombre.trim());
        modelo.setDescripcion(descripcion != null ? descripcion.trim() : null);
        modelo.setPrecioBase(precioBase);
        modelo.setImagenUrl(rutaImagen);
        modelo.setEstado(true);
        modeloRepo.save(modelo);
    }

    @Transactional
    public void crearVariante(Integer idModelo, Integer idTalla, Integer idColor,
                              String codigoSku, BigDecimal precioVenta,
                              Integer stockMinimo, MultipartFile imagen) {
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

        String rutaImagen = guardarImagenSiExiste(imagen);

        ProductoVariante variante = new ProductoVariante();
        variante.setModelo(modelo);
        variante.setTalla(talla);
        variante.setColor(color);
        variante.setCodigoSku(sku);
        variante.setPrecioVenta(precioVenta);
        variante.setImagenUrl(rutaImagen);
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

    private String guardarImagenSiExiste(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            return null;
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !FORMATOS_IMAGEN.contains(tipo)) {
            throw new IllegalArgumentException("Solo se permiten imágenes JPG, PNG o WEBP.");
        }
        try {
            Path carpeta = Path.of("uploads", "zapatillas").toAbsolutePath();
            Files.createDirectories(carpeta);

            String extension = switch (tipo) {
                case "image/png" -> ".png";
                case "image/webp" -> ".webp";
                default -> ".jpg";
            };
            String nombreArchivo = UUID.randomUUID() + extension;
            Files.copy(archivo.getInputStream(), carpeta.resolve(nombreArchivo), StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/zapatillas/" + nombreArchivo;
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo guardar la imagen en el disco.");
        }
    }

    private String limpiarHex(String hex) {
        if (hex == null || !hex.matches("^#[0-9A-Fa-f]{6}$")) {
            return "#000000";
        }
        return hex.toUpperCase();
    }

    private String generarSkuAutomatico(Modelo modelo, Talla talla, Color color) {
        String[] palabras = color.getNombre().trim().split("[\\s/\\-]+");
        StringBuilder sufijo = new StringBuilder();
        for (String p : palabras) {
            String limpia = p.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
            if (!limpia.isEmpty()) {
                sufijo.append(limpia.length() > 3 ? limpia.substring(0, 3) : limpia);
            }
        }
        String codColor = sufijo.length() > 9 ? sufijo.substring(0, 9) : sufijo.toString();
        return modelo.getCodigo().toUpperCase() + "-" + talla.getNombre() + "-" + codColor;
    }
    
    @Transactional
    public void actualizarImagenVariante(Integer idVariante, MultipartFile imagen) {
        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("Selecciona una imagen desde tu dispositivo.");
        }
        ProductoVariante variante = varianteRepo.findById(idVariante)
                .orElseThrow(() -> new IllegalArgumentException("Variante no encontrada."));
        variante.setImagenUrl(guardarImagenSiExiste(imagen));
        varianteRepo.save(variante);
    }
}