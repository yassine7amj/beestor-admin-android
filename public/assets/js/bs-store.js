// ----------------------------------------------------------------------
// Beestor data bridge (Realtime Database edition).
//
// The store (index.html) and the admin panel (admin.html) keep their data
// in localStorage under "bs_*" keys. This file adds a real, FREE backend
// without rewriting those screens:
//
//   • When FIREBASE_CONFIG is filled in, every "bs_*" collection is
//     mirrored to Firebase Realtime Database and kept live in both
//     directions.
//   • When it is NOT configured (still "REPLACE_*"), this file does
//     nothing at all and the site keeps running in local demo mode.
//
// It also exposes window.BS with helpers used by the admin login.
//
// Why Realtime Database (not Firestore)? RTDB works on the free Spark
// plan and can be created from the console without a billing account.
// ----------------------------------------------------------------------
(function () {
  var CFG = window.FIREBASE_CONFIG || {};
  var configured = !!(CFG.apiKey && !/^REPLACE/.test(String(CFG.apiKey)));
  var ADMIN = window.BEESTOR_ADMIN || {};

  // ---------------- not configured: inert shim ----------------
  if (!configured) {
    window.BS = {
      configured: false,
      onAuth: function (cb) { cb(null); return function () {}; },
      login: function () { return Promise.reject(new Error("Firebase not configured")); },
      changePassword: function () { return Promise.reject(new Error("Firebase not configured")); },
      sendReset: function () { return Promise.reject(new Error("Firebase not configured")); },
      checkResetCode: function () { return Promise.reject(new Error("Firebase not configured")); },
      completeReset: function () { return Promise.reject(new Error("Firebase not configured")); },
      applyEmailAction: function () { return Promise.reject(new Error("Firebase not configured")); },
      logout: function () { return Promise.resolve(); },
      isOwner: function () { return false; },
      isMainOwner: function () { return false; },
      role: function () { return ""; },
      uploadImage: function () { return Promise.reject(new Error("Firebase not configured")); },
      removeDoc: function () { return Promise.resolve(); },
      clearCols: function () { return Promise.resolve(); },
      notifyOrder: function () { return Promise.resolve(); },
      notifyMessage: function () { return Promise.resolve(); },
    };
    return;
  }

  var SDK = "https://www.gstatic.com/firebasejs/10.14.1/";
  // Loading the SDK can fail for reasons outside this page: an offline CDN, a
  // network filter, an extension, or a flaky first paint. Retry a few times
  // before giving up, then fall back to REST polling (see bindRest) so the
  // store shows the live catalogue instead of freezing on whatever this
  // browser happened to cache earlier.
  function loadSdk(n) {
    return Promise.all([
      import(SDK + "firebase-app.js"),
      import(SDK + "firebase-database.js"),
      import(SDK + "firebase-auth.js"),
    ]).then(function (m) {
      var inst = m[0].initializeApp(CFG);
      return { dbf: m[1], auth: m[2], db: m[1].getDatabase(inst), ai: m[2].getAuth(inst) };
    }).catch(function (e) {
      if (n <= 1) throw e;
      return new Promise(function (r) { setTimeout(r, 900); }).then(function () { return loadSdk(n - 1); });
    });
  }
  var ready = loadSdk(3);

  // ---------------- REST fallback (SDK unreachable) ----------------
  // The public nodes ("products", "settings", "advanced", "coupons") are
  // readable without signing in, so when the SDK never loads we can still pull
  // the live catalogue over plain REST. Without this the store keeps rendering
  // whatever this browser happened to cache earlier — old rows that carry no
  // description — and members see a frozen catalogue.
  var REST = String(CFG.databaseURL || "").replace(/\/+$/, "");
  function bindRest() {
    if (!REST) return;
    var FEED = [
      { key: "bs_products", path: "products", list: true },
      { key: "bs_coupons", path: "coupons", list: true },
      { key: "bs_settings", path: "settings/main" },
      { key: "bs_adv", path: "advanced/main" },
    ];
    var etags = {};

    function write(item, val) {
      if (item.list) {
        applyLocal(item.key, Object.keys(val || {}).map(function (id) {
          return Object.assign({ id: id }, val[id]);
        }));
        return;
      }
      var cur = {};
      try { cur = JSON.parse(localStorage.getItem(item.key) || "{}") || {}; } catch (e) {}
      applyLocal(item.key, Object.assign({}, cur, val || {}));
    }

    // The Realtime Database returns an ETag when asked for one, and answers
    // 304 when nothing changed — so the poll stays cheap even though product
    // photos are stored inline as (large) data URLs.
    function pull(item) {
      var headers = { "X-Firebase-ETag": "true" };
      if (etags[item.path]) headers["if-none-match"] = etags[item.path];
      return fetch(REST + "/" + item.path + ".json", { headers: headers, cache: "no-store" })
        .then(function (r) {
          var et = r.headers.get("ETag");
          if (et) etags[item.path] = et;
          if (r.status === 304) return false;
          if (!r.ok) throw new Error("HTTP " + r.status);
          return r.json().then(function (v) { write(item, v); return true; });
        })
        .catch(function () { return false; });
    }

    function cycle() {
      Promise.all(FEED.map(pull)).then(function (done) {
        if (done.indexOf(true) > -1) announce();
      });
    }

    cycle();
    setInterval(cycle, 20000);
    addEventListener("online", cycle);
  }
  ready.catch(bindRest);

  // ---------------- helpers ----------------
  var txt = function (v, n) { return String(v == null ? "" : v).slice(0, n); };
  var num = function (v) { return typeof v === "number" && isFinite(v) ? v : (parseFloat(v) || 0); };

  // Dynamic roles: the main owner (BEESTOR_ADMIN) is always "owner"; everyone
  // else is looked up in the staff registry (bs_staff, mirrored to RTDB). A
  // disabled record (on === false) has no role, so access is revoked.
  function staffRegistry() {
    var reg = {};
    try { reg = JSON.parse(localStorage.getItem("bs_staff") || "{}") || {}; } catch (e) {}
    return (reg && typeof reg === "object" && !Array.isArray(reg)) ? reg : {};
  }
  function roleOf(u) {
    if (!u) return "";
    var oid = /^REPLACE/.test(String(ADMIN.uid || "")) ? "" : String(ADMIN.uid);
    var mail = ADMIN.email || "";
    if ((!!oid && u.uid === oid) || (!!mail && u.email === mail)) return "owner";
    var rec = staffRegistry()[u.uid];
    if (rec && rec.on === false) return "";
    if (rec && rec.role) return rec.role;
    if ((ADMIN.staff || []).indexOf(u.uid) > -1) return "staff"; // legacy hard-coded list
    return "";
  }

  // Orders get a strict stored shape (code, not id).
  function orderToDB(o) {
    return {
      code: txt(o.code || o.id, 20),
      ts: num(o.ts),
      n: txt(o.n, 100),
      p: txt(o.p, 20),
      c: txt(o.c, 80),
      a: txt(o.a, 300),
      pay: "cod",
      items: (o.items || []).slice(0, 50).map(function (i) {
        return { id: String(i.id), n: txt(i.n, 100), p: num(i.p), q: Math.max(1, parseInt(i.q, 10) || 1) };
      }),
      s: num(o.s), sh: num(o.sh), dc: num(o.dc), t: num(o.t),
      cp: txt(o.cp, 30),
      st: o.st || "new",
      // Signed-in customer this order belongs to (empty for guest checkouts).
      // Used by the store to list "my orders" through a uid-scoped query.
      uid: txt(o.uid, 64),
      em: txt(o.em, 200),
    };
  }
  function orderFromDB(d) { var o = Object.assign({}, d); o.id = d.code || d.id; return o; }

  function msgToDB(m) { return { n: txt(m.n, 100), e: txt(m.e, 200), m: txt(m.m, 2000), ts: num(m.ts), rd: !!m.rd }; }
  function msgFromDB(d) { return Object.assign({}, d); }

  // localStorage key -> RTDB node + how to map it.
  var COLS = {
    bs_products: { col: "products", id: function (x) { return sanitize(String(x.id)); } },
    bs_orders:   { col: "orders", id: function (x) { return sanitize(String(x.code || x.id)); }, toDB: orderToDB, fromDB: orderFromDB },
    bs_msgs:     { col: "messages", id: function (x) { return sanitize(String(x.id || ("M" + x.ts))); }, toDB: msgToDB, fromDB: msgFromDB },
    bs_subs:     { col: "subscribers", id: function (x) { return sanitize(String(x.email)); }, fromDB: function (d) { return { email: d.id, ts: d.ts }; } },
    bs_coupons:  { col: "coupons", id: function (x) { return sanitize(String(x.c)); } },
    bs_reviews:  { col: "reviews", id: function (x) { return sanitize(String(x.id || ("R" + x.ts))); } },
    bs_banners:  { col: "banners", id: function (x) { return sanitize(String(x.id)); } },
    bs_settings: { col: "settings", single: "main" },
    bs_adv:      { col: "advanced", single: "main" },
    bs_staff:    { col: "staff", single: "main" },
  };

  // RTDB keys cannot contain . # $ / [ ]
  function sanitize(k) { return String(k).replace(/[.#$/\[\]]/g, "_"); }

  // ---------------- localStorage mirroring ----------------
  var SP = Object.getPrototypeOf(localStorage);
  var origSet = SP.setItem, origRem = SP.removeItem;
  var pulling = false;          // true while we write backend data into localStorage
  var booted = false;           // true once the first snapshot round has arrived
  var state = {};               // col -> Set of known document ids (from the backend)
  var pending = {};             // col -> latest parsed value awaiting push
  var timers = {};
  var deferred = [];            // localStorage keys changed before the first snapshot
  var remoteEmpty = {};         // col -> true while the backend node holds no data
  var snapKnown = {};           // col -> true once the first backend snapshot arrived
  var authUser = null;          // signed-in Firebase user (null when logged out)

  Object.keys(COLS).forEach(function (k) {
    state[COLS[k].col] = {};
    remoteEmpty[COLS[k].col] = true;
    snapKnown[COLS[k].col] = false;
  });

  SP.setItem = function (key, val) {
    origSet.call(this, key, val);
    if (this !== localStorage || pulling) return;
    var meta = COLS[key];
    if (!meta) return;
    pending[meta.col] = { meta: meta, raw: val };
    if (!booted) { deferred.push(key); return; }
    schedule(meta.col);
  };
  SP.removeItem = function (key) {
    origRem.call(this, key);
    if (this !== localStorage || pulling) return;
    var meta = COLS[key];
    if (!meta) return;
    pending[meta.col] = { meta: meta, raw: meta.single ? "null" : "[]" };
    if (!booted) { deferred.push(key); return; }
    schedule(meta.col);
  };

  function schedule(col) {
    clearTimeout(timers[col]);
    timers[col] = setTimeout(function () { push(col); }, 450);
  }

  function colRef(f, meta) {
    return meta.single ? f.dbf.ref(f.db, meta.col + "/" + meta.single) : f.dbf.ref(f.db, meta.col);
  }

  // A full-list push only ever adds or updates rows; it never deletes a row
  // that exists in the backend. Several devices edit the same catalogue, and a
  // client holding a stale (or still empty) list would otherwise wipe the rows
  // the other members just created. Deleting is always explicit: the screens
  // call removeDoc() / clearCols() when the user really wants a row gone.
  function push(col) {
    var p = pending[col];
    if (!p) return;
    delete pending[col];
    var meta = p.meta;
    ready.then(function (f) {
      var known = state[meta.col] || {};

      if (meta.single) {
        var obj = JSON.parse(p.raw || "null");
        if (obj && typeof obj === "object") {
          delete obj.pass;                              // never store the admin password in the backend
          return f.dbf.set(colRef(f, meta), obj).catch(report(meta.col));
        }
        return f.dbf.remove(colRef(f, meta)).catch(report(meta.col));
      }

      var list = JSON.parse(p.raw || "[]");
      if (!Array.isArray(list)) return;
      var now = Object.assign({}, known);
      var jobs = list.map(function (item) {
        var id = meta.id(item);
        now[id] = true;
        var data = meta.toDB ? meta.toDB(item) : strip(item);
        return f.dbf.set(f.dbf.ref(f.db, meta.col + "/" + id), data).catch(report(meta.col));
      });
      state[meta.col] = now;
      return Promise.all(jobs);
    }).catch(function () {});
  }

  function strip(item) { var o = Object.assign({}, item); delete o.id; return o; }

  // A refused or failed write must never look like a save: the error is logged
  // and broadcast so the open screens can tell the user the change stayed on
  // this device only.
  function report(col) { return function (e) { log(e, col, "write"); }; }
  function log(e, col, op) {
    var code = (e && e.code) || "";
    if (code) console.warn("[BS] sync " + (op || "") + " failed:", code, col || "");
    try {
      window.dispatchEvent(new CustomEvent("bs:syncerror", {
        detail: { col: col || "", op: op || "", code: code, message: (e && e.message) || "" },
      }));
    } catch (x) {}
  }

  // ---------------- backend -> localStorage (live) ----------------
  function applyLocal(key, value) {
    pulling = true;
    try { origSet.call(localStorage, key, JSON.stringify(value)); } catch (e) {}
    pulling = false;
  }

  function announce() {
    clearTimeout(announce.t);
    announce.t = setTimeout(function () {
      try { window.dispatchEvent(new Event("bs:synced")); } catch (e) {}
    }, 80);
  }

  var gotSnapshot = 0;
  var totalSubs = Object.keys(COLS).length;

  function bootFlush() {
    if (booted || gotSnapshot < totalSubs) return;
    booted = true;
    var remaining = deferred.slice();
    deferred = [];
    // Every change made before the first snapshot arrived is pushed now. This is
    // safe because a push only writes the rows it was given (no implicit
    // deletion), so an edit made in the first second of the page life — a new
    // product, an order, a message — can no longer be dropped on the floor.
    remaining.forEach(function (key) {
      var meta = COLS[key];
      if (meta) schedule(meta.col);
    });
    seedEmpty();
  }

  // Upload whatever only exists in this browser for any collection whose backend
  // node is still empty. Needs a signed-in owner (the write rules require auth),
  // so it runs again every time the auth state changes.
  function seedEmpty() {
    if (!booted || !authUser) return;
    Object.keys(COLS).forEach(function (key) {
      var meta = COLS[key], col = meta.col;
      if (!snapKnown[col] || !remoteEmpty[col] || pending[col]) return;
      var raw = null, val = null;
      try { raw = localStorage.getItem(key); } catch (e) {}
      if (raw == null) return;
      try { val = JSON.parse(raw); } catch (e) { return; }
      if (meta.single) {
        if (val && typeof val === "object") { pending[col] = { meta: meta, raw: raw }; schedule(col); }
      } else if (Array.isArray(val) && val.length) {
        pending[col] = { meta: meta, raw: raw };
        schedule(col);
      }
    });
  }

  // Listeners are (re)attached here. The auth-gated paths (staff/orders/
  // messages/subscribers) are rejected when nobody is signed in, and a rejected
  // listener does NOT resume on its own, so we re-bind the first time a user
  // signs in — otherwise a staff member's role record never arrives and the
  // panel falls back to the default role.
  var unsubs = [];
  function bindAll(f) {
    unsubs.forEach(function (un) { try { un(); } catch (e) {} });
    unsubs = [];
    Object.keys(COLS).forEach(function (key) {
      var meta = COLS[key];
      function receive(rows, empty) {
        gotSnapshot++;
        remoteEmpty[meta.col] = !!empty;
        snapKnown[meta.col] = true;
        if (meta.single) {
          var cur = {}; try { cur = JSON.parse(localStorage.getItem(key) || "{}") || {}; } catch (e) {}
          applyLocal(key, Object.assign({}, cur, rows));
        } else if (rows.length || gotSnapshot > totalSubs) {
          applyLocal(key, rows);
        }
        state[meta.col] = {};
        if (Array.isArray(rows)) rows.forEach(function (r) { state[meta.col][meta.id(r)] = true; });

        bootFlush();
        announce();
        seedEmpty();
      }
      function fail(e) { gotSnapshot++; bootFlush(); log(e, meta.col, "read"); }

      unsubs.push(meta.single
        ? f.dbf.onValue(colRef(f, meta), function (snap) {
            receive(snap.val() || {}, !snap.exists());
          }, fail)
        : f.dbf.onValue(colRef(f, meta), function (snap) {
            var val = snap.val() || {};
            receive(Object.keys(val).map(function (id) {
              var d = Object.assign({ id: id }, val[id]);
              return meta.fromDB ? meta.fromDB(d) : d;
            }), !snap.exists());
          }, fail));
    });
  }

  ready.then(function (f) {
    bindAll(f);

    // Seeding needs an authenticated owner; also re-bind on the first sign-in so
    // the auth-gated data (roles, orders, messages) actually loads. Re-check
    // whenever auth changes.
    var hadUser = false;
    f.auth.onAuthStateChanged(f.ai, function (u) {
      authUser = u || null;
      var nowUser = !!u;
      if (nowUser && !hadUser) bindAll(f);
      hadUser = nowUser;
      seedEmpty();
    });
  }).catch(function () {});   // unreachable SDK: bindRest() already took over

  // ---------------- auth ----------------
  window.BS = {
    configured: true,
    // Low-level SDK access for companion modules (bs-auth.js, the customer
    // account system). Resolves with the already-initialized SDK objects
    // { dbf, auth, db, ai }; it never calls initializeApp again because the
    // Firebase app must be created exactly once.
    sdk: function () { return ready; },
    onAuth: function (cb) {
      var un = null, closed = false;
      ready.then(function (f) { if (!closed) un = f.auth.onAuthStateChanged(f.ai, cb); });
      return function () { closed = true; un && un(); };
    },
    login: function (email, pw) {
      return ready.then(function (f) { return f.auth.signInWithEmailAndPassword(f.ai, email, pw); });
    },
    // Change the password of the currently signed-in account (Firebase Auth).
    // The old password stops working immediately afterwards.
    changePassword: function (newPw) {
      return ready.then(function (f) {
        if (!f.ai.currentUser) return Promise.reject(new Error("Not signed in"));
        return f.auth.updatePassword(f.ai.currentUser, newPw);
      });
    },
    // Use Firebase's hosted reset page, then return to Beestor on the canonical
    // domain. The project currently rejects custom email callbackUri updates.
    sendReset: function (email) {
      return ready.then(function (f) {
        return f.auth.sendPasswordResetEmail(f.ai, email, {
          url: "https://beestor.ma/auth-action?result=reset",
          handleCodeInApp: false,
        });
      });
    },
    checkResetCode: function (code) {
      return ready.then(function (f) { return f.auth.verifyPasswordResetCode(f.ai, code); });
    },
    completeReset: function (code, password) {
      return ready.then(function (f) { return f.auth.confirmPasswordReset(f.ai, code, password); });
    },
    applyEmailAction: function (code) {
      return ready.then(function (f) { return f.auth.applyActionCode(f.ai, code); });
    },
    logout: function () {
      return ready.then(function (f) { return f.auth.signOut(f.ai); });
    },
    isOwner: function (u) {
      if (!u) return false;
      // Anyone listed as owner/staff, or holding a role in the staff registry,
      // may use the admin panel.
      var ids = [ADMIN.uid].concat(ADMIN.staff || []).filter(function (x) {
        return x && !/^REPLACE/.test(String(x));
      });
      if (!ids.length) return true;
      if (ids.indexOf(u.uid) > -1) return true;
      return !!roleOf(u);
    },

    // Current role of a signed-in user: "owner" | "manager" | "staff" | "".
    role: function (u) { return roleOf(u); },

    // The main owner only (used to gate owner-only screens like "extended settings").
    isMainOwner: function (u) {
      if (!u) return false;
      var oid = /^REPLACE/.test(String(ADMIN.uid || "")) ? "" : String(ADMIN.uid);
      var mail = ADMIN.email || "";
      return (!!oid && u.uid === oid) || (!!mail && u.email === mail);
    },

    // No Storage on the free plan: compress the photo in the browser and
    // resolve with a data URL that is stored inside the product record.
    // The photo is auto-oriented, flattened to white (no transparency),
    // resized to a sensible max edge and quality-stepped until it fits
    // comfortably inside both localStorage and the Realtime Database.
    uploadImage: function (file) {
      return new Promise(function (resolve, reject) {
        try {
          if (!file || !file.size) { reject(new Error("Empty file")); return; }
          // Accept every image the browser can decode. We only block a file when
          // it explicitly declares a non-image MIME type and has no image
          // extension; when the picker/OS reports no type at all we let the
          // decoder decide, so nothing valid is ever refused as "not an image".
          var knownExt = /\.(jpe?g|jfif|png|gif|webp|bmp|svg|avif|heic|heif|tiff?|ico)$/i.test(String(file.name || ""));
          if (file.type && !/^image\//i.test(file.type) && !knownExt) { reject(new Error("Not an image")); return; }
          if (file.size > 25 * 1024 * 1024) { reject(new Error("Image too large")); return; }
          // Read the file as a data: URL instead of an object URL: the hosting
          // Content-Security-Policy allows img-src 'self' data: https: but not
          // blob:, so a blob: URL is blocked by the browser and the image would
          // never decode ("Could not read the image").
          var img = new Image();
          var fr = new FileReader();
          fr.onload = function () { img.src = String(fr.result || ""); };
          fr.onerror = function () { reject(new Error("Read failed")); };
          img.onload = function () {
            try {
              var MAX = 1100;
              var w = img.naturalWidth || img.width || MAX, h = img.naturalHeight || img.height || MAX;
              if (!w || !h) { reject(new Error("Bad image")); return; }
              if (w > MAX || h > MAX) { var s = Math.min(MAX / w, MAX / h); w = Math.max(1, Math.round(w * s)); h = Math.max(1, Math.round(h * s)); }
              var cv = document.createElement("canvas");
              cv.width = w; cv.height = h;
              var cx = cv.getContext("2d");
              cx.fillStyle = "#ffffff";                    // flatten any transparency
              cx.fillRect(0, 0, w, h);
              cx.imageSmoothingEnabled = true;
              cx.imageSmoothingQuality = "high";
              cx.drawImage(img, 0, 0, w, h);
              var LIMIT = 260000;                          // ~195 KB of binary data
              var q = 0.82, out = cv.toDataURL("image/jpeg", q);
              while (out.length > LIMIT && q > 0.45) { q = Math.round((q - 0.1) * 100) / 100; out = cv.toDataURL("image/jpeg", q); }
              if (out.length > LIMIT) {                     // still heavy: scale the canvas down once and retry
                var f = Math.sqrt(LIMIT / out.length) * 0.92;
                var w2 = Math.max(240, Math.round(w * f)), h2 = Math.max(240, Math.round(h * f));
                var cv2 = document.createElement("canvas"); cv2.width = w2; cv2.height = h2;
                var cx2 = cv2.getContext("2d"); cx2.fillStyle = "#ffffff"; cx2.fillRect(0, 0, w2, h2); cx2.drawImage(cv, 0, 0, w2, h2);
                out = cv2.toDataURL("image/jpeg", 0.75);
              }
              if (!/^data:image\/jpeg/i.test(out)) { reject(new Error("Bad image")); return; }
              resolve(out);
            } catch (e) { reject(e); }
          };
          img.onerror = function () { reject(new Error(/heic|heif/i.test(file.type + " " + file.name) ? "HEIC unsupported" : "Decode failed")); };
          fr.readAsDataURL(file);
        } catch (e) { reject(e); }
      });
    },

    // Explicit row deletion ("bs_products" + product id, "bs_staff" + uid, …).
    // Saving a list never deletes anything on its own, so every screen that
    // really removes a row has to call this.
    removeDoc: function (colKey, id) {
      var meta = COLS[colKey];
      if (!meta) return Promise.resolve();
      return ready.then(function (f) {
        var sid = sanitize(String(id == null ? "" : id));
        var path = meta.single ? meta.col + "/" + meta.single + "/" + sid : meta.col + "/" + sid;
        if (state[meta.col]) delete state[meta.col][sid];
        return f.dbf.remove(f.dbf.ref(f.db, path)).catch(report(meta.col));
      });
    },

    // Empty whole collections (used by "reset store data").
    clearCols: function (colKeys) {
      return ready.then(function (f) {
        return Promise.all((colKeys || []).map(function (k) {
          var meta = COLS[k];
          if (!meta) return null;
          state[meta.col] = {};
          return f.dbf.remove(colRef(f, meta)).catch(report(meta.col));
        }));
      });
    },

    // Optional owner notification: set the webhook URL from the admin
    // "extended settings" page (bs_adv.notifyUrl) or window.BEESTOR_NOTIFY_URL.
    notifyOrder: function (order) {
      var adv = {};
      try { adv = JSON.parse(localStorage.getItem("bs_adv") || "{}") || {}; } catch (e) {}
      var url = adv.notifyUrl || window.BEESTOR_NOTIFY_URL;
      if (!url) return Promise.resolve();
      return fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(order),
      }).catch(function () {});
    },

    // Optional owner notification for contact-form messages: email the message
    // to the store address (window.BEESTOR_CONTACT_EMAIL) or a custom webhook.
    notifyMessage: function (msg) {
      var to = String(window.BEESTOR_CONTACT_EMAIL || "").trim();
      var url = window.BEESTOR_CONTACT_WEBHOOK || (to ? "https://formsubmit.co/ajax/" + encodeURIComponent(to) : "");
      if (!url) return Promise.resolve();
      return fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json", "Accept": "application/json" },
        body: JSON.stringify({ name: msg.n, email: msg.e, message: msg.m, _subject: "New message \u2013 Beestor" }),
      }).catch(function () {});
    },
  };
})();
