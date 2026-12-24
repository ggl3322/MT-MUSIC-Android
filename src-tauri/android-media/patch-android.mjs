// MT Music Android 原生媒体播放器 CI 注入脚本（幂等）
// 在 `tauri android init` 之后执行：node src-tauri/android-media/patch-android.mjs
// 作用：
//   1. 用仓库内模板覆盖 MainActivity.kt（完整包含原 MTInsets 逻辑 + 新增 MTMedia 原生桥）
//   2. 拷贝 MtMediaService.kt 到同一包目录（自动替换 package 为实际 applicationId/namespace）
//   3. 幂等写入 AndroidManifest.xml 的 4 个权限和 foregroundServiceType="mediaPlayback" 的 service 声明
//   4. 生成通知小图标/播放按键用的 Material VectorDrawable（不依赖 launcher 图标类型）
//   5. 追加 @JavascriptInterface 的 ProGuard keep 规则，防 R8 裁剪桥方法
// 本地测试可用 MT_ANDROID_GEN_DIR 环境变量指向模拟生成工程目录。

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const SRC_DIR = path.dirname(fileURLToPath(import.meta.url));

function parseGenDir() {
  for (const a of process.argv.slice(2)) {
    if (a.startsWith('--gen-dir=')) return path.resolve(a.slice('--gen-dir='.length));
  }
  if (process.env.MT_ANDROID_GEN_DIR) return path.resolve(process.env.MT_ANDROID_GEN_DIR);
  return path.resolve(SRC_DIR, '../gen/android');
}

function readUtf8(p) {
  let s = fs.readFileSync(p, 'utf8');
  if (s.charCodeAt(0) === 0xfeff) s = s.slice(1);
  return s;
}

function writeUtf8(p, content) {
  fs.writeFileSync(p, content, 'utf8');
}

function walkFind(dir, filename, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, e.name);
    if (e.isDirectory()) walkFind(full, filename, out);
    else if (e.isFile() && e.name === filename) out.push(full);
  }
  return out;
}

function patchManifest(manifestPath) {
  let xml = readUtf8(manifestPath);
  if (!xml.includes('xmlns:android="http://schemas.android.com/apk/res/android"')) {
    throw new Error('AndroidManifest.xml 缺少标准 android 命名空间声明');
  }

  const permissions = [
    'android.permission.FOREGROUND_SERVICE',
    'android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK',
    'android.permission.POST_NOTIFICATIONS',
    'android.permission.WAKE_LOCK',
  ];
  const missing = permissions.filter(p => !xml.includes(`android:name="${p}"`));
  if (missing.length) {
    const lines = missing.map(p => `    <uses-permission android:name="${p}" />`).join('\n');
    const netRe = /[ \t]*<uses-permission\b[^>]*android:name="android\.permission\.INTERNET"[^>]*\/>\s*\r?\n/;
    const m = xml.match(netRe);
    if (m) {
      const idx = xml.indexOf(m[0]) + m[0].length;
      xml = xml.slice(0, idx) + lines + '\n' + xml.slice(idx);
    } else {
      xml = xml.replace(/<manifest\b[^>]*>\s*/, match => match + lines + '\n');
    }
  }

  if (!xml.includes('android:name=".MtMediaService"')) {
    const svc = [
      '        <service',
      '            android:name=".MtMediaService"',
      '            android:enabled="true"',
      '            android:exported="false"',
      '            android:stopWithTask="false"',
      '            android:foregroundServiceType="mediaPlayback" />',
      '',
    ].join('\n');
    const closeIdx = xml.lastIndexOf('</application>');
    if (closeIdx < 0) throw new Error('AndroidManifest.xml 缺少 </application>');
    xml = xml.slice(0, closeIdx) + svc + xml.slice(closeIdx);
  }

  writeUtf8(manifestPath, xml);
}

function vectorXml(pathData, sizeDp = 24) {
  return `<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="${sizeDp}dp"
    android:height="${sizeDp}dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="${pathData}" />
</vector>
`;
}

const DRAWABLES = {
  'mt_ic_note.xml': vectorXml('M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z'),
  'mt_ic_play.xml': vectorXml('M8 5v14l11-7z'),
  'mt_ic_pause.xml': vectorXml('M6 19h4V5H6v14zm8-14v14h4V5h-4z'),
  'mt_ic_next.xml': vectorXml('M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z'),
  'mt_ic_prev.xml': vectorXml('M6 6h2v12H6zm3.5 6l8.5 6V6z'),
};

function patchProguard(proguardPath, pkg) {
  const tag = 'MT Music native media bridge keep';
  let cur = fs.existsSync(proguardPath) ? readUtf8(proguardPath) : '';
  if (cur.includes(tag)) return;
  if (cur.length && !cur.endsWith('\n')) cur += '\n';
  cur += `\n# >>> ${tag}\n`;
  cur += '-keepclassmembers class * {\n    @android.webkit.JavascriptInterface <methods>;\n}\n';
  cur += `-keep class ${pkg}.MtMediaService { *; }\n`;
  cur += `-keepclassmembers class ${pkg}.MainActivity$* {\n    @android.webkit.JavascriptInterface <methods>;\n}\n`;
  cur += `# <<< ${tag}\n`;
  writeUtf8(proguardPath, cur);
}

function withPackage(source, pkg) {
  if (!/^package __APP_PACKAGE__\r?$/m.test(source)) {
    throw new Error('Kotlin 模板缺少 package __APP_PACKAGE__ 占位首行');
  }
  const out = source.replace(/^package __APP_PACKAGE__\r?$/m, `package ${pkg}`).replace(/\r\n/g, '\n');
  if (out.includes('__APP_PACKAGE__')) throw new Error('包名占位符替换不完整');
  return out;
}

function main() {
  const genDir = parseGenDir();
  const appDir = path.join(genDir, 'app');
  const manifestPath = path.join(appDir, 'src', 'main', 'AndroidManifest.xml');
  if (!fs.existsSync(manifestPath)) {
    throw new Error(`未找到生成工程的 AndroidManifest.xml：${manifestPath}（请先执行 tauri android init）`);
  }

  let mainPath = walkFind(path.join(appDir, 'src', 'main', 'java'), 'MainActivity.kt')[0] || '';
  let pkg = '';
  if (mainPath) {
    const m = readUtf8(mainPath).match(/^\s*package\s+([A-Za-z_][A-Za-z0-9_.]*)/m);
    if (!m) throw new Error(`无法从 ${mainPath} 解析 package 行`);
    pkg = m[1];
  } else {
    const gradlePath = path.join(appDir, 'build.gradle.kts');
    if (fs.existsSync(gradlePath)) {
      const m = readUtf8(gradlePath).match(/namespace\s*=\s*"([^"]+)"/);
      if (m) pkg = m[1];
    }
    if (!pkg || !/^[A-Za-z_][A-Za-z0-9_.]*$/.test(pkg)) {
      throw new Error('无法确定 Android 包名（MainActivity.kt 与 namespace 均未找到）');
    }
    mainPath = path.join(appDir, 'src', 'main', 'java', ...pkg.split('.'), 'MainActivity.kt');
  }
  if (!/^[A-Za-z_][A-Za-z0-9_.]*$/.test(pkg)) throw new Error(`非法包名：${pkg}`);

  const pkgDir = path.dirname(mainPath);
  fs.mkdirSync(pkgDir, { recursive: true });
  const mainTemplate = readUtf8(path.join(SRC_DIR, 'MainActivity.kt'));
  const serviceTemplate = readUtf8(path.join(SRC_DIR, 'MtMediaService.kt'));

  writeUtf8(mainPath, withPackage(mainTemplate, pkg));
  const servicePath = path.join(pkgDir, 'MtMediaService.kt');
  writeUtf8(servicePath, withPackage(serviceTemplate, pkg));

  patchManifest(manifestPath);

  const drawableDir = path.join(appDir, 'src', 'main', 'res', 'drawable');
  fs.mkdirSync(drawableDir, { recursive: true });
  for (const [name, content] of Object.entries(DRAWABLES)) {
    writeUtf8(path.join(drawableDir, name), content);
  }

  patchProguard(path.join(appDir, 'proguard-rules.pro'), pkg);

  // 写入后自检：任何一项不满足就让 patch 步骤显式失败，避免带病打包
  const finalManifest = readUtf8(manifestPath);
  for (const p of [
    'android.permission.FOREGROUND_SERVICE',
    'android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK',
    'android.permission.POST_NOTIFICATIONS',
    'android.permission.WAKE_LOCK',
  ]) {
    if (!finalManifest.includes(`android:name="${p}"`)) throw new Error(`Manifest 自检失败：缺权限 ${p}`);
  }
  if (!finalManifest.includes('android:name=".MtMediaService"') || !finalManifest.includes('android:foregroundServiceType="mediaPlayback"')) {
    throw new Error('Manifest 自检失败：service 声明不完整');
  }
  const finalMain = readUtf8(mainPath);
  for (const marker of ['MTInsets', 'MTMedia', 'onWebViewCreate', 'enableEdgeToEdge', 'MtMediaService.attachWebView', 'MtMediaService.detachWebView', 'requestNotificationPermission']) {
    if (!finalMain.includes(marker)) throw new Error(`MainActivity 自检失败：缺 ${marker}`);
  }
  const finalSvc = readUtf8(servicePath);
  for (const marker of ['android.media.session.MediaSession', 'FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK', 'MediaSession.Callback', 'PARTIAL_WAKE_LOCK', 'explicitPause', 'focusHoldTimeoutRunnable', 'performDowngrade']) {
    if (!finalSvc.includes(marker)) throw new Error(`MtMediaService 自检失败：缺 ${marker}`);
  }
  for (const name of Object.keys(DRAWABLES)) {
    if (!fs.existsSync(path.join(drawableDir, name))) throw new Error(`缺少 drawable ${name}`);
  }

  console.log(`[mt-media-patch] 包名: ${pkg}`);
  console.log(`[mt-media-patch] MainActivity.kt: ${mainPath}`);
  console.log(`[mt-media-patch] MtMediaService.kt: ${servicePath}`);
  console.log(`[mt-media-patch] AndroidManifest.xml 四权限 + mediaPlayback service 注入完成`);
  console.log(`[mt-media-patch] 通知矢量图标 ${Object.keys(DRAWABLES).length} 个 + proguard 规则注入完成`);
}

main();
