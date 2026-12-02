document.addEventListener('DOMContentLoaded', () => {
    // Menú móvil
    const btnMenu = document.getElementById('sfMenuToggle');
    const sidebar = document.getElementById('sfSidebar');
    const backdrop = document.getElementById('sfBackdrop');

    const toggleMenu = () => {
        if (!sidebar || !backdrop) return;
        sidebar.classList.toggle('open');
        backdrop.classList.toggle('show');
    };
    if (btnMenu) btnMenu.addEventListener('click', toggleMenu);
    if (backdrop) backdrop.addEventListener('click', toggleMenu);

    // Buscador rápido del topbar: filtra filas de las tablas de la pantalla actual
    const inputFiltro = document.getElementById('sfFiltroTabla');
    if (inputFiltro) {
        inputFiltro.addEventListener('input', () => {
            const texto = inputFiltro.value.toLowerCase().trim();
            document.querySelectorAll('table tbody tr').forEach(tr => {
                if (tr.classList.contains('fila-detalle') || tr.classList.contains('fila-venta')) return;
                tr.style.display = tr.textContent.toLowerCase().includes(texto) ? '' : 'none';
            });
        });
    }

    // Auto-ocultar alertas de éxito
    document.querySelectorAll('.alert-success').forEach(alerta => {
        setTimeout(() => {
            alerta.style.transition = 'opacity 0.5s ease';
            alerta.style.opacity = '0';
            setTimeout(() => alerta.remove(), 500);
        }, 4500);
    });
});

function verFotoZapatilla(url, titulo) {
    if (!url) return;
    document.getElementById('sfModalImagenSrc').src = url;
    document.getElementById('sfModalImagenTitulo').textContent = titulo || 'Vista de zapatilla';
    new bootstrap.Modal(document.getElementById('sfModalImagen')).show();
}