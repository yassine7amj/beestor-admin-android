// ----------------------------------------------------------------------
// Beestor – Firebase configuration (loaded by index.html and admin.html).
//
// Fill this in from: Firebase console → Project settings → Your apps → Web app
// While apiKey still starts with "REPLACE", the site runs in DEMO mode and
// stores everything in the visitor's browser only (nothing is sent anywhere).
//
// After filling it in, also:
//   1. Authentication → Users → create the owner account, copy its UID.
//   2. Paste that UID into BEESTOR_ADMIN.uid below AND in firestore.rules.
//   3. Deploy:  firebase deploy --only hosting,firestore:rules
//   4. Add beestor.ma and www.beestor.ma to Authentication > Settings > Authorized domains.
//   5. This project currently rejects updates to the email action callback URI.
//      Password-reset emails use Firebase's hosted handler and return to the
//      branded Beestor completion page through the continue URL in bs-store.js.
//      A custom in-email handler requires Firebase Support to unlock that setting
//      or a separate secure Admin SDK email-delivery backend.
// ----------------------------------------------------------------------

window.FIREBASE_CONFIG = {
  apiKey: "AIzaSyA7NdGYKJXv4MXpiWC338DqjEvcKtx03dU",
  authDomain: "beestor.firebaseapp.com",
  databaseURL: "https://beestor-default-rtdb.europe-west1.firebasedatabase.app",
  projectId: "beestor",
  storageBucket: "beestor.firebasestorage.app",
  messagingSenderId: "604660459498",
  appId: "1:604660459498:web:7fc38a25ef38469b75f493",
};

// Owner account (used for admin sign-in + backend write permission).
window.BEESTOR_ADMIN = {
  uid: "VIvBjE37WlMcQQFi4DQywQxzN1Y2",
  email: "beestor.maroc@gmail.com",
  // Staff accounts (same access as the owner). Add/remove UIDs here.
  staff: [
    "5cdpCJDR1fQ3ntfxs6z0vNzMKSt2", // amina.beestor@gmail.com
    "ZfOybQfcxDcaSDL1qAku1qf5bnb2", // kawtar.beestor@gmail.com
    "ZtoMoCWrL0dyMV61VkJbF7qNPg32", // jawad.beestor@gmail.com
  ],
};

// Contact email shown to customers (contact page + footer) and used to receive
// messages sent from the contact form.
window.BEESTOR_CONTACT_EMAIL = "contact@beestor.ma";

// Optional: endpoint that receives each new order (email/WhatsApp webhook).
// Leave empty to disable. Example: a Cloud Function URL or Formspree endpoint.
window.BEESTOR_NOTIFY_URL = "";
