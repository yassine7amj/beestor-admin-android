(function () {
  "use strict";

  var labels = {
    fr: {
      "Maintenance in progress": "Maintenance en cours",
      "We are making Beestor even better.": "Nous améliorons encore Beestor.",
      "Thank you for your patience while we make Beestor better.": "Merci de patienter pendant que nous améliorons Beestor.",
      "Back soon": "De retour bientôt",
      "Maintenance illustration": "Illustration de maintenance",
      "Need help? Our team is still here.": "Besoin d'aide ? Notre équipe est toujours disponible.",
      "Chat on WhatsApp": "Discuter sur WhatsApp",
      "Email support": "Écrire au support",
      "Updating the catalogue": "Mise à jour du catalogue",
      "New arrivals are being added across every category.": "De nouveaux articles sont ajoutés dans toutes les catégories.",
      "Improving speed and security": "Vitesse et sécurité améliorées",
      "Faster pages and a smoother, safer checkout.": "Des pages plus rapides et un paiement plus fluide et sécurisé.",
      "Final quality checks": "Contrôles qualité finaux",
      "Everything is tested before we reopen.": "Tout est vérifié avant notre réouverture."
    },
    ar: {
      "Maintenance in progress": "الصيانة جارية",
      "We are making Beestor even better.": "نعمل على تحسين Beestor.",
      "Thank you for your patience while we make Beestor better.": "شكرًا لصبرك بينما نعمل على تحسين Beestor.",
      "Back soon": "سنعود قريبًا",
      "Maintenance illustration": "رسم توضيحي للصيانة",
      "Need help? Our team is still here.": "تحتاج مساعدة؟ فريقنا ما زال معك.",
      "Chat on WhatsApp": "تواصل على واتساب",
      "Email support": "راسل الدعم بالبريد",
      "Updating the catalogue": "تحديث الكتالوغ",
      "New arrivals are being added across every category.": "نضيف منتجات جديدة في كل التصنيفات.",
      "Improving speed and security": "تحسين السرعة والأمان",
      "Faster pages and a smoother, safer checkout.": "صفحات أسرع وتجربة شراء أكثر سلاسة وأمانًا.",
      "Final quality checks": "فحوصات الجودة النهائية",
      "Everything is tested before we reopen.": "نتحقق من كل شيء قبل إعادة الافتتاح."
    }
  };

  function translate(key) {
    var locale = document.documentElement.lang || "en";
    return labels[locale] && labels[locale][key] || (typeof T === "function" ? T(key) : key);
  }

  function esc(s) {
    return String(s == null ? "" : s).replace(/[&<>"']/g, function (c) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
    });
  }

  function languageControls(root) {
    (root || document).querySelectorAll("#lang, #login-lang").forEach(function (select) {
      if (select.closest(".lang-switch")) return;
      var wrap = document.createElement("div");
      wrap.className = "lang-switch" + (select.id === "login-lang" ? " login-language-switch" : "");
      wrap.dataset.langReady = "1";

      var button = document.createElement("button");
      button.type = "button";
      button.className = "lang-trigger";
      button.setAttribute("aria-label", select.getAttribute("aria-label") || "Language");
      button.setAttribute("aria-haspopup", "listbox");
      button.setAttribute("aria-expanded", "false");
      button.innerHTML = '<span class="lang-globe" aria-hidden="true">◎</span><span class="lang-current"></span><span class="lang-chevron" aria-hidden="true">⌄</span>';

      var menu = document.createElement("div");
      menu.className = "lang-options";
      menu.id = "language-options-" + select.id;
      menu.setAttribute("role", "listbox");
      button.setAttribute("aria-controls", menu.id);

      Array.prototype.forEach.call(select.options, function (option) {
        var item = document.createElement("button");
        item.type = "button";
        item.className = "lang-option";
        item.dataset.value = option.value;
        item.setAttribute("role", "option");
        item.setAttribute("aria-selected", option.value === select.value ? "true" : "false");
        item.innerHTML = '<span>' + option.textContent + '</span><span class="lang-check" aria-hidden="true"></span>';
        menu.appendChild(item);
      });

      select.classList.add("lang-native");
      select.setAttribute("aria-hidden", "true");
      select.tabIndex = -1;
      select.parentNode.insertBefore(wrap, select);
      wrap.appendChild(button);
      wrap.appendChild(menu);
      wrap.appendChild(select);
      updateControl(wrap, select.value);
    });
  }

  function updateControl(wrap, value) {
    var select = wrap.querySelector("select");
    var option = select && Array.prototype.filter.call(select.options, function (item) {
      return item.value === value;
    })[0];
    var current = wrap.querySelector(".lang-current");
    if (current && option) current.textContent = option.textContent;
    var button = wrap.querySelector(".lang-trigger");
    if (button && option) button.setAttribute("aria-label", (select.getAttribute("aria-label") || "Language") + ": " + option.textContent);
    wrap.querySelectorAll(".lang-option").forEach(function (item) {
      item.setAttribute("aria-selected", item.dataset.value === value ? "true" : "false");
    });
  }

  function closeMenus(except) {
    document.querySelectorAll(".lang-switch.is-open").forEach(function (wrap) {
      if (wrap === except) return;
      wrap.classList.remove("is-open");
      var button = wrap.querySelector(".lang-trigger");
      if (button) button.setAttribute("aria-expanded", "false");
    });
  }

  function paintMaintenance() {
    var panel = document.querySelector(".maint .ok");
    if (!panel || panel.querySelector(".maint-layout")) return;
    panel.className = "maint-layout";
    // Only show a countdown when the reopening time is actually in the future;
    // an empty or already-passed time means "closed indefinitely" (toggle-driven).
    var cd = "";
    try {
      var until = window.ADV && window.ADV.maintUntil, when = until ? Date.parse(until) : NaN;
      if (isFinite(when) && when > Date.now()) {
        cd = '<div class="maint-countdown" aria-label="' + translate("Estimated reopening") + '" aria-live="off"><div><b id="cdD">00</b><small>' + T("Days") + '</small></div><div><b id="cdH">00</b><small>' + T("Hours") + '</small></div><div><b id="cdM">00</b><small>' + T("Minutes") + '</small></div><div><b id="cdS">00</b><small>' + T("Seconds") + '</small></div></div>' +
          '<p class="maint-note"><span class="maint-pulse"></span><span id="cdnote">' + T("Estimated reopening") + '</span></p>';
      }
    } catch (e) {}
    var S = window.ST || {};
    var waNumber = String(S.whats || "").replace(/[^0-9]/g, "");
    var mailTo = String(S.email || "");
    var actions = '<div class="maint-actions"><span class="maint-help">' + translate("Need help? Our team is still here.") + '</span>' +
      (waNumber ? '<a class="maint-btn wa" href="https://wa.me/' + waNumber + '" target="_blank" rel="noopener">' + ic("message") + '<span>' + translate("Chat on WhatsApp") + '</span></a>' : "") +
      (mailTo ? '<a class="maint-btn mail" href="mailto:' + mailTo.replace(/"/g, "") + '">' + ic("mail") + '<span>' + translate("Email support") + '</span></a>' : "") +
      '</div>';
    var steps = '<div class="maint-grid">' +
      '<div class="maint-step">' + ic("package") + '<b>' + translate("Updating the catalogue") + '</b><span>' + translate("New arrivals are being added across every category.") + '</span></div>' +
      '<div class="maint-step">' + ic("sparkles") + '<b>' + translate("Improving speed and security") + '</b><span>' + translate("Faster pages and a smoother, safer checkout.") + '</span></div>' +
      '<div class="maint-step">' + ic("shield") + '<b>' + translate("Final quality checks") + '</b><span>' + translate("Everything is tested before we reopen.") + '</span></div>' +
      '</div>';
    panel.innerHTML =
      '<div class="maint-top"><a class="maint-brand" href="/" aria-label="' + esc((window.ADV && window.ADV.storeName) || "Beestor") + '"><span class="maint-avatar"><img src="/assets/img/logo.png" alt=""><i class="maint-dot" aria-hidden="true"></i></span><span class="maint-brand-name">' + esc((window.ADV && window.ADV.storeName) || "Beestor") + '</span></a>' +
      '<label class="maint-language-label"><span>' + translate("Language") + '</span><select id="lang" class="lsel" aria-label="' + translate("Language") + '">' + LO() + '</select></label></div>' +
      '<div class="maint-card glass"><div class="maint-copy"><span class="maint-status"><i></i>' + translate("Maintenance in progress") + '</span>' +
      '<h1>' + translate("Store closed for maintenance") + '</h1><p class="maint-message" data-maint-message></p>' +
      cd + actions +
      '<div class="maint-thanks">' + translate("Thank you for your patience while we make Beestor better.") + '</div></div>' +
      '<div class="maint-art" aria-hidden="true"><svg viewBox="0 0 480 360" role="img" aria-label="' + translate("Maintenance illustration") + '">' +
      '<defs><linearGradient id="maint-bg" x1="0" y1="0" x2="1" y2="1"><stop stop-color="#fff1f1"/><stop offset="1" stop-color="#ffe0e2"/></linearGradient><linearGradient id="maint-red" x1="0" y1="0" x2="1" y2="1"><stop stop-color="#ff555c"/><stop offset="1" stop-color="#c40d1c"/></linearGradient></defs>' +
      '<circle cx="258" cy="176" r="146" fill="url(#maint-bg)"/><circle cx="372" cy="68" r="16" fill="#ffb4b8"/><circle cx="111" cy="99" r="9" fill="#f3a4a8"/>' +
      '<path d="M104 283h270" stroke="#d8babc" stroke-width="5" stroke-linecap="round"/><rect x="143" y="203" width="185" height="80" rx="12" fill="#fff" stroke="#e9c6c8" stroke-width="4"/><path d="M159 220h68v63h-68z" fill="url(#maint-red)"/><path d="M227 220h83v63h-83z" fill="#f5d6d8"/><path d="M227 220v63m-68-32h68" stroke="#fff" stroke-width="5"/>' +
      '<path d="M189 203v-23l18-12 18 12v23" fill="#fff" stroke="#c40d1c" stroke-width="4" stroke-linejoin="round"/><circle cx="207" cy="184" r="4" fill="#c40d1c"/>' +
      '<path d="M323 115a42 42 0 1 0 8 54l-19-12-5 11-13-7 5-11-16-10 10-17 16 10 8-11 13 7-6 11 17 11a42 42 0 0 0-18-36z" fill="url(#maint-red)"/><circle cx="315" cy="153" r="10" fill="#fff"/>' +
      '<path d="M113 242v-42a28 28 0 0 1 56 0v42" fill="#342328"/><circle cx="141" cy="191" r="20" fill="#f2b7a4"/><path d="M119 190c0-24 40-32 46-4-14-4-25-13-25-13s-8 15-21 17z" fill="#342328"/><path d="M105 243c5-24 21-34 36-34s31 10 36 34v31h-72z" fill="url(#maint-red)"/><path d="M119 238l18 14 18-14" fill="none" stroke="#fff" stroke-width="4"/><path d="M123 273l-5 10m39-10 5 10" stroke="#342328" stroke-width="8" stroke-linecap="round"/>' +
      '<path d="M350 226h34v57h-34z" fill="#fff" stroke="#e9c6c8" stroke-width="4"/><path d="M350 244h34v39h-34z" fill="#c40d1c"/><path d="M360 226v-10a7 7 0 0 1 14 0v10" fill="none" stroke="#c40d1c" stroke-width="4"/>' +
      '</svg><span class="maint-art-caption">' + translate("Back soon") + '</span></div></div>' +
      steps +
      '<div class="maint-footer"><span>Beestor · ' + translate("We are making Beestor even better.") + '</span><span class="maint-social">' + T("Follow us") + ' <a href="' + SIG() + '" target="_blank" rel="noopener" aria-label="Instagram">' + ic("instagram") + '</a><a href="' + STK() + '" target="_blank" rel="noopener" aria-label="TikTok">' + ic("tiktok") + '</a></span></div>';
    var message = panel.querySelector("[data-maint-message]");
    if (message) message.textContent = ADV.maintMsg || T("We are improving your experience. Check back soon.");
  }

  document.addEventListener("click", function (event) {
    var option = event.target.closest(".lang-option");
    if (option) {
      var wrap = option.closest(".lang-switch");
      var select = wrap && wrap.querySelector("select");
      if (!select) return;
      select.value = option.dataset.value;
      updateControl(wrap, select.value);
      closeMenus();
      select.dispatchEvent(new Event("change", { bubbles: true }));
      return;
    }
    var trigger = event.target.closest(".lang-trigger");
    if (trigger) {
      var container = trigger.closest(".lang-switch");
      var opening = !container.classList.contains("is-open");
      closeMenus(container);
      container.classList.toggle("is-open", opening);
      trigger.setAttribute("aria-expanded", opening ? "true" : "false");
      return;
    }
    if (!event.target.closest(".lang-switch")) closeMenus();
  });

  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape") {
      var open = document.querySelector(".lang-switch.is-open");
      if (open) {
        closeMenus();
        var trigger = open.querySelector(".lang-trigger");
        if (trigger) trigger.focus();
      }
    } else if ((event.key === "ArrowDown" || event.key === "ArrowUp") && event.target.matches(".lang-trigger")) {
      event.preventDefault();
      var wrap = event.target.closest(".lang-switch");
      closeMenus(wrap);
      wrap.classList.add("is-open");
      event.target.setAttribute("aria-expanded", "true");
      var items = wrap.querySelectorAll(".lang-option");
      if (items.length) items[event.key === "ArrowDown" ? 0 : items.length - 1].focus();
    } else if ((event.key === "ArrowDown" || event.key === "ArrowUp") && event.target.matches(".lang-option")) {
      event.preventDefault();
      var options = event.target.closest(".lang-switch").querySelectorAll(".lang-option");
      var index = Array.prototype.indexOf.call(options, event.target);
      options[(index + (event.key === "ArrowDown" ? 1 : options.length - 1)) % options.length].focus();
    }
  });

  /* ---- بحث بملء الشاشة: أيقونة في الشريط تفتح لوحة بحث ---- */
  var SRCH = {
    ar: { search: "ابحث عن منتج", close: "إغلاق", none: "لا توجد منتجات مطابقة. جرّب كلمة أو فئة أخرى." },
    fr: { search: "Rechercher un produit", close: "Fermer", none: "Aucun produit trouvé. Essayez un autre mot ou une autre catégorie." },
    en: { search: "Search products", close: "Close", none: "No products match. Try another word or category." }
  };

  function srchLabel(key) {
    var d = document.documentElement.lang || "en";
    return (SRCH[d] && SRCH[d][key]) || SRCH.en[key];
  }

  function buildSearch() {
    var panel = document.getElementById("srchpanel");
    if (panel) return panel;
    panel = document.createElement("div");
    panel.id = "srchpanel";
    panel.className = "srch-panel";
    panel.setAttribute("aria-hidden", "true");
    var cats = typeof CATS !== "undefined" ? CATS.map(function (c) {
      return '<a class="pill" href="/shop-' + c[0] + '">' + c[1] + "</a>";
    }).join("") : "";
    panel.innerHTML =
      '<div class="srch-in"><form class="srch-form" data-f="search" role="search">' +
      (typeof ic === "function" ? ic("search") : "") +
      '<input id="hq" name="hq" type="search" autocomplete="off" placeholder="' + srchLabel("search") + '" aria-label="' + srchLabel("search") + '">' +
      '<button type="button" class="srch-close" data-srch-close aria-label="' + srchLabel("close") + '">' +
      (typeof ic === "function" ? ic("x") : "\u2715") + "</button></form>" +
      '<div class="srch-cats">' + cats + "</div>" +
      '<div class="srch-results" id="srchresults"></div></div>';
    document.body.appendChild(panel);
    return panel;
  }

  function openSearch() {
    var panel = buildSearch();
    panel.classList.add("open");
    panel.setAttribute("aria-hidden", "false");
    document.documentElement.style.overflow = "hidden";
    var input = panel.querySelector("#hq");
    if (input) {
      input.value = "";
      setTimeout(function () { try { input.focus(); } catch (e) {} }, 60);
    }
    fillResults("");
  }

  function closeSearch() {
    var panel = document.getElementById("srchpanel");
    if (!panel || !panel.classList.contains("open")) return;
    panel.classList.remove("open");
    panel.setAttribute("aria-hidden", "true");
    document.documentElement.style.overflow = "";
  }

  function fillResults(value) {
    var box = document.getElementById("srchresults");
    if (!box) return;
    var q = String(value || "").trim().toLowerCase();
    if (!q || typeof window.VP !== "function") { box.innerHTML = ""; return; }
    var t = typeof window.T === "function" ? window.T : function (s) { return s; };
    var hits = window.VP().filter(function (p) {
      return String(t(p.n)).toLowerCase().indexOf(q) > -1;
    }).slice(0, 8);
    box.innerHTML = hits.length ? hits.map(function (p) {
      var media = p.img
        ? '<img src="' + window.esc(p.img) + '" alt="">'
        : (typeof ic === "function" ? ic(p.i) : "");
      return '<a class="srch-item" href="/product-' + p.id + '"><span class="thumb">' + media +
        "</span><b>" + window.esc(p.n) + '</b><span class="price">' + p.p + " MAD</span></a>";
    }).join("") : '<p class="srch-empty">' + srchLabel("none") + "</p>";
  }

  document.addEventListener("click", function (event) {
    var target = event.target;
    if (!target || !target.closest) return;
    if (target.closest("#srch")) { openSearch(); return; }
    if (target.closest("[data-srch-close]") || target.closest(".srch-item") || target.id === "srchpanel") closeSearch();
  });

  document.addEventListener("input", function (event) {
    if (event.target && event.target.id === "hq") fillResults(event.target.value);
  });

  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape") closeSearch();
  });

  document.addEventListener("submit", function (event) {
    var target = event.target;
    if (target && target.closest && target.closest("#srchpanel")) closeSearch();
  });

  /* ---- شريط تنبيه عند فقدان الاتصال (يعمل داخل التطبيق والموقع) ---- */
  var NET = {
    ar: "لا يوجد اتصال بالإنترنت — تحقّق من الشبكة ثم أعد المحاولة",
    fr: "Pas de connexion Internet — vérifiez votre réseau puis réessayez",
    en: "You're offline — check your connection and try again"
  };

  function netLabel() {
    var d = document.documentElement.lang || "en";
    return NET[d] || NET.en;
  }

  function buildNetBanner() {
    var el = document.getElementById("netbanner");
    if (el) return el;
    el = document.createElement("div");
    el.id = "netbanner";
    el.className = "net-banner";
    el.setAttribute("role", "status");
    el.setAttribute("aria-live", "polite");
    el.innerHTML = '<span class="net-dot" aria-hidden="true"></span><span class="net-text"></span>';
    document.body.appendChild(el);
    return el;
  }

  /* يعتمد الشريط على دليل حقيقي بفشل الشبكة، لا على إشارة المتصفح وحدها:
     navigator.onLine كثيرًا ما يبلّغ خطأً (VPN، بروكسي، فحص اتصال ويندوز)،
     لذلك نؤكّد الحالة بطلب فعلي. نستخدم HEAD لأن Service Worker يتجاهله
     فيمرّ الطلب إلى الشبكة الحقيقية بدل أن يجيب من الكاش. */
  var netBusy = false, netChecked = 0;
  /* لوحة التحكم لا تحمّل أنماط شريط الاتصال (فهي في ملف أنماط المتجر)، فيظهر
     بلا تنسيق ودائمًا. لذلك لا نبنيه داخل اللوحة إطلاقًا. */
  var HIDE_NET = !!(document.body && document.body.classList.contains("admin-shell")) ||
    /^\/admin(\.html)?$/.test(location.pathname);

  function netApply(show) {
    if (HIDE_NET) return;
    var el = buildNetBanner();
    var text = el.querySelector(".net-text");
    if (text) text.textContent = netLabel();
    el.classList.toggle("show", !!show);
  }

  function netProbe(done) {
    var ctrl = null, timer;
    try { ctrl = new AbortController(); } catch (e) {}
    timer = setTimeout(function () { try { if (ctrl) ctrl.abort(); } catch (e) {} done(false); }, 4500);
    var opts = { method: "HEAD", cache: "no-store" };
    if (ctrl) opts.signal = ctrl.signal;
    fetch("/favicon.svg?net=" + Date.now(), opts)
      .then(function () { clearTimeout(timer); done(true); })
      .catch(function () { clearTimeout(timer); done(false); });
  }

  function updateNet(force) {
    if (HIDE_NET) return;
    if (navigator.onLine !== false) { netApply(false); netChecked = Date.now(); return; }
    // المتصفح يقول إننا دون اتصال: أكّد قبل إظهار التنبيه للمستخدم.
    if (netBusy || (!force && Date.now() - netChecked < 5000)) return;
    netBusy = true;
    netProbe(function (ok) {
      netBusy = false; netChecked = Date.now();
      netApply(!ok);
    });
  }

  window.addEventListener("online", function () { netApply(false); netChecked = Date.now(); });
  window.addEventListener("offline", function () { updateNet(true); });
  document.addEventListener("visibilitychange", function () {
    if (!document.hidden) updateNet(false);
  });

  var observer = null;

  function refresh() {
    /* Detach while we touch the DOM. refresh() itself adds the language
       switcher and the offline banner (and rewrites the banner text), so an
       attached observer would record our own writes and fire again on the
       next microtask - an endless loop that freezes the whole page. */
    if (observer) observer.disconnect();
    paintMaintenance();
    languageControls(document);
    updateNet(false);
    if (observer) observer.observe(document.documentElement, { childList: true, subtree: true });
  }

  refresh();
  observer = new MutationObserver(refresh);
  observer.observe(document.documentElement, { childList: true, subtree: true });
})();
