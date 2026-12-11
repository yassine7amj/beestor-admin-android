#!/usr/bin/env node
// Bumps APP_VERSION_CODE (+1) and the patch of APP_VERSION_NAME in this module's
// gradle.properties. Used by CI (and locally) before building a release so every
// published APK has a version code the in-app updater can compare against.
//
// Prints the new pairs as JSON so the workflow can reuse them.

import { readFileSync, writeFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const file = resolve(here, "..", "gradle.properties");

const read = (txt, key, fallback) => {
  const m = new RegExp(`^${key}=(.*)$`, "m").exec(txt);
  return m ? m[1].trim() : fallback;
};

let txt = readFileSync(file, "utf8");
const code = parseInt(read(txt, "APP_VERSION_CODE", "1"), 10) || 1;
const name = read(txt, "APP_VERSION_NAME", "1.0.0");
const parts = name.split(".").map((n) => parseInt(n, 10) || 0);
while (parts.length < 3) parts.push(0);
parts[parts.length - 1] += 1;
const nextName = parts.join(".");

txt = txt
  .replace(/^APP_VERSION_CODE=.*$/m, `APP_VERSION_CODE=${code + 1}`)
  .replace(/^APP_VERSION_NAME=.*$/m, `APP_VERSION_NAME=${nextName}`);
writeFileSync(file, txt, "utf8");

console.log(JSON.stringify({ versionCode: code + 1, versionName: nextName }));
