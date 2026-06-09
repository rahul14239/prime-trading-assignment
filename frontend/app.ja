/**
 * PRIMETRADE FULL-STACK FRONTEND CONTROLLER
 * Configuration: Adjust API_URL to match your active Spring Boot environment.
 */
const API_URL = "http://localhost:8080/v1";

// Application State Management
let jwtToken = localStorage.getItem("jwt_token");
let productsCache = [];

// DOM Element Registry
const authSection = document.getElementById("authSection");
const dashboardSection = document.getElementById("dashboardSection");
const globalMsg = document.getElementById("globalMsg");
const productTableBody = document.querySelector("#productTable tbody");

// Form Element Registry
const prodIdInput = document.getElementById("prodId");
const prodNameInput = document.getElementById("prodName");
const prodDescInput = document.getElementById("prodDesc");
const prodPriceInput = document.getElementById("prodPrice");
const prodStockInput = document.getElementById("prodStock");
const formTitle = document.getElementById("formTitle");
const saveBtn = document.getElementById("saveBtn");
const cancelBtn = document.getElementById("cancelBtn");

// Initialize application on load
window.addEventListener("DOMContentLoaded", () => {
    setupEventListeners();
    if (jwtToken) {
        renderDashboardView();
    }
});

/**
 * Attaches modern explicit event listening nodes to avoid HTML breakages
 */
function setupEventListeners() {
    document.getElementById("loginBtn").addEventListener("click", () => handleAuthentication("/login"));
    document.getElementById("regBtn").addEventListener("click", () => handleAuthentication("/register"));
    document.getElementById("logoutBtn").addEventListener("click", performLogout);
    document.getElementById("refreshBtn").addEventListener("click", loadInventoryCatalog);
    saveBtn.addEventListener("click", commitProductForm);
    cancelBtn.addEventListener("click", resetFormState);
}

/**
 * Handles Alerts/Status messages across operations cleanly
 */
function displayNotification(message, isError = false) {
    globalMsg.innerText = message;
    globalMsg.className = `msg ${isError ? 'error' : 'success'}`;
    window.scrollTo({ top: 0, behavior: 'smooth' });
    
    // Auto-dismiss safely
    setTimeout(() => {
        globalMsg.classList.add("hidden");
    }, 6000);
}

/**
 * Safely Decodes incoming Spring Security issued JSON Web Tokens
 */
function decodeTokenClaims(token) {
    try {
        if (!token) return null;
        const payloadSegment = token.split('.')[1];
        const base64Clean = payloadSegment.replace(/-/g, '+').replace(/_/g, '/');
        const decodedJson = decodeURIComponent(atob(base64Clean).split('').map(c => {
            return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
        }).join(''));
        return JSON.parse(decodedJson);
    } catch (error) {
        console.error("JWT Claims Decoding Interrupted:", error);
        return null;
    }
}

/**
 * Manages Authorization Handshakes (/login & /register)
 */
async function handleAuthentication(endpoint) {
    const username = document.getElementById("userName").value.trim();
    const password = document.getElementById("password").value;

    if (!username || !password) {
        displayNotification("Please fulfill username and password entries.", true);
        return;
    }

    const payload = { userName: username, password: password };

    try {
        const response = await fetch(`${API_URL}${endpoint}`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const textResponse = await response.text();

        if (!response.ok) {
            throw new Error(textResponse || "The transaction was rejected by the server.");
        }

        if (endpoint === "/login") {
            // Spring Check: If your API yields a JSON wrapper (e.g., {"token":"..."}), 
            // you must parse it: jwtToken = JSON.parse(textResponse).token;
            jwtToken = textResponse;
            localStorage.setItem("jwt_token", jwtToken);
            
            displayNotification("Secure connection established. Session active.");
            renderDashboardView();
        } else {
            displayNotification("Registration accepted. Proceed to log in.");
            document.getElementById("password").value = "";
        }
    } catch (err) {
        displayNotification(err.message, true);
    }
}

/**
 * Swaps view containers to access dashboard parameters
 */
function renderDashboardView() {
    authSection.classList.add("hidden");
    dashboardSection.classList.remove("hidden");

    const claims = decodeTokenClaims(jwtToken);
    if (claims) {
        document.getElementById("currentPrincipal").innerText = claims.sub || "Unknown";
        document.getElementById("currentRole").innerText = claims.role || "USER";
    }
    loadInventoryCatalog();
}

/**
 * Flushes active authorization state out safely
 */
function performLogout() {
    localStorage.removeItem("jwt_token");
    jwtToken = null;
    productsCache = [];
    
    document.getElementById("userName").value = "";
    document.getElementById("password").value = "";
    
    resetFormState();
    dashboardSection.classList.add("hidden");
    authSection.classList.remove("hidden");
    displayNotification("Session terminated safely.");
}

/**
 * Read Operation: Requests current catalog lists from the API
 */
async function loadInventoryCatalog() {
    try {
        const response = await fetch(`${API_URL}/user/products`, {
            method: "GET",
            headers: { "Authorization": `Bearer ${jwtToken}` }
        });

        if (response.status === 401 || response.status === 403) {
            throw new Error("Access Expired or Refused. Re-authentication required.");
        }
        if (!response.ok) throw new Error("Could not process repository collection update.");

        const datasets = await response.json();
        productsCache = datasets; // Track internally to support secure state edit bindings
        renderTableRows(datasets);
    } catch (err) {
        displayNotification(err.message, true);
    }
}

/**
 * Builds table rows safely without broken HTML string injections
 */
function renderTableRows(items) {
    productTableBody.innerHTML = "";

    if (items.length === 0) {
        productTableBody.innerHTML = `<tr><td colspan="6" style="text-align:center; color:#64748b;">Inventory workspace is currently empty.</td></tr>`;
        return;
    }

    items.forEach(item => {
        const row = document.createElement("tr");

        // Cell 1: ID
        const idCell = document.createElement("td");
        idCell.innerHTML = `<code>${item.id}</code>`;
        row.appendChild(idCell);

        // Cell 2: Name
        const nameCell = document.createElement("td");
        nameCell.innerHTML = `<strong>${item.name}</strong>`;
        row.appendChild(nameCell);

        // Cell 3: Description
        const descCell = document.createElement("td");
        descCell.innerText = item.description || "N/A";
        row.appendChild(descCell);

        // Cell 4: Price
        const priceCell = document.createElement("td");
        priceCell.innerText = `$${Number(item.price).toFixed(2)}`;
        row.appendChild(priceCell);

        // Cell 5: Stock
        const stockCell = document.createElement("td");
        stockCell.innerText = `${item.stock} units`;
        row.appendChild(stockCell);

        // Cell 6: Action Operators
        const actionsCell = document.createElement("td");
        actionsCell.className = "table-actions";

        const editBtn = document.createElement("button");
        editBtn.innerText = "Edit";
        editBtn.className = "btn-primary";
        editBtn.addEventListener("click", () => bindItemToForm(item.id));

        const deleteBtn = document.createElement("button");
        deleteBtn.innerText = "Delete";
        deleteBtn.className = "btn-danger";
        deleteBtn.addEventListener("click", () => processItemPurge(item.id));

        actionsCell.appendChild(editBtn);
        actionsCell.appendChild(deleteBtn);
        row.appendChild(actionsCell);

        productTableBody.appendChild(row);
    });
}

/**
 * Pre-populates the input area for a PUT operation
 */
function bindItemToForm(id) {
    const asset = productsCache.find(p => p.id === id);
    if (!asset) return;

    formTitle.innerText = `Modify Asset Profile (ID: ${asset.id})`;
    prodIdInput.value = asset.id;
    prodNameInput.value = asset.name;
    prodDescInput.value = asset.description || "";
    prodPriceInput.value = asset.price;
    prodStockInput.value = asset.stock;

    cancelBtn.classList.remove("hidden");
    saveBtn.innerText = "Update Product Profile";
    saveBtn.className = "btn-primary";
}

/**
 * Resets the creation/update form state cleanly
 */
function resetFormState() {
    formTitle.innerText = "Add New Asset Profile";
    prodIdInput.value = "";
    prodNameInput.value = "";
    prodDescInput.value = "";
    prodPriceInput.value = "";
    prodStockInput.value = "";

    cancelBtn.classList.add("hidden");
    saveBtn.innerText = "Save Product Profile";
    saveBtn.className = "btn-success";
}

/**
 * Write Operations: Create (POST) & Update (PUT)
 */
async function commitProductForm() {
    const id = prodIdInput.value;
    const name = prodNameInput.value.trim();
    const description = prodDescInput.value.trim();
    const price = parseFloat(prodPriceInput.value);
    const stock = parseInt(prodStockInput.value, 10);

    // Frontend validations
    if (name.length < 2) {
        displayNotification("Asset designation name must contain 2+ characters.", true);
        return;
    }
    if (isNaN(price) || price < 0) {
        displayNotification("Please assign a valid positive price.", true);
        return;
    }
    if (isNaN(stock) || stock < 0) {
        displayNotification("Please assign a real positive stock quantity.", true);
        return;
    }

const itemBody = { name, description, price, stock };// Dynamic endpoint selection based on ID presenceconst requestUrl = id ? ${API_URL}/admin/products/${id} : ${API_URL}/admin/products;const requestMethod = id ? "PUT" : "POST";try {const response = await fetch(requestUrl, {method: requestMethod,headers: {"Content-Type": "application/json","Authorization": Bearer ${jwtToken}},body: JSON.stringify(itemBody)});if (response.status === 403) {throw new Error("Action Denied: Administrative privileges required.");}if (!response.ok) {const serverErr = await response.text();throw new Error(serverErr || "Failed to commit record updates to storage.");}displayNotification(id ? "Asset profile changes committed." : "Asset recorded successfully.");resetFormState();loadInventoryCatalog();} catch (err) {displayNotification(err.message, true);}}/**Delete Operation (DELETE)*/async function processItemPurge(id) {if (!confirm(Are you certain you want to delete Asset ID ${id}?)) return;try {const response = await fetch(${API_URL}/admin/products/${id}, {method: "DELETE",headers: { "Authorization": Bearer ${jwtToken} }});if (response.status === 403) {throw new Error("Action Denied: Administrative privileges required.");}if (!response.ok) {const serverErr = await response.text();throw new Error(serverErr || "Server rejected deletion request.");}displayNotification(Asset profile ID ${id} dropped successfully.);if (prodIdInput.value == id) resetFormState();loadInventoryCatalog();} catch (err) {displayNotification(err.message, true);}}