let inventarioCache = [];

function mostrarAlerta(mensaje, tipo = 'success') {
    const alerta = document.getElementById('alerta-sistema');
    if (!alerta) {
        alert(mensaje);
        return;
    }
    alerta.textContent = mensaje;
    alerta.className = `alert alert-${tipo}`;
    alerta.style.display = 'block';
    setTimeout(() => { alerta.style.display = 'none'; }, 4500);
}

// =========================================================================
// 1. SINCRONIZACIÓN CON API JAVA -> LISTA ENLAZADA -> MYSQL
// =========================================================================

async function cargarInventarioDesdeServidor() {
    try {
        const res = await fetch('/api/inventario');
        if (!res.ok) throw new Error('No se pudo obtener el inventario');
        inventarioCache = await res.json();

        renderizarTablaInventario(inventarioCache);
        renderizarCatalogoCliente(inventarioCache);
        cargarSelectVentas(inventarioCache);
    } catch (error) {
        console.error(error);
        mostrarAlerta('Error al conectar con el servidor Java / MySQL.', 'error');
    }
}

// =========================================================================
// 2. MÓDULO DE INVENTARIO (Administrador)
// =========================================================================

async function registrarVideojuego(event) {
    event.preventDefault();
    const payload = {
        nombre: document.getElementById('nombre').value.trim(),
        genero: document.getElementById('genero').value,
        plataforma: document.getElementById('plataforma').value,
        precio_unitario: parseFloat(document.getElementById('precio').value),
        stock: parseInt(document.getElementById('stock').value)
    };

    try {
        const res = await fetch('/api/inventario', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();

        if (!res.ok) {
            mostrarAlerta(data.error || 'Error de validación.', 'error');
            return;
        }

        event.target.reset();
        await cargarInventarioDesdeServidor();
        mostrarAlerta(data.mensaje);
    } catch (error) {
        mostrarAlerta('Error de red al registrar el videojuego.', 'error');
    }
}

function renderizarTablaInventario(lista = inventarioCache) {
    const tbody = document.getElementById('tabla-inventario-body');
    if (!tbody) return;

    if (lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" style="text-align:center;">No hay videojuegos en el inventario.</td></tr>';
        return;
    }

    tbody.innerHTML = lista.map(juego => `
        <tr>
            <td><strong>#${juego.idVideojuego}</strong></td>
            <td>${juego.nombre}</td>
            <td><span class="badge">${juego.genero}</span></td>
            <td>${juego.plataforma}</td>
            <td>$${juego.precioUnitario.toFixed(2)}</td>
            <td>${juego.stock} uds.</td>
            <td>
                <button class="btn btn-warning" onclick="modificarVideojuego(${juego.idVideojuego})">Editar</button>
                <button class="btn btn-danger" onclick="eliminarVideojuego(${juego.idVideojuego})">Eliminar</button>
            </td>
        </tr>
    `).join('');
}

function cerrarModal(idModal) {
    document.getElementById(idModal).classList.remove('active');
}

function modificarVideojuego(id_buscar) {
    const juego = inventarioCache.find(j => j.idVideojuego === id_buscar);
    if (!juego) return;

    document.getElementById('edit-id-juego').value = juego.idVideojuego;
    document.getElementById('edit-nombre-juego').textContent = `#${juego.idVideojuego} - ${juego.nombre}`;
    document.getElementById('edit-precio').value = juego.precioUnitario;
    document.getElementById('edit-stock').value = juego.stock;
    document.getElementById('modal-editar').classList.add('active');
}

async function guardarEdicionModal(event) {
    event.preventDefault();
    const id = document.getElementById('edit-id-juego').value;
    const payload = {
        precio_unitario: parseFloat(document.getElementById('edit-precio').value),
        stock: parseInt(document.getElementById('edit-stock').value)
    };

    try {
        const res = await fetch(`/api/inventario/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();

        if (!res.ok) {
            mostrarAlerta(data.error || 'Error al actualizar.', 'error');
            return;
        }

        cerrarModal('modal-editar');
        await cargarInventarioDesdeServidor();
        mostrarAlerta(data.mensaje);
    } catch (error) {
        mostrarAlerta('Error de conexión al guardar cambios.', 'error');
    }
}

function eliminarVideojuego(id_buscar) {
    const juego = inventarioCache.find(j => j.idVideojuego === id_buscar);
    if (!juego) return;

    document.getElementById('delete-id-juego').value = juego.idVideojuego;
    document.getElementById('delete-nombre-juego').textContent = `"${juego.nombre}"`;
    document.getElementById('modal-eliminar').classList.add('active');
}

async function confirmarEliminacionModal() {
    const id = document.getElementById('delete-id-juego').value;
    try {
        const res = await fetch(`/api/inventario/${id}`, { method: 'DELETE' });
        const data = await res.json();

        cerrarModal('modal-eliminar');
        if (!res.ok) {
            mostrarAlerta(data.error || 'No se pudo eliminar.', 'error');
            return;
        }

        await cargarInventarioDesdeServidor();
        mostrarAlerta(data.mensaje, 'error');
    } catch (error) {
        cerrarModal('modal-eliminar');
        mostrarAlerta('Error de conexión al eliminar.', 'error');
    }
}

// =========================================================================
// 3. MÓDULO DE CATÁLOGO, QUICKSORT Y BÚSQUEDA BINARIA (Cliente)
// =========================================================================

function buscarVideojuego() {
    const criterio = document.getElementById('criterio-busqueda').value;
    const valor = document.getElementById('valor-busqueda').value.toLowerCase().trim();

    const resultados = inventarioCache.filter(juego => {
        if (!valor) return true;
        if (criterio === 'nombre') return juego.nombre.toLowerCase().includes(valor);
        if (criterio === 'genero') return juego.genero.toLowerCase().includes(valor);
        return false;
    });

    renderizarCatalogoCliente(resultados);
}

async function ordenarCatalogoQuickSort(criterio) {
    try {
        const res = await fetch(`/api/inventario/ordenar?criterio=${criterio}`);
        const ordenados = await res.json();
        renderizarCatalogoCliente(ordenados);
    } catch (error) {
        console.error('Error al ordenar con QuickSort:', error);
    }
}

async function buscarBinario() {
    const criterio = document.getElementById('criterio-busqueda').value;
    const valor = document.getElementById('valor-busqueda').value.trim();
    if (!valor) {
        renderizarCatalogoCliente(inventarioCache);
        return;
    }

    const query = (criterio === 'id') ? `id=${encodeURIComponent(valor)}` : `nombre=${encodeURIComponent(valor)}`;
    try {
        const res = await fetch(`/api/inventario/binario?${query}`);
        if (!res.ok) {
            renderizarCatalogoCliente([]);
            return;
        }
        const juego = await res.json();
        renderizarCatalogoCliente([juego]);
    } catch (error) {
        console.error('Error en búsqueda binaria:', error);
    }
}

function renderizarCatalogoCliente(lista = inventarioCache) {
    const tbody = document.getElementById('tabla-catalogo-body');
    if (!tbody) return;

    if (lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;">No se encontraron videojuegos con ese criterio.</td></tr>';
        return;
    }

    tbody.innerHTML = lista.map(juego => `
        <tr>
            <td>#${juego.idVideojuego}</td>
            <td><strong>${juego.nombre}</strong></td>
            <td><span class="badge">${juego.genero}</span></td>
            <td>${juego.plataforma}</td>
            <td>$${juego.precioUnitario.toFixed(2)}</td>
            <td>${juego.stock > 0 ? `<span style="color:var(--accent)">Disponible (${juego.stock})</span>` : '<span style="color:var(--danger)">Agotado</span>'}</td>
        </tr>
    `).join('');
}

// =========================================================================
// 4. MÓDULO DE VENTAS (Cola FIFO + MySQL)
// =========================================================================

function cargarSelectVentas(lista = inventarioCache) {
    const select = document.getElementById('venta-id-juego');
    if (!select) return;

    select.innerHTML = lista.map(juego =>
        `<option value="${juego.idVideojuego}">#${juego.idVideojuego} - ${juego.nombre} ($${juego.precioUnitario.toFixed(2)}) [Stock: ${juego.stock}]</option>`
    ).join('');
}

async function registrarVenta(event) {
    event.preventDefault();
    const payload = {
        id_videojuego: parseInt(document.getElementById('venta-id-juego').value),
        cantidad: parseInt(document.getElementById('venta-cantidad').value)
    };

    try {
        const res = await fetch('/api/ventas', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();

        if (!res.ok) {
            mostrarAlerta(data.error || 'No se pudo procesar la venta.', 'error');
            return;
        }

        event.target.reset();
        await cargarInventarioDesdeServidor();
        await cargarHistorialVentas();
        mostrarAlerta(`Venta exitosa (Folio #${data.folioVenta}). Total a pagar: $${data.total.toFixed(2)}`);
    } catch (error) {
        mostrarAlerta('Error de conexión al registrar la venta.', 'error');
    }
}

async function cargarHistorialVentas() {
    const tbody = document.getElementById('tabla-ventas-body');
    const totalIngresosEl = document.getElementById('ingresos-totales');
    if (!tbody) return;

    try {
        const res = await fetch('/api/ventas');
        const ventas = await res.json();

        if (ventas.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;">No hay ventas registradas en la base de datos.</td></tr>';
            if (totalIngresosEl) totalIngresosEl.textContent = "$0.00";
            return;
        }

        let ingresos_totales = 0;
        tbody.innerHTML = ventas.map(venta => {
            ingresos_totales += venta.total;
            return `
                <tr>
                    <td><strong>Folio #${venta.folioVenta}</strong></td>
                    <td>${venta.nombreJuego} (ID: ${venta.idVideojuego})</td>
                    <td>${venta.cantidad}</td>
                    <td>$${venta.precioUnitario.toFixed(2)}</td>
                    <td style="color:var(--accent); font-weight:bold;">$${venta.total.toFixed(2)}</td>
                    <td>${venta.fechaHora}</td>
                </tr>
            `;
        }).join('');

        if (totalIngresosEl) totalIngresosEl.textContent = `$${ingresos_totales.toFixed(2)}`;
    } catch (error) {
        console.error('Error al cargar ventas:', error);
    }
}

document.addEventListener('DOMContentLoaded', () => {
    cargarInventarioDesdeServidor();
    cargarHistorialVentas();
});