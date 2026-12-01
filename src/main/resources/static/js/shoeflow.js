document.addEventListener('DOMContentLoaded', () => {
    // Menú móvil (hamburguesa)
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

    // Ocultar alertas de éxito automáticamente tras 4.5 segundos
    document.querySelectorAll('.alert-success').forEach(alerta => {
        setTimeout(() => {
            alerta.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
            alerta.style.opacity = '0';
            alerta.style.transform = 'translateY(-6px)';
            setTimeout(() => alerta.remove(), 500);
        }, 4500);
    });
});