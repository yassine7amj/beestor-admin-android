/* Beestor – كشف المنصة وتفعيل التجربة الأصلية.
   تُحمَّل في <head> قبل الرسم لتجنّب وميض التصميم، ويُضاف فيها:
   platform-android أو platform-ios أو platform-web بالإضافة إلى is-native. */
(function () {
  "use strict";

  var cap = window.Capacitor;
  var native = !!(cap && typeof cap.isNativePlatform === "function" && cap.isNativePlatform());
  var platform = cap && typeof cap.getPlatform === "function" ? cap.getPlatform() : "web";
  var ua = navigator.userAgent || "";
  var touch = "ontouchend" in window;

  if (platform !== "ios" && platform !== "android") {
    var isIPad = /iPad/.test(ua) || (/Macintosh/.test(ua) && touch);
    platform = isIPad || /iPhone|iPod/.test(ua) ? "ios" : /Android/i.test(ua) ? "android" : "web";
  }

  var root = document.documentElement;
  root.classList.add("platform-" + platform);
  root.setAttribute("data-platform", platform);
  if (native) root.classList.add("is-native");

  // لون شريط المتصفح: أندرويد يتبع هوية المتجر، وiOS يطابق خلفية التطبيق.
  var meta = document.querySelector('meta[name="theme-color"]');
  if (meta && !native) meta.setAttribute("content", platform === "ios" ? "#08080a" : "#c40d1c");

  // أندرويد: موجة Material عند لمس الأزرار والشرائح.
  if (platform === "android") {
    document.addEventListener(
      "pointerdown",
      function (e) {
        var el = e.target && e.target.closest ? e.target.closest(".btn,.pill") : null;
        if (!el || el.disabled) return;
        var r = el.getBoundingClientRect();
        var d = Math.max(r.width, r.height);
        var s = document.createElement("span");
        s.className = "pf-ripple";
        s.style.width = s.style.height = d + "px";
        s.style.left = e.clientX - r.left - d / 2 + "px";
        s.style.top = e.clientY - r.top - d / 2 + "px";
        el.appendChild(s);
        setTimeout(function () {
          if (s.parentNode) s.parentNode.removeChild(s);
        }, 600);
      },
      { passive: true }
    );
  }

  if (!native) return;

  // التطبيق الأصلي: امنع تسجيل Service Worker (يخدم Capacitor الملفات محليًا)
  // وافتح الروابط الخارجية في متصفح النظام بدل حبس المستخدم داخل التطبيق.
  window.addEventListener("load", function () {
    var plugins = (window.Capacitor && window.Capacitor.Plugins) || {};
    try {
      if (plugins.StatusBar) {
        plugins.StatusBar.setStyle({ style: "DARK" });
        if (platform === "android") plugins.StatusBar.setBackgroundColor({ color: "#08080a" });
      }
    } catch (e) {}
  });

  document.addEventListener(
    "click",
    function (e) {
      var a = e.target && e.target.closest ? e.target.closest("a[href]") : null;
      if (!a) return;
      var href = a.getAttribute("href") || "";
      if (!/^(https?:|mailto:|tel:|whatsapp:)/i.test(href)) return;
      if (a.href.indexOf(location.origin) === 0) return;
      e.preventDefault();
      window.open(a.href, "_system");
    },
    true
  );
})();
