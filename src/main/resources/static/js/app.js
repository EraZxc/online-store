/*
 * NORD STORE FRONTEND
 * API assumptions (change here if your controller routes differ):
 * GET    /api/products
 * POST   /api/products
 * PUT    /api/products/{id}
 * DELETE /api/products/{id}
 * POST   /api/auth/login       { username, password }
 * POST   /api/auth/register    { username, password }
 * POST   /api/auth/logout      { refreshToken }
 *
 * Expected login response: { accessToken: "...", refreshToken: "..." }
 */
const API = {
  products: "/api/products",
  login: "/api/auth/login",
  register: "/api/auth/register",
  logout: "/api/auth/logout"
};

const state = {
  products: [],
  authMode: "login",
  accessToken: localStorage.getItem("accessToken"),
  refreshToken: localStorage.getItem("refreshToken")
};

const $ = (selector) => document.querySelector(selector);

function authHeaders(json = true) {
  const headers = {};
  if (json) headers["Content-Type"] = "application/json";
  if (state.accessToken) headers.Authorization = `Bearer ${state.accessToken}`;
  return headers;
}

async function apiRequest(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: { ...authHeaders(options.body !== undefined), ...(options.headers || {}) }
  });
  const text = await response.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch { data = text; }
  }
  if (!response.ok) {
    const message = typeof data === "object" && data
      ? (data.message || data.error || `Ошибка ${response.status}`)
      : (data || `Ошибка ${response.status}`);
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }
  return data;
}

function showToast(message) {
  const toast = $("#toast");
  toast.textContent = message;
  toast.classList.add("show");
  window.clearTimeout(showToast.timer);
  showToast.timer = window.setTimeout(() => toast.classList.remove("show"), 2800);
}

function formatPrice(value) {
  const number = Number(value);
  if (!Number.isFinite(number)) return `${value ?? "—"} ₸`;
  return new Intl.NumberFormat("ru-KZ", { maximumFractionDigits: 0 }).format(number) + " ₸";
}

function normalizeProducts(payload) {
  if (Array.isArray(payload)) return payload;
  if (payload && Array.isArray(payload.content)) return payload.content;
  if (payload && Array.isArray(payload.products)) return payload.products;
  if (payload && Array.isArray(payload.data)) return payload.data;
  return [];
}

async function loadProducts() {
  const status = $("#catalog-status");
  status.textContent = "Загружаем каталог...";
  try {
    const payload = await apiRequest(API.products, { method: "GET", headers: {} });
    state.products = normalizeProducts(payload);
    renderCategoryOptions();
    renderProducts();
    status.textContent = `${state.products.length} товаров в каталоге`;
  } catch (error) {
    status.textContent = error.status === 401 || error.status === 403
      ? "Нет доступа к каталогу. Проверьте настройки доступа GET /api/products."
      : `Не удалось загрузить товары: ${error.message}`;
    $("#products-grid").innerHTML = "";
    $("#empty-state").classList.remove("hidden");
  }
}

function renderCategoryOptions() {
  const select = $("#category-filter");
  const current = select.value;
  const categories = [...new Set(state.products.map(p => p.category).filter(Boolean))].sort();
  select.innerHTML = '<option value="">Все категории</option>' +
    categories.map(category => `<option value="${escapeHtml(category)}">${escapeHtml(category)}</option>`).join("");
  if (categories.includes(current)) select.value = current;
}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, char => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;"
  })[char]);
}

function productGlyph(category, name) {
  const value = `${category || ""} ${name || ""}`.toLowerCase();
  if (value.includes("phone") || value.includes("iphone") || value.includes("смартф")) return "◉";
  if (value.includes("laptop") || value.includes("macbook") || value.includes("ноут")) return "▱";
  if (value.includes("headphone") || value.includes("airpods") || value.includes("науш")) return "⌁";
  if (value.includes("accessor") || value.includes("мыш") || value.includes("mouse")) return "⌖";
  return "N";
}

function renderProducts() {
  const query = $("#search-input").value.trim().toLowerCase();
  const category = $("#category-filter").value;
  const sort = $("#sort-select").value;
  let products = state.products.filter(product => {
    const matchesQuery = `${product.name || ""} ${product.category || ""}`.toLowerCase().includes(query);
    return matchesQuery && (!category || product.category === category);
  });

  if (sort === "price-asc") products.sort((a,b) => Number(a.price) - Number(b.price));
  if (sort === "price-desc") products.sort((a,b) => Number(b.price) - Number(a.price));
  if (sort === "name-asc") products.sort((a,b) => String(a.name).localeCompare(String(b.name), "ru"));

  const grid = $("#products-grid");
  $("#empty-state").classList.toggle("hidden", products.length > 0);
  grid.innerHTML = products.map(product => {
    const id = product.id;
    const glyph = productGlyph(product.category, product.name);
    return `
      <article class="product-card">
        <div class="product-visual">
          <span class="product-category">${escapeHtml(product.category || "Без категории")}</span>
          <span class="product-glyph">${glyph}</span>
        </div>
        <div class="product-info">
          <h3 title="${escapeHtml(product.name)}">${escapeHtml(product.name || "Без названия")}</h3>
          <div class="product-bottom">
            <span class="product-price">${formatPrice(product.price)}</span>
            <span class="product-id">ID ${escapeHtml(id ?? "—")}</span>
          </div>
          ${state.accessToken ? `
            <div class="admin-actions">
              <button class="small-button" data-edit="${escapeHtml(id)}">Изменить</button>
              <button class="small-button delete" data-delete="${escapeHtml(id)}">Удалить</button>
            </div>` : ""}
        </div>
      </article>`;
  }).join("");

  grid.querySelectorAll("[data-edit]").forEach(button => {
    button.addEventListener("click", () => openProductEditor(button.dataset.edit));
  });
  grid.querySelectorAll("[data-delete]").forEach(button => {
    button.addEventListener("click", () => deleteProduct(button.dataset.delete));
  });
}

function openModal(id) { $(id).classList.remove("hidden"); }
function closeModal(id) { $(id).classList.add("hidden"); }

function setAuthMode(mode) {
  state.authMode = mode;
  const isLogin = mode === "login";
  $("#tab-login").classList.toggle("active", isLogin);
  $("#tab-register").classList.toggle("active", !isLogin);
  $("#auth-title").textContent = isLogin ? "С возвращением" : "Создать аккаунт";
  $("#auth-subtitle").textContent = isLogin ? "Войди, чтобы продолжить." : "Зарегистрируйся, чтобы пользоваться магазином.";
  $("#auth-submit").innerHTML = isLogin ? 'Войти <span>↗</span>' : 'Зарегистрироваться <span>↗</span>';
  $("#auth-password").autocomplete = isLogin ? "current-password" : "new-password";
  $("#auth-message").textContent = "";
  $("#auth-message").className = "form-message";
}

function updateAuthUI() {
  const loggedIn = Boolean(state.accessToken);
  $("#login-open").classList.toggle("hidden", loggedIn);
  $("#register-open").classList.toggle("hidden", loggedIn);
  $("#logout-button").classList.toggle("hidden", !loggedIn);
  $("#user-label").textContent = loggedIn ? "Вы вошли" : "";
  $("#add-product-button").classList.toggle("hidden", !loggedIn);
  renderProducts();
}

function decodeJwtPayload(token) {
  try {
    const payload = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    return JSON.parse(decodeURIComponent(escape(atob(payload))));
  } catch { return {}; }
}

async function submitAuth(event) {
  event.preventDefault();
  const message = $("#auth-message");
  const username = $("#auth-username").value.trim();
  const password = $("#auth-password").value;
  const endpoint = state.authMode === "login" ? API.login : API.register;
  const button = $("#auth-submit");
  button.disabled = true;
  button.textContent = "Подождите...";
  message.textContent = "";
  message.className = "form-message";
  try {
    const result = await apiRequest(endpoint, {
      method: "POST",
      body: JSON.stringify({ username, password })
    });
    if (state.authMode === "register") {
      message.textContent = "Аккаунт создан. Теперь войдите.";
      message.classList.add("success");
      setAuthMode("login");
      $("#auth-username").value = username;
      return;
    }
    const accessToken = result?.accessToken || result?.token;
    if (!accessToken) throw new Error("В ответе login не найден accessToken. Проверь формат AuthResponse.");
    state.accessToken = accessToken;
    state.refreshToken = result?.refreshToken || null;
    localStorage.setItem("accessToken", state.accessToken);
    if (state.refreshToken) localStorage.setItem("refreshToken", state.refreshToken);
    closeModal("#auth-modal");
    $("#auth-form").reset();
    updateAuthUI();
    showToast("Вход выполнен");
    await loadProducts();
  } catch (error) {
    message.textContent = error.message;
    message.classList.add("error");
  } finally {
    button.disabled = false;
    button.innerHTML = state.authMode === "login" ? 'Войти <span>↗</span>' : 'Зарегистрироваться <span>↗</span>';
  }
}

async function logout() {
  try {
    if (state.refreshToken) {
      await apiRequest(API.logout, {
        method: "POST",
        body: JSON.stringify({ refreshToken: state.refreshToken })
      });
    }
  } catch (error) {
    console.warn("Logout API:", error.message);
  } finally {
    state.accessToken = null;
    state.refreshToken = null;
    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
    updateAuthUI();
    showToast("Вы вышли из аккаунта");
  }
}

function openProductEditor(id = null) {
  const product = id ? state.products.find(item => String(item.id) === String(id)) : null;
  $("#product-form").reset();
  $("#product-id").value = product?.id ?? "";
  $("#product-name").value = product?.name ?? "";
  $("#product-category").value = product?.category ?? "";
  $("#product-price").value = product?.price ?? "";
  $("#product-modal-title").textContent = product ? "Изменить товар" : "Новый товар";
  $("#product-submit").innerHTML = "Сохранить товар <span>↗</span>";
  $("#product-message").textContent = "";
  $("#product-message").className = "form-message";
  openModal("#product-modal");
}

async function saveProduct(event) {
  event.preventDefault();
  const id = $("#product-id").value;
  const product = {
    name: $("#product-name").value.trim(),
    category: $("#product-category").value.trim(),
    price: Number($("#product-price").value)
  };
  const message = $("#product-message");
  const button = $("#product-submit");
  button.disabled = true;
  message.textContent = "";
  try {
    await apiRequest(id ? `${API.products}/${encodeURIComponent(id)}` : API.products, {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(product)
    });
    closeModal("#product-modal");
    showToast(id ? "Товар обновлён" : "Товар добавлен");
    await loadProducts();
  } catch (error) {
    message.textContent = error.status === 403
      ? "Недостаточно прав. Для управления товарами нужна роль ADMIN."
      : error.message;
    message.classList.add("error");
  } finally {
    button.disabled = false;
  }
}

async function deleteProduct(id) {
  if (!confirm(`Удалить товар #${id}?`)) return;
  try {
    await apiRequest(`${API.products}/${encodeURIComponent(id)}`, { method: "DELETE" });
    showToast("Товар удалён");
    await loadProducts();
  } catch (error) {
    showToast(error.status === 403 ? "Нужна роль ADMIN" : `Ошибка: ${error.message}`);
  }
}

function init() {
  $("#login-open").addEventListener("click", () => { setAuthMode("login"); openModal("#auth-modal"); });
  $("#register-open").addEventListener("click", () => { setAuthMode("register"); openModal("#auth-modal"); });
  $("#logout-button").addEventListener("click", logout);
  $("#add-product-button").addEventListener("click", () => openProductEditor());
  $("#tab-login").addEventListener("click", () => setAuthMode("login"));
  $("#tab-register").addEventListener("click", () => setAuthMode("register"));
  $("#auth-form").addEventListener("submit", submitAuth);
  $("#product-form").addEventListener("submit", saveProduct);
  $("#search-input").addEventListener("input", renderProducts);
  $("#category-filter").addEventListener("change", renderProducts);
  $("#sort-select").addEventListener("change", renderProducts);
  document.querySelectorAll("[data-close]").forEach(el => {
    el.addEventListener("click", () => closeModal(el.dataset.close === "auth" ? "#auth-modal" : "#product-modal"));
  });
  document.addEventListener("keydown", event => {
    if (event.key === "Escape") {
      closeModal("#auth-modal");
      closeModal("#product-modal");
    }
  });
  updateAuthUI();
  loadProducts();
}

document.addEventListener("DOMContentLoaded", init);
