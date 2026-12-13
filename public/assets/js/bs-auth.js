// ----------------------------------------------------------------------
// Beestor customer accounts (bs-auth.js).
//
// Customer sign-up / sign-in / profile, kept completely separate from the
// admin/merchant area:
//   • Authentication uses Firebase Auth (email + password).
//   • Profile data lives under the "customers/{uid}" node, which only that
//     customer (and the store owner) can read or write.
//   • "My orders" is read through a uid-scoped query on "orders" so a
//     customer only ever sees their own orders.
//
// This module never initializes Firebase itself: it borrows the app created
// by bs-store.js through window.BS.sdk() so the SDK is created exactly once.
// ----------------------------------------------------------------------
(function () {
  var BS = window.BS;
  if (!BS || !BS.configured || typeof BS.sdk !== "function") {
    // No backend (demo mode) or the bridge is not present: expose a safe stub
    // so the store screens can render without errors.
    window.BSA = {
      available: false,
      ready: Promise.resolve(null),
      user: function () { return null; },
      profile: function () { return null; },
      onAuth: function (cb) { try { cb(null, null); } catch (e) {} return function () {}; },
      signup: function () { return Promise.reject(new Error("Accounts are unavailable right now.")); },
      login: function () { return Promise.reject(new Error("Accounts are unavailable right now.")); },
      logout: function () { return Promise.resolve(); },
      resetPw: function () { return Promise.reject(new Error("Accounts are unavailable right now.")); },
      changePw: function () { return Promise.reject(new Error("Accounts are unavailable right now.")); },
      save: function () { return Promise.reject(new Error("Accounts are unavailable right now.")); },
      saveWish: function () { return Promise.resolve(); },
      recordOrder: function () { return Promise.resolve(); },
      myOrders: function () { return Promise.resolve([]); },
      del: function () { return Promise.reject(new Error("Accounts are unavailable right now.")); },
    };
    return;
  }

  var sdkP = null;
  function sdk() {
    if (!sdkP) sdkP = BS.sdk();
    return sdkP;
  }

  var user = null;      // signed-in Firebase user (null when logged out)
  var prof = null;      // cached customers/{uid} object
  var watchers = [];

  function emit() {
    watchers.slice().forEach(function (cb) { try { cb(user, prof); } catch (e) {} });
  }

  function profileRef(f, uid) { return f.dbf.ref(f.db, "customers/" + uid); }

  function loadProfile(f, u) {
    return f.dbf.get(profileRef(f, u.uid)).then(function (snap) {
      return (snap.exists() ? snap.val() : null) || null;
    }).catch(function () { return null; });
  }

  function writeProfile(f, u, data) {
    return f.dbf.update(profileRef(f, u.uid), data);
  }

  // The wishlist is kept in localStorage for guests and mirrored to the
  // account once signed in. On sign-in the two lists are unioned so nothing
  // the visitor saved before creating an account is ever lost.
  function mergeWish(f, u) {
    var local = [];
    try { local = JSON.parse(localStorage.getItem("bs_wish") || "[]") || []; } catch (e) {}
    if (!Array.isArray(local)) local = [];
    var remote = (prof && Array.isArray(prof.wl)) ? prof.wl : [];
    var seen = {}, out = [];
    remote.concat(local).forEach(function (x) {
      x = String(x == null ? "" : x);
      if (x && !seen[x]) { seen[x] = 1; out.push(x); }
    });
    try { localStorage.setItem("bs_wish", JSON.stringify(out)); } catch (e) {}
    var changed = out.length !== remote.length;
    if (changed) writeProfile(f, u, { wl: out }).catch(function () {});
    prof.wl = out;
  }

  var ready = sdk().then(function (f) {
    f.auth.onAuthStateChanged(f.ai, function (u) {
      user = u || null;
      if (!user) { prof = null; emit(); return; }
      loadProfile(f, user).then(function (p) {
        prof = p || { e: user.email || "", n: user.displayName || "" };
        if (!prof.e) prof.e = user.email || "";
        if (!prof.n) prof.n = user.displayName || "";
        mergeWish(f, user);
        emit();
      });
    });
    return f;
  }).catch(function () { return null; });

  window.BSA = {
    available: true,
    ready: ready,
    user: function () { return user; },
    profile: function () { return prof; },

    onAuth: function (cb) {
      watchers.push(cb);
      try { cb(user, prof); } catch (e) {}
      return function () {
        var i = watchers.indexOf(cb);
        if (i > -1) watchers.splice(i, 1);
      };
    },

    signup: function (email, pw, name) {
      return ready.then(function (f) {
        if (!f) throw new Error("Accounts are unavailable right now.");
        return f.auth.createUserWithEmailAndPassword(f.ai, email, pw).then(function (cred) {
          var u = cred.user;
          var ops = [writeProfile(f, u, { e: email, n: name || "", ts: Date.now() })];
          if (name) ops.push(f.auth.updateProfile(u, { displayName: name }).catch(function () {}));
          return Promise.all(ops).then(function () {
            try { f.auth.sendEmailVerification(u).catch(function () {}); } catch (e) {}
            return u;
          });
        });
      });
    },

    login: function (email, pw) {
      return ready.then(function (f) {
        if (!f) throw new Error("Accounts are unavailable right now.");
        return f.auth.signInWithEmailAndPassword(f.ai, email, pw);
      });
    },

    logout: function () {
      return ready.then(function (f) { return f ? f.auth.signOut(f.ai) : null; });
    },

    resetPw: function (email) { return BS.sendReset(email); },

    changePw: function (cur, next) {
      return ready.then(function (f) {
        if (!f || !f.ai.currentUser) throw new Error("Not signed in");
        var u = f.ai.currentUser;
        var cred = f.auth.EmailAuthProvider.credential(u.email, cur);
        return f.auth.reauthenticateWithCredential(u, cred).then(function () {
          return f.auth.updatePassword(u, next);
        });
      });
    },

    // Merge fields into customers/{uid} (name, phone, city, address, …).
    save: function (data) {
      return ready.then(function (f) {
        if (!f || !f.ai.currentUser) throw new Error("Not signed in");
        return writeProfile(f, f.ai.currentUser, data).then(function () {
          prof = Object.assign({}, prof || {}, data);
          emit();
        });
      });
    },

    // Persist the wishlist to the account. No-op for guests (the list still
    // lives in localStorage for them).
    saveWish: function (list) {
      if (!user || !prof) return Promise.resolve();
      prof.wl = (Array.isArray(list) ? list : []).slice();
      return ready.then(function (f) {
        if (!f || !f.ai.currentUser) return;
        return writeProfile(f, f.ai.currentUser, { wl: prof.wl });
      }).catch(function () {});
    },

    // Mirror a just-placed order under the customer node. The shop-wide
    // "orders" node stays staff-only (a customer can create a row but never
    // read the collection), so "My orders" reads this private copy instead.
    recordOrder: function (o) {
      if (!user) return Promise.resolve();
      var oid = String((o && (o.code || o.id)) || "");
      if (!oid) return Promise.resolve();
      var sum = {
        code: oid,
        ts: (o && o.ts) || Date.now(),
        t: (o && o.t) || 0,
        st: (o && o.st) || "new",
        items: ((o && o.items) || []).slice(0, 50).map(function (i) {
          return { n: String((i && i.n) || "").slice(0, 100), q: Math.max(1, parseInt(i && i.q, 10) || 1) };
        }),
      };
      return ready.then(function (f) {
        if (!f || !f.ai.currentUser) return;
        var key = oid.replace(/[.#$/\[\]]/g, "_");
        return f.dbf.set(f.dbf.ref(f.db, "customers/" + f.ai.currentUser.uid + "/orders/" + key), sum);
      }).catch(function () {});
    },

    // Orders placed by the signed-in customer, read from their private node.
    myOrders: function () {
      return ready.then(function (f) {
        if (!f || !f.ai.currentUser) return [];
        return f.dbf.get(f.dbf.ref(f.db, "customers/" + f.ai.currentUser.uid + "/orders")).then(function (snap) {
          var out = [];
          snap.forEach(function (ch) {
            var v = ch.val() || {};
            v.id = v.code || ch.key;
            out.push(v);
          });
          out.sort(function (a, b) { return (b.ts || 0) - (a.ts || 0); });
          return out;
        }).catch(function () { return []; });
      });
    },

    // Delete the account: re-authenticate, remove the profile node, then the
    // auth user itself.
    del: function (pw) {
      return ready.then(function (f) {
        if (!f || !f.ai.currentUser) throw new Error("Not signed in");
        var u = f.ai.currentUser;
        var cred = f.auth.EmailAuthProvider.credential(u.email, pw);
        return f.auth.reauthenticateWithCredential(u, cred).then(function () {
          return f.dbf.remove(profileRef(f, u.uid)).catch(function () {});
        }).then(function () {
          return f.auth.deleteUser(u);
        });
      });
    },
  };
})();
