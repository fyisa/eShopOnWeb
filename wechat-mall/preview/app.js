const API = "http://127.0.0.1:8080/api";
const appEl = document.getElementById("app");
const navTitle = document.getElementById("navTitle");
const backBtn = document.getElementById("backBtn");
const tabbar = document.getElementById("tabbar");

const tabs = [
  { id: "home", label: "首页", icon: "🏠" },
  { id: "category", label: "分类", icon: "▦" },
  { id: "cart", label: "购物车", icon: "🛒" },
  { id: "profile", label: "我的", icon: "👤" },
];

function token() { return localStorage.getItem("mall_token") || ""; }
function user() { return JSON.parse(localStorage.getItem("mall_user") || "null"); }
function setSession(t, u) {
  localStorage.setItem("mall_token", t);
  localStorage.setItem("mall_user", JSON.stringify(u));
}
function clearSession() {
  localStorage.removeItem("mall_token");
  localStorage.removeItem("mall_user");
}
function cart() { return JSON.parse(localStorage.getItem("mall_cart") || "[]"); }
function saveCart(items) { localStorage.setItem("mall_cart", JSON.stringify(items)); }

async function api(path, options = {}) {
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  if (token()) headers.Authorization = "Bearer " + token();
  const res = await fetch(API + path, { ...options, headers });
  const body = await res.json().catch(() => ({}));
  if (res.status === 401) {
    clearSession();
    throw new Error(body.message || "请先登录");
  }
  if (!res.ok || (body.code && body.code !== 0)) {
    throw new Error(body.message || "请求失败");
  }
  return body.data;
}

function addToCart(product, quantity = 1) {
  const items = cart();
  const found = items.find((item) => item.productId === product.id);
  if (found) found.quantity += quantity;
  else items.push({ productId: product.id, name: product.name, pictureUri: product.pictureUri, price: product.price, quantity, selected: true });
  saveCart(items);
}

function money(v) { return Number(v).toFixed(2); }

function setNav(title, showBack) {
  navTitle.textContent = title;
  backBtn.classList.toggle("hidden", !showBack);
}

function renderTabs(active) {
  tabbar.innerHTML = tabs.map((tab) => `
    <button class="tab ${tab.id === active ? "active" : ""}" data-go="${tab.id}">
      <span class="ico">${tab.icon}</span>${tab.label}
    </button>`).join("");
}

function go(route) {
  location.hash = route;
}

backBtn.onclick = () => history.back();
tabbar.addEventListener("click", (e) => {
  const btn = e.target.closest("[data-go]");
  if (btn) go(btn.dataset.go);
});
appEl.addEventListener("click", (e) => {
  const btn = e.target.closest("[data-go]");
  if (btn) go(btn.dataset.go);
});

async function render() {
  const raw = (location.hash || "#home").slice(1);
  const path = raw.split("?")[0];
  const [name, arg] = path.split("/");
  try {
    if (name === "home") return await pageHome();
    if (name === "category") return await pageCategory(arg);
    if (name === "detail") return await pageDetail(arg);
    if (name === "cart") return pageCart();
    if (name === "profile") return pageProfile();
    if (name === "login") return pageLogin();
    if (name === "checkout") return await pageCheckout();
    if (name === "orders") return await pageOrders();
    if (name === "order") return await pageOrder(arg);
    return await pageHome();
  } catch (err) {
    setNav("eShop 微商城", false);
    renderTabs("home");
    appEl.innerHTML = `<div class="muted">${err.message}<br/><br/><button class="btn" data-go="home">返回首页</button></div>`;
  }
}

async function pageHome() {
  setNav("eShop 微商城", false);
  renderTabs("home");
  const [home, categories] = await Promise.all([api("/home"), api("/categories")]);
  appEl.innerHTML = `
    <div class="search"><input id="kw" placeholder="搜索卫衣、杯子、周边" /></div>
    <div class="banner" data-go="detail/${home.banners[0]?.productId || 1}">
      <img src="${home.banners[0]?.imageUrl || ""}" alt="" />
      <span>${home.banners[0]?.title || ""}</span>
    </div>
    <div class="cats">${categories.map((c) => `<div class="cat" data-go="category/${c.id}"><span class="ico">${c.icon}</span>${c.name}</div>`).join("")}</div>
    <div class="section">热销推荐</div>
    <div class="grid">${home.hotProducts.map(productCard).join("")}</div>
    <div class="section">上新精选</div>
    <div class="grid">${home.newProducts.map(productCard).join("")}</div>`;
  appEl.querySelector("#kw").addEventListener("keydown", (e) => {
    if (e.key === "Enter") go("category?kw=" + encodeURIComponent(e.target.value));
  });
}

function productCard(p) {
  return `<div class="card" data-go="detail/${p.id}">
    <img src="${p.pictureUri}" alt="" />
    <div class="name">${p.name}</div>
    <div class="row"><span class="price">${money(p.price)}</span><span class="origin">¥${money(p.originalPrice)}</span></div>
  </div>`;
}

async function pageCategory(arg) {
  setNav("分类", false);
  renderTabs("category");
  const categories = await api("/categories");
  let categoryId = arg && !arg.startsWith("?") ? arg : (categories[0]?.id || "");
  const kw = new URLSearchParams(arg && arg.includes("?") ? arg.slice(arg.indexOf("?")) : location.hash.split("?")[1] || "").get("kw") || "";
  const page = await api(`/products?categoryId=${kw ? "" : categoryId}&keyword=${encodeURIComponent(kw || "")}&page=0&size=50`);
  appEl.innerHTML = `<div class="layout">
    <div class="side">${categories.map((c) => `<button class="${String(c.id) === String(categoryId) && !kw ? "on" : ""}" data-go="category/${c.id}">${c.name}</button>`).join("")}</div>
    <div class="list">${(page.list || []).map((p) => `<div class="item" data-go="detail/${p.id}">
      <img src="${p.pictureUri}" alt="" />
      <div class="meta"><div>${p.name}</div><div class="origin" style="text-decoration:none;margin-top:8px">${p.description}</div><div class="price" style="margin-top:8px">${money(p.price)}</div></div>
    </div>`).join("") || `<div class="muted">暂无商品</div>`}</div>
  </div>`;
}

async function pageDetail(id) {
  setNav("商品详情", true);
  renderTabs("home");
  const p = await api("/products/" + id);
  appEl.innerHTML = `
    <img class="hero-img" src="${p.pictureUri}" alt="" />
    <div class="panel">
      <div><span class="price" style="font-size:22px">${money(p.price)}</span> <span class="origin">¥${money(p.originalPrice)}</span></div>
      <div class="title">${p.name}</div>
      <div class="origin" style="text-decoration:none">${p.brand} · 已售 ${p.sales} · 库存 ${p.stock}</div>
    </div>
    <div class="panel"><b>商品介绍</b><p>${p.description}</p></div>
    <div class="bar">
      <button class="btn ghost" id="add">加入购物车</button>
      <button class="btn" id="buy">立即购买</button>
    </div>`;
  document.getElementById("add").onclick = () => { addToCart(p, 1); alert("已加入购物车"); };
  document.getElementById("buy").onclick = () => {
    addToCart(p, 1);
    const items = cart().map((item) => ({ ...item, selected: item.productId === p.id }));
    saveCart(items);
    if (!token()) return go("login");
    go("checkout");
  };
}

function pageCart() {
  setNav("购物车", false);
  renderTabs("cart");
  const items = cart();
  if (!items.length) {
    appEl.innerHTML = `<div class="muted">购物车还是空的<br/><br/><button class="btn" data-go="home">去逛逛</button></div>`;
    return;
  }
  const selected = items.filter((i) => i.selected);
  const total = selected.reduce((s, i) => s + i.price * i.quantity, 0);
  appEl.innerHTML = items.map((i) => `<div class="cart-item">
      <div class="check ${i.selected ? "on" : ""}" data-toggle="${i.productId}"></div>
      <img src="${i.pictureUri}" alt="" />
      <div class="meta">
        <div>${i.name}</div>
        <div class="row" style="display:flex;justify-content:space-between;margin-top:18px">
          <span class="price">${money(i.price)}</span>
          <div class="qty">
            <button data-qty="${i.productId}" data-d="-1">-</button>
            <span>${i.quantity}</span>
            <button data-qty="${i.productId}" data-d="1">+</button>
          </div>
        </div>
      </div>
    </div>`).join("") + `<div class="bar"><div>合计 <span class="price">${money(total)}</span></div><button class="btn" id="checkout">结算(${selected.reduce((s,i)=>s+i.quantity,0)})</button></div>`;
  appEl.querySelectorAll("[data-toggle]").forEach((el) => el.onclick = () => {
    const items2 = cart().map((i) => i.productId == el.dataset.toggle ? { ...i, selected: !i.selected } : i);
    saveCart(items2); pageCart();
  });
  appEl.querySelectorAll("[data-qty]").forEach((el) => el.onclick = () => {
    const items2 = cart().map((i) => i.productId == el.dataset.qty ? { ...i, quantity: Math.max(1, i.quantity + Number(el.dataset.d)) } : i);
    saveCart(items2); pageCart();
  });
  document.getElementById("checkout").onclick = () => {
    if (!selected.length) return alert("请选择商品");
    if (!token()) return go("login");
    go("checkout");
  };
}

function pageProfile() {
  setNav("我的", false);
  renderTabs("profile");
  const u = user();
  appEl.innerHTML = `
    <div class="header-user">${u ? `<div style="font-size:22px;font-weight:700">${u.nickname}</div><div>${u.username}</div>` : `<div style="font-size:22px;font-weight:700" data-go="login">点击登录</div><div>登录后同步订单与地址</div>`}</div>
    <div class="menu">
      <button data-go="orders">我的订单</button>
      ${u ? `<button id="logout">退出登录</button>` : ""}
    </div>`;
  const logout = document.getElementById("logout");
  if (logout) logout.onclick = () => { clearSession(); pageProfile(); };
}

function pageLogin() {
  setNav("登录", true);
  renderTabs("profile");
  appEl.innerHTML = `<div class="panel" style="margin:24px 12px">
    <div class="title" style="text-align:center;color:var(--teal)">eShop 微商城</div>
    <p class="origin" style="text-align:center;text-decoration:none">演示账号 13800138000 / 123456</p>
    <input class="field" id="username" value="13800138000" />
    <input class="field" id="password" type="password" value="123456" />
    <button class="btn" id="login" style="width:100%">登录</button>
  </div>`;
  document.getElementById("login").onclick = async () => {
    try {
      const data = await api("/auth/login", {
        method: "POST",
        body: JSON.stringify({
          username: document.getElementById("username").value,
          password: document.getElementById("password").value
        })
      });
      setSession(data.token, data.user);
      history.back();
    } catch (err) {
      alert(err.message);
    }
  };
}

async function pageCheckout() {
  setNav("确认订单", true);
  renderTabs("cart");
  const items = cart().filter((i) => i.selected);
  if (!items.length) {
    appEl.innerHTML = `<div class="muted">没有待结算商品</div>`;
    return;
  }
  let receiver = "张三", phone = "13800138000", address = "北京市海淀区中关村大街 1 号 eShop 园区";
  try {
    const list = await api("/addresses");
    if (list[0]) {
      receiver = list[0].receiver; phone = list[0].phone; address = list[0].fullAddress;
    }
  } catch (_) {}
  const total = items.reduce((s, i) => s + i.price * i.quantity, 0);
  appEl.innerHTML = `<div class="panel">
      <input class="field" id="receiver" value="${receiver}" />
      <input class="field" id="phone" value="${phone}" />
      <textarea class="field" id="address">${address}</textarea>
    </div>
    ${items.map((i) => `<div class="line"><img src="${i.pictureUri}" alt="" /><div class="meta"><div>${i.name}</div><div>x${i.quantity} · <span class="price">${money(i.price)}</span></div></div></div>`).join("")}
    <div class="bar"><div>实付 <span class="price">${money(total)}</span></div><button class="btn" id="submit">提交订单</button></div>`;
  document.getElementById("submit").onclick = async () => {
    try {
      const order = await api("/orders", {
        method: "POST",
        body: JSON.stringify({
          items: items.map((i) => ({ productId: i.productId, quantity: i.quantity })),
          receiver: document.getElementById("receiver").value,
          phone: document.getElementById("phone").value,
          address: document.getElementById("address").value
        })
      });
      saveCart(cart().filter((i) => !i.selected));
      go("order/" + order.id);
    } catch (err) {
      alert(err.message);
    }
  };
}

async function pageOrders() {
  if (!token()) return go("login");
  setNav("我的订单", true);
  renderTabs("profile");
  const list = await api("/orders");
  appEl.innerHTML = `<div class="tabs"><button class="on">全部</button></div>` +
    (list.length ? list.map((o) => `<div class="order" data-go="order/${o.id}">
      <div style="display:flex;justify-content:space-between;color:#888;font-size:12px"><span>${o.orderNo}</span><span style="color:var(--teal)">${o.statusLabel}</span></div>
      ${o.items.map((i) => `<div class="line" style="margin:8px 0;padding:0"><img src="${i.pictureUri}" alt="" /><div>${i.productName}<div class="origin" style="text-decoration:none">x${i.quantity}</div></div></div>`).join("")}
      <div style="text-align:right">合计 <span class="price">${money(o.totalAmount)}</span></div>
    </div>`).join("") : `<div class="muted">暂无订单</div>`);
}

async function pageOrder(id) {
  if (!token()) return go("login");
  setNav("订单详情", true);
  renderTabs("profile");
  const o = await api("/orders/" + id);
  appEl.innerHTML = `<div class="status-hero"><div style="font-size:22px;font-weight:700">${o.statusLabel}</div><div>订单号 ${o.orderNo}</div></div>
    <div class="panel">${o.receiver} ${o.phone}<div class="origin" style="text-decoration:none;margin-top:6px">${o.address}</div></div>
    ${o.items.map((i) => `<div class="line"><img src="${i.pictureUri}" alt="" /><div class="meta"><div>${i.productName}</div><div>¥${money(i.unitPrice)} x${i.quantity}</div></div></div>`).join("")}
    <div class="panel" style="text-align:right">实付 <span class="price">${money(o.totalAmount)}</span></div>
    ${o.status === "PAID" || o.status === "PENDING_PAY" ? `<div style="padding:12px"><button class="btn ghost" id="cancel" style="width:100%">取消订单</button></div>` : ""}`;
  const cancel = document.getElementById("cancel");
  if (cancel) cancel.onclick = async () => {
    try { await api("/orders/" + id + "/cancel", { method: "POST" }); render(); }
    catch (err) { alert(err.message); }
  };
}

window.addEventListener("hashchange", render);
render();
