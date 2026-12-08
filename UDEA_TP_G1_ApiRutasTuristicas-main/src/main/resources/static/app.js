const state = {
    cities: [],
    types: [],
    routes: [],
    stops: [],
    photoCatalog: null,
    selectedCityId: null,
    selectedRouteId: null,
    editingRoute: null,
    editingStop: null
};

const elements = {
    status: document.querySelector("#status"),
    citySelect: document.querySelector("#city-select"),
    refreshButton: document.querySelector("#refresh-button"),
    addRouteButton: document.querySelector("#add-route-button"),
    routeCount: document.querySelector("#route-count"),
    routeList: document.querySelector("#route-list"),
    emptyDetail: document.querySelector("#empty-detail"),
    routeDetail: document.querySelector("#route-detail"),
    routeName: document.querySelector("#selected-route-name"),
    routeMeta: document.querySelector("#selected-route-meta"),
    routeDescription: document.querySelector("#selected-route-description"),
    editRouteButton: document.querySelector("#edit-route-button"),
    deleteRouteButton: document.querySelector("#delete-route-button"),
    addStopButton: document.querySelector("#add-stop-button"),
    stopCount: document.querySelector("#stop-count"),
    stopList: document.querySelector("#stop-list"),
    routeDialog: document.querySelector("#route-dialog"),
    routeForm: document.querySelector("#route-form"),
    routeDialogTitle: document.querySelector("#route-dialog-title"),
    routeNameInput: document.querySelector("#route-name"),
    routeTypeInput: document.querySelector("#route-type"),
    routeRegionInput: document.querySelector("#route-region"),
    routeDescriptionInput: document.querySelector("#route-description"),
    stopDialog: document.querySelector("#stop-dialog"),
    stopForm: document.querySelector("#stop-form"),
    stopDialogTitle: document.querySelector("#stop-dialog-title"),
    stopNameInput: document.querySelector("#stop-name"),
    stopOrderInput: document.querySelector("#stop-order"),
    stopLatitudeInput: document.querySelector("#stop-latitude"),
    stopLongitudeInput: document.querySelector("#stop-longitude"),
    stopTimeInput: document.querySelector("#stop-time"),
    stopSourceInput: document.querySelector("#stop-source"),
    stopDescriptionInput: document.querySelector("#stop-description")
};

function showStatus(message, kind = "info") {
    elements.status.textContent = message;
    elements.status.className = `status ${kind}`;
    elements.status.hidden = false;
}

function clearStatus() {
    elements.status.hidden = true;
    elements.status.textContent = "";
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            ...(options.body ? { "Content-Type": "application/json" } : {}),
            ...options.headers
        }
    });

    const contentType = response.headers.get("content-type") || "";
    const result = contentType.includes("application/json")
        ? await response.json()
        : await response.text();

    if (!response.ok) {
        const detail = typeof result === "string"
            ? result
            : result.detail || result.message || result.title;
        throw new Error(detail || `La solicitud falló (${response.status}).`);
    }
    return result;
}

function getSelectedCity() {
    return state.cities.find(city => city.id === Number(state.selectedCityId)) || null;
}

function getSelectedRoute() {
    return state.routes.find(route => route.id === Number(state.selectedRouteId)) || null;
}

async function initialize() {
    if (window.location.protocol === "file:") {
        elements.citySelect.innerHTML = '<option value="">Abre el cliente desde la API</option>';
        renderRoutes();
        showStatus(
            "Abre http://localhost:8080/ para usar el cliente. Los navegadores bloquean las llamadas a la API cuando se abre el archivo directamente.",
            "error"
        );
        return;
    }

    try {
        const [cities, types] = await Promise.all([
            request("/api/ciudades/"),
            request("/api/tipos/")
        ]);
        state.cities = cities;
        state.types = types;
        try {
            state.photoCatalog = await request("/data/catalogo_fotos.json");
        } catch (error) {
            showStatus(`No se pudieron cargar las galerías de fotos: ${error.message}`, "error");
        }
        renderCityOptions();
        renderTypeOptions();
        elements.refreshButton.disabled = false;
        if (state.cities.length > 0) {
            elements.citySelect.disabled = false;
            elements.citySelect.value = String(state.cities[0].id);
            state.selectedCityId = state.cities[0].id;
            await loadRoutes();
        } else {
            elements.citySelect.innerHTML = '<option value="">No hay ciudades disponibles</option>';
            renderRoutes();
            showStatus("La API no tiene ciudades disponibles para seleccionar.", "info");
        }
    } catch (error) {
        elements.citySelect.innerHTML = '<option value="">No se pudieron cargar las ciudades</option>';
        renderRoutes();
        showStatus(`No fue posible conectar con la API: ${error.message}`, "error");
    }
}

function renderCityOptions() {
    elements.citySelect.replaceChildren();
    for (const city of state.cities) {
        const option = document.createElement("option");
        option.value = city.id;
        option.textContent = city.nombre;
        elements.citySelect.append(option);
    }
}

function renderTypeOptions() {
    elements.routeTypeInput.replaceChildren();
    const placeholder = document.createElement("option");
    placeholder.value = "";
    placeholder.textContent = state.types.length ? "Selecciona un tipo" : "No hay tipos disponibles";
    elements.routeTypeInput.append(placeholder);

    for (const type of state.types) {
        const option = document.createElement("option");
        option.value = type.id;
        option.textContent = type.nombre;
        elements.routeTypeInput.append(option);
    }
}

async function loadRoutes(selectedId = null) {
    const city = getSelectedCity();
    state.routes = [];
    state.stops = [];
    state.selectedRouteId = null;
    renderRoutes();
    renderDetails();

    if (!city) {
        elements.addRouteButton.disabled = true;
        return;
    }

    try {
        state.routes = await request(`/api/rutas/ciudad/${city.id}`);
        state.routes.sort((a, b) => a.nombre.localeCompare(b.nombre, "es"));
        elements.addRouteButton.disabled = false;
        const routeId = selectedId && state.routes.some(route => route.id === selectedId)
            ? selectedId
            : null;
        renderRoutes();
        if (routeId !== null) {
            await selectRoute(routeId);
        }
    } catch (error) {
        renderRoutes();
        showStatus(`No se pudieron cargar las rutas: ${error.message}`, "error");
    }
}

function renderRoutes() {
    elements.routeList.replaceChildren();
    const city = getSelectedCity();
    elements.routeCount.textContent = city
        ? `${state.routes.length} ${state.routes.length === 1 ? "ruta" : "rutas"} en ${city.nombre}`
        : "Selecciona una ciudad para comenzar.";

    if (!city) {
        elements.routeList.append(createEmptyCard("Selecciona una ciudad para ver sus rutas."));
        return;
    }
    if (state.routes.length === 0) {
        elements.routeList.append(createEmptyCard("Esta ciudad aún no tiene rutas."));
        return;
    }

    for (const route of state.routes) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = `route-card${route.id === Number(state.selectedRouteId) ? " selected" : ""}`;
        button.setAttribute("aria-pressed", String(route.id === Number(state.selectedRouteId)));

        const name = document.createElement("strong");
        name.textContent = route.nombre;
        const meta = document.createElement("span");
        meta.textContent = [route.tipo?.nombre, route.region].filter(Boolean).join(" · ") || "Ruta turística";
        button.append(name, meta);
        button.addEventListener("click", () => selectRoute(route.id));
        elements.routeList.append(button);
    }
}

async function selectRoute(routeId) {
    state.selectedRouteId = Number(routeId);
    state.stops = [];
    renderRoutes();
    renderDetails();
    elements.stopList.replaceChildren(createEmptyCard("Cargando paradas..."));

    try {
        state.stops = await request(`/api/paradas/ruta/${routeId}`);
        state.stops.sort((a, b) => a.orden - b.orden);
        renderDetails();
    } catch (error) {
        renderDetails();
        elements.stopList.replaceChildren(createEmptyCard("No se pudieron cargar las paradas."));
        showStatus(`No se pudieron cargar las paradas: ${error.message}`, "error");
    }
}

function renderDetails() {
    const route = getSelectedRoute();
    elements.emptyDetail.hidden = Boolean(route);
    elements.routeDetail.hidden = !route;
    if (!route) {
        elements.stopCount.textContent = "0";
        elements.stopList.replaceChildren();
        return;
    }

    elements.routeName.textContent = route.nombre;
    elements.routeMeta.textContent = [route.tipo?.nombre, route.region, getSelectedCity()?.nombre]
        .filter(Boolean)
        .join(" · ");
    elements.routeDescription.textContent = route.descripcion || "";
    elements.stopCount.textContent = String(state.stops.length);
    renderStops();
}

function getStopPhotos(stop) {
    const city = getSelectedCity();
    const catalogCity = state.photoCatalog?.ciudades?.find(item => Number(item.id) === Number(city?.id));
    const catalogSite = catalogCity?.sitios?.find(item => Number(item.id) === Number(stop.id));
    return Array.isArray(catalogSite?.fotos) ? catalogSite.fotos : [];
}

function createStopGallery(stop) {
    const gallery = document.createElement("div");
    gallery.className = "stop-gallery";
    gallery.setAttribute("aria-label", `Fotos de ${stop.nombre}`);

    const photos = getStopPhotos(stop);
    if (photos.length === 0) {
        gallery.append(createEmptyCard("No hay fotos registradas para este sitio."));
        return gallery;
    }

    for (const photo of photos) {
        if (typeof photo.url !== "string" || !photo.url.startsWith("/img/catalogo/")) {
            continue;
        }

        const figure = document.createElement("figure");
        figure.className = "stop-photo";

        const image = document.createElement("img");
        image.src = photo.url;
        image.alt = `Fotografía de ${stop.nombre}: ${(photo.titulo || "").replace(/^File:/i, "")}`;
        image.loading = "lazy";
        image.decoding = "async";

        const imageLink = document.createElement("a");
        if (typeof photo.fuente === "string" && photo.fuente.startsWith("https://")) {
            imageLink.href = photo.fuente;
            imageLink.target = "_blank";
            imageLink.rel = "noopener noreferrer";
        }
        imageLink.append(image);

        const caption = document.createElement("figcaption");
        const title = document.createElement("span");
        title.className = "stop-photo-title";
        title.textContent = (photo.titulo || "Fotografía").replace(/^File:/i, "");
        caption.append(title);

        const credit = document.createElement("span");
        credit.className = "stop-photo-credit";
        credit.textContent = photo.autor ? `Autor: ${photo.autor}` : "Autor no indicado";
        caption.append(credit);

        if (photo.licencia) {
            const license = document.createElement("a");
            license.className = "stop-photo-license";
            license.textContent = photo.licencia;
            const licenseUrl = typeof photo.licenciaUrl === "string"
                ? photo.licenciaUrl.replace(/^http:\/\/creativecommons\.org\//i, "https://creativecommons.org/")
                : "";
            if (licenseUrl.startsWith("https://creativecommons.org/")) {
                license.href = licenseUrl;
                license.target = "_blank";
                license.rel = "noopener noreferrer";
            }
            caption.append(license);
        }

        figure.append(imageLink, caption);
        gallery.append(figure);
    }

    if (gallery.childElementCount === 0) {
        gallery.append(createEmptyCard("No hay fotos válidas registradas para este sitio."));
    }
    return gallery;
}

function renderStops() {
    elements.stopList.replaceChildren();
    if (state.stops.length === 0) {
        elements.stopList.append(createEmptyCard("Esta ruta aún no tiene paradas."));
        return;
    }

    for (const stop of state.stops) {
        const card = document.createElement("article");
        card.className = "stop-card";

        const order = document.createElement("span");
        order.className = "stop-order";
        order.textContent = String(stop.orden);

        const info = document.createElement("div");
        info.className = "stop-info";
        const title = document.createElement("strong");
        title.textContent = stop.nombre;
        const location = document.createElement("span");
        location.textContent = `Lat. ${stop.latitud} · Long. ${stop.longitud}${stop.tiempo != null ? ` · ${stop.tiempo} min` : ""}`;
        info.append(title, location);
        if (stop.descripcion) {
            const description = document.createElement("span");
            description.textContent = stop.descripcion;
            info.append(description);
        }

        const actions = document.createElement("div");
        actions.className = "stop-actions";
        const edit = document.createElement("button");
        edit.className = "text-button";
        edit.type = "button";
        edit.textContent = "Editar";
        edit.addEventListener("click", () => openStopDialog(stop));
        const remove = document.createElement("button");
        remove.className = "text-button danger";
        remove.type = "button";
        remove.textContent = "Eliminar";
        remove.addEventListener("click", () => deleteStop(stop));
        actions.append(edit, remove);

        card.append(order, info, actions, createStopGallery(stop));
        elements.stopList.append(card);
    }
}

function createEmptyCard(message) {
    const card = document.createElement("div");
    card.className = "empty-card";
    card.textContent = message;
    return card;
}

function openRouteDialog(route = null) {
    state.editingRoute = route;
    elements.routeForm.reset();
    elements.routeDialogTitle.textContent = route ? "Editar ruta" : "Nueva ruta";
    elements.routeNameInput.value = route?.nombre || "";
    elements.routeRegionInput.value = route?.region || "";
    elements.routeDescriptionInput.value = route?.descripcion || "";
    elements.routeTypeInput.value = route?.tipo?.id ? String(route.tipo.id) : "";
    elements.routeDialog.showModal();
}

function openStopDialog(stop = null) {
    state.editingStop = stop;
    elements.stopForm.reset();
    elements.stopDialogTitle.textContent = stop ? "Editar parada" : "Agregar parada";
    elements.stopNameInput.value = stop?.nombre || "";
    elements.stopOrderInput.value = stop?.orden ?? state.stops.length + 1;
    elements.stopLatitudeInput.value = stop?.latitud ?? "";
    elements.stopLongitudeInput.value = stop?.longitud ?? "";
    elements.stopTimeInput.value = stop?.tiempo ?? "";
    elements.stopSourceInput.value = stop?.fuenteVerificacion || "";
    elements.stopDescriptionInput.value = stop?.descripcion || "";
    elements.stopDialog.showModal();
}

function buildRoutePayload(formData) {
    const existing = state.editingRoute;
    const city = getSelectedCity();
    const type = state.types.find(item => item.id === Number(formData.get("tipo")));
    return {
        ...(existing || {}),
        id: existing?.id || 0,
        nombre: formData.get("nombre").trim(),
        ciudad: { ...(existing?.ciudad || {}), id: city.id },
        tipo: { ...(existing?.tipo || {}), id: type.id },
        region: formData.get("region").trim() || null,
        descripcion: formData.get("descripcion").trim() || null,
        idiomasDisponibles: existing?.idiomasDisponibles || [],
        traducciones: existing?.traducciones || {},
        trazado: existing?.trazado || [],
        fuenteTrazado: existing?.fuenteTrazado || null
    };
}

function buildStopPayload(formData) {
    const existing = state.editingStop;
    return {
        ...(existing || {}),
        id: existing?.id || 0,
        orden: Number(formData.get("orden")),
        nombre: formData.get("nombre").trim(),
        ruta: { ...(existing?.ruta || {}), id: Number(state.selectedRouteId) },
        latitud: Number(formData.get("latitud")),
        longitud: Number(formData.get("longitud")),
        tiempo: formData.get("tiempo") === "" ? null : Number(formData.get("tiempo")),
        descripcion: formData.get("descripcion").trim() || null,
        fuenteVerificacion: formData.get("fuenteVerificacion").trim(),
        idiomasDisponibles: existing?.idiomasDisponibles || [],
        traducciones: existing?.traducciones || {}
    };
}

async function saveRoute(event) {
    event.preventDefault();
    const city = getSelectedCity();
    if (!city) {
        showStatus("Selecciona una ciudad antes de guardar una ruta.", "error");
        return;
    }
    const payload = buildRoutePayload(new FormData(elements.routeForm));
    const editingId = state.editingRoute?.id;

    try {
        const saved = await request("/api/rutas/", {
            method: editingId ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        elements.routeDialog.close();
        await loadRoutes(saved.id);
        showStatus(editingId ? "Ruta actualizada correctamente." : "Ruta creada correctamente.", "success");
    } catch (error) {
        showStatus(`No se pudo guardar la ruta: ${error.message}`, "error");
    }
}

async function deleteRoute() {
    const route = getSelectedRoute();
    if (!route || !window.confirm(`¿Eliminar la ruta "${route.nombre}"?`)) {
        return;
    }
    try {
        const deleted = await request(`/api/rutas/${route.id}`, { method: "DELETE" });
        if (deleted !== true) {
            throw new Error("La API no pudo eliminar la ruta. Puede tener paradas asociadas.");
        }
        state.selectedRouteId = null;
        await loadRoutes();
        showStatus("Ruta eliminada correctamente.", "success");
    } catch (error) {
        showStatus(`No se pudo eliminar la ruta: ${error.message}`, "error");
    }
}

async function saveStop(event) {
    event.preventDefault();
    if (!state.selectedRouteId) {
        showStatus("Selecciona una ruta antes de guardar una parada.", "error");
        return;
    }
    const payload = buildStopPayload(new FormData(elements.stopForm));
    const editingId = state.editingStop?.id;

    try {
        await request("/api/paradas/", {
            method: editingId ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        elements.stopDialog.close();
        await selectRoute(state.selectedRouteId);
        showStatus(editingId ? "Parada actualizada correctamente." : "Parada agregada correctamente.", "success");
    } catch (error) {
        showStatus(`No se pudo guardar la parada: ${error.message}`, "error");
    }
}

async function deleteStop(stop) {
    if (!window.confirm(`¿Eliminar la parada "${stop.nombre}"?`)) {
        return;
    }
    try {
        const deleted = await request(`/api/paradas/${stop.id}`, { method: "DELETE" });
        if (deleted !== true) {
            throw new Error("La API no pudo eliminar la parada.");
        }
        await selectRoute(state.selectedRouteId);
        showStatus("Parada eliminada correctamente.", "success");
    } catch (error) {
        showStatus(`No se pudo eliminar la parada: ${error.message}`, "error");
    }
}

elements.citySelect.addEventListener("change", async () => {
    state.selectedCityId = Number(elements.citySelect.value) || null;
    clearStatus();
    await loadRoutes();
});

elements.refreshButton.addEventListener("click", async () => {
    clearStatus();
    await loadRoutes(state.selectedRouteId);
});

elements.addRouteButton.addEventListener("click", () => openRouteDialog());
elements.editRouteButton.addEventListener("click", () => {
    const route = getSelectedRoute();
    if (route) {
        openRouteDialog(route);
    }
});
elements.deleteRouteButton.addEventListener("click", deleteRoute);
elements.addStopButton.addEventListener("click", () => openStopDialog());
elements.routeForm.addEventListener("submit", saveRoute);
elements.stopForm.addEventListener("submit", saveStop);

document.querySelectorAll("[data-close]").forEach(button => {
    button.addEventListener("click", () => document.getElementById(button.dataset.close).close());
});

initialize();
