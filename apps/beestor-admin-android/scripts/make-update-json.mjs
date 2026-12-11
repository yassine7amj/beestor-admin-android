#!/usr/bin/env node
// Writes the self-update manifest that the Android app polls:
//   public/app/android/update.json
// The version numbers are read from the module's gradle.properties so the
// manifest can never drift from the APK that CI just built.
//
// Usage:
//   node scripts/make-update-json.mjs \
//     --apk "app/build/outputs/apk/release/app-release.apk" \
//     --base-url "https://beestor.ma/app/android" \
//     --notes "تحسينات وإصلاحات" [--mandatory]

import { readFileSync, writeFileSync, mkdirSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const moduleDir = resolve(here, "..");
const repoRoot = resolve(moduleDir, "..", "..");

function arg(name, fallback = "") {
  const i = process.argv.indexOf(`--${name}`);
  return i > -1 && process.argv[i + 1] ? process.argv[i + 1] : fallback;
}
const hasFlag = (name) => process.argv.includes(`--${name}`);

const props = {};
for (const line of readFileSync(join(moduleDir, "gradle.properties"), "utf8").split(/\r?\n/)) {
  const m = /^([A-Z_0-9]+)=(.*)$/.exec(line.trim());
  if (m) props[m[1]] = m[2].trim();
}

const versionCode = parseInt(props.APP_VERSION_CODE || "1", 10);
const versionName = props.APP_VERSION_NAME || "1.0.0";
const baseUrl = arg("base-url", "https://beestor.ma/app/android").replace(/\/+$/, "");
const explicitUrl = arg("url", "");
const apkArg = arg("apk", "");
const notes = arg("notes", "");
const fileName = apkArg ? apkArg.split(/[\\/]/).pop() : `beestor-admin-${versionName}.apk`;

const manifest = {
  versionCode,
  versionName,
  url: explicitUrl || `${baseUrl}/${fileName}`,
  notes,
  mandatory: hasFlag("mandatory"),
};

const outDir = join(repoRoot, "public", "app", "android");
mkdirSync(outDir, { recursive: true });
const outFile = join(outDir, "update.json");
writeFileSync(outFile, JSON.stringify(manifest, null, 2) + "\n", "utf8");

console.log(`Wrote ${outFile}`);
console.log(JSON.stringify(manifest, null, 2));
