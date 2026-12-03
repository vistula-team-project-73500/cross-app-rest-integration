const API = "/api/products";

const table = document.getElementById("productTable");
const searchInput = document.getElementById("searchInput");
const dialog = document.getElementById("productDialog");
const form = document.getElementById("productForm");

let products = [];
let editingId = null;

const $ = (id) => document.getElementById(id);

function showError(message) {
    const el = $("errorMessage");
    el.textContent = message;
    el.hidden = !message;
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, (c) => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[c]);
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            ...(options.body ? { "Content-Type": "application/json" } : {}),
            ...options.headers
        }
    });

    if (!response.ok) {
        const body = await response.text();
        throw new Error(body || `Request failed (${response.status})`);
    }

    if (response.status === 204) return null;
    return response.json();
}

async function loadProducts() {
    showError("");
    try {
        products = await request(API);
        renderProducts();
    } catch (error) {
        showError(`Could not load products. ${error.message}`);
        table.innerHTML = '<tr><td colspan="5" class="empty">Unable to load products.</td></tr>';
    }
}

function renderProducts() {
    const query = searchInput.value.trim().toLowerCase();
    const filtered = products.filter((p) => (p.name || "").toLowerCase().includes(query));

    $("totalProducts").textContent = products.length;
    const categories = new Set(products.map((p) => (p.category || "").trim()).filter(Boolean));
    $("totalCategories").textContent = categories.size;
    const avg = products.length ? products.reduce((sum, p) => sum + Number(p.price || 0), 0) / products.length : 0;
    $("avgPrice").textContent = avg.toFixed(2);
    $("resultCount").textContent = `${filtered.length} product${filtered.length === 1 ? "" : "s"}`;

    if (filtered.length === 0) {
        table.innerHTML = `<tr><td colspan="5" class="empty">${query ? "No products match your search." : "No products yet. Add your first one!"}</td></tr>`;
        return;
    }

    table.innerHTML = filtered.map((p) => `
        <tr>
            <td>
                <div class="exercise-name">${escapeHtml(p.name)}</div>
                <div class="exercise-id">${escapeHtml(p.description || "No description")} · ID #${escapeHtml(p.id)}</div>
            </td>
            <td><span class="weight-pill">${escapeHtml(p.category || "Uncategorized")}</span></td>
            <td>${Number(p.price || 0).toFixed(2)}</td>
            <td><span class="weight-pill">Local DB</span></td>
            <td>
                <div class="action-group">
                    <button class="edit-button" data-action="edit" data-id="${p.id}">Edit</button>
                    <button class="delete-button" data-action="delete" data-id="${p.id}">Delete</button>
                </div>
            </td>
        </tr>
    `).join("");
}

function openAddDialog() {
    editingId = null;
    form.reset();
    $("productPrice").value = "0";
    $("dialogTitle").textContent = "Add product";
    $("saveButton").textContent = "Save product";
    $("formError").hidden = true;
    dialog.showModal();
    $("productName").focus();
}

function openEditDialog(product) {
    editingId = product.id;
    $("productName").value = product.name || "";
    $("productDescription").value = product.description || "";
    $("productCategory").value = product.category || "";
    $("productPrice").value = product.price ?? 0;
    $("dialogTitle").textContent = "Edit product";
    $("saveButton").textContent = "Save changes";
    $("formError").hidden = true;
    dialog.showModal();
    $("productName").focus();
}

$("addButton").addEventListener("click", openAddDialog);
$("closeDialog").addEventListener("click", () => dialog.close());
$("cancelButton").addEventListener("click", () => dialog.close());
searchInput.addEventListener("input", renderProducts);

table.addEventListener("click", async (event) => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;

    const id = Number(button.dataset.id);
    const product = products.find((p) => p.id === id);
    if (!product) return;

    if (button.dataset.action === "edit") {
        openEditDialog(product);
        return;
    }

    if (button.dataset.action === "delete") {
        if (!confirm(`Delete "${product.name}"? This cannot be undone.`)) return;
        button.disabled = true;
        try {
            await request(`${API}/${id}`, { method: "DELETE" });
            await loadProducts();
        } catch (error) {
            showError(`Could not delete product. ${error.message}`);
        } finally {
            button.disabled = false;
        }
    }
});

form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const name = $("productName").value.trim();
    const description = $("productDescription").value.trim();
    const category = $("productCategory").value.trim();
    const price = Number($("productPrice").value);

    if (!name || name.length > 120) {
        $("formError").textContent = "Enter a product name up to 120 characters.";
        $("formError").hidden = false;
        return;
    }
    if (description.length > 500) {
        $("formError").textContent = "Description must be 500 characters or fewer.";
        $("formError").hidden = false;
        return;
    }
    if (!Number.isFinite(price) || price < 0) {
        $("formError").textContent = "Price must be a valid non-negative number.";
        $("formError").hidden = false;
        return;
    }

    const payload = { name, description, category, price };
    const saveButton = $("saveButton");
    saveButton.disabled = true;
    saveButton.textContent = "Saving...";

    try {
        if (editingId === null) {
            await request(API, { method: "POST", body: JSON.stringify(payload) });
        } else {
            await request(`${API}/${editingId}`, { method: "PUT", body: JSON.stringify(payload) });
        }
        dialog.close();
        await loadProducts();
    } catch (error) {
        $("formError").textContent = `Could not save product. ${error.message}`;
        $("formError").hidden = false;
    } finally {
        saveButton.disabled = false;
        saveButton.textContent = editingId === null ? "Save product" : "Save changes";
    }
});

async function loadExternalProducts() {
    const externalTable = document.getElementById("externalProductTable");
    const externalStatus = document.getElementById("externalStatus");
    const refreshButton = document.getElementById("refreshExternalButton");

    if (refreshButton) refreshButton.disabled = true;
    externalStatus.textContent = "Loading external products...";

    try {
        const response = await fetch("/api/external/products");
        if (!response.ok) throw new Error(`Request failed (${response.status})`);
        const data = await response.json();
        const items = Array.isArray(data.items) ? data.items : [];

        if (!data.available) {
            const msg = data.message || "External supplier API is temporarily unavailable.";
            externalStatus.textContent = msg;
            externalTable.innerHTML = `<tr><td colspan="4" class="empty">${escapeHtml(msg)} Local products still work.</td></tr>`;
            return;
        }

        externalStatus.textContent = `External supplier data loaded (${items.length} item${items.length === 1 ? "" : "s"}).`;
        if (items.length === 0) {
            externalTable.innerHTML = '<tr><td colspan="4" class="empty">No external products available.</td></tr>';
            return;
        }

        externalTable.innerHTML = items.map((p) => `
            <tr>
                <td>
                    <div class="exercise-name">${escapeHtml(p.name ?? "Unnamed product")}</div>
                    <div class="exercise-id">${escapeHtml(p.description || "No description")} · External ID #${escapeHtml(p.id ?? "-")}</div>
                </td>
                <td><span class="weight-pill">${escapeHtml(p.category || "Uncategorized")}</span></td>
                <td>${Number(p.price || 0).toFixed(2)}</td>
                <td><span class="weight-pill">Partner API</span></td>
            </tr>
        `).join("");
    } catch (error) {
        externalStatus.textContent = "External supplier API is temporarily unavailable. Local products still work.";
        externalTable.innerHTML = '<tr><td colspan="4" class="empty">External supplier API is temporarily unavailable. Local products still work.</td></tr>';
    } finally {
        if (refreshButton) refreshButton.disabled = false;
    }
}

document.getElementById("refreshExternalButton")?.addEventListener("click", loadExternalProducts);

loadProducts();
loadExternalProducts();
