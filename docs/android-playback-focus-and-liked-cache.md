# MT Music Android 播放、音频焦点与「我喜欢的音乐」缓存参考手册

> - **适用仓库**：`ggl3322/MT-MUSIC-Android`（本地 `J:\MTMUSIC\MT-MUSIC-Android`）
> - **代码基线**：`0.3.0` 工作区（在 2026-12-24 已按作者拍板升版并发版的 `0.3.0` 基础上，工作区先后合入横屏适配、**Click Wheel 模式（仅 APK / ipa 的界面形态切换）**，并于 2026-12-27 按 **WorkBuddy「Click Wheel 审查结论 B」2 项必修 + 4 项建议**完成返修；**当前未升版本号，五处版本号仍全部为 `0.3.0`，未 `git add`/`commit`/push，未重新发版**；此前 `0.2.7` 五轮审查返修 r1–r5 及 2026-12-24 升 `0.3.0` 推送发版的记录原样保留在 §4.10–§4.13 与文末变更记录）。Click Wheel 代码以 4 个独立增量块挂载于 `public/index.html`，**原主 `<script>` 内一行源码未改**；与切歌动画锁 `SWITCH`、播放键守卫、后台释放的交互通过增量包装 `window.step`、切入时 `SWITCH.onHide()` 立即落位和 `app-hidden` CSS 规则实现（见 §2.5.1–§2.5.4、§2.6.3）。
> - **本基线文件指纹（2026-12-27 实测，`[System.IO.File]::ReadAllLines` 与 `Get-Item` 口径，LF 换行，mtime 均为 UTC+8）**：`public/index.html`（**5,070 行 / 262,627 B** / mtime **`2026-12-27 20:22:59.914`** / SHA-256 `2F1E1370902FBF4EB77559CCBC9A361208C4E74E30599A30B7CCFD688DE67279`）；`src-tauri/android-media/MtMediaService.kt`（897 行 / 39,070 B / mtime `2026-12-24 04:56:12.888`，未改）；`src-tauri/android-media/MainActivity.kt`（101 行 / 3,912 B / mtime `2026-12-24 03:55:38.837`，未改）；`src-tauri/android-media/patch-android.mjs`（209 行 / 9,139 B / mtime `2026-12-24 03:55:39.275`，未改）。（CW 插入前的 r5/`0.3.0` 基线 `index.html` 为 **3,571 行 / 188,031 B / mtime `2026-12-24 06:51:11.282`**，现作为历史基线存档引用；旧文引用的 `*-r4.json`、`*-r5.json` 等测试产物均对应该历史基线。）
> - **文档性质**：长期工程原理与排障档案（活文档），供后续维护者、其他端同步参考和 AI 协作查阅；**不是发版说明，也不是 QA 验收单**。
> - **行号约定**：本文 `public/index.html` 当前行号均以本基线工作区定稿文件（5,070 行）为准；`src-tauri/android-media/*` 行号以未改动的磁盘文件为准。**基线 `:1272`（`nativeTrackTransition`/`nativeExplicitPause` 声明行）到 `:3569`（原 `</script>`）之间的全部 2,298 行原有主脚本代码，现行行号严格等于 r5 基线行号 `+201`**（已逐行比对 2,298 行，0 差异），例如 `:1313→:1514`、`:1483→:1684`、`:1838→:2039`、`:1977→:2178`、`:2760→:2961`。§2.5、§2.6.3 与附录 A.5 的当前规格行号已更新为现行行号；§4.7–§4.13、§5.6–§5.7、§7 等历史轮次档案中的行号与指纹保留其所属轮次原值作过程存档，阅读时按 `+201` 换算或回查对应历史快照。
> - **本轮边界声明（2026-12-27 Click Wheel 模式审查结论 B 返修）**：Android 仓内本轮只改代码文件 `public/index.html`（**纯增量插入 4 段 CW 块**：CSS 块起自 `:510`、`#uiModeRow` 设置行、`#cwRoot` DOM（封面 `<img id="cwCoverImg">` 在 `:792`）、末尾独立 `<script>` 块 `:3771–5068`，`3,571→5,070` 行、`188,031→262,627 B`，原文件其余行逐字节未动），并原地更新既有未跟踪活文档 `docs/android-playback-focus-and-liked-cache.md`（本文档）；按陛下本轮指令另同步修改了 `J:\MTMUSIC\MT-MUSIC-iOS\public\index.html`（iOS 同一套 CW 与返修代码）。**未触碰** Windows 仓 `J:\MTMUSIC\MT-MUSIC-Windows`、Kotlin（`MtMediaService.kt`/`MainActivity.kt`/`patch-android.mjs`）、`.github/workflows`、`AGENTS.md`、`.signing/`、`server/.cookie`、音频焦点与原生媒体键逻辑；未升版本号（Android 五处仍为 `0.3.0`）、未执行任何 git 写操作（未动暂存区）、未推 GitHub、未发版；测试脚本（Playwright 回归与 WorkBuddy 场景复现脚本）与结果 JSON 全部存放在 agent 工作区 `work/` 下，**未在仓库内新增任何测试文件**。所有「CW 下 `audio.onended` / 外部切歌 / 切入在飞 `SWITCH` / 后台释放 CW / 双 rAF 歌词循环」结论均在桌面 Edge Chromium + Playwright 触控模拟与 mock API 下验证 `[E]`，**未打 APK 真机安装验证通知栏/锁屏媒体键实链路，标 `[U]`**。
> - **三仓规矩变更提示（2026-12-25 起，取代本文旧段落中的「四仓」旧表述）**：GitHub 旧网页仓 **`ggl3322/MT-MUSIC` 已于 2026-12-25 删除**，网页版 `mtzoey.xyz` 并入 **Windows 仓 `ggl3322/MT-MUSIC-Windows`（本地 `J:\MTMUSIC\MT-MUSIC-Windows`）**（网页与 Windows exe 同一份 `public/index.html`、同一版本号，推该仓 `main` 由 Vercel 自动部署）。**注意：本地磁盘上旧目录 `J:\MT-MUSIC` 的文件夹仍残留存在（并非已删空），但它对应的 GitHub 旧仓已不存在——一律不要再改它、也不要再往 `ggl3322/MT-MUSIC` 推任何东西**。本文 §0.3 第 7 条、§0.4.1、§A.5 已同步注明新路径，其余历史段落里残留的 `J:\MT-MUSIC` 字样均属历史记录原貌。
> - **基线更新（2026-12-28，TIER A 性能优化 A4）**：仓库实际已发版 **`0.3.2`**（`package.json` 与 `public/index.html` `APP_VERSION='0.3.2'` 实测；含 Click Wheel 手感修复，本文上方 `0.3.0` 叙述为历史口径存档）。本轮 A4 做「安卓媒体通知 / PlaybackState 稳态去重」，**只改 `src-tauri/android-media/MtMediaService.kt`（897→926 行 / 39,070→41,198 B）**，新增通知内容戳去重、PlaybackState 不连续才更新、稳态已在前台不重复 `startForeground`（详见 **§2.7.6**）；**音频焦点、3s 显式降级、15min 外部焦点保持、15s 重试链、媒体键、`setOngoing` 合规策略一字未动**（已验证结论沿用，未改回）。**未升版本号（仍 `0.3.2`）、未 `git add`/`commit`/`push`、未发版、未碰 `.signing`/cookie**。本机无 Kotlin/Java/Gradle 工具链，**未编译、未打 APK 真机验证通知刷新频率下降，标 `[U]`**；`patch-android.mjs` 7 个 marker 自检已程序化复跑全过。同轮 Windows 仓另做 A1/A2/A3/A5/A6/A7（歌词合成层按需、播放错误恢复移植、歌单缓存代次去重、CORS 预检缓存、eapi 超时、灵动岛懒创建降频），不属本安卓活文档范围。
> - **基线更新（2026-12-29，APK 0.3.5 切歌闪黑修复）**：当前工作区版本 **`0.3.5`**（`public/index.html` 第 1065 行 `APP_VERSION = '0.3.5'`，未升版）。本轮针对小米 12S 实测「切歌过渡帧背景大面积近黑（亮度均值 36.2、正常帧 63.9–67.5）、歌名/歌手 meta 滞后封面 1–2 帧」只改 Android 仓 `public/index.html` 切歌背景/文字切换时序（6 处，详见 §2.5.1 末尾「2026-12-29 切歌闪黑修复」小节）：`@keyframes swapin` 不再从 `opacity:0` 起步、`html.android #bg2{background-color:transparent}`、`setBg` Android 分支 2 帧预热 + 交叉淡入 + 0.999 staged reveal（`bgReveal` 定时器，200ms 后收回 `#bg2`）、`SWITCH` 恢复用 `bg0:330/bg:640` 常量并在 `finish()` 兜底 `dur:T.bg`、`enterBackgroundRelease` 清理 `bgReveal`。**未升版本号（仍 `0.3.5`）、未 `git add`/`commit`/`push`、未发版、未碰其他三端与 Kotlin**。验证：三端 script 语法检查通过、headless Edge（Android UA 390×844）专项状态回归 **21/21 PASS**、切歌探针标题与封面同帧（`opacity=1`）且背景无暗谷；**未在小米 12S 真机实测 GPU 64px 模糊栅格时序，真机闪黑是否消失标 `[U]`，需扎啤真机复测**。
> - **历史边界声明存档（r5，2026-12-24 当轮口径，原文保留）**：本文首版撰写时只新增本文档、未改代码；此前各轮按 WorkBuddy 审查意见返修代码并原地同步本活文档；**本轮（五轮审查返修 r5，对应 WorkBuddy 在四审 05:33 结论之后给出的再复审结论 B：无阻塞必修，剩 2 项中风险建议 + 1 项测试断言加固）只修改了仓库内 1 个代码文件：`public/index.html`**（净增 3 行，`3,568→3571` 行、`187,541→188,031 B`：`:1313` 切歌动画期 error 分支守卫、`:1483` 与 `:1982` 两处失败当下坏 URL 缓存清理；`MtMediaService.kt`、`MainActivity.kt`、`patch-android.mjs`、`build-android.yml` 本轮均未改，Kotlin 编译证据沿用前轮三趟实测）并原地同步本活文档**，未升版本号（五处均仍为 `0.2.7`）、未执行任何 git 写操作（未 `git add`/`commit`/`push`/`checkout`/`restore`/`reset`，未触碰 git 暂存区）、未推送 GitHub、未发版，未触碰 `.signing/`、`server/.cookie`，未改动其他三端目录，也未改动 `AGENTS.md`（`AGENTS.md` 的未提交改动属陛下本人添加活文档规矩）。

---

## 目录

- [0. 阅读须知、证据等级与一页速查](#0-阅读须知证据等级与一页速查)
- [1. APK 网络与接口底座](#1-apk-网络与接口底座)
- [2. 播放链路全图（前端 ↔ 原生 ↔ WebView/Chromium ↔ AOSP）](#2-播放链路全图前端--原生--webviewchromium--aosp)
- [3. AOSP 与 Chromium 源码级关键发现](#3-aosp-与-chromium-源码级关键发现)
- [4. 致命 Bug #1 档案：每首歌播到第 4 秒自动暂停、点播放难恢复](#4-致命-bug-1-档案每首歌播到第-4-秒自动暂停点播放难恢复)（含 §4.10 二轮审查档案、§4.11 三轮审查（04:48 复审）历史档案、§4.12 四轮审查（05:29–05:33 复审 B）历史档案、**§4.13 五轮审查复审 B 切歌动画守卫、URL 坏缓存即时清理与断言加固档案（最新定稿）**；注：§4.10–§4.12 内部行号保留对应历史轮次原值，当前 r5 行号以 §2、§4.13、§7 与附录 A 为准）
- [5. 致命 Bug #2 档案：冷启动打开「我喜欢的音乐」耗时 4 秒以上](#5-致命-bug-2-档案冷启动打开我喜欢的音乐耗时-4-秒以上)
- [6. 以后同类 Bug 排查 SOP（可直接照着做）](#6-以后同类-bug-排查-sop可直接照着做)
- [7. 未验证项、已知限制与后续可选优化](#7-未验证项已知限制与后续可选优化)
- [附录 A. 参考源码与官方文档 URL](#附录-a-参考源码与官方文档-url)
- [附录 B. 测试产物索引与实验方法](#附录-b-测试产物索引与实验方法)

---

## 0. 阅读须知、证据等级与一页速查

### 0.1 证据等级标记（全文强制区分，防止把推断当事实）

| 标记 | 含义 | 可信度边界 |
| --- | --- | --- |
| **[S]** | Source-verified：逐行核对 AOSP / Chromium 上游源码、官方文档或本仓当前源码得出 | 源码行为在对应版本/分支下成立；上游 `master`/`main` 后续提交可能改变行号或细节 |
| **[E]** | Experiment-verified：本地 JVM 编译真实 Kotlin + 焦点规则模型 + 真实 Chromium 页面闭环实验，或本地 HTTPS 分段基准实测得出 | 证明**模型/基准环境下**该机制成立并可复现；模型简化处已在文中单独声明 |
| **[U]** | Unverified / Open：未在真机（小米 12S / HyperOS）实机抓 `logcat` 验证，或源码未追到最终常量/内部机制的部分 | **严禁当成已证实事实对外承诺**，只能作为待验证假设 |

> 本轮最关键的三条 `[U]` 边界（务必牢记）：
> 1. Bug #1 的修复**没有在小米 12S 真机上装机跑过 `logcat`**。真机上「第 4 秒暂停」具体走的是「延迟可闻 `LOSS` 互踢」还是「第 4 秒节流包 `DELAYED` 自杀」中的哪一条，未用真机日志单独锁定；但**两条链路的共同根源都是“同进程双 `clientId` 焦点互抢 + 旧原生焦点回调反向 `sendToJs("pause")` 控制 `<audio>`”**，本次修复把共同根源整体拆除。`[E]/[U]`
> 2. Bug #2 的基准数据来自**本地回环 HTTPS mock（人为注入 200ms 预检 / 1200ms 列表 / 1800ms 曲目延迟）与桌面 Edge 移动端模拟环境**，不是真机弱网或真实网易云线上接口耗时分布；它用来精确拆解各段耗时占比与证明修复机制有效，不等于真机每个用户的绝对秒数。`[E]`
> 3. **Android 12+ 后台启动前台服务（FGS）的真实系统拒绝行为、厂商 ROM（HyperOS/MIUI 等）豁免策略、通知权限系统弹窗与滑掉最近任务的真实 Binder/AMS 时序，以及真机无版权/URL 失效/弱网中途断流导致的真实 `audio.error` 与一次点击重试恢复，均未在真机实测 `[U]`**。本文相关结论分两层：机制设计与模型验证基于 Android 官方文档（附录 A.1 官方 URL）与已扩展的「可控模拟 Android 12+ `startForeground` 拒绝」JVM 测试桩 + 桌面 Edge Chromium 页面闭环（N1–N12 与失败场景 E1、E2、E3a、E3b、E4、E5 全部通过，其中 E3a/E3b 使用真实 HTTP 404 坏源响应由 Chromium 原生解码栈触发真实 `audio.error`，无 `error` 替身，`[E]`）；真机 CDN 403/过期签名/网络断流下的表现仍需陛下装包后抓 `adb logcat` 最终确认（标 `[U]`）。

### 0.2 一页速查（TL;DR）

**Bug #1：播到 `0:04` 自动暂停、再点播放不一定能恢复**
- **根源**：同一 App 进程里存在**两个独立的音频焦点 client**——原生 `MtMediaService`（旧代码自建 `OnAudioFocusChangeListener`）和 WebView 内建 `AudioFocusDelegate`（Chromium Java 类，持有另一个 listener 实例）。AOSP 按 listener 实例生成 `clientId`，二者互不相同；又因为**同 UID（同 App）互抢不走框架淡出/延迟，直接立刻派发 `onAudioFocusChange`**，两者会毫秒级互踢。`[S]`
- **为什么偏偏停在 `0:04`**（两条殊途同归的链路）：
  1. **链路乙（第 4 秒节流包触发 `DELAYED` 自杀）**：`ontimeupdate` 只在跨整秒时调 `syncMediaPos` → `syncNativeMedia(false)`，而后者有 **4000ms 节流**，起播后第一笔非强制 `playing:true` 同步包常落在 `ct≈4.0–4.2s`；旧 `MtMediaService.applyState` 每次收到稳态 `playing:true` 都 `requestAudioFocus()`，若此时焦点栈被通话/响铃/带 `LOCK` 标志的焦点持有者锁住，请求带 `AUDIOFOCUS_FLAG_DELAY_OK` 返回 **`DELAYED(3)`**，旧 Kotlin 竟然**把 `DELAYED` 当成暂停命令执行 `sendToJs("pause")`**（实测停在 `ct=4.053s`），并挂 `resumeOnFocusGain=true`（锁解除后没点播放也会偷跑）。`[S][E]`
  2. **链路甲（WebView 延迟到可闻才补申请焦点，把原生顶掉 → `LOSS`）**：Chromium 特性 `kDeferAudioFocusUntilAudible` 默认开启，WebView 不在 `play()` 瞬间申请系统焦点，而是等 `<audio>` 真正 `IsCurrentlyAudible()` 才发 `requestAudioFocus`。当它晚了几秒才发请求，就把刚起播时拿到焦点的原生顶掉；原生 `LOSS` 分支回手 `sendToJs("pause")`（与 WebView 自身 `LOSS → onSuspend → Suspend(kSystem)` 并发杀 `<audio>`），模型实测停在 **`ct=4.255s`（屏幕显示 `0:04`）**。`[S][E]`
  - 真机网络缓冲 + 解码 + 可闻判定耗时如果稳定在约 4 秒档，屏幕就会“整齐”停在 `0:04`。**AOSP `MediaFocusControl` 内没有任何“4 秒自动暂停”系统定时器**。`[S]`
- **为什么“再点播放不一定能恢复”**：① 锁没解除时点播放又触发 `DELAYED`，实测点击后 **7ms / 9ms** 就被再次杀掉；② 锁解除后播放中反复互踢，手动恢复实测在 **172–201ms** 内被在途/新触发的 `sendToJs("pause")` 杀掉；③ 前端 `playBtn.onclick` 在 `SWITCH` 动画运行中（总长 1140ms）直接 `return`，拖拽切模式/加喜欢后还有 **500ms** `playClickBlockUntil` 吞点击窗口（这两项只是辅助因素，不造成 4s 停播，也未在本轮改动）。`[E][S]`
- **最终修法（单焦点主原则 / Single Focus Owner）**：**原生 `MtMediaService` 彻底退出系统音频焦点申请与释放**（不再 `requestAudioFocus` / `abandonAudioFocus`，移除 `AudioFocusRequest` 与 `focusListener`），把系统音频焦点完全交给天然拥有 `<audio>` 播放器的 **WebView `AudioFocusDelegate` 独占管理**。原生只负责四件事：`mediaPlayback` 前台服务生命周期、暂停分级降级与切歌 25s 超时保护、`PARTIAL_WAKE_LOCK`、原生 `MediaSession` 与通知（避免双媒体卡片），并通过 `window.__mtNativeMedia(cmd, arg)` 与 `<audio>` 真实状态回流（`audio.onplay`/`onpause` → `syncNativeMedia(true)`，上报 `explicitPause` 显式暂停标志）协同。`[S][E]`
- **前台服务生命周期防线与终态收停规则（2026-12-24 四轮审查返修后定稿，`[S][E]`）**：
  1. **显式暂停 vs 外部焦点暂停分流（必修 2 根源治理）**：前端维护 `nativeExplicitPause`（播放键暂停、`__mtNativeMedia` 的 `'pause'`/`'toggle'` 暂停分支、原生 `userPause` 下发的暂停、播放失败终态收停函数 `settleNativePlaybackFailure()`、自然播完 `audio.ended` 为 true），随 `syncNativeMedia` 上报 `explicitPause: !!(nativeExplicitPause || audio.ended)`（`index.html:1293`），同时 `playing` 统一按 `!!(!audio.paused && !audio.ended && !audio.error)` 计算（`:1291`，**排除 `audio.error` 非空态**）。
     - **用户显式暂停 / 播放失败终态（`explicitPause=true`）**：释放 WakeLock，3 秒（`PAUSE_DOWNGRADE_MS`）后 `stopForeground(DETACH)` 降级为普通服务（保留非 ongoing 通知与活跃 MediaSession，方便用户后续点通知恢复；播放失败终态见下方第 4 点）。
     - **外部音频焦点暂停（如 WebView `LOSS_TRANSIENT` 触发 C++ `Suspend(kSystem)`，`explicitPause=false` 且非播放失败终态）**：**不走 3 秒降级**！只要服务当前处于前台（`isInForeground`），继续保持 `mediaPlayback` 前台身份（通知 `setOngoing` 为 true 不可滑走），**仅释放 WakeLock 省电**，最长保持 **15 分钟**（`FOCUS_PAUSE_HOLD_MAX_MS`）由 `focusHoldTimeoutRunnable` 超时兜底降级。这样来电在 15 分钟内归还焦点时，WebView 直接 `OnResume` 续播 `<audio>`，服务本来就保持前台、**无需在后台重新 `startForeground`**，绕开 Android 12+ 后台启动前台服务限制（N2 实测 5.3s 中断 + 全程开启 FGS 拒绝下恢复后 `startFgFailures=0`）。
  2. **降级后后台恢复遭 `startForeground` 拒绝的 15s 有上限重试与收停兜底（必修 2 + 三轮建议 1/3 修正）**：`enterForeground(): Boolean` 真实反映 `startForeground` 是否抛异常成功（失败置 `isInForeground=false` 返回 `false`，**不伪造前台状态**，且不在其内部获取 WakeLock）。降级后若收到媒体键/通知动作/晚到 `playing:true` 恢复请求且 `enterForeground()` 失败，进入 `startFgRetryChain()`/`fgRetryRunnable`：在 **t=3/6/9/12/15s 重试 5 次**（含首次共 6 次尝试、约 15s 窗口）。
     - **窗口期真实状态（建议 3 措辞校准）**：若 `enterForeground()` 首次被拒，调用方（如 `userPlay`）在重试窗口内仍可能先发 `sendToJs("play")` 让 `<audio>` 尝试起播，**此窗口内服务处于非前台而 WakeLock 已持有（`fg=false, wl=true`，N4 实测证实）**。也就是说：系统底层并非「任何时刻都绝对前台保护」，而是「最多约 15 秒的重试窗口内由 WakeLock 兜底持锁尝试恢复，且服务绝不在被拒时谎报前台」。
     - **重试成功分支（建议 1）**：任一次 `enterForeground()` 成功即补 `acquireWakeLock()`，并且**仅在非切歌间隙（`inTrackTransition == false`）才幂等发 `sendToJs("play")`**（`MtMediaService.kt:212–220`，`:218`）；若正处于切歌间隙（`inTrackTransition == true`），只补前台服务与 WakeLock、**不发 `play`**（起播权留给前端 `playSong` 完成回调），前端 `__mtNativeMedia('play')` 也有 `if(nativeTrackTransition)` 守卫双保险，不会打断在飞 URL 请求或重播旧歌。
     - **15s 全败收停**：主动 `sendToJs("pause")` 收停 `<audio>`、置 `playing=false, explicitPause=true`、释放 WakeLock 并调度 3s 降级，**防止 15s 窗口耗尽后 `<audio>` 在无前台服务保护的后台长期裸播被系统回收**。用户在后台想恢复，点通知栏播放按钮（属官方交互豁免）即可重新拉起前台。
  3. **无 WebView「空壳僵尸服务」三层防线（必修 3）与 MediaSession 同实例复用重激活（三轮建议 2）**：`onCreate`（`MtMediaService.kt:308` 起）只做 `mediaSession.setActive(true)` 与 `enterForeground()` 前台占位（不持 WakeLock）；`onStartCommand`（`:339–352`）发现 `webViewRef == null` 时，除「`STATE` action 且携带 `playing=true` JSON」给 1.5s `pendingWebViewRecheck` 复查等待新 WebView attach 外，其余一律立即 `stopEverything()` 并返回 `START_NOT_STICKY`；同时 `userPlay`/`userPause`/`userNext`/`userPrev`/`onSeekTo`/`onFastForward`/`onRewind` 首行均有 `webViewRef == null` 停服守卫。此外，`stopEverything()` 会把 `mediaSession.setActive(false)`；若同一服务实例在 AMS `onDestroy` 回调前被重新唤醒复用（不重跑 `onCreate`），`applyState` 的切歌分支（`:451`）、恢复播放分支（`:465`）与 `userPlay()`（`:516`）均会执行 `if (!mediaSession.isActive) mediaSession.setActive(true)` 重新激活 MediaSession（N11 实测同一实例 hash 下 `msActive: false→true` 且通知/锁恢复）。
   4. **播放失败/出错终态强制显式降级、「真实坏源一次点击重试」与「失败即清坏 URL 缓存 + 切歌动画守卫」（三轮必修 + 四轮清源 + 五审收口，`:1291`/`:1301–1306`/`:1307–1338`/`:1448–1486`/`:1836–1843`/`:1978–1986`）**：
     - **终态降级（三轮必修已验并保留）**：Chromium 在播放中途发生真实 `error` 后，业务 `onerror` 执行前 `audio.paused` **确实为 `false`**（r4 真实 HTTP 404 探针 E3a window capture 实测 `pausedBeforeAppHandler=false, errCode=4`；WorkBuddy 无头 Edge 独立复现 `paused=false, error.code=4`）。由 `syncNativeMedia` 的 `!audio.error`（`:1291`）+ 终态收停函数 `settleNativePlaybackFailure()`（`:1301–1306`：先置 `nativeTrackTransition=false; nativeExplicitPause=true` 再 `audio.pause()` 并强制 `syncNativeMedia(true)`）保证失败终态（无 URL 终态、两处 `play().catch` 拒绝、`audio.onerror` 终态）全部走 **3s 显式暂停降级**（E3a 实测降级后 `fg=false, wl=false, notifOngoing=false`）。
     - **为什么三轮时「一次点击重试」对真实 `audio.error` 尚未闭环（四轮必修根因）**：`settleNativePlaybackFailure()` 只调 `audio.pause()`，**不会清除元素上的坏 `src` 和 `MediaError`**（实测降级后 `errCode=4, readyState=0, networkState=3` 仍留在元素上）。此时若 `nativePlayAudio()` 直接走 `audio.play()`，Chromium 会因为元素仍绑定不支持的坏源而**立即以 `NotSupportedError: The element has no supported sources.` reject**，**0 次 `loadstart`、0 次新媒体网络请求**，只会再次落入 `.catch → settleNativePlaybackFailure()` 形成无限失败（E3a 探针实证，与 WorkBuddy 无头 Edge 实测完全一致）。三轮当时的 E3 是向仍在正常播放的元素注入实例 getter `error` 并手动 `dispatchEvent` 的**状态组合仿真**（且手动清了缓存），不能证明真实坏源可一次点击恢复——该夸大表述在 r4 已全部纠正。
     - **真实坏源一次点击恢复（四轮清源 + 五审守卫与提前清缓存）**：`nativePlayAudio()`（`:1307–1338`）的 `if(audio.error)` 分支（`:1312–1319`，注释 `:1309–1311`）首行先过五审切歌动画守卫 `if(SWITCH && SWITCH.running && SWITCH.running()) return;`（`:1313`），防止在 A 出错后切向 B 的动画期桥指令去 `playSong(A)` 中止 SWITCH；非切歌动画时，有 `current` 先 `songUrlCache.delete(urlKey(current.id, currentQuality()))`（`:1315`，幂等双保险）再 `playSong(current)`（`:1316`）卸载坏源并重取新 URL 起播，无 `current` 则调 `settleNativePlaybackFailure()`（`:1317`）收停。同时五审把坏缓存清理前移到失败发生当下：`playSong` 的 `audio.play().catch`（`:1483`）在 settle 前用闭包常量 `key` 删本次失败条目，`audio.onerror`（`:1982`）在 `failStreak++` 与 `step(1)`/`settle` 之前用 `current.id` 和当时 `currentQuality()` 删失败曲缓存，杜绝 4 分钟 TTL 内再次命中坏 URL。

**Bug #2：冷启动打开「我喜欢的音乐」4 秒以上**
- **不是图片/渲染慢**：基准实测接口 JSON 解析完成后，首批 **40 行**曲目 DOM 渲染仅需 **2–6ms**；把封面图片延迟设为 **4000ms** 时，首行文字照样出现，封面全就绪比首行晚 **10–12 秒**（图片走 `loading="lazy" decoding="async"` + `52px` 小图）。而且 `IntersectionObserver` 每批 40 条分片渲染在优化前就已有。`[S][E]`
- **真正的四个根因（按机制与贡献排序）**：
  1. **重复并发拉取同一 URL 且无请求去重，叠加浏览器 CORS 预检/发送调度推迟，把首行等待翻倍**（解释了 B/G/H ~3.96–4.01s 对比单请求 A ~2.03s 多出来的约 1.93s）：无 `mt-last-song` 冷启动时，boot 预填队列代码裸调 `api('/api/playlist')`（**不写 `mem` 缓存、不共享 Promise**），与 `openPlaylist` 的 `/api/playlist` 同时并发。由于线上 `vercel.json` **没有下发 `Access-Control-Max-Age`**（不缓存预检），实测第二个请求的 `OPTIONS` 虽已返回 200，其 `GET` 却被 Chromium 网络栈**推迟到第一个 `/api/playlist` 响应完整返回后才发出**。取证诊断中：第一份 500 首曲目在点击后 **1833ms** 就已到达页面，但 boot 把它直接填进 `queue` 丢在一边；`openPlaylist` 死等自己那份被推迟的请求，直到 **3634ms** 才拿到 JSON、**3636ms** 才画首行。`[S][E]`
  2. **曲目缓存只在内存 `mem`（TTL 5 分钟）**，无 `localStorage` 持久化；切后台 `enterBackgroundRelease` 还会 `mem.clear()`，所以跨冷启动必 miss。`[S]`
  3. **`rowLiked.onclick` 强串行 `await loadPlaylists()` 才能进 `openPlaylist`**：`/api/playlists` 未返回时一直停留在「我的」页干等（内部服务端还要串行 `account/get` + `user/playlist` 两次 eapi），列表回来后才发 `/api/playlist`（再付一次 `OPTIONS` 预检 + 接口耗时）。`[S][E]`
  4. **无主动预热与 liked id 持久化**：旧版想直接拉曲目必须先有歌单列表（拿不到 liked id 的独立存储），boot 预拉失败/未做缓存复用。`[S]`
- **最终修法**（全在 `J:\MTMUSIC\MT-MUSIC-Android\public\index.html`）：
  - **跨启动本地缓存 SWR**：`mt-cache-pl:<id>`（7 天 TTL、最多 8 个歌单、按最后写入时间 `t` 淘汰）+ 内存 `mem` 双层缓存；30 秒内刚拉过不重复发请求；其余后台静默 SWR，**全量逐项比对曲目 `id` 序列**（不再只比长度和第一首），变了才重绘。
  - **请求 Promise 合并（`plInflight`）+ `plLastFetchAt` 时间戳 + 请求代次 `plCacheGen`（必修 1）**：预热、点击、boot 预填队列全部走同一个 `fetchPlaylistTracks(id)`，**同一歌单同一时刻同一缓存代次只发 1 个真实请求**；只有确认返回 `Array.isArray(d.tracks)` **且 `gen === plCacheGen`（未失效）** 才写 `plLastFetchAt`/`mem`/LS；跨代次晚到的旧响应**绝不写缓存**，并按最新代次追拉最多 2 次把干净数据返回给原等待调用方（`fetchPlaylistTracksRaw`，`:3304` 起）。`invalidatePlaylists()`（`:3343` 起）**一次性递增 `plCacheGen++`、清空 `playlistsData`/`playlistsPromise`/`plLastFetchAt`/`plInflight`/`prefetchLikedAt`、删除 `mem` 中所有 `pl:` 键（保留 `ly:` 歌词缓存）并清除 LS 相关键**——彻底修复「加喜欢后 30s 冷却内重开命中旧 `mem` 直接 return」与「旧请求晚到写回旧快照」两条失效链路。`invalidatePlaylists()` 实测共 **3 个触发点**：右滑加喜欢成功（`:1941`）、「添加到歌单」加任意歌单成功（`:2549`）、扫码登录 `code===803` 成功（`:3515`）；**代码没有退出登录按钮触发它**（退出/账号页 `refreshAccountState`（`:3462` 起）未登录分支不调用 `invalidatePlaylists()`，仅 `paintAccount` 改文案）。
  - **LS 配额满真实重试（建议 a）**：`lsSet`（`:648`）内部 `try/catch` 捕获 `QuotaExceededError` 并**返回布尔值**（成功 `true`、失败 `false`，不向上抛）；`lsSetPlaylist`（`:3285` 起）检查 `if(lsSet(k, tracks)) return;`，失败时执行 `trimPlaylistLs(true)` 清空全部 `mt-cache-pl:*` 曲目缓存键腾空间后**再重试一次 `lsSet`**，仍失败则静默只保留内存缓存，绝不抛异常打断页面（T12 实测重试真实触发第 2 次 `setItem` 并落盘成功）。
  - **持久化 `mt-cache-liked-id`**：点击「我喜欢的音乐」时只要本地有 liked id（来自上次列表缓存或独立键），**不再串行等 `/api/playlists`**，立即 `showPage('list')` + `openPlaylist` 拉曲目，后台并发 `loadPlaylists()` 校准（id 变了才重定向）。
  - **空闲预热 `scheduleLikedPrefetch()`**：每次冷启动 `1200ms` 后独立触发（不依赖 `mt-last-song`）+ 进入「我的」`goTab('mine')` 触发，5 分钟冷却、`800ms` 延迟 + `requestIdleCallback` 空闲执行、后台 `visibilityState==='hidden'` 不预拉。
  - **物理网络硬下限诚实保留**：本地无曲目缓存且必须实时拉时，首行时间 ≈ `OPTIONS 预检 + /api/playlist 接口耗时 + ~6ms 渲染`（本轮 r4 定稿重测数值见 5.6 节 `local-bench-final-r4.json` / `scen2-final-r4.json` 与优化前快照 `-pre-r4.json` 对照，属于硬网络下限，客户端无法凭空消除服务端延迟；历史 `*-r3.json` 为上一轮存档）。`[E]`

### 0.3 维护红线与最容易踩的坑速查表（21 条）

| # | 坑 | 正确做法 / 事实 |
| --- | --- | --- |
| 1 | 改 `.github/workflows/build-android.yml` 里内联的 `MainActivity.kt` | **改了也白改！** workflow 先内联写一份 `MainActivity.kt`，随后执行 `node src-tauri/android-media/patch-android.mjs` 用仓库模板**整体覆盖**。改 `MainActivity` 必须改 `src-tauri/android-media/MainActivity.kt` 模板。`[S]` |
| 2 | 原生重新加 `requestAudioFocus` 想“配合”WebView 焦点 | **禁止！** 同 listener 才不自抢；原生 listener 与 WebView `AudioFocusDelegate` 是不同 `clientId`，加上 `DELAY_OK` 与同 UID 即时派发，必然重燃互踢。焦点归 WebView 独占。`[S]` |
| 3 | 改原生服务/Activity 特性忘了改 `patch-android.mjs` 自检 marker | CI 每次构建都会因自检 marker 缺失抛错失败。当前自检 marker 各 **7 个**（`patch-android.mjs:191–197`）：MainActivity 为 `['MTInsets','MTMedia','onWebViewCreate','enableEdgeToEdge','MtMediaService.attachWebView','MtMediaService.detachWebView','requestNotificationPermission']`；Service 为 `['android.media.session.MediaSession','FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK','MediaSession.Callback','PARTIAL_WAKE_LOCK','explicitPause','focusHoldTimeoutRunnable','performDowngrade']`。`[S]` |
| 4 | 以为清空 JS `navigator.mediaSession` actionHandler 就能关掉 WebView 系统焦点/焦点暂停 | **关不掉。** 焦点状态在 C++ `MediaSessionImpl::audio_focus_state_` 与 Java `AudioFocusDelegate`；`Suspend(kSystem)`/`Resume(kSystem)` 根本不走 JS actionHandler（只有 `SuspendType::kUI` 才查 `ShouldRouteAction`）。`[S]` |
| 5 | 把 `AUDIOFOCUS_REQUEST_DELAYED`（系统返回码 3）当成“暂停播放”信号 | Chromium `AudioFocusDelegate.java:159–165` 明确注释：`DELAYED` 表示系统已登记延迟焦点，**返回 `true` 让播放立即继续**！它和 C++ `AudioFocusResult::kDelayed`（浏览器自己推迟到可闻才申请）**同名不同义**。`[S]` |
| 6 | 调试时只 hook `audio.pause()` 判断“是谁暂停了歌” | 会漏掉 C++ `Suspend(kSystem)` 直接暂停播放器的路径！必须**同时监听 DOM `'pause'` 事件** + hook `HTMLMediaElement` 的 `pause` 方法记录调用栈：有 `pause()` 栈记录的是 JS/原生桥调的，只有 DOM `pause` 事件而没有 `pause()` 方法调用的就是 C++ 内部停的。`[S][E]` |
| 7 | 以为 APK 请求的是本仓 `api/*.js` | APK WebView 源是 `tauri://localhost` / `https://tauri.localhost`，`API_BASE` 指向 **`https://mtzoey.xyz`**（线上 Vercel，**2026-12-25 起部署自 Windows 仓 `J:\MTMUSIC\MT-MUSIC-Windows` → `ggl3322/MT-MUSIC-Windows`**；GitHub 旧网页仓 `ggl3322/MT-MUSIC` 已删除，本地残留目录 `J:\MT-MUSIC` 不再对应有效远端仓，切勿再推旧仓）。只改 Android 仓 `api/*.js` **不会**改变线上 APK 的接口行为。`[S]` |
| 8 | 乱加 `api/*.js` 文件 | Vercel Hobby 上限 **12 个 Serverless Functions**。当前 `api/` 下已有 **11 个 `.js`**（仅剩 1 个余量），多一个路径需合并接口并用 `vercel.json` rewrites 保持对外 URL 不变。`[S]` |
| 9 | 测跨域接口耗时只 hook Playwright `page.route` 拦截 `OPTIONS` | **拦不到！** Chromium 的 CORS 预检请求在网络栈内部发出，不经过 `page.route`。模拟预检延迟必须在**本地 HTTPS 服务端**按 `req.method === 'OPTIONS'` 延迟响应（纯静态 HTML 与 mock API 无预检的用例可直接 `page.route('https://tauri.localhost/**', fulfill)` 免开本地 443 端口）。`[E]` |
| 10 | 本地 mock `mtzoey.xyz` 没加浏览器 `--no-proxy-server` | 本机系统代理（如 `127.0.0.1:7690`）会把发往 `mtzoey.xyz` 的流量打到**真实线上服务器**！测试必须带 `--no-proxy-server` + `--host-resolver-rules=MAP mtzoey.xyz 127.0.0.1` 并校验页面请求 origin。`[E]` |
| 11 | 歌单失效 `invalidatePlaylists()` 只清 `playlistsData` 和 LS，漏清内存 `mem` / 30s 冷却 / 在飞 Promise，或不设请求代次 | **必修 1 已实证的两个坑**：① `openPlaylist` 先读 `memGet('pl:'+id)` 再查 `plLastFetchAt` 30s 冷却——漏清任意一项，「刚拉过喜欢列表 → 30s 内加喜欢 → 再点喜欢」就会命中旧数组直接 return 不发请求；② 失效前已发出的请求晚到会把旧账号/加歌前快照写回 `mem`/LS。必须 `plCacheGen++` + 清 `mem` 中 `pl:*`（保留 `ly:*`）+ `plLastFetchAt.clear()` + `plInflight.clear()` + `playlistsPromise=null` + `prefetchLikedAt=0`，且写缓存前校验 `gen === plCacheGen`、`finally` 清 `plInflight` 时比对 Promise 引用（`plInflight.get(id) === p`）。`[S][E]` |
| 12 | 把 WebView 因外部音频焦点丢失（如来电 `LOSS_TRANSIENT`）产生的暂停和用户手动暂停混为一谈，统一 3 秒降级 `stopForeground(DETACH)`；或对 15s 重试窗口作「绝不裸播」绝对化承诺 | 若外部焦点暂停 3 秒就撤前台，焦点归还时服务已在后台，Android 12+ 非豁免场景重新 `startForeground` 会抛 `ForegroundServiceStartNotAllowedException`（焦点归还与普通媒体键均**不在**官方豁免列表）。正确做法：显式暂停与播放失败终态（`explicitPause=true`）走 3s 降级；外部焦点暂停（`explicitPause=false` 且无 `audio.error`）保持前台最多 15min、只释放 WakeLock。降级后恢复若 `startForeground` 仍被拒，走 t=3/6/9/12/15s 有上限重试——**该窗口期内服务可能 `fg=false`（非前台）而 `wl=true`（WakeLock 兜底）且 `<audio>` 已收到 `play`**；15s 全败后服务主动 `sendToJs("pause")` 收停 `<audio>` 并降级，保证不发生「无限期无前台保护裸播」。`[S][E]` |
| 13 | 通知/MediaSession 回调不检查 `webViewRef == null` 就执行 `userPlay` / 置 `playing=true` | 进程被杀后点残留通知会拉起「有前台通知 + WakeLock，但无 WebView、无 `<audio>`、命令被 `sendToJs` 静默丢弃」的空壳僵尸服务。无 WebView 时所有用户控制与媒体键回调一律 `stopEverything()`；`onStartCommand` 仅对携带 `playing=true` 的 `STATE` 给 1.5s attach 复查窗口。`[S][E]` |
| 14 | 外层 `lsSetPlaylist` 靠 `try/catch` 捕获 `QuotaExceededError` 重试，但底层 `lsSet` 内部已经吞了异常 | 内层吞掉异常后外层 `catch` **永远不会执行**，所谓「配额满自动清理重试」形同虚设（建议 a 实证）。底层 `lsSet` 必须返回布尔（`true`/`false`），外层显式判断 `if(lsSet(k, tracks)) return;` 再执行 aggressive 清理重试。`[S][E]` |
| 15 | 测试里模拟「Android 12+ 拒绝 `startForeground`」不分青红皂白全抛异常；或测原生权限桥不设 Android UA | ① Android 12+ 限制的是**从后台启动/提升为前台服务**，**已在前台的服务重复调 `startForeground` 刷新通知是合法操作**——测试桩只在 `rejectFgStart && !this.foreground` 时抛异常才符合真实语义，否则会误伤「外部焦点保持前台期间刷新通知」；② 前端 `IS_ANDROID = /Android/i.test(navigator.userAgent)`，桌面 Edge 默认 UA 不含 `Android` 会让 `hasNativeMedia()` 为 false，测 `requestNotificationPermission` 桥必须给 Playwright context 设置 Android User-Agent。`[E]` |
| 16 | 认为媒体 `error` 后 `<audio>` 必然 `paused=true`，或播放失败终态（无 URL、`play().catch`）只清 `nativeTrackTransition` 不置 `nativeExplicitPause` | **三轮必修实证（r4 E3a 真实 HTTP 404 探针确认根因）**：Chromium 播放中途出错派发 `error` 事件时，业务 `onerror` 执行前 `audio.paused` 可以为 `false`（真实 404 下 `errCode=4, pausedBeforeAppHandler=false`）！① `syncNativeMedia` 的 `playing` 必须写成 `!!(!audio.paused && !audio.ended && !audio.error)`（`:1291`）；② 失败终态统一调 `settleNativePlaybackFailure()`（`:1301–1306`）：先置 `nativeTrackTransition=false; nativeExplicitPause=true` 再 `audio.pause()`，最后 `syncNativeMedia(true)`——使原生走 3s 显式降级（释放 FGS/WakeLock/ongoing 通知）而不是 15min 外部焦点保持，且 `<audio>` 落到 `paused=true`（按钮分支同步判 `audio.error`，`:1842`）。**注意：`pause()` 只解决原生降级与按钮分支判断，不清除元素上的坏源——重试清源见第 19 条。** 自动切下一首重试（`failStreak` 未达上限）属中间态，不提前降级。`[S][E]` |
| 17 | `fgRetryRunnable` 重试补回前台后不看 `inTrackTransition` 一律 `sendToJs("play")` | 切歌间隙（`transitioning`）里前端 `audio.src` 已被 `playSong` 移除：若重试成功时收到 `play`，`nativePlayAudio()` 会因 `!audio.src` 重新调 `playSong(current)` 清掉 `nativeTrackTransition`、重复请求 URL 并终止在飞请求；`onended` 场景还可能把已播完旧歌从头重播。原生改为 `if (!inTrackTransition) sendToJs("play", 0.0)`（`MtMediaService.kt:218`），切歌间隙只补前台服务与 WakeLock；前端 `__mtNativeMedia` 的 `'play'` 分支再加 `if(nativeTrackTransition) syncNativeMedia(true); else nativePlayAudio();`（`:1344`）做双保险。非切歌恢复（`inTrackTransition=false`）仍保留幂等补发 `play` 的恢复能力（N10 对照组 `playSentB=2`）。`[S][E]` |
| 18 | `stopEverything()` 已 `mediaSession.setActive(false)`，但只依赖 `onCreate` 激活 MediaSession | 服务收到 `stopSelf()` 后，在 AMS 真正回调 `onDestroy` 之前存在同一 Java 实例仍在内存的窗口；若此时 AMS 投递新的 `STATE` intent 或 MediaSession 回调触发恢复，`onCreate` **不会重跑**，MediaSession 会一直 `isActive=false`，导致锁屏与耳机按键失效。必须在 `applyState` 的切歌分支（`MtMediaService.kt:451`）、`nextState.playing` 分支（`:465`）以及 `userPlay()`（`:516`）补 `try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}`（N11 实测 `serviceIdentityHash` 不变前提下 `msActive` 由 `false` 恢复为 `true`）。`[S][E]` |
| 19 | `<audio>` 因真实坏源进入 `error` 终态后，重试时保留旧 `src` 直接调 `audio.play()`；或复用 4 分钟 TTL 内的 `songUrlCache` 旧 URL | **四审必修实证 + 五审缓存清理补强（E3a 真实 404 探针 + WorkBuddy 无头 Edge）**：`error` 后即使 `pause()` 把 `paused` 变成 `true`，坏 `src` 与 `MediaError(code=4)` 仍残留在元素上（`readyState=0, networkState=3`）。此时调 `audio.play()` 会**立即 reject `NotSupportedError`（The element has no supported sources.）**，**不触发 `loadstart`、不发新媒体请求**，导致无限失败只能切歌！此外 `playSong` 的 `songUrlCache` 有 **4 分钟 TTL**（`:1464`），若坏源 URL 残留在缓存中且未清除，直接 `playSong(current)` 仍会从缓存取出同一个坏 URL。**正确做法（r5 现行）**：① **失败发生当下已提前清缓存**——`audio.onerror` 在 `:1982`（`step` 改 `current` 前）与 `playSong` `.catch` 在 `:1483`（用闭包 `key`）先删掉失败曲坏 URL（见第 21 条）；② 重试时 `nativePlayAudio()` 的 `if(audio.error)` 分支（`:1312–1319`）仍保留 `:1315` `songUrlCache.delete(...)` 作为**幂等双保险**，再 `playSong(current)`（`:1316`）借卸载清源彻底清错并重新请求 `/api/song/url`（无 `current` 走 `:1317` `settle`），且 `:1313` 有切歌动画守卫（见第 20 条）。测试此类重试**禁止用 getter 注入假 `error` 或手动把 mock `error` 清成 `null`**，必须用真实 404/坏流让 Chromium 原生报错后只点一次播放键验证（r4 与 r5 E3b/E5 均实测通过）。`[S][E]` |
| 20 | 错误态切歌动画期间，原生桥 `play`/`toggle` 无 `SWITCH.running()` 守卫便调用 `nativePlayAudio()` 重试残留 `audio.error` | **后果**：动画期 `nativeTrackTransition=false`、`current` 仍是旧歌 A，重试分支 `playSong(A)` 触发 `SWITCH.abort()` 只 `cleanup` 不调 `done()`，把切向 B 的 1140ms 动画吞掉并重播旧歌 A。**正确做法（五审建议 1 最小改动）**：守卫加在 `nativePlayAudio` 的 `audio.error` 分支首行（`:1313` `if(SWITCH && SWITCH.running && SWITCH.running()) return;`），与屏幕 `#playBtn` 守卫（`:1838`）对齐；不改变正常无 error 切歌动画期桥指令的既有行为（E6/E7 回归覆盖，r5 实测通过）`[S][E]` |
| 21 | 把「用户点击重试时才删 `songUrlCache`」当成唯一清缓存防线，忽略 `audio.onerror` 自动下一首与 `playSong` 的 `play().catch` 失败当下的坏缓存 | **后果**：失败后的坏 URL 会在 4 分钟 TTL 内继续留存、可能被再次取用；若在 `step(1)` 切歌改完 `current` 之后才删，又会误删新切到的 B 的缓存。**正确做法（五审建议 2）**：`onerror` 在 `:1982`（`failStreak++` 与 `step(1)` 改 `current` 之前）用失败曲当时的 `current.id` 与 `currentQuality()` 删；`playSong` 的 `play().catch` 在 `:1483` 用闭包常量 `key`（`:1462` 与本次 `song.id`/`level` 绑定）在 `settle` 前精确删本次失败条目，不受后续 `current` 或音质档变化影响（E8/E9 回归覆盖，E3b 点击前缓存实测已为 `null`）`[S][E]` |

### 0.4 项目协作铁律与原生代码注入机制（CI 必读）

#### 0.4.1 三仓隔离与版本号纪律（2026-12-25 起）

- **三个本地目录 ↔ 三个 GitHub 仓库严格一一对应**（详见各仓当前 `AGENTS.md`；GitHub 旧仓 `ggl3322/MT-MUSIC` 已于 2026-12-25 删除，本地残留目录 `J:\MT-MUSIC` 文件夹虽还在磁盘上但已不再对应任何有效远端仓，不要使用）：
  - `J:\MTMUSIC\MT-MUSIC-Android` ↔ `ggl3322/MT-MUSIC-Android`：Android APK。
  - `J:\MTMUSIC\MT-MUSIC-iOS` ↔ `ggl3322/MT-MUSIC-iOS`：iOS ipa。
  - `J:\MTMUSIC\MT-MUSIC-Windows` ↔ `ggl3322/MT-MUSIC-Windows`：**Windows exe 兼网页版 `mtzoey.xyz`**（同一份 `public/index.html`、同一版本号；Vercel 连接该仓 `main` 自动部署）。
- 不互相拷贝覆盖代码；改哪端进哪端目录。推送前后必须跑 `node scripts/sync-check.cjs` 逐文件核对（退出码 0 才算同步）。
- **AI 永不自作主张升版本号、建 tag、推送或发版**；版本由作者拍板。升版需五处一致：`public/index.html`（关于框版本 + `APP_VERSION`）、`package.json`、`package-lock.json`、`src-tauri/Cargo.toml`、`src-tauri/tauri.conf.json`（当前 Android 五处均为 **`0.3.0`**；三端版本号各自独立，网页跟 Windows exe 同版本）。
- `.signing/` 密钥与密码绝不读取、打印、提交；Android 签名密码只存 GitHub Secret `ANDROID_KEYSTORE_PASSWORD`。

#### 0.4.2 原生代码三件件套与 `patch-android.mjs` 工作原理 `[S]`

Android 原生保活/MediaSession 不直接放在 `src-tauri` 已生成的 `gen/android` 里（CI 每次跑 `tauri android init` 都会重建 `gen/android`），而是采用**仓库模板 + 注入脚本**模式：

| 文件 | 职责 | 关键事实 |
| --- | --- | --- |
| `src-tauri/android-media/MainActivity.kt`（101 行） | `MainActivity` 完整模板：包含原 `MTInsets` 安全区桥（59、74–82 行）+ `MTMedia` 原生媒体桥（85–100 行） | 第 60 行 `webView.addJavascriptInterface(MediaBridge(applicationContext), "MTMedia")`；61 行 `MtMediaService.attachWebView(applicationContext, webView)`；65–72 行 `onDestroy` 调 `MtMediaService.detachWebView(wv, isChangingConfigurations)`（69 行）；86–91 行 `MediaBridge.syncState` 转调 `MtMediaService.syncFromJs`；34–42 行 `requestNotificationPermissionOnce()`（Android 13+ 检查未授予才请求 `POST_NOTIFICATIONS`，requestCode 9201）；**冷启动 `onCreate`（19–32 行）不再请求权限**（建议 e），改由 `MediaBridge.requestNotificationPermission()`（94–99 行，`@JavascriptInterface`，内部 `runOnUiThread`）在前端首次播放时按需触发 |
| `src-tauri/android-media/MtMediaService.kt`（891 行） | 前台服务、framework `MediaSession`、通知、WakeLock、显式/外部焦点暂停分流与前台重试状态机、`MTMedia` 回调入口 | 使用系统自带 `android.media.session.MediaSession` / `MediaMetadata` / `PlaybackState`（API 21+），**不引入 `androidx.media` 或 `media3` 外部依赖**，避免 CI `tauri android init` 重建工程时的 Gradle 依赖/版本冲突；**不申请任何系统音频焦点** |
| `src-tauri/android-media/patch-android.mjs`（209 行） | 在 CI `tauri android init` 之后把上述源码与配置注入 `gen/android` | 见下 |

`patch-android.mjs` 的具体动作 `[S]`：

1. **写 Kotlin 文件**：用仓库模板 `MainActivity.kt` **整体覆盖** `gen/android/app/src/main/java/<pkg>/MainActivity.kt`（第 4 行注释明示“完整包含原 MTInsets 逻辑 + 新增 MTMedia 原生桥”），并把 `MtMediaService.kt` 拷入同包目录。
2. **AndroidManifest.xml 注入**：
   - 权限（51–56 行）：`FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_MEDIA_PLAYBACK`、`POST_NOTIFICATIONS`、`WAKE_LOCK`。
   - 服务声明（71–78 行）：`android:enabled="true"`、`android:exported="false"`、**`android:stopWithTask="false"`**（滑掉最近任务系统默认不杀服务，交由 `onTaskRemoved` 与 `MainActivity.onDestroy → detachWebView(wv, false)` 协同处理；注意 WebView 随 Activity 销毁时 `<audio>` 物理销毁，所以 `detachWebView(..., false)` 会触发 `stopEverything()` 停服，见 2.7.3）、`android:foregroundServiceType="mediaPlayback"`。
3. **生成 5 个 VectorDrawable 图标**：`mt_ic_note`、`mt_ic_play`、`mt_ic_pause`、`mt_ic_next`、`mt_ic_prev`（用于通知小图标、通知动作按钮与 MediaSession 图标，避免 R8 或资源名问题）。
4. **ProGuard / R8 keep 规则**（`patchProguard`，109–120 行）：追加 `-keepclassmembers` 保护 `@android.webkit.JavascriptInterface` 注解方法、`MtMediaService` 类本身、`MainActivity$*` 内部类的 `@JavascriptInterface` 方法。**漏掉这条会导致 Release 包 `@JavascriptInterface` 被混淆裁剪、JS 调 `MTMedia.syncState` / `MTMedia.requestNotificationPermission` 静默失效**（本轮新增 `requestNotificationPermission` 也是 `@JavascriptInterface`，已被既有 `MainActivity$*` keep 规则覆盖，N1/T13 验证其桥方法存在且可调用）。
5. **Activity 与 Service 双自检 marker**（`patch-android.mjs:191–197`，各 **7 个**字符串）：
   - `MainActivity` 自检（191–193 行），缺任一即抛错终止 CI：
     ```js
     ['MTInsets', 'MTMedia', 'onWebViewCreate', 'enableEdgeToEdge', 'MtMediaService.attachWebView', 'MtMediaService.detachWebView', 'requestNotificationPermission']
     ```
   - `MtMediaService` 自检（195–197 行），缺任一即抛错终止 CI：
     ```js
     ['android.media.session.MediaSession', 'FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK', 'MediaSession.Callback', 'PARTIAL_WAKE_LOCK', 'explicitPause', 'focusHoldTimeoutRunnable', 'performDowngrade']
     ```
   > 历史教训：早期旧 marker 里含 `'AudioFocusRequest'`，退出焦点时换成了 `'MediaSession.Callback'`；本轮 WorkBuddy 二审返修在 Service marker 追加 `'explicitPause'`、`'focusHoldTimeoutRunnable'`、`'performDowngrade'`（锁死显式/外部暂停分流与降级核心实现），在 MainActivity marker 追加 `'requestNotificationPermission'`（锁死按需权限桥，防止回退成冷启动弹窗）。如果以后增删服务的核心组件，**务必同步检查这两组 marker 并真编译验证**（本轮已在模拟目录连跑两次 patch 幂等自检通过，且生成的两份 `.kt` 经 kotlinc 真编译 `exit=0`，见附录 B）。
6. **本地幂等测试支持**：支持命令行参数 `--gen-dir=<dir>`（`parseGenDir`，17–22 行）或环境变量 `MT_ANDROID_GEN_DIR` 指向任意模拟的 `gen/android` 目录（脚本探测 namespace 的文件是 **`app/build.gradle.kts`**）进行本地注入测试，无需真的跑 `tauri android init`；重复执行两次结果幂等。

#### 0.4.3 GitHub Actions workflow 执行顺序（维护大坑）`[S]`

`.github/workflows/build-android.yml` 关键步骤顺序：

- 第 53–54 行：`tauri android init` 生成 `gen/android`。
- 第 55–121 行：内联脚本写入一份**只含 `MTInsets` 桥**的 `MainActivity.kt`（103–106 行注册 `InsetsBridge` 为 `"MTInsets"`）。这份内联 Kotlin **会被下一步整体覆盖**。
- **第 122–124 行：`run: node src-tauri/android-media/patch-android.mjs`** —— 在这里用 `src-tauri/android-media/MainActivity.kt` 模板覆盖并补上 `MTMedia` 桥与服务。
- 第 126–127 行（`if: inputs.version`）：用 `sed` 改写 `APP_VERSION`。
- 另外：workflow 122–123 行的 step 名称与注释里还残留 `audio focus` 字样，**只是文字标签，不代表当前服务还申请音频焦点**，本轮按“只改必要范围”边界未动 workflow 文字。
- 另注：部分工具推送 `.github/workflows/*.yml` 会遇 403，按手册约定如需改 workflow 可用 GitHub 网页编辑（本轮未改）。

---

## 1. APK 网络与接口底座

### 1.1 APK 实际请求的是哪里：`API_BASE` 与跨域模型 `[S]`

`public/index.html` 第 636 行：

```js
const API_BASE = (location.protocol === 'tauri:' || location.hostname === 'tauri.localhost') ? 'https://mtzoey.xyz' : '';
```

- **APK 内**：Tauri WebView 加载本地资源，origin 是 `https://tauri.localhost`（或 `tauri:`），因此**所有 API 请求发往 `https://mtzoey.xyz`**（线上 Vercel Serverless，对应网页仓 `J:\MT-MUSIC` → `ggl3322/MT-MUSIC`）。
- **网页版**：同源部署，走空 `API_BASE`，直接请求同源 `/api/...`。
- 推论：**APK 的服务端接口代码归网页仓部署**，Android 仓里的 `api/*.js` 与 `server/index.js` 用于本地开发/对齐契约，修改接口必须让线上 `mtzoey.xyz` 更新才对线上 APK 生效。按 `AGENTS.md` 约定，改接口时 `api/*.js`（Vercel）与 `server/index.js`（本地 Node）必须保持路由与行为一致。

### 1.2 前端 `api()` 封装与 CORS 预检（性能与测试的关键变量）`[S]`

- `api(path, opts)`（638–645 行）：
  - 默认超时 `opts.timeout || 12000`（使用 `AbortSignal.timeout`）。注意：**预取接口单独传 `{timeout: 8000}`（1431 行）**，普通 `playSong` 取 URL 与 `fetchPlaylistTracks` 走默认 **12000ms**。
  - 若 `localStorage.getItem('mt-cookie')` 非空，自动加自定义请求头 **`'x-netease-cookie': c`**。
- **为什么几乎每次 API 请求都带一次 `OPTIONS` 预检**：
  - 请求源是 `https://tauri.localhost`，目标源是 `https://mtzoey.xyz`，属于**跨源（cross-origin）请求**；自定义头 `x-netease-cookie` 不属于 CORS 安全列表头（simple headers），因此触发预检。
  - 线上 `vercel.json`（Android 仓与网页仓一致）下发的响应头：
    - `Access-Control-Allow-Origin: *`
    - `Access-Control-Allow-Methods: GET, OPTIONS`
    - `Access-Control-Allow-Headers: Content-Type, x-netease-cookie`
    - 全局 `Cache-Control: no-cache`
    - **没有 `Access-Control-Max-Age`**！
  - 没有 `Access-Control-Max-Age` 意味着浏览器**不会把预检许可缓存一段时间复用**（不同 Chromium 版本对缺失该头的缓存策略为不持久缓存），所以**每次新的跨域 `GET` 都要先跑一次 `OPTIONS` RTT 并等它返回后才发 `GET`**。这一行为在第 5 章「双请求碰撞翻倍」中被反复实测证实。
- **音频流本身不走 `api()`**：`/api/song/url` 返回 CDN 直链后，前端把 `http:` 替换为 `https:`（`playSong` 1482 行 `audio.src = res.url.replace(/^http:/,'https:')`）赋给 `<audio src>`，由 Chromium 媒体栈直接拉流，**不带 `x-netease-cookie` 自定义头，也没有 fetch 的 CORS 预检**。
- **登录 Cookie 存储纪律**：用户扫码/登录得到的 cookie 存 `localStorage['mt-cookie']`，通过请求头带给服务端；绝不提交进仓库。

### 1.3 服务端接口与网易云 eapi 实现细节 `[S]`

#### 1.3.1 上游 eapi 协议与 Cookie 优先级（`lib/netease.js`、`lib/cookie.js`）

- `eapiRequest`（`lib/netease.js:24–39`）：
  - 请求地址：把上游 path 里的 `/api/` 替换为 `/eapi/` 后 POST 到 `https://interface.music.163.com/eapi/...`（例如 `/api/v6/playlist/detail` → `https://interface.music.163.com/eapi/v6/playlist/detail`）。
  - `Content-Type: application/x-www-form-urlencoded`，UA `Chrome/120`，`Cookie: os=pc; appver=3.0.18; ${cookie}`，body 为自研 `eapiEncrypt` 加密后的 `params=...`，响应先尝试 JSON 解析、失败再 `eapiDecrypt`。**自研实现，不引入他人 api-enhanced / YesPlayMusic 代码**。
  - **服务端 `fetch` 本身未设超时**：Vercel 函数默认执行时长就是事实上的上限；上游慢或挂起时，前端只能靠 `AbortSignal.timeout`（默认 12s）中断自己的等待。
- `getCookie(req)`（`lib/cookie.js:4–10`）优先级：
  1. `req.headers['x-netease-cookie']`（用户个人 cookie，来自 `localStorage['mt-cookie']`）
  2. `process.env.NETEASE_COOKIE`（服务端环境变量）
  3. `server/.cookie` 本地文件（仅本地开发，`.gitignore` 已排除，严禁读取/提交）。
- 未登录（无 cookie）时调 `/api/song/url` 常因版权/会员/登录限制返回 `url: null`，前端据此走 `failStreak` 跳下一首或提示“这首歌暂时播不了”。

#### 1.3.2 核心接口行为对照表

| 前端调用路径 | 服务端实现 | 上游 eapi 与串并行结构 | 返回与已知限制 |
| --- | --- | --- | --- |
| `/api/playlists` | `api/playlists.js`（本地对应 `server/index.js:190–197`） | **严格串行两次上游请求**：先 `await accountInfo(cookie)`（`netease.js:203`，`/api/nuser/account/get`）拿 `profile`；`profile` 为 null 直接返回 `{loggedIn:false, liked:null, playlists:[]}`；否则 `await userPlaylists(profile.userId, cookie)`（`netease.js:208`，`/api/user/playlist` 参数 `{uid, limit:1000, offset:0}`） | 以 `p.specialType === 5` 识别「我喜欢的音乐」作为 `liked`，其余放入 `playlists`。返回 `{loggedIn:true, nickname, liked, playlists}`（`playlists` 已剔除 liked） |
| `/api/playlist?id=...` | `api/playlist.js` | **单次上游请求**：`playlistTracks(id, cookie)`（`netease.js:239–243`，默认 `limit=500`）调 `eapiRequest('/api/v6/playlist/detail', { id, n: limit, s: 0 })`（**不是循环拉每首详情**） | 取 `data.playlist.tracks` 经 `mapSong`（`netease.js:42–54`）映射为 `{id, name, artists, artistId, album, albumId, cover, durationMs}`。**接口层硬上限：歌单超过 500 首时只返回前 500 首**（`n:500`），前端缓存也只会存这 ≤500 首（本轮未改此服务端逻辑） |
| `/api/song/url?id=...&level=...` | `api/song/url.js`（注意在子目录 `song/` 下，占 1 个 function） | `eapiRequest('/api/song/enhance/player/url/v1', { ids: JSON.stringify([Number(id)]), level: params.get('level') ?? 'standard', encodeType: 'aac' })` | 返回 `{url, br, type, freeTrial}`；前端缓存 key 为 `id\|level` |
| `/api/lyric?id=...` | `api/lyric.js` | eapi 拉取 LRC | 前端按需拉取；有原生桥且在后台 `visibilityState==='hidden'` 时**切歌不发 `/api/lyric`**（见 2.6 节 `setSongUI`），横屏回前台若发现歌词未加载再补拉 |

#### 1.3.3 Vercel Serverless Function 数量预算 `[S]`

Vercel Hobby 套餐上限 **12 个 Serverless Functions**，`api/` 下每有一个 `.js` 入口文件就算 1 个函数（子目录里的也算）。当前 `api/` 目录共 **11 个 `.js` 文件 = 11 个函数，仅剩 1 个余量**：

```text
api/add.js          api/lyric.js        api/search.js
api/hot.js          api/playlist.js     api/update.js
api/intelligence.js api/playlists.js    api/recommend/daily.js
api/login.js        api/song/url.js
```

- 合并范式已有先例：`vercel.json` 用 rewrites 把 `/api/login/key`、`/api/login/check`、`/api/login/refresh` 三个对外路径合并到 `api/login.js` 一个函数内分发。
- 规则：**要新增第 12 个接口前必须先数 `api/` 文件数**；超过 12 前必须合并接口并用 `vercel.json` rewrites 保持对外 URL 不变。

---

## 2. 播放链路全图（前端 ↔ 原生 ↔ WebView/Chromium ↔ AOSP）

### 2.1 总体分层架构图 `[S]`

MT Music Android **没有在 Kotlin 原生层放 `MediaPlayer` / `ExoPlayer`**。真正的解码与发声者是 **WebView 里的 HTML `<audio>` 元素**；原生 `MtMediaService` 只做“系统门面”（前台服务身份、通知、锁屏 MediaSession、唤醒锁）与“外部指令转发器”。因此**整条链路里有且只能有一个音频焦点管理者**：要么全交给 WebView，要么全交给原生。当前定稿选择前者。

```text
┌────────────────────────────────────────────────────────────────────────────┐
│ AOSP 系统服务 (system_server / audioserver)                                   │
│  - MediaFocusControl: mFocusStack (按 clientId 区分条目), 通话/LOCK 锁判断,    │
│    DELAYED 延迟队列, 同 UID 快速派发                                        │
│  - AudioService / AudioPolicy: 外部焦点策略 mFocusPolicy (250ms 等待超时)     │
└────────────▲───────────────────────────────┬───────────────────────────────┘
             │ Binder requestAudioFocus /    │ onAudioFocusChange (按 listener 实例)
             │ abandonAudioFocusRequest      │ (clientId = AudioManager.toString()
             │                               │      + listener.toString())
┌────────────┴───────────────────────────────▼───────────────────────────────┐
│ WebView 内部（Chromium content 层，不归网页 JS 直接管，JS 清 mediaSession 无效） │
│  <audio> 元素                                                                │
│    └─ C++ MediaSessionImpl (audio_focus_state_: INACTIVE/ACTIVE/SUSPENDED)   │
│         └─ C++ AudioFocusDelegateAndroid                                     │
│              - 延迟可闻: kDeferAudioFocusUntilAudible (IsCurrentlyAudible)   │
│              - OnSuspend→Suspend(kSystem), OnResume→Resume(kSystem)         │
│              └─ JNI ↔ Java AudioFocusDelegate (content/.../AudioFocusDelegate)│
│                   - 持有 mFocusRequest (自己的 OnAudioFocusChangeListener)   │
│                   - 接收 DELAYED 返回 true 继续播; LOSS→abandon+onSuspend   │
└────────────▲───────────────────────────────────────────────▲───────────────┘
             │ 播放/暂停/进度事件                               │ window.__mtNativeMedia(cmd,arg)
             │ (DOM play/pause/timeupdate/ended)              │ (wv.evaluateJavascript, 主线程 post)
┌────────────┴───────────────────────────────────────────────┴───────────────┐
│ WebView 前端 JS (public/index.html)                                         │
│  <audio id="audio"> (HTML 632行; const audio 在 684行)                        │
│   ├─ audio.onplay / audio.onpause → syncNativeMedia(true) 强制回流           │
│   │    (携带 playing / transitioning / explicitPause 显式暂停标志)           │
│   ├─ audio.ontimeupdate → 跨整秒 syncMediaPos → syncNativeMedia(false) [4s节流]│
│   ├─ window.MTMedia.syncState(json)  ───────────────┐                        │
│   ├─ window.MTMedia.requestNotificationPermission()│ (首次播放按需申请权限)  │
│   └─ playSong / step / SWITCH / nativePlayAudio     │                        │
└────────────────────────────────────────────────────┼────────────────────────┘
                                                     │ @JavascriptInterface
┌────────────────────────────────────────────────────▼────────────────────────┐
│ Android Kotlin 原生侧 (src-tauri/android-media/)                             │
│  MainActivity.MediaBridge (60行注册; syncState 87-91行 /                    │
│    requestNotificationPermission 95-98行, JavaBridge 线程)                  │
│    → MtMediaService.syncFromJs (解析 JSON, bridgeHandler.post 到主线程)      │
│      → MtMediaService.applyState (显式暂停3s降级/外部焦点暂停保持前台≤15min/  │
│        降级后恢复15s有上限重试与裸播收停/25s切歌保护/WakeLock/通知)          │
│  MediaSession.Callback / 通知按钮 / 耳机按键 → userPlay / userPause / ...    │
│    (各方法首行检查 webViewRef==null → stopEverything() 防僵尸)              │
│    → sendToJs(cmd, arg) → window.__mtNativeMedia(cmd, arg)                   │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 JS ↔ Kotlin 双向桥协议 `[S]`

#### 2.2.1 JS → Kotlin：`window.MTMedia.syncState`（单向状态推送）

- 检测开关 `hasNativeMedia()`（`index.html:1248–1250`）：`IS_ANDROID && window.MTMedia && typeof MTMedia.syncState === 'function'`。
  - `IS_ANDROID = /Android/i.test(navigator.userAgent)`（635 行）；`MainActivity.kt:60` 用 `webView.addJavascriptInterface(MediaBridge(applicationContext), "MTMedia")` 注入该对象。
- `syncNativeMedia(force)`（`index.html:1277–1298`）：
  - **节流**：非 `force` 调用时，若 `Date.now() - lastNativeMediaPush < 4000` 直接 `return`（`lastNativeMediaPush` 变量定义在 **1272** 行，该行同时声明 `nativeMediaDucked`、`nativeSavedVolume`、`nativeTrackTransition`、`nativeExplicitPause`）。**4000ms 节流只卡非强制包，`syncNativeMedia(true)` 立即发送。**
  - payload JSON 字段：

    | 字段 | 取值规则（行号） |
    | --- | --- |
    | `title` / `artist` / `album` | 来自 `current` 歌曲对象（1285–1287） |
    | `cover` | `nativeCoverUrl()`（1273–1276）：专辑封面 URL 转为 `https:` 并调 `imgUrl(c, 500)`（500px 尺寸档位；无封面为空串） |
    | `durationMs` | `Math.max(0, Math.round(durSec * 1000))`（1289；`durSec` 优先 `audio.duration`，不可用时回退 `current.durationMs / 1000`，1283 行） |
    | `positionMs` | `Math.max(0, Math.round((audio.currentTime \|\| 0) * 1000))`（1290） |
    | `playing` | **`!!(!audio.paused && !audio.ended && !audio.error)`**（1291，布尔，由 `<audio>` 真实状态计算；**三轮必修新增 `!audio.error`**：Chromium 媒体 `error` 后 `audio.paused` 可能仍为 `false`，漏掉 `!audio.error` 会把出错状态误报为 `playing:true`） |
    | `transitioning` | `!!nativeTrackTransition`（1292；变量声明在 1272 行） |
    | `explicitPause` | `!!(nativeExplicitPause \|\| audio.ended)`（1293；**区分「用户显式暂停/失败终态/自然播完」与「外部焦点丢失暂停」的核心字段**：`nativeExplicitPause` 初值 `false`（1272），在以下位置置 `true`：用户点暂停（`playBtn.onclick` 1841）、原生 `'pause'`/`'toggle'` 暂停分支（1345/1348）、**失败终态收停函数 `settleNativePlaybackFailure()`（1303）**；在 `nativePlayAudio`（1319）、`playSong`（1449）、`audio.onplay`（1955）清回 `false`；外部 C++ `Suspend(kSystem)` 不会置它，因此外部焦点暂停（且无 error）上报 `explicitPause:false`） |
    | `rate` | `audio.playbackRate`（有限且非 0 时取原值，否则 `1`）（1294） |

  - 线程模型：JS 调 `window.MTMedia.syncState(JSON.stringify(payload))`（1296 行）在 Android WebView 的 **JavaBridge 后台线程**进入 `MainActivity.MediaBridge.syncState`（`MainActivity.kt:87–91`）→ 调 `MtMediaService.syncFromJs(json)`（`MtMediaService.kt:121–146`）→ `MtMediaService` 在内部解析 JSON 后 **`bridgeHandler.post { ... }`（`bridgeHandler` 定义于 `MtMediaService.kt:97`）切回主线程执行 `applyState`**。**从 JS 发起同步到 `applyState` 跑完存在一次跨线程排队延迟，绝非同步瞬时完成。**
  - 另一桥方法 `window.MTMedia.requestNotificationPermission()`（`MainActivity.kt:94–99`，`@JavascriptInterface`）：内部通过 `runOnUiThread { requestNotificationPermissionOnce() }` 切回 Activity UI 线程检查并请求通知权限（建议 e）。前端封装 `ensureNativeNotificationPermission()`（`index.html:1253–1261`）带 `nativeNotifPermRequested`（声明于 **1252** 行）一次性标记与 try/catch：整个页面生命周期最多调用桥 1 次。

#### 2.2.2 Kotlin → JS：`window.__mtNativeMedia(cmd, arg)`（命令下发）

- 原生侧 `MtMediaService.sendToJs`（`MtMediaService.kt:148–163`）：只放行白名单命令（150 行：`'play'`, `'pause'`, `'next'`, `'prev'`, `'toggle'`, `'seekTo'`, `'seekBy'`, `'duck'`, `'unduck'`, `'sync'`——注意白名单虽含 `'duck'`，但当前代码**没有任何分支主动发送 `'duck'`**），经 `wv.post { wv.evaluateJavascript(...) }` 在 WebView 主线程执行；**当 `webViewRef == null` 时在 156 行直接 `return` 丢弃命令**（所以任何「置 `playing=true` 后再 `sendToJs`」的函数若没有前置 `webViewRef` 守卫，都会在无 WebView 时变成「内部状态已改但 `<audio>` 根本没收到命令」的假象——这正是必修 3 的隐患机理）。
- 前端 `window.__mtNativeMedia`（`index.html:1339–1371`）完整分发表：

| `cmd` | 前端行为（精确行号） | 备注 |
| --- | --- | --- |
| `'play'` | **`if(nativeTrackTransition) syncNativeMedia(true); else nativePlayAudio();`**（1333，分支体 1331–1334；1332 为建议 1 注释） | **三轮建议 1 前端双保险**：切歌间隙（`nativeTrackTransition === true`）只回传一次当前状态，**不调 `nativePlayAudio()`**（不清 transition 标志、不重跑 `playSong`、不重播已结束旧歌）；非切歌态才走统一恢复入口 `nativePlayAudio()`（内部清 `nativeExplicitPause=false`） |
| `'pause'` | `nativeExplicitPause = true; nativeTrackTransition = false; audio.pause();`（1345） | 外部暂停命令；**显式置位 `nativeExplicitPause = true`**，立即触发 `audio.onpause` → `syncNativeMedia(true)` 回流（上报 `explicitPause:true`） |
| `'toggle'` | `audio.paused \|\| audio.ended \|\| audio.error \|\| !audio.src` 为真则 `nativePlayAudio()`（1347），否则 `nativeExplicitPause = true; audio.pause()`（1338，区间 1336–1339） | 耳机按键/MediaSession `PLAY_PAUSE` toggle 路径；**三轮必修在判断条件中补入 `audio.error`**，暂停分支显式置位 |
| `'next'` | `step(1)`（1350） | 后台时 `SWITCH.go` 返回 false 走 `stepNow` 立即切，`playSong` 清 `nativeExplicitPause` 并置 `transitioning` |
| `'prev'` | `step(-1)`（1351） | 同上 |
| `'seekTo'` | `Number(arg)` 有限且 `>= 0` 时 `seekTo(t)`（1352） | 秒为单位 |
| `'seekBy'` | `Number(arg)` 有限时 `seekBy(dt)`（1353） | 快进/快退增量（原生传 ±10 秒） |
| `'duck'` | 首次保存 `nativeSavedVolume` 置 `nativeMediaDucked=true`，设 `audio.volume = Math.max(0.05, Math.min(1, nativeSavedVolume * 0.25))`（1354–1360） | 兼容保留接口；**当前定稿原生从不主动发 `'duck'`**，只发 `'unduck'` |
| `'unduck'` | `nativeMediaDucked` 为真时恢复 `audio.volume = nativeSavedVolume` 并置 `nativeMediaDucked=false`（1361–1366） | 原生在 `applyState` 非播转播（`MtMediaService.kt:472`）与 `userPlay`（`:518`）发出作兼容兜底（前端未 duck 时无操作） |
| `'sync'` | `syncNativeMedia(true)`（1367） | 原生 `attachWebView`、复查到 WebView 存活时、`onStartCommand` 有 WebView 分支（`MtMediaService.kt:392` 附近）拉取最新状态 |

- `sendToJs` 是 **`evaluateJavascript` 异步投递**：原生主线程连续发出 `'pause'`、`'play'` 与 `<audio>` 自己触发 `onplay`/`onpause` 回推之间**存在消息交错窗口**，旧焦点代码正是在这个交错窗口里把刚恢复的播放杀掉（详见第 4 章）。

#### 2.2.3 `disableWebMediaSessionForNative()` 做了什么、没做什么 `[S]`

`index.html:1262–1271`（页面加载初始化时执行一次）：
- 做了：把 `navigator.mediaSession.playbackState = 'none'`、`navigator.mediaSession.metadata = null`、遍历清空已注册的 `actionHandler`（1263–1268 行）。目的是让**浏览器自带的 Web 媒体通知卡片退场**，避免与原生 `MtMediaService` 的 MediaSession 通知形成“双媒体卡片”或按键双分发；`setSongUI` 中也只在 `!hasNativeMedia()` 时才设置 Web `navigator.mediaSession`（1383–1390 行）。
- **没做到**：它只操作 Blink 暴露给 JS 的 `navigator.mediaSession` 门面，**无法关闭 content 层 `MediaSessionImpl` 与 `AudioFocusDelegate` 对系统音频焦点的申请，也无法拦截 `SuspendType::kSystem` 的暂停**（源码证明见 3.2.3、3.2.4）。这是 Bug #1 选型时最关键的认知边界。

#### 2.2.4 统一恢复入口 `nativePlayAudio()`（`index.html:1307–1338`）与失败终态收停函数 `settleNativePlaybackFailure()`（`:1301–1306`）`[S]`

**A. 失败终态收停函数 `settleNativePlaybackFailure()`（`:1301–1306`，三轮审查必修新增）逐字原文**：
```js
// index.html:1299–1306（前两行注释 + 函数体 6 行）
// 播放失败/出错终态统一收停：先清切歌标志并置显式暂停再 audio.pause()，保证 onpause 同步回流即为 explicitPause=true，
// 让原生按显式暂停走 3s 降级释放前台服务/WakeLock/常驻通知；同时确保 <audio> 进入 paused 态，用户单击一次播放键即可重试。
function settleNativePlaybackFailure(){
  nativeTrackTransition = false;
  nativeExplicitPause = true;
  try { audio.pause(); } catch(e){}
  syncNativeMedia(true);
}
```
**设计要点（顺序刻意安排）**：
- **先置标志、再调 `pause()`、最后强制 `syncNativeMedia(true)`**：`audio.pause()` 在 DOM 规范中会**同步**触发 `pause` 事件（此处 `<audio>` 的 `onpause` 属性回调同步执行 `syncNativeMedia(true)`）。如果先 `audio.pause()` 后置 `nativeExplicitPause = true`，`onpause` 回流的那一包就会带着旧的 `explicitPause:false`，把原生误判成「外部焦点暂停」而进入 15 分钟保持前台！先置 `nativeExplicitPause = true` 后调 `pause()`，连 `onpause` 同步回流的那一包 payload 都已经是 `playing:false, explicitPause:true`（且 `nativeTrackTransition` 已先置 `false`，故 `transitioning:false`），最后的显式 `syncNativeMedia(true)` 再兜一次幂等确认。
- **为什么还必须 `audio.pause()`**：Chromium 媒体 `error` 后 `audio.paused` 可能仍为 `false`（WorkBuddy 无头 Edge 实测与本文 r4 E3a 真实 HTTP 404 探针 window capture 快照 `pausedBeforeAppHandler=false, errCode=4` 均证实）；不显式 `pause()`，用户第一次点 `#playBtn` 时若按钮判断只看 `audio.paused` 就会进暂停分支（需点两次才能重试）。`pause()` 保证 `<audio>` 落到 `paused` 态（在 `:1842` 按钮条件补入 `|| audio.error` 后更构成双保险）。**但必须清醒认识：`pause()` 不会卸载坏 `src` 也不会清除 `audio.error`**——残留坏源下重试时如何避免 `audio.play()` 直接撞 `NotSupportedError`，正是下面 `nativePlayAudio()` 在四轮审查中补上的关键环节。

**B. 统一恢复入口 `nativePlayAudio()`（`:1307–1338`，含 r4 清源重试分支与 r5 切歌动画守卫/失败提前清缓存配合）逐字原文**：

```js
function nativePlayAudio(){
  ensureNativeNotificationPermission();
  // 真实 MediaError 终态下 <audio> 仍保留坏 src：直接 audio.play() 会被 Chromium 立即以 NotSupportedError 拒绝且不重新加载（不发 loadstart）。
  // 必须先删该曲当前音质缓存（防 4 分钟 TTL 命中过期签名/坏源 URL），重走 playSong 完整 removeAttribute('src')+load() 并重新请求新地址。
  // 此分支同时覆盖 #playBtn.onclick（走 nativePlayAudio）与原生 'play'/'toggle' 媒体键入口；无 current 时保底收停降级。
  if(audio.error){
    if(SWITCH && SWITCH.running && SWITCH.running()) return; // 切歌动画期间不中止 SWITCH 去重试残留错误旧歌（与 #playBtn 守卫对齐，仅作用于 error 分支）
    if(current){
      try { songUrlCache.delete(urlKey(current.id, currentQuality())); } catch(e){}
      playSong(current);
    } else settleNativePlaybackFailure();
    return;
  }
  nativeExplicitPause = false;
  if(!audio.src){
    if(current) playSong(current); // playSong 会按 pendingResumePos 落回上次退出进度
    else settleNativePlaybackFailure();
    return;
  }
  // 主动恢复播放：清理切歌间隙标志与残留的闪避音量，避免点了播放仍无声或卡在 transition 态
  nativeTrackTransition = false;
  if(nativeMediaDucked){
    nativeMediaDucked = false;
    try { audio.volume = nativeSavedVolume; } catch(e){}
  }
  if(audio.paused || audio.ended || audio.error){
    const mySeq = playSeq;
    try { audio.play().catch(() => { if(mySeq !== playSeq) return; $('playBtn').classList.remove('loading'); settleNativePlaybackFailure(); }); } catch(e){ if(mySeq !== playSeq) return; settleNativePlaybackFailure(); }
  } else {
    syncNativeMedia(true);
  }
}
```

**逐行设计要点（`1307–1338` 共 32 行，相对 r4 净增 1 行——仅 `:1313` 切歌动画守卫为独立新增行）**：

   - **`:1308` 通知权限请求**：进入先调 `ensureNativeNotificationPermission()`（幂等，声明 `nativeNotifPermRequested` 在 `:1252`；冷启动不调、首次播放才请求，见 §4.7 建议 e）。
   - **残留 `audio.error` 清源重试块（`:1312–1319`，上方说明注释在 `:1309–1311`）**：
     - **五审切歌动画守卫（`:1313`，五审建议 1 最小改动）**：`if(SWITCH && SWITCH.running && SWITCH.running()) return;`——A 真实出错降级后 `settleNativePlaybackFailure()` 把 `nativeTrackTransition` 置回 `false`，但 `audio.error` 仍为 4；此时用户点下一首进入 `SWITCH.go` 1140ms 动画，动画期只 `audio.pause()`（`:1756`）尚未 `playSong(B)`，`current` 仍是 A 且 `nativeTrackTransition` 仍为 `false`。若无本守卫，耳机/通知栏桥 `play`（`:1344` 只查 `nativeTrackTransition`）或 `toggle`（`:1348` 因 `audio.error` 进入恢复分支）会进 `nativePlayAudio` 对 A 调 `playSong(A)`（`:1316`），触发 `playSong` 首行 `SWITCH.abort()`（`:1449`）只 `cleanup` 不调 `done()`（对比 `finish()` 在 `:1674` 调 `done()`，`done()` 在 `:1761–1765` 内调 `playSong(queue[qIndex])` 于 `:1764`），吞掉切歌动画并重播旧歌 A。本守卫与屏幕 `#playBtn` 的 `SWITCH.running()` 守卫（`:1838`）完全对齐。
     - **为什么守卫只放 `audio.error` 分支内、不放函数最前**：正常无 `audio.error` 的切歌动画期间，`nativeTrackTransition` 同样可能为 `false` 且 `audio.src` 仍存在，若把守卫加在函数最前会顺带改变正常态桥 `play`/`toggle` 在切歌动画期的既有行为，扩大改动面。按 Muse 拍板的最小改动方案只拦截「残留错误旧歌重试」，不影响正常切歌路径。
     - **非切歌动画时的清源重试（`:1314–1318`）**：有 `current` 时 `:1315` 先 `songUrlCache.delete(urlKey(current.id, currentQuality()))`（`try/catch` 保护，作为幂等双保险），`:1316` `playSong(current)` 重新取址并卸载坏源（内部 `audio.removeAttribute("src"); audio.load()` 在 `:1455–1456`，同时清掉残留 `MediaError`）；无 `current` 时 `:1317` `settleNativePlaybackFailure()` 保底收停；`:1318` `return` 阻断后续旧元素 `audio.play()`。
   - **无 `audio.error` 的常规恢复路径（`:1320–1331`）**：`:1320` 清 `nativeExplicitPause = false`；`:1321–1325` 处理无源 `!audio.src`（`:1322` 有 `current` 走 `playSong(current)`，`:1323` 无 `current` 走 `settleNativePlaybackFailure()`，随后 `:1324` `return`）；`:1326` 注释 → `:1327` 清 `nativeTrackTransition = false` → `:1328–1331` 若处于闪避状态（`nativeMediaDucked`）则清标记并恢复 `audio.volume = nativeSavedVolume`（不在这里刷图标或 sync）。
   - **`:1332–1337` 恢复起播与回流（注意：本函数末尾 else 分支不做暂停）**：`:1332` `if(audio.paused || audio.ended || audio.error)` 为真时执行起播——`:1333` 记 `const mySeq = playSeq`，`:1334` `try { audio.play().catch(...) } catch(e){...}`（`.catch` 与同步 `catch(e)` 内均先查 `mySeq !== playSeq` 忽略过期请求，并在终态调用 `settleNativePlaybackFailure()`，**该行共 2 处 `settle` 调用，此处不做 `songUrlCache` 删除**）；`:1335–1337` `else { syncNativeMedia(true); }` 表示若进来时媒体已在播，只同步一次原生状态而**不执行 `audio.pause()`**。真正执行暂停的调用方是 `playBtn.onclick` 的 `:1842` `else { nativeExplicitPause = true; nativeTrackTransition = false; audio.pause(); }` 与桥 `toggle` 暂停分支（`:1349` 等，详见 §2.4）。
   - **与坏 URL 缓存清理的新分工（订正旧表述）**：`:1315` 的删缓存是点击/桥重试时的**幂等兜底**；五审起失败发生当下就已提前清缓存——`playSong` 的 `play().catch`（`:1483`）用闭包常量 `key` 删除本次失败条目，`audio.onerror`（`:1982`）在 `step` 改写 `current` 或终态 `settle` 之前用 `current.id` 与当时 `currentQuality()` 删除失败曲条目。因此 r4 文档中「`playSong` 在 `onerror` 时并不会自动清 `songUrlCache`」的表述**自 r5 起已不再成立**。

### 2.3 前端 `<audio>` 状态回流全清单（所有 `syncNativeMedia` 触发点）`[S]`

下表覆盖当前定稿 `index.html` 中所有会把播放状态同步给原生 `MtMediaService` 的路径：

| 触发点 | 行号 | 调用方式 | 说明 |
| --- | --- | --- | --- |
| `setSongUI(song)` 末尾 | 1412 | `syncNativeMedia(true)` | 切歌/设歌信息时立即同步。若在 `playSong` 中调用（`1458`），此刻 `nativeTrackTransition` 已为 `true` 且刚执行过 `audio.pause()`（`1454`），原生收到 `playing:false, transitioning:true` 靠切歌间隙保护保持前台 |
| `setSongUI` 内 Web `navigator.mediaSession` 分支 | 1392–1406（`pause` handler 在 **1399**） | 仅非原生桥环境设置 metadata 与 actionHandler | `if(!hasNativeMedia() && 'mediaSession' in navigator)`：Android 原生桥可用时**不执行此分支**，故 `1399` 行的 `audio.pause()` 在原生桥正常工作时**不可达**（见 2.4） |
| `audio.onplay` | 1955 | `syncNativeMedia(true)`（行内依次执行：去 loading/加 playing class、`ensureNativeNotificationPermission()`、`nativeExplicitPause = false`、非原生桥设 Web `playbackState='playing'`、`syncMediaPos(...)`、`nativeTrackTransition = false`、强制 `syncNativeMedia(true)`） | **真正的起播信号**：`audio` 已非 paused 且无 error（若残留 error 则 `playing` 计算式因 `!audio.error` 仍不会谎报 true），清显式暂停标记与切歌标志，强制推送状态 |
| `audio.onpause` | 1956 | `syncMediaPos(...)` + `syncNativeMedia(true)`（行内依次：去 `.playing` class、非原生桥设 Web `playbackState='paused'`、`syncMediaPos(audio.currentTime \|\| 0, audio.duration \|\| 0)`、`syncNativeMedia(true)`、`stopLyricLoop()`） | **统一的暂停收口**：无论是用户点暂停、JS `audio.pause()`、失败收停函数里的 `pause()`、还是 C++ `Suspend(kSystem)` 系统焦点暂停，只要 `<audio>` 进入 paused 都会触发本事件并强制推送 `playing:false`。**它不改 `nativeExplicitPause`，也不清 `nativeTrackTransition`**：手动/按钮/失败收停前已设 `nativeExplicitPause=true` → 上报 `explicitPause:true`；C++ 外部焦点暂停时标记为 `false` → 上报 `explicitPause:false`。原生据此分流两条完全不同的处理路径！ |
| **`settleNativePlaybackFailure()`（三轮必修新增失败终态统一入口）** | **1305**（函数体 1301–1306） | 内部 `audio.pause()`（触发 `onpause` 回流）+ 显式 `syncNativeMedia(true)` | **7 行 8 处调用**（另定义 1 行 `:1301`）：`:1317`、`:1323`、`:1334`（该行 `.catch` 与同步 `catch(e)` 各 1 处）、`:1477`、`:1483`、`:1841`、`:1985` |
| `tryApplyPendingResume` / `loadedmetadata` / `canplay` / `playing` 恢复 | 1959–1975（`loadedmetadata` 回调含 `syncNativeMedia(true)`） | `syncNativeMedia(true)` | Android 冷启动恢复上次退出播放位置 `pendingResumePos`/`pendingResumeId`（`canplay`/`playing` 监听兜底 `tryApplyPendingResume`） |
| `audio.onended` | 1976 | 先 `nativeTrackTransition = true; syncNativeMedia(true)`；若 `queue.length > 0` 调 `step(1)`，否则（队列为空）清 `nativeTrackTransition=false` 再 `syncNativeMedia(true)` | 自然播完切歌间隙保活关键：循环/随机等模式下只要队列非空都会 `step(1)` 进入下一首 `playSong` 的 `transitioning:true` 保护。自然播完瞬间 `audio.ended` 为 `true`，因此 `explicitPause` 瞬间为 `true`，随后立即被下一首 `playSong` 的 `transitioning:true` 包覆盖 |
| `seekTo(t)` | 2011（约 2011–2027） | 先 `syncMediaPos(t, d)`，随后显式 `syncNativeMedia(true)` | **拖动进度条/跳转强制绕过 4s 节流**，立即更新锁屏/通知进度 |
| `audio.ontimeupdate` | 2079 起（约 2079–2107） | 跨整秒调 `syncMediaPos(ct, d)`（2003 起）→ 内部 `syncNativeMedia(false)` | 前台仅在 `sec = Math.floor(ct)` 变化（跨过整数秒）时调 `syncMediaPos`；后台 hidden 时同样只在跨秒时调 `syncMediaPos`、每 5s `savePos`，不动 DOM 并提前 return |

**两个极易被误解的点：**
1. `syncMediaPos(ct, d)`（**2006** 行起）本身**从不改变 `playing`、也从不调用 `pause()`**：它只在 `!hasNativeMedia()`（非原生桥环境）时调用 `navigator.mediaSession.setPositionState`，然后在 `hasNativeMedia()` 时调 `syncNativeMedia(false)`。
2. **4000ms 节流 + 跨整秒触发共同决定了首笔非强制同步包的时间窗**：
   - `audio.onplay` 在起播瞬间发出一笔强制 `syncNativeMedia(true)`，重置 `lastNativeMediaPush`（记为 `T0`，此时播放头为 `ct0`）。
   - 此后第 1、2、3 个整秒（`ct` 跨 1、2、3）调用 `syncNativeMedia(false)` 时距 `T0` 不足 4000ms，全部被节流丢弃。
   - 第 4 秒附近：`ontimeupdate` 触发于浏览器自身的 `timeupdate` 心跳（约每 250ms 一次），检测条件是 `Math.floor(ct)` 刚跨过整数 `4`（即触发时刻通常在 `ct = 4.00 ~ 4.25s` 之间）。
     - 若 `ct0` 很小（如起播即 onplay，`ct0 ≈ 0.02s`），跨过 `ct=4` 的那次心跳时墙钟距 `T0` 已 `>= 4000ms`，于是这笔非强制包就在 **`ct≈4.02–4.25s`** 发出。
     - 若 `ct0` 稍大（如缓冲久，`ct0 = 0.35s`），跨过 `ct=4` 时距 `T0` 只有 `~3.7s` 仍被节流，下一笔要等到 `ct` 跨过 `5`（`ct≈5.05s`）才发出。
   - 因此精确结论是：**起播后第一笔非强制节流包落在 `ct≈4.0–5.2s` 区间（网络/缓冲较快时集中在 `4.0–4.2s`，UI 时间行 `Math.floor` 显示为 `0:04`）**，而不是一个固定 4000ms 的系统闹钟。

### 2.4 前端所有暂停 `<audio>` 的代码路径（显式 + 隐式全景表）`[S]`

排查“谁暂停了歌、原生会不会释放前台与锁”时，必须把下表背下来或对着查。当前定稿 `index.html` 中源码里显式调用 `audio.pause()` 的位置共 **7 处**（含新增失败收停函数内 1 处、仅非原生桥绑定的 1 处；另加原生主动下发 pause 殊途同归路径）：

| 编号 | 位置 | 行号 | 触发条件与场景 | 暂停时 `explicitPause` 标记与原生后果 |
| --- | --- | --- | --- | --- |
| P1-a | `window.__mtNativeMedia` `case 'pause'`（原生 `sendToJs("pause")` 到达 JS） | **1346** | **原生主动发 `"pause"` 的 3 处执行语句（`MtMediaService.kt` 全局）**：① `stopEverything()`（`:568`——`sessionCallback.onStop`、通知 `DISMISS` 且非播、`KEYCODE_MEDIA_STOP`、无 WebView 防线或控制回调首行守卫触发停服时）；② `userPause()`（`:542`——MediaSession `onPause`、通知暂停按钮、`KEYCODE_MEDIA_PAUSE` 或播放中的 `PLAY_PAUSE`/`HEADSETHOOK`）；③ `fgRetryRunnable` 15s 重试耗尽收停（`:230`，详见 P6）。**原生没有任何焦点 LOSS/DELAYED 回调会发 `"pause"`**（焦点已退干净） | 代码显式先置 `nativeExplicitPause = true; nativeTrackTransition = false;` 再 `audio.pause()` → 回流 **`explicitPause:true`**。在 `stopEverything` 场景中服务正在销毁（`isStopped=true` 使迟到的 `!s.playing` 回流在 `applyState:442` 被前置短路忽略，不会复活通知）；在 `userPause`/重试收停场景中走 3s 显式降级 |
| P1-b | `window.__mtNativeMedia` `case 'toggle'` 暂停分支 | **1349**（`case 'toggle'` 区间 1347–1350） | 收到 `'toggle'` 且当前 `<audio>` 正在播且无 `audio.error`（当前 `sessionCallback` 的 `PLAY_PAUSE`/`HEADSETHOOK` 在原生侧已按 `state.playing` 分派 `userPause()`/`userPlay()`，前端 `'toggle'` 保留兼容） | 代码显式先置 `nativeExplicitPause = true` 再 `audio.pause()` → 回流 **`explicitPause:true`** → 3s 显式降级 |
| P2 | `playSong(song, ...)` 开头换歌停旧歌 | **1454** | 换歌开始时先 `pause()` 再 `removeAttribute('src'); load()`（1454–1455）。紧前面的 **1450** 行已置 `nativeExplicitPause = false`、**1451** 行已置 `nativeTrackTransition = true` | 上报 `playing:false, transitioning:true, explicitPause:false` → 原生 `applyState` 把 `!playing && transitioning` 合并为切歌会话态 → **保持前台与 WakeLock 并启动 25s 切歌超时**，不降级 |
| P3 | `SWITCH.go` 前台切歌动画起步停当前曲 | **1756** | 前台点上一首/下一首且满足动画条件，启动 1140ms 三格动画时执行（不改 `nativeExplicitPause`/`nativeTrackTransition`） | 动画 `done()`（1760–1764）结束时调 `playSong`（1763）。在 `1756` 到 `playSong` 之间的短窗口里，`audio.onpause`（1956）上报 `playing:false, transitioning:false, explicitPause:false` → 原生走「外部焦点暂停且 `isInForeground`」的**保持前台、释放 WakeLock** 分支（不 3s 降级）；随后 `playSong` 进入 `transitioning:true` 重新拿 WakeLock |
| P4 | 播放按钮 `$('playBtn').onclick` 暂停分支 | **1842**（函数体 **1836–1843**） | `1841` 行 `!audio.src` 不成立、`1842` 行 `if(audio.paused \|\| audio.ended \|\| audio.error)` 条件为 **false**（正在正常播且无 error）且未被 `1837`/`1838` 守卫拦截 | 代码逐字 `{ nativeExplicitPause = true; nativeTrackTransition = false; audio.pause(); }` → 回流 **`explicitPause:true`** → 3s 显式降级。**注意反向分支**：只要 `audio.paused \|\| audio.ended \|\| audio.error` 任一为真就调 `nativePlayAudio()`（重试），不再漏判 `audio.error`；若为残留坏源终态，`nativePlayAudio` 最前 `:1309–1319` 分支清源重走 `playSong` 拉新 URL（§4.12） |
| P5 | Web `navigator.mediaSession` 的 `pause` actionHandler | **1399** | **仅当 `!hasNativeMedia()` 时才绑定**；Android 原生桥可用时不绑定且已被 `disableWebMediaSessionForNative()` 清空 | 即使触发它也不设 `nativeExplicitPause`，对原生桥正常工作的 Android 端**不可达** |
| P6 | **原生 `fgRetryRunnable` 15s 重试耗尽主动收停**（原生直接 `sendToJs("pause", 0.0)`，殊途同归落到 P1-a） | 原生 `MtMediaService.kt:230`（收停分支 **224–234**，`fgRetryRunnable` 定义 **204–235**）→ JS **1346** | 降级后的恢复请求在 t=3/6/9/12/15s 重试后仍无法 `enterForeground()` | 原生先清计数、`inTrackTransition=false`、置 `state.copy(playing=false, explicitPause=true)`（228 行）、`releaseWakeLock()`（229 行），再 `sendToJs("pause")`（230 行）停掉 `<audio>`，随后刷 MediaSession/通知并 `scheduleDowngrade()`（233 行）。N4 实测验证：`startFgFailures=12`、向 WebView 发出 1 次收停 `pause`，收停后 `fg=false, wl=false` |
| **P7** | **`settleNativePlaybackFailure()` 播放失败终态统一收停（三轮审查必修新增，本轮保留）** | **1304**（函数体 **1301–1306**；`settle` 调用点共 **7 行 8 处**：**`:1317`、`:1323`、`:1334`（该行 `.catch` 与同步 `catch(e)` 各 1 处）、`:1477`、`:1483`、`:1841`、`:1985`**） | ① `nativePlayAudio` 内 `audio.error` 分支但无 `current` 的兜底（`:1317`）；② `nativePlayAudio` 无源且无 `current`（`:1323`）；③ `nativePlayAudio` 的 `audio.play().catch` 与同步 `catch`（`:1334`，带 `mySeq===playSeq` 校验，此时 `audio.error` 分支已在 `:1312–1319` 提前拦截带 error 的情况）；④ `playSong` 无 URL 且不再自动跳下一首的终态 `else`（`:1477`）；⑤ `playSong` 的 `audio.play().catch` 终态（`:1483`，带 `seq===playSeq` 校验及 `if(!audio.error && !audio.paused) return;` 非终态放行）；⑥ `audio.onerror` 终态 `else`（`:1985`，即队列为 1 首或 `failStreak` 达 `Math.min(queue.length,3)` 上限后） | **顺序：先 `nativeTrackTransition=false; nativeExplicitPause=true`，再 `audio.pause()`，最后 `syncNativeMedia(true)`** → 回流必为 `playing:false, transitioning:false, explicitPause:true`（`playing` 本身也有 `!audio.error` 兜底）→ **原生无论此前在前台播放还是在 15min 外部焦点保持态，都切到 3s 显式降级，释放 FGS、WakeLock 与 ongoing 常驻通知**；`<audio>` 落到 `paused=true` → 用户点播放键时：**若无 URL 源则走 `playSong(current)` 重新取址，若残留真实 `audio.error` 则由 `nativePlayAudio` 的 `if(audio.error)` 分支先删 `songUrlCache` 再走 `playSong(current)` 卸载坏源、重新取新 URL 起播**（r4 E1/E2/E3b/E5 实测一次点击恢复成功） |

**自动切下一首的「重试中间态」不在 P7 直接收停之列（刻意保留）**：
- 在 `playSong` 无 URL（`:1476`）与 `audio.onerror`（`:1984`）里，若 `queue.length > 1 && failStreak < Math.min(queue.length, 3)`，代码执行的是 `toast('...自动下一首'); step(1, {animate:false})`——它会立即调下一首的 `playSong`，使 `nativeTrackTransition=true` 并进入 25s 切歌间隙保护，**不应在中间跳歌瞬间释放前台打断连续重试**。只有 `failStreak` 达到上限或队列无法继续跳时才落入 `else` 终态调 `settleNativePlaybackFailure()`。注意测试 E1、E3a、E3b 为确保单次直达终态（不触发自动跳下一首）均将测试队列设为单首（`queue.length=1`）。

**隐式 C++ 内部暂停（不走 JS `audio.pause()`，最容易被漏查！）`[S]`**
- Chromium `AudioFocusDelegateAndroid::OnSuspend()`（C++）→ `MediaSessionImpl::Suspend(SuspendType::kSystem)` → `OnSuspendInternal` 直接操作底层播放器暂停。
- 它**不调用 JS 的 `audio.pause()` 方法**，因此在页面里 hook `audio.pause = ...` 打印调用栈是**抓不到它**的；但 Blink 播放器状态变化后**仍会向 DOM 派发 `'pause'` 事件**，所以页面注册的 `audio.onpause`（**1957** 行）照样执行、`audio.paused` 变为 `true`。
- **它对原生状态机的关键影响**：这条路径不经过 P1–P5/P7，所以 `nativeExplicitPause` **保持 `false`**（且 `audio.error` 为 `null`，无媒体错误）！`audio.onpause`（1956）上报 `playing:false, explicitPause:false`（`transitioning` 也为 `false`），原生 `applyState` 据此识别为**外部音频焦点暂停**：保持前台服务身份最多 15 分钟、释放 WakeLock，而不是 3 秒降级。
- **⚠️ 关键反例区分（三轮审查必修根因）：媒体 `error` 事件不是 `pause` 事件！** `<audio>` 播放中途遇到解码/网络错误时，Chromium 派发的是 `'error'` 事件而不是 `'pause'` 事件，`audio.paused` **可以不变成 `true`**。在三轮修复前，如果 `error` 发生时没调 `pause()` 也没设 `nativeExplicitPause=true`，就会留下「`audio.paused=false`（`playing:true`）且原生一直前台持锁」或「`explicitPause=false` 走 15min 保持」两类漏洞；现在由 `!audio.error` 和 P7 同时封死（详见 2.6.3 与 4.11）。
- **排查铁律**：必须同时记录「`audio.pause()` 方法被调用的调用栈」与「DOM `pause` / `error` 事件的发生时间、`currentTime` 与 `audio.error`」对照：
  - 有 `pause()` 调用栈、栈顶是 `__mtNativeMedia` → 来自 Kotlin `sendToJs("pause")`；栈顶是 `settleNativePlaybackFailure` → 来自播放失败终态收停（P7）。
  - 有 `pause()` 调用栈、栈顶是 `playSong`（**1454**）/ `SWITCH.go`（**1756**）/ `playBtn.onclick`（**1842**）→ 来自前端自己的换歌或按钮逻辑。
  - **没有任何 JS `pause()` 调用栈、却出现 DOM `pause` 事件** → 极大概率是 C++ `Suspend(kSystem)` 系统焦点丢失暂停（定稿 T3 实测：`t=2532ms` 出现外部 `pause`（`ct=1.396`，前置 `ChromiumOnSuspend` 2531ms），无对应 JS `pause()` 调用栈，`fg` 全程保持 `true`；`t=6510ms` 外部释放焦点后 `t=6511ms` 自动 `play()` 续播成功，终态 `ct=7.906s`）。
  - **出现 DOM `error` 事件且 `audio.error !== null`** → 媒体资源/解码/网络流错误（不是外部焦点暂停），应核对是否进入了 P7 终态收停。

### 2.5 切歌动画锁 `SWITCH`、播放按钮守卫与前后台切换 `[S]`

#### 2.5.1 `SWITCH` 三格动画机制与全局 `step` 入口（`SWITCH` 定义 1754 行；时长常量 1756 行；`go` 1943–1969；`onHide` 1972–1974；`window.step` CW 包装器 5034–5047）

> 本节与 §2.5.2–§2.5.3 行号已更新为当前 **5,070 行**（`0.3.0` + CW + 审查结论 B 返修）基线行号；原函数源码逐字未改，相对 r5 基线（3,571 行）统一平移 **`+201` 行**（明确标「r5」者为历史基线原行号）。

- 时长常量 `T`（1756 行）：`{ shrink:280, nbr0:150, nbr:180, slide0:330, slide:340, grow0:650, grow:480, bg0:330, bg:640, total:1140 }`（总时长 **1140ms**）。

> **2026-12-29 切歌闪黑修复（APK 0.3.5 实机反馈；现行 `public/index.html` 共 5,438 行，下列行号为修复后实测）**
>
> 现象：小米 12S 切歌过渡帧背景大面积近黑（亮度均值 36.2 vs 正常 63.9–67.5），歌名/歌手 meta 滞后封面 1–2 帧。根因（基于代码与实测亮度的推断 `[U]`）：`#bg2` 带 `background-color:#141014` + `filter:blur(64px)` 首次提升合成层（`wcOn`）时 64px 模糊层尚未栅格化完，过渡帧露出深色底；且 SWITCH 实际用 `grow0:650/grow:480` 而非 `bg0:330/bg:640`，背景淡入拖到总时长 1140ms 末尾与落位抢帧；`.swapin` 从 `opacity:0` 起步导致标题/歌手落位帧半透明滞后。
>
> 修复点（均在本文件，其他行未动）：
> 1. `@keyframes swapin`（`:88`）改为 `from{opacity:1;transform:translateY(6px)}to{opacity:1;transform:none}`，切歌落位时标题/歌手与封面同帧全亮。
> 2. Android 性能规则（`:493`）新增 `html.android #bg2{background-color:transparent}`，淡入层不铺深色底，未栅格化时透出旧背景 `#bg`。
> 3. `setBg`（`:1313–1399`）新增模块级 `bgReveal` 定时器状态（`:1311`）；入口取消旧动画后 `clearTimeout(bgReveal)` 归零（`:1321`）。Android 分支（`:1335–1373`）：先以 `opacity:0.02` 提升 `#bg2` 合成层并挂两帧（双 rAF，`:1371`）预热栅格化，再 WAAPI 从 `0.02→1` 淡入；`onfinish`（`:1354–1369`）先把新图铺到 `#bg`、`#bg2` 置 `0.999` 并 `cancel()` 动画，延后 200ms 再把 `#bg2` 归零并 `wcOff`（`bgReveal`，`:1363–1368`），保证背后 `#bg` 的 64px 模糊层已栅格化完，避免暗色空帧。
> 4. `SWITCH` tick（`:1946–1950`）在 `t >= T.bg0`（330ms）起 `setBg(ts.cover,{dur:T.bg})`，落位前（330+640=970ms）完成背景交叉淡入；`finish()` 兜底（`:1887`）同步改为 `{dur:T.bg}`，不再用 `grow0/T.grow`。
> 5. `enterBackgroundRelease`（`:2983`）追加 `clearTimeout(bgReveal); bgReveal = 0;`，后台释放不遗留定时器。
>
> 同款修复未触及 `MtMediaService.kt`/音频焦点/MediaSession/前台服务/歌单缓存。验证：`syntax.cjs` Android 3 个 script block 通过；headless Edge（Android UA 390×844，Windows 仓 `server/index.js` 提供 API + 静态代理 Android 页面）切歌探针：淡入起点约 403ms、`opacity>=0.999` 约 983ms、`stage off` 约 1210ms 与 `name` 更新同帧（`no=1.000`）、`#bg2` computed background-color `rgba(0, 0, 0, 0)`、亮度序列 35.4→117.3 单调平滑无暗谷；`cdp7.cjs` 专项状态回归 21/21 PASS（正常切歌、动画中 onHide 立即落位、背靠背连切、后台释放/恢复、同 URL no-op、0 运行时异常）。**真机 GPU 栅格时序与亮度均值 36.2 是否消除未验证 `[U]`，需小米 12S 复测**。
- `stepNow(delta)`（**1737–1742**）与 `step(delta, opts)`（**1744–1749**，二者定义仍是原顶层 `function` 声明，`window.step` 与全局 `step` 为同一绑定，可被后挂载脚本增量包装）：
  - 原 `step` 默认 `o.animate !== false` 且 `SWITCH.go(delta, o)` 返回 `true` 时，`step` **直接结束返回**（不等动画播完，真正换歌在动画 `done()` 回调里）。
  - 否则走 `stepNow(delta)` 立即切歌（无动画路径：队列不足、`opts.animate===false`、已在后台、`prefers-reduced-motion` 开启等），内部更新 `qIndex = pickNextIndex(delta, qIndex)`（心动模式 `delta>0` 且接近队尾时调 `refillHeart()`，1740 行）后调 `playSong(queue[qIndex])`（1741 行）。
  - **CW 可视期间对 `step` 的增量接管（WorkBuddy CW 审查必修 1）**：CW 末尾独立 `<script>` 的 `cwInstallGlobalHooks()`（**5031–5058**，启动于 **5061** 行）把 `window.step` 包装为 `cwWrappedStep`（**5034–5047**）：当 `cwVisuallyOn()`（即 `body.cw-on` 且无 `cw-suspend`）为 true 时，队列非空则保留 `opts.haptic` 的 `haptic(6)` 后直接 **`stepNow(delta)`**（5037–5041），**不再进入 `SWITCH.go` 的 1140ms 隐藏动画锁**；当 `cwVisuallyOn()` 为 false（普通模式、搜索挂起 `cw-suspend`、切后台等）时 `return origStep.apply(this, arguments)`（5043 行），**100% 调用原 `step` 原函数**。由于 `audio.onended`（2178）、`audio.onerror`（2185）、`window.__mtNativeMedia` 的 `next`/`prev`、Web `MediaSession` actionHandler、`#nextBtn`/`#prevBtn.onclick`、键盘 `ArrowLeft`/`ArrowRight` 等原代码全部以裸标识符 `step(...)` 调用，包装 `window.step` 后这些入口在 CW 可视期**全部自动走 `stepNow` 立即切歌**，由 CW 自己的封面转场接管视觉（见 §2.5.4）。
- `SWITCH.go(delta, opts)`（**1943–1969**）：
  - 返回 `false` 走 `stepNow` 的条件（1944–1950）：`!queue.length`、`delta !== 1 && delta !== -1`、`len < 2`、`targetIdx === curIdx`、后台 `document.visibilityState === 'hidden'`、`prefers-reduced-motion: reduce` 命中。
  - 若已在动画中（`if(anim) return true;`，**1946** 行）：**不叠加并发新动画**（返回 `true` 表示动画接管/吞掉本次 `step`）。
  - 动画正常推进时先在 **1957 行** `audio.pause()` 暂停当前歌，再调用 `start({ ..., done(){ ... } })`（1960–1967），动画完成回调 **`done()`（1962–1965）** 里更新 `qIndex = targetIdx` 再调用 **`playSong(queue[qIndex])`（1965 行）**——`playSong` 内部 **1655 行**会再做一次幂等的 `audio.pause()` 清旧源（此时 **1651/1652** 已设好 `nativeExplicitPause=false, nativeTrackTransition=true`）。`1957` 到 `playSong` 之间窗口的原生行为见 2.4 P3 详解（保持前台、不 3s 降级）。**注意**：普通模式下这段先 `audio.pause()` 再等 1140ms 才 `done()` 起播的窗口，正是 CW 审查必修 1/必修 2 要求消除的「隐藏锁 + 播放键被吞」来源；CW 下通过上述 `window.step` 包装（绕开 `go`）与 `cwEnterMode` 入口 `SWITCH.onHide()`（收掉普通模式已在飞的 `anim`）两条路径解决。
- 前后台切换保护与立即落位公开口 `SWITCH.onHide`（**1972–1974**）：`if(anim) finish();`——`finish()`（**1865** 行起）同步清理 `anim`、移除 `#switchStage`、恢复封面可见性与模糊、取消 rAF，并**同步调用 `info.done()`**（即上面的 `1962–1965`：`qIndex = targetIdx` + `playSong(queue[qIndex])`）立即切到目标歌开始播放。除切后台外，**CW 的 `cwEnterMode()` 也复用这一公开口立即收掉在飞 `SWITCH`**（见 §2.5.4）。
- 其他清理钩子：`SWITCH.abort()` 在 `playSong` 入口（**1650** 行，`if(SWITCH) SWITCH.abort();`）调用；`SWITCH` 返回导出在 **2009** 行 `{ go, abort, schedulePreload, onHide, running, release: releasePreload }`；`SWITCH.release()` 在 `enterBackgroundRelease`（**2976** 行）释放预加载资源；`SWITCH.schedulePreload()` 在 `playSong` 内（**1661** 行）与回前台（**3013** 行）调度封面预加载。

#### 2.5.2 播放按钮点击与拖拽手势守卫（`playBtn.onclick` 2037–2044；拖拽段 2105–2155）

`$('playBtn').onclick`（**2037–2044**）**当前基线逐字原文**（与 r5 `:1836–1843` 逐字一致，仅行号 +201）：

```js
$('playBtn').onclick = () => {
  if(performance.now() < playClickBlockUntil){ playClickBlockUntil = 0; return; }
  if(SWITCH && SWITCH.running && SWITCH.running()) return; // 切歌动画进行中不操作旧歌
  haptic(6);
  pulsePlay();
  if(!audio.src){ if(current) playSong(current); else settleNativePlaybackFailure(); return; }
  if(audio.paused || audio.ended || audio.error) nativePlayAudio(); else { nativeExplicitPause = true; nativeTrackTransition = false; audio.pause(); }
};
```
- **CW 底部播放键与上述守卫的关系（WorkBuddy CW 审查必修 1/2 复验点）**：CW 底部播放键 `cwTogglePlay()`（**4294** 行起）**不改写也不绕过 `$('playBtn').onclick`**，而是调用 `$('playBtn').click()` 完整复用上述 `2037–2044` 入口（从而完整保留 `:2043` 的 `nativeExplicitPause = true; nativeTrackTransition = false` 显式暂停语义、`nativePlayAudio` 重试与 `!audio.src` 重新 `playSong` 语义；`cwTogglePlay` 另调 `cwClick()` 播咔哒声并调 `cwSyncPlayState()`）。返修后 CW 可视期内不再存在 1140ms `SWITCH` 隐藏锁（外部 `step` 走 `stepNow`、切入 CW 前在飞 `SWITCH` 已被 `onHide` 落位清完），故 `:2039` 的 `SWITCH.running()` 守卫**恒不触发**：① 切歌 URL 慢加载窗口（`playSong` 已发起请求但 `audio.src` 尚未就绪）按 CW 播放键，`:2042` `!audio.src` 分支正常进入 `playSong(current)`，`:2041` `pulsePlay()` 正常执行（`.pulse` 类加上，460ms 后由 `pulsePlay._t` 于 `:2035` 移除）；② 新曲播起来后按 CW 播放键正常暂停（Android `nativeExplicitPause===true`）、再按恢复正常播放，`nativeTrackTransition` 在 `onplay`（`:2157`）归 `false`（G15 两端实测通过 `[E]`）。
- **一次点击重试闭环（r4 清源 + r5 提前清缓存与动画守卫）**：当播放失败经过 `settleNativePlaybackFailure()` 后，`audio.paused=true`，分两种情况：① `playSong` 无 URL 终态（`audio.src` 已被 `removeAttribute` 清掉，`:2042` 命中 `!audio.src`）→ 直接 `playSong(current)` 重新请求 URL；② `audio.onerror` 或解码失败终态（`audio.src` 坏源字符串仍在元素上，`audio.error` 非空）→ 点击后 `:2043` 因含 `|| audio.error` 进入 `nativePlayAudio()`，被 `:1513–1520` 的 `if(audio.error)` 清源分支捕获：先删 `songUrlCache` 坏缓存（`:1516`，幂等双保险）再走 `playSong(current)`（`:1517`）请求新 URL 起播，而不是对残留坏 `src` 直接 `audio.play()`。守卫规则：若点击发生在普通切歌动画期间，会被 `:2039` 与 `:1514` 的 `SWITCH.running()` 守卫拦截；失败当下（`:1684` 的 `.catch` 与 `:2183` 的 `onerror`）坏 URL 缓存已被提前删除（E3b 实测点击前 `cacheUrlBeforeClick` 已为 `null`），点击时重走 `playSong` 必然重新请求 `/api/song/url` 拿最新有效签名 URL。
- 拖拽手势设置点击屏蔽的时间点（右滑加喜欢 / 左滑切播放模式手势段 **2105–2155**）：横向位移 `Math.abs(dx) > 6` 时设 `playClickBlockUntil = performance.now() + 500`（**2125** 行）；`cancelPlayDrag` 回调（2149–2155）在 **2152** 行按 `keepClickBlock` 设置 500ms 屏蔽或清零；`playBtn.onclick` 命中后清零（2038 行），最多吞掉一次紧随拖拽的点击。CW 模式下普通 `#app` 被 `body.cw-on:not(.cw-suspend) #app` 设为不可见不响应指针（`:517–518`），该拖拽手势不会与 CW 转轮手势叠加触发。
- **右滑加喜欢成功后的缓存联动（必修 1 相关）**：`pointerup` 处理中（2137–2143），`action === 1 && current` 时请求 `/api/add` 成功（`res?.code===200`）后于 **2142 行**调用 `invalidatePlaylists()`（另两处触发为「添加到歌单」加任意歌单成功 `:2750` 行与扫码登录成功 `code===803` 的 `:3716` 行，见 5.5；r5 原行号分别为 `:2549`、`:3515`）。

#### 2.5.3 后台释放与回前台恢复（`enterBackgroundRelease` 2961–2998；`exitBackgroundRelease` 2999–3024；`visibilitychange` 3025–3038；CW `app-hidden` 规则 514–516）

- `enterBackgroundRelease`（**2961–2998**，r5 原 2760 起 +201）：进入后台时给根节点 `document.documentElement` 加 `.app-hidden`（**2965** 行）去高斯模糊、释放 `.wc` 合成层（**2997** 行移除全部 `.wc`）、`SWITCH.release()`（2976）、移除列表 `<img>` 的 `src` 暂存 `releasedListImgs`（2980–2983），并执行 **`mem.clear()`（2985，内存 `Map` 整体清空，含 `pl:` 和歌词 `ly:` 键）与 `searchCache.clear()`（2986）**；注意它**不清 `localStorage`、也不清 `plLastFetchAt` 时间戳 Map**（若 30s 内 `mem` 被 `mem.clear()` 清掉而 `plLastFetchAt` 尚在，回前台点歌单时 `memGet` 为 null 会回退读本地缓存）。函数首行铁律注释（2962）明确：**绝不 `pause`/`clear` `audio.src`、绝不释放 `window.MTMedia` 原生桥**。用户主动 `invalidatePlaylists()`（喜欢列表加歌）走的是完整清理 `pl:*`/`plLastFetchAt`/`plInflight` + 递增代次的正规路径，不受 `mem.clear()` 边缘影响。
- 切后台 `visibilitychange`（**3025–3038** 内 hidden 分支 3026–3032）：执行 `SWITCH.onHide()`（**3027**，动画在飞则立即落位目标歌）、`stopLyricLoop()`、`coverDragCancel()`、`cancelPlayDrag(false)`，并在 `IS_ANDROID` 下 `savePlaybackStateNow(); enterBackgroundRelease();`（**3031** 行），**不会暂停正在播放的音频**。此外 CW 末尾脚本在 **4989–4995** 另挂了一个独立的 `visibilitychange` 监听器：hidden 分支执行 `cwCleanupAnim()`、`cwStopLoop()`、挂起 CW 的 WebAudio `cwAudioCtx`（只停 CW 咔哒声音频上下文，不动 `<audio>` 音乐播放）；回前台且 `cw-on` 时（4996–5002）重新同步视图并 `cwStartLoop()`。
- `exitBackgroundRelease`（**2999–3024**）：移除 `.app-hidden`（**3002**），回前台时按 `current.cover` 重建背景（3004–3006，`setBg` dur 500）、恢复 `releasedListImgs` 列表图（3008–3011），在 **3013–3014** 调 `SWITCH.schedulePreload()` 并 `setTimeout(prefetchNextUrl, 1200)` 延迟预取下一首 URL；3019–3023 重建普通歌词景深并调 `startLyricLoop()`（**注意**：CW 可视期间这一句 `startLyricLoop()` 会被 `lyricLoopActive` 包装器拦截而不启动普通逐字循环，见 §2.5.4）。
- `visibilitychange` 回前台分支（**3034–3037**）：在 `IS_ANDROID` 下执行 `exitBackgroundRelease()`（3034），横屏模式下按需补拉当前歌曲歌词（3035），随后调 `startLyricLoop()`（3036，CW 下同样被 `lyricLoopActive` 包装器拦下）。
- **CW 层的后台释放规则（WorkBuddy CW 审查建议 1，已实施）**：原 `.app-hidden` 规则（**506–509**）只隐藏 `#app`/`#veil`/`#bg` 与 `.glass` 毛玻璃，不覆盖 CW 层；返修在紧挨其后的 CW CSS 块（**513–516**）补齐 `html.android.app-hidden` 专属规则：
  - `:514` `html.android.app-hidden #cwRoot{visibility:hidden!important}`（与 `#app` 同步隐藏整个 CW 根节点，不销毁 DOM、不中断音乐）；
  - `:515` `html.android.app-hidden #cwScreen,html.android.app-hidden #cwWheel,html.android.app-hidden #cwCenter{-webkit-backdrop-filter:none!important;backdrop-filter:none!important}`（后台卸掉 CW 三处毛玻璃 backdrop-filter）；
  - `:516` `html.android.app-hidden .cwAnimTile{will-change:auto!important}`（撤掉封面转场临时图块的合成层提升，配合 `:4991` 切后台 `cwCleanupAnim()` 清理转场节点）。
  因全部通过 `.app-hidden` 类由 CSS 自动响应，`enterBackgroundRelease()` 加类即生效、`exitBackgroundRelease()` 移除类（3002）即自动恢复 `#cwRoot` 可见与毛玻璃模糊，**无需改动 `enterBackgroundRelease`/`exitBackgroundRelease` 原 JS 一行代码**。Playwright 实测（G16，Android UA）：调 `enterBackgroundRelease()` 后 `#cwRoot` computed `visibility='hidden'`、三处 `backdropFilter='none'` 且 `audio.paused===false`；调 `exitBackgroundRelease()` 后 `app-hidden` 移除、`#cwRoot` 恢复 `visible`、毛玻璃恢复含 `blur`、音乐继续播且 `lyricRaf===0` `[E]`。iOS 端 `documentElement` 不带 `.android` 类，这些 `html.android.app-hidden` 规则在 ipa 上自然不匹配，无副作用。

#### 2.5.4 Click Wheel 模式与 `SWITCH` 锁、`step`、`lyricLoopActive` 的增量协同（2026-12-27 新增）`[S][E]`

为遵守「不改普通模式现有界面和功能、切回普通模式必须和现在一模一样」，CW 对原全局函数的干预**全部集中在 CW 自己的独立 `<script>` 块尾部 `cwInstallGlobalHooks()`（5031–5058，启动调用在 5061）**，原函数源码一行未改，且所有包装器统一用 **`cwVisuallyOn()`**（`body.cw-on && !body.cw-suspend`）作为放行开关：

1. **切入 CW 时收掉在飞的普通 `SWITCH`（WorkBuddy 必修 2）**：`cwEnterMode()`（**4765–4790**）在**所有分支之前**（**4768–4770**）执行：
   - 若 `SWITCH && SWITCH.running && SWITCH.running()` 为 true，调用 **`SWITCH.onHide()`**（异常兜底 `try { SWITCH.abort(); } catch(e2){}`）。
   - 选 `onHide()` 而非直接 `abort()` 的理由与效果：`SWITCH.onHide()`（1972–1974）→ `finish()`（1865 起）→ 同步清 `anim=null`、移除 `#switchStage`、恢复封面 `visibility` 与 `blur-off`、取消动画 rAF，并**同步执行 `done()`（1962–1965）**：`qIndex = targetIdx` 后立即 `playSong(queue[qIndex])`。`playSong`（1649 起）第一行（1650）幂等 `SWITCH.abort()` 保险清理，随后在 `:1651–1652` 置 `nativeExplicitPause=false; nativeTrackTransition=true`、`:1655` `audio.pause()` 清旧源并**立刻发起目标歌起播流程**（不等 1140ms 计时器）。
   - 两种候选方案的取舍（扎啤给出的两个允许方案之一）：选「**同步落位到用户已点的目标歌**」而非「`abort()` 退回旧歌 A」。理由：用户在普通模式已明确点了下一首/上一首，`onHide` 尊重该切歌意图，同时把 `SWITCH` 原本 `audio.pause()`（`:1957`）后空等 1.14s 的暂停窗口**立即结束**（同步栈内即调 `playSong`），用户听感与「点下一首立即切」一致。关键是：`current` 与 `qIndex` 在 **CW 首帧绘制之前**就已同步落位为目标歌，随后 `:4786` `cwNavigate({ kind:'main' }, 'fresh')` 后 `:4787` 立即调用 **`cwSyncNpAll()`（4389 行起）** 预同步 `cwSeenSongKey`、封面、元信息与进度，因此进入 CW 后**不会再触发一次多余的封面转场，也不会在约 1.14s 后发生「甲歌静默变乙歌」**，此窗口内 CW 播放键 `SWITCH.running()` 为 `false` 不再无响应。`cwEnterMode` 已处于 `cw-on` 的分支（`:4771–4777`）同样受首行保护。
2. **`window.step` 包装器（5034–5047）统一接管 CW 期所有切歌入口**：
   - 触发链：任意原入口 `audio.onended()`（2178）/ 外部 `step(±1)` / `#nextBtn` / 原生桥 `__mtNativeMedia('next')` → 裸标识符 `step(...)` → 命中 `window.step` 的 `cwWrappedStep` → `cwVisuallyOn()` true → `stepNow(delta)`（1737–1742，`qIndex = pickNextIndex(delta, qIndex)` → `playSong(queue[qIndex])`）→ **同一调用栈同步完成换曲**，`SWITCH.running()` 保持 `false`、不创建 `#switchStage`。
   - 与普通 `step` 非动画分支的等价性：`stepNow` 就是原 `step` 在 `opts.animate===false` / 后台 / `reduce` 分支里调用的同一个函数，`pickNextIndex`（含随机/单曲循环/心动模式 `refillHeart()`）逻辑完全不变，不引入第二套选歌算法。差异只在视觉层：普通 `stepNow` 在播放页由普通 DOM 刷新呈现，而 CW 下视觉由 `cwSlowSync` 接管。
   - CW 视觉接管链：`cwFrame`（**4733** 起，rAF 驱动，`!cwVisuallyOn() || visibilityState==='hidden'` 直接退出）按 `>=110ms` 节流（**4743–4745**）调用 `cwSlowSync`（**4678** 起）：检测 `cwSongKey()`（`id|name|cover` 拼接）变化后，在 CW 播放页调用 `cwPlayCoverTransition`（**4411** 起，新封面从切歌方向滑入放大、旧封面反方向滑出缩小淡掉，Web Animations `duration:560`ms、`:585`ms 定时清理 `.cwAnimTile` 临时节点，歌名歌手晚一拍上浮淡入与进度归零同步处理，背景仍按封面分治像素更新），并清空旧歌歌词缓存标记触发新歌 `ensureLyric`；在非播放页（主菜单/列表）执行 `:4701–4705` 同步封面 `cwSetMainCover`（**4322–4327**，有封面时恢复 `visibility`、无封面时移除 `src` 并置 `visibility:hidden` 配合 `:792` `alt=""` 彻底不显示 alt 占位文字）、歌名元信息、进度并 `toast(current.name)`。此外 **`cwSyncMainNowPlayingSub()`（**4329** 起）在 `cwSlowSync` 每轮末尾（**:4707**）被调用**：在 CW 主菜单时同步「正在播放」行（`data-idx="3"`）的副标题为 `current.name`（带缓存去抖，不重建列表、不动选中与滚动位置），解决外部切歌后该行副标题不刷新的问题（WorkBuddy 建议 3，G16 实测外部 `step(1)` 后 300ms 内副标题等于新歌名 `[E]`）。CW 自己的左右按钮切歌 `cwStepTrack`（`cw-script` 内直接调 `stepNow`）与外部 `step` 切歌最终殊途同归到同一套 560ms CW 封面转场，时长均「半秒出头」而非 1140ms+560ms 叠加。
   - **搜索挂起回退（`:not(.cw-suspend)` 的作用）**：CW 下打开搜索页时 `cwSyncSearchSuspend`（**4814** 起）给 `body` 加 `cw-suspend` 并隐藏 `#cwRoot`（搜索不进 Click Wheel 形态）。此时 `cwVisuallyOn()` 为 false，`window.step` 包装器原样转调 `origStep`（普通 1140ms `SWITCH`）；配套 CSS **`:512`** 写成 `body.cw-on:not(.cw-suspend) #switchStage{display:none!important}` 而非 `body.cw-on #switchStage`，正是保证搜索挂起期间普通 `SWITCH` 建出的 `#switchStage` **不会被 CW CSS 误隐藏**（G15 专项断言 `running===true` 且 `#switchStage` computed `display !== 'none'` 通过 `[E]`）。关闭搜索移除 `cw-suspend` 后 CW 恢复显示并重新接管 `step`。
   - 切回普通模式 `cwExitMode()`（**4791** 起）：移除 `body` 的 `cw-on`、`cw-suspend`（`:4801`），同步进度条与歌词显示并恢复普通歌词循环（不重建普通 DOM、不改 `currentPage`）。此后 `cwVisuallyOn()` 恒 false，`step` 恢复走 `SWITCH.go`（G16 末尾实测切回普通后 `step(1)` 立即 `SWITCH.running()===true` 且 `current` 未提前变），普通模式基线对照快照与 r5 基线逐项 JSON 一致。
3. **`window.lyricLoopActive` 包装器（5049–5057）消除 CW 双 rAF 歌词循环（WorkBuddy 建议 2）**：
   - 背景问题：CW 歌词页通过 `ensureLyric`（2391）→ `loadLyric`（2655）/`renderLyric`（2640）渲染歌词，而原 `renderLyric` 末尾（**2653**）无条件调 `startLyricLoop()`。此外 `showPage('home')`（`:971`）、`audio.onplay`（`:2157`）、`exitBackgroundRelease`（`:3023`）、`visibilitychange` 回前台（`:3036`）也都会调 `startLyricLoop()`。当普通 `#lyricView` 的 `style.display` 曾被置为 `'block'`（`renderLyric` 内部会置 block）且 `#page-home` 带 `.on` 时，原 `lyricLoopActive()`（2369–2373）条件全部成立，导致 CW 播放期间普通逐字 rAF 循环（`lyricRaf` 非零）与 CW 自己的逐字循环并发跑双 rAF。
   - 修法原理：`startLyricLoop()`（2385–2389）第 2 行是 `if(!lyricLoopActive()) return;`，`lyricLoop`（2374–2376）每帧开头也是 `lyricRaf = 0; if(!lyricLoopActive()) return;`——两者都走 `lyricLoopActive` 绑定。`cwInstallGlobalHooks` 把 `window.lyricLoopActive` 包装为：`if(cwVisuallyOn()) return false; return origLyricLoopActive.apply(this, arguments);`（`:5051–5054`）。因此在 CW 可视期：① 任何来源（`renderLyric`/`playSong`→`showPage('home')`/`onplay`/`exitBackgroundRelease`/手动调用）调 `startLyricLoop()` 都在 `:2387` 被拦下，不会新建 `lyricRaf`；② 若切入 CW 瞬间原循环已在跑，`lyricLoop` 下一帧也会因 `lyricLoopActive()` 返回 false 自停退出（配合 `cwEnterMode` 的 `:4782` `stopLyricLoop()`）；③ 再加 `cwFrame` 内 **`:4737`** 的双保险 `if(typeof lyricRaf !== 'undefined' && lyricRaf) stopLyricLoop();`。CW 自己的逐字歌词点亮走 `cwFrame` 里的 `cwLyricTick(now)`（**`:4749`**，仅在 `cwNpMode==='lyric'` 时执行），与 `lyricRaf` 完全独立、不受影响。切回普通或进搜索挂起后 `cwVisuallyOn()` 为 false，原函数立即恢复，普通模式歌词循环不被卡死（G16 实测 `lyricRaf===0` 与切回普通后原判定恢复通过 `[E]`）。

### 2.6 换歌、音源 URL 缓存、预取与失败跳歌 `[S]`

> **本节行号口径说明**：§2.6.3 已更新为当前 5,070 行基线行号；§2.6.1、§2.6.2 内部时序图与代码块行号保留 r5 原值作逐行对照，**现行行号 = r5 行号统一 `+201`**（对应区间：`songUrlCache` 段 r5 `:1417–1433` → 现行 `:1618–1634`，`prefetchNextUrl` 现行 `:1626–1634`；`playSong` r5 `:1448–1486` → 现行 `:1649–1687`；原生桥 `__mtNativeMedia` r5 `:1339–1371` → 现行 `:1540–1572`；`nativePlayAudio` 清源分支 r5 `:1312–1319` → 现行 `:1513–1520`）。

#### 2.6.1 音源 URL 缓存与下一首预取（`index.html:1417–1433`）

- 缓存结构：`const songUrlCache = new Map()`（**1417** 行），key = `urlKey(id, level) = id + '|' + level`（约 **1419** 行，`currentQuality()` 决定音质档位）。
- 写入与淘汰 `cacheSongUrl(id, level, res)`（**1420–1424**）：
  - 仅当 `res?.url` 非空才写入 `{t: Date.now(), res}`（**空 URL 不入缓存**——因此无版权或 URL 失败不会污染缓存，重试时会重新发 `/api/song/url`）。
  - 容量上限 **16 条**，超过时 FIFO 删除最旧条目（命中读取不刷新插入位置）。
- 有效期：读取时判断 `hit && Date.now() - hit.t < 4 * 60 * 1000`（**4 分钟 TTL**，`playSong` 内约 **1464** 行），过期视为 miss 重新拉取。
- `prefetchNextUrl()`（**1425–1433**）：
  - 前置跳过：队列为空、`playMode === 'shuffle'`、无 `current`、下一首与当前 `id` 相同、或 `songUrlCache.has(key)`。
  - 请求 `/api/song/url`（timeout 8000ms）成功后 `cacheSongUrl`。
  - 触发时机：`playSong` 成功设置 `audio.src` 后 **延迟 1500ms**（**1484–1485** 行 `prefetchTimer = setTimeout(prefetchNextUrl, 1500)`）；回前台 `exitBackgroundRelease` 里另有 1200ms 预取（约 2813 行）。

#### 2.6.2 `playSong` 完整执行时序（`index.html:1448–1486`，r5 五审定稿含失败即删闭包 key 缓存）

```text
playSong(song, list, index)   // index.html:1448–1486（r5 当前定稿 39 行）
 ├─ 1449  if(SWITCH) SWITCH.abort()            // 旧切歌动画立即取消清理（只 cleanup 不调 done）
 ├─ 1450  nativeExplicitPause = false          // 用户发起新播放，解除显式暂停标记
 ├─ 1451  nativeTrackTransition = true         // 进入切歌/换地址过渡态
 ├─ 1452  const seq = ++playSeq                // 新请求序号，作废旧请求回调
 ├─ 1453  if(list){ queue = list; qIndex = index; }
 ├─ 1454  audio.pause()                        // 停旧歌（pause 事件回流因 transition=true 保持原生前台）
 ├─ 1455  audio.removeAttribute("src")
 ├─ 1456  audio.load()                         // 卸载旧源（清掉旧 src 与残留 MediaError）
 ├─ 1457  重置 pendingResume 跨曲续播残留位置
 ├─ 1458  setSongUI(song)                      // 末尾 :1376 current = song（同步改当前曲）、:1413 syncNativeMedia(true)
 ├─ 1459  showPage("home")
 ├─ 1460  if(SWITCH) SWITCH.schedulePreload()
 ├─ 1461  scheduleSaveQueue()
 ├─ 1462  const level = currentQuality(), key = urlKey(song.id, level)   // 闭包绑定本次 id + level
 ├─ 1463–1464  查 songUrlCache.get(key)，4min TTL（4*60*1000）内有效则复用 res，否则 res=null
 ├─ 1465–1471  若 !res：:1467 加 loading → :1468 await api("/api/song/url?id="+song.id+"&level="+level)（默认超时）
 │             → :1469 先判 if(seq !== playSeq) return（旧请求晚到直接丢弃，不写缓存）
 │             → :1470 cacheSongUrl(song.id, level, res) 写入缓存
 ├─ 1472  if(seq !== playSeq) return           // 二次竞态守卫
 ├─ 1473  $('playBtn').classList.remove("loading")
 ├─ 1474  if(!res?.url){                       // 无 URL 分支
 │    ├─ 1475  failStreak++
 │    ├─ 1476  可重试（queue.length>1 && failStreak<min(len,3)）：toast + step(1, {animate:false}) 自动下一首（中间态保持前台）
 │    └─ 1477  终态 else：failStreak=0; settleNativePlaybackFailure(); toast("这首歌暂时播不了，稍后再试")
 │         （终态后 src 已在 :1455 移除，下次点播放键走 :1841/:1321 的 !audio.src 分支直接 playSong 一次重试）
 ├─ 1480  failStreak = 0
 ├─ 1481  setQualityBadge(res.br, res.type)
 ├─ 1482  audio.src = res.url.replace(/^http:/,"https:")   // 写真实新地址（清掉旧错误状态）
 ├─ 1483  audio.play().catch(()=>{             // 失败处理（r5 建议 2 在此删坏缓存）
 │         if(seq !== playSeq) return;         // 旧 play 被新切歌顶掉（AbortError）直接忽略
 │         $('playBtn').classList.remove("loading");
 │         if(!audio.error && !audio.paused) return;   // 非终态失败忽略
 │         try { songUrlCache.delete(key); } catch(e){} // ★ 五审新增：删闭包 key（精确对本次 song.id + level，不受 current/音质后改影响）
 │         settleNativePlaybackFailure();       // 显式暂停降级（3s 后原生释放 FGS/WakeLock/ongoing 通知）
 │         toast("播放失败，点一下播放键"); })
 ├─ 1484  clearTimeout(prefetchTimer)
 └─ 1485  prefetchTimer = setTimeout(prefetchNextUrl, 1500)  // 1.5s 后预取下一首音源 URL（:1431 超时 8000ms）

失败后恢复入口（r5 定稿）：
  · 屏幕播放键 #playBtn.onclick（:1836–1843）：:1838 SWITCH.running() 动画中忽略；:1841 !audio.src 走 playSong(current)；
    :1842 audio.paused || audio.ended || audio.error 走 nativePlayAudio()。clickCountFromDom 实测为 1（一次点击即重试）。
  · 原生桥（:1339–1371）：case 'play'（:1342–1345，:1344 若 nativeTrackTransition 则只 sync 否则 nativePlayAudio）；
    case 'toggle'（:1347–1350，:1348 audio.paused || audio.ended || audio.error 则 nativePlayAudio，否则 pause）。
  · 残留 audio.error 时进 nativePlayAudio 的 :1312–1319：先过 :1313 切歌动画守卫（SWITCH.running() 为真直接 return），
    再 :1315 兜底删 songUrlCache + :1316 playSong(current) 重取新 URL 起播；无 current 走 :1317 settle 收停。
```

> **切歌间隙时序要点**：`1454` 行 `audio.pause()` 触发的 `onpause` 同步包，`playing` 为 `false`，但 `transitioning` 因 `1451` 行已置 `nativeTrackTransition = true`（且 `audio.onpause` 不改它）而为 **`true`**。原生 `applyState` 收到后走 `s.transitioning` 分支合并成会话播放态保持前台与 WakeLock（见 2.7.4），因此**慢网取 URL 超过 3 秒也不会掉出前台服务**。注意 `s.transitioning` 分支优先于 `!s.playing` 分支（`applyState` 先判 `s.transitioning` 后判显式/外部暂停），所以切歌态不会误触 3s 降级。

#### 2.6.3 自然播完 `audio.onended` 与出错 `audio.onerror`（三轮审查必修重点订正）`[S]`

> 本节前两段 `audio.onended` / `audio.onerror` 已更新为当前 **5,070 行**基线行号（相对 r5 行号 +201）；下方「旧文档错误论断勘误与两轮实证演进」属 r3–r5 历史考据存档，内部 `:1291`、`:1301–1306`、`:1312–1319`、`:1332`、`:1483`、`:1842`、`:1985` 等行号保留 r5 原值，现行对应位置分别为 `:1492`、`:1502–1507`、`:1513–1520`、`:1533`、`:1684`、`:2043`、`:2186`（统一 `+201`）。

- **`audio.onended`（`:2178`，r5 原 `:1977`）**：原函数体一字未改：`audio.onended = () => { $('playBtn').classList.remove('playing'); stopLyricLoop(); nativeTrackTransition = true; syncNativeMedia(true); if(queue.length) step(1); else { nativeTrackTransition = false; syncNativeMedia(true); } };`——先 `stopLyricLoop()` 并置 `nativeTrackTransition = true; syncNativeMedia(true)`（此刻 `audio.ended=true`，`explicitPause` 公式含 `|| audio.ended` 故为 `true`，但 `transitioning=true` 在 `applyState` 中优先走切歌分支），若 `queue.length` 非空则调全局 `step(1)` 连播下一首，否则（队列为空）清 `nativeTrackTransition=false` 再 `syncNativeMedia(true)` 让服务走 3s 显式降级。自然播完换歌间隙不会在正常连播过程中提前触发 `stopForeground`。
  - **普通模式下**：`step(1)` 走原 `SWITCH.go(1)`（1140ms 三格滑轨动画，`:1957` 先 `audio.pause()`，`done` 后 `playSong`）。
  - **CW 可视模式下（WorkBuddy 必修 1）**：`step(1)` 命中 `window.step` 包装器（`:5036–5041`），**立即同步走 `stepNow(1)` → `playSong`**，**不再进入 1140ms 隐藏 `SWITCH` 锁**，因此自然播完后立即 `current`/`qIndex` 已切到下一首、`SWITCH.running()===false`、无 `#switchStage`，CW 播放键立即可按（不被 `:2039` 守卫吞）。`nativeTrackTransition` 在 `:2178` 已先置 `true` 并由 `playSong` `:1652` 继续置 `true`，直到新源 `audio.onplay`（`:2157`）才清回 `false` 并 `syncNativeMedia(true)`，原生前台服务全程按切歌过渡态保持、不会因取新 URL 间隙掉出前台。视觉端由 `cwSlowSync` 在下一节流周期（≤110ms 后）捕获 `cwSongKey` 变化，触发一次 560ms CW 封面滑入/滑出转场（`cwPlayCoverTransition`），不再叠加 1140ms 隐藏等待 + 二次 560ms 动画。Playwright 模拟真实 `audio` 自然播完（G12 将 `a.currentTime` 推至 `duration - 0.25` 等原生 `ended`）与直接调 `audio.onended()`（G15）两端均验证通过 `[E]`；真机通知栏/锁屏连播链路未装机标 `[U]`。
- **`audio.onerror`（`:2179–2187`，r5 原 `:1978–1986`，三轮收停 + 五审失败前清缓存）实际逐行行为**：
  - `:2180` 去掉播放键 `loading` 样式；`:2181` `if(!audio.src) return;`：无源 `error` 直接忽略（例如 `playSong` 开头 `removeAttribute('src'); load()` 触发的空源 error 不会误伤新切歌）；
  - **提前清坏 URL 缓存（`:2182–2183`）**：`:2183` 执行 `try { if(current) songUrlCache.delete(urlKey(current.id, currentQuality())); } catch(e){}`——**刻意放在 `:2184` `failStreak++`、`:2185` 自动下一首 `step(1)` 与 `:2186` 终态 `settle` 之前**！因为 `step(1)` → `playSong` → `setSongUI` 会在 `:1577` **同步改写 `current`**，若等切歌后再删会误删新歌 B 的缓存而留下失败曲 A 的坏 URL；放在最前面（且过了 `:2181` 空源守卫后）保证删的是**失败歌曲 A 当前 `currentQuality()` 档位的精确条目**；
  - `:2184–2185` `failStreak++` 后若满足 `queue.length > 1 && failStreak < Math.min(queue.length, 3)`，走自动下一首 `step(1, { animate:false })`（重试中间态，`nativeTrackTransition` 由 `playSong` 置 true，保持前台不触发降级；CW 下 `animate:false` 本就走 `stepNow`，包装器同样走 `stepNow`，行为一致）；
  - **`:2186` 终态 `else`**：执行 `failStreak = 0; settleNativePlaybackFailure(); toast('播放出错，稍后再试')`，让原生走 3s 显式降级（此时失败曲坏 URL 缓存已在 `:2183` 删除，用户随后一次点击即可重取最新签名 URL 重试）。
- **🔴 旧文档错误论断勘误与两轮实证演进（三轮纠正「paused 不变」误区，四轮纠正「一次点击重试」根因缺口）**：
  - **旧文档原话（错误）**：曾写「若 `error` 时 `<audio>` 进入 `paused`，回流会走保持前台分支」（隐含假设：播放出错时 `<audio>` 一定会进入 `paused` 态，或者浏览器 pause 会正常回流）。
  - **Chromium 真实行为（WorkBuddy 无头 Edge 实测 + 本文 r4 E3a 真实 HTTP 404 探针双重证实）**：**播放中途发生媒体 `error` 后，`audio.paused` 仍可能保持 `false`！** 在 r4 **E3a 真实坏源探针**中（无任何 getter/`dispatchEvent` 替身，切到真实 HTTP 404 媒体 URL），页面在业务 `audio.onerror` 之前注册的 window **capture 阶段**监听器抓到第一现场快照 **`pausedBeforeAppHandler: false, errCode: 4`**（`MediaError.MEDIA_ERR_SRC_NOT_SUPPORTED`），与 WorkBuddy 本机无头 Edge 用坏源独立实测的 `paused=false, error.code=4` 完全吻合。（注：r3 的 E3 是在正常播放元素上用实例 getter 注入模拟 `error.code=2` 并手动 `dispatchEvent` 的**状态组合仿真**，其 `pausedBeforeAppHandler:false` 部分源于构造方式本身；r4 起根因证据统一改引真实坏源探针 E3a 与 WorkBuddy 实测。）
  - **三轮「三重封堵」解决了原生降级，但未完全解决真实坏源重试**：① `syncNativeMedia` 的 `playing` 加 `!audio.error`（`:1291`）——只要 `audio.error !== null`，无论 `paused` 是什么，上报 `playing` 必为 `false`；② `onerror` 终态调 `settleNativePlaybackFailure()`（`:1301–1306`）——先置 `nativeExplicitPause=true` 与 `transition=false` 再 `audio.pause()`，让原生明确走 **3s 显式降级**（E3a 实测降级后 `fg=false, wl=false, notifOngoing=false`）；③ `nativePlayAudio` 与 `playBtn.onclick` 判断条件补入 `|| audio.error`（`:1332`、`:1842`）。**然而三轮只做到让 `<audio>` 进入 `paused`，没有清掉残留的坏 `src` 与 `MediaError`**，导致 `nativePlayAudio` 底部（当时的 `:1322` 附近）对带错元素直接 `audio.play()`——r4 E3a 探针与 WorkBuddy 实测均证明这会立即被 `NotSupportedError` reject 且不发任何新请求！
  - **当前定稿「四重封堵 + 五审两道边界收口」**：① `syncNativeMedia` 的 `playing` 加 `!audio.error`（`:1291`），只要 `audio.error !== null` 上报 `playing` 必为 `false`；② `onerror` 终态（`:1985`）与 `play().catch`（`:1483`）等调 `settleNativePlaybackFailure()`（`:1301–1306`）置 `nativeExplicitPause=true`、`nativeTrackTransition=false` 并 `audio.pause()`，让原生 3s 显式降级释放 FGS/WakeLock/ongoing 通知；③ `nativePlayAudio` 与 `playBtn.onclick` 判断条件含 `|| audio.error`（`:1332`、`:1842`）；④ **清源重载**（`nativePlayAudio` 的 `:1312–1319`）对残留 `audio.error` 先删缓存（`:1315`）再走 `playSong(current)`（`:1316`）卸载重取新 URL，一次点击即恢复（`:1309–1311` 注释说明）。五审再加两道边界收口：**⑤ 失败发生即清坏缓存**（`:1483` 删闭包 `key`、`:1982` 在改 `current` 前删失败曲条目，替代只靠点击时删缓存的旧机制）；**⑥ 切歌动画期不碰残留错误**（`:1313` `SWITCH.running()` 守卫防桥 `play`/`toggle` 中止动画重播旧歌）。（E1–E9 仿真与真实 404 验证见 §4.12、§4.13 `[E]`；真机 CDN 403/过期签名/解码失败表现标 `[U]` 待装机确认）
- **`play().catch` 的区分（`playSong` 内 `:1483` 与 `nativePlayAudio` 内 `:1334`）**：并非所有 `play()` reject 都是媒体故障（例如新切歌把旧 `play()` 顶掉产生 `AbortError`）。因此 `.catch` 先校验序号未变（`playSong` 用 `if(seq !== playSeq) return;`），再检查 `if(!audio.error && !audio.paused) return;`——只有确属终态失败才往下走。在 `playSong` 的 `:1483` 中，终态分支会先 `try { songUrlCache.delete(key); } catch(e){}`（`key` 为 `:1462` 闭包常量 `urlKey(song.id, level)`，精确对应本次请求的歌曲与音质，即使用户随后改了 `mt-quality` 或 `current` 变动也只删本条）再调 `settleNativePlaybackFailure()` 并 `toast('播放失败，点一下播放键')`；`nativePlayAudio` 的 `:1334`（`.catch` 与同步 `catch(e)` 共 2 处）与 `:1323`、`:1477`、`:1841`（按钮 `!audio.src` 且无 `current`）、`:1317`、`:1985` 合计 7 行 8 处汇入 `settle` 终态降级。

---

### 2.7 原生 `MtMediaService` 定稿架构与状态机（修复后）`[S]`

文件：`src-tauri/android-media/MtMediaService.kt`（**2026-12-28 A4 后 926 行 / 41,198 B**，见 §2.7.6；原 **897 行 / 39,070 B** 为三轮审查返修后定稿，`applyState` 新增 3 处重激活与 `userPlay` 1 行重激活较 891 行版净增 6 行）。**行号口径**：下方 §2.7.2–§2.7.5 的行号为 897 行版历史锚点；A4 在 `:181`（`lastMetadataStamp`）后插入 7 行去重字段，故 `:182` 起整体 **+7**，`refreshMediaSession`/`refreshNotification` 内部另增行——当前关键锚点：② 分支前台守卫 `:480`、`refreshMediaSession` `:696` 起（`needPb` `:705`）、`refreshNotification` `:812` 起（内容戳短路 `:819`）。

#### 2.7.1 架构原则：原生不发声、不碰系统音频焦点

KDoc（**33–45** 行）写明了定稿架构（本轮已同步更新显式/外部暂停分流与防僵尸说明）：
- 音频由前端 `<audio>` 播放；**系统音频焦点由 WebView 内建 `AudioFocusDelegate` 独占管理**。
- 原生侧**完全不调用** `AudioManager.requestAudioFocus` / `abandonAudioFocus` / `AudioFocusRequest`（定稿代码中非注释的这几个标识符出现次数为 **0**；WorkBuddy 已确认原生音频焦点退干净，不要推翻重做），只通过 `window.__mtNativeMedia` 下发控制命令，通过 `syncFromJs` 接收 `<audio>` 真实状态回流。
- 附带的无害兼容残留（以后读到别误判为还在控焦点或 duck）：
  - 第 **605** 行区段注释标题 `// ===== 前台服务 / 唤醒锁 / 音频焦点 =====` 仍带“音频焦点”字样（纯历史分区注释，下方只有 `enterForeground`/`acquireWakeLock`/`releaseWakeLock` 代码，无焦点 API）。
  - **472** 行（`applyState` 真起播 `if (!prevPlaying)`）与 **518** 行（`userPlay`）会发 `sendToJs("unduck", 0.0)`：前端 `nativeMediaDucked` 为 `false` 时 `unduck` 分支（`index.html:1362–1367`）直接不执行任何动作；原生从不主动发 `'duck'`。
  - **450** 行注释含“保持前台服务与唤醒锁”字样，**199–203** 行 `fgRetryRunnable` 上方注释与 **467** 行 Kotlin 注释仍含「无保护裸播/兜底无保护裸播」旧版注释字样——**代码注释不影响运行逻辑，为避免再改动代码 mtime 使测试结果失效，Kotlin 源码自 r3 定稿 `04:56:12.888`（对应 r3 整体基线 `04:56:26.711`）后未再改，r4 前端定稿自 `2026-12-24 05:40:25.876` 后亦一字未再改，手册统一以 §4.10/§7.2.5 及 §4.12 校准后的语义解释为准**（15s 重试窗口内 WakeLock 兜底 + 全败后收停，而非零窗口绝对保证）。

#### 2.7.2 核心常量与状态字段

常量（`companion object`，`MtMediaService.kt:84–99`）：

| 常量 | 值与行号 | 用途 |
| --- | --- | --- |
| `CHANNEL_ID` | `"mt_music_playback"`（85） | 通知渠道 ID（`IMPORTANCE_LOW`、`VISIBILITY_PUBLIC`、`setShowBadge(false)`，714–724 行） |
| `NOTIF_ID` | `19801`（86） | 常驻/暂停保留媒体通知 ID |
| `EXTRA_STATE` | `"mt_state_json"`（87） | `ACTION_STATE`（`.mtmedia.STATE`）intent 携带 JSON 的 extra key |
| `PAUSE_DOWNGRADE_MS` | `3000L`（88） | **用户显式暂停/失败终态收停**后保留前台服务（释放 WakeLock）的防抖窗口（3 秒） |
| `TRACK_TRANSITION_MAX_MS` | `25000L`（89） | 切歌间隙最长前台保护时间（25 秒硬兜底，超时自动放弃切歌态转显式暂停降级，防无限前台常驻） |
| `FOCUS_PAUSE_HOLD_MAX_MS` | `15 * 60 * 1000L`（15 分钟）（**90**，本轮新增） | **外部焦点暂停**（`explicitPause=false`）保持前台身份的上限：超过 15 分钟仍未恢复播放才由 `focusHoldTimeoutRunnable` 置 `explicitPause=true` 并 `performDowngrade()` |
| `FG_RETRY_INTERVAL_MS` | `3000L`（3 秒）（**91**，本轮新增） | 降级后恢复 `startForeground` 被拒时的重试间隔 |
| `FG_RETRY_MAX` | `5`（**92**，本轮新增） | 最大重试次数上限（配合 `t=0` 首次尝试，共 **t=0/3/6/9/12/15s 共 6 次 `enterForeground` 尝试、15s 窗口**） |
| `ART_MAX_DIM` | `600`（93） | 通知/封面加载的最大边长像素 |
| `instance` / `webViewRef` | `@Volatile private var`（95–96） | 静态服务单实例引用与当前绑定的 `WebView` 弱可达强引用（由 attach/detach 管理） |

`MediaState` 数据类（`MtMediaService.kt:49–82`）：字段含 `title`/`artist`/`album`/`cover`/`durationMs`/`positionMs`/`playing`/`rate`/`transitioning`（58）与 **`explicitPause: Boolean = false`（59）**；`fromJson`（62–80）用 `JSONObject` 安全解析各字段（`durationMs` 限制在 `0..86_400_000`，`positionMs` 夹在 `0..durationMs`，`rate` 夹在 `0.25..4.0` 否则 1.0，`explicitPause` 由 `o.optBoolean("explicitPause", false)` 在 **78 行**读取——**旧前端若没传 `explicitPause` 默认 false**）。

实例可变状态字段（**170–174** 行）：`state: MediaState`（170）、`isInForeground: Boolean = false`（**171**，真实反映服务当前是否处于前台服务状态，只在 `enterForeground` 成功或 `performDowngrade`/`stopEverything`/`onDestroy` 中改变，**绝不提前乐观置 true**）、`isStopped: Boolean = false`（172）、`inTrackTransition: Boolean = false`（173）、`fgRetryCount: Int = 0`（**174**，重试计数，配合 5 个 `Runnable` 字段 `downgradeRunnable`、`focusHoldTimeoutRunnable`、`fgRetryRunnable`、`transitionTimeoutRunnable`、`pendingWebViewRecheck` 均显式声明 `: Runnable` 类型避免 Kotlin 自引用递归类型推断报错）。

#### 2.7.3 WebView 生命周期绑定与「僵尸服务」三层防线（必修 3 + 建议 d）`[S]`

**背景问题 1（WorkBuddy 首轮审查）**：用户划掉最近任务或 Activity 销毁后，如果服务还停在 `playing=true` 前台态而 WebView 已没了，通知按钮按了没人接。
**背景问题 2（WorkBuddy 二轮审查「必须修 3」）**：旧 `onStartCommand` 的 `PLAY_PAUSE`/`NEXT`/`PREV`/`STATE` 分支**不检查 `webViewRef == null`**，`userPlay` 又**先置 `playing=true` 再 `sendToJs`**，而 `sendToJs` 遇到无 WebView 在 156 行**直接丢弃**——于是**进程被杀后点残留通知的播放/下一首**，会拉起一个「有前台通知、持 WakeLock、内部 `state.playing=true`、却无 WebView 无 `<audio>` 永远不出声」的**空壳僵尸前台服务**。

当前定稿的防护由以下 **5 道机制**组成：

1. **`attachWebView(webView)`（101–104 行）**：在 `MainActivity.onWebViewCreate`（`MainActivity.kt:61`）调用，保存静态 `webViewRef = webView` 并立即 `sendToJs("sync", 0.0)` 主动拉取一次前端状态。
2. **`detachWebView(webView, changingConfigurations)`（106–118 行）与建议 d（滑掉最近任务的物理一致性）**：在 `MainActivity.onDestroy`（`MainActivity.kt:65–72`，69 行 `MtMediaService.detachWebView(wv, isChangingConfigurations)`）调用：
   - 先仅当 `webViewRef === webView` 时清空静态 `webViewRef`（防旧 Activity 晚到的 `onDestroy` 把新 attach 的 WebView 引用清掉）。
   - 若 `changingConfigurations == true`（横竖屏旋转等配置变更导致的 Activity 重建）：**直接 `return` 不动服务与播放会话**，等新 Activity 重建 WebView 后重新 `attachWebView`（N9 实测旋转窗口内服务持续前台持锁播放不误杀）。
   - 否则（真正销毁 Activity，如**用户滑掉最近任务** `isChangingConfigurations=false` 或主动退出销毁）：`handler.post { ... }` 投递到主线程，执行前再次判断 `webViewRef == null` 才调用 `svc.stopEverything()`（若极短时间内已重建 attach 新 WebView 则不杀）。`onStartCommand`/`applyState` 里另有 `pendingWebViewRecheck`（248–252 行）机制负责「延迟 1.5s 复查 `webViewRef`：仍空则 `stopEverything()`，已接入则 `sendToJs("sync")`」（251 行）。
   - **建议 d 的统一语义说明（为什么 `MainActivity.onDestroy` 停服与 `onTaskRemoved` 不矛盾，且不改成「滑任务继续播放」）**：本 App 真正的发声体是 **WebView 内的 HTML `<audio>`**，不是原生 `MediaPlayer`！`MainActivity` 模板中的 `webViewRef` 是 Activity 持有的 WebView 引用，`MainActivity.onDestroy`（`MainActivity.kt:65–72`）本身**不写 `wv.destroy()`**（WebView 的实际销毁由 Tauri 基类与 Android Activity/WebView 生命周期负责），注释明确写明「非配置变化销毁（含滑掉最近任务连带销毁 Activity、WebView 随之一并销毁）才通知媒体服务停止并释放资源」（67 行）。当系统销毁 Activity 时，WebView 随之销毁/回收、`<audio>` 被物理销毁——**`<audio>` 都没了，留下原生服务继续「播放」在物理上就是不可能发声的裸奔空壳**。因此「Activity/WebView 销毁即停服」是唯一物理自洽的语义；`AndroidManifest` 中 `stopWithTask="false"` 加上 `onTaskRemoved` 的保留分支，**只覆盖「系统移除了任务记录但 Activity/WebView 尚未销毁」或 `onTaskRemoved` 先于 `Activity.onDestroy` 到达的短暂窗口**，不改变 `onDestroy` 后必须停服的底线（`onTaskRemoved` 内注释 399–403 行已把这两阶段语义写明）。N9 实测：`detachWebView(false)` 后 400ms 服务彻底销毁（`live=false, fg=false, wakeLock=false, notifPosted=false`），滑残留卡片不会再留下僵尸服务。
3. **`onCreate`（308–325 行）的克制初始化**：`instance = this; isStopped = false`（310–311），取 `notificationManager` 并 `ensureNotificationChannel()`（312–313），创建 `MediaSession(this, "MTMusicSession")`、`setCallback(sessionCallback, handler)`、`setSessionActivity(contentPendingIntent())` 并在 **318 行 `mediaSession.setActive(true)`**。最后在第 **322** 行无条件调用一次 `enterForeground()` 占位、323–324 行 `refreshMediaSession()` / `refreshNotification()`——**只为满足「`startForegroundService` 拉起后 5 秒内必须 `startForeground`」的系统硬约束**。`onCreate` 里**不 `acquireWakeLock()`**。
4. **`onStartCommand`（329–397 行）无 WebView 总防线（必修 3 核心）**：
   - 330–331 行取 `act = intent?.action`；若 `isStopped` 则先重置为 `false`。
   - **第 339–352 行总防线 `if (webViewRef == null)`**：
     - **唯一例外（344–347 行，宽限 1.5s 复查）**：仅当 `STATE` 且 JSON 里 `playing==true` 时，置 `isStopped=false` 后 `postDelayed(pendingWebViewRecheck, 1500L)` 并 `return START_NOT_STICKY`（351 行）；1.5s 后 `pendingWebViewRecheck`（**249–253** 行）执行：`if (webViewRef == null) stopEverything() else sendToJs("sync", 0.0)`。
     - **其余所有 action（含 `PLAY_PAUSE`、`NEXT`、`PREV`、`STOP`、`DISMISS`）一律 `stopEverything()` 并返回 `START_NOT_STICKY`**（348–350 行区间；N5、N6 实测立即清理，无 WebView 通知动作不会拉起僵尸服务）。
   - **有 WebView 的正常分支（353–395 行）**：先 `removeCallbacks(pendingWebViewRecheck)`；若 `!isInForeground && act != STOP && act != DISMISS` 则幂等 `enterForeground()`；然后 `when (act)` 分发（STATE/START 约 361–368、PLAY_PAUSE 约 369–371、NEXT/PREV 约 372–373、STOP 约 374–377、DISMISS 约 378–384、null 约 385–393，末尾统一 `return START_NOT_STICKY` 于 **396** 行）。
5. **`user*` 与 MediaSession 控制方法的「首行守卫」（防运行中 WebView 变成 null 的二次兜底）**：
   - `userPlay`（505–509 行守卫块）、`userPause`（**531** 行守卫，函数定义 **530**）、`userNext`（定义 **545**）、`userPrev`（定义 **551**）、`sessionCallback.onSeekTo`（**261** 行守卫，`sessionCallback` 定义于 **255** 行）——**全部在函数体第一行检查 `if (webViewRef == null) { stopEverything(); return }`**。即使 `webViewRef` 在 `onStartCommand` 检查之后变空，也不可能执行到「置 `playing=true` + 获取 WakeLock」。

另外：
- **`onTaskRemoved`（399 行起）**：滑掉最近任务时无 WebView 立即 `stopEverything()`；有 WebView 且 `state.playing` 则保前台持锁；若紧接着 `Activity.onDestroy` 执行 `detachWebView(wv, false)`，服务照样会被 `stopEverything()` 停掉。
- **`onDestroy`（417 行起）**：清空所有主线程回调、释放 WakeLock、`mediaSession.setActive(false)` 与 `release()`（约 **420–421** 行）、`stopForeground(STOP_FOREGROUND_REMOVE)`、撤销通知、清空静态引用。**注意区分 `stopEverything()`（557 行起）**：它只调 `setActive(false)`（**570** 行）而**不 `release()` `mediaSession`**——因此同一服务实例被系统/AMS 在销毁前重新唤醒复用时，`mediaSession` 对象仍在但 `isActive=false`，这是本轮建议 2 在恢复分支补 `setActive(true)` 的直接原因。

#### 2.7.4 `syncFromJs` 与 `applyState` 状态机（440–502 行，逐行核对，已补 MediaSession 重激活）`[S]`

`syncFromJs(appContext: Context, json: String)`（`companion object` 内 **121–146** 行）：
- 外层 `try { if (json.isBlank()) return ... } catch (_: Throwable) {}`（122–145）：在调用线程（JS 桥 JavaBridge 线程）用 `MediaState.fromJson(json)` 解析出 `parsed`（125），随后统一用 **`bridgeHandler.post { ... }`（126 行）切回主线程**执行判断。
- 若服务实例 `cur = instance` **非空**（129）：直接 `cur.applyState(parsed)`（130）。
- 若服务实例为空 **且 `parsed.playing == true`**（131）：只有真在播才拉起服务（**暂停态绝不冷启动后台服务**！133–141 行构造 `Intent(app, MtMediaService::class.java).setAction(action(app, "STATE")).putExtra(EXTRA_STATE, json)`：
  - **第 137 行（`SDK_INT >= O`）：调用的是 `app.startForegroundService(intent)`——`app` 是 `applicationContext`（`Context`），不是 `ContextCompat.startForegroundService(...)`！** 低版本 138 行走 `app.startService(intent)`；若 `startForegroundService` 抛异常（139 `catch (t: Throwable)`），140 行再 fallback 尝试 `app.startService(intent)`（仍失败吞掉）。
  - 拉起后服务在 `onCreate:322` 立即 `enterForeground()` 占位满足 5s 约束，随后 `onStartCommand` 的 `STATE/START` 分支把 `EXTRA_STATE` 交给 `applyState` 进入正常状态机。
- 若 `cur == null` 且 `parsed.playing == false`：直接什么都不做（不拉起服务）。

**四个前台/状态定时器与 `pendingWebViewRecheck` 精确逻辑（185–253 行）**：

| 定时器 | 定义行号 | 触发条件 | 触发动作（精确行为） |
| --- | --- | --- | --- |
| `downgradeRunnable` | **185–189** | `!state.playing && !inTrackTransition && !isStopped`（**注意已去掉旧版的 `isInForeground` 判断**——`performDowngrade` 内部自己有 `if (isInForeground)` 幂等守卫） | 调 `performDowngrade()`：撤自身与焦点保持/重试回调、清 `fgRetryCount`、若在前台则 `isInForeground=false` + `stopForeground(STOP_FOREGROUND_DETACH)`（保留通知）、释放 WakeLock、刷新 MediaSession 与通知。**不调用 `sendToJs`，不碰 `<audio>`，也不把 `mediaSession` 置为 inactive**（`setActive(false)` 只在 `onDestroy`（约 420 行）和 `stopEverything:570` 出现） |
| `focusHoldTimeoutRunnable` | **192–197** | `!state.playing && !inTrackTransition && !isStopped && isInForeground` | **外部焦点暂停保持前台的 15 分钟上限到期**：把 `state` 改为 `state.copy(explicitPause = true)`（194 行，之后 `state` 本身也成为显式暂停）再调 `performDowngrade()` 降级 |
| `fgRetryRunnable` | **204–235**（三轮建议 1 增加守卫与注释后） | 见下方「15s 有上限重试链」四条分支 | 补回前台（切歌间隙不发 play） / 继续重试 / 收停（详见下文） |
| `transitionTimeoutRunnable` | **237–247** | `inTrackTransition && !isStopped`（切歌 25s 仍未拿到新地址起播） | `inTrackTransition=false`、`state = state.copy(playing = false, explicitPause = true)`（240 行显式转显式暂停）、刷 MediaSession 与通知、`scheduleDowngrade()`（3s 后降级） |
| `pendingWebViewRecheck` | **249–253** | `STATE playing=true` 无 WebView 1.5s 复查 | `if (isStopped) return@Runnable`；`if (webViewRef == null) stopEverything() else sendToJs("sync", 0.0)`（250–251） |

`applyState(s: MediaState)`（**440–502** 行，全文无任何焦点申请）逐分支精确表（含三轮建议 2 的两处重激活）：

| 分支条件（按判断顺序） | 代码行 | 执行动作（逐行核实） |
| --- | --- | --- |
| 前置短路 | 442–443 | `if (isStopped && !s.playing) return`（442：主动 `stopEverything` 后迟到的非播放回流直接忽略，防止刚撤掉的通知被重新贴回）；否则 `handler.removeCallbacks(pendingWebViewRecheck)`（443——任何到达 `applyState` 的回流本身就证明 WebView 活着，撤掉 1.5s 复查定时器） |
| 状态预处理合并 | 444–448 | 记 `prevPlaying = state.playing`（444）；`nextState = if (!s.playing && s.transitioning) s.copy(playing = true, explicitPause = false) else s`（445——切歌取 URL 间隙对外视作播放会话延续，同时清 `explicitPause`）；`state = nextState`、`isStopped = false`、`maybeLoadCover(nextState.cover)`（446–448） |
| ① 切歌间隙分支：`s.transitioning` 为真（**判断用原始 `s.transitioning`**） | 449–461 | **`:451` `try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}`（三轮建议 2 重激活点 1）**；`inTrackTransition = true`（452）；撤 `downgradeRunnable`、`focusHoldTimeoutRunnable`、`fgRetryRunnable`（`fgRetryCount=0`，453–456）；重排 `transitionTimeoutRunnable` 25s（457–458）；若 `!isInForeground` 则 `if (enterForeground()) acquireWakeLock() else startFgRetryChain()`，否则 `acquireWakeLock()`（459–461） |
| ② 真起播分支：`!s.transitioning && nextState.playing` | 462–475 | **`:465` `try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}`（三轮建议 2 重激活点 2）**；`inTrackTransition = false`（468）；撤 `transitionTimeoutRunnable`、`downgradeRunnable`、`focusHoldTimeoutRunnable`（469–471）；`if (!prevPlaying) sendToJs("unduck", 0.0)`（472）；`val fgOk = enterForeground()`（473）并 `acquireWakeLock()`（474）；`if (!fgOk) startFgRetryChain() else { handler.removeCallbacks(fgRetryRunnable); fgRetryCount = 0 }`（475——若此前已降级且在后台恢复被拒，直接进入 15s 重试链）。**2026-12-28 A4：`:473`（现 `:480`）改为 `val fgOk = if (isInForeground) true else enterForeground()`，稳态已在前台不重复 `startForeground`，`fgOk` 语义与重试链触发条件不变，见 §2.7.6** |
| ③-a 显式暂停子分支：`!s.transitioning && !nextState.playing && s.explicitPause` | 公共 478–482 + **483–486** | 公共前置：`inTrackTransition=false`、撤 `transitionTimeoutRunnable`、撤 `fgRetryRunnable`（`fgRetryCount=0`）、**`releaseWakeLock()`（482）**；本支再撤 `focusHoldTimeoutRunnable` 并 `scheduleDowngrade()`（485–486，3s 防抖降级）。适用于播放键/通知/媒体键暂停、**三轮必修新增 `settleNativePlaybackFailure()` 失败终态回流**、`userPause` 回流、自然播完 |
| ③-b 外部焦点暂停子分支：`!s.explicitPause && isInForeground` | **487–493**（WakeLock 已于 482 释放） | **不做 3s 降级**：撤 `downgradeRunnable` 与旧 `focusHoldTimeoutRunnable`，重新排 `focusHoldTimeoutRunnable`（`FOCUS_PAUSE_HOLD_MAX_MS` = **15 分钟**，493），**服务继续保持 `mediaPlayback` 前台身份**，走到 500–501 行刷新 MediaSession/通知（`ongoing=true`，合规不可滑走）。**注意：媒体出错/播放失败终态已被 `settleNativePlaybackFailure()` 强制带上 `explicitPause=true`，走 ③-a 而不是本支** |
| ③-c 已非前台时的非显式暂停子分支：`!s.explicitPause && !isInForeground` | 494–497 | 服务此前已降级/不在前台：调用 `performDowngrade()` 确保 WakeLock 释放与通知状态刷新并 `return`（497，不再尝试后台 `startForeground`） |
| 统一收尾 | 500–501 | 除 ③-c 提前 return 外，其余分支末尾统一 `refreshMediaSession()` 与 `refreshNotification()`。**2026-12-28 A4：两者内部均加去重——PlaybackState 仅在不连续（播放/暂停/倍速/切歌/位置跳变>1.5s）时 `setPlaybackState`、通知仅在内容戳变化时 `notify`（见 §2.7.6），稳态 4s sync 不再重建通知/重设 PlaybackState** |

**`enterForeground(): Boolean`（616 行起，约 616–639）——真实反映前台状态、绝不伪造（必修 2 关键）**：
- 611 `ensureNotificationChannel()`，613 构建 `buildNotification()`。
- 第一次尝试（614–618）：`SDK_INT >= Q` 调三参 `startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)`（615），否则调两参 `startForeground(NOTIF_ID, notif)`（617）。成功则 `isInForeground = true; return true`（619–620）。
- **第一次抛任何异常进入 `catch`（621–631）**：**再兜底重试一次两参 `startForeground(NOTIF_ID, buildNotification())`（624）**——若这一次成功仍返回 `true` 并置 `isInForeground=true`；若再次抛异常则 **`isInForeground = false; return false`（628–629）**，绝不假装在前台。
- **重要推论（解释 N4 中 `startFgFailures = 12` 的来源）**：一次 `enterForeground()` 在完全拒绝环境下最多会触发 **2 次**底层 `startForeground` 调用（三参一次 + 两参一次）！因此 **t=0/3/6/9/12/15s 共 6 次 `enterForeground()` 尝试 × 每次内部 2 次重载 = 12 次 `startForeground` 抛异常**，与 N4 实测 `startFgFailures = 12` **精确吻合**。另外 `enterForeground()` 内部**绝不获取 WakeLock**（注释 607–609 明示），WakeLock 完全由调用方按播放/切歌状态决定。
- **`acquireWakeLock()`（641 行起）/ `releaseWakeLock()`**：`PARTIAL_WAKE_LOCK`，tag `"$packageName:mtmusic"`，`setReferenceCounted(false)`（非引用计数），仅 `!wl.isHeld` 时 acquire、`isHeld` 时 release（不指定超时，依赖服务生命周期管理释放）。

**`fgRetryRunnable`（204–235 行）与 `startFgRetryChain()`（585 行起）——15s 重试链完整机制（含三轮建议 1 修复）**：
- `startFgRetryChain()`：先 `removeCallbacks(fgRetryRunnable)`，`fgRetryCount = 1`（581 行注释明确定义：`t=0` 首次 `enterForeground()` 已在调用方尝试过，这里记 1 次已尝试），再 `postDelayed(fgRetryRunnable, FG_RETRY_INTERVAL_MS)`（3s 后第一次重试）。
- `fgRetryRunnable` 每次触发时的三分支：
  1. **已主动停止或已不想播**（205 `isStopped` 或 206 `!state.playing`）：`isStopped` 直接返回；`!state.playing` 时清 `fgRetryCount=0`、刷新 MediaSession 与通知后返回（206–211）——用户中途主动暂停不会继续重试把歌拉起来。
  2. **本次 `enterForeground()` 成功**（212–220）：清 `fgRetryCount = 0`、`acquireWakeLock()`、**`:218` `if (!inTrackTransition) sendToJs("play", 0.0)`（三轮建议 1 改动！）**——**切歌间隙内（`inTrackTransition == true`）只补回前台与 WakeLock、绝不发 `play`**，避免清掉前端 `nativeTrackTransition`、重跑 `playSong(current)` 或重播 `onended` 旧歌（前端 `:1344` 另有 `if(nativeTrackTransition)` 守卫双保险）；**非切歌态仍正常补发 `play`**（前端 `nativePlayAudio` 幂等，已播只回传状态不打断），补齐未起播边角后刷 MediaSession/通知，重试链终止（N10 双向实测均通过）。
  3. **本次仍失败且 `fgRetryCount < FG_RETRY_MAX(5)`**（221–223）：`fgRetryCount++` 后再 `postDelayed(fgRetryRunnable, FG_RETRY_INTERVAL_MS)`（3s 后再试，因此触发时刻精确为 **t=3、6、9、12、15s 共 5 次重试**，加上 t=0 的首次尝试共 **6 次 `enterForeground` / 12 次底层 `startForeground`**）。
  4. **15s 内全部失败（`fgRetryCount == 5` 仍 `enterForeground()` 返回 false，走 224–234 else）**：清 `fgRetryCount=0`（225）、撤 `transitionTimeoutRunnable`（226）、`inTrackTransition=false`（227）、`state = state.copy(playing = false, explicitPause = true)`（**228**）、`releaseWakeLock()`（**229**）、**`sendToJs("pause", 0.0)`（230）主动收停 `<audio>`**、刷新 MediaSession/通知、`scheduleDowngrade()`（**233**）走 3s 降级。

#### 2.7.5 用户/按键控制入口与通知 PendingIntent、ongoing 细节 `[S]`

- **`userPlay()`（504–528 行）逐行顺序（含建议 2 第 3 处重激活）**：
  1. **505–509**：`if (webViewRef == null) { stopEverything(); return }`（首行守卫）；
  2. **510–515、517**：撤四个定时器，`inTrackTransition=false`（514）、`isStopped=false`（515）、`fgRetryCount=0`（517）；
  3. **516**：**`try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}`（建议 2 重激活点 3）**；
  4. **518**：`sendToJs("unduck", 0.0)`（兼容）；
  5. **521**：`state = state.copy(playing = true, explicitPause = false)`；
  6. **522–524**：`val fgOk = enterForeground()`、`acquireWakeLock()`，`if (!fgOk) startFgRetryChain()`；
  7. **525–527**：`refreshMediaSession()`、`refreshNotification()`，最后 `sendToJs("play", 0.0)`（`userPlay` 是明确的用户恢复播放动作，不在切歌间隙内被调用——若 WebView 内正在切歌，前端 `nativePlayAudio` 会起播，但 `applyState` 紧接的切歌回流会恢复 `transitioning=true`）。
- **`userPause()`（530–543 行）**：首行无 WebView 停服守卫；撤切歌超时/焦点保持超时/重试回调并清 `fgRetryCount=0`，置 `state.copy(playing = false, explicitPause = true)`，`releaseWakeLock()`，刷 MediaSession/通知，`scheduleDowngrade()`，`sendToJs("pause", 0.0)` 在 **542** 行。回流 `explicitPause=true` 幂等确认。
- **`userNext()`（545–549 行）/ `userPrev()`（551–555 行）**：首行无 WebView 停服守卫；`if (state.playing) handler.removeCallbacks(downgradeRunnable)` 后分别 `sendToJs("next", 0.0)` / `sendToJs("prev", 0.0)`。后续 `playSong` 的 `transitioning:true` 分支会在 `applyState:454` 撤掉 `focusHoldTimeoutRunnable`，且该定时器自身也有 `!state.playing` 判断，不会误降级播放中的歌。
- **`sessionCallback`（`MediaSession.Callback()`，定义于 255 行，区间 255–306 行）**：
  - `onPlay`（256）→ `userPlay()`，`onPause`（257）→ `userPause()`，`onSkipToNext`（258）→ `userNext()`，`onSkipToPrevious`（259）→ `userPrev()`；
  - `onSeekTo(pos)`（260–266）：首行 `webViewRef == null` 守卫（261），`positionMs` 夹在有效范围更新并刷状态，`sendToJs("seekTo", ...)`（毫秒转秒）；
  - `onFastForward()`（267）/ `onRewind()`（268）：首行 `webViewRef == null` 守卫后 `sendToJs("seekBy", 10.0)` / `-10.0`；
  - `onStop()`（269）：`stopEverything()`；
  - `onMediaButtonEvent`（**271–305**）：API 33+ 用 `getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)`；非白名单按键码转 `super.onMediaButtonEvent(...)`（276 行）；仅在 **`key.action == ACTION_DOWN && key.repeatCount == 0`** 时处理一次（防按住连发）分派到 `userPlay`/`userPause`（`PLAY_PAUSE`/`HEADSETHOOK` 按 `state.playing` 二选一）/`userNext`/`userPrev`/`seekBy`/`stopEverything`，处理后返回 `true`。
- **通知 PendingIntent 与 `setOngoing` 合规设计（`buildNotification` 750–788、`servicePendingIntent` 740–748）**：
  - 通知共 **3 个操作按钮**（紧凑视图 3 个全显，`setShowActionsInCompactView(0, 1, 2)` **785** 行）：上一首 `PREV`（reqCode 101，**780** 行）、播放/暂停 `PLAY_PAUSE`（reqCode 102，**781** 行，图标 `mt_ic_play`/`mt_ic_pause` 按 `state.playing` 切换，见 **778–779** 行）、下一首 `NEXT`（reqCode 103，**782** 行）。**注意按钮 action 名是 `PLAY_PAUSE` 而不是 `PLAY`/`PAUSE`**，对应 `onStartCommand` **369** 行的 `action(this, "PLAY_PAUSE")` 分支。通知点击主体走 `contentPendingIntent()`（**766** 行，回 `MainActivity`），删除意图 `setDeleteIntent(servicePendingIntent("DISMISS", 104))`（**767** 行）。
  - `servicePendingIntent`（740–748）在 **API≥O 使用 `PendingIntent.getForegroundService`（744 行）**，低版本用 `getService`（746 行）。这意味着：**用户点击通知栏按钮会直接向系统请求以前台服务方式启动本服务并投递 `onStartCommand`**——既解释了为什么用户点残留通知会在进程死后拉起服务（首轮必修 3 的触发通道），也解释了为什么用户在通知栏点「播放」恢复属于官方豁免（用户与 App 的通知 UI 元素交互），而锁屏/蓝牙耳机的普通 MediaSession 媒体键回调与音频焦点归还本身不享有同等豁免待遇。
  - `PlaybackState`（`buildPlaybackState` **669** 行起）声明 **8 个 action 位**：`ACTION_PLAY`、`ACTION_PAUSE`、`ACTION_PLAY_PAUSE`、`ACTION_SKIP_TO_NEXT`、`ACTION_SKIP_TO_PREVIOUS`、`ACTION_SEEK_TO`、`ACTION_FAST_FORWARD`、`ACTION_REWIND`（**671–678** 行），`state` 按 `state.playing` 映射 `STATE_PLAYING`/`STATE_PAUSED`。
  - **`setOngoing` 策略（771 行）**：`.setOngoing(state.playing || isInForeground)`——
    - 正在播或处于「外部焦点暂停保持前台」期间：`isInForeground` 为 true，通知 `ongoing=true` **不可被用户滑走**（符合前台服务必须挂常驻通知的系统要求，`ForegroundService` 合规）；
    - 显式暂停/超时已执行 `performDowngrade()` 降级后：`state.playing=false && isInForeground=false`，通知变为 **`ongoing=false` 可滑走**的暂停卡片（用户可点 `DISMISS`/滑走通知或点播放按钮恢复）；同时 `mediaSession` 在降级后仍保持 `isActive=true`（只有 `onDestroy`/`stopEverything` 才置 false），所以降级后锁屏与耳机媒体键依然能唤醒恢复（N3、N8 已实测验证）。
  - 通知渠道 `IMPORTANCE_LOW`（718 行）不响铃振动打扰；`setOnlyAlertOnce(true)`、`setShowWhen(false)`、`VISIBILITY_PUBLIC`；封面由 `maybeLoadCover` 经单线程 `coverExecutor` 后台下载压缩（上限 `ART_MAX_DIM=600`）后贴到 `setLargeIcon`（768–770 行，带 `artBitmapUrl == state.cover` 防切歌乱序校验）。

#### 2.7.6 通知 / PlaybackState 稳态去重（2026-12-28 A4 性能优化）`[S]` 机制 / `[U]` 真机未验

**背景**：前端 `syncNativeMedia(false)` 约 4s 节流回流一次，稳态播放时 `applyState` 的 ② 真起播分支每 4s 走一遍。旧代码每次都：① `enterForeground()` 重建通知并 `startForeground`（`enterForeground` 非幂等）；② `refreshMediaSession()` 无条件 `setPlaybackState`（带新 `SystemClock.elapsedRealtime()` 时间戳与位置）；③ `refreshNotification()` 无条件 `notify(buildNotification())`（重建 PendingIntent / MediaStyle / Action）。这是「播放时媒体通知高频刷新」（观测约 54s/23 次，机制吻合，**未真机计数 `[U]`**）的 CPU/电量开销来源。元数据此前已用 `lastMetadataStamp` 去重（`refreshMediaSession` 内，沿用不动），本轮补齐另外三处。

**三处去重（均在 `MtMediaService.kt` 926 行版）**：
1. **稳态不重复 `startForeground`**（② 分支 `:480`）：`val fgOk = if (isInForeground) true else enterForeground()`。已在前台时直接视作成功、不再 `startForeground`；通知更新交给收尾的 `refreshNotification()`（去重后仅内容变化才 `notify`）。`fgOk` 语义不变（true=在前台），15s 重试链仍只在 `enterForeground()` 真失败（false）时启动。首次建立前台（`isInForeground==false`）仍正常 `startForeground`，`onCreate` 的 5s 硬约束不受影响。
2. **PlaybackState 仅不连续才更新**（`refreshMediaSession` `:696` 起，判断 `:705`）：新增锚点 `lastPbPlaying / lastPbSpeed / lastPbPosMs / lastPbElapsed / lastPbTrackKey`（字段 `:183–188`）。系统按 `(pos, speed, elapsedRealtime)` 自行外推进度，稳态无需重设。仅当 播放/暂停切换、有效倍速 `effSpeed = if (playing) rate else 0f` 变化、切歌（`trackKey = title|cover|durationMs` 变）、或位置跳变 `|pos - expectedPos| > 1500ms`（seek/纠错）时才 `setPlaybackState` 并刷新锚点；否则跳过。`expectedPos = lastPbPosMs + (now - lastPbElapsed) * lastPbSpeed`（仅上次在播时外推，暂停态静止）。
3. **通知内容戳去重**（`refreshNotification` `:812` 起，短路 `:819`）：`stamp = title|artist|album|cover|playing|ongoing|(artShown ? artVersion : -1)`，其中 `ongoing = state.playing || isInForeground`、`artShown = artBitmap != null && artBitmapUrl == state.cover`。`stamp == lastNotifStamp` 时直接 `return` 不 `notify`；变化才 `notify(buildNotification())` 并更新戳。`enterForeground()` 的 `startForeground` 独立贴通知（不受此去重影响），故首次前台/切歌仍正常上屏；`maybeLoadCover` 清旧图与新图到达各触发一次内容戳变化 → 各 `notify` 一次（真实封面变化，非稳态 churn）。

**不变量（已验证结论沿用，未改回）**：原生不申请系统音频焦点（单 owner=WebView）；3s 显式暂停降级 / 15min 外部焦点保持 / 15s 重试链时机一字未动；`setOngoing(state.playing || isInForeground)` 合规策略不变；媒体键 / 通知 PendingIntent 不变；`stopEverything` / `performDowngrade` 的 `stopForeground` 路径不变。

**验证**：`patch-android.mjs` 第 195 行 7 个 MtMediaService marker（`android.media.session.MediaSession` / `FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK` / `MediaSession.Callback` / `PARTIAL_WAKE_LOCK` / `explicitPause` / `focusHoldTimeoutRunnable` / `performDowngrade`）自检程序化复跑全过；包名占位首行 intact；括号 229/229、圆括号 595/595 配平。**本机无 Kotlin/Java/Gradle 工具链，未编译、未打 APK 真机验证通知刷新频率下降与锁屏进度平滑度，标 `[U]`**；需陛下构建 APK 后 `adb logcat` / 通知栏实测确认。

### 2.8 WebView 内 `<audio>` 与 Chromium `MediaSessionImpl` / `AudioFocusDelegate` 的关系 `[S]`

要理解为什么“原生抢焦点”不可调和，先看清 WebView 里其实有**两套名字相近但完全不同的媒体系统**：

| 对比维度 | 网页 JS 的 `navigator.mediaSession` | Chromium content 层 `MediaSessionImpl` + `AudioFocusDelegate` |
| --- | --- | --- |
| 所处层级 | Blink / JavaScript API（网页可读写） | C++ 浏览器内核（WebContents 维度单例/分组）+ Java Android 类 |
| 职责 | 网页主动设置锁屏 metadata、注册 play/pause/next 等 action handler、设 `playbackState` | 跟踪底层播放器（`MediaSessionPlayer`）、决定焦点类型（`kGain`/`kGainTransientMayDuck`/`kAmbient`）、向 Android 系统申请焦点、响应系统焦点变化并直接暂停/恢复播放器 |
| 被 `disableWebMediaSessionForNative()` 影响吗？ | **是**（被清空 handler、设 `playbackState='none'`、`metadata=null`） | **否**（不读取 JS `playbackState` 来判断 `IsActive()`；`Suspend(kSystem)`/`Resume(kSystem)` 不查 actionHandler） |
| 由谁决定申请焦点？ | JS 不直接申请系统焦点 | `MediaSessionImpl` 检测到 `normal_players_` 里有活跃 `<audio>` 或恢复播放时自动调 `RequestSystemAudioFocus` |

因此，在 MT Music 这种**“用 `<audio>` 发声 + 原生 `MediaSession` 做通知卡片”**的架构里，系统层面真正替 `<audio>` 管焦点的一直是 Chromium 内建的 `AudioFocusDelegate`，而不是原生 `MtMediaService`。旧代码让 `MtMediaService` 也去 `requestAudioFocus()`，本质上是**在旁边硬插了第二个焦点客户端去跟播放器本体抢焦点**。

---

## 3. AOSP 与 Chromium 源码级关键发现

> 本节所有代码块均逐字摘自核对时下载的 AOSP `refs/heads/master` 与 Chromium `main` 源码（本地缓存文件与完整 URL 见附录 A），行号标注在摘录旁。遇到上游更新行号偏移时，按函数名搜索即可定位。

### 3.1 AOSP 音频焦点栈与 `clientId` 身份模型

#### 3.1.1 `clientId` 按 listener 实例的字符串标识生成——同进程两个组件 = 两个不同 `clientId` `[S]`

`AudioManager.java:4394–4399`（`getIdForAudioFocusListener`）：

```java
private String getIdForAudioFocusListener(OnAudioFocusChangeListener l) {
    if (l == null) {
        return new String(this.toString());
    } else {
        return new String(this.toString() + l.toString());
    }
}
```

推导出的核心事实：
- `AudioManager` 实例由 `getSystemService(Context.AUDIO_SERVICE)` 返回，同 App 同进程共享同一个实例，所以 `this.toString()` 相同；`clientId` 的差异完全取决于第二个参数 **`l`（`OnAudioFocusChangeListener` 实例的 `toString()`）**。
- **原生 `MtMediaService` 自己的 `focusListener`** 与 **WebView `AudioFocusDelegate` 自己的 `this`（listener）** 是两个**不同 Java 对象** → `l.toString()` 不同 → **生成两个不同的 `clientId`**！
- 在 system_server 的 `MediaFocusControl` 里，这是 **`mFocusStack` 中两个独立的 `FocusRequester` 条目**。即使两个代码文件都跑在同一个 App 进程、同一个 UID 下，系统音频焦点栈依然把它们视为**两个互相独立、会互相抢焦点的“玩家”**。

#### 3.1.2 同一个 `clientId` 重复 `requestAudioFocus` 不会自踢，但会重新排在栈顶并向别人派发 LOSS `[S]`

`MediaFocusControl.java:1248–1249, 1291–1296`：

```java
// focus requester might already be somewhere below in the stack, remove it
removeFocusStackEntry(clientId, false /* signal */, false /*notifyFocusFollowers*/);
...
// propagate the focus change through the stack
propagateFocusLossFromGain_syncAf(focusChangeHint, nfr, forceDuck);
// push focus requester at the top of the audio focus stack
mFocusStack.push(nfr);
nfr.handleFocusGainFromRequest(AudioManager.AUDIOFOCUS_REQUEST_GRANTED);
```

结论：
- 同一个 `clientId` 再次请求：先 `removeFocusStackEntry(clientId, false, false)` **静默移除自己旧条目（`signal=false` 不触发焦点顺延回调）**，再新建 `nfr` push 到栈顶、对其他条目 `propagateFocusLossFromGain_syncAf`。
- 因此：**如果焦点栈里只有原生一个 clientId**，原生每 4 秒调一次 `requestAudioFocus()` 是**幂等无害的**——它把自己重 push 到栈顶，`handleFocusGainFromRequest` 内部（约 1160–1205 行区域）检查 `mFocusLossWasNotified`：因为之前没收到过 LOSS（`mFocusLossWasNotified == false`），不会多发 `AUDIOFOCUS_GAIN` 回调给原生，更不会杀掉自己的播放（这就是 4.3 节 `no-wv-focus` 对照组连播 10.5s 不停的原因）。
- **但只要栈里还有第二个 clientId（WebView 的 `WV`）**：原生重新请求时，原生已经/未在栈顶都会触发 `propagateFocusLossFromGain_syncAf(..., nfr)` **给 WebView 的条目派发 `AUDIOFOCUS_LOSS` 系列回调**；反过来 WebView 请求时也会给原生派发 `LOSS`。**这就是双 clientId 互踢的 AOSP 代码依据。**

#### 3.1.3 同 UID（同一 App 内部）互抢不走框架强制淡出/延迟，直接立即派发 `[S]`

`FocusRequester.java:474–480`（`frameworkHandleFocusLoss`）：

```java
private boolean frameworkHandleFocusLoss(int focusLoss, @NonNull final FocusRequester frWinner, boolean forceDuck) {
    if (frWinner.mCallingUid == this.mCallingUid) {
        // the focus change is within the same app, so let the dispatching
        // happen as if the framework was not involved.
        return false;
    }
```

事实与推论：
- 当新请求者与收到 LOSS 的条目**属于同一个 App（`mCallingUid` 相等）**时，`frameworkHandleFocusLoss` 直接返回 `false`，注释写得明白：“焦点变化发生在同一 App 内部，就像框架没有介入一样去派发”。
- 跳过了框架为跨 App 冲突设计的淡出等待/延迟处理流程，焦点回调**直接通过 Handler 立即派发给对方 `OnAudioFocusChangeListener`**（我们的仿真 trace 里实测请求与收到 LOSS 相隔 **0–1ms**，以及原生收到后 **1ms** 就 `sendToJs pause` 就是这个机制的体现）。
- 对照补充（官方文档 `https://developer.android.com/media/optimize/audio-focus?hl=zh-cn`）：跨 App（不同 UID）在 Android 12+ 时，另一个 `AUDIOFOCUS_GAIN` 请求会触发系统对当前播放方**强制淡出（fade-out）**，淡出结束后再派发 `AUDIOFOCUS_LOSS`。
  - 注意：**具体淡出毫秒数本轮未从 `FocusRequester`/`FadeOutManager` 源码中摘录到最终数值**（`PlaybackActivityMonitor.java:1025` 的 `getFadeOutDurationMillis` 只是相关入口之一，未穷追 enforcer 内部常量），**本文不编造淡出毫秒数**；且即便有淡出，也**不适用于同 UID 的原生 ↔ WebView 互踢**。

#### 3.1.4 `AUDIOFOCUS_REQUEST_DELAYED` 的精确产生条件（不是随便就会返回）`[S]`

`MediaFocusControl.java:595–606`（锁定焦点持有者判定）与 `621–665`、`1191–1200, 1282–1289`：

```java
// L595-606
private boolean canReassignAudioFocus() {
    if (mFocusStack.isEmpty()) return true;
    if (isLockedFocusOwner(mFocusStack.peek())) return false;
    return true; // 后续完整实现还包含外部策略等分支，本处给出关键短路结构
}
private boolean isLockedFocusOwner(FocusRequester fr) {
    return (fr.hasSameClient(AudioSystem.IN_VOICE_COMM_FOCUS_ID) || fr.isLockedFocusOwner());
}
```

请求主流程（L1191 起）：

```java
if (!canReassignAudioFocus()) {
    if ((flags & AudioManager.AUDIOFOCUS_FLAG_DELAY_OK) == 0) {
        return AudioManager.AUDIOFOCUS_REQUEST_FAILED;
    }
    focusGrantDelayed = true;
}
```

```java
// L621-665 pushBelowLockedFocusOwnersAndPropagate(...)
// 把新请求 nfr 排到锁定焦点持有者的下方，并向被压在其下方的条目传播焦点损失
...
return AudioManager.AUDIOFOCUS_REQUEST_DELAYED; // L665，返回码值为 3
```

`MediaFocusControl.java:1282–1289`：`focusGrantDelayed == true` 时调 `pushBelowLockedFocusOwnersAndPropagate(nfr)` 把请求条目放到锁定焦点持有者**下方**并返回 `AUDIOFOCUS_REQUEST_DELAYED`（**注意 L1251 已经 new 了 `nfr` 并入焦点管理器跟踪，它就是延迟队列里的一个有效 `FocusRequester`**）。

结论：`DELAYED` 只在**栈顶存在锁定焦点持有者**时产生：
1. 栈顶是 `IN_VOICE_COMM_FOCUS_ID`（通话/语音通信焦点）；
2. 或栈顶条目 `isLockedFocusOwner()` 为 true（请求时带了 `AUDIOFOCUS_FLAG_LOCK` 标志的持有者——例如特定系统音效/策略/厂商音频锁场景）。

普通音乐播放器（`AUDIOFOCUS_GAIN`、无 `LOCK` 标志）互相切换**不会**返回 `DELAYED`，而是直接 `GRANTED` 并把对方挤成 `LOSS` 或 `LOSS_TRANSIENT`。因此 `DELAYED` 自杀链路（Bug #1 链路乙）要在**通话/响铃/锁焦点期间播放或切歌**时触发；无锁时的第 4 秒停播主要走链路甲（互踢 `LOSS`），两者都落在 `0:04` 区间。

#### 3.1.5 外部音频焦点策略（`mFocusPolicy`）与 250ms 超时机制 `[S]`

- `MediaFocusControl.java:1203–1207`：若系统存在外部音频策略代理 `mFocusPolicy != null`（车机多音区、厂商音效/音频路由策略、系统多焦点代理），`requestAudioFocus` 会走 `mFocusPolicy.requestAudioFocus(...)`，并返回 **`AudioManager.AUDIOFOCUS_REQUEST_WAITING_FOR_EXT_POLICY`**（区别于 `DELAYED` 的等待外部策略回调状态）。
- 客户端 `AudioManager.java` 侧的超时与清理（**注意：以下常量与方法都在客户端 `AudioManager.java`，不在 `AudioService.java`**）：
  - `L4464`：`private static final int EXT_FOCUS_POLICY_TIMEOUT_MS = 250;`（**250ms**，不是 4 秒！）
  - `L4754` 与 `L4967`：请求返回后调用 `handleExternalAudioPolicyWaitIfNeeded(...)`。
  - `L4982` 起的 `handleExternalAudioPolicyWaitIfNeeded` 核心原文：

    ```java
    focusReceiver.waitForResult(EXT_FOCUS_POLICY_TIMEOUT_MS);
    if (!focusReceiver.receivedResult()) {
        // Log.e(TAG, "handleExternalAudioPolicyWaitIfNeeded response from ext policy timed out, denying request");
        try {
            // To prevent from orphan focus holder, cleanup
            abandonAudioFocus(afr.getOnAudioFocusChangeListener());
        } catch (Exception e) { ... }
        // 随后返回 focusReceiver.requestResult()（未收到结果时的拒绝结果）
    }
    ```
- 推论：如果厂商 ROM（如 HyperOS 音频策略）挂了外部策略代理且 250ms 内没回复，系统会**主动替你 `abandonAudioFocus` 清理孤儿持有者并拒绝本次请求**。同样地，这里的超时是 **250ms**，**AOSP 焦点体系里不存在任何“4000ms 后暂停媒体”的内置定时器**。

#### 3.1.6 `abandonAudioFocus` 的焦点顺延机制（为什么会“弃掉一个焦点，另一个偷跑”）`[S]`

`MediaFocusControl.java:469–487`（`removeFocusStackEntry`）：

```java
private void removeFocusStackEntry(String clientToRemove, boolean signal,
        boolean notifyFocusFollowers) {
    ...
    // is the current top of the focus stack abandoning focus? (because of request, not death)
    if (!mFocusStack.empty() && mFocusStack.peek().hasSameClient(clientToRemove))
    {
        FocusRequester fr = mFocusStack.pop();
        fr.maybeRelease();
        ...
        if (signal) {
            // notify the new top of the stack it gained focus
            notifyTopOfAudioFocusStack();
        }
    } else {
        // focus is abandoned by a client that's not at the top of the stack,
        // no need to update focus.
        ...
```

`abandonAudioFocus` 调 `removeFocusStackEntry` 时 `signal = true`：
- 若放弃的是**栈顶**条目：弹栈后调 `notifyTopOfAudioFocusStack()` **把焦点顺延交给新的栈顶条目并向它发 `AUDIOFOCUS_GAIN`**（若它是被锁挡在下面的延迟条目，则处理延迟转正）。
- 若放弃的不是栈顶：只静默从栈中移除，不更新焦点。

这一机制直接解释了两个现象：
1. 在双焦点互踢中，原生收到 `LOSS` 或自己 `abandonAudioFocus()` 后，焦点会**顺延给栈内另一方（WebView 或延迟条目）**，触发对方 `GAIN`/`OnResume` 自动恢复播放；
2. 第 4 章 T1 里，外部焦点锁在 `t=8.5s` 解除后，排在锁定者下方的延迟请求条目转正并派发 `GAIN`，旧原生 `focusListener` 看到 `resumeOnFocusGain == true` 就**未经用户点击自动调 `userPlay()` 偷跑播放**。

---

### 3.2 Chromium / WebView 源码级关键发现

#### 3.2.1 现代 `<audio>` 焦点主路径：不是旧资料里的 `AudioFocusBridge.java` `[S]`

- 旧技术文章常提 `media/base/android/java/src/org/chromium/media/AudioFocusBridge.java`。**经实际拉取核对，该路径在现代 Chromium 不是 `<audio>` WebView 的系统焦点主路径**（`android_webview/java/src/org/chromium/android_webview/AudioFocusBridge.java` 拉取返回 **HTTP 404**，`len=0`）。
- 当前现代主路径的四个核心文件（均在本轮逐行核对）：
  1. Java（content 层公开 API）：`content/public/android/java/src/org/chromium/content/browser/AudioFocusDelegate.java`
  2. C++（content 层 Android 焦点代理）：`content/browser/media/session/audio_focus_delegate_android.cc`
  3. C++（content 层媒体会话状态机）：`content/browser/media/session/media_session_impl.cc`
  4. 特性开关定义：`media/base/media_switches.cc`

#### 3.2.2 Java `AudioFocusDelegate.java`：构建参数、`DELAYED` 语义与 `onAudioFocusChange` 全分支 `[S]`

文件：`content/public/android/java/src/org/chromium/content/browser/AudioFocusDelegate.java`（共 221 行）。

**`requestAudioFocusInternal()`（124–166 行）逐行要点：**
- 属性：`USAGE_MEDIA` + `CONTENT_TYPE_UNKNOWN`（131–135 行）。
- 构建 `mFocusRequest`（137–143 行）：

  ```java
  mFocusRequest =
      new AudioFocusRequest.Builder(mFocusType)
          .setAudioAttributes(playbackAttributes)
          .setAcceptsDelayedFocusGain(true)   // 带 AUDIOFOCUS_FLAG_DELAY_OK，接受延迟焦点！
          .setWillPauseWhenDucked(false)      // CAN_DUCK 时由 Chromium 自己 duck，不让系统自动 pause
          .setOnAudioFocusChangeListener(this, mHandler) // listener 是 AudioFocusDelegate 实例 this，回调在主线程 mHandler
          .build();
  ```

- 返回值处理（159–165 行，**极其重要，直接推翻“DELAYED 就该暂停”的旧原生逻辑**）：

  ```java
  // If the request returns AUDIOFOCUS_REQUEST_DELAYED, the system has registered our
  // request but hasn't granted focus yet (e.g. during a phone call). We return true
  // to treat this as a successful acquisition, allowing playback to proceed immediately
  // despite the delay. This differs from AudioFocusDelegate::AudioFocusResult::kDelayed
  // which indicates the browser itself is deferring the request.
  return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
          || result == AudioManager.AUDIOFOCUS_REQUEST_DELAYED;
  ```

  **两个同名 “Delayed” 的天壤之别（必须永久记住）**：
  - `AudioManager.AUDIOFOCUS_REQUEST_DELAYED`（系统返回码 3）：**已向 Android 系统提交了焦点申请**，只是因锁定焦点被排队；Chromium Java 层**返回 `true`，让媒体立即继续播放**，等锁解除收到 `GAIN` 再说。
  - C++ `AudioFocusDelegate::AudioFocusResult::kDelayed`：**Chromium 浏览器自己决定暂缓向系统发申请**（因 `kDeferAudioFocusUntilAudible` 尚未检测到可闻，系统根本还没收到这个请求）。
  - 旧 `MtMediaService` 把**系统返回的 `AUDIOFOCUS_REQUEST_DELAYED`** 误解成后者（或误解成“拿不到焦点就别播”），直接 `sendToJs("pause")` 杀掉正在响的歌——这是典型的把两个不同层、不同语义的返回码混为一谈造成的 Bug。
  - 另注：`try { result = am.requestAudioFocus(...) } catch (SecurityException e)`（144–152 行）在平台焦点协调出 `SecurityException` 时也 `return true` 假装成功，防止媒体因平台 bug 永远拒播。

**`abandonAudioFocus()` 与 `isFocusTransient()`（107–122 行）**：

```java
@CalledByNative
private void abandonAudioFocus() {
    assert ThreadUtils.runningOnUiThread();
    AudioManager am = (AudioManager) ContextUtils.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
    if (mFocusRequest != null) {
        am.abandonAudioFocusRequest(mFocusRequest);
        mFocusRequest = null;
    }
}

@CalledByNative
private boolean isFocusTransient() {
    return mFocusType == AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK;
}
```

注意：`isFocusTransient()` **只看 `mFocusType` 字段的值，不检查 `mFocusRequest` 是否为 `null`**！这意味着即使刚 `abandonAudioFocus()` 把 `mFocusRequest` 置成了 `null`，只要 `mFocusType` 还是普通 `AUDIOFOCUS_GAIN`，C++ `GetCurrentFocusType()` 依然返回 `kGain`（`audio_focus_delegate_android.cc:73–79`）。不能凭 `mFocusRequest == null` 推断 `GetCurrentFocusType` 的返回值。

**`onAudioFocusChange` 完整 switch 分支（181–209 行）**：

```java
public void onAudioFocusChange(int focusChange) {
    assert ThreadUtils.runningOnUiThread();
    if (mNativeAudioFocusDelegateAndroid == null) return;

    switch (focusChange) {
        case AudioManager.AUDIOFOCUS_GAIN:
            if (mIsDucking) {
                AudioFocusDelegateJni.get().onStopDucking(mNativeAudioFocusDelegateAndroid);
                mIsDucking = false;
            } else {
                AudioFocusDelegateJni.get().onResume(mNativeAudioFocusDelegateAndroid);
            }
            break;
        case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
            AudioFocusDelegateJni.get().onSuspend(mNativeAudioFocusDelegateAndroid);
            break;
        case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
            mIsDucking = true;
            AudioFocusDelegateJni.get().onStartDucking(mNativeAudioFocusDelegateAndroid);
            break;
        case AudioManager.AUDIOFOCUS_LOSS:
            abandonAudioFocus();
            AudioFocusDelegateJni.get().onSuspend(mNativeAudioFocusDelegateAndroid);
            break;
        default:
            Log.w(TAG, "onAudioFocusChange called with unexpected value %d", focusChange);
            break;
    }
}
```

各分支行为对比表（**这是 WebView 原生处理焦点的标准答案，旧 Kotlin 抄错了三处**）：

| 焦点回调 | WebView Java 层动作 | 后续是否保留 GAIN 自动续播可能 | 旧 Kotlin 当年对应行为（错误对比） |
| --- | --- | --- | --- |
| `AUDIOFOCUS_GAIN` | 若正在 duck 则 `onStopDucking` 并清 `mIsDucking`；否则 `onResume`（C++ 判断 `suspended_for_focus_loss_` 决定是否真恢复） | — | 发 `unduck`；若 `resumeOnFocusGain` 为真则 `userPlay()`（即使锁刚放开也会偷跑） |
| `AUDIOFOCUS_LOSS_TRANSIENT`（如来电、闹钟，持续较短可预期恢复） | 仅 `onSuspend` 暂停，**不 `abandonAudioFocus`**，保留焦点请求以便 GAIN 回来时自动恢复 | **保留**（这是超 3 秒来电结束后能自动续播的关键！） | 置 `playing=false`、3s `scheduleDowngrade`、发 `sendToJs("pause")`；若中途又收到 `LOSS` 会清 `resumeOnFocusGain` |
| `AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK`（短暂提示音） | 置 `mIsDucking=true`，`onStartDucking` 降低音量，**不暂停** | 不暂停，自然 `GAIN` 后 `onStopDucking` | 发 `sendToJs("duck")` 把音量降到 25%（与 WebView 自己 `StartDucking` 叠加可能变成双重降音量） |
| `AUDIOFOCUS_LOSS`（永久抢焦，如别的音乐 App 开始播） | **先 `abandonAudioFocus()` 放弃焦点退栈，再 `onSuspend` 暂停**（明确退出，后续不赖在焦点栈里） | 放弃焦点，不自动续播 | 清 `resumeOnFocusGain=false`、置 `playing=false`、排 3s 降级、`sendToJs("pause")`（但没有干净 abandon 自身栈条目的一致性保证，栈内条目乱作一团） |
| `AUDIOFOCUS_REQUEST_DELAYED`（`requestAudioFocus` 返回值） | **当作成功处理继续播（返回 `true`）** | 系统在延迟焦点到期时发 `GAIN` | **直接 `sendToJs("pause")` 立即杀掉正在播的歌**并挂 `resumeOnFocusGain=true` |

#### 3.2.3 C++ `AudioFocusDelegateAndroid`：延迟到可闻、状态转发与 `OnSuspend`/`OnResume` `[S]`

文件：`content/browser/media/session/audio_focus_delegate_android.cc`（共 148 行）。

**延迟到可闻机制（18–24、39–63 行）：**

```cpp
AudioFocusDelegateAndroid::AudioFocusDelegateAndroid(MediaSessionImpl* media_session)
    : media_session_(media_session) {
  if (base::FeatureList::IsEnabled(media::kDeferAudioFocusUntilAudible)) {
    Observe(media_session_->web_contents()); // 监听 WebContents 的可闻状态变化
  }
}
```

```cpp
AudioFocusDelegate::AudioFocusResult
AudioFocusDelegateAndroid::RequestAudioFocus(
    media_session::mojom::AudioFocusType audio_focus_type) {
  if (!base::FeatureList::IsEnabled(media::kRequestSystemAudioFocus)) {
    return AudioFocusDelegate::AudioFocusResult::kSuccess; // 注意：feature 关掉时假装成功，但根本没向系统申请焦点！
  }

  if (base::FeatureList::IsEnabled(media::kDeferAudioFocusUntilAudible) &&
      audio_focus_type == media_session::mojom::AudioFocusType::kGain &&
      !media_session_->web_contents()->IsCurrentlyAudible()) {
    is_deferred_gain_pending_ = true;
    return AudioFocusDelegate::AudioFocusResult::kDelayed;  // 浏览器自己推迟，还没发系统请求
  }

  is_deferred_gain_pending_ = false;
  // 真正通过 JNI 调用 Java AudioFocusDelegate.requestAudioFocus(...)
  bool success = j_media_session_delegate_->requestAudioFocus(
      env, audio_focus_type == media_session::mojom::AudioFocusType::kGainTransientMayDuck);
  return success ? AudioFocusDelegate::AudioFocusResult::kSuccess
                 : AudioFocusDelegate::AudioFocusResult::kFailed;
}
```

**可闻时补发焦点申请（126–135 行）：**

```cpp
void AudioFocusDelegateAndroid::OnAudioStateChanged(bool is_audible) {
  if (!is_deferred_gain_pending_ || !is_audible) {
    return;
  }
  constexpr auto type = media_session::mojom::AudioFocusType::kGain;
  auto result = RequestAudioFocus(type);
  media_session_->FinishSystemAudioFocusRequest(
      type, result != AudioFocusResult::kFailed);
}
```

时序含义（Bug #1 的时序触发器）：
- 用户点播放 → `<audio>.play()` → `MediaSessionImpl` 请求 `kGain` → 因缓冲/解码尚未可闻（`IsCurrentlyAudible()` 为 false）→ `is_deferred_gain_pending_ = true`，**此时 Android 系统的 `mFocusStack` 里还没有 WebView 的条目**！
- 与此同时，旧 `MtMediaService` 在 `playSong` 或状态同步时早已向 Android 申请了焦点（如果旧代码在启动/切歌阶段申请）并占据栈顶。
- 过了若干毫秒/秒，网络缓冲够了解码出声音，`WebContents` 变为 `IsCurrentlyAudible() == true` → 触发 `OnAudioStateChanged(true)` → **WebView 此刻才突然向系统发 `requestAudioFocus(kGain)`** → 把原本栈顶的原生 `MT#1` 顶掉 → 原生收到 `AUDIOFOCUS_LOSS` → 原生回调 `sendToJs("pause")` 杀掉刚播了几秒的 `<audio>`。
- 同理，如果原生又 `abandon` 把焦点顺延给 WebView，`WebView` 收到 `GAIN` 触发 `OnResume` 自动续播，原生再因为某个状态同步又 `requestAudioFocus` 顶回去——形成 **ping-pong 互踢循环**。

**`AbandonAudioFocus`、`GetCurrentFocusType`、`OnSuspend`、`OnResume`（65–116 行）逐字核对：**

```cpp
void AudioFocusDelegateAndroid::AbandonAudioFocus() {
  JNIEnv* env = jni_zero::AttachCurrentThread();
  CHECK(env, base::NotFatalUntil::M160);
  is_deferred_gain_pending_ = false;
  j_media_session_delegate_->abandonAudioFocus(env); // 注意：没有改 media_session_ 的 audio_focus_state_！
}

void AudioFocusDelegateAndroid::OnSuspend() {
  if (!media_session_->IsActive()) {
    return;
  }
  media_session_->Suspend(MediaSession::SuspendType::kSystem);
  suspended_for_focus_loss_ = media_session_->IsSuspended();
}

void AudioFocusDelegateAndroid::OnResume() {
  if (!media_session_->IsSuspended()) {
    return;
  }
  // Only resume media that OnSuspend() paused for an audio focus loss.
  if (!suspended_for_focus_loss_ &&
      base::FeatureList::IsEnabled(media::kFocusGainResumesOnlyFocusLossPauses)) {
    return;
  }
  media_session_->Resume(MediaSession::SuspendType::kSystem);
}

void AudioFocusDelegateAndroid::MediaSessionInfoChanged(
    const media_session::mojom::MediaSessionInfoPtr&) {
  if (!media_session_->IsSuspended()) {
    suspended_for_focus_loss_ = false;
  }
}
```

**从上面源码得出的两条重要结论：**
1. **`suspended_for_focus_loss_` 标志保证“只恢复因焦点丢失而暂停的歌，不抢用户手动暂停的歌”**：
   - 用户手动暂停 `<audio>` 时，`MediaSessionImpl` 走的是用户/UI 暂停（非 `OnSuspend` 系统焦点暂停），`suspended_for_focus_loss_` 为 `false`（或 `MediaSessionInfoChanged` 在 `!IsSuspended()` 时重置它）；之后系统发来 `GAIN` 时，`OnResume` 检查 `!suspended_for_focus_loss_ && kFocusGainResumesOnlyFocusLossPauses` 直接 `return`——**不会把用户手动暂停的歌偷跑起来**！
   - 相比之下，旧 Kotlin 的 `resumeOnFocusGain` 只有布尔值、在 `DELAYED` 或 `LOSS_TRANSIENT` 里粗暴按 `state.playing` 赋值，根本无法区分“系统暂停”和“用户主动暂停”，所以出现锁解除后**未经点击自动偷跑**。
2. **真实 WebView 收到 `AUDIOFOCUS_LOSS` 时，`Suspend(kSystem)` 一定会执行（不会因 abandon 而短路）**：
   - Java `LOSS` 分支顺序是 `abandonAudioFocus()`（C++ `AbandonAudioFocus` 只清 `is_deferred_gain_pending_` 并调 Java `abandonAudioFocusRequest`，**不改 `media_session_->audio_focus_state_`**）→ 紧接着 JNI 调 `onSuspend`；
   - 进入 `OnSuspend` 时，`media_session_->audio_focus_state_` 仍然是 `ACTIVE`（上次申请成功时设置的，见 3.2.4）→ `if (!media_session_->IsActive()) return;` **不会 return** → 继续执行 `Suspend(kSystem)` 停 `<audio>` 并置 `suspended_for_focus_loss_ = true`！
   - 这一点也指出了本次仿真模型的一个**已知简化偏差**（详见 4.8.2）：测试模型 `ChromiumWvModel` 在模拟 abandon 时把内部 `audioFocusState` 提前置成了 `INACTIVE`，导致模型日志里出现了 `[WvCC.OnSuspend] IsActive=false` 短路；**真实 Chromium 源码里 `LOSS` 分支的 `OnSuspend` 不会短路**，真机上 `<audio>` 会同时受到「原生 `sendToJs("pause")`」和「WebView 自身 `Suspend(kSystem)`」两条暂停冲击。但这不影响根因判断与修法——两者都由双焦点互踢引起，原生退出焦点后两条一起消失。

#### 3.2.4 C++ `MediaSessionImpl`：`IsActive`/`IsSuspended` 与 `kSystem`/`kUI` 路由分流 `[S]`

文件：`content/browser/media/session/media_session_impl.cc`（共 2532 行）。

**`IsActive` / `IsSuspended`（925–931 行）与 `RequestSystemAudioFocus`（1085–1107 行）：**

```cpp
bool MediaSessionImpl::IsActive() const {
  return audio_focus_state_ == State::ACTIVE;
}
bool MediaSessionImpl::IsSuspended() const {
  return audio_focus_state_ == State::SUSPENDED;
}
```

```cpp
AudioFocusDelegate::AudioFocusResult MediaSessionImpl::RequestSystemAudioFocus(
    AudioFocusType audio_focus_type) {
  should_unduck_on_focus_gained_ = true;

  AudioFocusDelegate::AudioFocusResult result =
      delegate_->RequestAudioFocus(audio_focus_type);
  desired_audio_focus_type_ = audio_focus_type;

  bool success = result != AudioFocusDelegate::AudioFocusResult::kFailed;
  SetAudioFocusState(success ? State::ACTIVE : State::INACTIVE);

  // If we are delayed then we should return now and wait for the response from
  // the audio focus delegate.
  if (result == AudioFocusDelegate::AudioFocusResult::kDelayed)
    return result;

  OnSystemAudioFocusRequested(success);
  return result;
}
```

关键推论：
- **`MediaSessionImpl::IsActive()` 读的是 C++ 内部枚举 `audio_focus_state_`，跟网页 JS 的 `navigator.mediaSession.playbackState` 毫无关系。** 再次证明 `disableWebMediaSessionForNative()` 设 `playbackState = 'none'` 对系统焦点毫无影响。
- 在 `kDeferAudioFocusUntilAudible` 延迟窗口里，`RequestAudioFocus` 返回 `kDelayed`（≠ `kFailed`），所以 **`SetAudioFocusState(State::ACTIVE)` 已经把 `audio_focus_state_` 置为 `ACTIVE` 了**，然后 `if (result == kDelayed) return` 提前返回（**不执行 `OnSystemAudioFocusRequested` 回调**）。
  - 这解释了为什么仿真日志里在 `<audio>` 延迟可闻等待阶段能看到 `audioFocusState=ACTIVE deferred=true`——**C++ 状态机已经处于 `ACTIVE`，只是 Android 系统的焦点请求被 C++ 扣着还没发出去**！
- 一旦 `result != kDelayed`（真正向 Java 请求了，Java 返回 `true` 使 result 为 `kSuccess`），就会调 `OnSystemAudioFocusRequested(success)` 通知会话恢复/继续。

**`Suspend` / `Resume` 的 `kUI` vs `kSystem` 分流（724–773 行）：**

```cpp
void MediaSessionImpl::Resume(SuspendType suspend_type) {
  // If the site has registered an action handler for play, we should pass it to
  // the site and let them handle it.
  if (suspend_type == SuspendType::kUI &&
      ShouldRouteAction(media_session::mojom::MediaSessionAction::kPlay)) {
    DidReceiveAction(media_session::mojom::MediaSessionAction::kPlay);
    return;
  }

  if (suspend_type != SuspendType::kSystem) {
    // 非 kSystem 的恢复要重新 RequestSystemAudioFocus ...
    AudioFocusDelegate::AudioFocusResult result =
        RequestSystemAudioFocus(desired_audio_focus_type_);
    SetAudioFocusState(result != AudioFocusDelegate::AudioFocusResult::kFailed
                           ? State::ACTIVE : State::INACTIVE);
    if (audio_focus_state_ != State::ACTIVE)
      return;
  } else {
    // System resume implies that we have the focus and should start playing if
    // the system was what suspended us. Otherwise, we're suspended.
    SetAudioFocusState((suspend_type_ == SuspendType::kSystem)
                           ? State::ACTIVE
                           : State::SUSPENDED);
  }
  OnResumeInternal(suspend_type);
}

void MediaSessionImpl::Suspend(SuspendType suspend_type) {
  if (!IsActive())
    return;

  if (suspend_type == SuspendType::kUI) {
    // 只有 kUI（用户界面/锁屏 UI action 路由路径）才检查 action handler：
    if (ShouldRouteAction(media_session::mojom::MediaSessionAction::kPause)) {
      DidReceiveAction(media_session::mojom::MediaSessionAction::kPause);
      return;
    }
  }
  OnSuspendInternal(suspend_type, State::SUSPENDED);
}
```

核心结论：
1. `SuspendType::kSystem` 的暂停**只检查 `IsActive()`（`audio_focus_state_ == ACTIVE`），然后直接 `OnSuspendInternal` 暂停底层播放器**；`ShouldRouteAction(kPause)` 只在 `SuspendType::kUI` 分支里才调用。所以**清空 JS `mediaSession` 的 pause handler 拦不住系统焦点暂停**。
2. `SuspendType::kSystem` 的恢复（`Resume(kSystem)`）走 `else` 分支：若 `suspend_type_ == SuspendType::kSystem` 则把 `audio_focus_state_` 直接设回 `ACTIVE` 并调 `OnResumeInternal` 恢复底层播放器——**无需网页 JS 再调一次 `audio.play()`，也无需重新走一次 `requestAudioFocus`**（系统 `GAIN` 已经代表焦点回来了）。这正是修复后 T3 测试中“**测试脚本没有新的 `audio.play()` 调用栈记录，但 `<audio>` 自己恢复播放了**”的确切成因！
3. 暂停的 `<audio>` 进入 paused 状态后，DOM 会触发 `'pause'` 事件 → 前端 `audio.onpause`（1957 行）执行 `syncNativeMedia(true)` → 原生 `MtMediaService` 在极短时间内收到 `playing:false` 回流并启动 3s 降级。**因此把焦点交给 WebView 后，原生服务与 `<audio>` 的暂停状态仍然严丝合缝，不会脱节。**

#### 3.2.5 三个关键 Chromium 特性开关的默认值与 WebView 覆写核查 `[S]`

在 `media/base/media_switches.cc` 中核对到以下三个特性均为 **默认开启（`FEATURE_ENABLED_BY_DEFAULT`）**：
1. `kRequestSystemAudioFocus`：`BASE_FEATURE(kRequestSystemAudioFocus, base::FEATURE_ENABLED_BY_DEFAULT);`（`media_switches.cc` base64 解码后文本 L1383；总开关；关闭后 C++ `RequestAudioFocus` 第 42–44 行直接返回 `kSuccess` 而不碰系统焦点）。
2. `kDeferAudioFocusUntilAudible`：在 Android 构建宏（`BUILDFLAG(IS_ANDROID)`）下为 `FEATURE_ENABLED_BY_DEFAULT`（`media_switches.cc` 解码后 L471–478）（延迟到 `IsCurrentlyAudible()` 才发系统焦点）。
3. `kFocusGainResumesOnlyFocusLossPauses`：`FEATURE_ENABLED_BY_DEFAULT`（解码后 L1307–1308；只在 `suspended_for_focus_loss_` 为 true 时响应 `OnResume` 自动恢复，防抢用户手动暂停）。

WebView 是否覆写关闭它们：
- 在 Chromium GitHub 镜像的 `android_webview/` 目录下检索这三个特性名（`aw_features.cc` / `aw_field_trials.cc` 相关代码搜索）返回 **`total_count: 0`**（无 WebView 专属特性表覆写记录）。
- **边界提醒 `[U]`**：代码搜索结果是特定时间点的 `main` 快照；用户手机上的 **Android System WebView 版本由系统 WebView 应用 / Chrome 版本决定**（HyperOS 用户可能长期不更新 System WebView，运行较旧版本）。不同 WebView 大版本对 `timeupdate` 节流、可闻判定和 `audio_focus_state` 初始化细节可能略有差异，但上述三个机制在近年 Chromium 中一致默认开启。另，网页代码无法通过 URL flag 可靠关闭 WebView 宿主的 `kRequestSystemAudioFocus`，所以**“让 WebView 不申请焦点、改由原生独占”在纯前端/Tauri 架构下没有干净可靠的开关**——这是本次选型“原生退出、WebView 独占”的决定性理由之一。

---

## 4. 致命 Bug #1 档案：每首歌播到第 4 秒自动暂停、点播放难恢复

### 4.1 用户现象与排查约束

- **真机现象**：用户陛下在 Android 设备（主力机小米 12S / HyperOS）实测反馈：**几乎每一首歌都整齐地播到第 4 秒（时间行显示 `0:04`）就自动暂停；再点播放键还不一定能重新播放**。
- **用户指定排查方向**：① 前端 4 秒进度同步节流 `syncMediaPos` 与原生桥状态回写是否把 `playing` 写反/触发 `pause`；② `MtMediaService` 音频焦点申请与 `abandon` 时机是否自抢自弃导致系统停播；③ 3 秒降级定时器是否在播放中误触发；④ `MediaSession` 回调与前端 `toggle` 的竞态。
- **边界约束**：只改 Android（以及三端同步必需的前端逻辑，Windows 布局不动），不升版不推送（后续推送与版本号由 Muse 按陛下指令统一处理）；必须先给根源证据（代码路径 + 时序）再修，并用 JVM/页面测试复现第 4 秒场景验证。

### 4.2 修复前旧 `MtMediaService.kt` 焦点代码原文（铁证，已从会话轨迹 index 461 逐字回提）

旧版服务中参与 Bug #1 的三段关键代码如下（行号为当时旧文件行号，当前定稿已删除）：

**1. 旧 `applyState` 稳态播放分支（旧 333–351 行）——每次非强制节流包到达都会重新申请焦点：**

```kotlin
if (s.playing) {
  handler.removeCallbacks(downgradeRunnable)
  if (!prevPlaying) sendToJs("unduck", 0.0)
  if (!prevPlaying || !isInForeground) enterForeground() else {
    acquireWakeLock()
    requestAudioFocus()   // 旧 343 行：只要 isInForeground && prevPlaying（稳态续播），每次 applyState 都调！
  }
} else { ... scheduleDowngrade() ... }
```

**2. 旧 `requestAudioFocus()`（旧 460–485 行）——`DELAYED` 直接发 `pause` 杀歌：**

```kotlin
val req = audioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
  .setAudioAttributes(buildAudioAttributes())
  .setAcceptsDelayedFocusGain(true)      // 旧 466 行：带 AUDIOFOCUS_FLAG_DELAY_OK，遇到锁定焦点会返回 DELAYED
  .setOnAudioFocusChangeListener(focusListener, handler)
  .build().also { audioFocusRequest = it }
val res = am.requestAudioFocus(req)
when (res) {
  AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> audioFocusHeld = true
  AudioManager.AUDIOFOCUS_REQUEST_DELAYED -> {
    audioFocusHeld = false
    resumeOnFocusGain = true
    sendToJs("pause", 0.0)               // 旧 476 行：DELAYED 立即把正在播放的 <audio> 暂停！
  }
  else -> { /* 请求失败不主动打断 Web 播放，保持降级容错 */ }
}
```

**3. 旧 `focusListener`（旧 501–532 行）——反向把焦点回调转成对 `<audio>` 的 `play`/`pause`：**

- `AUDIOFOCUS_GAIN`：`audioFocusHeld = true`、发 `unduck`；**若 `resumeOnFocusGain` 为 true 则清 false 并调 `userPlay()`（主动向 JS 发 `sendToJs("play")` 恢复播放）**。
- `AUDIOFOCUS_LOSS`（509–518 行）：`audioFocusHeld = false; resumeOnFocusGain = false`（**把自动恢复标志清零**）、`state = state.copy(playing = false)`、刷新 MediaSession/通知、`scheduleDowngrade()`、**`sendToJs("pause", 0.0)`**。
- `AUDIOFOCUS_LOSS_TRANSIENT`（519–527 行）：`resumeOnFocusGain = state.playing`、置 `playing = false`、刷新、`scheduleDowngrade()`、**`sendToJs("pause", 0.0)`**。
- `AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK`：`sendToJs("duck")`（前端音量降到 25%，与 WebView 自身的 duck 叠加）。

> 对照 3.2.2 节的 Chromium 标准行为，旧 Kotlin 同时踩了四个雷：
> ① 在同一进程另立 `clientId` 与 WebView `AudioFocusDelegate` 抢焦点（违反单焦点主原则）；
> ② 把系统 `DELAYED` 当成“立即暂停播放”（Chromium 是返回 `true` 继续播）；
> ③ 在 `LOSS`/`LOSS_TRANSIENT` 里自己 `sendToJs("pause")`，与 WebView `AudioFocusDelegate` 自己的 `Suspend(kSystem)` 重复且互相干扰状态；
> ④ 自己维护一套粗糙的 `resumeOnFocusGain` 自动恢复标志（`LOSS` 清 false、`DELAYED` 设 true），导致“该恢复时不恢复、不该偷跑时偷跑”。此外旧代码若在某些路径调 `abandonAudioFocus()` 把栈顶焦点交还，按 AOSP `removeFocusStackEntry(signal=true)` 会把焦点顺延给栈里的 WebView，进一步加剧乒乓互踢。

### 4.3 嫌疑清单逐项排查结论（完整记录假设 → 方法 → 结论）

> **历史行号与早期公式说明**：本节 S1–S13 表格内出现的代码行号（如 `syncMediaPos` 1967–1974、`playBtn.onclick` 1799–1806）保留 **Bug #1 首轮排查时旧快照** 的原始数值，仅用于还原当次排查证据；当前定稿对应行号见 §2.3–§2.6。S1 中「`playing` 取值恒为 `!audio.paused && !audio.ended`」亦为当时初版公式——自 r3 起 `syncNativeMedia` 的 `playing` 已改为 `!!(!audio.paused && !audio.ended && !audio.error)`（当前 `:1291`）。

排查时先用静态检索列全了 `index.html` 里所有 `audio.pause()` 调用点、`setTimeout` 定时器常量、`src-tauri/src/lib.rs`（Rust 层，无 4s 暂停逻辑）以及 Kotlin 服务全部定时器（只有 `3000ms` 降级与 `25000ms` 切歌超时），再逐项做闭环实验验证：

| 编号 | 嫌疑假设 | 排查方法与证据 | 结论 |
| --- | --- | --- | --- |
| S1 | **前端 `syncMediaPos` 节流把 `playing` 写反，回写触发 `pause`** | 核查 `syncMediaPos`（1968–1975 行）与 `syncNativeMedia`（1266–1286）：首轮排查时 `playing` 取值恒为 `!audio.paused && !audio.ended`（当时不会写反；r3 起为覆盖 `audio.error` 终态已补 `!audio.error`，当前在 `:1291`）；`syncMediaPos` 只调 `syncNativeMedia(false)` 发单向 JSON，原生回写走 `__mtNativeMedia` 而非直接改 `playing` 变量 | **排除“写反 `playing`”**。但确认 **4000ms 节流 + `ontimeupdate` 整秒触发**决定了首笔非强制 `playing:true` 包在 `ct≈4.0–4.2s` 到达原生，是触发旧 `applyState` 稳态 `requestAudioFocus()` 的**时间引信** |
| S2 | **纯前端 + 原生服务闭环（无第二焦点请求者）自己会在第 4 秒暂停** | 跑 `no-wv-focus` 对照实验（关闭测试模型里 WebView 焦点事件参与，`emitChromiumPlayerEvents:false` / 不驱动 WV 焦点请求）：`last-no-wv-focus.json` 实测 `<audio>` 从 `ct=0` 连播到 **`ct=10.522s, paused=false`**，全程除 `playSong` 换歌 `pause()`（`ct=0`）外**零 `pause` 事件**，第 4 秒节流包到达时原生 `requestAudioFocus` 幂等 `GRANTED (already top, no-op)` | **排除原生服务单独作用导致 4s 停播**。证明停播**必须有第二个焦点客户端参与** |
| S3 | **3 秒降级定时器（`PAUSE_DOWNGRADE_MS = 3000`）在播放中误触发导致暂停** | 读 `downgradeRunnable`（175–188 行）与旧版同类代码：它检查 `!state.playing && !inTrackTransition` 才执行，动作只有 `stopForeground(DETACH)` + `releaseWakeLock()` + 刷通知，**从不发 `sendToJs("pause")`、从不碰 `<audio>`** | **排除 3s 降级定时器直接暂停音频**。它的副作用仅是让服务掉出前台（影响后台保活与再次 `startForeground` 权限），不影响正在响的 `<audio>` 本身 |
| S4 | **`/api/song/url` 音源在 4 秒 EOF 断流触发 `onended` 或自动切歌暂停** | 核查 `api/song/url.js`（eapi `player/url/v1` 返回 CDN 直链）与 `lib/netease.js`；未登录无 cookie 时上游常返回 `url:null`，但那是起播前就没 URL、走 toast 报错，不是播到第 4 秒整齐停；本地闭环实验正常音源连播 10.5s 无 `ended`/`error` | **排除普遍性的流 4 秒 EOF**。`audio.onended` 是播完（测试源 `dur=60s`）才触发且会 `step(1)` 切下一首；`audio.onerror` 会 toast 并跳下一首，都不会表现为“原地停在 `0:04` 且按钮变暂停态” |
| S5 | **Rust 层（Tauri `lib.rs`）或原生侧隐藏 4 秒定时器** | 检索 `src-tauri/src/lib.rs` 与 Kotlin 全部 `postDelayed`/`setTimeout` 常量；核对 AOSP `MediaFocusControl`、`AudioManager` 所有超时（250ms 外部策略、100ms 响铃静音相关配置、设备连接超时回调等） | **排除存在任何 4 秒系统/底层定时器**。“4 秒”是前端节流/可闻延迟投射到播放头上的表现 |
| S6 | **同进程原生焦点与 WebView 焦点双 `clientId` 互抢（焦点申请/放弃自抢自弃变体）** | 读 `AudioManager.getIdForAudioFocusListener` 源码证实 listener 不同则 `clientId` 不同；`FocusRequester` 证实同 UID 互抢立即派发；在模型中让真实编译的 `MtMediaService.kt` 与按 Chromium 源码实现的 `ChromiumWvModel` 同时在场，观察 `mFocusStack` 与 `audioEvents` | **确认为根本总根源**。原生与 WebView 是同一 UID 下的两个独立焦点客户端，互抢直接毫秒级互踢 |
| S7 | **焦点锁场景下 `DELAYED` 分支误杀正在播放的歌（链路乙）** | T1 场景模拟第 3.3s 锁定焦点、观察第 4s 节流包到达后的完整 trace（见 4.4.1） | **确认根因链路乙实锤**：第 4 秒节流包触发 `requestAudioFocus` → `DELAYED` → 1ms 后原生 `sendToJs pause` → `ct=4.053s` 停；解锁后未经点击自动偷跑 |
| S8 | **无锁场景下 WebView 延迟可闻焦点请求顶掉原生（`LOSS` 互踢，链路甲）** | T2 场景 `audibleDelayMs:4400`（模拟网络缓冲+解码到可闻需 4.4s），观察焦点栈与 `<audio>`（见 4.4.2） | **确认根因链路甲实锤**：`audible->true` 后 WebView 发焦点请求顶掉 `MT#1` → 原生收到 `LOSS` 发 `pause` → `ct=4.255s` 停（屏幕显示 `0:04`） |
| S9 | **`LOSS` 清 `resumeOnFocusGain` 与异步 `sendToJs` 交错导致“点播放难恢复”** | T3、T4 实测外部焦点/手动恢复矩阵（见 4.4.3、4.4.4） | **确认**。`LOSS` 清掉恢复标志；`evaluateJavascript`/测试轮询队列里的迟到 `pause` 在 `play()` 后几十至几百毫秒到达杀掉新播放；T4 中 5 次手动恢复分别在 **186.8ms、182.7ms、188.0ms、171.5ms、200.8ms** 后被 `__mtNativeMedia` 的 `pause()` 杀掉 |
| S10 | **`SWITCH` 切歌动画锁卡死，导致 `playBtn.onclick` 永久 `return` 点不动** | 读 `SWITCH.go`/`finish`/`onHide`（1705–1736）与 `playBtn.onclick`（1799–1806）：动画总长 `T.total = 1140ms`，正常 `done()` 后会调 `playSong`；切后台 `onHide` 会立即 `finish()` 落位；`playClickBlockUntil` 拖拽屏蔽为 `performance.now() + 500` 自动过期 | **部分相关，但只是次要辅助因素，不是 4s 停播根源**。在动画进行的 1.14s 内点播放键确实会被 1802 行 `SWITCH.running()` 忽略；拖拽后 500ms 内首击被吞。但都**最多影响 ~0.1–1.1s 的单次点击，无法造成“每首歌播到第 4 秒停”**，也不会永久锁死。本轮未改动 `SWITCH` 结构 |
| S11 | **Web `navigator.mediaSession` 与原生 MediaSession 双卡片抢按键导致暂停** | 核查 `disableWebMediaSessionForNative()`（1251–1260、1336）与 `setSongUI` 的 `!hasNativeMedia()` 条件（1358 行）；仿真 `state` 中 `mediaSessionPlaybackState` 实测恒为 **`"none"`** | **排除 JS Web MediaSession 卡片干扰**。但 Chromium content 层 `MediaSessionImpl` 依然活跃申请焦点（不受它控制），这正是容易让人误判“我已经关了 Web mediaSession 为什么 WebView 还在抢焦点”的盲区 |
| S12 | **外部短暂焦点（`LOSS_TRANSIENT`）结束后超 3s 无法自动续播（WorkBuddy 第 3 项）** | T3 场景在修复前注入外部 `gain=2` 请求（t≈2.52s）与 `abandon`（t≈6.54s） | **确认**：修复前歌在 t≈0.99s、`ct=0.017s` 就被互踢 `LOSS` 杀掉（`LOSS` 清了 `resumeOnFocusGain`），根本等不到外部焦点结束；即使单独看 `LOSS_TRANSIENT`，旧代码 3s 降级及后续混入 `LOSS` 清标志也会破坏续播 |
| S13 | **慢网切歌间隙超 3s 服务降级，后台切歌恢复失败 / `startForeground` 受限** | T5 场景模拟慢网取 URL（切歌窗口拉长到数秒），跟踪 `statusSamples` 中 `fg` 字段与起播后 `ct` | **确认伴随问题并同修**：修复前歌 1 在 `ct=0.124s` 就被焦点互踢杀掉，`statusSamples` 在切歌窗口 `t=7140..8331`（约 1.19s）出现 **5 个连续 `fg=false` 采样点**（服务掉出前台）；歌 2 慢网加载完 `play()` 后在 `ct=0.127s` 又被 `__mtNativeMedia` pause 杀掉，终态 `paused=true, ct=0.128s` |

### 4.4 两条核心根因链路的精确时序（来自 `results-pre.json` 真实记录）

> 说明：下面事件里 `AUD t=` 是测试页面内的相对毫秒时间戳（从页面开始记录起算），`TL t=` 是 JVM 仿真服务 `timeline` 的绝对毫秒时间戳，两套时钟各自单调递增，分析时看**同一套时钟内的差值**即可。栈中文件行号 `1302`、`1410`、`1712` 是**修复前旧快照 `index.html`** 的行号；`post3`/`extra` 栈里的 `1310`、`1418`、`1720`、`1806` 则与当前磁盘定稿文件行号**完全一致**（对应关系：`1302→1310` `case 'pause'` 的 `audio.pause()`，`1409→1417` `playSong` 的 `audio.pause()`，`1711→1719` `SWITCH.go` 的 `audio.pause()`）。测试夹具在页面端用 `pollLoop` 轮询本地 `BridgeServer` 拉取原生命令并调用 `window.__mtNativeMedia`（模拟生产环境的 `wv.evaluateJavascript` 异步投递），所以栈底出现 `pollLoop` 属测试夹具实现细节，不是 App 生产代码。

#### 4.4.1 链路乙：焦点锁 + 第 4 秒节流包触发 `DELAYED` 自杀（场景 T1 `T1_throttle4s_DELAYED`）

```text
（页面相对时钟 AUD）            （JVM trace 绝对时钟 TL）
t=23.2    playSong 换歌 pause()（ct=0，预期行为）
t=159.1   首次 play()，ct=0
t=224.1   <audio> 触发 play 事件，进入播放
t=1219.5  audible->true（模型判定可闻，ct≈0）
          TL t=344746  [AM] 原生 requestAudioFocus client=MT#1 gain=1 flags=0x1（DELAY_OK）→ GRANTED，占栈顶
          TL t=347791  [AM] === setFocusLocked(true) ===（t_rel≈3.3s，模拟通话/响铃/LOCK 锁定焦点栈）
          TL t=349904  [AM] requestAudioFocus client=MT#1（第 4 秒节流包到达 applyState 稳态分支触发）
          TL t=349905  [AM]   -> DELAYED (queued)（焦点被锁，只能排队）
          TL t=349905  [N2J] sendToJs pause arg=0.0（旧 Kotlin DELAYED 分支直接发暂停！）
t=5435.6  audio.pause()  ct=4.053s   ← 第 1 次非预期暂停！调用栈：window.__mtNativeMedia:1302
t=5436.6  DOM pause 事件  ct=4.053s
t=5775.3  audible->false（暂停后变为不可闻）

—— 第 1 次手动点播放恢复（被秒吞）——
t=6681.3  play()  ct=4.053（用户点击后触发 audio.play()）
t=6682.6  DOM play/playing（恢复播放仅 1.3ms 后即发出 playing，ct=4.11）
          TL t=351155  [AM] requestAudioFocus client=MT#1 → DELAYED (queued)
          TL t=351156  [N2J] sendToJs unduck + sendToJs pause（锁没解除，起播回流又触发 requestAudioFocus → DELAYED → pause）
t=6688.4  audio.pause()  ct=4.11   ← 距 play() 仅 7.1ms（距 playing 事件 5.8ms）再次被杀！栈：__mtNativeMedia

—— 第 2 次手动点播放恢复（又被秒吞）——
t=8084.6  play()  ct=4.11
t=8086.2  DOM play/playing
          TL t=352560  [AM] requestAudioFocus client=MT#1 → DELAYED (queued) → sendToJs pause
t=8094.1  audio.pause()  ct=4.11   ← 距 play() 仅 9.5ms（距 playing 7.9ms）再次被杀！栈：__mtNativeMedia

—— 外部焦点锁解除（用户没点播放，却自动偷跑！）——
          TL t=352978  [AM] === setFocusLocked(false) ===
          TL t=352979  [AM] dispatch focusChange=1 -> client=MT#1（延迟队列里的 MT#1 转正收到 AUDIOFOCUS_GAIN）
          TL t=352980  [N2J] sendToJs play arg=0.0（旧 focusListener GAIN 分支见 resumeOnFocusGain==true → userPlay()）
t=8512.5  play()  ct=4.11   ← 用户未点击，播放器自己偷跑起来
终态      ct=7.58s, paused=false（在偷跑状态下持续到测试结束）
```

#### 4.4.2 链路甲：无锁场景下 WebView 延迟可闻补申请焦点顶掉原生（场景 T2 `T2_dual_focus_pingpong`）

`audibleDelayMs: 4400`（模拟从起播到真正可闻延迟约 4.4 秒）：

```text
          TL t=345246  [WV] [WvCC.RequestAudioFocus] DEFERRED until audible（kDeferAudioFocusUntilAudible 拦截）
          TL t=345246  [WV] [WvCC.AddPlayer] normalPlayers=1 audioFocusState=ACTIVE deferred=true
                        （对应 3.2.4 源码：SetAudioFocusState(ACTIVE) 已执行，但系统焦点请求暂缓发出）
          TL t=345247  [AM] requestAudioFocus client=MT#1 → GRANTED（原生抢在 WebView 前拿到系统焦点栈顶）
（页面 AUD）
t=151.6   <audio> play() → t=250.5 DOM play → 正常往前播
          TL t=345401 / 345448  原生收到早期同步包重复 requestAudioFocus → GRANTED (already top, no-op)
          TL t=350124  [AM] 第 4 秒节流包到达！原生 requestAudioFocus client=MT#1
          TL t=350124  [AM]   -> GRANTED (already top, no-op)  ← 铁证：4 秒节流包本身在无锁时完全无害、没有暂停！
          TL t=350282  [AM] requestAudioFocus client=WV#2 gain=1 flags=0x1（延迟可闻到期，WV 才真正向系统申请焦点）
          TL t=350282  [WV] [WvCC.OnAudioStateChanged] is_audible=true deferredPending=true
          TL t=350282  [AM] dispatch focusChange=-1 -> client=MT#1（同 UID 不走框架淡出，直接把 AUDIOFOCUS_LOSS=-1 发给原生）
          TL t=350283  [N2J] sendToJs pause arg=0.0（仅 1ms 后，旧原生 LOSS 分支回手杀 <audio>！）
t=5467.7  audible->true ct=4.247s（<audio> 此时刚被判定可闻！）
t=5475.9  audio.pause() ct=4.255s  ← 从可闻到被杀仅 8.2ms！UI 时间行 Math.floor(4.255) 显示为「0:04」！
                                    栈：window.__mtNativeMedia (/index.html:1302:58)
t=5476.8  DOM pause 事件 ct=4.255s
t=5826.8  audible->false ct=4.255s

—— 后续互踢与“点播放变成暂停”的混乱状态 ——
t=6701.4  用户第 1 次点恢复 → play() → t=6702.9 play/playing（ct=4.319）
          TL t=351517  [AM] 原生又 requestAudioFocus client=MT#1 → dispatch focusChange=-1 -> client=WV#2（反顶 WebView）
          TL t=351517  [AM] WV 收到 LOSS 执行 abandonAudioFocusRequest client=WV#2
          TL t=351518  [WV] 模型中 WV 因 abandon 后又进入 DEFERRED until audible 待可闻申请
t=8527.2  用户第 2 次点播放键：此时 <audio> 因焦点顺延/恢复正处于在播状态，
          点击命中 playBtn 暂停分支：pause() 栈顶是 $.onclick (/index.html:1798:78)（首轮旧快照 1806 行按钮暂停分支；当前定稿对应 `:1842`）！
          → t=8528.1 DOM pause，最终停在 ct=6.104s, paused=false→true（终态 paused=true, fg=false）。
```

**这条 trace 同时揭示了两个用户体感的来源：**
1. **为什么停在 `0:04`**：`<audio>` 真正可闻的时刻就在 `ct≈4.25s`，而旧原生在此之前一直占着焦点；WebView 一旦可闻发请求，**歌刚响出不到 10ms 就被原生 `LOSS` 回调杀掉**，所以用户听到的不是完整的前奏，而是每次都在 `0:04` 刚要出声/刚出声就停！
2. **为什么“再点播放还不一定能重新播放”**：
   - 在链路乙里，锁没解除时点播放 7–9ms 内就被 `DELAYED` 杀回；
   - 在链路甲里，原生与 WebView 互相 `requestAudioFocus` 又互相 `abandon` 顺延焦点，前端 `playing` 状态与原生 `state.playing` 在异步消息队列里来回错位：有时你点下播放时它其实刚被焦点顺延恢复成“在播”，按钮执行了 `audio.pause()` 暂停分支（栈顶 `$.onclick`），把刚偷跑出来的声音又按掉了；有时你刚 `play()` 起来，迟到的原生 `pause` 又在 170–200ms 后把它杀掉。

#### 4.4.3 T3 外部短暂焦点 `LOSS_TRANSIENT`（`results-pre.json` T3 `T3_external_call_transient`）

- 测试参数：`audibleDelayMs: 150`（较快可闻），外部焦点请求 `gain=2`（`AUDIOFOCUS_GAIN_TRANSIENT`，如来电/通知长音）在 `atElapsedSec≈2.52s` 发起，`externalAbandon` 在 `atElapsedSec≈6.54s` 释放（外部焦点持续约 **4.02 秒**，大于 3 秒）。
- **修复前实测**：
  - 歌在起播后根本没活到来电发生：`t=968.3` `audible->true`（`ct≈0`），`t=991.3` 就被互踢 `LOSS` 触发的 `__mtNativeMedia` `pause()` 杀掉（**`ct=0.017s`**；TL `t=345984` `dispatch focusChange=-1 -> MT#1` → `345985` `sendToJs pause`）。注意此刻 `ct` 只有 **0.017s** 是因为 `<audio>` 在缓冲/起播初期还没推进播放头就收到了 C++/原生层面的焦点冲击。
  - `t≈2.52s` 外部焦点到来时：`dispatch focusChange=-2 -> client=WV#2`（外部把 WebView 短暂暂停为 `LOSS_TRANSIENT`），但歌早已经停了。
  - `t≈6.54s` 外部 `abandon` 后：TL 显示焦点顺延 `dispatch focusChange=1 -> client=WV#2`（GAIN 给了 WebView）——**但 `<audio>` 早已因原生 `LOSS` 停掉且原生已 `stopForeground`/降级，页面端没有任何后续恢复，终态停在 `ct=0.017s, paused=true`（`serviceForeground=false`）**。
- 结论：互踢 `LOSS` 提前破坏了 `<audio>` 的播放会话与 `resumeOnFocusGain` 标志，使系统在真正的外部短暂焦点结束后无法自动续播。

#### 4.4.4 T4 多入口手动暂停/恢复矩阵（`results-pre.json` T4 `T4_manual_pause_resume_matrix`）

测试动作序列（`firedLog`）：在 `t≈2.02s` 发 `mediaSession` 暂停/切换、`3.24s` `clickPlay`、`5.62s` `notificationAction`、`6.84s` `notificationAction`、`10.51s` `mediaSession`、`11.72s` `mediaSession`、`15.01s` `mediaSession`、`16.23s` `mediaSession` 等混合操作。

- **修复前实测**：
  - 起播后 `t=220.6` `play()`，刚到 `t=872.3` `audible->true`（`ct=0.007`），`t=885.9` 就被互踢 `LOSS` 通过 `__mtNativeMedia` 杀掉（`ct=0.007`）——**歌甚至没能正常跨过第 1 秒**。
  - 随后记录的 **5 次有效恢复尝试全部在约 0.17–0.20 秒内被再次杀掉**：

    | 恢复 `play()` 时刻 `t` | 下一次 `pause()`（栈 `__mtNativeMedia`）时刻 | 存活间隔 | 被杀时 `ct` |
    | --- | --- | --- | --- |
    | `3224.9` | `3411.7` | **186.8ms** | `0.210s` |
    | `5621.0` | `5803.7` | **182.7ms** | `0.407s` |
    | `6827.4` | `7015.4` | **188.0ms** | `0.589s` |
    | `11711.3` | `11882.8` | **171.5ms** | `0.775s` |
    | `15001.3` | `15202.1` | **200.8ms** | `0.963s` |

    （注：T4 的 `AUD t` 为页面相对时钟，每次恢复后 `audible->true` 都在被杀前几十毫秒出现，例如 `t=3401.9 audible->true` → `t=3411.7 pause()`，说明**用户刚听到不到 10ms 的声音就又停了**——因为 `LOSS` 是由延迟可闻完成后 WV 补请求触发的，可闻与原生杀歌紧密相随。）
  - 终态：`ct=1.151s, paused=true`。全程页面没有任何 JS 报错（`pageErrors=0`）。

#### 4.4.5 T5 慢网切歌间隙（`results-pre.json` T5 `T5_slow_network_next`）

- 测试动作：慢网环境下在 `atElapsedSec≈7s` 触发 `next` 切歌（新 URL 请求人为拉长延迟）。
- **修复前实测**：
  - 歌 1 起播后在 `t=3978.2` 就在 **`ct=0.124s`** 被互踢 `__mtNativeMedia` pause 杀掉（甚至没活到第 1 秒；之后测试在 `7s` 切歌时它本来就停着）。
  - `t=6994.3` `SWITCH.go` 执行切歌 `pause()`（旧行号 `1712`）→ `t=8154.3` `playSong` 换歌 `pause()` → `t=11677.9` 歌 2 `play()`。
  - 服务前台状态采样 `statusSamples`：起播后 `fg=True [3675..7140]`，随后 **掉出前台 `fg=False [7140..8331]`**（跨越了切歌发起与慢网取 URL 窗口），`t=8331` 后才短暂回 `fg=True`。
  - 歌 2 在 `t=11970.9` `audible->true`（`ct=0.12`），仅过 **7.7ms**（`t=11978.6`）就被 `__mtNativeMedia` `pause()` 杀掉（TL `t=357182` `LOSS -> MT#1` → `357183` `sendToJs pause`），**`ct=0.127s`**！终态 `paused=true`。
  - 根因同样是双焦点互踢（歌 2 延迟可闻请求在 `357182` 顶掉 `MT#1`），叠加切歌间隙保护在焦点互踢干扰下出现前台状态空窗。

### 4.5 为什么真机上时间点会“整齐地”落在第 4 秒 `0:04`（综合解释）

综合 2.3 与 4.4 的证据，给用户一个诚实、不含编造的解释：

1. **AOSP / Android / Tauri / 本项目里都不存在“第 4000ms 自动 pause”的定时器**（源码与全文检索均已排除）。
2. 真机屏幕时间行显示 `0:04` 的条件是 **`currentTime`（`ct`）落在 `[4.000, 5.000)` 秒区间**（时间行按 `Math.floor(ct)` 显示整数秒）。以下两条根因链路都能把 `ct` 精确地送进这个区间：
   - **链路乙（若触发时焦点栈被锁）**：非强制节流包受 **4000ms 节流**限制，而起播 `onplay` 时已强制推过一次；`syncMediaPos` 又只在 `ontimeupdate` **跨整秒**时调用。若 `onplay` 时 `ct0` 较小（快网/缓存命中），第 4 秒刚跨过整数 4 的那次 `timeupdate`（约 `ct=4.02–4.2s`）恰好超过 4000ms 节流窗口，成为第一笔成功发出的非强制 `playing:true` 包 → 触发旧原生 `requestAudioFocus()` → 遇锁 `DELAYED` → `sendToJs pause` → **停在 `ct≈4.05s`（T1 实测 `4.053s`）**，每次只要节流参数和起播速度相近，`ct` 落点就非常稳定。
   - **链路甲（无锁，最常见）**：`kDeferAudioFocusUntilAudible` 使 WebView 在**真正可闻**那一刻才向系统发焦点请求并顶掉原生，原生 `LOSS` 立即把 `<audio>` 杀掉。也就是说，**停下的 `ct` 基本等于“WebView 判定 `<audio>` 真正可闻时的播放头位置”**。真机上每次播放的网络取 URL（走本地 `songUrlCache` 或新请求）→ CDN 拉流缓冲 → 音频解码 → Chromium `IsCurrentlyAudible` 状态上报这条管线的耗时相对稳定，叠加起播阶段 `currentTime` 尚未前进太多（部分时间花在 buffering 上），可闻落点就集中在 `ct≈4.0–4.9s`（`0:04`）。T2 用 `audibleDelayMs=4400` 模拟这一管线延迟，直接复现了停在 `ct=4.255s`。
   - 旁证：`T3/T4/T5` 把 `audibleDelayMs` 调成 `150ms` 或网络参数不同时，模型里的非预期暂停落点**立刻跟着变成 `ct=0.007`、`0.017`、`0.124`**，而不再是 4 秒！这从反面证明：**停点位置跟随“延迟可闻时刻 / 节流包到达时刻”，而不是系统写死了一个 4 秒定时器**。
3. **[U] 诚实声明**：真机（小米 12S / HyperOS）上当时具体是链路甲占主导还是链路乙叠加（例如 HyperOS 音效/锁焦点策略介入），**未在真机抓 `adb logcat` 单独区分**。但两者共享同一个根源（原生额外申请焦点并与 WebView 焦点回调互相驱动 `<audio>`），本次修复同时根除了这两条链路。

### 4.6 修复方案选型：为什么必须让 WebView 独占焦点，而不是反过来？

| 候选方案 | 理论做法 | 评估结论（基于第 3 章源码证据） |
| --- | --- | --- |
| 方案 ①：原生独占焦点，禁止 WebView 申请焦点 | 原生 `MtMediaService` 持有 `AudioFocusRequest`，关掉 WebView 焦点 | **不可行/不可靠**：① WebView 的 `AudioFocusDelegate` 在 content C++ 层由 `<audio>` 驱动，清空 JS `navigator.mediaSession`（`disableWebMediaSessionForNative`）关不掉它（3.2.4 `IsActive()` 与 `Suspend(kSystem)` 源码实证）；② `kRequestSystemAudioFocus` 是 Chromium 原生 feature，Tauri 网页与 Kotlin 无可靠公开开关在运行时关闭它，强行改 WebView flag 也管不到用户手机自升级的 System WebView 策略；③ 真关掉系统焦点后，WebView 反而失去系统级来电暂停/恢复的原生保护，所有焦点边缘情况都得自己重写。 |
| 方案 ②：让原生和 WebView 共用同一个 listener / clientId | 把原生 listener 传给 WebView | **做不到**：WebView 的 `AudioFocusDelegate` 是 Chromium content 内部类，其 `mFocusRequest` 的 listener 就是 `AudioFocusDelegate.this`，外部 Kotlin 代码无法替换或注入成同一个 listener 实例。 |
| 方案 ③：保留原生焦点申请，只把 `DELAYED` 和 `LOSS` 分支改聪明点（打补丁式修） | 遇到 `DELAYED` 不 pause，收到 `LOSS` 不 pause | **治标不治本，强烈不推荐**：① 只要原生还 `requestAudioFocus`，它和 WebView 就是两个 `clientId`，每次稳态同步（4s 一次）都会把 WebView 从栈顶挤掉一次，触发 WebView 的 `LOSS → abandon → Suspend(kSystem)` **从 C++ 内部把 `<audio>` 停掉**——原生自己不发 `pause` 也拦不住 WebView 停歌！② 原生请求时 WebView 顶回去，原生栈位丢失导致系统级焦点归属混乱。 |
| **方案 ④（采用）：系统音频焦点「单主制」——WebView 独占焦点，原生服务彻底退出焦点** | 原生删除全部 `requestAudioFocus`/`abandonAudioFocus`/焦点 listener；只保留前台服务/WakeLock/MediaSession/通知并接收 `<audio>` 状态回流；按键经 `sendToJs` 驱动 `<audio>` | **唯一根治且改动最干净的方案**：`<audio>` 播放器的天然焦点代理本来就是 WebView `AudioFocusDelegate`，它正确处理了 `DELAYED`（继续播）、`LOSS_TRANSIENT`（suspend 不 abandon，来电多久 GAIN 回来都能续）、`CAN_DUCK`（自己 duck 不叠加）、`LOSS`（abandon + suspend）以及 `kFocusGainResumesOnlyFocusLossPauses`（不抢用户手动暂停）。原生只消费 `<audio>` 状态，天然没有任何互踢面。 |

### 4.7 最终代码改动落点（0.2.7 工作区返修定稿已写入磁盘）`[S]`

1. **`src-tauri/android-media/MtMediaService.kt`（当前三轮定稿 897 行 / 39,070 B）**：
   - **首轮 Bug #1 修法（WorkBuddy 已确认合格，不推翻）**：删除 `AudioManager` 焦点请求/释放、`AudioFocusRequest`、`OnAudioFocusChangeListener`、`focusListener`、`requestAudioFocus()`、`abandonAudioFocus()`、`audioFocusHeld`、`resumeOnFocusGain` 及相关焦点回调——原生彻底退出系统音频焦点，保留 `mediaPlayback` 前台服务 + 通知、`PARTIAL_WAKE_LOCK`、系统 `android.media.session.MediaSession` 与 `sessionCallback`、`TRACK_TRANSITION_MAX_MS = 25000` 切歌间隙保护、`userPlay` 先 `enterForeground` 后 `sendToJs("play")`（满足 Android 15+ 媒体焦点前台服务要求）。
   - **WorkBuddy 二审返修（必修 2 + 必修 3，行号已同步到当前 897 行定稿）**：
     - `MediaState` 含 `explicitPause`（59 行，解析于 78 行），常量 `FOCUS_PAUSE_HOLD_MAX_MS = 15min`（90）、`FG_RETRY_INTERVAL_MS = 3s`（91）、`FG_RETRY_MAX = 5`（92）与字段 `fgRetryCount`（174）。
     - `applyState`（**440–502**）把暂停拆成**显式暂停 3s 降级**（**483–486**，公共释放 WakeLock 在 **482**）与**外部焦点暂停保持前台 ≤15min、仅释放 WakeLock**（**487–493**）两条路径；`focusHoldTimeoutRunnable`（192–197）负责 15 分钟兜底降级。
     - `enterForeground(): Boolean`（**616** 行起）真实捕获 `startForeground` 异常：成功才置 `isInForeground=true` 返回 `true`（第一次三参/两参失败后兜底一次两参），全败置 `isInForeground=false` 返回 `false`；函数内部不获取 WakeLock。
     - `startFgRetryChain()` / `fgRetryRunnable`（**585** 行起 / **204–235**）实现 **t=3/6/9/12/15s 共 5 次重试（加 t=0 共 6 次尝试、15s 窗口）**。
     - `onStartCommand`（**329–397**）加 **339–352 无 WebView 总防线**（仅 `STATE` 且 `playing=true` 给 1.5s `pendingWebViewRecheck`（**249–253**）复查，其余一律 `stopEverything()` 并 `START_NOT_STICKY`）；各控制回调首行 `webViewRef == null` 立即停服守卫；`onCreate`（**308–325**）只做前台占位不持锁，`stopEverything`（**557** 行起）发 `pause` 停 `<audio>`（**568** 行）、`setActive(false)`（**570** 行）并 `stopForeground` 撤通知。
     - `performDowngrade()`（**591** 行起）执行 `stopForeground(STOP_FOREGROUND_DETACH)`（**600/602** 行）+ 释放 WakeLock + 刷新状态；通知 `setOngoing(state.playing || isInForeground)` 保证前台期间卡片不可滑走、降级后可滑走。
   - **本轮 WorkBuddy 三审返修（04:48 复审：1 必修配套 + 建议 1 + 建议 2，完整档案见 §4.11）**：
     - **建议 1**：`fgRetryRunnable` 成功分支（212–220）在 **`:218`** 改为 **`if (!inTrackTransition) sendToJs("play", 0.0)`**——切歌间隙补回前台与 WakeLock 但不发 `play`，避免与慢网切歌冲突；非切歌态保留补发 `play`。
     - **建议 2**：在 `applyState` 的切歌分支（**`:451`**）与真起播分支（**`:465`**）以及 `userPlay`（**`:516`**）各加一行 `try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}`——修复 `stopEverything()` 将 `setActive(false)`（**`:570`**）后同一服务实例被重新唤醒复用时 MediaSession 一直处于 inactive 的问题。
2. **`src-tauri/android-media/patch-android.mjs`（209 行）**：
   - 首轮把 Service 自检 marker 中 `'AudioFocusRequest'` 替换为 `'MediaSession.Callback'`（`patch-android.mjs:195`）。
   - 本轮将自检扩展为 **MainActivity 7 个 marker（191–193 行）+ Service 7 个 marker（195–197 行）**：Service 新增 `'explicitPause'`、`'focusHoldTimeoutRunnable'`、`'performDowngrade'`，MainActivity 新增 `'requestNotificationPermission'`（完整数组见 0.4.2）。
3. **`src-tauri/android-media/MainActivity.kt`（101 行，建议 e）**：
   - 删除 `onCreate`（19–32 行）中冷启动调用 `requestNotificationPermissionOnce()` 的行为（冷启动不再弹通知权限框）。
   - 保留 `requestNotificationPermissionOnce()`（34–42 行，Android 13+ `Build.VERSION.SDK_INT >= 33` 且检查 `checkSelfPermission(POST_NOTIFICATIONS)` 未授予时才 `requestPermissions(..., 9201)`）。
   - 在 `MediaBridge`（85–100 行）新增 `@JavascriptInterface fun requestNotificationPermission()`（**95–98 行**），内部 `runOnUiThread { requestNotificationPermissionOnce() }` 切回主线程调用（94–99 行）。`onDestroy`（65–72 行）注释补充滑任务/WebView 随毁语义。
4. **`public/index.html`（当前五审 r5 定稿 3571 行 / 188,031 B，mtime `2026-12-24 06:51:11.282`）**：
   - **统一播放入口 `nativePlayAudio()`（`1307–1338` 行，r5 定稿 32 行）**：逐字源码如下（摘自当前 `public/index.html:1307–1338`，与磁盘文件逐字一致）：

     ```js
     function nativePlayAudio(){
       ensureNativeNotificationPermission();
       // 真实 MediaError 终态下 <audio> 仍保留坏 src：直接 audio.play() 会被 Chromium 立即以 NotSupportedError 拒绝且不重新加载（不发 loadstart）。
       // 必须先删该曲当前音质缓存（防 4 分钟 TTL 命中过期签名/坏源 URL），重走 playSong 完整 removeAttribute('src')+load() 并重新请求新地址。
       // 此分支同时覆盖 #playBtn.onclick（走 nativePlayAudio）与原生 'play'/'toggle' 媒体键入口；无 current 时保底收停降级。
       if(audio.error){
         if(SWITCH && SWITCH.running && SWITCH.running()) return; // 切歌动画期间不中止 SWITCH 去重试残留错误旧歌（与 #playBtn 守卫对齐，仅作用于 error 分支）
         if(current){
           try { songUrlCache.delete(urlKey(current.id, currentQuality())); } catch(e){}
           playSong(current);
         } else settleNativePlaybackFailure();
         return;
       }
       nativeExplicitPause = false;
       if(!audio.src){
         if(current) playSong(current); // playSong 会按 pendingResumePos 落回上次退出进度
         else settleNativePlaybackFailure();
         return;
       }
       // 主动恢复播放：清理切歌间隙标志与残留的闪避音量，避免点了播放仍无声或卡在 transition 态
       nativeTrackTransition = false;
       if(nativeMediaDucked){
         nativeMediaDucked = false;
         try { audio.volume = nativeSavedVolume; } catch(e){}
       }
       if(audio.paused || audio.ended || audio.error){
         const mySeq = playSeq;
         try { audio.play().catch(() => { if(mySeq !== playSeq) return; $('playBtn').classList.remove('loading'); settleNativePlaybackFailure(); }); } catch(e){ if(mySeq !== playSeq) return; settleNativePlaybackFailure(); }
       } else {
         syncNativeMedia(true);
       }
     }
     ```

   - **逐段说明（与上方逐行源码严格对应）**：
     - `:1308` `ensureNativeNotificationPermission()`（声明 `nativeNotifPermRequested` 在 `:1252`，函数体 `1253–1261`，首次播放才请求权限）；
     - **`audio.error` 清源重试块（`:1312–1319`，注释 `:1309–1311`）**：`:1312` `if(audio.error)` 为真 → **`:1313` 五审切歌动画守卫 `if(SWITCH && SWITCH.running && SWITCH.running()) return;`**（防错误态切歌动画期桥指令重播旧歌 A、中止 SWITCH，Muse 拍板最小改动，不放进函数最前以免影响正常无 error 动画期桥行为）→ 非动画期 `:1314` `if(current)` → `:1315` `songUrlCache.delete(urlKey(current.id, currentQuality()))`（幂等兜底）→ `:1316` `playSong(current)` 重取新 URL 起播（无 `current` 时 `:1317` 调 `settleNativePlaybackFailure()`，`:1318` `return`）。
     - **后续既有顺序（`:1320–1337`）**：`:1320` `nativeExplicitPause = false` → `:1321–1325` 无 `src` 分支（`:1322` 有 `current` 走 `playSong(current)`、`:1323` 无 `current` 走 `settleNativePlaybackFailure()`，`:1324` `return`）→ `:1327` `nativeTrackTransition = false` 与 `:1328–1331` 解除闪避恢复音量 → `:1332` `if(audio.paused || audio.ended || audio.error)` 调 `audio.play()`（`:1334` `.catch` 与 `try/catch(e)` 带 `mySeq` 守卫共 2 处调 `settleNativePlaybackFailure()`，此处不删 `songUrlCache`），否则 `:1335–1337` `else` 仅调 `syncNativeMedia(true)` 上报在播状态（不暂停）。
     - **为什么必须清源重载而非只 `audio.pause()` 后直接 `play()`**：`pause()` 只改 `paused` 不会清 `MediaError` 和坏 `src`；r4 E3a 与 WorkBuddy 无头 Edge 均实测真实 404 后带错元素直接 `play()` 立即 `NotSupportedError` reject 且不发新请求。`playSong` 内 `:1455–1456` 的 `removeAttribute('src')` + `load()` 才能彻底卸载坏源、重新发 `/api/song/url` 请求。
     - **三入口全部汇入同一清源路径（且受切歌守卫保护）**：屏幕 `#playBtn.onclick`（`:1842`，且前置 `:1838` `SWITCH.running()` 守卫）与原生桥 `'play'`（`:1344` `nativeTrackTransition` 为假时调 `nativePlayAudio()`）/ `'toggle'`（`:1348`）均汇入 `nativePlayAudio()`；错误态下它们在 `SWITCH.go` 动画期间统一被 `:1313` 守卫拦下，交给动画结束后的 `done()`（`:1761–1765`）正常切到目标曲。
   - **失败终态收停函数 `settleNativePlaybackFailure()`（`1301–1306`）**：函数体逐字为 `nativeTrackTransition = false; nativeExplicitPause = true; try { audio.pause(); } catch(e){} syncNativeMedia(true);`——先清过渡标志并置显式暂停标志，再 `pause()`，最后立即 `syncNativeMedia(true)` 把 `{playing:false, explicitPause:true, transitioning:false}` 报给原生；调用点共 **7 行 8 处**：`:1317`、`:1323`、`:1334`（2 处）、`:1477`、`:1483`、`:1841`、`:1985`。
   - **坏 URL 缓存失败即删（五审建议 2）**：`playSong` 的 `audio.play().catch`（`:1483`）在 `settleNativePlaybackFailure()` 前执行 `songUrlCache.delete(key)`，用闭包常量 `key`（`:1462` `const level = currentQuality(), key = urlKey(song.id, level);`）而非 `current`，保证精确删除本次失败曲的缓存；`audio.onerror`（`:1982`）在 `failStreak++`、`step(1)`（其内 `setSongUI` 在 `:1376` 改 `current`）或终态收停之前执行 `try { if(current) songUrlCache.delete(urlKey(current.id, currentQuality())); } catch(e){}` 删除失败曲当前音质缓存。因此点击时 `:1315` 的删除只是幂等双保险，即使 4 分钟 TTL 未满也不会残留坏 URL。
   - **暂停/播放状态标记与 `playing` 计算（`:1272`、`:1291`–`:1293`）**：`playing` 为 **`!!(!audio.paused && !audio.ended && !audio.error)`（`:1291`）**；`explicitPause` 为 `!!(nativeExplicitPause || audio.ended)`（`:1293`）。`nativeExplicitPause`（声明 `:1272`）在 `playSong`（`:1450`）、`nativePlayAudio`（`:1320`）等恢复入口清 false；置 true 的位置为用户显式暂停分支——`playBtn.onclick` 暂停侧 `:1842`（`nativeExplicitPause = true; nativeTrackTransition = false; audio.pause();`）、原生桥 `case 'pause'`（`:1346`）与 `toggle` 暂停侧、以及 `settleNativePlaybackFailure()`（`:1303`）内部。
   - **切歌间隙与通知权限（`:1339–1371`、`:1252–1261`）**：`__mtNativeMedia`（`1339–1371`）`case 'play'`（`:1342–1345`）在 `:1344` 判 `if(nativeTrackTransition) syncNativeMedia(true); else nativePlayAudio();`；`ensureNativeNotificationPermission()` 在 `nativePlayAudio()`（`:1308`）与 `audio.onplay`（`:1956`）调用，冷启动不弹权限框。
   - **切歌间隙 `nativeTrackTransition` 贯通**：`playSong`（`:1451`）与 `audio.onended`（`:1977`）置 true → `audio.onpause`（`:1957`）/`setSongUI`（末尾 `syncNativeMedia(true)` 在 `:1413`）回流携带 `transitioning:true` → 原生 `applyState` 保持前台与 WakeLock；`settleNativePlaybackFailure` 显式清 false 收停。
   - **来电自动续播结论（按 Android 12+ 规则表述）**：焦点完全由 WebView 管，`LOSS_TRANSIENT` 时 WebView `Suspend(kSystem)` 不 abandon，原生保持 `mediaPlayback` 前台 ≤15min（只释放 WakeLock）。
     - **15 分钟内焦点归还**：服务一直在前台，WebView `OnResume` 直接续播 `<audio>`，无需后台重新 `startForeground`，不受 Android 12+ 后台提升限制。最新 r5 端到端 T3（外部来电式 transient loss 后焦点归还自动续播，终态 `ct=7.625s`，`paused=false, playBtnPlaying=true, serviceForeground=true, pageErrors=[]`，数据源 `results-final-r5.json` mtime 晚于 r5 代码定稿）与 JVM N2 均通过（模型与仿真层验证；真机来电窗口与系统策略标 `[U]`）。
     - **超过 15 分钟已降级，或此前手动暂停降级后，在后台非豁免环境触发恢复**：若系统拒绝 `startForeground`，进入 15s 重试；补回前台时**非切歌间隙**补 `play`、**切歌间隙**只刷状态等切歌完成（三审建议 1 原生 `:218` 与前端 `:1344` 双保险）。若 15s 内仍全部失败（持续非豁免后台态），服务主动 `sendToJs("pause")` 收停 `<audio>` 转显式暂停降级，不再自动续播；用户后续手动点播放则走用户交互豁免路径恢复。
### 4.8 验证实验架构、证据等级与模型已知简化

#### 4.8.1 实验环境构成（JVM 真实 Kotlin + Chromium 页面闭环）

- **真实编译的原生服务代码**：用 `kotlinc`（JDK 17 运行 JVM）直接编译**磁盘上真实的 `src-tauri/android-media/MtMediaService.kt`**（修复前实验用修复前版本编译，修复后实验用定稿版本编译，前后对比的是真实 Kotlin 代码，不是重写的 JS 仿制品）。
- **Android API 桩 + 焦点栈规则模型（Java/Kotlin 侧）**：
  - 自写 `android.*` 桩类（`Service`、`Notification`、`MediaSession`、Handler/Looper 主线程调度模型、`PowerManager.WakeLock` 等）供 `MtMediaService.kt` 链接运行，并通过状态接口导出服务是否在 `startForeground`（`statusSamples` 中的 `fg` 字段）、`isStopped`、MediaSession 状态等。
  - 自写 `android.media.AudioManager` 焦点栈模型：按 AOSP 规则用 `IdentityHashMap`（按 listener 对象身份）分配 `MT#`（原生）、`WV#`（WebView）、`EXT#`（外部焦点）不同 `clientId`，实现 `AUDIOFOCUS_FLAG_DELAY_OK`（日志 `flags=0x1`）、`canReassignAudioFocus`/`focusLocked` 锁定检查、`DELAYED` 排队、`propagateFocusLoss`（`LOSS=-1` / `LOSS_TRANSIENT=-2`）与栈顶/延迟条目恢复派发 `GAIN=1`。
- **WebView 焦点代理模型 `ChromiumWvModel`**：按 3.2.2–3.2.4 节的 `AudioFocusDelegate.java` 与 `audio_focus_delegate_android.cc` 逐分支实现（含 `DEFERRED until audible` 延迟标志、`audioFocusState` 状态枚举、`OnSuspend`/`OnResume` 检查与 `suspended_for_focus_loss_` 语义）；并通过页面内模拟 `IsCurrentlyAudible`（按 `!paused && !ended && readyState>=2 && !muted && volume>0` 持续满足 `audibleDelayMs` 毫秒判定 `audible->true`）驱动 `OnAudioStateChanged`。
- **真实前端页面与真实 `<audio>`**：启动本机 **Microsoft Edge（Chromium 真实浏览器内核）** 加载 `public/index.html`（页面 origin 映射为 `http://app.local` 或通过本地桥服务加载），媒体源与接口在本地 mock；测试 harness 注入 `window.MTMedia.syncState` 桥把 JSON 经本地 HTTP/SSE `BridgeServer`（端口段 18921–18925）发给 JVM 里的 `MtMediaService`；Kotlin `sendToJs` 的命令通过 `BridgeServer` 由页面 `pollLoop` 拉取并执行 `window.__mtNativeMedia(cmd, arg)`（对应生产 `evaluateJavascript`）。
- **打点方法**：
  - hook `HTMLMediaElement.prototype.play` 和 `pause`（或元素实例）记录 `kind: "play()"` / `"pause()"` 的**精确调用栈字符串**（`.stack`）与调用时刻 `ct`；
  - 同时监听 `<audio>` 的 DOM `'play'`、`'playing'`、`'pause'`、`'canplay'`、`'loadedmetadata'`、`'ended'`、`'error'` 事件与 `audible->true/false`；
  - **识别 C++ 内部暂停的机制**：harness 的 `ChromiumWvModel` 在执行 `OnSuspend`/`OnResume` 时不直接调页面 JS 的 `audio.pause()` 包装函数，而是模拟 Chromium observer 直接操作底层播放器并发 DOM 事件（日志输出 `ChromiumOnSuspend` / `Chromium observer->OnSuspend(byUser=false) -> pause <audio>`），因此这类暂停在 `audioEvents` 里**只有 `kind: "pause"`（记为 `ChromiumOnSuspend` 来源）而没有对应的 `kind: "pause()"` 方法调用栈记录**——高度还原了真机 C++ `Suspend(kSystem)` 的特征（T3 `results-post3.json` 与本轮定稿 `results-final-r2.json` 实测均是如此）。

#### 4.8.2 模型与真实环境的已知简化差异（诚实声明，阅读数据时必须带着这些前提）

1. **【已在 3.2.3 源码证实】模型 `ChromiumWvModel` 对 `LOSS`（永久丢失）的处理偏差**：模型在收到 `LOSS` 走 `abandon` 分支时，把内部 `audioFocusState` 提前置成了 `INACTIVE`，导致随后 `OnSuspend` 出现 `[WvCC.OnSuspend] IsActive=false` 而提前 return（模型日志里 `LOSS` 后没再看到 observer 的 `-> pause <audio>`，只有 `LOSS_TRANSIENT` 时才有 `IsActive=true`）。
   - **真实 Chromium 源码行为**（`AudioFocusDelegate.java:201–204` + `audio_focus_delegate_android.cc:65–70, 85–92`）：`LOSS` 时先 Java `abandonAudioFocus()`（只清 `mFocusRequest`、调 `am.abandonAudioFocusRequest`，**不改 C++ `audio_focus_state_`**），紧接着 `onSuspend` 时 `IsActive()` 仍为 `true` → **真实 WebView 也会执行 `Suspend(kSystem)` 把 `<audio>` 停掉**。
   - **对结论的影响**：模型在 `LOSS` 场景下只抓到了“原生 `sendToJs("pause")`”这一条杀歌路径，没把 WebView 自己 `Suspend(kSystem)` 的第二条杀歌路径完整算进去；也就是说，**真机上双焦点互踢只会比模型更凶、停得更快，绝不会因为模型简化了就不停**。而修复后原生不再抢焦点，`LOSS` 互踢场景彻底消失，该简化不影响修复后结论的有效性。
2. **同 `clientId` 幂等日志文案简化**：模型 `AudioManager` 对同 `clientId` 已在栈顶再次请求打日志 `already top, no-op` 直接返回；AOSP `MediaFocusControl.java:1249` 实际是 `removeFocusStackEntry(clientId, false, false)` 再 push 新 `FocusRequester`（同样 `signal=false` 不通知别人，`handleFocusGainFromRequest` 内按 `mFocusLossWasNotified` 决定是否回调 GAIN）。对“不踢其他 client”这一核心结论两者一致。
3. **`focusLock` 抽象**：测试的 `setFocusLocked(true)` 是对 AOSP `canReassignAudioFocus() == false`（栈顶为通话 `IN_VOICE_COMM_FOCUS_ID` 或带 `AUDIOFOCUS_FLAG_LOCK` 持有者）的抽象模拟，没有模拟完整电话状态机（`TelephonyManager`）与蓝牙 SCO 切换。
4. **未覆盖的外部策略与细节**：未在模型中实现 AOSP `mFocusPolicy` 外部策略代理的 250ms `EXT_FOCUS_POLICY_TIMEOUT_MS` 超时分支（3.1.5），也未实现 `PlaybackActivityMonitor` 的 `muteAwaitConnection` 设备连接静音延迟细节；可闻判定 `IsCurrentlyAudible()` 用 `readyState/volume/muted` 阈值近似，未模拟静音音频轨能量检测等完整音频特征。
5. **【本轮重大升级】`startForeground` 后台拒绝桩模型已从「无条件 `foreground=true`」升级为「可控模拟 Android 12+ 后台启动限制」（解决 WorkBuddy 必修 2 指出的桩失真问题）**：
   - **旧桩缺陷（已废弃）**：上一轮测试桩里 `Service.startForeground` 无条件把 `foreground=true`，不模拟 Android 12+ 后台启动前台服务限制，所以「降级后服务自动回前台」只是在理想桩里成立，无法证明真机不抛 `ForegroundServiceStartNotAllowedException`。
   - **定稿桩模型真实语义（按 Android 官方规则校准）**：
     - `Context.startForegroundService(intent)` 与 `Service.startForeground(...)` 在开启拒绝开关（`SysHooks.rejectForegroundStart` / `rejectFgServiceFromBackground`）且**当前服务不处于前台（`!this.foreground`）**时，抛出模拟 `ForegroundServiceStartNotAllowedException`（对应 Android 12+ 后台提升被拒）。
     - **已处于前台的服务重复调 `startForeground` 只是刷新前台通知，属于合法操作直接放行**——这一区分严格符合 Android 官方限制（官方限制的是「从后台启动/提升为前台服务」，不是前台内更新通知），也正是 N2「外部焦点保持前台期间焦点归还续播 `startFgFailures=0`」能够真实成立的前提。
     - `Service.stopForeground(boolean)` / `stopForeground(int)` 区分 `STOP_FOREGROUND_REMOVE`（置 `foreground=false` 并移除通知 `cancel(lastForegroundId)`）与 `STOP_FOREGROUND_DETACH`（置 `foreground=false` 但保留通知），与真实 Android 行为一致。
     - 桩新增完整可观测指标：`totalStartFgCalls` / `totalStartFgFailures`（统计底层 `startForeground` 调用与抛异常次数，用于核对 `enterForeground` 内双重重载尝试）、`internalIsInForeground`（读 Kotlin 私有字段 `isInForeground` 验证内部状态是否与外部真实 `foreground` 一致、**绝不在被拒时假报前台**）、WakeLock 逐把 `held` 追踪（`PowerManager.allLocks`）、通知 `notifPosted` / `notifOngoing` / `mediaSessionActive` / `activityPermRequests` 等（通过 `BridgeServer` `/status` 输出；支持 `/cmd` `setFgsRestriction`、`forceWebViewNullNoStop`、`coldStartNotificationAction`、`coldStartMediaSessionAction`、`testMainActivityColdCreate`、`testMainActivityInvokePermBridge`、`detachWebViewConfig` 等隔离测试动作，且 `Activity.checkSelfPermission` 默认返回 `-1` 模拟权限未授予）。
   - **仍然保留的真实环境未覆盖项（诚实边界 `[U]`）**：模型里的拒绝是「布尔开关控制的恒定拒绝/放行」，**未模拟真实 Android 系统按 App 待机桶（App Standby Bucket）、电池优化白名单、精确豁免场景动态判定的复杂逻辑，未模拟 HyperOS/MIUI/ColorOS 等厂商 ROM 自家的后台限制策略与通知栏媒体控制行为，也未模拟 Binder 跨进程真实延迟/抖动**。因此 JVM 桩验证通过只能证明「我们的状态机在遭遇 `startForeground` 拒绝时不谎报前台、有上限重试、全败收停、无 WebView 立即自毁」这套逻辑自洽，**真机上的实际拒绝发生频率与厂商豁免策略仍需装包后用 `adb logcat` 验证**。

### 4.9 修复前后完整验证数据（下方完整表格为 r4 轮全量重跑存档；r5 最新 T1–T5 重跑见 §4.7 与 §4.13.5，M1–M6 当前仍引用本节 r4 基线）

> **r5 时效与基线归属提示（2026-12-24 五审返修后必读）**：
> - 下方完整对比表是 **r4 轮在 `05:40:25.876` 代码基线上全量重跑（T1–T5 + M1–M6）的存档表**，数据保持原样未改。
> - **r5（当前最新定稿代码 `3,571` 行 / `188,031 B` / mtime `2026-12-24 06:51:11.282`）已重跑 T1–T5**：`results-final-r5.json`（**107,539 B** / mtime `2026-12-24 07:04:02.444`），**5/5 PASS**（终态 `paused=false`、`playBtnPlaying=true`、`serviceForeground=true`、`pageErrors=[]`，T3 终态 `ct=7.625s`；T3 的 r5 `ct` 与下方 r4 存档列的 `ct` 不同属正常实时流逝波动，最新值以 §4.7 与 §4.13.5 为准）。
> - **M1–M6 在 r5 本轮未重跑**：r5 未改音频焦点、原生 Kotlin 与后台降级逻辑，当前 M1–M6 结论继续引用下方 `results-extra-final-r4.json`（**195,411 B** / mtime `2026-12-24 05:44:34.238`，6/6 PASS），归属 **r4 基线存档**，不得表述为「r5 重跑了 M1–M6」。

数据文件位置（本地临时目录 `%TEMP%\mt-e2e\`，字节数与 mtime 详见附录 B）：
- **历史修复前基线**：`results-pre.json`（5 场景，`pageErrors` 全为 0，pre 列数值均取自该文件）。
- **历史迭代中间轮次（仅存档，不作为定稿结论依据）**：`results-post.json`（第 1 轮）、`results-post2.json`（第 2 轮）、`results-post3.json`（第 3 轮，早于 WorkBuddy 二审返修代码定稿；T3 在其中曾因 3s 降级短暂掉前台 937ms，该现象已被本轮「外部焦点暂停保持前台」方案根治，见下表）。
  - **r4 轮存档定稿（四轮审查返修 r4）重跑结果**（r4 当时全部代码文件最大 mtime 为 `index.html` 的 **`2026-12-24 05:40:25.876`**（3,568 行 / 187,541 B；**当前最新 r5 定稿**为 `2026-12-24 06:51:11.282` 的 **3,571 行 / 188,031 B**），`MtMediaService.kt` 为 `04:56:12.888`（897 行 / 39,070 B）；以下 r4 文件 mtime 均晚于 r4 的 `05:40:25.876`；**r5 最新 T1–T5 重跑请以上方提示与 §4.13.5 的 `results-final-r5.json` 为准**）：
  - **`results-final-r4.json`**：五大标准场景 T1–T5，**108,540 B**，mtime **`2026-12-24 05:44:00.402`**，5/5 全部 PASS，`pageErrors` 全为 0。下方 T1–T5 定稿列直接引用该文件。
  - **`results-extra-final-r4.json`**：六组附加测试 M1–M6，**195,411 B**，mtime **`2026-12-24 05:44:34.238`**，6/6 终态均在播，`pageErrors` 全为 0。下方 M1–M6 全部引用该文件。
  - 上一轮 r3 的 `results-final-r3.json` / `results-extra-final-r3.json` 以及更早的 r2 结果文件仅作历史存档保留在 `%TEMP%`，不再作为当前定稿引用。下方「修复后最新定稿实测」列全部由脚本直接读取上述 r4 JSON 的 `pauseCalls`、`wvPlayerEvents`、`audioEvents`（DOM 事件）、`statusSamples`、`state` 与 `status` 字段计算生成；结论/验证点列为通用验证目标描述，保持原文。

#### 4.9.1 五大场景 pre vs 定稿 final-r4 对比总表

| 场景 | 核心测试意图 | 修复前 `results-pre.json` 实测（历史基线） | 修复后最新定稿 `results-final-r4.json` 实测 | 结论 |
| --- | --- | --- | --- | --- |
| **T1** `T1_throttle4s_DELAYED` | 第 3.3s 锁焦点（`setFocusLocked(true)`），第 8.5s 解锁；检验第 4 秒节流包与 `DELAYED` | 第 4s 节流包在 **`ct=4.053s`** 触发 `__mtNativeMedia` pause；两次手动 `play()` 分别在 **7.1ms（`6681.3→6688.4`）** 和 **9.5ms（`8084.6→8094.1`）** 后被再次杀掉；8.5s 锁解除时**未经点击自动偷跑 `play()`**（`t=8512.5`）。终态虽为 `paused=false`（偷跑），但全程出现 **3 次非预期 `pause()`** | JS `pause()` 方法调用 **1 次**（1ms(ct=0.000, playSong:1453)），`play()` 方法调用 **1 次**；DOM `pause`/`play` 事件 **0/1 次**（`pause`@t=[]ms，`play`@t=[182]ms）；全周期 `fg=false` 采样 **2/52 次**（t=[10, 218]ms，均早于首次 `fg=true`（t=758ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=8.867s`（精确 `8.867004`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | undefined |
| **T2** `T2_dual_focus_pingpong` | 延迟可闻 `audibleDelayMs=4400`，检验 WV 可闻补申请与原生互踢 | WebView `DEFERRED` 后原生抢焦 `MT#1`；`ct=4.255s` 可闻瞬间被原生 `LOSS → sendToJs pause` 杀掉（距 `audible->true` 仅 8.2ms）；后续互踢，第 2 次点击误走 `$.onclick` 暂停分支，终态 **`ct=6.104s, paused=true, playBtnPlaying=false`** | JS `pause()` 方法调用 **1 次**（350ms(ct=0.000, playSong:1453)），`play()` 方法调用 **1 次**；DOM `pause`/`play` 事件 **0/1 次**（`pause`@t=[]ms，`play`@t=[557]ms）；全周期 `fg=false` 采样 **2/53 次**（t=[421, 641]ms，均早于首次 `fg=true`（t=875ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=9.893s`（精确 `9.893136`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | undefined |
| **T3** `T3_external_call_transient` | 外部短暂焦点 `gain=2` 在 `t≈2.5s` 抢焦、`t≈6.5s` 放弃（持续约 4s > 3s），检验短暂丢失后超 3s 能否自动续播 | 歌早在 `t=991.3`（`ct=0.017s`）就被内部互踢杀掉；外部 6.54s 放弃焦点后**没有续播**，终态 **`ct=0.017s, paused=true, playBtnPlaying=false`**（`FG_RUNS`：`fg=False [4112..end]`） | Chromium 焦点回调事件 **2 次**：`Chromium OnSuspend -> a.pause()`@t=2518ms、`Chromium OnResume -> a.play()`@t=6542ms；JS `pause()` 方法调用 **1 次**（6ms(ct=0.000, playSong:1453)），`play()` 方法调用 **1 次**；DOM `pause`/`play` 事件 **1/2 次**（`pause`@t=[2520]ms，`play`@t=[207,6543]ms）；全周期 `fg=false` 采样 **2/59 次**（t=[73, 321]ms，均早于首次 `fg=true`（t=541ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=7.507s`（精确 `7.507095`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | undefined |
| **T4** `T4_manual_pause_resume_matrix` | MediaSession、通知按钮、UI 点击混合多入口手动暂停/恢复，检验状态同步与互杀 | 歌起播后 `ct=0.007s` 即被互踢杀掉；后续 5 次恢复分别在 **171.5–200.8ms** 内被 `__mtNativeMedia` pause 再次杀掉，终态 **`ct=1.151s, paused=true`** | JS `pause()` 方法调用 **5 次**（19ms(ct=0.000, playSong:1453)、2054ms(ct=0.690, __mtNativeMedia:1345)、5620ms(ct=3.113, __mtNativeMedia:1345)、10535ms(ct=6.847, __mtNativeMedia:1345)、15045ms(ct=10.177, __mtNativeMedia:1345)），`play()` 方法调用 **5 次**；DOM `pause`/`play` 事件 **4/5 次**（`pause`@t=[2056,5621,10536,15046]ms，`play`@t=[232,3211,6822,11735,16217]ms）；全周期 `fg=false` 采样 **2/106 次**（t=[91, 443]ms，均早于首次 `fg=true`（t=669ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=17.997s`（精确 `17.996668`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | undefined |
| **T5** `T5_slow_network_next` | 慢网切歌（`atElapsedSec≈7s` 触发 `next`，URL 响应拉长），检验切歌间隙前台保持与新歌起播过 4s | 歌 1 在 `ct=0.124s` 被互踢杀掉；切歌窗口出现 **`fg=False [7140..8331]`**（连续 5 个采样点掉出前台）；歌 2 `t=11677.9` `play()` 后仅在 `ct=0.127s` 又被 `__mtNativeMedia` 杀掉，终态 **`ct=0.128s, paused=true`** | JS `pause()` 方法调用 **3 次**（3ms(ct=0.000, playSong:1453)、7022ms(ct=2.960, Object.go:1755)、8168ms(ct=2.961, playSong:1453)），`play()` 方法调用 **2 次**；DOM `pause`/`play` 事件 **1/2 次**（`pause`@t=[7025]ms，`play`@t=[3549,11684]ms）；切歌窗口 t=7000–10800ms 内采样 17 次、其中 `fg=false` **0 次**；全周期 `fg=false` 采样 **16/72 次**（t=[19, 243, 450, 712, 962, 1204, 1410, 1640, 1844, 2095, 2322, 2559, 2790, 2992, 3200, 3418]ms，均早于首次 `fg=true`（t=3698ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=4.174s`（精确 `4.174368`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | undefined |

补充说明 T5 切歌过程中的原生 `abandonAudioFocusRequest client=WV#1`（TL `t=1974970`）：这是 `<audio>` 在切歌 `pause()` + 换源 `load()` 期间变为不可闻/无活跃播放后，由 **WebView 自己的焦点代理正常释放它自己的焦点**（对应真实 WebView 在媒体停止活跃时的行为），随即歌 2 可闻时 WebView 重新 `RequestAudioFocus`——栈里自始至终只有 `WV#1` 一个客户端，自己放弃、自己再拿，没有任何其他 client 被波及。

#### 4.9.2 六组额外刁钻压力测试（最新定稿 `results-extra-final-r4.json`，6/6 终态均在播，`pageErrors` 全为 0，`fg=true, wl=true`，`startFgFailures` 全为 0）

| 场景 ID | 测试设计（`firedLog` 动作序列摘要） | 最新定稿实测（摘自 `results-extra-final-r4.json` `state.audioEvents` / `wvPlayerEvents` / `pauseCalls` / `statusSamples`） | 验证点 |
| --- | --- | --- | --- |
| `M1_round` | 混合动作：MediaSession、点击恢复、通知动作、点击恢复、脚本直接 `audio.pause()`（约 10.8s）、点击恢复、MediaSession 等 | JS `pause()` 方法调用 **5 次**（2ms(ct=0.000, playSong:1453)、1927ms(ct=0.127, __mtNativeMedia:1345)、5535ms(ct=2.464, __mtNativeMedia:1345)、10818ms(ct=6.669, eval直接调用)、16528ms(ct=11.258, __mtNativeMedia:1345)），`play()` 方法调用 **5 次**；DOM `pause`/`play` 事件 **4/5 次**（`pause`@t=[1928,5536,10819,16529]ms，`play`@t=[148,3195,6638,11958,17619]ms）；全周期 `fg=false` 采样 **1/115 次**（t=[13]ms，均早于首次 `fg=true`（t=299ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=19.680s`（精确 `19.679774`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | 多入口轮流发命令不丢状态（初始换歌 `pause()` 属正常换源行为；注入的手动暂停均立即生效、每次恢复均长播存活） |
| `M2_round` | 同矩阵第 2 轮（独立页面上下文） | JS `pause()` 方法调用 **5 次**（6ms(ct=0.000, playSong:1453)、2121ms(ct=0.562, __mtNativeMedia:1345)、5553ms(ct=3.130, __mtNativeMedia:1345)、10830ms(ct=7.304, eval直接调用)、16544ms(ct=11.895, __mtNativeMedia:1345)），`play()` 方法调用 **5 次**；DOM `pause`/`play` 事件 **4/5 次**（`pause`@t=[2123,5554,10831,16545]ms，`play`@t=[374,3011,6677,11969,17663]ms）；全周期 `fg=false` 采样 **1/114 次**（t=[25]ms，均早于首次 `fg=true`（t=468ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=20.279s`（精确 `20.278928`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | 重复性验证（无 4s 自发暂停） |
| `M3_round` | 同矩阵第 3 轮 | JS `pause()` 方法调用 **5 次**（127ms(ct=0.000, playSong:1453)、1837ms(ct=0.565, __mtNativeMedia:1345)、5532ms(ct=3.210, __mtNativeMedia:1345)、10809ms(ct=7.433, eval直接调用)、16533ms(ct=12.104, __mtNativeMedia:1345)），`play()` 方法调用 **5 次**；DOM `pause`/`play` 事件 **4/5 次**（`pause`@t=[1838,5533,10811,16534]ms，`play`@t=[474,2874,6592,11872,17576]ms）；全周期 `fg=false` 采样 **2/116 次**（t=[268, 492]ms，均早于首次 `fg=true`（t=743ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=20.569s`（精确 `20.569079`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | 跨 `0:04` 前后长播与多轮暂停恢复验证 |
| `M4_pause_resume_around_4s` | 第 4 秒临界点前的手动暂停/快速恢复，随后注入外部焦点抢焦与归还 | Chromium 焦点回调事件 **2 次**：`Chromium OnSuspend -> a.pause()`@t=9985ms、`Chromium OnResume -> a.play()`@t=11489ms；JS `pause()` 方法调用 **2 次**（33ms(ct=0.000, playSong:1453)、4292ms(ct=3.024, __mtNativeMedia:1345)），`play()` 方法调用 **2 次**；DOM `pause`/`play` 事件 **2/3 次**（`pause`@t=[4293,9987]ms，`play`@t=[502,4434,11490]ms）；全周期 `fg=false` 采样 **2/98 次**（t=[141, 554]ms，均早于首次 `fg=true`（t=915ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=19.109s`（精确 `19.109354`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | **快速恢复 + 外部焦点保持前台并自动续播均正常** |
| `M5_ext_gain1_pause_then_click` | 外部**永久**抢焦 `gain=1` 把本歌停掉，随后用户手动点播放键 | Chromium 焦点回调事件 **1 次**：`Chromium OnSuspend -> a.pause()`@t=2573ms；JS `pause()` 方法调用 **1 次**（3ms(ct=0.000, playSong:1453)），`play()` 方法调用 **2 次**；DOM `pause`/`play` 事件 **1/2 次**（`pause`@t=[2575]ms，`play`@t=[172,5013]ms）；全周期 `fg=false` 采样 **1/69 次**（t=[20]ms，均早于首次 `fg=true`（t=247ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=11.402s`（精确 `11.401616`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | 外部永久抢焦后用户一次点击夺回播放（服务保持前台无需后台重提升） |
| `M6_rapid_toggle_burst` | 极速连续点击/toggle 冲击 | JS `pause()` 方法调用 **4 次**（67ms(ct=0.000, playSong:1453)、2022ms(ct=0.835, __mtNativeMedia:1345)、4051ms(ct=2.635, $.onclick:1841)、9030ms(ct=7.534, __mtNativeMedia:1345)），`play()` 方法调用 **4 次**；DOM `pause`/`play` 事件 **3/4 次**（`pause`@t=[2030,4052,9031]ms，`play`@t=[252,2249,4143,9412]ms）；全周期 `fg=false` 采样 **1/81 次**（t=[121]ms，均早于首次 `fg=true`（t=345ms），首次进前台后 `fg=false` **0 次**）；终态 **`ct=16.157s`（精确 `16.156666`）**, `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true, notifOngoing=true, mediaSessionActive=true`**（`startFgFailures=0`，`err=0` 即 `pageErrors` 长度为 0） | 极速连点无死锁、无状态卡死 |

---

### 4.10 WorkBuddy 第二轮审查：3 项必修 + 5 项建议修复与闭环验证档案（2026-12-24）`[S]`（历史轮次档案）

> **📌 轮次档案说明（阅读前必看）**：本节记录的是 **r2 轮（04:03 代码基线：`MtMediaService.kt` 891 行、`index.html` 3547 行）** 的二审修复与当轮验证；本节内部出现的 `index.html`/`MtMediaService.kt` 行号（如 `nativePlayAudio 1299–1319`、`applyState 439–497`、`nativeTrackTransition` 1429 等）与测试结果文件名（`results-final-r2.json`、`wb-r2-native-results.json`、`-r2` 基准等）**均为 r2 定稿时刻的历史行号与产物**（当前 r3 定稿代码为 3558 行 / 897 行，在 `index.html` 1300 行之后整体偏移 +11）。**WorkBuddy 04:48 第三轮复审新提出的 1 项必须修 + 3 项建议已在下文 §4.11 完整闭环**；当前最新行号、代码指纹与定稿验证数据一律以 **§0、§2、§4.7、§4.9（r3 列）与 §4.11** 为准。

#### 4.10.1 审查边界与「已确认合格、不推翻重做」基线

WorkBuddy 二轮审查结论：上一轮修复后**暂不建议直接发 0.2.8**，列出 3 项必须修与 5 项建议（a–e）。审查同时确认以下 4 项合格，本轮**严格保留不推翻**：
1. **原生音频焦点确已退干净**（`MtMediaService` 不调用任何 `requestAudioFocus`/`abandonAudioFocus`/`AudioFocusRequest`）。
2. **Bug #1 前端播放入口统一**（`nativePlayAudio()` 为统一恢复入口，暂停/播放状态回流一致）。
3. **喜欢列表缓存主体成立**（`mt-cache-pl:*` LS 7 天持久化 + SWR + `plInflight` 合并 + 全量 `id` 序列比对重绘的主体架构有效，问题出在 `invalidatePlaylists` 的失效不完整）。
4. **改动隔离在 Android 端**（其他三端未动）。

本轮严格遵守陛下与分工边界：只改 `J:\MTMUSIC\MT-MUSIC-Android` 下 `public/index.html`、`src-tauri/android-media/`（`MtMediaService.kt`、`MainActivity.kt`）与 `patch-android.mjs`，并原地同步本活文档；**不升版本号（五处仍 `0.2.7`）、不 `git add`/`commit`/push、不动 git 暂存区（交由 Muse）、不发版、不碰 `.signing/` 和 cookie、不改 `AGENTS.md`（其 ` M` 状态属陛下修改）**。修完提交报告停下等 WorkBuddy 复审，**不自行宣布可发版**。

#### 4.10.2 三项必须修：根源复核、代码落点与验证证据

**必须修 1：喜欢列表缓存失效不完整（属实，已修复）**
- **审查指出的原代码问题（经逐行核对属实）**：
  - 旧 `invalidatePlaylists()` 只清 `playlistsData` 和 LS 键，**漏清内存 `mem` 中的 `pl:<id>`、`plLastFetchAt` 30s 冷却时间戳、`plInflight` 在飞请求，且没有请求代次校验**。
  - **失效漏洞路径**：打开喜欢列表（`mem` 已有 500 首、`plLastFetchAt` 刚写入）→ 30s 内右滑加喜欢（触发 `invalidatePlaylists`）→ 再点「我喜欢的音乐」：`openPlaylist` 先读 `memGet('pl:'+id)` 仍拿到旧 500 首数组，且 `plLastFetchAt` 在 30s 内直接 `return` 不发 SWR → 新歌不显示。
  - **竞态漏洞路径**：失效前已发出的慢请求晚到，仍会执行 `memSet` / `lsSetPlaylist` 把旧账号或加歌前的旧快照写回缓存。
  - 旧文档 §5.7 T5 说 `mem` 已清空，但测试断言 `memNull` 实际只检查了 `playlistsData === null`（测试名不副实）。
- **定稿代码落点（`public/index.html`，全部经行号核实）**：
  - **`plCacheGen` 代次计数器**：在 `let playlistsAt = 0, playlistsPending = false, plCacheGen = 0;`（**3189** 行）声明。
  - **`invalidatePlaylists()`（3319–3341）全量失效**：先 `plCacheGen++`（**3321** 行，使所有在飞旧代次请求立即作废）→ `playlistsData = null; playlistsAt = 0`（3322）→ `playlistsPromise = null`（3323，变量声明于 **686** 行）→ **`plLastFetchAt.clear()`**（3324）→ **`plInflight.clear()`**（3325）→ **`prefetchLikedAt = 0`**（3326，3236 行声明的预拉冷却时间戳一并清零）→ 遍历删除 **`mem` 中所有 `pl:` 前缀键但保留 `ly:` 歌词键**（3328–3330）→ 清 LS 中 `mt-cache-playlists`、`LIKED_ID_KEY`（`mt-cache-liked-id`）以及全部 `PL_LS_PREFIX`（`mt-cache-pl:`）曲目缓存键（3331–3340）。
  - **`fetchPlaylistTracksRaw(id, gen, chaseLeft)`（3280–3292）与 `fetchPlaylistTracks(id)`（3293–3301）**：
    - `fetchPlaylistTracks` 复用在飞的 `plInflight.get(id)`（若有则直接返回已有 Promise），否则调用 `fetchPlaylistTracksRaw(id, plCacheGen, 2)` 并以 `const p = rawPromise.finally(() => { if(plInflight.get(id) === p) plInflight.delete(id); })` 包装——**存入 `plInflight` 与返回给调用方的是同一个 `p`**，且 `finally` 里**比对 `plInflight.get(id) === p` 引用才删槽**（防止旧 Promise 结束把同 id 新发起的 Promise 槽位误删，这正是 T11 重点验证的竞态点）。
    - `fetchPlaylistTracksRaw` 请求 `/api/playlist` 后只认 `Array.isArray(d.tracks)`（否则返回 `null` 不写缓存）；**写缓存前核对 `gen !== plCacheGen`**：若已跨代次，**绝不写 `plLastFetchAt` / `mem` / LS**；若 `chaseLeft > 0`（初值 2，最多追拉 2 次）用**最新的 `plCacheGen`** 递归追拉并把追拉到的最新干净 `tracks` 返回给原调用方（这样发起旧请求的调用方也不会把旧数据塞进 `queue`），若追拉次数耗尽仍跨代次则返回 `null`（此时 `openPlaylist` 的**有缓存 SWR 分支**在 3361 行 `if(!tracks || seq !== listSeq) return;` 保留已渲染缓存不动；**无缓存首次加载分支**在 3372–3374 行显示「加载失败，稍后再试」而非误显「空歌单」）。只有 `gen === plCacheGen` 时才写 `plLastFetchAt`/`mem`/`lsSetPlaylist`（3287–3289 行）。
  - **`refreshPlaylists()`（3194 起）代次与 Promise 引用保护**：开头捕获 `const gen = plCacheGen`，响应回来后写 `playlistsData` / 持久化歌单列表前校验 `gen === plCacheGen`；收尾用 `if (playlistsPromise === p)` 引用比对清槽，防止旧轮次清理新轮次的 Promise 引用。
  - **`invalidatePlaylists()` 的真实触发点（全仓 Grep 实测共 3 处，文档措辞已同步纠正建议 b）**：
    1. **`:1919`** —— 右滑播放键加喜欢 `/api/add` 返回 `code===200` 成功时；
    2. **`:2525`** —— 「添加到歌单」抽屉向任意歌单加歌成功时；
    3. **`:3491`** —— 扫码登录轮询返回 `code===803` 登录成功时。
    **代码里没有「退出登录按钮调用 `invalidatePlaylists()`」**（旧文档写「退出登录触发」属不实描述，本轮已全部改为上述 3 处实测触发点；`refreshAccountState()`（3438–3444 行）仅在 `data.loggedIn` 为真时更新 `playlistsData` 并调 `rememberLikedId(data)`（3443 行），未登录时只 `paintAccount(data)` 改文案（3442 行），**不会调用 `invalidatePlaylists()`**）。（2026-12-28 豆包扫 Bug：`refreshAccountState()`（现行 3663–3670 行）已补代次保护——入口捕获 `const gen = plCacheGen`，响应回来 `if(!data || gen !== plCacheGen) return;`（:3667），与 `refreshPlaylists()` 同规，防扫码登录/加喜欢触发 `invalidatePlaylists()` 后，旧账号的 `/api/playlists` 慢响应晚到把已登录态或旧歌单列表写回；同时 `paintAccount()`（:3659–3662）未登录分支复位 `#loginBtnText` 为「扫码登录」。均不涉及音频焦点/MediaSession/前台服务/切歌锁。）
- **测试验证证据**：
  - 正确性测试 T5（修正版真断言 `mem` 清理）、T9（「先拉喜欢列表进 `mem` 且在 30s 冷却内 → 加喜欢触发 `invalidatePlaylists` → UI 重开喜欢列表」真实链路拉到 501 首且首行就是刚加的新歌）、T10（旧代次晚到响应不污染 `mem`/LS 且追拉返回最新数据）、T11（`plInflight` 引用保护不误删新请求槽）**全部 PASS**（详表见 5.7）。

**必须修 2：3 秒降级后后台重新进前台只靠桩验证、模型无条件置 `foreground=true`（属实，已做代码级根治 + 真实拒绝模型验证）**
- **审查指出的问题（经核对属实）**：旧 `downgradeRunnable` 在暂停 3 秒后 `stopForeground(DETACH)` + 释放 WakeLock；此后**通话焦点归还、锁屏/耳机 MediaSession 按键、慢网晚到 `play()` 回流**都会在后台尝试 `enterForeground()/startForeground()`。旧模型桩里 `startForeground` 无条件成功，不模拟 Android 12+ 后台启动前台服务限制，因此旧文档 §4.7 写的「来电无论 3 秒还是 30 秒都会自动续播、服务自动回前台」不能算已闭环——真机上完全可能「歌续上了但服务进不了前台，很快在无前台保护下被系统 LMK/厂商省电策略回收」。
- **官方规则核对（官方专页 URL 见附录 A.1，2026-12-24 通过系统代理抓取 HTTP 200 核实，页面标注更新日期 2026-12-22）**：
  - **Android 12（API 31）及以上**，App 处于后台时默认不能启动前台服务，违规调用 `startForegroundService()` 会抛 `ForegroundServiceStartNotAllowedException`（或调用 `startForeground()` 被拒）。
  - **官方豁免列表中包含**：用户在与 App 相关的 UI 元素上操作（**通知 `PendingIntent`、桌面 widget、气泡、`Activity`** 等——因此**用户点通知栏「播放」按钮恢复属于官方豁免**）、App 能从后台启动 Activity 的场景、从可见状态转换、FCM 高优先级消息、精确闹钟（`exact alarm`）、特定系统广播/系统角色、Companion Device Manager 配对设备、**用户手动关闭了本 App 的电池优化**、悬浮窗（SYSTEM_ALERT_WINDOW）权限等。
  - **明确不在官方豁免列表中的常见场景**：**系统音频焦点归还（audio focus gain 自动续播）**与**普通 MediaSession 媒体按键（耳机/蓝牙按键回调，非用户直接点击 App 通知按钮）**。因此设计绝不能假设「焦点归还」或「耳机键」在真机上 100% 能后台 `startForeground` 成功——必须按「可能被拒」做状态机设计。
- **本轮双管齐下修法（既减少进入被拒场景的概率，又对真被拒的情况有闭环兜底）**：
  1. **源头减少「后台重新提升」需求**：外部音频焦点暂停（`explicitPause=false`）不再 3s 降级撤前台，而是**保持前台 ≤15 分钟、只释放 WakeLock**。焦点在 15 分钟内归还时服务一直处于前台，WebView 直接恢复 `<audio>`，**根本无需后台 `startForeground`**（N2 实证）。
  2. **对已降级后的恢复请求做真实状态机兜底**：
     - `enterForeground(): Boolean` 把 `startForeground` 的成败如实返回，失败绝不把 `isInForeground` 置为 true；
     - 失败后进入 **t=3/6/9/12/15s 共 5 次重试（15s 窗口，加首次共 6 次尝试）**，覆盖「非豁免瞬时拒绝（如后台启动限制短暂窗口、系统正在处理前序状态）后很快恢复」的情况，一旦补回前台即幂等发 `play` 恢复正常播放；
     - **若 15s 全部失败（持续处于非豁免后台拒绝态）**：主动 `sendToJs("pause")` 收停 `<audio>`，把服务状态、MediaSession、通知全部回落到暂停外观并释放 WakeLock、执行降级——**消除 15s 重试窗口耗尽后仍无前台服务保护持续播放的风险**（注意：在 15s 重试窗口期内，服务本身处于非前台 `fg=false`，WakeLock 由 `userPlay` 持有兜底，且 `<audio>` 可能已被 `userPlay` 下发的 `play` 指令尝试起播，N4 实测窗口内 `wl=true, fg=false`；详见 §7.2.5 对「绝不无保护裸播」绝对化措辞的校准说明）。此时用户点击通知栏播放按钮（官方豁免）即可随时恢复。
- **模型升级与验证证据**：测试桩已按 4.8.2 第 5 条实现「只对非前台提升抛异常、前台内刷新通知放行」的真实语义模型。**N2（焦点归还零失败）、N3（被拒时不谎报前台 + 重试补回前台恢复播放）、N4（全程被拒 15s 耗尽主动收停释放锁）全部 PASS**（精确数据见 4.10.4）。端到端 T3（焦点暂停超 3s 全程 `fg=true` 无降级、6.5s 归还自动续播）亦在重跑中 PASS。
- **未真机验证项如实声明 `[U]`**：上述验证全部来自 JVM 编译真实 Kotlin + 可控 FGS 拒绝桩模型以及桌面 Edge 闭环模拟，**尚未在 Android 12+/15+/HyperOS 真机上实测系统真实拒绝弹窗/日志（`ForegroundServiceStartNotAllowedException`）、厂商 ROM 豁免白名单、15s 重试窗口真机表现**。留给陛下装包后抓 `logcat` 验证（logcat 过滤关键词与预期观察点见 7.1）。

**必须修 3：通知动作拉起无 WebView「僵尸服务」（属实，已修复）**
- **审查指出的问题（经核对属实）**：`servicePendingIntent` 使用 `PendingIntent.getForegroundService`（`MtMediaService.kt:738`），进程被杀后通知卡片若残留，用户点击播放/下一首会通过系统拉起服务。旧 `onStartCommand` 的 `PLAY_PAUSE`/`NEXT`/`PREV`/`STATE` 分支**不检查 `webViewRef == null`**，`onCreate` 无条件 `enterForeground()`，`userPlay()` **先置 `playing=true`、持 WakeLock** 再 `sendToJs`，而 `sendToJs` 无 WebView 时直接丢弃——结果拉起一个「有前台通知、持 WakeLock、无 WebView、无音频」的空壳前台服务。
- **定稿修法落点（三层防线，详见 2.7.3）**：
  1. `onCreate`（321 行）只做 `enterForeground()` 满足系统 5 秒硬约束、**不获取 WakeLock**；
  2. `onStartCommand` 第 **338–351 行** 总防线：`webViewRef == null` 时仅对 `STATE` 且 `playing=true` 给 1.5s `pendingWebViewRecheck` 宽限（超时仍无 WebView 立即 `stopEverything()`），其余全部 `stopEverything()` 并 `return START_NOT_STICKY`；
  3. 所有 7 个用户/媒体回调方法（`userPlay`、`userPause`、`userNext`、`userPrev`、`onSeekTo`、`onFastForward`、`onRewind`）**函数首行**检查 `webViewRef == null` 立即 `stopEverything(); return`，堵死竞态窗口。
- **验证证据**：N5（无 WebView 冷启动点击通知全部 7 种动作全部立即停服清理、零非法 JS 命令）、N6（无 WebView 下 MediaSession play/pause/next/prev 回调 4/4 立即停服）、N7（1.5s 宽限内及时 attach 不误杀、超时不 attach 自动停服）以及 N8（有 WebView 时通知暂停/3.5s 降级保留 MediaSession/点恢复回前台/切歌全部正常不受误伤）**全部 PASS**。

#### 4.10.3 五项建议（a–e）采纳情况与实现核对表

| 建议 | WorkBuddy 指出的事实问题（核对结果） | 本轮处理结论与实现细节 | 验证情况 |
| --- | --- | --- | --- |
| **a** `lsSet` 吞异常导致 `lsSetPlaylist` 外层重试永不触发 | **属实**：`lsSet` 内部 `try{ localStorage.setItem(...); }catch{...}` 吞掉了 `QuotaExceededError`，外层 `try{ ... }catch{ trim; lsSet }` 的 `catch` 永远不执行 | **采纳修复**：`lsSet`（`index.html:648`）改为成功 `return true`、异常 `catch{ return false; }`（返回布尔不抛异常）；`lsSetPlaylist`（`3261–3275`）改为显式判断：`trimPlaylistLs()`（先按 `t` 淘汰到 `< PL_LS_MAX`）→ `if(lsSet(k, tracks)) return;` → 若返回 false 再 `trimPlaylistLs(true)`（清空全部 `PL_LS_PREFIX` 键腾空间）并重试一次 `lsSet(k, tracks)`，持续失败静默返回 false 不影响内存缓存与 UI。文档旧 §7.1 错误表述已改正 | **T12 PASS**（`singleReturned=false` 验证单次失败返回布尔、`plAttempts=2` 验证第 2 次 `setItem` 重试真实触发并成功落盘、持续配额满 `persistentOk=true` 不抛异常） |
| **b** 文档准确性（文件行数、`ContextCompat` 误写、退出登录误写） | **属实**：旧 `MtMediaService.kt` 727 行（旧文档写 563）、`MainActivity.kt` 92 行（写 93）、`patch-android.mjs` 209 行（写 210）；代码用 `app.startForegroundService`（`MtMediaService.kt:137`）而非 `ContextCompat.startForegroundService`；`invalidatePlaylists` 只有加喜欢两处（现 `:1919`/`:2525`）与扫码登录成功（`:3491`），无退出登录 | **采纳修正**：本手册全部文件行数更新为本轮定稿精确值（3547 / 891 / 101 / 209 行，并标注字节数与 mtime），全文行号锚点逐一对照当前磁盘文件重算核对；`ContextCompat.startForegroundService` 全部更正为 **`app.startForegroundService(intent)`（`MtMediaService.kt:137`）**；`invalidatePlaylists` 触发点统一写准确的 **3 处（`:1919`、`:2525`、`:3491`）并明确无退出登录触发** | 全文 Grep 复查无残留旧错误表述（改后用 Grep 校验 `ContextCompat.startForegroundService`、`563 行`、退出登录触发等关键词，确认只在勘误说明里出现） |
| **c** 验证数据时效（旧结果 JSON 早于最终 `index.html` 02:49:06） | **属实**：上一轮 `results-extra.json`（02:19）、`local-bench-post.json`（02:41）、`scen2-post.json`（02:46）均早于当时 `index.html` 定稿时间 | **采纳重跑**：本轮**所有代码在 `04:03:25.128` 锁定后不再改动**，随后完整重跑 T1–T5（`results-final-r2.json` mtime `04:05:44`）、M1–M6（`results-extra-final-r2.json` mtime `04:06:38`）、原生 N1–N9（`wb-r2-native-results.json` mtime `04:05:41`）、喜欢列表 T1–T13（`liked-correctness-final-r2.json` 3,956 B、mtime `04:07:16.903` 与 `t11-t13-standalone.json` 879 B、mtime `04:08:33.271`），以及性能基准 4 个文件（以下统一用 PowerShell `LastWriteTime` 口径，Node `fs.statSync` 因浮点舍入在第 3 位小数最多差 1ms）——**`local-bench-final-r2.json`（14,724 B，本地 `04:09:22.260`，UTC `20:09:22.260Z`）、`scen2-final-r2.json`（12,631 B，本地 `04:10:45.221`，UTC `20:10:45.221Z`）、`local-bench-pre-r2.json`（14,684 B，本地 `04:12:58.954`，UTC `20:12:58.954Z`）、`scen2-pre-r2.json`（12,680 B，本地 `04:15:11.015`，UTC `20:15:11.015Z`）**（本轮轨道 B 脚本执行顺序为先跑 final-r2 再跑 pre-r2 对照，故 final 在前、pre 在后）——**4 个文件 mtime 全部晚于最终代码最大 mtime `04:03:25.128`（UTC `2026-12-23T20:03:25.128Z`）**！手册 4.9、5.6、5.7 已改为引用这些新文件数值，旧 `post`/`post3` 文件仅作历史存档 | 全部重跑完成，mtime 与字节数已实测核对（列于附录 B 证明） |
| **d** 滑掉最近任务时 `onDestroy → detachWebView(false)` 停服与 `onTaskRemoved` 保留播放、文档叙述不一致 | **属实**：`MainActivity.kt:65–72` 的 `onDestroy`（非配置变化，含滑掉最近任务连带销毁 Activity）会调 `detachWebView(wv, isChangingConfigurations)` → `false` 分支触发停服，而 `onTaskRemoved` 在 `webViewRef != null && state.playing` 时会先保留播放 | **采纳「统一语义到文档与注释」，不改成滑任务继续发声**：理由——发声体是 WebView 内 `<audio>` 而非原生 `MediaPlayer`，滑任务销毁 Activity 后 WebView 与 `<audio>` 随之销毁，物理上不可能继续发声；若强留服务只会再造僵尸空壳。代码注释（`MainActivity.kt:67`、`MtMediaService.kt:399–403`）与本手册 **2.7.3、6.4** 已把「`onTaskRemoved` 保留分支仅覆盖任务记录移除但 WebView 尚未销毁的短暂窗口；Activity/WebView 真正销毁则必须 `stopEverything()`」的两阶段一致语义写明 | **N9 PASS**：`detachWebView(false)` 后 400ms `live=false, fg=false, wl=false, notifPosted=false`；对照 `detachWebView(true)` 旋转配置变化期间 `fg=true, wl=true` 保持播放，重新 attach 正常续存（真机滑任务 AMS 时序仍属 `[U]` 未真机验证） |
| **e** `POST_NOTIFICATIONS` 在冷启动 `MainActivity.onCreate` 就弹 | **属实**（旧 `MainActivity.kt` 冷启动直接调 `requestNotificationPermissionOnce`） | **采纳修复**：删除 `MainActivity.onCreate` 的权限请求调用（`MainActivity.kt:19–32`），新增 `MediaBridge.requestNotificationPermission()`（`94–99` 行 `@JavascriptInterface`），前端新增 `ensureNativeNotificationPermission()`（`index.html:1253–1261`）在 `nativePlayAudio()`（`1300`）与 `audio.onplay`（`1934`）首次触发时调用（单次去重标记 `nativeNotifPermRequested`）。**补充说明**：该权限拒绝**不影响前台服务运行与播放本身**（`mediaPlayback` 前台服务合法运行），只是 Android 13+ 上用户可能在通知抽屉里看不到媒体卡片（锁屏/MediaSession 行为由系统策略决定） | **N1 PASS**（原生层 MainActivity 冷 `onCreate` 请求 0 次、调桥后 1 次）与 **T13 PASS**（前端 Android UA 下首次 `nativePlayAudio()` 触发桥 1 次、重复播放与原生回调后仍为 1 次）。真机系统权限弹窗 UI 表现属 `[U]` 未验 |

#### 4.10.4 本轮原生 JVM 专项测试 N1–N9 完整实测数据（9/9 PASS）

- **测试脚本与结果文件**：脚本 `%TEMP%\mt-e2e\wb-r2-native.mjs`，结果 **`%TEMP%\mt-e2e\wb-r2-native-results.json`**（6735 B，mtime **`2026-12-24 04:05:41`**，`generatedAt` = `2026-12-23T20:05:41.075Z` UTC，晚于最终代码 mtime `04:03:25.128`）。
- **测试对象**：在 JDK 17 下通过 `compile-all.ps1`（javac → kotlinc 2.0.21 → javac 三段编译）**真实编译当前磁盘的 `MtMediaService.kt` 与 `MainActivity.kt`** 后在 JVM 运行；使用虚拟时钟（`SimClock`）加速时间推进定时器，不等待真实分钟数；`BridgeServer` 跑在 `127.0.0.1:18926`（测试完毕后进程已全部停止，见附录 B.1.2）。
- **N1–N9 逐场景实测数据（全部摘自上述 JSON `detail` 字段，未做美化改写）**：

| 用例 | 核心实测数据（JSON 原值） | 结果与证明的机制 |
| --- | --- | --- |
| **N1**（建议 e） | `coldPermRequests: 0`；`afterBridgePermRequests: 1` | **PASS**。`MainActivity` 冷 `onCreate` **0 次**请求权限；调用 `MediaBridge.requestNotificationPermission()` 后累计 **1 次** |
| **N2**（必修 2 正面） | 起播中 `sPlay: {fg:true, wl:true}`；外部焦点中断 **5.3s** 后 `after5_3s: {fg:true, internalFg:true, wl:false, msActive:true, notifOngoing:true}`；焦点归还恢复后 `afterResume: {fg:true, wl:true}`；全程 **`startFgFailures: 0`**（期间 FGS 拒绝开关**全程开启**！） | **PASS**。跨旧 3s 降级线中断 5.3s 期间服务保持前台（`fg=true` 与内部 `internalFg=true` 一致）、只释放 WakeLock 省电、MediaSession 保持 active、通知 `ongoing=true`；焦点归还续播**没有任何一次 `startForeground` 抛异常** |
| **N3**（必修 2 被拒重试成功） | 显式暂停 **3.8s** 后已降级 `afterDowngrade3_8s: {fg:false, wl:false, notifOngoing:false, msActive:true}`（保留非 ongoing 通知与活跃 MediaSession）；开启 FGS 拒绝后点媒体键恢复：t=0.4s `internalFg=false`，t=3.5s `{internalFg:false, fg:false, wl:true, fgFails:4}`，t=7.2s `{internalFg:false, fgFails:6}`；t=7.5s 关闭 FGS 拒绝开关后，t=10.5s `{fg:true, internalFg:true, wl:true, fgFails:6}`，到 t=14.5s 仍稳定 `{fg:true, wl:true, fgFails:6}`；`playToWebView: 2, pauseToWebView: 0` | **PASS**。降级后后台恢复被拒时：① 服务外部 `fg=false` 与内部 `internalFg=false` **始终一致（不假报前台）**；② 拒绝解除前 `fgFails` 随重试递增（t=3.5s 时 4 次底层失败、t=7.2s 时 6 次），`wl=true` 为 `userPlay` 播放意图锁；③ 拒绝解除后下一次重试即补回前台（t=10.5s `fg=true, wl=true`）且**此后不再增加失败计数**；④ `playToWebView=2` 正好是 `userPlay` 首发一次 + 重试补前台成功幂等补发一次，`pauseToWebView=0`（**全程没有误杀播放**） |
| **N4**（必修 2 全程被拒收停裸播） | `midSamples`（全程 FGS 拒绝开启）：t=2s `{fg:false, internalFg:false, wl:true, fgFails:2}`；t=8s `{fg:false, internalFg:false, wl:true, fgFails:6}`；t=14s `{fg:false, internalFg:false, wl:true, fgFails:10}`；t=17s 终态 `endAt17s: {fg:false, internalFg:false, wl:false, notifOngoing:false, fgFails:12, fgCalls:14}`，`pauseToWebView: 1` | **PASS**。15s 重试窗口内虽然 `userPlay` 持有 WakeLock，但服务 `fg` 与内部 `internalFg` 全程为 `false`（**绝不谎报前台**）；在 t=15s 第 5 次重试失败后，于 t=17s 采样确认已**主动收停并完全释放资源**：`wl=false`（WakeLock 已释放）、`notifOngoing=false`、`fgFails=12` 精确等于 6 次 `enterForeground` × 每次内部 2 个 `startForeground` 重载（`fgCalls=14` 的精确组成已核对源码与 `/reset` 清零逻辑确认：本用例先 `post('/reset')`（清零两个计数器）后未开拒绝先起播，起播阶段 `onCreate` 前台占位（321 行）与 `applyState` 刷新前台通知（468 行）各成功调用 1 次 `startForeground`（共 **2 次成功**），随后显式暂停 3.6s 降级完成后才打开拒绝开关发媒体键恢复 → 6 次 `enterForeground` 尝试（t=0 首次 + t=3/6/9/12/15s 五次重试）× 每次内部 2 个重载 = **12 次失败**，故 `fgCalls = 2 + 12 = 14`、`fgFails = 12`，数字严丝合缝），并向 WebView 发出了 **1 次收停 `pause`**（`pauseToWebView=1`）停掉 `<audio>` |
| **N5**（必修 3 通知动作无 WebView） | 7 个子用例（`PLAY_PAUSE`、`NEXT`、`PREV`、`STOP`、`DISMISS`、空字符串 action、`UNKNOWN_ACT`）：每项均 `ok:true`、`liveServiceExists:false`、`wl:false`、`notifPosted:false`、`msActive:false`、`illegalJsCmds: []`（共 7/7 全通过） | **PASS**。进程被杀无 WebView 时，通知 `PendingIntent` 冷启动拉起服务后投递任何控制动作，服务都**立即彻底自毁**：无存活服务实例、无 WakeLock、无通知卡片、`mediaSession` 非活跃，且没有任何 `play`/`next`/`prev` 命令被发往（不存在的）WebView |
| **N6**（必修 3 MediaSession 回调无 WebView） | 4 个子用例（`play`、`pause`、`next`、`prev`）：每项均 `ok:true`、`liveServiceExists:false`、`wl:false`、`notifPosted:false`、`illegalJsCmds: []`（4/4 全通过） | **PASS**。无 WebView 下直接触发 `MediaSession.Callback` 四个核心控制回调，同样全部立即自毁，无残留空壳 |
| **N7**（必修 3 1.5s 宽限边界） | 收到 `STATE` 且 `playing=true` 无 WebView 后：`after250ms_waiting: {live:true}`；在宽限内及时 `attachWebView` 后 t=2.3s `afterAttach_2_3s: {live:true}`；另一分支一直不 attach 到 t=2.3s `timeoutNoAttach_2_3s: {live:false, wl:false, notifPosted:false}` | **PASS**。宽限窗口内不误杀正在接入的 WebView（250ms 存活、2.3s 依然存活），超过 1.5s 仍无 WebView 则准时自毁清理（2.3s 已彻底停止） |
| **N8**（防误伤回归：有 WebView 正常流程） | `s0Live:true`；点通知暂停后 `afterPauseClick: {live:true}`（服务未死）；3.5s 后 `after3_5s: {fg:false, msActive:true}`（正常 3s 显式降级但保留 MediaSession）；再点恢复后 `afterResumeClick: {fg:true, wl:true}`；`nextPrevSent: {next:true, prev:true}` | **PASS**。防僵尸与显式降级没有误伤正常用户：有 WebView 时通知暂停正常、3s 降级保留锁屏 MediaSession、点击恢复立刻回前台持锁、上下一曲指令正常送达 WebView |
| **N9**（建议 d 滑任务与旋转区分） | 滑任务（`detachWebView(false)`）后 `afterSwipeTask: {live:false, fg:false, wl:false, notifPosted:false}`；旋转配置变化（`detachWebView(true)`）期间 `duringRotation: {live:true, fg:true, wl:true}`；重新 `attachWebView` 后 `afterReattach: {live:true, fg:true}` | **PASS**。滑掉任务（WebView 销毁语义）彻底停服无残留；横竖屏旋转配置变化期间播放会话完整保留，重建后正常续接 |

#### 4.10.5 前端构建与注入交叉验证（编译级证据）

本轮还在测试前完成了以下编译与语法级验证（产物均在 `%TEMP%`，不进仓库）：
1. **Kotlin 真编译（kotlinc 2.0.21 + JDK 17）**：`MtMediaService.kt` 与 `MainActivity.kt` 与自写 Android 桩类一起编译通过（`compile-all.ps1` exit 0）。编译期间曾发现 5 个定时器 `Runnable` 自引用初始化触发 Kotlin 递归类型推断编译报错，已通过给字段显式加 `: Runnable` 类型声明解决（属于真实源码修正，已包含在定稿 891 行版本中并经过全部重跑测试）。
2. **前端内联 JS 语法检查**：对 `index.html`（3547 行定稿）中的 **2 个内联 `<script>` 块**用 Node `vm.Script` 逐一编译检查，**0 语法错误**（结果 `%TEMP%\mt-ktc\syntax-check-result.json`）。
3. **`patch-android.mjs` 模拟工程注入、双跑幂等与生成代码交叉编译验证（已核对到脚本逻辑与磁盘 class 铁证）**：
   - 执行脚本：`%TEMP%\mt-ktc\run-patch-test.ps1`（4,025 B，mtime `2026-12-24 04:07:16`）。脚本先在 `%TEMP%\mt-ktc\sim-patch-final` 搭建模拟 Tauri Android 工程（含 `INTERNET` 权限的 `AndroidManifest.xml` 与 `namespace = "xyz.mtzoey.music"` 的 `app/build.gradle.kts`），随后**连续执行两次** `node patch-android.mjs --gen-dir=<simProj>`，对**第二次执行后**的 `AndroidManifest.xml` 用正则统计各权限与 service 声明出现次数，并检查生成的两个 `.kt` 文件中 `__APP_PACKAGE__` 残留，最后把 **patch 生成的** `MainActivity.kt` 与 `MtMediaService.kt` 交给 kotlinc 独立交叉编译到 `classes-kt-cross`。
   - **磁盘实测铁证（非口头声明）**：
     - 当前 `sim-patch-final\app\src\main\AndroidManifest.xml`（1,130 B，双跑后最终状态，mtime `2026-12-24 04:07:20`）经本轮再次用正则实测：`INTERNET`、`FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_MEDIA_PLAYBACK`、`WAKE_LOCK`、`POST_NOTIFICATIONS` 五项权限计数**全部为 `1`**，`.MtMediaService` 声明 **`1`**，`foregroundServiceType="mediaPlayback"` **`1`**——证明双跑后幂等无重复注入。
     - `classes-kt-cross\` 目录下实际存在 **9 个交叉编译产出的 `.class` 文件**（mtime 全部 `2026-12-24 04:07:26`）：`xyz\mtzoey\music\MtMediaService.class`（32,364 B）、`MainActivity.class`（7,039 B）及各自的内部类（`Companion`、`MediaState`、`InsetsBridge`、`MediaBridge`、`sessionCallback$1` 等），证明 patch 产出的 Kotlin 代码可真实通过 kotlinc 编译。
     - 生成的 `MainActivity.kt` 为 3,913 B、`MtMediaService.kt` 为 38,329 B（各比仓库原文件多 1 字节，原因是 `__APP_PACKAGE__` 15 字符被替换为 `xyz.mtzoey.music` 17 字符净增 2 字节、`package ` 前缀替换行尾换行差 1 字节相抵后的结果），无 `__APP_PACKAGE__` 残留。
   - **测试产物记录方式的小瑕疵如实披露**：`%TEMP%\mt-ktc\patch-test-result.json`（132 B，mtime `04:07:26.553`）中记录的是 `{"verifiedAt":"2026-12-24 04:07:26.526","permissionCountsVerified":true,"manifestLineCount":22,"run1Exit":0}`——其中 `permissionCountsVerified: true` 是脚本双跑后正则计数验证得出的真实布尔结果；但 `run1Exit: 0` 在 `run-patch-test.ps1` 末尾是**硬编码写入的 `0` 字面量**（未动态捕获 `$LASTEXITCODE`），脚本也未把 `run2Exit` 和交叉编译退出码写进该 JSON。因此本手册对「双跑幂等」和「交叉编译通过」的结论依据是上面列出的 **manifest 实测计数**与 **`classes-kt-cross` 中 9 个实际生成的 `.class` 文件**（以及脚本顺序执行到末尾才写 JSON 的控制流），而不是只看那个硬编码的 `run1Exit` 字段。后续若复用此脚本，建议把 `run1Exit`/`run2Exit`/`kotlincExit` 改为变量捕获写入。

## 4.11 WorkBuddy 第三轮审查（04:48 复审）：1 项必修 + 3 项建议修复与闭环验证档案（2026-12-24）`[S]`

> **r3 历史轮次档案说明与建议 1 校准声明（2026-12-24 r4 补注）**：本节记录的是 **r3 轮次**（`index.html` 当时 3,558 行 / mtime `04:56:26.711`）的修复与验证过程。当前最新代码基线为 **r4（`index.html` 3,568 行 / 187,541 B / mtime `05:40:25.876`）**，最新代码行号与全量定稿验证请见 §2、§4.7、§4.9 与新增 **§4.12**。本节内部保留 r3 当次运行的测试数值、快照字段与哈希值作为历史过程存档；凡涉及以下两点口径，已按 WorkBuddy 四审建议 1 统一校准：
> 1. **r3 的 E3 定性为「状态组合仿真」而非「根因实证」**：E3 用实例 getter 注入 `mock error` 并手动 `dispatchEvent` 构造 `paused=false + error` 状态，其中 `pausedBeforeAppHandler:false` 部分是**仿真构造使然**，只能证明该状态组合下业务收停与 3s 降级逻辑生效，**不能单独作为「Chromium 真实坏源出错后 `paused` 不翻转」的根因实测证据，也不能证明真实坏源下能一次点击恢复**（E3 重试前手动把 mock error 清为 `null`）。「Chromium 真实坏源 `paused` 不翻转（`paused=false, error.code=4`）且直接 `play()` 被 `NotSupportedError` 拒绝」的真实坏源证据改引 **r4 E3a 真实 HTTP 404 探针（§4.12.2）** 与 **WorkBuddy 本机无头 Edge 实测**。全文提及 r3 E3 处统一按此定性阅读。
> 2. **`clickCountFromDom` 缺口说明**：r3 `error-scenarios-r3.json` 未提供有效的 `detail.clickCountFromDom` 实测值（外部汇总层显示 `null`/缺省），该缺口已在 r4 修复：r4 E1 与 E3b 的 `detail.clickCountFromDom` 均为由页面 DOM `click` 计数器差值算出的实测 **`1`**，并在脚本内硬断言 `=== 1`（详见 §4.12.5）。


### 4.11.1 审查背景、分工边界与「不推翻重做」基线

- **复审结论来源**：WorkBuddy 于 `2026-12-24 04:48` 完成第二轮复审，确认首轮「3 项必修 + 5 项建议」主体已改好、活文档已同步；同时新发现 **1 项必须修（播放失败或 `audio.error` 后原生仍认为播放中，FGS / WakeLock / 常驻通知不进入降级，且用户需点两次播放键才能重试）** 与 **3 项建议（建议 1：`fgRetryRunnable` 成功无条件发 `play` 与切歌间隙冲突；建议 2：停服后同一服务实例被复用时 `MediaSession` 未重新激活；建议 3：文档「绝不无保护裸播」措辞过强）**。Muse 拍板：**四项本轮一起修完**。
- **已确认合格、严格不推翻的基线**（延续 §4.10.1）：① 原生音频焦点确已退干净（原生 0 次焦点 API 调用）；② 前端播放入口统一；③ 喜欢列表缓存主体成立（含 `plCacheGen` 代次失效）；④ 改动隔离在 Android 端。本轮**没有推翻或重写以上主体**。
- **分工与权限边界（按陛下最新授权与 Muse 边界转述）**：
  - 分工为「豆包负责实现，WorkBuddy 只审查列问题不自行修改，Muse 夜间协调并拍板修复决策」；Muse 与豆包均**无权推 GitHub、升版本号（`0.2.8`）或发版**，只产出修复与验证报告，推送、升版与发版均须**陛下拍板/授权**。
  - 本轮只修改了 `J:\MTMUSIC\MT-MUSIC-Android` 下两个代码文件：**`public/index.html`** 与 **`src-tauri/android-media/MtMediaService.kt`**；`MainActivity.kt`（101 行）与 `patch-android.mjs`（209 行）本轮**一字未改**；其他三端未动；未做任何 git 写操作（未 `add`/`commit`/`push`/`checkout`/`restore`，未动 git 暂存区），未升版本号（五处保持 `0.2.7`），未碰 `.signing` 与 cookie，未改 `AGENTS.md`。

**定稿代码文件规格表（代码最大 mtime = `2026-12-24 04:56:26.711`，此后未再改动任何代码文件）**：

| 文件 | 行数 | 字节数 | 最后修改时间（本地） | 本轮是否改动 |
| --- | --- | --- | --- | --- |
| `public/index.html` | **3,558** | **186,838** | `2026-12-24 04:56:26.711` | **是（本轮改动）** |
| `src-tauri/android-media/MtMediaService.kt` | **897** | **39,070** | `2026-12-24 04:56:12.888` | **是（本轮改动）** |
| `src-tauri/android-media/MainActivity.kt` | 101 | 3,912 | `2026-12-24 03:55:38.837` | 否（沿用前轮定稿） |
| `src-tauri/android-media/patch-android.mjs` | 209 | 9,139 | `2026-12-24 03:55:39.275` | 否（沿用前轮定稿） |

> **行号偏移速查（方便对照旧段落）**：相对 r2 定稿（`index.html` 3557 行、`MtMediaService.kt` 891 行），`index.html` 原行号 `>= 1300` 之后统一 **+11**（`syncNativeMedia` 本身在 1277–1298，仅 `playing` 表达式行内修改，行号不变；`nativePlayAudio` 前插入 `settleNativePlaybackFailure` 使其从 1299 移至 **1307**，`__mtNativeMedia` 从 1320 移至 **1338** 后含切歌守卫再增行，故其后统一 +11）；`MtMediaService.kt` 中 `fgRetryRunnable` 定义头仍在 **204**（内部 `play` 行移至 **218**、尾部到 **235**，其后至 `onDestroy` 段偏移 **+1**），`applyState` 插入重激活代码/注释后区间扩至 **440–502**，自 `userPause`（**530**）起尾部统一 **+6**（`userNext` 545、`userPrev` 551、`stopEverything` 557、`startFgRetryChain` 585、`performDowngrade` 591、`enterForeground` 616、`acquireWakeLock` 641）。

---

### 4.11.2 必须修：播放失败/出错后原生仍认为播放中、不降级且需点两次重试

#### 根因核查（比 WorkBuddy 建议描述多出两层原因）

1. **`audio.paused` 在 `error` 后不一定为 `true`（浏览器底层行为）**：
   - WorkBuddy 用无头 Edge（Chromium 内核）实测：媒体出错后 `audio.paused` 仍为 `false`。
   - r3 新增 **E3** 测试在页面 **window capture 阶段**注册监听器，抢在业务 `audio.onerror` 属性处理函数执行前记录状态，r3 仿真快照（`error-scenarios-r3.json` `rawErrorLast`）：`{ "t": 2036.9, "pausedBeforeAppHandler": false, "errCode": 2 }`。**按建议 1 校准定性**：E3 是在正常播放中的元素上通过实例 getter 注入 `mockErr`（`code=2`）并手动 `dispatchEvent` 的**状态组合仿真**，`pausedBeforeAppHandler:false` 与该状态组合**部分由仿真构造使然**，仅能佐证「在该状态组合下业务 `onerror` 处理前快照与处理逻辑」；它**不能单独作为 Chromium 真实坏源 `paused` 不翻转的根因实证**。该根因的真实坏源证据见 **WorkBuddy 无头 Edge 实测**（真实坏源 `paused=false, error.code=4`）与 **本轮 r4 E3a 真实 HTTP 404 探针**（零 getter、零手动 `dispatchEvent`，实测 window capture `pausedBeforeAppHandler:false`、`MediaError.code=4`，详见 §4.12.2）。
   - 旧 `syncNativeMedia` 的 `playing` 计算式为 `!!(!audio.paused && !audio.ended)`，漏了 `audio.error`，导致 `error` 后仍上报 `playing: true` → 原生 `applyState` 一直停留在 `nextState.playing` 分支，FGS、WakeLock、ongoing 常驻通知全部无法释放。
2. **失败终态只清了 `transition`、漏置 `nativeExplicitPause = true`（即使上报 `playing:false` 也会走错分支）**：
   - 旧 `playSong` 无 URL 终态 `else` 分支与 `audio.play().catch` 分支，只做了 `nativeTrackTransition = false; syncNativeMedia(true)`（catch 里还有 `if(!nativeTrackTransition && audio.paused) return`），**没有置 `nativeExplicitPause = true`**。此时上报的是 `playing:false, transitioning:false, explicitPause:false`——在原生 `applyState` 里这属于 **③-b「外部焦点暂停」分支（`isInForeground` 时保持前台最长 15 分钟）**，**而不是 3s 显式降级**！这就是即便 `audio.paused` 变成 `true`，原生也不会进入 3s 降级的隐藏原因。
3. **`audio.onerror` 终态分支根本没有同步原生状态**：旧 `onerror` 的 `else` 只做了 `failStreak = 0` 和 `toast('播放出错，稍后再试')`，既不 `pause()` 也不 `syncNativeMedia(true)`。
4. **重试点两次的 UI 根源**：`playBtn.onclick` 与 `nativePlayAudio` 判断条件只有 `audio.paused || audio.ended`；一旦 `error` 后 `audio.paused === false`，用户第一次点播放键会进入 `else` **暂停分支**（置 `nativeExplicitPause=true; audio.pause()`），要点第二次才会真正调 `play()`。

#### 定稿修法与精确代码落点

**① `syncNativeMedia` 的 `playing` 补 `!audio.error`（`index.html:1291`）**
```js
// index.html:1291
playing: !!(!audio.paused && !audio.ended && !audio.error),
```
只要 `audio.error` 非空，无论 `audio.paused` 当前是什么，上报给原生的 `playing` 都必为 `false`（旧公式 `oldFormulaPlaying` 与新公式 `newFormulaPlaying` 的差异已写入测试 JSON 对照字段）。

**② 新增失败终态统一收停函数 `settleNativePlaybackFailure()`（`index.html:1299–1306`，函数体 `1301–1306`）**
```js
// index.html:1299-1306 逐字核对
// 播放失败/出错终态统一收停：先清切歌标志并置显式暂停再 audio.pause()，保证 onpause 同步回流即为 explicitPause=true，
// 让原生按显式暂停走 3s 降级释放前台服务/WakeLock/常驻通知；同时确保 <audio> 进入 paused 态，用户单击一次播放键即可重试。
function settleNativePlaybackFailure(){
  nativeTrackTransition = false;
  nativeExplicitPause = true;
  try { audio.pause(); } catch(e){}
  syncNativeMedia(true);
}
```
- **顺序为何关键**：`audio.pause()` 会**同步**派发 `pause` 事件并立即执行 `audio.onpause`（`:1956`）里的 `syncNativeMedia(true)`。若先 `pause()` 后设 `nativeExplicitPause = true`，`onpause` 那一包就会带 `explicitPause:false` 把原生送进 15min 外部焦点保持分支。现在**先置 `nativeExplicitPause = true` 与 `nativeTrackTransition = false`**，连 `onpause` 同步包都已是 `playing:false, explicitPause:true, transitioning:false`，原生确定走 **③-a 显式暂停 3s 降级**（`applyState` ③-a 分支立即 `releaseWakeLock()` 并 `scheduleDowngrade()`，3s 后 `performDowngrade()` 撤前台并把通知改为 `ongoing=false` 可滑走，同时保留 `MediaSession` 激活便于锁屏恢复）。最后显式再调一次 `syncNativeMedia(true)` 做幂等兜底。

**③ 全部失败终态入口接入收停（自动连跳中间态不误伤）**：
- **`nativePlayAudio`（r3 定稿时为 `:1307–1327`；r4 起扩为 `:1307–1337`，最前新增 `:1309–1318` 清源分支，`|| audio.error` 下移至 `:1331`）**：
  - 无 `audio.src` 时：有 `current` 调 `playSong(current)`（`:1321`），**无 `current` 调 `settleNativePlaybackFailure()`（`:1322`）**（原来只 `syncNativeMedia(true)` 报非显式暂停）；
  - `if(audio.paused || audio.ended || audio.error)`（**`:1331`**，补入 `audio.error`）内：`audio.play()` 的 `.catch` 与外层同步 `catch` 在通过 `mySeq === playSeq` 校验后调 **`settleNativePlaybackFailure()`**（**`:1333`**）。
- **`playSong`（`:1447–1485`）**：
  - **无 URL 终态**（`:1473` `if(!res?.url)` → 若不符合自动下一首条件 → **`:1476`**）：`else { failStreak = 0; settleNativePlaybackFailure(); toast('这首歌暂时播不了，稍后再试'); }`。
  - **`audio.play().catch` 终态**（**`:1482`**）：`audio.play().catch(e=>{ if(seq !== playSeq) return; $('playBtn').classList.remove('loading'); if(!audio.error && !audio.paused) return; settleNativePlaybackFailure(); toast('播放失败，点一下播放键'); });`
    - 细节说明：保留 `seq !== playSeq` 过期丢弃守卫；增加 `if(!audio.error && !audio.paused) return;` 提前放行——如果 `play()` reject 只是被并发的新 `load()`/主动操作打断而当前 `<audio>` 既无媒体错误也不处于暂停终态，不误触发失败收停；只有确属失败终态（有 `audio.error` 或已处于 `paused`）才收停。
  - **自动下一首中间态（`:1475`）不改**：`queue.length > 1 && failStreak < Math.min(queue.length, 3)` 时仍 `toast + step(1, { animate:false })` 自动跳下一首，保留 `transitioning` 切歌保护连续重试，直到 `failStreak` 达上限（`Math.min(queue.length, 3)`）或队列只剩 1 首不可跳时才进入终态收停。
- **`audio.onerror`（`:1977–1983`）**：`:1979` `if(!audio.src) return;` 忽略空源卸载 error；`:1980–1981` 满足 `queue.length > 1 && failStreak < Math.min(queue.length, 3)` 时自动下一首；**终态 `else`（`:1982`）改为 `else { failStreak = 0; settleNativePlaybackFailure(); toast('播放出错，稍后再试'); }`**。

**④ 一次点击重试（按钮、`nativePlayAudio`、`'toggle'` 三处条件同步补 `audio.error`）**：
- `$('playBtn').onclick`（**`1835–1842`**）：`:1840` 改为 `if(!audio.src){ if(current) playSong(current); else settleNativePlaybackFailure(); return; }`（原无 `current` 时直接 `return` 不回流）；`:1841` 改为 **`if(audio.paused || audio.ended || audio.error) nativePlayAudio(); else { nativeExplicitPause = true; nativeTrackTransition = false; audio.pause(); }`**——只要处于暂停、播完或有媒体错误，第一次点击就走重试分支。
- `nativePlayAudio`（`:1331`）与 `__mtNativeMedia('toggle')`（`:1347`）判断条件同步含 `|| audio.error`，保证锁屏/耳机 toggle 键也能对错误态一次恢复。

---

### 4.11.3 三项建议的采纳与实现（全部落地并各补针对性测试）

**建议 1：`fgRetryRunnable` 成功后无条件发 `play` 与切歌间隙冲突（采纳：原生 + 前端双层守卫）**
- **问题机理（属实）**：服务已降级后，后台媒体键 `next`/`prev` 或 `onended` 触发切歌进入 `transitioning` 间隙，此时 `audio.src` 已被 `playSong` 移除、URL 尚未返回；若此前已启动的 `fgRetryRunnable` 恰在这 15s 窗口内 `enterForeground()` 成功并无条件 `sendToJs("play")`，前端 `nativePlayAudio()` 会**立即清掉 `nativeTrackTransition`**，并在 `!audio.src` 时重新调 `playSong(current)`（`current` 若还指向旧歌就会把旧歌拉起来重播/重发请求，同时 abort 原切歌请求）；`onended` 间隙还可能把刚播完的旧歌从头重播。
- **原生改动（`MtMediaService.kt:218`）**：`fgRetryRunnable` 成功分支（`:212–220`）把原来的 `sendToJs("play", 0.0)` 改为：
  ```kotlin
  // MtMediaService.kt:218
  if (!inTrackTransition) sendToJs("play", 0.0)
  ```
  切歌间隙中补回前台与 WakeLock 后**只刷新 MediaSession 与通知、不发 `play`**，切歌流程拿到 URL 后自行 `audio.play()` 并回流起播状态；非切歌态保留原补发 `play` 能力（确保「服务补回前台但 `<audio>` 尚未起播」的恢复边角依然闭环）。
- **前端双保险（`index.html:1343`，分支区间 `1341–1344`）**：`window.__mtNativeMedia` 的 `if(cmd === 'play')` 分支改为：
  ```js
  // index.html:1343
  if(nativeTrackTransition) syncNativeMedia(true); else nativePlayAudio();
  ```
  即使存在任何来源迟到的 `'play'` 命令，只要前端 `nativeTrackTransition` 仍为 `true`，就只回传一次当前 `transitioning:true` 状态给原生确认前台保护，**不清标志、不调 `nativePlayAudio()`、不触发 `playSong` 或 `audio.play()`**。

**建议 2：`stopEverything()` 后同一服务实例被重新唤醒时 `MediaSession` 未重新激活（采纳：三处幂等重激活）**
- **问题机理（属实）**：`stopEverything()` 只调用 `mediaSession.setActive(false)`（`MtMediaService.kt:570`）而不销毁/释放 `mediaSession`（`release()` 只在 `onDestroy` 中执行）。Android AMS 中 `Service` 的销毁（`onDestroy`）与进程内服务实例销毁并非同步立即发生：若服务在 `stopEverything()` 后、`onDestroy` 执行前被新的 `startService`/`onStartCommand`/`applyState` 重新拉起复用，**不会重跑 `onCreate`**（`onCreate:318` 的 `setActive(true)` 不会再执行），`onStartCommand` 把 `isStopped` 重置为 `false`、`applyState` 恢复 `playing=true` 并进入前台持锁，但 `mediaSession.isActive` 一直是 `false`——锁屏卡片与耳机媒体键失效。
- **修法落点（三处统一代码 `try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}`）**：
  1. `applyState` 切歌分支 **`MtMediaService.kt:451`**；
  2. `applyState` 真起播分支 **`MtMediaService.kt:465`**；
  3. `userPlay()` **`MtMediaService.kt:516`**（覆盖通过 MediaSession 回调 `onPlay`、通知 `PLAY_PAUSE` 等触发 `userPlay` 的恢复路径）。
  仅在 `!mediaSession.isActive` 时才重激活，稳态播放时零副作用；降级路径（`performDowngrade`）**不** `setActive(false)`（仍保留 `mediaSession` active 以便锁屏/耳机恢复，这是原有正确设计，未改动）。

**建议 3：文档「绝不无保护裸播 / 播放状态与前台保护状态永远一致」措辞过强（采纳：全文校准为准确语义）**
- **核查属实**：旧 `userPlay()` 在 `enterForeground()` 返回 `false`（被后台 FGS 限制拒绝）时，仍立即执行 `acquireWakeLock()`（`:523`）并在 `sendToJs("play")`（`:527`）把播放指令发给 `<audio>`；同时 `applyState` 的真起播分支（`:473–475`）也是在 `enterForeground()` 之前就/同时 `acquireWakeLock()` 并允许已起播状态回流。因此在 `t=0..15s` 重试窗口内确实存在 **`fg=false`（非前台）+ `wl=true`（持 WakeLock）+ `<audio>` 尝试/正在播放** 的中间态（N4 在 `t=2/8/14s` 的实测正是 `{fg:false, internalFg:false, wl:true, ...}`）。
- **真实且严谨的系统保证应当分时段描述（本手册已按此口径统一改写 §0.2、§4.7、§4.10、本节与 §7.2.4/§7.2.5）**：
  1. **稳态播放与切歌间隙正常态**：有 `mediaPlayback` 前台服务 + WakeLock 保护；显式暂停/失败终态有 **3s 防抖窗口**（这是设计保留的防抖动前台窗口，非异常）。
  2. **降级后后台恢复被拒的 15s 重试窗口（`t=0..15s`）**：系统拒绝 `startForeground` 时，服务处于**非前台（`fg=false, internalFg=false`）**且绝不谎报内部前台标志；恢复意图下 **WakeLock 持续持有兜底 CPU 不休眠**，`<audio>` 可能已被下发 `play` 尝试起播（此阶段属于「WakeLock 保护但非前台服务保护」的受限窗口，不承诺「零瞬间无前台保护」）。
  3. **窗口耗尽终态（15s 全部失败后，t=15s 起）**：`fgRetryRunnable` 收停分支（`224–234`）主动置 `state.copy(playing=false, explicitPause=true)`、`releaseWakeLock()`、`sendToJs("pause", 0.0)` 停掉 `<audio>` 并 `scheduleDowngrade()`——确保**窗口耗尽后不会遗留长期无前台服务保护的持续播放进程**，用户可通过通知栏播放按钮（官方豁免）或回 App 点击播放随时恢复。

---

### 4.11.4 验证数据汇总（全部测试产物 mtime 晚于代码定稿 `04:56:26.711`，已实测核对）

**时效总核查**：本轮最终代码文件最大 mtime 为 **`2026-12-24 04:56:26.711`**（`index.html`），Kotlin 文件为 **`04:56:12.888`**。下列所有测试结果 JSON 均在该时间之后生成，**零「旧数据当定稿」问题**：

| 验证套件 | 结果 JSON 路径（均在 `%TEMP%` 下） | 字节数 | mtime（本地） | 通过情况 |
| --- | --- | --- | --- | --- |
| 前端失败场景 E1–E4（**本轮新增**） | `mt-e2e\error-scenarios-r3.json` | 11,687 | `05:02:52.720` | **4/4 PASS** |
| 原生 N1–N12（含**新增 N10/N11/N12**） | `mt-e2e\wb-r3-native-results.json` | 8,612 | `05:01:02.234` | **12/12 PASS** |
| 标准端到端 T1–T5 | `mt-e2e\results-final-r3.json` | 101,531 | `04:59:58.513` | **5/5 PASS**（`pageErrors=0`） |
| 附加压力 M1–M6 | `mt-e2e\results-extra-final-r3.json` | 191,452 | `05:03:27.959` | **6/6 终态全在播**（`pageErrors=0`） |
| 喜欢列表正确性 T1–T13 | `mt-liked-perf\liked-correctness-final-r3.json` | 3,976 | `05:04:40.045` | **13/13 一次全 PASS**（单一主脚本，无拼接） |

#### A. 前端失败/出错场景 E1–E4（新增，桌面 Edge Chromium 真页面 + JVM 真 Kotlin 闭环，`error-scenarios-test.mjs` 15,299 B，跑在独立 JVM 18930–18933）

| 用例 | 覆盖目标与场景构造 | 实测关键快照（摘自 JSON `detail`） | 结果 |
| --- | --- | --- | --- |
| **E1** 无 URL 终态 | 队列设为**单首**确保直达终态（跳过自动连跳）；先在播（`fg=true, wl=true`），随后接口返回无 `url` 触发 `playSong` 无 URL 终态；4s 降级后恢复正常接口，DOM 单击一次 `#playBtn` | ① 0.5s 快照（防抖窗口内）：`audio.paused:true, hasSrc:false`，`lastSync: {playing:false, explicitPause:true, transitioning:false}`，`native: {fg:true, wl:false, notifOngoing:true}`（3s 防抖内保留前台、已先放 WakeLock）；② 4s 后：`fg:false, internalFg:false, wl:false, notifOngoing:false, msActive:true`；③ **一次点击后 2.3s**：`audio.paused:false, hasSrc:true, errCode:null`，`lastSync.playing:true`，`fg:true, wl:true, notifOngoing:true` | **PASS**（一次点击成功重试） |
| **E2** `play().catch` 终态 | 武装 `audio.play()` reject `NotSupportedError`，分别测 **E2a：`playSong` 内的 `.catch`** 与 **E2b：`nativePlayAudio` 内的 `.catch`**（两个独立 `.catch` 代码位置都覆盖） | **E2a**：0.5s `audio.paused:true`，`lastSync {playing:false, explicitPause:true, transitioning:false}`，`wl:false`（3s 防抖内 `fg:true`）→ 3.8s `fg:false, internalFg:false, wl:false, notifOngoing:false` → 一次点击恢复 `paused:false, playing:true, fg:true, wl:true`；**E2b**：0.5s 同样 `{playing:false, explicitPause:true}` → 3.3s+（`label: beforeEnd_3_3s_plus`）`fg:false, internalFg:false, wl:false, notifOngoing:false`（E2b 未再重复跑点击重试步骤，因重试链路与 E2a/E1 相同已由 E2a 验证） | **PASS**（两处 `.catch` 均触发显式 3s 降级） |
| **E3** 中途 `error`（**状态组合仿真**；r3 旧称「根因实证」已按建议 1 更正） | r3 构造：先正常起播；在 `<audio>` 实例上用 `Object.defineProperty` 注入 getter 返回 `code=2` 的 mock `error` 并手动 `dispatchEvent`（模拟 `paused=false + error 非空` 组合）；window capture 先于业务 `onerror` 快照；**重试前手动将 mock error 清为 `null`** 再单击一次 `#playBtn`（非真实坏源） | r3 实测（状态组合下）：注入后 capture 快照 `pausedBeforeAppHandler:false, errCode:2`（构造使然部分见上方说明）；业务 `settleNativePlaybackFailure()` 处理后 `paused:true, errCode:2`、`lastSync {playing:false, explicitPause:true}`，约 3.7s 后 `fg:false, wl:false, notifOngoing:false`；**手动清除 mock error 后**单击一次恢复 `paused:false, errCode:null, fg:true, wl:true`。**注意**：该结果只证明此仿真状态组合下的降级与恢复状态机正常；对真实坏源，r3 因保留坏 `src` 单击会失败（由 r4 E3a 证伪旧外推），r4 修复后由 **E3b 真实 HTTP 404 无替身单次点击重试**验证（§4.12.5） | **PASS**（限状态组合仿真范围内） |
| **E4** 切歌间隙前端 `'play'` 守卫 | 第 1 首起播后通过生产入口 `playSong(song2, list, 1)` 进入慢网切歌（`songUrlDelayMs=1200`），在切歌间隙 t≈2.0s 显式调用 `__mtNativeMedia('play', 0)`，随后让切歌自然完成 | 间隙 +400ms 快照：`audio.hasSrc:false, paused:true`，`lastSync {playing:false, explicitPause:false, transitioning:true}`，原生保持 `{fg:true, wl:true}`；`earlyPlaysAfterBridgeInGap: []`（间隙内收到 `'play'` 后额外播放 **0** 次）；全程 DOM `play` 事件时刻数组 `audioPlayEventTimesMs: [1240, 2764]` **恰好 2 次**（旧歌起播一次、新歌切完后起播一次，没有旧歌重播/重复请求）；自然完成后 `playing:true, fg:true, wl:true` | **PASS** |

- **E3 测试方法边界诚实披露（按四审建议 1 校准定性：状态组合仿真，非根因实证）**：r3 的 E3 中，`audio.error` 是通过**实例 getter 替身 + `dispatchEvent(new Event('error'))`** 注入的「`paused=false` + `error.code=2`」状态组合，属于**状态组合仿真**，用于在受控条件下检验业务状态机对该组合的分流与 3s 降级；它**不是**真实 demuxer/解码器或 HTTP 403/404 网络错误。其中 `pausedBeforeAppHandler:false` 部分是构造使然，**不能单独作为「Chromium 真实坏源 `paused` 不翻转」的根因实测证据**（该根因结论本身成立，证据应引 WorkBuddy 无头 Edge 真实坏源实测与本轮 **r4 E3a 真实 HTTP 404 探针**，见 §4.12.2）。此外，r3 E3 在重试前**手动将 mock `error` 清为 `null`** 且原 `src` 本身仍可播放——这并非浏览器加载新流自动清 `MediaError` 的过程；真实坏源在 r3 版保留坏 `src` 时单击会被 `NotSupportedError` 立即拒绝（r4 E3a 已实证），必须靠 r4 新增的 `:1309–1318` 清源重试分支才能恢复（r4 E3b 实证）。r3 `error-scenarios-r3.json` 的 `clickCountFromDom` 未记录有效实测值（汇总显示 `null`），该缺口已在 r4 修复为 `detail.clickCountFromDom: 1` 并硬断言。真机真实 URL 失效（HTTP 403/过期签名）、真实解码损坏与弱网中途断流仍需装包实测（`[U]`）。
- **E4 首轮误判与修正记录（诚实披露测试迭代）**：E4 第一版曾用 `step(1)`（走 `SWITCH` 三格 1140ms 动画）配 3.5s URL 延迟，结果观测到第 3 次 URL 请求，排查日志确认第 3 次请求发生在 `__mtNativeMedia('play')` 注入**之前**，属于 `step(1)` 切歌流程自身的请求而非守卫漏放；随后将 E4 改为**直接调用生产函数 `playSong(song2, list, 1)`**（与 `onended`/后台 `stepNow` 相同入口，消除动画定时器时序干扰）并用 `songUrlDelayMs=1200` 在明确的切歌间隙注入 `'play'`，E4 重测通过，随后 E1–E4 全套重跑 **4/4 PASS**（定稿 JSON 即修正后的结果）。

#### B. 原生 JVM 新增专项 N10–N12（在 `wb-r3-native-results.json` 中与 N1–N9 共 **12/12 PASS**；N1–N9 原有用例在新代码上全部回归通过，机制不变，摘要见 §4.10.4 表结构，本轮 N1–N12 一次全过）

| 用例 | 测试意图 | `detail` 原始数据 | 结论 |
| --- | --- | --- | --- |
| **N10**（建议 1） | 服务降级后：① 切歌间隙内先触发被拒重试，再在解除拒绝后验证 `fgRetryRunnable` 成功时**是否误发 `play`**；② 非切歌态对照组验证恢复成功后**原有补发 `play` 能力未被破坏** | `transRetryStillRejected: {fg:false, internalFg:false}` → 解除拒绝后 **`transRetrySuccess: {fg:true, internalFg:true, wl:true, playSentAfterBaseline: 0}`**（切歌间隙补回前台持锁但**向 WebView 发出 `play` 次数为 0**）；对照组 **`nonTransRetrySuccess: {fg:true, wl:true, playSentAfterBaseline: 2}`**（非切歌态正常补发 `play` 恢复） | **PASS**（切歌不误发、非切歌照常恢复） |
| **N11**（建议 2） | 模拟「`stopEverything()` 后、`onDestroy()` 执行前」同一服务实例被复用窗口。测试桩新增 `SysHooks.deferStopDestroy`（`setDeferStopDestroy` 命令）人工挂起延迟销毁回调：`STOP` 动作 → 服务仍在 AMS 列表中（`live=true`）但 `msActive=false`（因 `stopEverything:570` 置 inactive）；随后向**同一实例**投递 `STATE` 恢复 intent / MediaSession `onPlay` 回调 | 初始 `{msActive:true, hash:873490271}` → `afterStopInDestroyWindow: {live:true, msActive:false, fg:false, wl:false, hash:873490271}` → 恢复后 **`afterStateIntentReuse: {msActive:true, fg:true, wl:true, hash:873490271, sameInstance:true}`**（对象 identityHash 不变铁证）；MediaSession 回调路径 **`viaMediaSessionCallbackReuse: {beforeMsActive:false, afterMsActive:true, sameInstance:true}`** | **PASS**（同实例复用重激活生效） |
| **N12**（必修配套原生侧验证） | 服务处于「外部焦点暂停 15min 保持前台」状态时（即 `fg=true, wl=false, notifOngoing=true` 挂起中），收到前端失败收停发来的 `explicitPause:true, playing:false` 同步包——验证原生从 15min 保持切换到 **3s 显式降级** | 3.8s（15min 保持中）`{fg:true, wl:false, notifOngoing:true}` → 收到失败显式暂停同步 3.5s 后 **`{fg:false, internalFg:false, wl:false, notifOngoing:false, msActive:true}`** | **PASS**（彻底排除「失败走 15min 保持不降级」路径） |

- **桩测试边界说明（诚实声明）**：N11 中的「`onDestroy` 延迟窗口」是通过给测试桩加 `deferStopDestroy` 开关**人工延迟调用服务 `onDestroy`** 构造出的可控复用窗口（真实 Android 系统是否给出足够长的 AMS 同实例复用窗口受系统回收时机影响，标记 `[U]`）；桩内 `MediaSession` 增加了 `isActive()` 与 `setActive()` 状态记录（`MediaSession.java` 桩补 `public boolean isActive() { return active; }` 使 Kotlin 属性 `mediaSession.isActive` 编译链接通过，对应真实 Android SDK 的 `isActive()` 方法签名）。

#### C. 回归套件（T1–T5、M1–M6 与喜欢列表 T1–T13）

> **历史轮次提示**：本 C 节以下三条保留的是 r3 当轮回归数值存档（例如 T 场景 `ct` 与 `fg=false` 毫秒、M 场景 `ct` 范围均为 r3 值）；**当前 r4 最新回归实测**已全面更新至 **§4.9**（T1–T5 / M1–M6 全部取自 `results-final-r4.json` / `results-extra-final-r4.json`）与 **§4.12.5**（含 r4 N1–N12 12/12、喜欢列表 T1–T13 13/13）。

- **T1–T5（5/5 PASS，详表已更新在 §4.9.1）**：终态全部 `paused=false, playBtnPlaying=true, serviceForeground=true, wakeLockHeld=true`，`startFgFailures=0`、`pageErrors=0`；各场景 `fg=false` 采样**全部出现在首次进入前台之前的起播准备阶段**（T1 `18/500ms`、T2 `52ms`、T3 `20ms`、T4 `74ms`、T5 `57–3400ms`），**进入前台后 0 次掉出前台**；T5 切歌慢网窗口 `7.0–10.8s` 内 `fg=false` 计数为 **0**。
- **M1–M6（6/6 终态全在播，详表已更新在 §4.9.2）**：终态全部 `ct` 在 `10.705–19.841s`，`paused=false, fg=true, wl=true`，`startFgFailures=0`、`pageErrors=0`；所有手动暂停注入均立即生效且随后的恢复均稳定长播，无一例 4s 自发暂停。
- **喜欢列表正确性 T1–T13（13/13 单一脚本一次全 PASS，结果 `liked-correctness-final-r3.json`，脚本 `test-liked-correctness-r3.mjs` 31,024 B / `05:04:15.419`）**：本轮直接在新 r3 主脚本中修正了上一轮 r2 脚本里的两处测试笔误（T11 期望首项 id 修正为 `100000+700=100700`、T13 `openPage` 补 Android UA 参数使 `IS_ANDROID=true` 并断言 `isAndroid`），**不再依赖两个 JSON 文件拼接**，一次跑完 13/13 PASS（详表与 r2 勘误说明见 §5.7）。
- **性能基准 r3 重跑（4 个基准 JSON 全部晚于代码定稿，详表见 §5.6）**：同一晚 05:07–05:12 串行完成 `local-bench-final-r3.json`（`05:07:03.976`）、`scen2-final-r3.json`（`05:08:25.780`）、`local-bench-pre-r3.json`（`05:10:38.417`）、`scen2-pre-r3.json`（`05:12:50.667`），4 个进程退出码 `B1–B4` 全为 `exit=0`（运行日志 `bench-r3-run.log` 末尾 `=== ALL DONE 2026-12-24 05:12:50.686 ===`）。说明：轨道 B 脚本执行顺序仍是**先 final 后 pre**（pre 为优化前历史快照 `index-pre-like-opt.html` 对照），4 个文件 mtime 均晚于 `04:56:26.711`。

---

### 4.11.5 本轮编译、语法、patch 交叉编译铁证与 `[U]` 未真机验证清单

**全部验证在代码定稿之后执行（代码锁定于 `04:56:26.711`）**：

1. **三阶段真编译（`compile-all.ps1` 退出码 0，javac → kotlinc 2.0.21 → javac）**：
   - `javac1.log`（**0 B**，mtime **`04:57:02.567`**）、`ktc.log`（**0 B**，mtime **`04:57:04.219`**）、`javac3.log`（**0 B**，mtime **`04:57:10.897`**）——0 字节日志代表 0 错误/警告输出，且三个时间戳**全部晚于代码定稿 `04:56:26.711`**。
2. **前端内联 JS 语法检查（`syntax-check-result.json`）**：`%TEMP%\mt-ktc\syntax-check-result.json`（112 B，mtime **`04:57:18.295`**）内容：`{"total":2,"checked":2,"syntaxErrorCount":0,"errors":[],"mtime":"2026-12-23T20:57:18.293Z"}`（UTC `20:57:18.293` = 本地 **`04:57:18.293`**，晚于定稿）——2 个内联 `<script>` 全部通过 Node `vm.Script` 语法编译。
3. **`patch-android.mjs` 双跑幂等 + 生成代码交叉编译（`run-patch-test.ps1` 退出码 0，控制台输出 patch 执行成功与 `Cross-compile of patch-android output .kt files exit=0`）**：
   - `%TEMP%\mt-ktc\classes-kt-cross\`（位于包目录 `xyz\mtzoey\music\` 下，加上 `EdgeToEdgeKt` 共 **9 个 `.class` 文件**）生成于 **`04:57:25.869`–`.919`**：`MtMediaService.class` **32,751 B**（比 r2 的 32,364 B 增大，对应新增 3 处重激活后的 897 行源码）、`MainActivity.class` 7,039 B。
   - **独立只读正则复核当前 `sim-patch-final\app\src\main\AndroidManifest.xml`（1,130 B，mtime `04:57:18.713`）**：五项权限 `INTERNET`、`FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_MEDIA_PLAYBACK`、`WAKE_LOCK`、`POST_NOTIFICATIONS` 出现次数**各为 1**，`.MtMediaService` **1** 次、`mediaPlayback` **1** 次、`__APP_PACKAGE__` 残留 **0**；生成后的 `MtMediaService.kt` 与 `MainActivity.kt` 中 `__APP_PACKAGE__` 残留也**均为 0**。
   - **脚本输出 JSON 字段诚实披露**：`patch-test-result.json`（**147 B**，mtime `04:57:26.099`）内容为 `{"run1Exit":0,"permissionCountsVerified":true,"verifiedAt":"2026-12-24 04:57:26.036","manifestLineCount":22}`。经核对 `run-patch-test.ps1` 末尾源码，**其中 `run1Exit = 0` 与 `permissionCountsVerified = $true` 两个字段都是脚本末尾硬编码字面量**（非动态捕获的真实 `$LASTEXITCODE` 或动态比对布尔值），仅 `manifestLineCount: 22` 与 `verifiedAt` 为运行时动态取值。因此本手册不把该 JSON 的字面量字段当作证据，幂等通过结论以上述**脚本控制台输出、独立正则复核 manifest 计数（全为 1）与 `04:57:25` 交叉编译产出的 9 个真实 `.class` 文件**为铁证。
4. **测试进程清理核查**：本轮共使用 10 个测试桥 JVM（`wb-r3-native` 用 18926 等共 5 个、`E1–E4` 用独立 JVM 18930–18933 等 4 个及主测试 JVM 等，端口覆盖 `18921–18926` 与 `18930–18933`），**测试结束后已全部停止**，用 `Get-NetTCPConnection -State Listen` 实测 **`18921–18933` 剩余监听数为 `0`**（与测试无关的系统 `tailscaled.exe` 未动）。

**`[U]` 本轮代码未在 Android 真机验证的项目（必须在装包后实测确认）**：
- `[U]` 真机真实媒体失败（无版权歌曲返回空 URL、URL 签名过期 HTTP 403、真实损坏音频解码失败、播放中途弱网断流触发真实 `MediaError`）下 `<audio>` 的 `paused`/`error` 行为，以及是否稳定 3s 后退出前台（`stopForeground(DETACH)`）、释放 WakeLock、通知变为可滑走。
- `[U]` 真机上播放失败后**一次点击播放键**重试（包括锁屏/耳机 `PLAY_PAUSE` 恢复）是否 100% 一次成功、不弹多余 toast 或不卡 loading。
- `[U]` 真机 Android 12+/15+ 及 HyperOS 等厂商 ROM 在降级后后台恢复时 `startForeground` 的真实拒绝策略、15s 重试窗口内 `fg`/`wl` 实际表现，以及 `ForegroundServiceStartNotAllowedException` 的 logcat 实际情况（官方限制说明见 `https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start?hl=en`）。
- `[U]` 真机 AMS 在 `stopEverything()` 后、`onDestroy()` 前重新唤醒复用同一 `Service` 实例的真实时序概率，以及复用后锁屏卡片与蓝牙耳机按键是否确实恢复可用（N11 为桩延迟销毁窗口内验证）。
- `[U]` 真机滑掉最近任务/旋转时 Activity `onDestroy` 与 `onTaskRemoved` 的系统回调先后顺序与 WebView 销毁时点；真机 `POST_NOTIFICATIONS` 首次播放系统权限弹窗 UI；真机长时间后台 LMK 回收行为。需用 `adb logcat` 过滤 `MtMediaService`、`ForegroundService`、`ActivityManager`、`MediaSession` 与 `chromium` 实测。

---

## 4.12 第四轮审查（WorkBuddy 05:29–05:33 复审 B）：1 项必修 + 2 项建议修复与真实坏源闭环验证档案（2026-12-24）

### 4.12.1 审查结论、修改范围与文件指纹

- **审查结论**：WorkBuddy 确认 r3 主体已落地（`playing` 含 `!audio.error`、`settleNativePlaybackFailure` 与 5 处原有调用点、原生 `fgRetryRunnable` 切歌间隙不发 `play`（`MtMediaService.kt:218`）与前端 `:1343` 双保险、`MediaSession` 重激活 `setActive(true)` 三处、建议 3 文档口径，及 N10/N11 证据），但仍判定 **B（还有问题）**：必须修 **1 项**——**真实 `audio.error` 终态下点播放键无法重试（会一直失败，不是「点一次即可」）**；另有 **2 条建议**——建议 1（E3 的「根因实证」表述过高，应校准为状态组合仿真、证据改引真实坏源探针，并修 `clickCountFromDom: null`）与建议 2（`onerror` 终态重试若复用 `songUrlCache`，须先删该曲缓存条目，避免 4 分钟内重复命中过期签名/坏源 URL）。
- **根因（WorkBuddy 无头 Edge 实测与本侧复核一致）**：`playSong` / `audio.onerror` 进入终态后，`<audio>` 元素上**仍保留着出错的旧 `src` 与 `MediaError`（`code=4`）**，而 `audio.paused` 在 `settle` 后虽已变为 `true`，但 r3 的 `nativePlayAudio()` 看到 `audio.paused || audio.ended || audio.error` 为真就直接 `audio.play()`。Chromium 对**仍带不可播放 `src` 和 `MediaError`** 的元素调用 `play()` **不会重新加载资源**，而是立即 `reject NotSupportedError` 且**不发 `loadstart`**，失败再次落入 `nativePlayAudio` 的 `.catch → settleNativePlaybackFailure()`——用户点多少次都失败，只能切歌。
- **为什么只有两类情况在 r3 能恢复、而真实坏源不能**：① **无 URL 终态（E1）**：`playSong` 无 URL 分支已移除 `src`，点击走「无 `src`」分支调 `playSong(current)` 重新请求 URL，故能一次恢复；② **r3 的 E3 仿真**：测试脚本在点击前**手动把 mock `error` 清成 `null`** 且元素原本 `src` 依然有效，故能恢复；③ **真实 `audio.error` 终态**两者均不具备（`src` 残留 + `MediaError` 非空且无人清除），故在 r3 必陷入死循环。
- **本轮改动边界（严格只改指定文件）**：本轮**只改了 `public/index.html` 一个代码文件**，净增 **10 行**（3,558 → **3568 行**），内容仅为 `nativePlayAudio()` 最前的 `audio.error` 清源重试分支；**未新增任何函数或新功能，未改任何界面与样式**。其余代码文件本轮**一字未改**（由下表脚本实测大小、mtime 与 SHA-256 佐证），因此未重跑 Kotlin 编译，JVM 桥测试复用已编译且对应的 `classes-java` / `classes-kt` 产物。版本号五处均保持 **`0.2.7`**，未做任何 git 写操作。

| 文件 | 本轮是否改动 | 行数 | 字节数 | mtime | 说明 |
| --- | --- | --- | --- | --- | --- |
| `public/index.html` | **是（净增 10 行）** | 3568 | 187541 | 2026-12-24 05:40:25.876（**当前全部代码文件最大 mtime**） | 仅 `nativePlayAudio()` 新增 `:1309–1318` 分支 |
| `MtMediaService.kt` | 否 | 897 | 39070 | 2026-12-24 04:56:12.888 | SHA-256 前 16 位 `E997749BCE8AC39C`，与 r3 定稿同一文件，复用已编译类 |
| `MainActivity.kt` | 否 | 101 | 3912 | 2026-12-24 03:55:38.838 | 与 r3 相同，本轮未动 |
| `patch-android.mjs` | 否 | 209 | 9139 | 2026-12-24 03:55:39.276 | 与 r3 相同，本轮未动（前轮已验证实跑 3 次幂等，Kotlin diff=0） |

### 4.12.2 真实 HTTP 404 根因探针（E3a）：Chromium 真实坏源状态与直接 `play()` 行为实证

- **测试方法（零 `MediaError` 替身）**：用 Playwright 驱动本机桌面无头 Edge（Chromium 真实 `HTMLMediaElement`），先让歌曲 `101` 从正常音频 `/track101.wav` 起播，再切到测试曲目 `777`，使其返回的媒体地址为 `https://cdn.test/bad-404-audio`。测试在 `run-e2e.mjs:234–239` 对 `cdn.test/bad-404-audio` 路由返回 **HTTP 404 响应**（`route.fulfill({ status: 404, ... })`）。由 Chromium **原生网络栈与媒体加载器真实处理该 404 响应**并产生 `MediaError`，全程 **NO `error` getter override、NO 手动 `dispatchEvent`、NO synthetic `MediaError` 构造**（脚本 `evidenceKind` 字段为 `REAL_HTTP_404_NO_ERROR_SUBSTITUTE`）。
- **测试环境边界（诚实说明）**：该 404 状态码由本机 Playwright 路由拦截层注入网络栈（而非公网真实 CDN 服务器返回），但浏览器媒体元素内部的资源加载、`MediaError` 产生、`paused`/`readyState`/`networkState` 状态流转与 `play()` 拒绝全部由**真实 Chromium 内核独立完成**，不经过任何 JS 层伪造。真机公网 CDN 返回 403/过期签名或真实音频解码失败场景仍列为 `[U]` 待装包验证。
- **E3a 关键实测结果**（摘自 `25168 B` 的 `error-scenarios-r4.json` 中 `E3a_real_404_probe_direct_play_rejects`）：

| 观测项 | E3a 实测值（脚本直接读取字段） |
| --- | --- |
| 业务 `onerror` 处理前 window capture 快照 | `pausedBeforeAppHandler = false`（即 `paused=false`，Chromium 真实坏源自然状态，非 getter 构造），`MediaError.code = 4`（`MEDIA_ERR_SRC_NOT_SUPPORTED`） |
| 业务收停 + 3s 降级后（点击前终态） | `<audio>`: `paused=true, errCode=4, readyState=0, networkState=3, hasSrc=true, srcPath=/bad-404-audio`；原生: `fg=false, internalFg=false, wl=false, notifOngoing=false, fgFails=0`（降级链完全正常） |
| 探针动作（不碰产品代码，仅 `a.pause(); a.play()`） | Promise settle 结果：`{"ok":false,"name":"NotSupportedError","message":"The element has no supported sources."}`（立即拒绝 `NotSupportedError`） |
| 探针后立即 / 最终元素状态 | `pausedRightAfter=true, errCodeRightAfter=4, readyStateRightAfter=0, networkStateRightAfter=3`；`finalAudio = {"paused":true,"errCode":4,"readyState":0,"networkState":3}` |
| 探针窗口内是否重新加载资源 | `loadstartCountDuringProbe = **0**`，`mediaNetworkRequestsDuringProbeCount = **0**`（**0 次 `loadstart`、0 次新媒体网络请求**），探针窗口交互记录仅 `pause()、play()` 各 1 次 |

这组数据证明了两件关键事实：① Chromium 在真实 404 坏源下业务处理前确实处于 `paused=false, errCode=4`（与 WorkBuddy 无头 Edge 实测相互印证）；② 只要不清除残留坏 `src` 与 `MediaError`，即使已经 `pause()` 落为 `paused=true`，紧接着调用 `play()` 依然**立即 `NotSupportedError`、0 `loadstart`、0 媒体请求**——单纯 `pause()` 后 `play()` 在真实坏源上走不通，必须先卸载坏源并重新取址。

### 4.12.3 必修 1 + 建议 2 落地：清源重取 URL 分支（`public/index.html:1309–1318`）

- **代码位置**：插入在 `nativePlayAudio()` 的 `ensureNativeNotificationPermission()`（`:1308`）之后、所有既有逻辑之前，完整逐字源码已列于 §4.7 代码块（`:1309–1311` 为注释，`:1312–1318` 为分支代码）。
- **执行链路（建议 1 与建议 2 一次落地）**：
  1. **检测 `audio.error`（`:1312`）**：只有元素真的带有 `MediaError` 时才进入；正常的暂停/恢复、切歌过渡、无 `src` 恢复完全走原有路径，**零额外网络请求、零行为变化**（回归 T1–T5/M1–M6 全部通过佐证）。
  2. **建议 2：先删当前曲当前音质的缓存 URL（`:1314`）**：`try { songUrlCache.delete(urlKey(current.id, currentQuality())); } catch(e){}` —— `songUrlCache` 定义于 `:1416`，`urlKey` 定义于 `:1418`（生成 `"${id}|${level}"` 形式的键，`playSong` 内 `:1461` 计算 `level/key`）。`playSong` 在 `:1463` 有 **4 分钟 TTL** 缓存命中判定：若不删此键，`playSong` 会直接命中 `cacheSongUrl` 刚缓存的坏源 URL，根本不会发起新的 `/api/song/url` 请求。删掉该键后 `playSong` 在 `:1464` 判定 `!res` 为真，于 **`:1467` 必发新的 `/api/song/url?id=...&level=...` 请求**获取最新签名 URL（同时顺带解决原签名 URL 过期问题）。
  3. **借 `playSong` 完整卸载坏源并自然清零 `MediaError`（`:1315`）**：`playSong` 先 `abort` 旧取址请求（`:1448`）、清 `nativeExplicitPause`（`:1449`）、置 `nativeTrackTransition = true`（`:1450`）并递增 `playSeq`（`:1451`，自动使任何旧 `play().catch` 因 `mySeq !== playSeq` 失效不误报失败）、更新队列索引（`:1452`），随后执行 **`audio.pause()`（`:1453`）→ `audio.removeAttribute('src')`（`:1454`）→ `audio.load()`（`:1455`）**。`removeAttribute('src')` + `load()` 是 HTML 规范中卸载媒体资源、重置资源选择算法的标准方式，Chromium 执行后自然把只读的 `audio.error` 重置为 `null`（E3b 实测恢复后 `errCode: null`，全程无任何测试代码手动改 `error`）。
  4. **无 `current` 兜底收停与立即返回（`:1316–1317`）**：若 `audio.error` 非空但连当前曲目对象 `current` 都不存在（极端异常态），调 `settleNativePlaybackFailure()`（`:1316`）保证原生服务按显式失败走 3s 降级释放；最后 `return`（`:1317`）确保不会落入下方 `:1331` 对残留坏源直接 `audio.play()` 的老路。
- **三入口一次恢复覆盖**：
  - 屏幕播放键：`#playBtn.onclick`（`:1835–1842`）在 `:1841` `if(audio.paused || audio.ended || audio.error) nativePlayAudio()` 汇入；
  - 原生锁屏/耳机/通知栏「播放」：`__mtNativeMedia` `'play'` 分支在 `:1343` `if(!nativeTrackTransition) nativePlayAudio()` 汇入（切歌间隙守卫仍然生效，不会与切歌冲突）；
  - 原生「播放/暂停」切换键：`__mtNativeMedia` `'toggle'` 分支在 `:1347` 条件成立时调 `nativePlayAudio()` 汇入。E5 对 `'play'` 与 `'toggle'` 两个原生桥入口分别做了真实 404 降级后的单次调用恢复测试。

### 4.12.4 建议 1 落地：定性校准与 `clickCountFromDom` 修复核对

- **E3 定性全面校准为「状态组合仿真」**：本节上方 §4.11 已加入总校准声明，并修改了 §4.11 背景 bullet（`rawErrorLast` 段）、`nativePlayAudio` 行号对照、§4.11.4 表 E3 行与方法披露段；§7.1 汇总表同步区分「r3 E3 状态组合仿真」与「r4 E3a/E3b/E5 真实 HTTP 404 无替身验证」。根因证据统一改引 **r4 E3a 真实 HTTP 404 探针**（`windowCapturePausedBeforeAppHandler: false, realMediaErrorCodeAtTerminal: 4`）与 **WorkBuddy 无头 Edge 实测**。
- **`clickCountFromDom` 实测非 null 且硬断言为 1**：测试脚本通过页面内 DOM `click` 事件计数器（`state.domClickCount`）在点击前后的差值计算 `clickCountFromDom`（`error-scenarios-r4-test.mjs:267`），并在断言条件里硬编码 `clickCountFromDom === 1`（同文件 `:278`）：
  - r4 E1 `detail.clickCountFromDom` = **`1`**（同时断言 `=== 1` 通过）；
  - r4 E3b `detail.clickCountFromDom` = **`1`**（同时断言 `=== 1` 通过）。

### 4.12.5 r4 验证总表（产物 mtime 全部晚于当前最大代码 mtime `2026-12-24 05:40:25.876`）

#### A. 前端失败/出错与坏源重试专项 E1/E2/E3a/E3b/E4/E5（6/6 PASS，`pageErrors` 全 `[]`）

结果文件：`%TEMP%\mt-e2e\error-scenarios-r4.json`（**25168 B**，mtime **`2026-12-24 05:43:02.448`**，`generatedAt = 2026-12-23T21:43:02.446Z`）。测试脚本：`%TEMP%\mt-e2e\error-scenarios-r4-test.mjs`（24585 B，mtime `2026-12-24 05:42:17.385`），公共驱动 `run-e2e.mjs`（21164 B，mtime `2026-12-24 05:41:12.260`）。

| 用例（结果 JSON `name`） | JVM 桥端口 | 测试设计（替身与无替身边界明确标注） | 关键实测结果（脚本直接读取 JSON `detail`） | 结论 |
| --- | --- | --- | --- | --- |
| `E1_no_url_terminal_single_click_retry` | 18930 | 单首队列接口返回无 URL 触发 `playSong` 无 URL 终态 → 3s 降级后恢复接口 → **DOM 单击一次 `#playBtn`** | 0.5s `paused=true, explicitPause=true`（3s 防抖内 `fg=true, wl=false`）→ 4s `fg=false, wl=false, notifOngoing=false` → 一次点击后 `paused=false, srcPath=/track201.wav, currentTime=2.074s, fg=true, wl=true`；`detail.clickCountFromDom = **1**`（断言 `===1`） | **PASS** |
| `E2_play_promise_reject_catch_terminal` | 18931 | 在 `audio.play` 上武装 `NotSupportedError` 拒绝：E2a 覆盖 `playSong` 内 `.catch`（含重试），E2b 覆盖 `nativePlayAudio` 内 `.catch`（独立行验证降级） | E2a：0.5s `paused=true, explicitPause=true` → 3.8s `fg=false, wl=false` → 一次点击恢复 `paused=false, currentTime=2.148s, fg=true`；E2b：0.5s 同样 `paused=true, explicitPause=true` → `label=E2b_beforeEnd_3_3s_plus`（tPage=12217ms）`fg=false, internalFg=false, wl=false, notifOngoing=false` | **PASS** |
| `E3a_real_404_probe_direct_play_rejects` | 18932 | **真实 HTTP 404 根因探针（零替身）**：好源起播 → 切真实 HTTP 404 URL → 终态降级 → 探针 `a.pause(); a.play()` | window capture `pausedBeforeAppHandler=false, errCode=4`；3.8s 降级 `fg=false, wl=false`；直接 `play()` 立即 reject `NotSupportedError`，**`loadstartCountDuringProbe=0`、新媒体请求 `0` 次**，`networkState=3`（完整字段见 §4.12.2） | **PASS** |
| `E3b_real_404_source_single_click_retry` | 18933 | **真实 HTTP 404 完整产品单击重试（零手动清错/零手动清缓存/零手动 load）**：好源起播 → 777 返回真实 HTTP 404（URL 已写入 `songUrlCache`）→ 终态 3s 降级 → 恢复 `/api/song/url` 正常返回新 URL 后**只执行一次 `playBtn.click()`** | 点击前 `songUrlCache` 中缓存的 URL 实测为 `https://cdn.test/bad-404-audio`（确为坏源地址，证明未靠缓存侥幸绕过）、元素 `errCode=4, paused=true`，原生已降级 `fg=false, wl=false, notifOngoing=false` → 点击后新发出 `/api/song/url` 请求 **1 次**（参数 `id=777`，相对点击延迟 9ms）→ 新媒体请求 **1 次**（`path=/track777.wav, status=206, 延迟=114ms`，**不再请求坏源 URL**）→ 恢复后 `srcPath=/track777.wav, paused=false, errCode=null（自然清零）, currentTime=2.577s, readyState=4, playBtnPlaying=true, fg=true, wl=true, notifOngoing=true`；`detail.clickCountFromDom = **1**`（硬断言 `===1`） | **PASS** |
| `E4_frontend_guard_play_during_transition` | 18934 | 慢网切歌过渡中通过 `__mtNativeMedia('play', 0)` 注入外部播放指令，验证切歌守卫 | `earlyPlaysAfterBridgeInGap: []`（间隙额外起播 0 次），`audioPlayEventTimesMs: [1334,2790]`（恰好 2 次：旧歌起播 1 次 + 新歌切完起播 1 次），自然完成后 `srcPath=/track102.wav, currentTime=2.815s, fg=true, wl=true` | **PASS** |
| `E5_native_bridge_play_and_toggle_real_error_retry` | 18935 | **原生桥 `'play'` 与 `'toggle'` 在真实 404 MediaError 终态下的恢复**（无替身，不手动清错/清缓存）：两轮分别让 777、778 进入真实 404 终态降级，再分别只调用一次桥命令 | 第 1 轮：调用前 `errCode=4, fg=false, wl=false` → 仅调一次 `__mtNativeMedia('play', 0)` → 新 URL 请求 `1` 次 → 恢复 `srcPath=/track777.wav, paused=false, errCode=null, currentTime=2.428s, fg=true, wl=true`；第 2 轮：778 坏源降级（`errCode=4, fg=false`）→ 仅调一次 `__mtNativeMedia('toggle', 0)` → 新 URL 请求 `1` 次 → 恢复 `srcPath=/track778.wav, paused=false, errCode=null, currentTime=1.669s, fg=true, wl=true` | **PASS** |

#### B. 原生 JVM 桥 N1–N12（12/12 PASS，本轮复跑确认 r4 前端未破坏任何原生链路）

结果文件：`%TEMP%\mt-e2e\wb-r4-native-results.json`（**8615 B**，mtime **`2026-12-24 05:46:13.292`**，端口 `18926`，`generatedAt = 2026-12-23T21:46:13.290Z`），测试脚本 `wb-r4-native.mjs`（21354 B，mtime `2026-12-24 05:42:18.189`）。N1–N9 在 r4 前端下全部回归通过（冷启动零权限请求、外部焦点 5.3s 保持前台续播、显式暂停降级与耳机恢复重试、15s 重试耗尽收停、无 WebView 全动作防僵尸、STATE 1.5s 宽限、正常通知动作、滑任务停服与旋转保留）。重点关注的建议项实测 `detail` 原文：

- **N10（建议 1，`fgRetry` 切歌间隙成功不发 `play`）**：`{"beforeTransGap":{"fg":false},"transRetryStillRejected":{"fg":false,"internalFg":false},"transRetrySuccess":{"fg":true,"internalFg":true,"wl":true,"playSentAfterBaseline":0},"nonTransRetrySuccess":{"fg":true,"wl":true,"playSentAfterBaseline":2}}`（切歌间隙 `playSentAfterBaseline: 0`，非切歌对照组 `2`，证明切歌不误发与非切歌恢复能力均保持）。
- **N11（建议 2，`stopEverything` 后同实例复用重激活 `MediaSession`）**：`{"initial":{"msActive":true,"hash":1289827239},"afterStopInDestroyWindow":{"live":true,"msActive":false,"fg":false,"wl":false,"hash":1289827239},"afterStateIntentReuse":{"msActive":true,"fg":true,"wl":true,"hash":1289827239,"sameInstance":true},"viaMediaSessionCallbackReuse":{"beforeMsActive":false,"afterMsActive":true,"sameInstance":true}}`（`afterStopInDestroyWindow` 中 `msActive:false`，`afterStateIntentReuse` 与 `viaMediaSessionCallbackReuse` 中 `msActive:true` / `beforeMsActive:false→afterMsActive:true` 且 `sameInstance:true`、服务实例 hash `1289827239` 全程不变）。注：测试桩中 `stopEverything` 内 `setActive(false)` 对应源码为 `MtMediaService.kt:570`（`applyState` 内另一处为 `:421`）。
- **N12（外部焦点 15min 保持中被失败显式暂停打断）**：`{"duringExternalFocusHoldAt3_8s":{"fg":true,"wl":false,"notifOngoing":true},"afterFailureExplicitSyncAt3_5s":{"fg":false,"internalFg":false,"wl":false,"notifOngoing":false,"msActive":true}}`（从 `{fg:true, wl:false, notifOngoing:true}` 的保持前台态，在收到失败显式暂停 3.5s 后降级为 `fg:false, internalFg:false, wl:false, notifOngoing:false`）。

#### C. 其余回归、语法与幂等验证汇总

| 验证项 | r4 实测结果 | 产物文件与 mtime |
| --- | --- | --- |
| T1–T5（5/5 PASS） | 全部终态 `paused=false` 且 `fg/wl/btn/ongoing/msActive` 全 `true`、`startFgFailures=0`、`pageErrors=0`、首次进前台后 `fg=false` 为 0；逐场景 `ct`、事件明细与 `fg=false` 采样数组见 §4.9.1（数据已 100% 换为 r4） | `%TEMP%\mt-e2e\results-final-r4.json`（108540 B，`2026-12-24 05:44:00.402`） |
| M1–M6（6/6 PASS） | 同全绿终态；M5（`M5_ext_gain1_pause_then_click` 外部永久 `gain=1` 抢焦后用户手动点播放键）一次恢复后长播至 `ct` 约 11.40s；详表见 §4.9.2 | `%TEMP%\mt-e2e\results-extra-final-r4.json`（195411 B，`2026-12-24 05:44:34.238`） |
| 喜欢列表正确性 T1–T13 | **13/13 PASS（无并行负载独跑）**；首轮与十余浏览器并行跑时 12/13（仅 T1 首行耗时 `189ms` 超脚本 `<100ms` 阈值，业务计数全对），独跑 T1 为 `77ms`。完整披露与 13 项实测数据见 §5.7 | `%TEMP%\mt-liked-perf\liked-correctness-final-r4.json`（3976 B，`2026-12-24 05:46:48.086`） |
| 喜欢列表性能基准 4 批（B1–B4） | 4 批全部 `exit=0` 串行跑完（`bench-r4-run.log` 末行 `ALL DONE` `05:54:55.872`），均晚于代码定稿 `05:40:25.876`；A–H 等全场景中位数与 5 次明细见 §5.6（优化效果保持，无回退） | `local-bench-final-r4.json` / `scen2-final-r4.json` / `local-bench-pre-r4.json` / `scen2-pre-r4.json`（mtime 见 §5.6 / 附录 B.2.1） |
| 前端内联 JS 语法检查 | `total=2, checked=2, syntaxErrorCount=0`（2 个内联 `<script>` 块用 Node `vm.Script` 编译 0 语法错） | `%TEMP%\mt-ktc\syntax-check-result.json`（112 B，`2026-12-24 05:43:28.813`） （另有独立保存的 `%TEMP%\mt-e2e\syntax-check-r4.json`（46 B，mtime `2026-12-24 05:40:38.997`）记录 checked:2, syntaxErrorCount:0, errors:[]，同样晚于代码定稿） |
| Kotlin 编译与 `patch-android.mjs` | 本轮 `MtMediaService.kt`、`MainActivity.kt`、`patch-android.mjs` **零改动**（大小、mtime、SHA-256 与 r3 一致），故未重跑 Kotlin 编译，JVM 桥测试复用 `%TEMP%\mt-ktc` 下同一批已编译类；`patch-android.mjs` 幂等与 Manifest/权限校验沿用前轮 3 次实跑幂等（diff=0）结论，并经 WorkBuddy 上轮确认 | 文件规格见 §4.12.1 表 |

### 4.12.6 测试边界与未真机验证项（`[U]`）

- **已验证（本机自动化）**：真实 Chromium `HTMLMediaElement` 在收到 HTTP 404 响应时的真实 `MediaError(code=4)`、`paused=false`、降级释放 FGS/WakeLock/常驻通知，以及产品代码 `nativePlayAudio` 经「删缓存 + `playSong` 卸载清源重取 URL」后单击一次恢复播放（DOM `click` 计数 `1`）。
- **测试边界（不夸大为真机全链路）**：① `/api/song/url` 接口的 JSON 响应由测试路由 mock 返回（模拟服务端重新签发可用 URL），真实后端接口与鉴权链路不在本测试覆盖内；② 媒体 404 状态由本机 Playwright 路由返回给 Chromium 网络栈（非真机公网 CDN 403/签名过期），但媒体加载报错与 `HTMLMediaElement` 状态流转全部由 Chromium 原生完成；③ 原生服务与 FGS/WakeLock 限制跑在 JVM 模型桩上，非真机 Android 系统服务。
- **未真机验证 `[U]`（需陛下装包后真机确认）**：真机公网 CDN 返回 403 / 过期签名 URL / 真实音频文件损坏解码失败 / 弱网中途断流时，点一次屏幕播放键、耳机/锁屏媒体键或通知栏播放键能否一次重试成功并自动回前台；真机 Android 12+ 后台 FGS 启动限制与豁免行为、通知权限系统弹窗交互。真机 logcat 验证留待陛下装包后进行。

---

## 4.13 第五轮审查（WorkBuddy 复审结论 B：2 项中风险建议 + 1 项测试断言加固）修复与回归档案（2026-12-24）`[S][E]`

### 4.13.1 五审结论、修改范围与定稿文件指纹

- **审查背景与分工**：五审是 WorkBuddy 在 05:33 完成第四轮复审之后继续进行的复审（用户转述未给出五审新的起止时钟时间，故此处**不臆造起止时刻**，仅记录 WorkBuddy 自报用时 **2m42s** 与自报消耗 **7.97 积分**——该消耗仅为 WorkBuddy 审查侧消耗，与豆包实现侧分开记录），结论为 **B「还有问题」但无阻塞性必须修项**——确认 r4 必修（真实 `audio.error` 终态清源重取 URL 单击一次恢复，E3a/E3b/E5 真实 404 证据、活文档与代码闭环）与四审三项建议已全部落地。剩余 **2 项中风险建议 + 1 项低风险测试断言加固**尚未闭环，故暂未给 A。
- **Muse 拍板的修复决策**：三项全部本轮一起修掉。建议 1 明确拍板**最小改动方案**：只在 `nativePlayAudio()` 的 `audio.error` 分支内加 `SWITCH.running()` 守卫，**不改正常无 `audio.error` 切歌动画期间桥 `play`/`toggle` 的既有行为**，避免引入新回归。
- **修改边界严格守约**：
  - 产品代码只改了 `J:\MTMUSIC\MT-MUSIC-Android\public\index.html` 一个文件：由 r4 的 **3,568 行 / 187,541 B**（mtime `2026-12-24 05:40:25.876`）变为 **`3,571 行 / 188,031 B`**（`ReadAllLines` 口径，LF 换行数 `3571`，末尾单换行符；`split("\n")` 数组含末尾空串元素为 3,572 项，行号 1–3,571 对应前 3,571 项；mtime **`2026-12-24 06:51:11.282`**），**净增 +3 行、+490 B**（建议 1 新增 `:1313` 守卫行，建议 2b 新增 `:1981–1982` 注释与清缓存语句共 2 行；建议 2a 在 `:1483` 行内插入 `songUrlCache.delete(key)` 不增加行数）。
  - 原生 Kotlin 与打包脚本本轮 **0 改动**（`MtMediaService.kt` 897 行 / 39,070 B / `04:56:12.888`；`MainActivity.kt` 101 行 / 3,912 B；`patch-android.mjs` 209 行 / 9,139 B；`build-android.yml` 7,178 B），故本轮未重跑 Kotlin 编译与 patch 幂等性验证，如实继承 r3/r4 结论。
  - 五处版本号实测全部仍为 **`0.2.7`**（`package.json`、`package-lock.json` 顶层与 `packages[""]`、`src-tauri/Cargo.toml`、`src-tauri/tauri.conf.json`、`public/index.html` 关于框与 `APP_VERSION`）；未升版、未发版、未推 GitHub，**未执行任何 git 写操作**（未 `add`/`commit`/`push`/`reset`/`checkout`/`restore`，暂存区未动）。
  - 所有测试脚本与结果 JSON 均放在系统临时目录 `%TEMP%` 下，未向仓库新增测试文件；界面与其他三端目录零触碰。

### 4.13.2 建议 1（中风险）：错误态切歌动画期间桥 `play`/`toggle` 中止切歌重播旧歌——最小守卫修复 `[S][E]`

- **根因链复核（逐行对照源码）**：
  1. 歌曲 A 真实 404 进入终态后，`settleNativePlaybackFailure()`（`:1301–1306`）把 `nativeTrackTransition` 清为 `false` 并 `audio.pause()`，但 `audio.error` 保持 **4**、坏 `src` 保留；
  2. 用户点「下一首」触发 `SWITCH.go`（`:1742–1768`，动画总时长 `total = 1140` 见 `:1555`），动画期间 `SWITCH.go` 执行 `audio.pause()`（`:1756`），目标曲 `playSong(B)` 要等动画落位 `done()`（`:1761–1765` 内调 `playSong(queue[qIndex])` 于 `:1764`）才执行——所以**动画进行中 `current` 仍是 A、`audio.error` 仍为 4、`nativeTrackTransition` 仍为 `false`**；
  3. 此时蓝牙耳机/通知栏发来的桥指令：`'play'`（`:1342–1345`）在 `:1344` 只检查 `nativeTrackTransition`（false）便调 `nativePlayAudio()`；`'toggle'`（`:1347–1350`）在 `:1348` 因 `audio.paused || audio.ended || audio.error` 为真也调 `nativePlayAudio()`。而屏幕 `#playBtn.onclick` 在 `:1838` 早有 `SWITCH.running()` 守卫，两个原生桥入口没有这道对齐保护；
  4. 进入 `nativePlayAudio()` 的 `if(audio.error)`（`:1312`）分支后若直接执行 `playSong(current)`，目标是旧歌 A；而 `playSong` 第一行 `if(SWITCH) SWITCH.abort()`（`:1449`）调用 `abort()`（`:1677`）只做 `cleanup(a)`，**不调用 `a.info.done()`**（与正常播完走 `finish()` 于 `:1674` 调 `done()` 不同）。结果：B 永不播放、正在进行的切歌动画被吞掉、旧歌 A 被重试重播。
- **落点与守卫语义（`public/index.html:1313`）**：
  - 在 `nativePlayAudio()` 的 `if(audio.error){`（`:1312`）分支**第一行**插入：
    `if(SWITCH && SWITCH.running && SWITCH.running()) return; // 切歌动画期间不中止 SWITCH 去重试残留错误旧歌（与 #playBtn 守卫对齐，仅作用于 error 分支）`
  - **为什么不加在函数最前**（Muse 拍板理由，复核源码确认正确）：正常无 `audio.error` 的切歌动画期间 `nativeTrackTransition` 同样可能是 `false` 且 `audio.src` 仍在。若守卫放在 `nativePlayAudio()` 最前，正常切歌动画期间桥 `play`/`toggle` 的既有行为也会一并被改变；只放在 `audio.error` 分支内则**精确拦截「去重试残留坏源旧歌」这一错误路径**，正常切歌动画期的桥行为与 r4 完全一致（回归 E4 亦专门复测了切歌间隙桥守卫不受影响）。
- **r5 针对性回归证据（E6、E7，新增场景）**：A（id `780` / `782`）先用真实 HTTP 404 进入 `onerror` 终态降级，随后 `step(1)` 启动真实 `SWITCH.go` 切向 B（id `781` / `783`），在动画开始后约 `0.35s`（`bridgeRelT - tSwitchStart` 实测 `6516 - 6192 = 324ms`）通过原生桥 `__mtNativeMedia('play')`（E6）与 `__mtNativeMedia('toggle')`（E7）触发指令。实测关键断言全过：
  - 桥触发后动画未被中止：`runningImmediatelyAfterBridge: true`、`currentIdImmediatelyAfterBridge` 仍为本曲（780/782）、`runningAfterBridge350ms: true`；
  - 动画窗口内**零重播旧歌、零新 URL 请求、零意外 play 事件**：坏源媒体请求数 `0 / 0`、780/782 的 URL 请求数 `0 / 0`、动画剩余期意外 `play` 事件数 `0 / 0`（六项计数全部为 **0**）；
  - 动画自然结束后正常播放目标 B：`runningAtFinal: false`、`currentIdAtFinal: 781 / 783`、`srcPath: /track781.wav`（E6）与 `/track783.wav`（E7）、`paused: false`、`errCode: null`、`readyState: 4`、原生 `fg=true, wl=true`。全部 `pageErrors = []`。

### 4.13.3 建议 2（中风险）：失败路径坏 URL 缓存清理两处补齐（注意 `level` 溯源与删除时序）`[S][E]`

- **背景缺口**：r4 只在用户点击重试进 `nativePlayAudio` 的 `audio.error` 分支时才删 `songUrlCache`；但 `audio.onerror` 自动跳下一首分支与 `playSong` 的 `audio.play().catch` 当时都不删缓存，导致失败歌曲的坏签名/404 URL 会在 **4 分钟 TTL（`4 * 60 * 1000`，`:1464`）**内继续留在缓存中，后续其他路径仍可能命中它。r5 把清理前移到**失败发生当下**：
  1. **`audio.onerror` 顶部（`:1982`，注释在 `:1981`）**：在 `:1980` `if(!audio.src) return;` 空源守卫之后、`:1983` `failStreak++` 与 `:1984` `step(1, { animate:false })` 自动下一首 / `:1985` 终态收停**之前**，执行 `try { if(current) songUrlCache.delete(urlKey(current.id, currentQuality())); } catch(e){}`。
     - **为什么必须放在 `step(1)` 之前**：`step`（`:1543–1548`）→ `stepNow`（`:1536–1541`）→ `playSong(queue[qIndex])`（`:1540`）→ `setSongUI`（`:1374`）内同步执行 `current = song`（`:1376`）。一旦切到 B，`current` 就变成 B；若在 `step` 之后用 `current.id` 删缓存就会**误删 B 的缓存、留下 A 的坏缓存**。放在最前面（空源检查之后）保证删的是失败曲 A 当时的 id 与当时 `currentQuality()`（`:3476` 读取 `localStorage` 的 `mt-quality` 缺省 `standard`）对应键（`urlKey` 定义 `:1419`）。这一处同时覆盖 `onerror` 的自动下一首与终态收停两条路径。
  2. **`playSong` 的 `audio.play().catch`（`:1483`）**：在 `if(!audio.error && !audio.paused) return;` 终态判定之后、`settleNativePlaybackFailure()` 之前插入 `try { songUrlCache.delete(key); } catch(e){}`，使用**闭包常量 `key`** 而非 `current`/`currentQuality()`。
     - **为什么用闭包 `key` 最稳**：`key` 定义于 `:1462`（`const level = currentQuality(), key = urlKey(song.id, level)`），与本函数 `:1463–1470` 查缓存/写缓存用的是**同一个键**。无论 `await` 等待期间 `current` 是否被其他逻辑改动、或用户随后把 `mt-quality` 切到了别的音质档（只要 `seq === playSeq` 没被新 `playSong` 作废），删的都精准是本次发起且失败的 `(song.id, level)` 那一项，绝不会错删新切歌曲目或后来切换音质档的新条目。
- **对既有结论的同步订正与 E3b 断言更新**：r4 手册中「`onerror` 不清缓存」「`playSong` 在 `onerror` 时并不会自动清 `songUrlCache`」「坏缓存只在用户点击重试时才删除」等表述**自 r5 起全部废止**。点击分支 `:1315` 的 `songUrlCache.delete` 保留作为幂等双保险。由于坏 URL 缓存在失败时已提前清除，E3b 的旧断言「点击前 `cacheUrlBeforeClick` 等于坏源 URL」在 r5 下必然为 `null`——r5 脚本已把 E3b 该断言同步更新为 `cacheUrlBeforeClick === null`（实测 **`null`**，验证建议 2 生效），并保留「点击后恰好 1 次 `/api/song/url` 请求（收紧后 `=== 1`）+ 拿到好源 `/track777.wav` 起播 + `clickCountFromDom === 1`」的核心闭环断言，E3b 在 r5 通过。
- **r5 针对性回归证据（E8、E9，新增场景）**：
  - **E8（`onerror` 自动下一首前清缓存）**：id `785` 首次返回真实 404 坏源并进入缓存，触发 `audio.onerror` 自动下一首切到 id `786`；在 **3.0s** 读取缓存：`has785CacheAfterOnError: false`（失败曲 785 坏缓存已删）、`has786CacheAtSameTime: true`（新当前曲缓存未被误删）、`currentIdAtCacheCheck: 786`；早段与 6.8s 终段均播 `/track786.wav` 且原生 `fg && wl` 为 true。
  - **E9（`play().catch` 闭包 `key` 精确删除）**：预存 `790|standard` 与无关缓存 `999|standard`，缓存命中后注入单次 `audio.play()` reject，并在 `.catch` 微任务执行前把 `mt-quality` 临时改为 `lossless`（事后恢复 `standard`）。实测：`has790CacheBeforeCatch: true`、`hasStandardAfterCatch: false`（闭包 `key` 的 `790|standard` 已删）、`hasLosslessAfterCatch: false`、`has999OtherCacheAfterCatch: true`（无关条目完整保留）；catch 后 `paused:true, lastSync.playing:false, explicitPause:true`，3s 后原生 `fg/wl/notifOngoing` 全部 false（`audio.src` 保留 `track790.wav` 字符串属正常，因为 `settle` 只 `pause()` 不移除 `src`，重试时由 `:1313–1318` 清源分支卸载重取）。

### 4.13.4 建议 3（测试断言加固）：URL 请求次数收紧 `=== 1` 与 E5 终态字段补齐

- **关于「E3c」命名的如实勘误**：用脚本核对 r4 测试文件 `error-scenarios-r4-test.mjs`，实际用例名为 **`E1`、`E2`、`E3a`、`E3b`、`E4`、`E5` 共 6 个，不存在独立命名为 `E3c` 的用例**。WorkBuddy 看到的 `>= 1` 请求次数断言实际位于 **E3b**（点击后新 `/api/song/url` 请求次数）与 **E5**（桥 play 后与桥 toggle 后的新 `/api/song/url` 请求次数）共 **3 处**。
- **已完成的收紧改动**（仅改 `%TEMP%` 下 r5 测试脚本 `error-scenarios-r5-test.mjs`，不改动产品代码）：
  - 上述 3 处 `/api/song/url` 请求次数断言全部由 `>= 1` 收紧为 **`=== 1`**（机器复核 r5 脚本中此类请求次数 `>= 1` 残留为 **0** 处）。
  - **E5 两段恢复终态断言补齐**：在桥 `play` 恢复断言与桥 `toggle` 恢复断言中均新增 **`audio.readyState === 4`** 与 **`native.notifOngoing === true`** 检查（以及原有 `paused:false, errCode:null, fg:true, wl:true`），防止「看似恢复但媒体未真正可播（`readyState < 4`）或常驻通知未恢复显示」被漏检。
- **收紧后实测结果**：E3b 点击后新 URL 请求恰好 **1 次**；E5 桥 play 后 `777` 新 URL 请求 **`1`**、桥 toggle 后 `778` 新 URL 请求 **`1`（均为 1）**；E5 两段恢复后均实测 `readyState: 4, notifOngoing: true, fg: true, wl: true, errCode: null, paused: false`，恢复前两段均为 `fg: false, wl: false, notifOngoing: false, errCode: 4`。全部硬断言在收紧后依然一次通过（详见下方汇总）。

### 4.13.5 r5 全部回归验证数据、产物指纹与测试过程踩坑诚实复盘

#### A. 测试产物时效性核验（硬约束：所有 r5 结果文件 mtime 必须严格晚于产品代码最大 mtime `2026-12-24 06:51:11.282`）

- **产品代码最大 mtime**：`public/index.html` = **`2026-12-24 06:51:11.282`**（`mtimeMs = 1798066271282.1501`，字节 **188,031 B**，行数 **3572**）；原生 `MtMediaService.kt` 本轮未改（`04:56:12.888`）。

| r5 结果文件（`%TEMP%` 下） | 字节数 | mtime（UTC+8） | 是否晚于 `06:51:11.282` | 测试结果 |
| --- | --- | --- | --- | --- |
| `%TEMP%\mt-e2e\error-scenarios-r5.json`（E 系列） | **39,221** | **2026-12-24 07:00:32.701** | 是 | **10/10 `pass:true`**，`pageErrors` 全为 `[]` |
| `%TEMP%\mt-e2e\wb-r5-native-results.json`（N 系列） | **8,612** | **2026-12-24 07:03:02.865** | 是 | **12/12 PASS**（`NATIVE_R3_ALL_PASS = true, total = 12`） |
| `%TEMP%\mt-e2e\results-final-r5.json`（Bug #1 T1–T5） | **107,539** | **2026-12-24 07:04:02.444** | 是 | **5/5 PASS**（终态 `paused=false` 等全达标，`pageErrors` 全 `[]`） |
| `%TEMP%\mt-liked-perf\liked-correctness-final-r5.json`（喜欢正确性 T1–T13） | **3,976** | **2026-12-24 07:04:33.693** | 是 | **13/13 `pass:true`**（独跑 `exit=0`，`ALL_CORRECTNESS_PASS=true`） |
| `%TEMP%\mt-e2e\syntax-check-r5.json`（内联脚本 `vm.Script`） | **160** | **2026-12-24 07:05:46.689** | 是（代码定稿后重新生成） | `checked: 2, syntaxErrorCount: 0`，绑定 `indexHtmlMtimeMs = 1798066271282.1501` |

（上表 mtime 由脚本直接读取 `fs.statSync` 并取毫秒截断 `.fff` 口径生成，与 PowerShell `Get-Item` 一致；五个结果文件 mtime 均严格晚于 `2026-12-24 06:51:11.282`。）

#### B. E 系列（前端失败/出错场景专项，含真实 404 与新增 4 个场景）10/10 PASS 汇总

运行脚本 `%TEMP%\mt-e2e\error-scenarios-r5-test.mjs`（各场景独立 JVM 端口映射：E1 `18930`、E2 `18931`、E3a `18932`、E3b `18933`、E4 `18934`、E5 `18935`、E6 `18936`、E7 `18937`、E8 `18938`、E9 `18939`；脚本内置 `CONCURRENCY = 2` worker 池），整轮退出码 `exit = 0`，总耗时 **75.26s**，汇总输出 `E_R5_ALL_PASS = true`。

| 场景（r5 脚本 `name`） | 实测核心证据（字段值摘自 `error-scenarios-r5.json`） | 结论 |
| --- | --- | --- |
| E1 无 URL 终态单次点击重试 | 无 URL 终态后原生 3s 降级，点一次播放键 `clickCountFromDom=1` 即重新请求并起播，`pageErrors=[]` | **PASS** |
| E2 `play()` Promise 拒绝（.catch 与同步 throw 两组） | 两组均正确进入显式暂停收停（`explicitPause=true`）并最终恢复，`pageErrors=[]` | **PASS** |
| E3a 真实 404 探针：直接 `pause()+play()` 验证坏源根因 | 无替身真实坏源：`windowCapturePausedBeforeAppHandler=false`、`realMediaErrorCodeAtTerminal=4`、终态已降级；探针对带错元素直接 `play()` 立即拒绝（`NotSupportedError`）且不重新加载 | **PASS** |
| E3b 真实 HTTP 404 终态一次点击重试（断言已按 r5 提前清缓存更新并收紧） | 点击前 `cacheUrlBeforeClick=null`（建议 2 已在失败时提前删坏缓存）、`errCode=4`；点击一次（`clickCountFromDom=1`）后 `/api/song/url` 新请求 **`1` 次（断言 `=== 1`）**、拿到好源 `/track777.wav` 起播恢复前台保护 | **PASS** |
| E4 切歌间隙桥 `play` 守卫（`nativeTrackTransition=true` 场景） | `audioPlayEventTimesMs: [1228, 2836]`（仅初始起播与切歌完成后两次自然 `play`，桥指令后无提前播放），切歌正常完成 | **PASS** |
| E5 桥 `play` 与 `toggle` 在真实错误终态下的单次恢复（含新收紧断言） | 两处 `/api/song/url` 新请求次数收紧为 `=== 1` 后实测恰各 **1 次**；恢复后两段均 `readyState: 4, notifOngoing: true, fg: true, wl: true, errCode: null`；恢复前两段均降级完成 | **PASS** |
| **E6（新增）错误态切歌动画期间桥 `play`（建议 1）** | A(780) 真实 404 → `step(1)` 动画中桥 `play` → 动画不被吞（`runningAfterBridge350ms:true`）、旧歌不重播（坏源请求 `0`、780 URL 请求 `0`、意外 play 事件 `0`）→ 动画结束目标 781 起播（`srcPath:/track781.wav, paused:false, readyState:4, fg:true, wl:true`） | **PASS** |
| **E7（新增）错误态切歌动画期间桥 `toggle`（建议 1）** | A(782) 真实 404 → 动画期桥 `toggle` → 动画不被吞、旧歌零重试（坏源请求 `0`、782 URL 请求 `0`、意外 play 事件 `0`）→ 动画结束目标 783 起播（`srcPath:/track783.wav, paused:false, readyState:4, fg:true, wl:true`） | **PASS** |
| **E8（新增）`onerror` 自动下一首前清坏缓存（建议 2）** | 缓存实测 `has785CacheAfterOnError:false, has786CacheAtSameTime:true, currentIdAtCacheCheck:786`（只删 A 不删 B）且目标曲持续正常播放 | **PASS** |
| **E9（新增）`play().catch` 用闭包 `key` 精确删缓存（建议 2）** | 缓存实测 `hasStandardAfterCatch:false, has999OtherCacheAfterCatch:true`；切音质后仍删对原条目；3s 后 `fg/wl/notifOngoing` 全 false | **PASS** |

#### C. 原生 N1–N12、Bug #1 T1–T5、喜欢正确性 T1–T13 与喜欢性能基准口径

- **N1–N12 原生 JVM 状态机（`wb-r5-native.mjs`，连 `18926` 端口真实 Kotlin `sim.BridgeServer`）：12/12 PASS**。关键值与 r4 一致：N10 切歌间隙重试补前台后 `playSentAfterBaseline = 0`（非切歌对照组 `2`）；N11 同服务实例停服后重唤醒 `sameInstance:true` 且 `mediaSession.isActive` 从 `false` 恢复为 `true`；N4/N12 外部焦点保持/失败显式同步后 3s `fg=false, wl=false, notifOngoing=false`。结果 JSON 为 `wb-r5-native-results.json`（8612 B / mtime `2026-12-24 07:03:02.865`，取 `fs.statSync` 毫秒向下取整值，与 §4.13.5 表 A 及附录 B.1.1 完全一致）。
- **Bug #1 桌面 Edge + JVM 焦点回归 T1–T5（`node canonical-4s-test.mjs final-r5`）：5/5 PASS**（结果 `results-final-r5.json`，`exit=0`，耗时约 30.44s）：`T1_throttle4s_DELAYED`、`T2_dual_focus_pingpong`、`T3_external_call_transient`、`T4_manual_pause_resume_matrix`、`T5_slow_network_next` 五个场景终态全部 **`paused=false`、`playBtnPlaying=true`、`serviceForeground=true`、`pageErrors=[]`**（T3 终态 `ct=7.625s`）。
- **M1–M6 附加压力测试（6 场景）本轮未重跑**：仍引用 `results-extra-final-r4.json`（195,411 B / mtime `2026-12-24 05:44:34.238`）。原因：r5 未改 `MtMediaService.kt` 与音频焦点/前台保持逻辑，M1–M6 数据属于 **r4 代码基线（`05:40:25.876`）** 的实测存档，本文如实标注其基线归属，**不将其冒充为 r5 重跑结果**。同理，**喜欢列表九场景性能基准**（`local-bench-final-r4.json` 等 4 个 `*-r4.json`）也是 **r4 代码基线**数据：r5 未触碰喜欢列表拉取、缓存、SWR、DOM 渲染链路，故未在 r5 上重跑性能基准（详见 §5.6 顶部基线说明）。
- **喜欢列表正确性 T1–T13（在 r5 代码上独跑重跑）：13/13 PASS**。脚本 `%TEMP%\mt-liked-perf\test-liked-correctness-r5.mjs`（输出 `liked-correctness-final-r5.json`），在无其他并行浏览器负载下单独执行，退出码 `exit=0`，输出 `ALL_CORRECTNESS_PASS = true`，耗时 **24.47s**；13 条记录全部 `pass:true` 且 `detail.errs` 均为 `[]`。T1 `firstRowMs = 77ms`（`< 100` 阈值内），T7 `checkMs = 222ms`，T8 `fastMs = 42ms / afterMs = 58ms`，T13 通知权限 `coldCalls:0, afterFirstPlay:1, afterRepeatPlay:1`（逐项表见 §5.7.2）。测试结束后脚本自身 HTTPS server 已正常关闭，全程未触碰系统 443 上既有的 2 个系统级监听进程。
- **内联脚本语法检查**：`public/index.html` 的 **2 个**内联 `<script>` 块经 `new vm.Script(...)` 编译检查 **`syntaxErrorCount: 0`**（结果文件 `syntax-check-r5.json` 在 r5 代码定稿后重新生成，并校验 `indexHtmlMtimeMs === 1798066271282.1501`）。

#### D. 测试夹具自身问题与失败轮次诚实披露（不作为通过证据）

本轮回归过程并非一次全绿，中途两次失败均为**测试夹具与机器负载问题**，产品代码自 `2026-12-24 06:51:11.282` 定稿后**未再修改过任何一行**，复盘如下供后来者避坑：

1. **首次运行：测试脚本漏传 `mockStats` 与页面 `__testCustom` 未初始化（夹具缺陷）**：复制 r4 脚本新增 E6/E7 时漏给这两条用例的 options 写顶层 `mockStats` 对象（E1–E5 原本都有），导致路由回调里 `mockStats.interceptedBadUrlRequests++` 抛出未捕获 TypeError，Node 主进程提前退出（首跑仅约 20.56s 即中断）；同时 E6–E9 直接给 `window.__testCustom` 挂字段但未先初始化该对象，触发页面内报错，且 `run-e2e.mjs` 的 `browser.close()` 位于 `runScenario` 函数末尾——事件回调一旦抛错跳过 `browser.close()`，残留的无头浏览器 WebSocket 会挂住 Node 事件循环不退出（残留进程已手动清理）。修复方式：E6/E7 补 `mockStats` 默认对象、`routeBadUrlFor` 内加 `if (mockStats)` 判空保护、页面注入初始化里确保 `window.__testCustom` 已初始化、并在 r5 E 系列脚本末尾加显式 `process.exit`（传正确退出码）。
2. **第二次运行：10 个场景全并行（10 个 Chromium + 10 个 JVM 同时跑）导致 CPU 过载、3s 定时器时间漂移**：10 个场景用 `Promise.all` 同时并发时本机 CPU 被打满，页面 `setTimeout` 与事件打点严重漂移（例如安排在 0.5s 的快照实际在 `tPage` 约 4259ms 才执行），3s 显式暂停降级在预定采样时刻尚未反映到 JVM `/status`，造成 E1–E5 大面积误报 FAIL。**该过载失败轮的输出已单独存档为 `%TEMP%\mt-e2e\error-scenarios-r5-attempt1-overload.json` 备查（明确不作为有效通过证据；它与最终通过结果 `error-scenarios-r5.json` 是两个不同文件，互不覆盖混淆）**。修复方式：改为 **`CONCURRENCY = 2` 的 worker 池**（同时最多 2 个场景跑，其余排队），重新跑正式一轮即 **10/10 全部 PASS**。
3. **E3b 断言随预期行为变化正常更新（非掩盖失败）**：如 §4.13.3 所述，建议 2 生效后坏缓存在失败时已提前删除，故 E3b 的「点击前缓存存有坏源 URL」断言自然更新为「点击前缓存已清为 `null`（`cacheUrlBeforeClick === null`）」，核心的一次点击恢复、新 URL 请求次数 `=== 1` 与好源起播断言保留并收紧通过。
4. **收尾清理核验**：正式定稿回归跑完后实测 `sim.BridgeServer` 测试 JVM 进程 = **0**、`18921–18926` 与 `18930–18939` 测试端口监听 = **0**、无头 `--headless` Edge 进程 = **0**；系统 443 端口原有的 **2 个系统既有监听**保持原样未动。

### 4.13.6 本轮未真机验证项与边界清单（`[U]`，禁止与模型/仿真验证混淆）

- 本节及上文所有 `[E]` 证据均来自 **Windows 桌面无头/有头 Edge（Chromium 内核）+ Playwright 网络路由注入的真实 HTTP 404 响应 + JVM 运行真实 `MtMediaService.kt` 编译类的 `sim.BridgeServer` 仿真桥**，**不是 Android 真机运行验证**。以下各项仍为 **`[U]`（真机未验证）**：
  1. `[U]` 真机 CDN 403、签名过期或音频解码失败进入 `audio.error` 时，Chromium WebView 版本差异下的 `paused`/`error.code` 行为与一次点击恢复表现（本地 E3a/E3b 已验证桌面 Edge 的 404 场景，但公网真实 CDN 403 与解码失败字节流不同）。
  2. `[U]` 真机在错误态切歌 1140ms 动画期间，蓝牙耳机按键、车机按键、锁屏媒体控制与通知栏按钮真实派发的指令时序（本地 E6/E7 通过 JS 桥 `__mtNativeMedia` 直接派发验证守卫逻辑，真机 Android MediaSession 回调队列与触控焦点并发未在实体手机上实测）。
  3. `[U]` 真机 `onerror` 自动下一首与坏 URL 缓存清理在弱网/抖动网络下的实际表现（本地 E8/E9 为桌面受控路由模拟）。
  4. `[U]` 小米 12S / HyperOS 及其他 Android 12+/15+ 设备上，后台 `startForeground` 限制、15min 外部焦点保持窗口结束后的恢复豁免判定、划卡杀服务时 MediaSession 与 FGS 的真实回收时序。
  5. `[U]` Android 13+ 真机通知权限弹窗首次弹出交互与拒绝后的媒体控制可见性（JVM N1 与前端 T13 仅验证桥调用次数与时机）。
  6. `[U]` M1–M6 附加压力场景与喜欢列表九场景性能指标未在本轮 r5 代码上重跑（沿用 r4 基线数据，非 r5 实测）。

---

## 5. 致命 Bug #2 档案：冷启动打开「我喜欢的音乐」耗时 4 秒以上

### 5.1 现象与定位要求

- **用户现象**：真机冷启动 App 后打开「我喜欢的音乐」，加载歌曲列表要 **4 秒以上**。
- **用户指定要求**：① 先定位是接口请求慢，还是列表渲染/图片解码堵主线程，**给出分段耗时数据**；② 优化到明显快于现在；缓存歌单、分页/虚拟化、图片尺寸等手段任选，但**必须说明取舍**；③ 报告优化前后数据。
- **边界**：只优化 Android 端前端加载策略；接口与线上服务端文件本轮只读核查（`J:\MT-MUSIC` 未改一字）；不升版不推送。

### 5.2 优化前代码与加载链路实录（快照 `index-pre-like-opt.html` 逐行摘录）

优化前快照文件保存在 `%TEMP%\mt-liked-perf\index-pre-like-opt.html`（177,832 字节，内容为「Bug #1 已修复、Bug #2 尚未优化」的基线版本），与修复后文件的 diff 集中在歌单缓存/预热区域（相对远端 main，`index.html` 在 #2 部分净增约 157 行、删 25 行）。其优化前的核心代码如下（行号为快照行号）：

**1. `rowLiked.onclick` 强串行入口（快照 3246–3249 行）：**

```js
$('rowLiked').onclick = async () => {
  const data = await loadPlaylists();
  if(data?.liked) openPlaylist(data.liked, '我喜欢的音乐'); else toast('还没有登录');
};
```

- 在 `await loadPlaylists()` 完成之前，**连 `openPlaylist` 都不会进入**，因此也不会执行 `showPage('list')`——如果用户点「我的」后 `/api/playlists` 还没回来，用户会一直停留在「我的」页干等，没有任何骨架屏反馈。

**2. 优化前 `loadPlaylists()`（快照 3197–3207 行，当前定稿同逻辑在 3198–3208）：**

- 先查内存 `playlistsData`；没有再查 `localStorage` 的 `'mt-cache-playlists'`（`lsGet(..., 24*3600*1000)`，24 小时 TTL）；
- 若命中 LS：设 `playlistsData = c; playlistsAt = 0`（注意 `playlistsAt = 0` 使 `Date.now() - playlistsAt > 5*60*1000` 成立，会触发 `schedulePlaylistsRefresh()` 在空闲时后台刷新列表），返回 `Promise.resolve(playlistsData)`；
- 若 LS 也没有：走 `refreshPlaylists()`（发 `/api/playlists` 网络请求，用 `playlistsPromise` 去重并发列表请求）。
- **可见：`loadPlaylists()` 只缓存了「歌单列表」和「liked 歌单元信息」，从来没有缓存「歌单里的曲目数组」！**

**3. 优化前 `openPlaylist`（快照 3213–3245 行）：**

```js
async function openPlaylist(playlist, title, backTo){
  const seq = ++listSeq;
  resetListScroll();
  if(backTo) listBackPage = backTo;
  else if(currentPage !== 'list') listBackPage = currentPage;
  else if(!listBackPage) listBackPage = 'mine';
  $('listTitle').textContent = title;
  showPage('list');
  const cached = memGet('pl:' + playlist.id, 5 * 60 * 1000); // 只查内存 Map（5分钟TTL），不查 localStorage！
  if(cached){
    renderTrackList(cached);
    bindListClick(cached);
    // 后台刷新，有变化再重绘
    api('/api/playlist?id='+playlist.id).then(r=>r.json()).catch(()=>null).then(data=>{
      if(!data || seq !== listSeq) return;
      const tracks = data.tracks ?? [];
      memSet('pl:' + playlist.id, tracks);
      if(tracks.length !== cached.length || tracks[0]?.id !== cached[0]?.id){ // 只比长度和第一首 id！
        renderTrackList(tracks);
        bindListClick(tracks);
      }
    });
    return;
  }
  $('listBody').innerHTML = skeletonRows(8);
  const data = await api('/api/playlist?id='+playlist.id).then(r=>r.json()).catch(()=>null); // 裸 api，无请求去重、无 30s 防重
  if(seq !== listSeq) return;
  const tracks = data?.tracks ?? [];
  if(data) memSet('pl:' + playlist.id, tracks);
  // 随后渲染曲目或空态（省略几行）
```

**4. 优化前冷启动 boot 预填队列代码（无 `mt-last-song` 时）与缓存脱节：**
- 当 `localStorage` 里有 `mt-last-song`（上次播放的歌曲）时，boot IIFE 直接 `setSongUI(last)` 并 `return`（当前定稿同结构在 3481–3490 行），**不预拉喜欢列表曲目**。
- 当没有 `mt-last-song`（如全新安装首次启动、或清过数据）时，boot IIFE 执行 `await loadPlaylists()` → 拿到 `data.liked.id` → **裸调 `api('/api/playlist?id=' + data.liked.id)` 来预填播放队列 `queue`**。这个裸调用有两个致命缺陷：
  1. **不写曲目缓存**（不经过 `memSet('pl:...')`，也不写任何 localStorage 曲目缓存），拉回来的 500 首曲目只用于填 `queue` 变量；
  2. **与 `openPlaylist` 互不感知、不做请求去重**：它在 `loadPlaylists()` resolve 时立刻发出，如果用户恰好也在此时点击「我喜欢的音乐」，就会与 `openPlaylist` 的 `/api/playlist` **同 URL 并发撞车**（5.3.2 节有铁证时间线）！

**5. 优化前就「已经存在」的渲染与图片机制（切勿写成“本次新增”）`[S]`：**

| 机制 | 当前定稿位置 | 优化前是否已有 | 说明 |
| --- | --- | --- | --- |
| 首批 40 条 + `IntersectionObserver` 分片加载 | `renderTrackList`（3031–3059 行） | **已有**（pre 基准所有场景 `rowsFirstBatch` 全部实测为 **40**） | 每次向 `.listMore` 哨兵前插入 40 条 `.srow`；`IntersectionObserver`（root 为列表滚动容器 `listBody`、rootMargin 400px）在接近底部时追加下一批，首屏不满一屏时 rAF 补批 |
| 列表点击事件委托 | `bindListClick`（3007–3022 行） | **已有** | 在 `$('listBody')` 上绑一个点击处理器，通过 `e.target.closest('.srow')` + `data-i` 找索引，不为 500 行逐个绑 onclick |
| 缩略图尺寸与小图懒加载 | `songRowHTML`（2820–2828 行） | **已有** | `imgUrl(s.cover, pickImgSize(52))` 请求 52px 档缩略图，带 `loading="lazy" decoding="async"`；头部封面 `pageHeadHTML`（3060 行起）也是 `lazy` + `decoding="async"` + `pickImgSize(84)` |

### 5.3 根因定位：不是主线程/图片慢，而是「缓存缺失 + 强串行 + 双请求碰撞与预检推迟」

#### 5.3.1 基准测试环境与方法（可复现）

测试脚本与产物位于 `%TEMP%\mt-liked-perf\`（详见附录 B）：
- **本地 HTTPS Mock 服务**：绑定 `127.0.0.1:443`（经核实系统 `tailscaled.exe` 仅监听其自身 Tailscale IP `100.85.216.112` 与对应 IPv6，不占 `127.0.0.1:443`，两者互不冲突），用 `cert.mjs` 的 `makeSelfSigned` 生成自签 TLS 证书。
  - 通过 Edge 启动参数 `--host-resolver-rules=MAP tauri.localhost 127.0.0.1, MAP mtzoey.xyz 127.0.0.1, MAP p1.music.126.net 127.0.0.1` 把页面源、API 源、封面图源全部映射到本地 `127.0.0.1`，并加 **`--no-proxy-server`** 绕过本机系统代理，确保 **100% 本地回环、零外网流量**。
  - 在服务端按请求方法与路径人为注入固定延迟，模拟不同网络/服务端档位（单位 ms）：

    | 档位 `PROFILES` | `optDelay`（OPTIONS 预检服务端延迟） | `plsDelay`（`/api/playlists`） | `pltDelay`（`/api/playlist`） | `dailyDelay`（每日推荐） | `imgDelay`（封面图） |
    | --- | --- | --- | --- | --- | --- |
    | `netZero` | 0 | 0 | 0 | 0 | 0 |
    | `moderate` | 200 | 1200 | 1800 | 500 | 150 |
    | `severeCold` | 300 | 2200 | 2400 | 800 | 250 |
    | `img4s` | 200 | 1200 | 1800 | 500 | **4000** |

- **测试素材**：500 首模拟曲目 JSON（字段与 `mapSong` 输出一致），封面图是真实生成的 **120×120 JPEG**（canvas 绘制渐变与文字导出）。
- **测量方法**：每组场景跑 **5 次独立全新 BrowserContext**（`D_img4s_blockTest` 跑 3 次），清除彼此状态；每次喂入该场景预设的相同 `localStorage` 初值；`viewport 412×892, deviceScaleFactor:2, isMobile:true, hasTouch:true`；先 `goto` 等 350ms（或指定 `bootWaitMs`），`page.tap('#tabMine')` 后等 800ms，再 `page.tap('#rowLiked')`。用 `MutationObserver` 记录：
  - `listOnAt`：`#page-list` 获得 `on` class（切到列表页）的时刻；
  - `firstRowAt`：`#listBody .srow` 首次出现的时刻（同时记录 `rowsFirstBatch`）；
  - `imgsReadyAt`：首批前 12 行 `<img>` 全部完成 `load` 且 `img.decode()` 解码 Promise resolve 的时刻。
  - 服务端为每个请求记 `tIn`（收到请求）与 `tOut`（`res.end` 写完响应）。最终结果取各指标 **5 次中位数 `med`**（同时保留 `runs` 逐次明细）。**所有 post 测试所有轮次的 `pageErrors` 全部为 0。**

#### 5.3.2 核心取证：首行前的 ~4 秒到底花在哪？（含对反常指标 `pltFulfilledToFirstRowMs` 的深挖）

先看基准汇总数字里最扎眼的一组对比（单位 ms，`med` 中位数）：
- 有列表缓存的 A 场景：首行 **2026ms**，服务端 `/api/playlist` 耗时 `pltGetServerMs=1808ms`，预检段 `optSeg=209ms`，首行 `pltFulfilledToFirstRowMs = 5ms` → **2026 ≈ 213（点击到服务端收到 GET）+ 1808（服务端处理）+ 5（解析与首屏 DOM）**，分毫不差！
- 无列表缓存冷启动的 B 场景：首行 **3955ms**，但指标却显示 `plsDoneRelClickMs = 133ms`、`clickToListPageMs = 136ms`（点击后 136ms 列表页就切出来了）、`toPltReq = 340ms`、`srvGet = 1808ms`、`pltFulfilledToFirstRowMs = 1812ms`！
- **疑点**：既然服务端在 `tClick + 340 + 1808 = tClick + 2148ms` 就把响应写完了，为什么第一行 DOM 直到 `tClick + 3955ms` 才出现？中间多出来的 **1812ms 是主线程卡顿/渲染慢吗**？

**为查清这 1812ms，在整理本文档时专门补做了一次只读仓库的页面级 `fetch` / `Response.json()` 打点诊断**（临时脚本放在 `%TEMP%`，跑完即删除，未改任何仓库文件；同样参数 `moderate`、LS 仅 `mt-cookie`，页面 `domReady` 后 350ms 点「我的」、再 800ms 点喜欢）。实测完整双向时钟如下：

**服务端收到的请求记录（相对点击时刻 `tClick` 的毫秒偏移）：**

| seq | 方法 | 路径 | `tIn`（服务端收到） | `tOut`（服务端发完响应） | 来源解读 |
| --- | --- | --- | --- | --- | --- |
| 1 | OPTIONS | `/api/login/refresh` | -1656 | -1450 | 冷启动页面加载即发的登录态刷新 |
| 2 | OPTIONS | `/api/playlists` | -1591 | -1386 | boot IIFE 的 `loadPlaylists()` |
| 3 | OPTIONS | `/api/update?...` | -1569 | -1354 | 冷启动更新检查 |
| 4 | OPTIONS | `/api/hot` | -1568 | -1354 | 首页热搜预拉 |
| 5 | GET | `/api/login/refresh` | -1448 | -1042 | 预检后 GET |
| 6 | GET | `/api/playlists` | -1384 | **-180** | `/api/playlists` 在点击前 180ms 返回 |
| 7 / 8 | GET | `/api/update` / `/api/hot` | -1353 | -948 | 更新/热搜 GET |
| 9 / 10 | OPTIONS→GET | `/api/recommend/daily` | -844（OPT）→ -634（GET） | -133 | 点「我的」时 `goTab('mine')` 发的每日推荐 |
| **11** | **OPTIONS** | **`/api/playlist?id=3778678`** | **-176** | **23** | **第 1 个 `/api/playlist` 的预检：由 boot 预填队列裸请求在 `t=-177ms` 发出！** |
| **12** | **OPTIONS** | **`/api/playlist?id=3778678`** | **2** | **211** | **第 2 个 `/api/playlist` 的预检：由 `rowLiked` → `openPlaylist` 在 `t=0ms` 点击后发出（`OPTIONS` 于 `t=211ms` 已拿到 200 响应）！** |
| **13** | **GET** | **`/api/playlist?id=3778678`** | **25** | **1829** | **第 1 个 GET（boot 裸预拉）：`t=25ms` 服务端收到，`t=1829ms` 响应写完** |
| **14** | **GET** | **`/api/playlist?id=3778678`** | **1831** | **3631** | **第 2 个 GET（`openPlaylist` 的）：OPTIONS 明明 `211ms` 就完成了，它的 GET 却被推迟到 `t=1831ms`（恰好是第 1 个 GET 响应写完 `1829ms` 之后 2ms）才从浏览器发出！** |

**页面 JS 内部事件记录（同一时钟，相对 `tClick`）：**

```text
t=-177ms  jsonParsed /api/playlists → 同一毫秒 fetchCall /api/playlist?id=3778678  ← boot 裸预拉发出（第 1 个请求）
t=0ms     likeClickEvent（用户点击 #rowLiked 的捕获阶段 click 事件）
t=0ms     openPlaylistEnter id=3778678（因为 loadPlaylists 在 -177ms 已缓存好，立即 resolve！）
t=2ms     fetchCall /api/playlist?id=3778678（openPlaylist 检查 memGet 为 null → 铺骨架 → 发出第 2 个请求）
t=1832ms  fetchHeadersBack /api/playlist（第 1 个请求的响应头到达页面）
t=1833ms  jsonParsed /api/playlist tracks=500 ← ★ 第 1 份完整的 500 首曲目数据在点击后 1833ms 就已经在页面手里了！
          但它被 boot 裸预拉代码拿去填 queue 了，没有写 mem/LS 缓存，openPlaylist 根本没有 await 这个 Promise！
t=3633ms  fetchHeadersBack /api/playlist（openPlaylist 等的那第 2 个请求的响应头才姗姗来迟）
t=3634ms  jsonParsed /api/playlist tracks=500（第 2 份重复数据解析完成）
t=3636ms  openPlaylistExit rows=40 ← 首屏 40 行 DOM 渲染完成（从 jsonParsed 到渲染完仅 2ms！）
```

**这一组时间戳同时锤死了三件事（全部 `[E]` 实证）：**

1. **根本不是渲染或图片解码堵主线程**：
   - `openPlaylist` 从拿到解析好的 500 首数组（`jsonParsed` 于 `3634ms`）到首屏 40 行 `.srow` 全部插入 DOM（`openPlaylistExit rows=40` 于 `3636ms`）只用了 **2ms**！
   - 对照单请求的 A、C 场景（不会撞车），`pltFulfilledToFirstRowMs`（这次拿的是同一个请求的 `tOut` 对比）稳定在 **5–6ms**（其中还包含响应网络尾包传输和微任务调度）。纯前端本地渲染（`netZero` 预热后）更是 **3–4ms**。
2. **首行 ~4 秒的真正构成 = 「串行拿 liked id（如未命中）」+「两份无去重并发 `/api/playlist` 撞上 Chromium 预检/同 URL 调度推迟，迫使 `openPlaylist` 白等第二个请求」**：
   - 当存在第 1 个 `/api/playlist`（boot 裸预拉）在飞时，第 2 个同 URL 请求虽然 `OPTIONS` 在 `t=211ms` 就返回了 200，但它的 **`GET` 直到第 1 个 GET 完整结束（`tOut=1829ms`）后的 `t=1831ms` 才被浏览器发给服务端**（或者如 D pre 基准中单次观察到的 `preflight` 被拉长到 715ms——本质都是同 URL 并发非简单请求在缺少 `Access-Control-Max-Age` 预检缓存时的客户端请求排队/推迟现象）。
   - **诚实边界 `[U]`**：上述「第二个 GET 推迟到第一个响应结束后才发出」的**现象和因果关系已由服务端 `tIn/tOut` 与页面 `fetchCall/fetchHeadersBack` 双向时间戳交叉实锤**；但 Chromium 网络栈内部具体是哪一段 CORS/预检队列逻辑（例如 preflight cache 写入前对同 URL 后续请求的挂起策略）导致的串行化，本轮**没有进一步抓 `chrome://net-export` 或逐行阅读 `net/cors` 源码定位具体类名**。本文如实记录已证实的现象与边界条件（带自定义头、无 `Access-Control-Max-Age`、同 URL 并发），不编造 Chromium 内部机制名称。
   - 也正是由于存在第二个请求被推迟约一整轮 `pltDelay`（1800ms），B/G/H pre 场景的首行全部落在 **3940–4025ms**（明细：B `[3955, 3943, 3981, 3940, 3974]`、G `[3945, 3971, 3971, 3959, 3942]`、H `[4016, 4025, 4009, 3992, 3988]`）——这就是为什么用户感觉「每次冷启动都要 4 秒以上」，而不是 2 秒！
3. **`pltFulfilledToFirstRowMs` 在双请求场景下的读数是假的（统计口径陷阱）**：
   - `bench-local.mjs` 第 200–201 行找请求的逻辑是：
     `const pltGetAfter = pltGetsAll.find(n => tClick && n.tIn >= tClick - 20) || pltGetsAll[0];`
     它取的是**点击时刻 `tClick` 后（容差 -20ms）第一个到达服务端的 `/api/playlist` GET**——在 B pre 里这选到的是 **`in=25ms` 的 boot 第 1 个请求**（它的 `tOut = 1829ms`）；
   - 而 `firstRowAt` 却是 **`openPlaylist` 死等自己的第 2 个请求（`out=3631ms`）完成后才更新的时间**；
   - 于是脚本用「第 2 个请求的首行时间」减去「第 1 个请求的完成时间」，算出了 `3955 - 2143 ≈ 1812ms` 的假「返回后渲染延迟」。**同理，`pltPreflightMs`（`pltGetAfter.tIn - pltOpt.tIn`）在双请求里只反映了被选中那个请求的预检段，掩盖了另一个请求被推迟了 1600–1800ms 的真相。**

#### 5.3.3 根因总结（四条叠加，按机制权重排序）

1. **根因 1：曲目接口请求无去重 + boot 裸预拉不写缓存 + 无预检缓存导致同 URL 双请求碰撞推迟**（贡献：把本可 ~2s 的场景拉长到 ~4s；B/G/H 中 `openPlaylist` 放掉了第 1.83s 就到手的第 1 份数据，死等第 3.63s 才回来的第 2 份数据）。
2. **根因 2：曲目只缓存内存 `mem`（TTL 5 分钟），无 localStorage 持久化**（贡献：跨冷启动 100% miss；切后台 `enterBackgroundRelease` 里 `mem.clear()` 后回前台也 miss）。因此二次启动、退出重进都要重新吃满网络耗时。
3. **根因 3：`rowLiked.onclick` 先 `await loadPlaylists()` 才进 `openPlaylist` 的串行依赖**（贡献：当点击快于 `/api/playlists` 返回时，必须先等歌单列表接口返回才能拿到 `liked.id` 发曲目请求；在 `await` 期间用户停留在「我的」页无反馈。在 B pre 中因点「我的」已提前触发 `loadPlaylists`，点击时只剩 133ms 尾巴所以切页为 136ms；但在 G pre（列表缓存未给而直接点）`clickToListPageMs` 达 **120ms**，H pre（快速点、列表未回）达 **182ms**，在更慢列表接口下会等得更久——因为服务端 `/api/playlists` 本身还要串行打两次网易云 eapi（`account/get` + `user/playlist`））。
4. **根因 4：SWR 比对粗糙与无预热/无 liked id 独立记忆**（贡献：旧 SWR 只比 `tracks.length` 和 `tracks[0]?.id`，歌单中间换歌但首尾和数量不变时检测不出更新；旧版没有主动利用空闲时间预热喜欢列表曲目，也没有把 liked id 单独持久化，导致想并发拉曲目都得先拉列表）。

**明确排除项**：
- ❌ 不是图片加载/解码阻塞文字首行（`D_img4s` 铁证，见 5.6 表：图片 4s 延迟下封面全就绪要到 `~12.7s`，首行文字根本不等它）。
- ❌ 不是 500 首一次性创建 DOM 导致卡顿（早已是 40 条一批的 `IntersectionObserver` 增量渲染，实测首批 40 行 DOM 插入只需 2–6ms）。
- ❌ 不是 `/api/playlists` 被重复请求多次（`loadPlaylists` 本身有 `playlistsPromise` 去重，T8 实测多次并发/触发 `/api/playlists` GET 始终只有 1 次）。问题出在 `/api/playlist` **没有**去重！

### 5.4 取舍决策：为什么不上「重型虚拟列表」或更激进的图片压缩？

| 手段选项 | 分析 | 本轮决策 |
| --- | --- | --- |
| **重型 DOM 回收虚拟列表（窗口化只渲染可视区 ~15 行）** | 首屏渲染本来就只有 **40 行**、耗时 **2–6ms**，占 4 秒总耗时的 **0.1%**！上了重型虚拟列表，收益趋近于 0，却会破坏现有 `.srow` 长按手势、`data-i` 索引点击委托、滚到底自动加载的 `IntersectionObserver` 哨兵与返回滚动位置恢复逻辑 | **不上**。保留现有 40 条分片 IO + 事件委托，把精力 100% 放在网络请求与缓存层（收益是秒级的） |
| **更激进压低封面尺寸 / 改格式** | 现有已是 `pickImgSize(52)`（适配 2x–3x DPI 下的小缩略图）+ `lazy` + `async` 解码；`D_img4s` 已证明图片再慢也不阻塞首行文字出现，图片只影响「首屏封面从灰块变清晰图」的时间（且浏览器有 HTTP 图片缓存，二次进入命中缓存后 356ms 内就绪） | **不改图片尺寸档位**，保持既有清晰度与懒加载策略 |
| **跨启动 localStorage 缓存 + 去重 + 预热 + 并发去串行** | 直接消除「每次冷启动都要等一次完整 `/api/playlist` 网络往返」以及「同 URL 双请求碰撞」，把绝大多数用户点击场景（二次启动、启动后看过播放页再点、只记 liked id）打到 **3–4ms 本地秒出** 或把首次无缓存场景从 ~4s 压到网络硬下限 **~2.03s** | **采用**，作为本轮核心方案 |

### 5.5 最终缓存与交互方案详解（当前定稿 `public/index.html` 精确实现）`[S]`

#### 5.5.1 存储键、常量与缓存分层总表（常量 3254–3260 行；`playlistsPromise` 声明在 686 行；`plCacheGen` 声明在 3210 行）

```js
// 3254–3260 行原文：
const PL_LS_PREFIX = 'mt-cache-pl:';
const PL_LS_MAX = 8;
const PL_LS_MAX_AGE = 7 * 24 * 3600 * 1000;
const LIKED_ID_KEY = 'mt-cache-liked-id';
const plInflight = new Map();
const plLastFetchAt = new Map();
let prefetchLikedAt = 0;
// 相关外部声明：
// 686 行：let failStreak = 0, lastSec = -1, playlistsPromise = null, pendingResumePos = 0, pendingResumeId = 0;
// 3210 行：let playlistsAt = 0, playlistsPending = false, plCacheGen = 0;
```

**四层数据与缓存位置一览（含本轮必修 1 的代次保护）：**

| 数据 | 内存缓存 | localStorage 键与格式 | 有效期 / 容量策略与失效时机 |
| --- | --- | --- | --- |
| 歌单列表（含 `liked` 对象与 `playlists`） | `playlistsData` + `playlistsAt` + 去重锁 `playlistsPromise` | `mt-cache-playlists`，经 `lsSet` 包装为 `{"t":写入时间戳,"v":数据}`（`lsGet` 在 647 行、`lsSet` 在 **648** 行，`lsSet` 成功返回 `true`、异常返回 `false`） | 读取 TTL **24 小时**；内存 `playlistsAt` 超过 5 分钟时空闲刷新：`refreshPlaylists`（**3218–3235**）带 `plCacheGen` 代次校验与 `playlistsPromise === p` 引用保护；`schedulePlaylistsRefresh`（**3236–3241** 行，`loadPlaylists` 调用点在 **3248** 行）通过 `requestIdleCallback(run, {timeout:1500})`（无 rIC 时 `setTimeout(run, 300)`）调度；调 `invalidatePlaylists()` 时清空 |
| 喜欢歌单 id | 无单独内存变量（每次从 `playlistsData?.liked?.id` 读） | `mt-cache-liked-id`（纯字符串数字，非 JSON） | 长期保存，**仅在调用 `invalidatePlaylists()` 时清除**（实测 3 个触发点：右滑加喜欢成功 **`:1941`**、添加到歌单成功 **`:2549`**、扫码登录成功 **`:3515`**；**无退出登录触发**） |
| 歌单曲目数组 | `mem` 中 `pl:<id>`（`memSet` 在 678 行、`memGet` 在 677 行，读取 TTL 5 分钟） | `mt-cache-pl:<id>`（`lsSet` 格式 `{t, v: tracks}`） | 内存 TTL **5 分钟**（切后台 `enterBackgroundRelease` 中 `mem.clear()`（**2784** 行）清空所有 `mem`）；LS TTL **7 天**，**最多保留 8 个歌单**（写入前按 `t` 升序淘汰最旧；配额重试时 aggressive 模式清空全部 `PL_LS_PREFIX`）；`plLastFetchAt` 记 30s SWR 冷却。调 `invalidatePlaylists()` 时 `mem` 中全部 `pl:` 键、`plLastFetchAt`、`plInflight`、LS 全部曲目键一并清除且 `plCacheGen++` |

`mt-last-song`（上次播放歌曲）与 `mt-queue`（队列快照）和 `ly:` 歌词内存键**不受 `invalidatePlaylists()` 影响**（T5 实测验证保留）。

#### 5.5.2 各核心函数逐个拆解（行号均为当前定稿）

1. **`rememberLikedId(data)`（3261–3265 行）与 `getKnownLikedId()`（3266–3268 行）**：
   - `rememberLikedId` 从 `data?.liked?.id` 提取 `Number(...)`，非零时写入 `localStorage['mt-cache-liked-id']`（try/catch 防异常）并返回该 id。
   - 四处自动记录来源（已逐行核实）：`refreshPlaylists()` 成功写入歌单列表时（**3229** 行）、`rowLiked.onclick` 分支①命中本地列表缓存时（**3404** 行，传 `{ liked: localLiked }`）、`refreshAccountState` 的 `data.loggedIn` 分支（**3467** 行，`refreshAccountState` 定义于 **3462–3468** 行）、boot IIFE 无 `mt-last-song` 分支 `await loadPlaylists()` 后（**3557** 行）。
   - `getKnownLikedId()` 读取并返回正整数 id，无则返回 `0`。有了它，就不必为了拿一个 liked id 去拉整个 `/api/playlists` 列表！

2. **LS 容量淘汰 `trimPlaylistLs(aggressive)`（3269–3284 行）与写入 `lsSetPlaylist(id, tracks)`（3285–3294 行）——含建议 a 修正**：
   - `trimPlaylistLs(aggressive)` 扫描 `localStorage` 所有以 `mt-cache-pl:` 开头的键，解析各自的 `t`（解析失败记 0），按 `t` **升序**排序（3279 行）：
     - **普通模式（`aggressive` 为假）**：`while(items.length >= PL_LS_MAX){ ... localStorage.removeItem(x.k) }`（3282 行）——**写入前先循环删最旧，直到已有条目数 `< 8`（即 `<= 7`），再写入新条目** → 写完后歌单数**最多 8 个**。
     - **激进模式（`aggressive === true`，仅在配额重试时调用）**：`items.forEach` 删除**全部** `PL_LS_PREFIX` 曲目键（3281 行），最大限度腾出 localStorage 空间。
   - 淘汰依据 `t` 是 `lsSet` 写入时的 `Date.now()`，每次成功拉取都会刷新 `t`，因此属于**「按最近成功写入/刷新时间淘汰」**而非「按用户点击打开时间的严格 LRU」。函数右括号在 3284 行。
   - **`lsSetPlaylist` 真实代码与建议 a 修复原理（更正旧文档「外层 catch 重试」的错误说法）**：
     ```js
     // 3285–3294 行逐字原文：
     function lsSetPlaylist(id, tracks){
       const k = PL_LS_PREFIX + id;
       try {
         trimPlaylistLs();
         // lsSet 内部 catch QuotaExceededError 并返回 false（不会向外抛异常），因此必须检查返回值决定重试
         if(lsSet(k, tracks)) return;
         trimPlaylistLs(true);
         lsSet(k, tracks); // 二次仍失败（如配额被非曲目键占满）则静默只保留内存缓存，绝不抛异常影响页面
       } catch {}
     }
     ```
     - `lsSet`（**648 行逐字原文**：`function lsSet(k, v){ try{ localStorage.setItem(k, JSON.stringify({t:Date.now(), v})); return true; }catch{ return false; } }`）——内部 catch 捕获异常后 **`return false`，绝不向外抛异常**！
     - 所以 `lsSetPlaylist` 靠 `if(lsSet(k, tracks)) return;` **检查返回值**决定是否重试：返回 `false` 时执行 `trimPlaylistLs(true)` 清空全部曲目键腾空间，再二次调用 `lsSet(k, tracks)`。两次都失败则静默结束（外层 `try/catch` 只兜底其他意外异常如 `SecurityError`），**内存缓存照常可用，绝不因写 LS 失败影响列表展示**。

3. **全量变更比对 `plTracksChanged(a, b)`（3295–3300 行）**：
   - `if(!Array.isArray(a) || !Array.isArray(b)) return true;` → `if(a.length !== b.length) return true;` → `for` 循环逐项比较 `a[i]?.id !== b[i]?.id`，全部一致才 `return false`（3299 行）。任何歌曲增删、替换、顺序变化均可检出，完全一致时不重绘 DOM。

4. **代次校验底层拉取 `fetchPlaylistTracksRaw(id, gen, chaseLeft)`（3304–3316 行）与并发去重入口 `fetchPlaylistTracks(id)`（3317–3325 行）——核心枢纽（含必修 1）**：

   ```js
   // 3304–3325 行逐字原文：
   function fetchPlaylistTracksRaw(id, gen, chaseLeft){
     return api('/api/playlist?id=' + id).then(r => r.json()).catch(() => null).then(d => {
       if(!(d && Array.isArray(d.tracks))) return null;
       if(gen !== plCacheGen){
         if(chaseLeft > 0) return fetchPlaylistTracksRaw(id, plCacheGen, chaseLeft - 1);
         return null;
       }
       plLastFetchAt.set(id, Date.now());
       memSet('pl:' + id, d.tracks);
       lsSetPlaylist(id, d.tracks);
       return d.tracks;
     });
   }
   function fetchPlaylistTracks(id){
     id = Number(id) || 0;
     if(!id) return Promise.resolve(null);
     const inflight = plInflight.get(id);
     if(inflight) return inflight;
     const p = fetchPlaylistTracksRaw(id, plCacheGen, 2).finally(() => { if(plInflight.get(id) === p) plInflight.delete(id); });
     plInflight.set(id, p);
     return p;
   }
   ```

   - **四层防护逻辑逐行拆解**：
     - **① 同 id 并发去重**：3320–3321 行，若 `plInflight` 已有同 id 的 Promise 直接返回，boot 预填、预热、用户点击三路并发只发 1 个 HTTP GET（T4 验证 `pltGetCount: 1`）。
     - **② 严格校验响应**：3306 行只接受 `d && Array.isArray(d.tracks)`，网络错误（catch 得 `null`）、业务错误码（如无 `tracks` 的 `{code:-460}`）一律返回 `null`，**绝不写缓存**（T3 验证）。
     - **③ 请求代次校验与「追拉最新数据」**：3307–3310 行，`gen !== plCacheGen` 说明本次请求发出后发生过 `invalidatePlaylists()`（用户加了喜欢或扫码登录）——**绝不写 `plLastFetchAt`、`mem`、`lsSetPlaylist`**！随后若 `chaseLeft > 0`（初值 2，最多追拉 2 次）直接用**当前最新 `plCacheGen`** 调 `fetchPlaylistTracksRaw` 追拉并把追拉结果返回给原始调用方（使正在 `await` 的 `openPlaylist` 拿到加歌后的新数据直接上屏，T10 验证 `r1Returned.count=31, hasBNew:true` 且 `pltGetCount=2`）；若连续 2 次追拉仍遇到新的代次失效（极端连续操作），放弃并返回 `null` 防无限递归。注意追拉直接递归调 `fetchPlaylistTracksRaw` **不走 `plInflight`**，避免等待自己所在的 Promise 造成自链死锁（代码注释 3303 行专门注明）。
     - **④ `plInflight` 槽位引用保护**：3322 行把 `fetchPlaylistTracksRaw(...).finally(...)` 的结果赋给 `const p`，3323 行把 **`p` 本身**存入 `plInflight` 并在 3324 行返回同一个 `p`；`finally` 回调里 `if(plInflight.get(id) === p) plInflight.delete(id)` **比对 Map 当前值与自身 `p` 是同一引用才删除**。这样在 `invalidatePlaylists()` 清空 `plInflight` 后新发起的同 id 请求 P2，不会被旧请求 P1 晚到的 `finally` 误删槽位（T11 专项验证 `refStillThereAfterOldFinished: true`）。

5. **空闲预热 `scheduleLikedPrefetch()`（3326–3342 行）**：

   ```js
   // 3326–3342 行逐字原文（逻辑与上一版一致，行号已重核）：
   function scheduleLikedPrefetch(){
     if(Date.now() - prefetchLikedAt < 5 * 60 * 1000) return;
     setTimeout(() => {
       if(document.visibilityState === 'hidden') return; // 后台不预拉，省电省流量
       const run = () => {
         if(document.visibilityState === 'hidden') return;
         if(Date.now() - prefetchLikedAt < 5 * 60 * 1000) return;
         const likedId = Number(playlistsData?.liked?.id) || Number(lsGet('mt-cache-playlists', 24 * 3600 * 1000)?.liked?.id) || getKnownLikedId();
         if(!likedId) return;
         prefetchLikedAt = Date.now();
         fetchPlaylistTracks(likedId).catch(() => {});
       };
       if(playlistsPromise) playlistsPromise.then(run).catch(() => {});
       else if('requestIdleCallback' in window) requestIdleCallback(run, { timeout: 900 });
       else setTimeout(run, 400);
     }, 800);
   }
   ```

   **触发点（两处）**：
   - `goTab(name)` 当 `name === 'mine'` 时调用（**774** 行：`if(name === 'mine'){ loadPlaylists(); loadDaily().then(refreshDailyLabel); scheduleLikedPrefetch(); }`）；
   - **每次冷启动页面加载后 `1200ms` 独立定时器**：`setTimeout(scheduleLikedPrefetch, 1200)`（**3564** 行）。**关键细节**：它在 boot IIFE（3538–3559）之外，所以**不管有没有 `mt-last-song` 都会触发**！boot IIFE 内的预填只在无 `mt-last-song` 时执行（3558–3560 行），3564 行的定时器才是普适预热入口。

6. **全量缓存失效 `invalidatePlaylists()`（3343–3365 行）——必修 1 核心修复点**：

   ```js
   // 3343–3365 行逐字原文：
   function invalidatePlaylists(){
     // 递增请求代次：所有失效前已发出但尚未返回的歌单列表/曲目请求，晚到时一律不得写入 mem/LS/plLastFetchAt
     plCacheGen++;
     playlistsData = null; playlistsAt = 0;
     playlistsPromise = null; // 解除列表请求去重锁：失效后立即可发起全新 /api/playlists 拉取
     plLastFetchAt.clear();   // 清 30 秒 SWR 冷却：否则 30 秒内重开喜欢列表会命中冷却直接 return 不发请求
     plInflight.clear();      // 解除曲目在飞去重：旧 Promise 结果已不可信，新点击立即发起新请求（旧链 finally 有引用比对不误删新链）
     prefetchLikedAt = 0;
     // 清内存 mem 中全部 pl: 曲目缓存（保留 ly: 歌词等无关缓存），杜绝再次打开命中旧 mem 数组
     try {
       for(const k of Array.from(mem.keys())){ if(typeof k === 'string' && k.startsWith('pl:')) mem.delete(k); }
     } catch {}
     try {
       localStorage.removeItem('mt-cache-playlists');
       localStorage.removeItem(LIKED_ID_KEY);
       const keys = [];
       for(let i = 0; i < localStorage.length; i++){
         const k = localStorage.key(i);
         if(k && k.startsWith(PL_LS_PREFIX)) keys.push(k);
       }
       keys.forEach(k => { try { localStorage.removeItem(k); } catch {} });
     } catch {}
   }
   ```

   - **清理覆盖清单（逐项都有 T5 断言核对）**：`plCacheGen` 递增（3342）、`playlistsData`/`playlistsAt`（3343）、`playlistsPromise`（3344）、**`plLastFetchAt`（3345）**、**`plInflight`（3346）**、`prefetchLikedAt`（3347）、**`mem` 中全部 `pl:` 键且保留 `ly:` 歌词键**（3349–3351）、LS 的 `mt-cache-playlists`、`mt-cache-liked-id` 与全部 `mt-cache-pl:*`（3352–3361）。
   - **保留不动**：`mt-last-song`、`mt-queue`、任意无关键（如 `other`）与 `ly:` 歌词内存缓存。
   - **真实触发点（全文件 Grep 核实仅 3 处，无任何「退出登录」调用）**：
     1. **`:1941`** —— 右滑播放键加喜欢接口 `res?.code === 200` 成功；
     2. **`:2549`** —— 「添加到歌单」加歌接口 `res?.code === 200` 成功；
     3. **`:3515`** —— 扫码登录 `check.code === 803` 成功（与 `dailyData = null` 等同处清理）。

7. **`openPlaylist`（3367–3400 行；`let listSeq = 0` 在 3366 行）——先切页、双层缓存 SWR、30 秒防重、seq 竞态保护**：

   ```text
   openPlaylist(playlist, title, backTo)   // async 函数，当前定稿 3367–3400 行
     3368  if(!playlist || !playlist.id) return;
     3369  const seq = ++listSeq              // 每次打开新列表递增序号，用于丢弃迟到结果
     3370  resetListScroll()
     3371–3373 正确设置 listBackPage（优先用传入 backTo；否则当前页非 list 时用 currentPage；兜底 'mine'）
     3374  $('listTitle').textContent = title
     3375  showPage('list')                    // ★ 立即切到列表页，绝不在「我的」页干等！
     3376  const pid = playlist.id;
     3377  const cached = memGet('pl:' + pid, 5 * 60 * 1000) || lsGet(PL_LS_PREFIX + pid, PL_LS_MAX_AGE)
     分支 A：3375 if(Array.isArray(cached))（本地有缓存，空数组也算命中，3378–3392 行）：
       3379–3380  cached.length > 0 立即 renderTrackList(cached)，否则立即显示「空歌单」
       3381      bindListClick(cached)
       3383      if (Date.now() - (plLastFetchAt.get(Number(pid)) || 0) < 30 * 1000) return;
                 // ★ 30 秒内刚成功拉过 → 直接 return 不发 SWR（invalidatePlaylists 已 clear 此 Map，故加喜欢后立即失效不会被 30s 拦住）
       3384–3390  否则后台静默 SWR：fetchPlaylistTracks(pid).then(tracks => {
         3385      if(!tracks || seq !== listSeq) return;   // 拉取失败(null)或用户已切走(seq变) → 保留现有渲染不动
         3386–3389  if(plTracksChanged(cached, tracks)) { renderTrackList(tracks); bindListClick(tracks); }
                  // 全量 id 序列比对完全一致 → 完全不碰 DOM，保留滚动位置！
                 });
       3391      return;                       // （3389 为分支 A 闭合大括号）
     分支 B：本地无缓存（3393–3399 行）：
       3393  $('listBody').innerHTML = skeletonRows(8)（立即铺 8 行骨架）
       3394  const tracks = await fetchPlaylistTracks(pid)
       3395  if(seq !== listSeq) return
       3396  const list = tracks ?? []
       3397–3398  list.length > 0 渲染曲目；否则 tracks 为真数组（空数组）显示「空歌单」，tracks 为 null 显示「加载失败，稍后再试」
       3399  bindListClick(list)              // （3397 为 openPlaylist 函数右括号）
   ```

   - 注意 `cached` 闭包变量是**进入函数那一刻捕获的快照数组**；SWR 比对 `plTracksChanged(cached, tracks)` 是拿最新拉到的 `tracks` 跟当初渲染用的 `cached` 比，配合 `seq !== listSeq` 与 `plCacheGen` 双重保护（前者防切页覆盖，后者防跨失效旧响应覆盖），既不会用旧响应覆盖新页面，也不会重复重绘无变化数据（T1、T2、T9、T10 验证）。

8. **`rowLiked.onclick` 四分入口（3401–3434 行）——彻底砍掉强串行 `await` 干等**：

   | 分支 | 判断条件（按代码顺序） | 行为（精确行号） | 场景收益 |
   | --- | --- | --- | --- |
   | **① 有列表缓存 liked** | `localLiked = playlistsData?.liked \|\| lsGet('mt-cache-playlists', 24h)?.liked` 非空（**3402–3403**） | `rememberLikedId({ liked: localLiked })`（**3404**）→ **立即 `openPlaylist(localLiked, '我喜欢的音乐')`（3402）**（未传 `backTo`，由 `openPlaylist:3368–3370` 用当前页 'mine' 设 `listBackPage`）→ 后台静默 `loadPlaylists()` 校准（**3407–3409**，在 **3408** 判断 `d.liked.id !== localLiked.id && currentPage === 'list' && listBackPage !== 'search'` 才重定向） | 二次启动且已拉过歌单列表时零 `loadPlaylists` 等待，本地曲目缓存立即渲染（E 场景） |
   | **② 无列表缓存但有记忆 liked id** | `const knownId = getKnownLikedId()` 为真（**3412–3413**） | **直接 `openPlaylist({ id: knownId, name: '我喜欢的音乐' }, '我喜欢的音乐', 'mine')`（3412）并发拉曲目，不先等 `/api/playlists`**；同时后台 `loadPlaylists()` 校准（**3416–3418**，在 **3417** 判断 `d.liked.id !== knownId && currentPage === 'list' && listBackPage === 'mine'` 才切到新 id） | **G、H 场景提速核心**：砍掉 `/api/playlists` 串行 RTT 与预检，切页即发起曲目请求 |
   | **③ 已知未登录** | `playlistsData && !playlistsData.liked`（**3422**） | 同步 `toast('还没有登录'); return;` **不切列表页、不闪屏** | T7 专项验证 `mineOn:true, listOn:false, toastShown:true` |
   | **④ 完全无缓存且列表还没拉回来** | 不满足①②③（即 `playlistsData` 为 null 且 `mt-cache-liked-id` 也无，走到 **3422** 判断之后，从 **3423** 起） | 先递增 `seq = ++listSeq`（**3423**）、`resetListScroll()`（**3424**）、`listBackPage='mine'`（**3425**）、设标题（**3426**）、铺 8 行骨架 `skeletonRows(8)`（**3427**）并 **`showPage('list')` 立即切页出骨架（3425）**；然后 `loadPlaylists().then`（**3429–3433**：**3430** `if(seq !== listSeq) return;`，**3431** 有 `data?.liked` 调 `openPlaylist(data.liked, '我喜欢的音乐')`，**3432** 否则 `showPage('mine'); toast('还没有登录');`） | 慢网首次点击也不干等，立即出骨架（T8 验证 `fastMs` 远低于列表接口耗时） |

9. **boot 与登录态同步补齐 `rememberLikedId`**（boot IIFE **3541–3562 行**）：
   - boot IIFE 有 `mt-last-song` 时 `setSongUI(last)`（3544）并处理 Android 进度恢复（3545–3549）后直接 `return`（**3553**），曲目预热交给独立的 **`3564`** 行定时器。
   - 无 `mt-last-song` 时 `await loadPlaylists()`（3553）→ `rememberLikedId(data)`（3554）→ 若 `data.liked` 存在则 `await fetchPlaylistTracks(data.liked.id)` 预填 `queue`（3555–3557）。注意：**这里走的是统一的 `fetchPlaylistTracks`**，所以它和预热、`openPlaylist` **共用 `plInflight` 去重且会写入 `mem` + LS 缓存**——即使在无 `mt-last-song` 的首次启动，boot 预填也变成了有效预热，不再是 5.3.2 里那个「抢带宽、不写缓存的裸请求」！
   - 扫码登录成功路径（`pollQrOnce` 内 `check.code === 803` 分支 **3509–3520** 行）：存 cookie 后调 `invalidatePlaylists()`（**3515**），再 `refreshAccountState(); loadPlaylists(); loadDaily(true)...`（**3519**），确保换账号后看不到旧账号缓存歌单。

#### 5.5.3 与后台释放机制（`enterBackgroundRelease`）的协同 `[S]`

- 切后台时 `enterBackgroundRelease()`（定义于 **2760–2797** 行，仅 Android 生效且幂等 `if(!IS_ANDROID || bgReleased) return;`；由 `visibilitychange` 处理函数在 **2830** 行调用）执行到 **2784** 行 `mem.clear()` 时，会清掉内存 `mem` 里的**所有**键（含 `pl:*` 曲目缓存和 `ly:` 歌词缓存）以及 `searchCache.clear()`（2782），但 **`localStorage` 中的 `mt-cache-pl:*` 和 `mt-cache-liked-id` 完全不受影响，且 `plLastFetchAt` 不会被 `mem.clear()` 清掉**（它只在本节上面说的 `invalidatePlaylists()` 或页面重载时才重置）。
- 回前台后（`exitBackgroundRelease()` 在 **2798–2822** 行，`visibilitychange` 在 **2833** 行调用）用户再点「我喜欢的音乐」：
  - `memGet('pl:'+pid)` 因 `mem` 已清空返回 null → `openPlaylist` **自动回退 `lsGet(PL_LS_PREFIX+pid, 7天)` 命中 LS** → 照样本地秒出；
  - **SWR 是否发出取决于 `plLastFetchAt`**（`openPlaylist:3380`）：若上次成功拉取距今 <30s 则不发 SWR；≥30s 则在后台静默 SWR 校准一次（内容有变才重绘）。
- 成本说明：从 LS 读 500 首曲目 JSON 需要在主线程同步 `JSON.parse` 一次字符串，实测包含这部分读取与首批 40 行渲染在内，缓存命中的冷启动首行总耗时最新定稿 r4 实测为：**E 场景首行中位数 `4ms`**（runs `[4,4,4,4,4]`）、**F 场景 `3ms`**（runs `[3,4,3,3,3]`）、**G 场景 `4ms`**（runs `[4,4,4,4,4]`）——E/F/G 均出自 `scen2-final-r4.json`（mtime `2026-12-24 05:50:29.678`），完整对照见 §5.6。

### 5.6 优化前后九场景分段耗时对比（r4 基线四批基准存档：摘自 4 个 `*-r4.json` 的 `med` 与 `runs`；r5 未触碰喜欢性能链路、本轮未重跑基准）`[E]`

> **r5 基线归属声明（2026-12-24 五审返修）**：r5 仅修改 `public/index.html` 的 `nativePlayAudio` `audio.error` 分支守卫（`:1313`）、`playSong` `.catch`（`:1483`）与 `audio.onerror`（`:1982`）的坏 URL 缓存清理，**完全没有触碰喜欢列表拉取、缓存、SWR、`plInflight` 去重或 DOM 渲染代码**。因此九场景性能基准**本轮（r5）未重跑**：本节下方 B1–B4 四批 `*-r4.json` 与对比表数值属于 **r4 代码基线（`3,568` 行 / `187,541 B` / mtime `2026-12-24 05:40:25.876`）** 的实测存档，继续有效引用但必须标明 r4 基线归属（下文 `final` 均指「r4 基线优化后组」，**不是**当前 `06:51:11.282` 的 r5 文件——其 mtime `05:49`–`05:54` 早于 r5 代码定稿 `06:51:11.282` 即为此因）。r5 在最新代码上实际重跑的是**喜欢列表 13 项正确性测试**（独跑 13/13 PASS，见 §5.7）。

**数据来源与定稿时效证明（r4 全部重跑，消除建议 c 时效问题后再次对齐 r4 最终代码）**：本节所有 pre / final 数据均来自**当前四轮定稿代码锁定（`public/index.html` 187541 B / mtime `2026-12-24 05:40:25.876`）之后**重新串行运行的 4 个独立基准文件（位于 `%TEMP%\mt-liked-perf\`）：

| 批次与文件（`%TEMP%\mt-liked-perf\` 下） | 包含场景 | 字节数 | mtime（北京时间，UTC+8） | mtime（UTC ISO） | 运行日志批次窗口（`bench-r4-run.log` 原文） |
| --- | --- | --- | --- | --- | --- |
| `local-bench-final-r4.json`（B1 `local-bench`（final）） | A / B / C / R / D（优化后当前定稿） | 14,690 B | **2026-12-24 05:49:06.694** | `2026-12-23T21:49:06.694Z` | `START 05:47:01.316` → `exit=0 END 05:49:10.277` |
| `scen2-final-r4.json`（B2 `scen2`（final）） | E / F / G / H（优化后当前定稿） | 12,635 B | **2026-12-24 05:50:29.678** | `2026-12-23T21:50:29.678Z` | `START 05:49:10.279` → `exit=0 END 05:50:29.695` |
| `local-bench-pre-r4.json`（B3 `local-bench`（pre）） | A / B / C / R / D（优化前基线对照） | 14,678 B | **2026-12-24 05:52:43.452** | `2026-12-23T21:52:43.452Z` | `START 05:50:29.696` → `exit=0 END 05:52:47.032` |
| `scen2-pre-r4.json`（B4 `scen2`（pre）） | E / F / G / H（优化前基线对照） | 12,680 B | **2026-12-24 05:54:55.854** | `2026-12-23T21:54:55.854Z` | `START 05:52:47.033` → `exit=0 END 05:54:55.871` |

- **执行顺序与 `ALL DONE` 记录**：脚本严格串行执行 **先跑完 B1/B2 两个 final（05:47–05:50）再跑 B3/B4 两个 pre（05:50–05:54）**，四步退出码在 `bench-r4-run.log` 中全部为 **`exit=0`**，日志末行为 `ALL DONE 2026-12-24 05:54:55.872`。因此 `pre` 的 mtime 比 `final` 更晚是脚本「先 final 后 pre」顺序使然，**不是拿旧 pre 数据冒充新 final**。四个 `-r4.json` 写入磁盘时间分别为 `05:49:06.694` / `05:50:29.678` / `05:52:43.452` / `05:54:55.854`（精确到秒即 `05:49:06` / `05:50:29` / `05:52:43` / `05:54:55`），**全部晚于 r4 代码定稿 `05:40:25.876`**。
- **前后对照的代码来源与公平性（r4 批次当时口径）**：本批 `final` 使用 **r4 当时定稿** `public/index.html`（**3,568 行 / 187,541 B / mtime `05:40:25.876`**；非当前 r5 的 3,571 行版本），`pre` 使用优化前历史快照 `%TEMP%\mt-liked-perf\index-pre-like-opt.html`（**177,832 B**，mtime `2026-12-24 02:15:58.567`）。两者喂入相同的初始 `localStorage`（例如 E 给 pre 也预置 `mt-cache-pl:...` 与 `mt-cache-liked-id`，旧代码不读所以照样 miss，保证初始条件一致）。
- **历史旧文件仅存档、不再作为当前定稿依据**：`local-bench-final-r3.json` 等 4 个 `*-r3.json`（mtime `05:07`–`05:12`，早于 r4 代码定稿 `05:40:25.876`）以及更早的 `local-bench-post.json`（02:41）、`scen2-post.json`（02:46）均原样保留在磁盘备查，**不再作为当前定稿引用**。

> **读表前必看（指标口径说明，均来自 JSON `med` 字段原名）**：
> - `点击→首行` = `clickToFirstRowMs`（点击到首批 40 行 `.srow` 插入 DOM，**最核心体验指标**）。
> - `点击→切列表页` = `clickToListPageMs`（`#page-list` 出现 `on` class 的时刻）。
> - `首个 plt GET` = `clickToPltReqMs`（点击到 `/api/playlist` 请求发出的相对时间；**负值表示脚本追踪的曲目请求在点击前就已发出**——预热已先于点击启动）。
> - `返回→首行` = `pltFulfilledToFirstRowMs`：**两类特殊值如实解释**（标 `*` 者为「脚本请求配对起点与用户实际首行渲染时刻不对应」的统计口径差，不是用户真实多等）：
>   1. 双请求撞车（pre 的 B/G/H）或预热请求完成早于点击（final 的 F），或首行先用缓存/Promise 渲染而指标配到网络完成点（final 的 R，`ful` 数值大于首行 ms）；
>   2. **`null`（JSON 字面量 `null`）**出现在 **E 与 G 的 final** 中：二者点击后各发了 1 次后台 SWR 请求（`apiGetAfterClick=1`），但 SWR 返回内容与本地缓存完全一致、未触发 `renderTrackList` 重绘，且脚本侧 `pltGetServerMs` 也为 `null`（未配对到独立曲目网络完成项），因此 `pltFulfilledToFirstRowMs` 为 `null`。
> - `点击后 API GET 数` = `apiGetAfterClick`（点击后所有 `/api/` 路径 GET 请求数，含后台校准的 `/api/playlists` 与 SWR `/api/playlist`）。

| # | 场景 ID（JSON 原 `id` 键）与含义 | 网络档位 | 点击→首行 pre-r4 → final-r4 (ms) | 提升幅度（脚本计算） | 点击→切列表页 pre → final (ms) | 首个 plt GET 相对点击 pre → final (ms) | 返回→首行 pre → final (ms) | 点击后 API GET 数 pre → final | 封面全部解码就绪 pre → final (ms) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | `A_cachedPLs_500`：有列表缓存、无曲目缓存（500 首） | `moderate`（opt 200ms/plt 1800ms） | **2025 → 2024** | **-1ms 持平**（波动 0.00% 内，无退化） | 3 → 3 | 216 → 207 | **7 → 6** | 1 → 1 | 2365 → 2366 |
| 2 | `B_noListCache_cold`：无任何缓存冷启动（500 首） | `moderate` | **4031 → 2217** | **-45.0%**（省 1814ms） | **191 → 3** | 405 → 395 | **1816\* → 13** | **2** → **1** | **4372 → 2691**（-38.4%） |
| 3 | `C_severeCold_500`：严重弱网冷启动（500 首，plt 2400ms/opt 300ms） | `severeCold` | **2724 → 2727** | **+3ms 持平**（波动 0.10% 内，无退化） | **2 → 3** | 315 → 314 | 6 → 6 | 1 → 1 | 3271 → 3274 |
| 4 | `R_netZero_localOnly`：零网络延迟纯本地全 0 对照 | `netZero`（全 0） | **12 → 3** | **-75.0%**（省 9ms） | **2 → 3** | 5 → **-11**（预热早于点击） | **5 → 13\*（首行先出）** | 1 → 1 | **59 → 52**（-11.9%） |
| 5 | `D_img4s_blockTest`：封面图人为延迟 4s | `img4s` | **2596 → 787** | **-69.7%**（省 1809ms） | 2 → 2 | 782 → **-1028**（预热早于点击） | **6 → 13** | **1** → **0**（复用在飞预热 Promise） | 12823 → 12829 |
| 6 | `E_repeatLaunch_lsTracks`：二次启动（LS 有曲目缓存） | `moderate` | **2026 → 4** | **-99.8%**（省 2022ms） | **2 → 4** | 208 → 213 | **6 → null（SWR 一致未重绘）** | 1 → 1（后台 SWR 校准） | **2368 → 344**（-85.5%） |
| 7 | `F_firstLaunch_bootWarm48`：首次启动停留 4.8s 再点（预热已完成） | `moderate` | **2022 → 3** | **-99.9%**（省 2019ms） | 3 → 3 | 207 → **-4071**（预热早于点击） | **6 → 2270\*（口径差）** | **1** → **0**（30s 冷却挡掉新请求） | **2364 → 337**（-85.7%） |
| 8 | `G_knownLikedId_lsTracks`：无列表缓存仅 liked id + LS 曲目缓存 | `moderate` | **4020 → 4** | **-99.9%**（省 4016ms） | **180 → 4** | 392 → 209 | **1814\* → null（SWR 一致未重绘）** | **2** → **1**（后台 SWR 校准） | **4362 → 351**（-92.0%） |
| 9 | `H_knownLikedId_noTracks_fastTap`：无 `mt-last-song` 冷启动完整链路（仅 liked id 无曲目缓存快速点） | `moderate` | **4063 → 2044** | **-49.7%**（省 2019ms） | **225 → 3** | 438 → 219 | **1816\* → 14** | **2** → **1** | **4407 → 2516**（-42.9%） |

**逐场景的 5 次（D 为 3 次）明细数组 `runs` 中的 `clickToFirstRowMs` 核对**（以下数组全部由脚本直接对 r4 JSON 的 `runs.map(r => r.clickToFirstRowMs)` 生成，零手抄）：
- `A` pre `[2029,2022,2021,2026,2025]`（runs=5 次） → final `[2018,2026,2036,2021,2024]`（runs=5 次）。
- `B` pre `[4045,4024,4028,4031,4033]`（runs=5 次） → final `[2249,2214,2197,2217,2219]`（runs=5 次）。
- `C` pre `[2730,2721,2724,2730,2724]`（runs=5 次） → final `[2727,2728,2721,2727,2723]`（runs=5 次）。
- `R` pre `[13,10,13,10,12]`（runs=5 次） → final `[3,4,3,4,3]`（runs=5 次）。
- `D` pre `[2602,2590,2596]`（runs=3 次） → final `[813,785,787]`（runs=3 次）。
- `E` pre `[2025,2030,2036,2025,2026]`（runs=5 次） → final `[4,4,4,4,4]`（runs=5 次）。
- `F` pre `[2022,2020,2023,2016,2028]`（runs=5 次） → final `[3,4,3,3,3]`（runs=5 次）。
- `G` pre `[4026,4006,4001,4020,4038]`（runs=5 次） → final `[4,4,4,4,4]`（runs=5 次）。
- `H` pre `[4065,4045,4060,4063,4066]`（runs=5 次） → final `[2033,2046,2032,2046,2044]`（runs=5 次）。
- 以上 4 个 r4 JSON 全部 9 个场景的所有 `runs` 中 **`pageErrors` 全为 `0`**，`med.rowsFirstBatch` **全部为 `40`**（脚本已断言核验，非目测）。

**如何正确解读 r4 实测中 A/C 持平、B/H 降到约 2.0–2.2s，以及 E/F/G/R/D 的缓存与 SWR 行为？**（本节所有数字均实时引自 r4 JSON `med` 字段）
  - **A 缓存歌单列表但无曲目缓存**：pre 首行中位数 `2025ms`（runs `2021–2029ms`） vs final `2024ms`（runs `2018–2036ms`），差值 **`-1ms`**。final 侧构成：`clickToPltReqMs=207ms`（含 `pltPreflightMs=203ms` 预检）+ 服务端模拟 `pltGetServerMs=1809ms` + 返回后渲染 `pltFulfilledToFirstRowMs=6ms`。**证明在本地无曲目缓存、必须实时拉接口的硬下限场景下，新增请求代次判断、`lsSet` 布尔检查与前端播放失败收停逻辑均未给列表加载引入任何可感知回退。**
  - **C 严重弱网冷启动**：pre 首行中位数 `2724ms`（runs `2721–2730ms`） vs final `2727ms`（runs `2721–2728ms`），差值 **`+3ms`**。final 侧构成：`clickToPltReqMs=314ms`（含 `pltPreflightMs=309ms` 预检）+ 服务端模拟 `pltGetServerMs=2405ms` + 返回后渲染 `pltFulfilledToFirstRowMs=6ms`。**证明在本地无曲目缓存、必须实时拉接口的硬下限场景下，新增请求代次判断、`lsSet` 布尔检查与前端播放失败收停逻辑均未给列表加载引入任何可感知回退。**
- **B 和 H 为什么从 ~4s 砍半到 ~2.0–2.2s 而不是 4ms**：
  - 这两个场景点击瞬间**本地都没有曲目缓存**且预热未完成，必须当次请求 `/api/playlist`（服务端模拟 `pltGetServerMs` final B 为 `1809ms`、final H 为 `1812ms`，预检 `pltPreflightMs` 为 `207`/`211ms`），物理网络下限就在约 2s。
  - **pre 慢在串行与撞车**：pre 的 B/H 点击→切列表页中位数要 **`191ms` / `225ms`**（先串行 `await loadPlaylists()`），点击后 `/api/` GET 数为 **`2` / `2` 次**，`pltFulfilledToFirstRowMs` 高达 **`1816ms` / `1816ms`**（撞车/重发导致脚本追踪的请求比先渲染的请求晚近 1.8s 才配对完成），所以首行总耗时高达 **`4031ms` / `4063ms`**。
  - **final 并发直达与 Promise 合并**：final 走 `rowLiked` 分支②用 `getKnownLikedId()` **直接发起曲目请求**，点击→切列表页降到 **`3ms` / `3ms`**，首个 `/api/playlist` GET 发出偏移 H 从 **`438ms` 提前到 `219ms`**，且 `plInflight` 合并成 **`apiGetAfterClick = 1 / 1`（只发 1 次曲目 GET）**，返回后渲染仅 `13ms` / `14ms`，首行落到 **`2217ms`（B，runs `[2249,2214,2197,2217,2219]`）与 `2044ms`（H）**。
- **E / G / F / R / D 的后台请求与 `null`/负偏移口径解释（如实区分机制）**：
  - **E 和 G**：本地已有 LS 曲目缓存，`openPlaylist` 分支 A 在 **`4ms`（E）/`4ms`（G）** 内完成本地缓存渲染。因 `plLastFetchAt` 为本次会话空值（未满 30s 冷却），二者各发 **1 次后台 SWR 请求**（`clickToPltReqMs = 213 / 209ms`，`apiGetAfterClick = 1 / 1`）。SWR 结果与缓存一致时 `plTracksChanged` 返回 `false` **不重绘 DOM**，故 `pltFulfilledToFirstRowMs` 记录为 `null`（不是耗时 0，而是未发生重绘）。
  - **F**：启动停留 4.8s，预热早已完成拉取并写入 `plLastFetchAt` 与 `mem`，因此点击后 `clickToPltReqMs = -4071ms`（负值，预热在点击约 4.07s 前已发出）、点击后 `apiGetAfterClick = 0`（被 30s 冷却挡掉新请求）、首行直接命中 `mem` 用 **`3ms`** 渲染。`pltFulfilledToFirstRowMs` 为 `2270ms`，纯粹是「脚本把点击后的首行时刻减去点击前早已完成的预热请求完成时刻」的口径差。
  - **R 与 D 的负 `clickToPltReqMs`（`-11` / `-1028`）同理**：预热请求早于点击发出，而首行在 **`3ms` / `787ms`** 就渲染出来了（D 点击后 `apiGetAfterClick = 0` 证明复用了在飞预热的同一个 `plInflight` Promise，零重复请求；R 的 `ful=13ms` 大于 `row=3ms` 同理是 `ful` 配到网络完成点的统计口径差）。

### 5.7 十三项正确性专项测试（T1–T13：在最新定稿 r5 代码上主脚本独跑 **13/13 全部 PASS**；历史 r4 两轮运行记录一并如实保留）`[E]`

性能提升与缓存失效改造绝不能以「显示旧数据、换号串缓存、并发漏请求」为代价。本轮（**r5**）在最新定稿代码（`public/index.html` 3,571 行 / 188,031 B / mtime `2026-12-24 06:51:11.282`）上运行同一主测试逻辑衍生的 r5 脚本 **13 项**用例（T1–T8 基线、T9–T11 喜欢缓存必修 1 专项、T12 建议 a 专项、T13 建议 e 前端专项），最终结果文件内 **13/13 全部 `pass: true` 且 `errs: []`**（无并行负载独跑一次通过，`exit=0`）。历史 r4 轮「首轮高负载 12/13 → 独跑 13/13」的两轮记录亦完整保留在下方 5.7.1 第 3 点作测试纪律存档。

#### 5.7.1 最新定稿测试文件、两轮运行诚实记录与历史（r2）脚本笔误勘误存档

1. **当前 r5 定稿主证据文件（无并行负载独跑产物）**：
   - **运行代码版本**：当前最终定稿 `J:\MTMUSIC\MT-MUSIC-Android\public\index.html`（**188,031 B / 3,571 行**，mtime **`2026-12-24 06:51:11.282`**；测试过程中及之后未再改动任何产品代码）。
   - **主测试脚本**：`%TEMP%\mt-liked-perf\test-liked-correctness-r5.mjs`（**31,024 B**，mtime **`2026-12-24 06:53:52.773`**，与 r4 脚本同为 31,024 B——仅第 **541** 行写盘文件名由 `-r4` 改为 `liked-correctness-final-r5.json`，测试逻辑与断言阈值未改）。
   - **结果文件（r5 独跑通过版）**：`%TEMP%\mt-liked-perf\liked-correctness-final-r5.json`（**3,976 B**，mtime **`2026-12-24 07:04:33.693`**，严格**晚于 r5 代码定稿 `2026-12-24 06:51:11.282`**）。该 JSON 为 13 条记录数组（`T1`→`T13` 顺序），**每一条 `pass` 均为 `true`、`detail.errs` 均为 `[]`**，是脚本一次跑完 13 项的单一输出文件，**无任何跨文件拼接，也未覆盖 r4 的 `liked-correctness-final-r4.json` 存档**。旧 `test-liked-correctness-r4.mjs`（31,024 B / `05:43:19.101`）与 `liked-correctness-final-r4.json`（3,976 B / `05:46:48.086`）原样保留在磁盘备查。

2. **本轮 r5 执行经过（独跑一次 13/13 通过）**：
   - 在全部并行的 E 系列、N 系列、T1–T5 测试进程收尾后，于 **无其他并行浏览器负载** 下单独运行 `node test-liked-correctness-r5.mjs`（运行前未改产品代码、未改脚本断言），控制台输出 **`ALL_CORRECTNESS_PASS=true`**，**13/13 全部 `pass: true`**，进程退出码 **`exit=0`**，脚本打印总耗时 **24.47s**。
   - 关键耗时项实测：T1 `firstRowMs = 77ms`（低于 100ms 硬阈值）、T7 `checkMs = 222ms`、T8 `fastMs = 42ms / afterMs = 58ms`、T9 `uiMs = 985ms`。测试结束后脚本自身本地 HTTPS server 已关闭，未触碰系统 443 端口上既有的 2 个系统级监听进程。

3. **历史 r4 轮两轮执行记录存档（当时代码基线 `05:40:25.876`，保留作并行负载纪律教训，非当前 r5 结果）**：
   - **r4 首轮（并行高负载，结果 12/13 PASS，退出码 `exit=1`，耗时约 29.4s）**：当时在十余个浏览器并行跑 E/N 测试的高负载下，T1 业务数据条件全满足（`count.total = 502`、`count.has502 = true`、`count.lsLen = 502`、`errs: []`），唯独首行耗时测得 **`firstRowMs = 189ms`**，超过脚本第 **121** 行硬编码阈值 `report('T1 SWR内容变化自动更新', firstRowMs < 100 && count.has502 && count.lsLen === 502 && errors.length === 0, ...)`，T1 判 `pass:false`，其余 12 项全过。首轮结果未另存 JSON，被当时第二轮独跑覆盖，数值记录自当次控制台回显。根因为**并行 CPU 争抢导致主线程调度延迟超测试阈值**，非数据错误。
   - **r4 第二轮（无并行负载独跑，13/13 PASS，`exit=0`）**：当时在无并行浏览器负载下重跑 `test-liked-correctness-r4.mjs`（未改脚本与代码），输出 `ALL_CORRECTNESS_PASS=true`、T1 `firstRowMs` 回落至 `77ms`（存入当时的 `liked-correctness-final-r4.json`）。r5 换用独立输出文件名 `-r5.json` 后，r4 与 r5 两份 13/13 证据文件可同时保留核对。
   - **结论**：T1 证明「SWR 拉取到 502 首后正确更新页面与 LS 缓存且首行快速渲染」在不受外部并行浏览器争抢干扰的正常环境下成立；性能测试必须在无重负载并行时测，这一点也作为测试纪律记录在 §5.8。

4. **历史脚本自身修正说明（r3 修正并沿用至 r4 与 r5，产品代码未因此改动）**：
   - **T11 期望 id**：r2 脚本误把「拿到 B 新歌单数据」的首项 id 写成 `700`，而 `mkTracks(8, 700)` 的 id 公式是 `100000 + offset + i`，实际首项应为 `100700`。r3 起主脚本已改为正确期望值 `100700` 并沿用至 r4、r5。
   - **T13 Android UA**：r2 首轮未给浏览器上下文设 Android User-Agent，导致 `IS_ANDROID = /Android/i.test(navigator.userAgent)`（`index.html:635`）为 `false`、权限桥调用被平台守卫拦截出现假 0（`coldCalls:0, afterFirstPlay:0`）。r3 起主脚本补了 Android UA 并在用例开头断言 `isAndroid: true`，r4 与 r5 同此。因此 r5（及 r4）JSON 的 T13 为扁平结构 `{isAndroid:true, coldCalls:0, afterFirstPlay:1, afterRepeatPlay:1}`（不含 r2 补测文件里的 `pltGetTimesMs` 字段），T11 不含 `pltGetTimesMs`。历史 `liked-correctness-final-r2.json`（3,956 B，`04:07:16.903`）与 `liked-correctness-final-r3.json`（3,976 B，`05:04:40.045`）均原样保留在 `%TEMP%\mt-liked-perf\` 备查，**仅作历史存档，不作为当前定稿依据**。

#### 5.7.2 T1–T13 逐项实测结果总表（全部数值由脚本从 r5 产物 `liked-correctness-final-r5.json` 各条 `detail` 实时读取生成，`errs` 均为 `[]`）

| 编号 | 测试项（JSON `name`） | r5 实测 `detail` 数据与解释（字段值摘自 r5 独跑通过 JSON） | 结论与结果出处 |
| --- | --- | --- | --- |
| **T1** | `T1 SWR内容变化自动更新` | 预置 500 首缓存首行 **`77ms`** 出（阈值 `<100ms`）；SWR 返回 **`502` 首**后页面含新歌且 LS 同步（`count: {total:502, has502:true, lsLen:502}`） | **PASS**（`liked-correctness-final-r5.json`；r5 独跑通过） |
| **T2** | `T2 SWR无变化不重绘DOM` | `same: true`（DOM 引用未变）、`rows: 40`、`extraRenders: 0`（未重绘）、`pltGetCount: 1`（30s 冷却内未重复发请求） | **PASS**（`liked-correctness-final-r5.json`；r5 独跑通过） |
| **T3** | `T3 SWR失败保留旧缓存不污染LS` | `after: {rows:40, bodyHasErrText:false, lsLen:500}`——SWR 失败后原 40 行不动、无错误文案混入、LS 仍为 500 首未被污染 | **PASS**（`liked-correctness-final-r5.json`；r5 独跑通过） |
| **T4** | `T4 并发请求去重只发1次GET` | 三路并发返回值 `la:500, lb:500, lc:500` 全部完整，服务端实际收到 `pltGetCount: 1`（`plInflight` 去重生效） | **PASS**（`liked-correctness-final-r5.json`；r5 独跑通过） |
| **T5** | `T5 invalidate全量清理(mem内pl清空/ly保留/冷却与inflight清零/代次递增)` | LS 全清（`playlists:null, likedId:null, pl111:null, pl222:null`）；`playlistsDataIsNull:true`、`playlistsPromiseIsNull:true`、**`memPlKeysLeftCount:0`**（内存 `pl:` 键 0 残留）、**`memLyricPreserved` 保留歌词串（`[\{"time\":0,\"text\":\"保留歌词\"\}]` 原样保留，`ly:` 未误删）**、**`plLastFetchAtSize:0`、`plInflightSize:0`、`genIncremented:true`**；无关键 `other:"KEEP_ME"` 与 `lastSong`（`{"id":12345}`）无损 | **PASS**（`liked-correctness-final-r5.json`；真断言版 T5，r5 独跑通过） |
| **T6** | `T6 空歌单miss与缓存命中均显示文案` | `first: "空歌单"`、`second: "空歌单"`（miss 与缓存命中两路径均正确显示空歌单文案） | **PASS**（`liked-correctness-final-r5.json`；r5 独跑通过） |
| **T7** | `T7 已知未登录即时提示不闪列表页` | `mineOn:true, listOn:false, toastShown:true, checkMs:222`（观察 222ms 未闪切列表页；同步判断在 `index.html:3419` 区域） | **PASS**（`liked-correctness-final-r5.json`；r5 独跑通过） |
| **T8** | `T8 慢网列表未返回立即出骨架并自动渲染` | `playlistsDataNull:true`、点击后 **`42ms`**（`fastMs:42`）切出列表页并显示 `8` 行骨架（`title:"我喜欢的音乐"`）；放行列表接口后 **`58ms`**（`afterMs:58`）渲染出曲目，`plsGets:1`（`/api/playlists` 全程只 1 次） | **PASS**（`liked-correctness-final-r5.json`；r5 独跑通过） |
| **T9** | `T9_必修1_30s冷却内加喜欢后UI重开立即拉新数据且新歌上屏` | 加喜欢前 `mid:{lastFetchAtSet:true, memHasPl:true, memLen:500}`（复现 30s 冷却内状态）；`invalidatePlaylists` 后从 UI 重开：新发 GET **`1` 次**（未被冷却拦截），最终 `memLen:501`，首行文本实测 trim 含「**刚加的新歌999999测试歌手**」（原始 `firstRowText` 含换行空白），UI 总耗时 `uiMs:985` | **PASS**（`liked-correctness-final-r5.json`；必修 1 主路径专项，r5 独跑通过） |
| **T10** | `T10_必修1_旧代次晚到响应不写回缓存且调用方拿到最新代次数据` | 旧代次请求晚到自动追拉：`r1Returned:{count:31, hasBNew:true, hasOldA:false}`；`cacheAfter:{memLen:31, memHasOldA:false, lsHasOldA:false, lsHasBNew:true, plLastFetchAtHas:true}`；`pltGetCount:2` | **PASS**（`liked-correctness-final-r5.json`；必修 1 代次校验专项，r5 独跑通过） |
| **T11** | `T11_必修1_旧链先完成不误删新inflight槽位_并发复用不重复发GET` | 旧链先完成不误删新槽位：`refStillThereAfterOldFinished:true`、`extraGotB:true`、`p1GotFreshB:true`、`p2GotB:true`、`inflightClearedAfterAll:true`、`pltGetCount:3`（并发复用未重复发多余请求） | **PASS**（`liked-correctness-final-r5.json`；必修 1 在飞槽位专项，r5 独跑通过） |
| **T12** | `T12_建议a_lsSet返回布尔且lsSetPlaylist配额满重试真实触发且不抛错` | 建议 a 真实重试：`singleReturned:false`、`failOnceCount:1`、**`plAttempts:2`**（第 1 次失败后真实触发第 2 次写入成功）、`stored2Len:1`、`persistentOk:true`（持续配额满也不抛异常） | **PASS**（`liked-correctness-final-r5.json`；建议 a 配额重试专项，r5 独跑通过） |
| **T13** | `T13_建议e_前端冷启动不调权限桥_首次播放调一次且后续幂等` | 建议 e Android 环境幂等（扁平结构）：`isAndroid:true`、冷启动桥调用 **`0` 次**、首次播放后 **`1` 次**、重复播放后仍 **`1` 次** | **PASS**（`liked-correctness-final-r5.json`；建议 e 专项（含 Android UA），r5 独跑通过） |

### 5.8 Bug #2 测试与排障踩坑经验（极具复用价值，后来者少走弯路）

1. **底部 tab 有 `setPointerCapture`，桌面鼠标模式 `page.click` 点不动 tab**：
   - `index.html` 底部 tabs 容器监听了 `pointerdown` 并调用 `tabs.setPointerCapture(pid)` 做液滴滑块手势。
   - **解法**：基准与正确性测试一律用 `browser.newContext({ ..., isMobile: true, hasTouch: true })` 创建触屏上下文，并用 **`page.tap('#tabMine')` / `page.tap('#rowLiked')`**。
2. **点 `#tabMine` 后必须等滑入动画落定再点 `#rowLiked`**：
   - 「我的」页/底部标签有滑入动画。若点完 `tabMine` 立刻 `tap('#rowLiked')`，触摸点坐标会落在移动中的旧位置导致超时或点空。
   - **解法**：`tap('#tabMine')` 后固定 `waitForTimeout(800)` 再点 `#rowLiked`。
3. **打点全局变量千万不要命名为 `window.__m`**：
   - `index.html` 顶部内存分档代码声明了 `var __m = navigator.deviceMemory || 8`。测试脚本若用 `window.__m` 存打点，会被启动脚本覆盖成数字，导致打点全丢且极难察觉。
   - **解法**：测试打点变量使用长且专属的名字，如 `window.__likedBench`。
4. **Chromium 的 CORS `OPTIONS` 预检请求不经过 Playwright 的 `page.route` 拦截**：
   - CORS 预检由 Chromium 网络栈内部发出，`page.route` 默认拦不住 `OPTIONS`；预检延迟必须在本地 mock HTTPS **服务端**按 `req.method === 'OPTIONS'` 精确 sleep 模拟。
5. **`bench-scenarios2.mjs` 的控制台提示文案有误导性，核对文件要看实际写盘路径与 mtime（本轮再次出现）**：
   - 该脚本结束打印的日志文本硬编码写了 `Saved local-bench-...`（从 `bench-local.mjs` 复制时忘了改日志文案），但实际写盘的是 **`scen2-pre-r2.json` / `scen2-final-r2.json`**（上一轮写的是 `scen2-pre.json` / `scen2-post.json`）。只看控制台日志会误判文件被覆盖。
   - **解法**：永远以 `Get-Item` 实测文件字节数与 mtime 为准，不信打印日志的文件名；并在手册里把这个坑写明提醒下一个人。
6. **正确性测试 T2 统计重绘次数时，不要在页面里手动多调一次 `openPlaylist`**：
   - 手动二次调用入口函数会触发 `openPlaylist` 正常的缓存同步渲染，污染重绘计数器。
   - **解法**：只包装 `renderTrackList` 统计一次正常入口打开后由 SWR `.then` 回调引起的重绘次数。本轮定稿实测 `extraRenders: 0`。
7. **已知未登录分支必须是同步判断（`index.html:3419`），防止「先切列表页再异步退回」闪屏**：
   - 把 `if(playlistsData && !playlistsData.liked){ toast('还没有登录'); return; }` 放在同步代码路径中，在点击事件栈内直接返回。本轮 T7 实测 `mineOn:true, listOn:false, checkMs:252` 验证无闪屏。
8. **【本轮新增·必修 1 测试笔误教训】断言测试数据的 id 时，必须按造数 helper 的真实公式写，不能拍脑袋写数字**：
   - 本轮 T11 首轮失败纯粹是因为脚本写了 `id === 700`，而 `mkTracks(8, 700)` 的公式是 `id = 100000 + offset + i`（首项 `100700`）。
   - **教训与自查方法**：写涉及具体 id/标题的断言前，先在 Node 里跑一行 `console.log(mkTracks(8,700)[0].id)` 打印真实生成值；遇到 `pass:false` 先看 `detail` 里**哪些子断言为 true、哪些为 false**——本轮首轮 T11 的 `refStillThereAfterOldFinished` 已经是 `true`，这一眼就能区分出「产品机制已成立，只是 id 比对字符串/数值写错」，避免冤枉产品代码去乱改缓存逻辑。
9. **【本轮新增·建议 e 测试环境教训】凡测试依赖 `IS_ANDROID` 或 `hasNativeMedia()` 的原生桥逻辑，必须给 Playwright context 显式设置含 `Android` 的 `userAgent`**：
   - `IS_ANDROID = /Android/i.test(navigator.userAgent)`（`index.html:635`），`hasNativeMedia()`（`1248–1250`）同时要求 `IS_ANDROID` 与 `window.MTMedia && typeof MTMedia.syncState === 'function'`。桌面默认 UA 下注入假的 `window.MTMedia` 也过不了 `IS_ANDROID`。
   - **解法**：`browser.newContext({ userAgent: 'Mozilla/5.0 (Linux; Android 14; ...) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/... Mobile Safari/537.36', ... })`，并在断言前先校验页面内 `IS_ANDROID === true` 与桥对象已挂载（本轮重测 T13 的 `coldInfo: {isAndroid: true, hasBridge: true}` 就是这个前置自检）。
10. **【本轮新增·免端口冲突技巧】测试纯前端逻辑时优先用 `page.route('https://tauri.localhost/**', route => route.fulfill(...))` 替代在 443 端口起本地 HTTPS 服务器**：
    - 多组基准/正确性测试并行时，`127.0.0.1:443` 是单点资源（且 Windows 上 `tailscaled.exe` 本就长期监听 443！**绝不能杀 `tailscaled.exe` 或强行抢占 443**，只能用特定回环绑定/复用既有 harness 或在 `route.fulfill` 里直接提供 HTML）。
    - `route.fulfill({ status: 200, contentType: 'text/html; charset=utf-8', body: fs.readFileSync(htmlPath, 'utf8') })` 对 `https://tauri.localhost/` 直接返回 `index.html` 内容，再拦截 `/api/**` 伪造 JSON 响应，**完全不碰本机 443 监听**，无 CORS 问题（同源页面请求同源 `/api/`），速度还更快。T11/T13 独立重测就是用这个方式一次通过的。
11. **【本轮新增·模型保真教训】模拟 Android 12+ 前台服务限制的桩，只对「非前台提升」抛拒绝异常，且必须区分 `stopForeground` 的 `REMOVE` 与 `DETACH`**：
    - 如果把 `startForeground` 写成「开关一开就全部抛异常」，会把**已经处于前台的服务正常刷新通知**也误判为失败——真实 Android 不会拒绝前台内刷新！这曾导致早期桩结论不可信（无条件成功）与另一种极端桩失真。
    - **正确做法**（本轮 `Service.java` 14–31 行已落实）：`if (rejectFg && !this.foreground) { failures++; throw ...; }`；`foreground` 状态只在成功 `startForeground` 或 `stopForeground` 时改变，且 `DETACH`（flag=2）保留通知、`REMOVE`（flag=1）撤通知。同时 `enterForeground()` 内部会依次尝试带类型三参和两参重载，统计底层调用次数（`startFgCalls`）时要把一次 `enterForeground` 对应最多 2 次底层 `startForeground` 算进去（N3/N4 计数吻合全靠这个细节核对）。

---

## 6. 以后同类 Bug 排查 SOP（可直接照着做）

本章是给后续维护者的**实战排查手册**。总原则只有四条：
1. **先取证，后改码**：没有抓到停播/变慢那一刻的调用栈、事件序列或请求时间戳之前，不凭直觉改逻辑。禁止「猜一个原因 → 改一版 → 让用户去试」。
2. **先区分「谁在暂停 `<audio>`」**：JS 显式 `audio.pause()` 与 Chromium C++ 内部暂停（`Suspend(kSystem)`）留下的痕迹**完全不同**，这是音乐播放器排查的第一分流口。
3. **控制变量做对照组**：怀疑 A 时，设计「只有 A、没有 B」的对照实验（如本次 `no-wv-focus` 只跑原生服务单焦点，直接证明原生 4s 节流包无害）。一个好对照组能顶十次盲猜。
4. **证据分级与诚实标注**：写结论时标清 `[S]`（当前源码）、`[E]`（实验直接测得）、`[U]`（未验证推断）。跨时钟数据不要直接相减。

### 6.1 通用取证工具箱（复制即用）

#### 工具 1：前端 `<audio>` 方法调用 + DOM 事件 + 原生指令全量打点

把下面这段 JS 通过 Playwright `page.addInitScript(...)` 注入，或临时放在页面脚本最前面（注意：必须早于业务代码绑定事件，但业务里 `const audio = ...` 创建的对象也会被原型 hook 覆盖）：

```js
// 打点记录到 window.__audProbe（切勿用 window.__m 等短名，会被页面变量覆盖）
window.__audProbe = { t0: performance.now(), events: [], n2j: [] };
(() => {
  const now = () => Math.round((performance.now() - window.__audProbe.t0) * 10) / 10;
  for (const m of ['play', 'pause', 'load']) {
    const orig = HTMLMediaElement.prototype[m];
    HTMLMediaElement.prototype[m] = function (...args) {
      window.__audProbe.events.push({
        t: now(), kind: m + '()', ct: +this.currentTime.toFixed(4), paused: this.paused,
        rs: this.readyState, err: this.error ? this.error.code : 0,
        stack: (new Error().stack || '').split('\n').slice(2, 7).map(s => s.trim()).join(' <- ')
      });
      return orig.apply(this, args);
    };
  }
  const attach = () => {
    const a = document.querySelector('audio');
    if (!a || a.__hooked) return;
    a.__hooked = true;
    ['play', 'playing', 'pause', 'waiting', 'stalled', 'canplay', 'loadedmetadata', 'emptied', 'ended', 'error', 'ratechange', 'volumechange'].forEach(k => {
      a.addEventListener(k, () => {
        window.__audProbe.events.push({ t: now(), kind: 'DOM:' + k, ct: +a.currentTime.toFixed(4), paused: a.paused, vol: a.volume, muted: a.muted, rs: a.readyState, err: a.error ? a.error.code : 0 });
      });
    });
  };
  new MutationObserver(attach).observe(document.documentElement, { childList: true, subtree: true });
  attach();
  // 若关注原生下发给前端的每条命令（可在 window.__mtNativeMedia 定义后包一层）：
  const wrapNative = () => {
    if (typeof window.__mtNativeMedia === 'function' && !window.__mtNativeMedia.__wrapped) {
      const fn = window.__mtNativeMedia;
      const w = function (cmd, arg) {
        window.__audProbe.n2j.push({ t: now(), cmd, arg, ct: (document.querySelector('audio') || {}).currentTime });
        return fn.apply(this, arguments);
      };
      w.__wrapped = true; window.__mtNativeMedia = w;
    }
  };
  setInterval(wrapNative, 100);
})();
```

**读打点结果的第一分流判据：**
- 出现 `kind: "pause()"` → **有 JS 代码显式调了 `audio.pause()`**，直接看 `stack` 字段定位调用源（栈里的行号是当时的 HTML 行号，注意核对当时磁盘文件版本与快照是否一致）。
- **只有 `kind: "DOM:pause"`，前后没有对应的 `pause()`** → **`<audio>` 不是被 JS 代码停的，而是被 Chromium 引擎内部暂停了**（如 `AudioFocusDelegate.OnSuspend → MediaSessionImpl.Suspend(kSystem)`，或系统级媒体会话路由动作，或解码器致命错误）。此时**别再在 JS 里翻 `audio.pause()` 了，立刻去查音频焦点与原生服务！**
- 若 `stack` 里出现 `Object.go`（切歌动画）、`enterBackgroundRelease`（后台释放）等，对照 2.4 节「前端所有暂停路径表」与 2.5 节守卫条件逐条核对。

#### 工具 2：原生 `sendToJs` 源头追踪（真机调试）

当前 `MtMediaService.kt` **默认没有写 `Log` 日志**（全文无 `Log.d` 调用），所以真机直接 `adb logcat` 看不到服务内部决策。需要定位「是不是原生发了 pause/play」时，临时在 `sendToJs`（`MtMediaService.kt:148`）方法体第一行加：

```kotlin
android.util.Log.d("MtMediaCmd", "sendToJs cmd=$cmd arg=$arg statePlaying=${state.playing} inFg=$isInForeground trans=$inTrackTransition", Throwable("src"))
```

重打包临时装机后执行（`adb` 需来自 Android SDK `platform-tools`，本轮未在真机执行，属标准调试命令）：

```powershell
adb logcat -c
adb logcat -v threadtime MtMediaCmd:D AndroidRuntime:E *:S
```

`Throwable` 栈会直接告诉你是 `applyState`、`requestAudioFocus`（若未来有人又加回来）、`sessionCallback`、`onDestroy` 还是通知按钮发的。**调试完务必删掉这段日志再提交**（本项目 `patch-android.mjs` 自检 marker 不包含 `MtMediaCmd`，但保持代码干净是纪律）。

#### 工具 3：系统音频焦点栈与前台服务状态（真机黄金命令）

当怀疑「多组件抢焦点」「焦点没释放」「前台服务还在但通知死了」时，这三条命令最有用：

```powershell
# ① 看系统真实音频焦点栈：搜输出中的 "Audio Focus stack entries" 或 "focus stack"
adb shell dumpsys audio

# ② 看本服务是否还在运行、是否 isForeground、前台通知 id
adb shell dumpsys activity services | findstr /C:"MtMediaService" /C:"isForeground" /C:"foregroundId"

# ③ 看音频焦点变更事件流（Android 的 MediaFocusControl 日志 tag）
adb logcat -v threadtime MediaFocusControl:V AudioFocusDelegate:V *:S
```

在 `dumpsys audio` 的焦点栈里，**每个请求者会显示它的 `clientId`**（形如 `android.media.AudioManager@7a3f9e2org.chromium...` 与 `android.media.AudioManager@1b2c3d4xyz.mtzoey.music...`）。如果同一个包名下出现**两个不同 `@hash` 的 clientId**，且一个来自 `org.chromium...`、一个来自自家 Service，就当场抓到了「同进程双焦点客户端」的铁证（对应 3.1.1 `getIdForAudioFocusListener` 的源码机制）。

### 6.2 类型一：固定时间点暂停 / 点播放不恢复排查清单

遇到「播到 X 秒就停」「点播放没反应/秒停」，按以下顺序走，不要跳步：

1. **先确认 `X` 是整秒、固定毫秒还是固定比例？**
   - 固定整秒（如永远停在 `0:04`）→ 查所有受 `timeupdate` 整秒节流 + 时间节流双重控制的同步函数（本项目 `syncMediaPos`：跨整秒判断 `sec !== lastMediaSyncSec` **且** `now - lastMediaSyncAt >= 4000`）。`0:04` 这种「在节流窗口外第一次跨过整秒」的时间点最常见。
   - 固定秒数与网络快慢无关、任何设备都一样（如精确 30.000s）→ 查流 URL 有效期/CDN 截断、Range 请求头、服务端代理缓存分片、`audio.error` 的 `MediaError.code`（`MEDIA_ERR_NETWORK=2`、`MEDIA_ERR_SRC_NOT_SUPPORTED=4`）。
2. **用工具 1 抓 `pause()` 栈或纯 DOM `pause`（5 分钟定性）**，对照下表定位：

   | 打点表现 | 第一嫌疑方向 | 下一步查什么 |
   | --- | --- | --- |
   | `pause()` 栈顶是 `window.__mtNativeMedia` | 原生服务主动下发了 `pause` | 用工具 2 在原生 `sendToJs` 打调用栈；重点查焦点回调（`LOSS`/`DELAYED`）、`MediaSession.Callback.onPause/onStop`、`MainActivity` 生命周期回调、降级/僵尸保护逻辑 |
   | `pause()` 栈顶是 `$.onclick`（播放按钮 handler） | 用户点击落在了按钮的「暂停分支」，即点击瞬间 `audio.paused === false` 或 UI 态与真实播放态不一致 | 查按钮 handler 判断条件（本项目当前 `1842` 行 `if(audio.paused \|\| audio.ended \|\| audio.error) nativePlayAudio(); else { nativeExplicitPause = true; ... audio.pause(); }`）；查是否刚有另一个来源把歌悄悄恢复播放了（「偷跑」后用户以为没播，点一下反而按暂停） |
   | `pause()` 栈顶含 `Object.go` / `SWITCH` | 切歌流程（上/下一首、心动/随机、歌单点歌） | 检查是否误触发了切歌手势/键盘方向键/MediaSession `next/previous` 回调；`SWITCH` 动画中 `SWITCH.running()` 是否会吞掉紧接着的播放键点击（2.5.1） |
   | `pause()` 栈顶含 `enterBackgroundRelease` 或 `visibilitychange` 回调 | 页面被判定进入后台而主动暂停 | 真机上有无锁屏、切分屏、小窗、弹出系统权限对话框、息屏超 2 分钟触发释放；确认业务预期是「后台继续播」还是「后台释放」 |
   | 只有 DOM `pause`，无 `pause()` 栈 | Chromium C++ 内部 `Suspend`（绝大多数为音频焦点被抢） | `dumpsys audio` 查焦点栈；查 WebView 内 `<audio>` 是否收到了 `LOSS` 或 `LOSS_TRANSIENT`；检查外部 App（音乐/视频/游戏/语音助手）是否抢了焦点 |
   | `play()` 调用后 10–200ms 内出现 `pause()`，且栈顶是 `__mtNativeMedia` | **迟到的异步 `pause` 命令杀死了刚恢复的播放**（本次 T4 修复前的典型现象） | 画消息时序图：对比 `play()` 时刻与上一条原生 `pause` 入队时刻；给 `pause` 指令加序列号/状态版本校验（或像本次一样根除产生异步 `pause` 的来源）；检查 `audio.play()` Promise 的 `playSeq` 守卫 |

3. **检查「点播放完全没反应」（连 `play()` 都没调）的 3 个守卫**（全部在本项目 2.5.2 节有源码位置）：
   - `SWITCH.running()`：切歌三格动画进行中的 ~1.14s 内点播放键直接 `return`；
   - `performance.now() < playClickBlockUntil`：封面/播放键横向拖拽手势触发后 500ms 内屏蔽点击（防止滑动误触播放）；
   - `isSwitching` / `playSeq` 竞态：连续切歌时 `audio.play()` 的 Promise 被后一次操作废弃（AbortError），检查 `.catch` 里是否把非预期异常静默吞了。

### 6.3 类型二：音频焦点互抢 / 后台停播 / 来电不续播排查清单

1. **铁律检查：整个 App 进程里有几个「向系统申请音频焦点的客户端」？**
   - 打开代码全局搜索 `requestAudioFocus`（Kotlin/Java 侧）以及 `AudioFocusRequest`。
   - 只要你的网页是用 `<audio>` 播放音乐，WebView 内建 `AudioFocusDelegate` **天然就是 1 个焦点请求者**。原生 Service 里若**再有** `requestAudioFocus`，就是 **2 个**（同一 UID 下 `clientId` 不同，3.1.1 源码实证）。
   - **健康目标**：对基于 `<audio>` 的 Tauri/WebView 播放器，**只允许 WebView 申请焦点**。原生服务负责「前台服务身份、通知卡片、MediaSession 按键转发、WakeLock」，**不持有、不申请、不放弃系统音频焦点**。

2. **如果确实要动焦点逻辑，先对照这张「三层语义不混淆表」：**

   | 场景 | AOSP 系统返回码 | Chromium C++ 映射结果 | WebView Java `AudioFocusDelegate` 实际动作 | 维护者最容易写错的地方 |
   | --- | --- | --- | --- | --- |
   | 正常拿到焦点 | `AUDIOFOCUS_REQUEST_GRANTED` (1) | `kSuccess` | 返回 true，继续播 | 无 |
   | 焦点被锁但允许延迟 | `AUDIOFOCUS_REQUEST_DELAYED` (3) | **Java 层已把 DELAYED 转成 `return true`**，所以 C++ 收到 **`kSuccess`** 而非 `kDelayed`（3.2.2 / 3.2.3） | 返回 true，**保持当前播放** | 原生自己写 listener 时把 `DELAYED` 当失败/暂停处理（本次 Bug #1 链路乙！） |
   | 可闻前延迟（`kDeferAudioFocusUntilAudible`） | 此时尚未向系统发请求 | `kDelayed`（C++ 层延迟标志） | 尚未创建 Java 请求；C++ `audio_focus_state_` 已是 `ACTIVE` | 以为 `kDelayed` 就是系统返回了 `DELAYED`（两者名字像但完全不是一回事） |
   | `AUDIOFOCUS_LOSS` (-1，永久丢失) | 回调 `-1` | `OnSuspend` 中 `IsActive()` 为 true → `Suspend(kSystem)` | 先 `abandonAudioFocus()`，再 `onSuspend`（3.2.2/3.2.3） | 原生再插一脚 `sendToJs("pause")`，与 WebView 自己停播重复且干扰状态 |
   | `AUDIOFOCUS_LOSS_TRANSIENT` (-2，短暂丢失如来电) | 回调 `-2` | `Suspend(kSystem)`，`suspended_for_focus_loss_ = true` | **不 abandon**，等 `GAIN` 自动 `OnResume`（无论来电多久） | **在 `LOSS_TRANSIENT` 里调 `abandonAudioFocus()`**——一旦 abandon，焦点栈就退出了，之后来电结束 `GAIN` 不会顺延给你，永远无法自动续播！ |
   | `AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK` (-3) | 回调 `-3` | 通常 `kSuccess`（chromium 对 duck 不走 Suspend） | `mIsDucking = true` + `onStartDucking` | 原生和 WebView 同时降音量导致叠加 duck 到几乎无声（所以 `setWillPauseWhenDucked(false)` + 单一控制方很重要） |

3. **暂停来源分流自检（本轮必修 2 新增，决定服务会不会 3s 降级）**：
   - 前端变量 `nativeExplicitPause`（`index.html:1272` 声明，随 `syncNativeMedia` 以 `explicitPause: !!(nativeExplicitPause || audio.ended)` 在 **1293** 行上报）是区分「用户显式暂停」与「外部焦点暂停」的唯一依据：
      - **置 `true` 的位置（用户显式暂停或失败终态收停）**：原生 `__mtNativeMedia` `'pause'`（**`:1346`**）、`'toggle'` 暂停分支（**`:1349`**）、播放键 `onclick` 暂停分支（**`:1842`**）、失败终态收停函数 `settleNativePlaybackFailure()`（**`:1303`**）。
      - **清 `false` 的位置（恢复/主动起播）**：`nativePlayAudio`（**`:1320`**，函数 `1307–1338`）、`playSong`（**`:1450`**）、`audio.onplay`（**`:1956`**）。注意 `playSong` 在 **`:1454`** 行换歌 `pause()` 之前已先清 `nativeExplicitPause=false`（**`:1450`**）并置 `nativeTrackTransition=true`（**`:1451`**）。
     - **`audio.onpause`（**:1957**）刻意不改 `nativeExplicitPause` 也不清 `nativeTrackTransition`**：C++ 外部焦点暂停（`Suspend(kSystem)`）直接操作底层播放器、不经 JS `audio.pause()`，所以 `onpause` 触发时 `nativeExplicitPause` 保持 `false`。
      - **特殊中间窗口**：`SWITCH.go` 切歌动画 `go`（`1742–1768`）起步在 **`:1756`** 行先 `audio.pause()`（不设 `explicitPause`，SWITCH 动画总长约 1.14s 后 `done()`（`1761–1765`）在 **`:1764`** 调 `playSong(queue[qIndex])`）——这一瞬间上报的是 `playing:false, transitioning:false, explicitPause:false`，原生走「保持前台」分支不 3s 降级，`playSong` 接上 `transitioning:true` 全程无缝前台。
    - 原生 `applyState`（`MtMediaService.kt:440–502`）在非切歌暂停分支（`476–499`）先执行公共 `releaseWakeLock()`（**`:482`**），再按三分支分流：**`if (s.explicitPause)`（`483–486`）→ `scheduleDowngrade()`（`:486`）3s 降级**；**`else if (isInForeground)`（`487–493`）→ 不 3s 降级，保持前台并 `postDelayed(focusHoldTimeoutRunnable, FOCUS_PAUSE_HOLD_MAX_MS)`（`:493`）排 15min 上限**；**`else`（`494–498`，即降级后收到非显式暂停态）→ `performDowngrade()`（`:496`）保持非前台并 `return`（`:497`）**。

4. **「来电/语音结束后没自动恢复」6 步排查**：
   - ① 短暂丢失（`LOSS_TRANSIENT`）期间有没有任何代码调了 `abandonAudioFocus`？（包括 `onpause` JS 回调里调原生暂停再触发原生 abandon——间接 abandon 也算！原生退干净后，重点查前端 `audio.onpause` 里有没有写触发二次暂停的逻辑）
   - ② 在丢失期间有没有收到过 `AUDIOFOCUS_LOSS`（永久）？收到过说明焦点栈已判死刑，不会自动顺延 `GAIN`。
   - ③ 原生服务有没有误把外部焦点暂停当成显式暂停 3s 降级了？看同步 JSON 里的 `explicitPause` 字段：若是外部焦点暂停且服务被 3s 撤了前台，则恢复时需在后台重新 `startForeground`——一旦落入 Android 12+ 非豁免后台状态就会抛 `ForegroundServiceStartNotAllowedException`。检查 `explicitPause` 是否在前端被意外置成了 `true`（最常见原因：用户在来电前自己点过暂停、或前端某处误调了 `__mtNativeMedia('pause')` / 播放键暂停分支）。
   - ④ 若服务此前已经降级（显式暂停超 3s、外部焦点保持超 15min 超时降级 `focusHoldTimeoutRunnable` 或切歌 25s 超时降级）：检查恢复时 `enterForeground()` 是否被拒（logcat 搜 `ForegroundServiceStartNotAllowedException` 与自定义日志）。按当前设计，被拒后会进入 t=3/6/9/12/15s 共 5 次重试；**15s 全败后服务会主动发 `pause` 收停 `<audio>`**（见 `fgRetryRunnable` 收停分支 224–234 行，其中 `pause` 指令在 `:230`）——所以在非豁免后台若看到「自动重试了约 15 秒最终变成暂停」，这是**限制无前台保护播放窗口不超出 15s 的有意保护行为**，不是 bug；用户点通知栏播放按钮（官方豁免）或回 App 点播放即可恢复。
   - ⑤ 恢复时系统把 `GAIN` 顺延给了哪个 `clientId`？（看 `dumpsys audio` 或 logcat `MediaFocusControl`）如果顺延给了另一个进程或同进程其他客户端，负责发声的 `<audio>` 收不到恢复信号。
   - ⑥ 前端自动恢复逻辑是否把「外部暂停」和「用户手动点暂停」混在一起？（当前定稿由 WebView 自己判断 `kFocusGainResumesOnlyFocusLossPauses`，JS `audio.onpause` 不拦截外部恢复；`nativeExplicitPause` 只用于告诉原生「这次暂停要不要 3s 降级」，不拦截 WebView 恢复播放）。

### 6.4 类型三：前台服务 / 后台保活 / 通知僵尸与系统版本限制排查清单

1. **「僵尸服务」识别与三层防线自检（本轮必修 3 升级版）**：
   - **典型僵尸症状（无 WebView 空壳）**：进程被杀/Activity 销毁后 `webViewRef` 为 null，残留通知或 MediaSession 回调拉起服务，下拉栏出现播放卡片、`dumpsys activity services` 显示 `isForeground=true` 甚至持 WakeLock，但点播放/切歌毫无声音——因为发声体 WebView `<audio>` 根本不存在。
   - **生命周期与三层防线必查点（对照当前定稿精确行号）**：
     - `MainActivity.onDestroy`（`MainActivity.kt:65–72`）调用 `detachWebView(wv, isChangingConfigurations)`（69 行），`onWebViewCreate` 里 `attachWebView`（61 行）绑定新 WebView。
     - `detachWebView`（`MtMediaService.kt:106–118`）：`changingConfigurations == true`（屏幕旋转等配置变化）直接 return 保留会话；否则 `bridgeHandler.post` 复查 WebView 仍为空时调 `stopEverything()` 停服。
     - **第 1 层防线：`onCreate`（308–325）**只做 `mediaSession.setActive(true)`（**:318**）与 `enterForeground()` 前台占位（**:322**），**绝不调用 `acquireWakeLock()`**——避免僵尸空壳持锁。
      - **第 2 层防线：`onStartCommand`（`329–397`）开头 `339–352` 无 WebView 总防线**：`webViewRef == null` 时，仅当 `STATE` action 且 payload `playing == true`（`livePlayingState` **`:341–343`** 判定）给 **1500ms `pendingWebViewRecheck`**（声明于 **`:249–253`**）复查宽限（先 `removeCallbacks`（`:346`）再 `postDelayed(..., 1500L)`（**`:347`**）；宽限分支本身**不再重复调 `enterForeground()`**）；其余一切 action（通知 PLAY_PAUSE/NEXT/PREV/STOP/DISMISS/未知/null 以及非播放 STATE）**一律调 `stopEverything()`（**:349**）并 `return START_NOT_STICKY`（**:351**）**。
     - **第 3 层防线：全部 7 个控制入口首行守卫**——`userPlay`（500–504）、`userPause`（525 起）、`userNext`（540）、`userPrev`（546）、`sessionCallback.onSeekTo`（260）、`onFastForward`（266–267 对应）、`onRewind`（267 对应）在 `webViewRef == null` 时**立即 `stopEverything(); return`**，连 1.5s 宽限都不给（堵死宽限窗口内用户点媒体键绕过总防线的竞态）。
     - `onStartCommand` 末尾统一返回 **`START_NOT_STICKY`**（**:396** 行）——绝不能用 `START_STICKY`（否则系统杀服务后会用 `null` Intent 拉起无 WebView 空壳服务！）。
      - `onTaskRemoved`（**`399–415`**）与 `stopEverything`（**`557–578`**）配合：无 WebView 时 `onTaskRemoved` 立即 `stopEverything()`（**`:405–406`**）；有 WebView 且在播时保持前台续播（**`:407–413`**），但若紧接着 `MainActivity.onDestroy` 销毁 WebView 走 `detachWebView(false)`，仍会触发停服。`stopEverything` 置 `state` 为 `playing=false, explicitPause=true`（**`:566`**）、`releaseWakeLock()`（**`:567`**）、发 `sendToJs("pause", 0.0)`（**`:568`**）、`mediaSession.setActive(false)`（**`:570`**；`onDestroy` 内另有一处 `:421`）、`stopForeground(STOP_FOREGROUND_REMOVE)`（**`:573–574`**）、`cancel(NOTIF_ID)`（**`:576`**）并 `stopSelf()`（**`:577`**）。**注意 `onTaskRemoved` 的保留分支只在 WebView 尚未销毁的窗口有效；一旦 `MainActivity.onDestroy`（`MainActivity.kt:65–72`）执行 `detachWebView` 销毁/脱离 WebView，必须停服**（发声体随 WebView 物理销毁，留服务无意义，见建议 d 说明）。
     - manifest 的 `android:stopWithTask="false"` 由 `patch-android.mjs:76` 注入（服务声明数组 **71–79** 行，`android:enabled="true"` 74、`exported="false"` 75、`foregroundServiceType="mediaPlayback"` 77）——因为 `stopWithTask="false"`，划掉任务时系统默认**不直接杀服务**，所以上面这套自清理防线缺一不可！

2. **Android 12+ / 13+ / 14+ / 15+ 前台服务与后台启动红线（对照官方豁免列表）**：
   - **Android 12+ 后台启动限制（`ForegroundServiceStartNotAllowedException`）**（官方专页 URL 见附录 A.1）：
     - **官方豁免场景（可以后台启动/提升前台服务）**：用户点击与 App 相关的 UI 元素（**通知上的按钮 `PendingIntent`**、桌面 widget、`Activity`、气泡）、App 从可见状态切换、高优先级 FCM、精确闹钟、特定系统广播/角色、Companion Device Manager、用户关闭了本 App 的电池优化、有悬浮窗权限等。
     - **非官方豁免场景（默认会被拒）**：**音频焦点归还（focus gain 自动续播）**、**普通 MediaSession 媒体按键（耳机/蓝牙媒体键回调，非直接点通知按钮）**、后台静默定时器自动重试。
     - 本项目对应设计：
       1. **显式暂停仍走 3s `DETACH` 降级**（`PAUSE_DOWNGRADE_MS = 3000`）：此时通知变为非 ongoing（`setOngoing(state.playing || isInForeground)`，`MtMediaService.kt:771`）但 MediaSession 保持 active，用户之后**点通知播放按钮**走官方豁免通道恢复；
       2. **外部焦点暂停保持前台 ≤15min、只释放 WakeLock**：焦点归还续播时服务本就在前台，**不需要后台 `startForeground`**；
       3. **切歌慢网间隙 `inTrackTransition` 保持前台 25s 上限**（`TRACK_TRANSITION_MAX_MS`，常量 89 行）防慢网 URL 等待中途降级；
       4. **任何路径 `enterForeground()` 失败都走 15s 有上限重试（`fgRetryRunnable` 204–235），全败收停分支 224–234 主动 `pause`（`:230`）**；`enterForeground(): Boolean`（**616–638**）如实返回 `startForeground` 成败（内部 **621/623** 分别尝试带 `FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK` 的三参重载与普通两参重载，catch 中 **630** 再兜底一次两参，**绝不使用 `ContextCompat.startForegroundService`**，而 `syncFromJs` 里拉起服务用的是 `app.startForegroundService(intent)`（**137** 行）+ 低版本 `app.startService`（138）+ catch 回退 `app.startService`（140））；
        5. **`userPlay`（`504–528`）**顺序是：首行无 WebView 守卫（无则 `stopEverything()` 并 `return`，**`:505–509`**）→ `isStopped = false`（`:515`）与 `mediaSession.setActive(true)`（**:516**）→ `sendToJs("unduck", 0.0)`（**:518**）→ `state.copy(playing = true, explicitPause = false)`（**:521**）→ `enterForeground()`（**:522**）→ `acquireWakeLock()`（**:523**，非引用计数锁，重复 acquire 安全）→ `!fgOk` 走 `startFgRetryChain()`（**:524**）→ 刷新 MediaSession/通知（`:525–526`）→ 发 `sendToJs("play", 0.0)`（**:527**）。先尝试进前台再发 `play`，满足 Android 15+ 对 `mediaPlayback` 类型前台服务的启动要求，同时后台被拒时有重试/收停闭环。
   - **权限完整性与申请时机（`patch-android.mjs:51–68` 幂等注入 4 项权限）**：
     - 数组在 **51–56 行**（`FOREGROUND_SERVICE` 52、`FOREGROUND_SERVICE_MEDIA_PLAYBACK` 53、`POST_NOTIFICATIONS` 54、`WAKE_LOCK` 55），去重后插在 `INTERNET` `<uses-permission>` 之后（`patch-android.mjs:57–67`）。
     - **`POST_NOTIFICATIONS`（Android 13+）现在在「首次播放」时才请求，不在冷启动请求（建议 e）**：`MainActivity.onCreate`（`MainActivity.kt:19–32`）已删除权限请求；`MediaBridge.requestNotificationPermission()`（`MainActivity.kt:94–99`，`@JavascriptInterface`）内部 `runOnUiThread` 调 `requestNotificationPermissionOnce()`（34–42 行，检查 SDK≥33 与 `checkSelfPermission` 后 `requestPermissions(..., 9201)`）。前端 `ensureNativeNotificationPermission()`（`index.html:1253–1261`，单次去重标记 `nativeNotifPermRequested` 在 1252）在 `nativePlayAudio()`（**:1308** 调用点，函数区间 `1307–1338`）与 `audio.onplay`（**:1956**）调用。
     - **未授予 `POST_NOTIFICATIONS` 的后果**：`mediaPlayback` 前台服务依然合法运行、播放正常，但在 Android 13+ 上用户可能在下拉通知抽屉里看不到媒体卡片（所以排查「服务在跑但没通知卡片」时先查 `adb shell pm grant` 状态，不要误判为前台服务没启动）。
   - **排查命令**：若真机报 `MissingForegroundServiceTypeException` 或 `SecurityException: Permission Denial: startForeground...`，检查线上 CI 构建产物的合并后 `AndroidManifest.xml`（因为 Tauri 仓库里**根本没有** manifest，全靠 workflow 里的 `patch-android.mjs` 注入！）。排查线上包问题第一件事就是确认 `build-android.yml` 里 `patch-android.mjs` 步骤排在 `tauri android init` **之后**、`tauri build` **之前**（见 0.4.3）；并检查 `patch-android.mjs` 自检 marker（MainActivity marker 数组与自检在 **`src-tauri/android-media/patch-android.mjs:191–192`**、Service 在 **`:195–196`**）是否全部命中（`patch-android.mjs` 缺 marker 会抛错中止构建，详见 `run-patch-test` 逻辑）。

3. **小米 / HyperOS / MIUI 等 OEM 后台省电问题 `[U]`**：
   - 标准 AOSP 保活通过不代表厂商 ROM 不杀后台网络/限制自启动。若日志里前台服务未死但网络请求被挂起，需在真机引导用户设置「省电策略：无限制」、允许自启动并锁定后台任务卡片。本轮未在小米 12S 真机专项测试省电白名单差异与厂商 ROM 对后台 `startForeground` 的额外拦截策略，记录为待真机验证项。

### 6.5 类型四：跨源接口慢、预检阻塞与列表首屏性能排查清单

1. **必做的「三段分离」打点（别再只看一个总时长）**：
   接口慢还是前端慢，只有把三个时刻分开打点才说得清：
   - **T1 业务发起时刻**：页面代码调用 `fetch` 的时刻；
   - **T2 网络分段时刻**：浏览器发出 `OPTIONS`、收到 `OPTIONS` 响应、发出 `GET`（T2 的服务端 `tIn`）、服务端写完响应（`tOut`）、浏览器收到响应头、JSON 解析完成；
   - **T3 渲染时刻**：列表容器切为可见的时刻、首行 DOM 插入的时刻、图片 `load` 及 `img.decode()` 完成的时刻。

   在浏览器页面里快速打点 `fetch` 与 `json` 的参考模板（与本文 5.3.2 诊断脚本同原理）：

   ```js
   window.__netTrace = [];
   const nt = (ev, extra) => window.__netTrace.push({ t: Math.round(performance.now()), ev, ...extra });
   const of = window.fetch;
   window.fetch = function (input, init) {
     const url = typeof input === 'string' ? input : input.url;
     if (!url.includes('/api/')) return of.apply(this, arguments);
     nt('fetchCall', { url: url.replace(location.origin, '') });
     return of.apply(this, arguments).then(res => {
       nt('headersBack', { url: url.replace(location.origin, ''), status: res.status });
       const oj = res.json.bind(res);
       res.json = () => oj().then(j => {
         nt('jsonDone', { url: url.replace(location.origin, ''), keys: Object.keys(j || {}), tracks: j?.tracks?.length });
         return j;
       });
       return res;
     });
   };
   // 在入口函数首尾手动加 nt('openEnter') / nt('openExit')；DOM 首行用 MutationObserver 观察
   ```

2. **跨源性能三查（APK 请求线上 `mtzoey.xyz` 专属）**：
   - **查自定义头**：`api()` 只要带 `x-netease-cookie` 就一定不是「简单请求」，**必发 `OPTIONS` 预检**（1.2 节）。
   - **查服务端预检缓存响应头**：看 `vercel.json` 与各 `api/*.js` 的 CORS 响应头里有没有 `Access-Control-Max-Age`。没有它，每次 API 请求都要额外付一次完整跨洋/跨境 RTT 的 OPTIONS 开销（本地 moderate 档就占 200ms，真机跨境可能 300–800ms）。
   - **查同 URL 并发与客户端请求合并**：前端「预拉/预热」「队列预填」「用户点击打开」是否各自裸调 `api('/api/playlist?id=...')`？没有共享 Promise（如 `plInflight`）就会出现**同 URL 多个非简单请求并发**，在预检缓存不共享/未及时复用时出现「第二个 GET 推迟到第一个完成后才发出」的排他等待（5.3.2 双向时间戳实证）。**客户端层面做 `inflight Map` Promise 去重，既省流量又彻底绕开同 URL 并发调度坑。**

3. **读性能数据时先过「口径自检三问」**（本次差点把网络撞车误判成渲染慢的教训）：
   - ① 分子分母（如 `firstRowAt - tOut`）里的 `tOut` 来自**同一个请求**吗？如果页面有并发请求，`find(...)` 选了 A 请求的完成时间、`firstRowAt` 却是 B 请求渲染出来的，差值就会凭空多出 A 的耗时。
   - ② `tIn` 是**服务端收到 GET 的时刻**还是**页面调用 `fetch` 的时刻**？前者已经包含了 OPTIONS 预检往返，别把预检耗时重复加一遍。
   - ③ 选中目标请求的过滤条件有没有「回退 `|| list[0]`」？预热在点击前完成时，`tIn >= tClick` 匹配不到预热请求，回退到 `list[0]` 就会出现 `点击→接口请求` 为**负数**、而 `接口返回→首行` 为**上千毫秒正数**的组合——这种组合永远先看原始 `clickToFirstRowMs` 与请求明细，别被派生字段误导。

4. **列表缓存正确性自检清单（改任何缓存代码后逐项打勾；含本轮必修 1 与建议 a 新增项）**：
   - [ ] 缓存写进去前是否严格校验了数据结构（`d && Array.isArray(d.tracks)`）？防止把 `{code: -460}`、HTML 错误页、登录过期 JSON 当歌单缓存下来污染 LS？
    - [ ] 接口失败时是否返回 `null` 或保留旧缓存，而不是把内存/LS 里的好缓存覆盖成 `[]`？（对应 `openPlaylist` 分支 A 在 **`:3385`** 检查 `if(!tracks || seq !== listSeq) return;` 不动现有渲染；分支 B miss 且 `tracks===null` 时在 **`:3398`** 显示「加载失败，稍后再试」而非「空歌单」）
   - [ ] 变更比对是不是全量关键字段/全量 `id` 顺序比对，而不是只比 `length` 和第一项？（`plTracksChanged` **3295–3300**，全等返回 `false` 在 `:3299`）
   - [ ] 并发 N 个入口请求同一资源时，发出的真实网络 GET 是不是 **1** 次？（`plInflight` 去重）
    - [ ] **【新增·必修 1】所有缓存写入是否带请求代次 `plCacheGen` 校验**（`fetchPlaylistTracksRaw` 函数 **`:3304`** 起、代次判断 `if(gen !== plCacheGen)` 在 **`:3307`**，代次失配时追拉在 `:3308`、写缓存前不通过则返回；`refreshPlaylists` 函数 **`:3218`** 起、代次判断在 **`:3225`**）？失效前发出的慢响应晚到绝不能写回 `mem` / `localStorage` / `plLastFetchAt`；是否需要追拉最新数据给原调用方（`chaseLeft` 有限次数，`fetchPlaylistTracks` 初值 2 在 `:3322`）且追拉不经过 `plInflight` 防自链死锁？
   - [ ] **【新增·必修 1】缓存失效是否清全了所有层级**：`plCacheGen++`（代次递增）、`playlistsData`/`playlistsAt`、`playlistsPromise`、`plLastFetchAt`（30s 冷却 Map）、`plInflight`（在飞 Map）、`prefetchLikedAt`、**`mem` 中全部 `pl:` 键**、LS 的 `mt-cache-playlists`/`mt-cache-liked-id`/`mt-cache-pl:*`？是否保留了不该清的 `mt-last-song` 和 `ly:` 歌词键？
   - [ ] **【新增·必修 1】`plInflight` 与 `playlistsPromise` 清理是否做了 Promise 引用比对**（`if(plInflight.get(id) === p) plInflight.delete(id)` 与 `if(playlistsPromise === p) playlistsPromise = null`），且存入 Map 的与 `return` 的是同一个带 `.finally` 的 Promise？否则旧链完成会误删新链槽位！
   - [ ] **【修正·触发点按实码】需要触发缓存失效的业务点（实测 3 处：**`index.html:1941`** 右滑加喜欢成功、**`:2549`** 添加到歌单成功、**`:3515`** 扫码登录成功）是否都调用了 `invalidatePlaylists()`？** 不要凭想象以为「退出登录按钮」会调（代码里目前没有退出登录按钮调它；新增退出登录功能时若要清缓存必须显式接上，并在文档同步注明第 4 个触发点）。
   - [ ] 异步 `.then` 回来更新 DOM 前有没有检查 `seq !== listSeq`（用户是否已经点进了别的歌单/退出了列表页）？
   - [ ] 后台 `mem.clear()`（**`:2784`** 行）回前台后，UI 是否还能从 LS 回退秒出，而不是黑屏骨架等网络？
   - [ ] 大缓存是否有容量上限（`PL_LS_MAX = 8`）？**`lsSet` 是否正确把写入成败以布尔值返回（648 行返回 `true`/`false`）且 `lsSetPlaylist` 靠检查返回值触发 `trimPlaylistLs(true)` 重试**（而不是写了永远进不去的 `try/catch` 外层重试）？二次仍失败是否静默保留内存缓存、绝不抛错打断业务流程？

### 6.6 本项目测试夹具复用速查（JVM 真实 Kotlin + 本地 Chromium）

本文第 4、5 章的全部测试脚本和编译产物都在本机临时目录（完整清单、字节数与 mtime 见附录 B），后续若要回归同类改动可直接复用。**复跑前务必按下面要点操作，避开本轮实测踩过的坑**：

1. **改原生 Kotlin 后必须用 `compile-all.ps1` 三趟编译并重启桥 JVM（严禁拿旧 `.class` 白测）**：
   - 一键脚本：`%TEMP%\mt-ktc\compile-all.ps1`（3,269 B，内部封装了**三段编译**）：
     - 预步骤：把 `J:\MTMUSIC\MT-MUSIC-Android\src-tauri\android-media\MtMediaService.kt` 和 `MainActivity.kt` 读出，正则替换 `^package __APP_PACKAGE__` 为 `package xyz.mtzoey.music` 后写入 `%TEMP%\mt-ktc\src\kotlin\mt\`（只写临时目录，不碰仓库源文件），清空并新建 `classes-java` 与 `classes-kt`。
     - **Pass 1（`javac`）**：编译 `gen\` 下除 `BridgeServer.java`、`ChromiumWvModel.java`、`EdgeToEdgeKt.java` 外的所有 `.java` 桩类到 `classes-java`（classpath 用 `json-20240303.jar` + `kotlin-stdlib-2.0.21.jar`）。把 `BridgeServer`/`ChromiumWvModel` 放到 Pass 1 之外是因为它们引用了 Kotlin 的 `MtMediaService`，存在 javac↔Kotlin 循环引用。
     - **Pass 2（`kotlinc`）**：通过 `java -Dfile.encoding=UTF-8 -cp "$libs\*" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 1.8 -classpath "<classes-java;jars>" -d classes-kt` 编译 `gen\androidx\activity\EdgeToEdge.kt` + 两个 Kotlin 主文件。
     - **Pass 3（`javac`）**：编译 `gen\sim\BridgeServer.java` 与 `gen\sim\ChromiumWvModel.java`（classpath 包含 `classes-java;classes-kt;jars`）。
   - **两个重要提醒**：
     - JDK 17 路径是 `%TEMP%\mt-ktc\jdk\jdk-17.0.21.1+2\bin`（**不是** `jdk\bin`！旧版手册示例里写的 `jdk\bin\java.exe` 路径不对，正确路径包含版本子目录 `jdk-17.0.21.1+2`）。
     - **`compile-all.ps1` 末尾会自动拉起 6 个 JVM 驻留进程**：第 30–31 行先自动查找并停止已有命令行含 `sim.BridgeServer` 的旧 `java.exe` 进程；第 34–37 行随后启动监听 `18921`–`18926` 的 6 个新 `sim.BridgeServer` 进程（参数 `sim.BridgeServer xyz.mtzoey.music <port>`，PID 写入 `bridge-<port>.pid`）；第 38–40 行等 2 秒后逐个请求 `GET /status` 探活并打印结果（**注意：若探活失败这里只打印 `FAIL` 文本，脚本不会 `exit 1`**，所以跑测试前仍应确认 6 个端口均已 `Listen`）。**每次测试跑完收尾时，务必按 `bridge-<port>.pid` 或精确命令行匹配把这 6 个测试 JVM 停掉**，否则它们会一直驻留在后台占用 `18921`–`18926`！本轮收尾已全部停干净（见 B.1.2）。
   - Kotlin 编译排错经验：Kotlin 类内部声明引用自身初始化结果的 `Runnable` 字段（如 `private val x = Runnable { ... x ... }`）会触发自引用类型推断编译失败，需显式写 `private val x: Runnable = Runnable { ... }`。编译 stderr/stdout 日志分别落在 `javac1.log`（Pass 1）、`ktc.log`（Pass 2）、`javac3.log`（Pass 3），本轮定稿这三份日志均为 `0 B`（零报错输出）。

2. **原生专项测试与端到端测试怎么跑**：
    - **原生状态机专项 N1–N12（不需要浏览器、不占 443 端口）**：只需在 `18926` 端口起一个 `sim.BridgeServer` JVM，然后运行 `& 'J:\NodeJS\node.exe' "$env:TEMP\mt-e2e\wb-r5-native.mjs"`（脚本固定连 `http://127.0.0.1:18926`，脚本内通过 `/cmd` `setFgsRestriction`、`coldStartNotificationAction`、`coldStartMediaSessionAction`、`forceWebViewNullNoStop` 等指令驱动，覆盖 N1–N9 与新增 N10/N11/N12）。结果固定写 `wb-r5-native-results.json`（复跑前建议备份以免覆盖证据；r4/r2 历史脚本 `wb-r4-native.mjs` / `wb-r2-native.mjs` 亦保留备查，对应旧脚本分别为 `wb-r2-native-results.json`）。
   - **桩的 `startForeground` 拒绝开关用法**：调用 `POST http://127.0.0.1:<port>/cmd`，body 为 `{"cmd":"setFgsRestriction","rejectStart":true,"rejectFgService":true}` 开启拒绝、`false` 关闭。`Context.startForegroundService`（`rejectStart`）与 `Service.startForeground`（`rejectForegroundStart`）是两个独立开关。**只要测 `enterForeground()` 内部逻辑，开关打开后已在前台的刷新不会被拒，未在前台的提升才抛模拟 `ForegroundServiceStartNotAllowedException`**。
   - **浏览器端到端 T1–T5 / M1–M6**：先在 `18921`–`18925`（M 系列加 `18926`）各起一个独立 `sim.BridgeServer` JVM 进程（每个场景独立 JVM 隔离单例状态），然后：
     - `canonical-4s-test.mjs <phaseTag>`：连 `18921`–`18925` 并行跑 T1–T5，写入 `results-<phaseTag>.json`（例如 r4 用 `final-r4` tag 生成 `results-final-r4.json`（旧 `final-r2` 生成 `results-final-r2.json`），不同 tag 不覆盖旧结果）；
      - `extra-4s.mjs`（旧通用脚本）：连 `18921`–`18926` 跑 M1–M6，**固定覆盖写盘 `results-extra.json`**（若复跑前一定先备份原文件）。**M1–M6 在 r5 本轮未重跑**，当前引用的是 r4 独立脚本 `extra-4s-r4.mjs` 产出的 `results-extra-final-r4.json`（不污染通用 `results-extra.json`）；前端失败专项当前定稿用 **`error-scenarios-r5-test.mjs`**（写独立文件 `error-scenarios-r5.json`，覆盖 E1/E2/E3a/E3b/E4/E5 及新增 E6/E7/E8/E9 共 **10 项**，固定连接 `18930–18939` 十个独立 JVM；历史 r4 版为 `error-scenarios-r4-test.mjs` 覆盖 6 项、端口 `18930–18935`）。
   - 测前端 `index.html` 时，确认 `run-e2e.mjs` 加载的是当前仓库 `public/index.html`（读仓库路径）还是快照副本，跑 pre/post 对比时确认基线快照文件没被覆盖（喜欢列表 pre 快照在 `%TEMP%\mt-liked-perf\index-pre-like-opt.html`）。

3. **喜欢列表正确性、基准测试与 E 系列并发/夹具纪律注意事项**：
   - **跑原生桥权限逻辑必设 Android UA**（`index.html:635` `IS_ANDROID` 检查，见 5.8 第 9 条）。
   - **`bench-local.mjs` / `bench-scenarios2.mjs` 会占用本地 HTTPS 端口**：注意 Windows 上系统自带的 `tailscaled.exe` 可能已在 `100.x.x.x:443` 或 `fd7a:...:443` 监听——**绝对不要杀 `tailscaled.exe`**；脚本若绑定特定回环地址或 SNI 正常共存即可，若报 `EADDRINUSE` 检查是不是上一轮测试的 Node HTTPS server 因 `setInterval` 未关闭而残留监听 `127.0.0.1:443`（只按精确 PID 结束自己启动的测试 Node 进程）。
   - **只测前端纯 JS 逻辑（如 T11/T13）时用 `page.route('https://tauri.localhost/**', route.fulfill)` 直接喂 HTML**，完全不起本地 443 服务器，零端口冲突（见 5.8 第 10 条，本轮 `test-t11-t13-standalone.mjs` 即采用此法）。
   - **改完任何代码必须重跑全部受影响测试**（消除建议 c）：检查所有引用结果 JSON 的 `LastWriteTime` 是否严格晚于所有被测源码文件的最大 `LastWriteTime`，不要引用旧中间轮次的 JSON 充当定稿数据。
   - **喜欢正确性当前定稿脚本用 `test-liked-correctness-r5.mjs`**（写 `liked-correctness-final-r5.json`，不覆盖 r4 存档）：同样必须**在无并行浏览器负载时独跑**（T1 首行 `<100ms` 硬阈值极易被 CPU 争抢顶超）；脚本占用本地 443 端口期间绝对不要杀系统 `tailscaled.exe` 等既有 443 监听（实测系统 443 有 **2 个**监听保持原样）。
   - **E 系列（`error-scenarios-r5-test.mjs`）严禁 10 场景全开并行（r5 实测血坑）**：必须保持脚本第 **666** 行 `const CONCURRENCY = 2;`（`worker()` 池并发上限 2，第 **670** 行）。r5 曾改成 10 个场景 `Promise.all` 同时开 10 个 Edge + 10 个 JVM，CPU 过载导致页面 `setTimeout` 从 0.5s 漂移到约 4.26s，3s 降级在采样点未生效造成大面积误报 FAIL；改回 `CONCURRENCY = 2` 后 10/10 全过（75.26s）。过载失败轮存档为 `error-scenarios-r5-attempt1-overload.json`（28,565 B），**不得当通过证据引用**。
   - **给 `run-e2e.mjs` 自定义新增用例时的夹具自检清单**：① 每个用例 `opts` 里若路由回调要累加 `mockStats.xxx`，必须在 `opts` 顶层提供 `mockStats` 默认对象（或回调内 `if (mockStats)` 判空），否则路由回调抛未捕获 TypeError 会崩 Node 主进程；② 在 `page.evaluate` 里给 `window.__testCustom.xxx` 挂值前先确保 `window.__testCustom` 对象已初始化；③ `run-e2e.mjs` 的 `browser.close()` 在 `runScenario` 尾部，一旦中途抛错跳过它，残留无头浏览器 WebSocket 会挂住 Node 事件循环——所以测试脚本末尾应显式调用 `process.exit(code)` 并在异常路径清理浏览器。

---

## 7. 未验证项、已知限制与后续可选优化

本章把「本轮做对了什么」和「本轮没有验证什么、还有什么已知边界」严格分开，供后续发版与迭代决策参考。

### 7.1 本轮明确未验证项（诚实声明：严格区分「模型/本地实测已验证」与「真机未验证」）

**已验证的部分（以下 r5 重跑项全部在当前最新五轮定稿 r5 代码 `public/index.html` 3,571 行 / 188,031 B / mtime `2026-12-24 06:51:11.282` 上完成验证，对应 r5 结果产物 mtime 均严格晚于 `06:51:11.282`；Playwright/Edge 仿真与 JVM 桩非真机，边界见下方 `[U]` 清单。未在 r5 重跑的项目已单独标明其 r4 基线归属）**：
- **原生 JVM 状态机测试 N1–N12（12/12 PASS，`wb-r5-native-results.json` 8,612 B / mtime `2026-12-24 07:03:02.865`）**：在 r5 工作区重跑 `wb-r5-native.mjs`（21,354 B / `2026-12-24 06:53:44.322`）全部 12 项通过——N1–N9（可控模拟 Android 12+ 非前台提升拒绝、15s 重试与全败收停、15min 焦点保持、无 WebView 僵尸防线、首次播放才请求权限、滑任务与旋转区分）全部回归通过；N10（切歌间隙重试成功 `playSentAfterBaseline:0`、非切歌对照组 `2`）、N11（同实例复用重激活 `MediaSession`，`msActive:false→true`、`sameInstance:true`）、N12（外部焦点保持中被失败显式暂停打断后 3.5s 降级 `fg/wl/notifOngoing` 全 false）全部通过。Kotlin 源文件本轮未改（`MtMediaService.kt` mtime `04:56:12.888`），直接运行 r3 三趟编译（0 error）且与源码一致的 `.class` 产物。
- **前端播放失败/出错与真实坏源专项 E 系列（10/10 PASS，`error-scenarios-r5.json` 39,221 B / mtime `2026-12-24 07:00:32.701`，全部 `pageErrors: []`，脚本内置 `CONCURRENCY = 2`）**：
  - **E1** 无 URL 终态一次点击恢复（`clickCountFromDom = 1`）；**E2** `playSong` 内与 `nativePlayAudio` 内两处 `play().catch` reject 后 `paused=true, explicitPause:true`、3s 后 `fg/wl/notifOngoing` 全 false（E2a 一次点击亦成功恢复）；**E4** 切歌间隙 `nativeTrackTransition=true` 下桥 `play` 守卫（`audioPlayEventTimesMs` 恰为 `[1228, 2836]` 两个自然播放点，间隙桥触发无提前重播）。
  - **E3a 真实 HTTP 404 根因探针（零 `error` 替身）**：Chromium 真实产生 `MediaError.code=4` 且 window capture `pausedBeforeAppHandler=false`（`paused` 不翻转得到零替身真实坏源实证）；`pause(); play()` 直接探针立即 reject `NotSupportedError` 且不重新加载（实证 r3「只 `pause` 不清源」对残留坏源无效）。
  - **E3b 真实 HTTP 404 完整单击重试（无手动清错；断言已按 r5 提前清缓存更新并收紧）**：因建议 2 在 `audio.onerror`（`:1982`）失败当下已提前删掉坏 URL 缓存，点击前实测 `cacheUrlBeforeClick = null`、元素 `errCode=4` 且原生已降级；一次 `#playBtn` DOM 点击（**`clickCountFromDom = 1`**，硬断言 `===1`）进入 `:1312–1319` 清源分支（`:1315` 删缓存为幂等双保险），经 `playSong` 卸载坏 `src` 并发出**恰好 1 次新 `/api/song/url` 请求（`id=777`，断言收紧为 `=== 1`）**与好源 `/track777.wav` 起播，`errCode` 自然清零、恢复 `fg=true, wl=true`。旧版「点击前缓存存有坏源 URL」的断言描述已按此同步订正（详见 §4.13.3）。
  - **E5 原生桥 `play` 与 `toggle` 在真实 404 终态下的恢复（断言已加固）**：两轮真实 HTTP 404 终态降级后分别只发一次桥指令，均一次恢复；桥 `play` 后 `777` 与桥 `toggle` 后 `778` 的 `/api/song/url` 新请求次数断言均为 **`=== 1`**（实测各 **1** 次），且两段恢复后均新增断言 **`readyState === 4` 与 `notifOngoing === true`**（连同 `paused:false, errCode:null, fg:true, wl:true`）全部通过。
  - **新增 E6 / E7（五审建议 1：错误态切歌动画期间桥 `play` / `toggle` 守卫）**：A 真实 404 终态后点下一首进入真实 `SWITCH.go` 1140ms 动画，动画中触发桥 `play`（E6）或 `toggle`（E7）——动画不被吞（`:1313` 守卫生效）、旧歌零重播零重取 URL（坏源请求、旧曲 URL 请求、意外 `play` 事件计数全 **0**），动画自然结束后目标曲 B（id `781` / `783`）正常起播（`srcPath:/track781.wav` / `/track783.wav`、`paused:false, readyState:4, errCode:null, fg:true, wl:true`）。
  - **新增 E8 / E9（五审建议 2：失败当下坏缓存精确清理）**：E8 验证 `onerror` 自动下一首前只删失败曲 785 缓存（`has785CacheAfterOnError:false`）、不误删新曲 786（`has786CacheAtSameTime:true`）；E9 验证 `play().catch` 用闭包 `key` 删 `790|standard`（`hasStandardAfterCatch:false`）、不受临时切换音质档影响且无关 `999|standard` 保留（`has999OtherCacheAfterCatch:true`），3s 后原生降级完成。
  - **历史定性校准**：上一轮 r3 的 `E3`（`error-scenarios-r3.json`）经四审建议 1 校准定性为**「状态组合仿真」**（getter 注入 `error` + 手动 `dispatchEvent` + 重试前手动清 `mock error` 为 `null`），只证明该仿真组合下收停与降级逻辑成立、不能作为真实坏源根因或恢复证据，其结论已按此校准存档于 §4.11。
- **桌面 Edge + Chromium 焦点代理模型闭环 T1–T5（r5 重跑 5/5 PASS）与 M1–M6（r5 未重跑，沿用 r4 基线）**：`results-final-r5.json`（107,539 B / `2026-12-24 07:04:02.444`）由 `node canonical-4s-test.mjs final-r5` 跑出 **5/5 PASS**，五个场景终态 `paused` 全 `false`、`playBtnPlaying` 全 `true`、`serviceForeground` 全 `true`、`pageErrors` 全 `[]`（T3 `ct=7.625s`）。**M1–M6 本轮未重跑**：仍引用 r4 基线结果 `results-extra-final-r4.json`（195,411 B / `2026-12-24 05:44:34.238`）6/6 PASS（r5 未改焦点与 Kotlin 逻辑，详见 §4.9 顶部提示与 §4.13.5）。
- **喜欢列表正确性 T1–T13（r5 独跑重跑 13/13 PASS）与性能基准九场景（r5 未重跑，沿用 r4 基线）**：`liked-correctness-final-r5.json`（3,976 B / `2026-12-24 07:04:33.693`）由 `test-liked-correctness-r5.mjs` 在无并行负载下独跑一次跑出 **13/13 PASS**（`exit=0`，耗时 24.47s，T1 `firstRowMs:77`、T7 `checkMs:222`、T8 `fastMs:42/afterMs:58`、T9 `uiMs:985`，逐项表见 §5.7.2；历史 r4 首轮高负载 12/13 教训见 §5.7.1 存档）。九场景性能基准本轮未重跑，仍引用 r4 基线 4 个 `*-r4.json`（E/F/G 首行中位数 `4/3/4ms`、B `4031→2217ms`、H `4063→2044ms` 等，详见 §5.6 顶部 r5 基线声明）。
- **语法、编译与补丁铁证**：① 前端 **2** 个内联 `<script>` 块 `vm.Script` 检查 **`0` 语法错误**（独立 r5 结果文件 `syntax-check-r5.json`，**160 B / `2026-12-24 07:05:46.689`**，`checked:2, syntaxErrorCount:0`，且记录 `indexHtmlMtimeMs = 1798066271282.1501` 与 r5 定稿代码严格对应）；② **Kotlin 三趟编译零错误证据来自 r3**（`javac1.log`/`ktc.log`/`javac3.log` 均 0 B，mtime `04:57:02`–`04:57:10`）——**本轮 `MtMediaService.kt` 字节与 mtime 未变（仍 `39,070 B` / `04:56:12.888`），故未重跑 Kotlin 编译**；③ `patch-android.mjs` 本轮亦未改（仍 209 行 / 9,139 B / `03:55:39.275`），其注入幂等性沿用前轮 3 次实跑幂等（diff=0）证据。

**以下各项尚未在真机验证，仍属 `[U]` 边界（不得因上述模拟测试 PASS 就宣称真机已闭环）**：

1. **未在真机（小米 12S / HyperOS 及其他 Android 12+/15+ 设备）装机做系统级 `adb logcat` 与真实来电验证 `[U]`**：
   - Bug #1 与必修 2 的验证基于 JVM Kotlin + 焦点栈/Chromium 模型 + Edge `<audio>`。模型与真实系统的已知差异见 4.8.2（含 `LOSS` 分支模型多置 `INACTIVE`、未模拟 OEM 具体省电/焦点策略代理等）。
   - **尤其针对必修 2**：JVM 桩模拟的「`startForeground` 拒绝」是布尔开关控制的恒定拒绝/放行。**真机上 Android 12+ / Android 15+ 与 HyperOS/MIUI 何时抛 `ForegroundServiceStartNotAllowedException`、哪些后台状态算官方豁免、15s 重试窗口内系统拒绝持续多久、厂商 ROM 是否在未抛异常的情况下静默限制后台服务，均未在真机实测**。
   - **装包后真机 `logcat` 验证清单（供陛下/Muse 复审发版后装机核对）**：
     - ① 连续完整播放多首冷启动歌曲，确认越过 `0:04` 无暂停；`adb logcat` 过滤 `MediaFocusControl` 确认只有 WebView 焦点请求、无 `MT` 客户端。
     - ② 播放中接真实电话或语音通话：**分别测通话 <3 秒、3–30 秒、>30 秒（如 40 秒）挂断**——15 分钟内非显式外部焦点暂停应全程前台保持、挂断后焦点归还自动续播且 `startForeground` 无拒绝日志；再测一次**手动暂停后立即锁屏、在锁屏下等 >3 秒再用蓝牙耳机媒体键恢复**（观察：若通知按钮点击或耳机键被拒，`enterForeground` 走重试，恢复后服务保持前台且通知 `ongoing`）。
     - ③ 测「外部焦点保持 >15 分钟超时降级」后的恢复（或用虚拟时钟以外的真实等待验证）以及锁屏非豁免后台恢复：若出现 15s 内连续 `startForeground` 被拒，**预期看到 `fgRetryRunnable` 重试后主动发 `pause` 收停 `<audio>` 转暂停**，而不是歌在无前台保护下裸播被系统强杀。抓 `adb logcat | grep -iE "MtMediaService|ForegroundServiceStartNotAllowed|mediaProjection|MediaFocusControl|ActivityManager"`（具体 tag 以实机 logcat 为准）。
2. **通知权限（`POST_NOTIFICATIONS`）首次播放弹窗的真机时机与拒绝后表现未在真机验证 `[U]`**：
   - N1 与 T13 已验证「冷启动 0 次请求、首次 `nativePlayAudio` 调用请求 1 次、后续幂等」的代码逻辑；但 Android 13+ / HyperOS 上弹窗从 JS 桥 `runOnUiThread` 弹出的视觉时机、用户在首次播放时点击「拒绝」后再次播放是否静默、拒绝后下拉通知抽屉/锁屏界面能否看到 `mediaPlayback` 卡片（原生 `mediaSession` 锁屏媒体控制卡片是否显示由系统决定），均需真机点验。
3. **滑掉最近任务的真机 AMS/Binder 销毁时序未在真机验证 `[U]`**：
   - N9 已验证调用 `detachWebView(false)` 立即彻底停服、`detachWebView(true)` 旋转保留；但真机上用户从多任务界面滑掉卡片时，系统回调 `onTaskRemoved` 与销毁 Activity `onDestroy` 的先后顺序、不同 ROM（HyperOS 等）滑任务是否直接杀整个进程而不走 `onDestroy`，存在 ROM 差异。本架构的自洽预期是：**只要 WebView 被销毁，最终都必须停服不残留空壳；若厂商直接杀进程，则随进程消亡自然清理**。需真机滑任务后执行 `adb shell dumpsys activity services` 确认无残留 `.MtMediaService` 前台项。
4. **Bug #2 未测真机线上真实网络耗时与存储配额真机闪存压力 `[U]`**：
   - 第 5 章性能数据来自本地回环 mock 固定延迟（200ms 预检 / 1800ms 曲目接口）。真实线上 `https://mtzoey.xyz` 的预检 RTT、Vercel 冷启动、网易云上游波动会使绝对毫秒变大（相对改善机制不变）。
   - **配额重试逻辑本身已在 T12 模拟 `localStorage.setItem` 抛错下验证**（`singleReturned:false` → `trimPlaylistLs(true)` → 第 2 次 `setItem` 重试 `plAttempts:2` 成功、持续满不抛异常 `persistentOk:true`）；但**真机 Android WebView localStorage 实际字节配额上限、8 个歌单 × 500 首 JSON 的真实 MB 占用与手机闪存同步 `setItem` 造成的卡顿毫秒数**未在真机压测。极端大歌单下的配额余量仍属真机待验项。
5. **同 URL 第二个 GET 推迟的 Chromium 网络栈 C++ 具体类/函数未定位 `[U]`**：与首版一致——5.3.2 已用时间戳实证现象，未抓 `net-export` 或读 `net/cors` 源码确认排队类名；客户端已用 `plInflight` 去重从机制上消除触发条件。
6. **WebView 版本碎片化差异 `[U]`**：Chromium `main` 下三个焦点特性默认开启且未见 WebView 覆写，但用户设备 WebView 版本不一，旧版 WebView 默认特性未逐一核对（因原生已不再申请焦点，单焦点客户端架构对起播即请求焦点的旧版 WebView 同样不会互踢）。
7. **其他非本轮范围项与本轮新增 `[U]` 验证点归属**：Bug #1/#2、首轮 3 必修 5 建议以及第三轮「1 必修 + 3 建议」均已在本地回归覆盖；横屏歌词溢出几何与后台 `/api/lyric` 不请求属前序轮次已完成项，本轮未重跑横屏截图；iOS `build-ios.yml` 的 AVAudioSession 补丁不在本轮范围，未触碰。
   - **本轮新增代码对应的真机 `[U]` 重点项（详细清单亦见 §4.11.5 末）**：
     - **真机真实媒体失败下的 3s 降级**：无版权/无 URL 终态、签名 URL 过期（HTTP 403）、真实解码失败与中途弱网断流（真实 `MediaError`）时 `<audio>` 的 `paused`/`error` 状态、3s 后是否确实退出前台（`stopForeground(DETACH)`）、释放 WakeLock 且常驻通知变为可滑走；
      - **真机真实 `audio.error` 残留坏源下的一次点击/单次媒体键重试（第四轮必修重点）**：本地无头 Edge 已在真实 HTTP 404 响应（Chromium 原生产生 `errCode=4` 与 `paused=false`）下验证通过一次屏幕点击恢复（E3b，`clickCountFromDom=1`）和一次原生桥 `play`/`toggle` 恢复（E5）；但**真机上公网 CDN 返回 HTTP 403 / 签名过期、真实音频文件损坏导致解码失败、弱网中途断流（真实 `MediaError`）后，单击一次屏幕播放键、锁屏/耳机媒体键或通知栏播放按钮能否一次重取签名 URL 并成功起播回前台，尚未在真机验证 `[U]`**；
     - **降级后恢复被拒 15s 窗口的真实系统行为**：真机 `startForeground` 拒绝时长、窗口内 `fg=false, wl=true` 表现、15s 全败后主动 `pause` 收停是否按预期触发；
     - **`stopEverything()` 后真机 AMS 同实例复用时 `MediaSession` 恢复控制**：复用后锁屏卡片与耳机按键是否确实恢复响应（N11 在桩模拟延迟销毁窗口内验证）。
      - **第五轮（r5）新增改动的真机 `[U]` 重点项（详见 §4.13.6）**：① 真机 A 曲发生真实 403/过期签名/解码失败终态后切下一首，在 1140ms 切歌动画窗口内按蓝牙耳机键、锁屏控制或点通知栏 `play`/`toggle`，是否确实不中止切歌动画、不重播旧歌且落位后正常播放 B（本地 E6/E7 通过 `__mtNativeMedia` JS 桥直接派发验证）；② 真机弱网/抖动下 `onerror` 自动下一首与 `play().catch` 失败当下是否确实即时清掉坏 URL 缓存、后续重试必拉新签名 URL（本地 E8/E9 为桌面受控路由模拟）。
8. **git 暂存区、提交推送与版本号权限边界（按陛下最新授权口径）**：本轮未执行任何 `git add` / `commit` / `push` / `checkout` / `restore`，未动 git 暂存区，也未修改五处版本号（全部保持 `0.2.7`）。当前分工为豆包实现修复、WorkBuddy 审查验收、Muse 夜间协调与拍板修复决策；**Muse 与豆包均无权自行推 GitHub、升版本号（`0.2.8`）或发版——推送、升版与正式发版一律须陛下拍板/授权后执行**。

### 7.2 当前架构已知的固有限制（属于设计取舍，非代码缺陷）

1. **歌单曲目上限 500 首**：`/api/playlist` 服务端请求 eapi `v6/playlist/detail` 传 `n: 500`，超过 500 首的歌单（包括重度用户的「我喜欢的音乐」）在 App 里只能拿到前 500 首。这直接影响 `openPlaylist` 显示数量与喜欢列表 `trackCount` 提示，属于上游接口调用参数限制。
2. **LS 淘汰策略是「最久未成功拉取」而非严格点击 LRU**：`trimPlaylistLs`（`index.html:3269–3284`）按 `lsSet` 写入时间 `t` 排序，用户单纯打开某歌单命中缓存并不会刷新 `t`；只有成功发起网络拉取并写入才刷新 `t`。8 个歌单上限（`PL_LS_MAX = 8`）对绝大多数使用场景充裕；若配额满进入 aggressive 重试（`trimPlaylistLs(true)`）会清空全部曲目 LS 缓存腾出空间（下次各歌单需重新拉一次或靠重新预热）。
3. **30 秒 SWR 防重窗口只限制「非失效触发的重复进入」，本端加喜欢/登录后立即重开不受限**：若刚预热/拉取过喜欢列表（`plLastFetchAt` 距今 < 30s）立刻退出重进 `openPlaylist`，会直接返回不发 SWR。这分为两种情况：
   - **本端触发的加喜欢 / 添加到歌单 / 扫码登录成功（3 个 `invalidatePlaylists()` 触发点：`:1941`、`:2549`、`:3515`）**：`invalidatePlaylists`（`3343–3365`）会立即执行 `plLastFetchAt.clear()` 并清 `mem` 的 `pl:` 缓存（T9 实测），因此**本端操作后 30 秒内重开喜欢列表一定会立即发新请求拉最新数据，不存在 30s 延迟**；
   - **跨设备外部改动**：若这 30 秒内用户在**别的设备**（如手机网易云官方 App 或电脑网页）改了喜欢列表，本端 `plLastFetchAt` 不会自动失效，30 秒内重进不会拉新；30 秒后再次进入会自动 SWR 并按 `plTracksChanged` 更新。这是用「跨设备改动最多 30 秒弱一致延迟」换取「秒进不闪烁、不浪费流量」的明确取舍。
4. **手动暂停、外部焦点暂停、播放失败收停与切歌间隙的完整时间轴（当前 r5 定稿）**：
   - **用户显式手动暂停**（播放键暂停分支 `1842`、`__mtNativeMedia` `'pause'`/`'toggle'` 暂停分支 `1346`/`1349`）：`nativeExplicitPause=true` → `audio.onpause` 回流 `playing:false, explicitPause:true` → 原生 `applyState`（`483–486`）`scheduleDowngrade()` **3 秒后**（`PAUSE_DOWNGRADE_MS`）`performDowngrade()`（`591` 行起）撤前台身份（`STOP_FOREGROUND_DETACH` 在 `600`/`602` 行，保留非 ongoing 通知）、释放 WakeLock（公共释放 `:482`），**不停止 `<audio>` 的恢复资格也不 deactivate MediaSession**；3s 内用户恢复播放会取消降级保持前台，超 3s 后用户点恢复则按下方第 5 条处理。
- **播放失败 / `audio.error` 终态与残留坏源重试（r3 收停 + r4 清源 + r5 切歌守卫与提前清缓存闭环）**：无 URL 终态（`:1477`）、`play().catch` 失败（`:1334` 的 `.catch` 与同步 `catch(e)` 共 2 处 / `playSong` 内 `:1483`）、`audio.onerror` 终态（`:1985`）以及无 `src` 无 `current` 分支（`:1323`、`:1841`）和 `audio.error` 且无 `current` 兜底（`:1317`）统一调用 `settleNativePlaybackFailure()`（`:1301–1306`，**全文件 7 个调用行、8 处调用表达式**）——先设 `nativeTrackTransition = false`（`:1302`）与 `nativeExplicitPause = true`（`:1303`）再 `audio.pause()`（`:1304`）并 `syncNativeMedia(true)`（`:1305`），且 `playing` 已含 `!audio.error`（`:1291`），确保上报 `playing:false, explicitPause:true` → **走显式暂停 3s 降级释放 FGS/WakeLock/ongoing 通知**（不走外部焦点 15min 保持，也不再卡在 `playing`）。**失败当下的坏 URL 缓存清理（r5 新增，两处落点）**：`audio.onerror` 在 `:1980` 空源检查后、`:1983` `failStreak++` 与 `:1984` `step(1, { animate:false })` 改写 `current` **之前**于 `:1982` 用 `current.id` 和当时 `currentQuality()` 删失败曲缓存（同时覆盖自动下一首与终态收停）；`playSong` 的 `audio.play().catch` 于 `:1483` 在 `settle` 前用闭包常量 **`key`**（`:1462` 生成，与 `:1463–1470` 缓存读写同键）删本次失败条目（不受 `current` 切换或音质档后续变化干扰）——因此坏 URL 在失败时已提前移出 4 分钟 TTL 缓存，点击重试处的删缓存是**幂等双保险**。降级后的重试分三类：① 元素无 `src`（如 E1 无 URL 终态）：点播放键 `:1841` 直接调 `playSong(current)` 重新取址；② **元素残留坏 `src` 与 `MediaError` 且不在切歌动画中（真实 403/过期签名/解码失败）**：用户点一次播放键（`:1842` 条件含 `audio.error`）、原生桥 `play`（`:1344`）或 `toggle`（`:1348`）进入 `nativePlayAudio()`，其 `audio.error` 分支 `:1312–1319` 检测后**先删当前曲当前音质的 `songUrlCache`（`:1315` 幂等兜底）再调 `playSong(current)`（`:1316`）**（无 `current` 则 `:1317` 走 `settle` 兜底），由 `playSong` 的卸载清源与 `:1455–1456` `load()` 使浏览器清零 `error` 并于 `:1468` 发起新 `/api/song/url` 请求恢复播放（r5 E3b/E5 以真实 HTTP 404 在桌面 Edge 验证一次点击/单次指令恢复且请求次数严格 `=== 1`；真机公网 CDN 403/解码损坏场景仍为 `[U]`）；③ **若当前正处于切歌动画中（`SWITCH.running()` 为真）**：`nativePlayAudio` 的 `audio.error` 分支首行 **`:1313`** 守卫直接 `return`（与 `#playBtn` `:1838` 对齐），**不中止切歌、不重试旧歌 A**，动画正常落位执行 `playSong(B)`（r5 E6/E7 实证 B 正常起播、A 零重播；正常无 `audio.error` 时函数开头的桥指令行为不变）。自动连跳下一首的中间态（`:1476`、`:1984`）同样保持切歌前台保护。
   - **外部音频焦点暂停（来电/闹钟/语音助手等，非显式且无 `audio.error`）**：`Suspend(kSystem)` 不经 JS `pause()`，`nativeExplicitPause` 保持 `false` → 原生 `applyState`（`487–493`）**释放 WakeLock 但保持前台最多 15 分钟**（`FOCUS_PAUSE_HOLD_MAX_MS`），通知保持 `ongoing=true`、MediaSession 保持 active → 15 分钟内焦点归还时 WebView `OnResume` 自动续播，服务本就在前台无需重新 `startForeground`；若外部焦点暂停**超过 15 分钟**仍未恢复，由 `focusHoldTimeoutRunnable`（192–197）把 `explicitPause` 置 true 并执行降级（按显式暂停处理，避免外部 App 永久占焦后本服务无限期挂前台空耗通知栏位置）。
   - **切歌慢网/换歌间隙**：`playSong`（1450）/`onended`（1976）/`SWITCH.go` 衔接段通过 `transitioning` 或 `explicitPause=false` 使服务维持前台；`transitioning` 分支最多保持 25 秒（`TRACK_TRANSITION_MAX_MS`，`transitionTimeoutRunnable` 237–247 超时置 `explicitPause=true` 并降级）。间隙内收到 `'play'` 命令或重试成功均**不清切歌标志、不发重复 play**（前端 `:1344` 与原生 `:218` 双层守卫）。
5. **后台恢复被拒的 15s 重试与「全败主动收停」取舍（替代旧版「超 25s 后一定能自动拉回前台」与「绝不裸播/永远一致」绝对化措辞）**：降级后（或切歌超时降级后）若触发恢复，`enterForeground()` 若被系统以 Android 12+ 后台限制拒绝，会走 t=3/6/9/12/15s 共 5 次重试（加首次共 6 次尝试），重试成功时**非切歌态**幂等补发 `play`（`fgRetryRunnable` 内 **`:218`** `if (!inTrackTransition) sendToJs("play", 0.0)`，切歌间隙不发）。
   - **15s 窗口期内的真实状态（不粉饰）**：在 `t=0..15s` 重试窗口内，`userPlay` 与各恢复分支在 `enterForeground()` 失败后仍会执行 `acquireWakeLock()` 并向 `<audio>` 下发 `play`（`:523`、`:527`），因此**窗口内可能出现 `<audio>` 尝试起播/播放、WakeLock 已持有（`wl=true`），但前台服务尚未恢复（`fg=false, internalFg=false`）的受限中间态**（N4 实测窗口内正是 `wl=true, fg=false`）。这段时间由 **WakeLock 保障 CPU 不休眠**，但不处于 `mediaPlayback` 前台服务保护下，存在被系统 LMK 优先回收的风险；同理，3s 防抖窗口内保留前台也属设计内窗口，而非「0ms 永远一致」。
   - **窗口耗尽后的保证（15s 全败收停）**：若 15s 内始终处于非豁免后台拒绝态（例如手机熄屏放口袋、无任何用户交互、焦点或普通媒体键触发恢复且厂商不放行），第 15 秒最后一次重试失败后 `fgRetryRunnable` 收停分支（**`224–234` 行**，其中置 `playing=false, explicitPause=true` 在 **`:228`**、`releaseWakeLock()` 在 **`:229`**、`sendToJs("pause")` 在 **`:230`**、`scheduleDowngrade()` 在 **`:233`**）**会主动发 `pause` 收停 `<audio>` 转为明确暂停态并撤前台释放锁**，确保**重试窗口耗尽后不再留下长期无前台服务保护持续播放的进程**，把后台持续裸奔被 LMK 强杀导致音频撕裂的风险收敛在有限的 15s 窗口内。代价是用户后台连续听歌会在此时中断，需要**点一下通知栏播放按钮（属官方豁免）或切回 App 点播放**才能继续听。
6. **通知权限被拒时的可用性边界（建议 e 配套取舍）**：首次播放才请求 `POST_NOTIFICATIONS` 避免了冷启动打扰用户，也避免了用户在还没听歌时随手拒绝权限；代价是如果用户在首次播放弹窗点了「拒绝」（或在系统设置里关掉了通知权限），服务依然合法作为前台服务运行并正常播放音乐、锁屏媒体控制可能仍可用，但 **Android 13+ 下拉通知栏抽屉里可能不显示本 App 媒体卡片**——此时用户若想用通知按钮恢复播放，需从系统设置重新开启通知权限。代码内 `ensureNativeNotificationPermission()` 有 `nativeNotifPermRequested` 单次去重，不会每次播放反复弹系统窗打扰用户。
7. **滑掉最近任务即停服的设计自洽取舍（建议 d 采纳语义统一）**：因为播放发声体是 WebView 内的 `<audio>` 而非原生 `MediaPlayer`/`ExoPlayer`，滑掉任务导致 Activity/WebView 销毁时，`<audio>` 已物理销毁、不可能继续发声。因此代码保留了「`onDestroy` 非配置变化 `detachWebView(false)` → `stopEverything()`」行为，并明确 `onTaskRemoved` 的保留分支只覆盖 WebView 尚未销毁的短暂窗口。这意味着**用户滑掉最近任务后不能指望音乐像原生播放器那样继续后台播放**（想后台听歌应保持 App 在后台任务列表中或用 Home 键切后台）——这是 WebView 内 `<audio>` 技术路线决定的物理边界，而非通过强留服务能绕过的限制。

### 7.3 后续可选优化建议（仅供陛下 / Muse 决策参考——本轮一律未做）

以下方向均**未在 0.2.7 实施**，如要推进须另行立项并遵守四仓隔离、不擅自升版与推送规则：

1. **给网页仓 CORS 响应加 `Access-Control-Max-Age`（预期可让每次实时请求再省 ~200ms 预检往返）**
   - 改动位置在**网页仓 `J:\MT-MUSIC`**（如 `vercel.json` 的 `headers` 或 `api/*.js` 的响应头），**不是 Android 仓**。
   - 预期收益：命中预检缓存后，`/api/playlist`、`/api/playlists`、`/api/lyric` 等实时请求的预检段（基准 moderate 档为 `209ms`，severeCold 档 `314ms`）在有效期内直接归零，A、C、H 这类「本地无曲目缓存必须现拉」的场景可进一步逼近纯接口耗时。
   - 注意事项：① `Access-Control-Max-Age` 同时作用于预检缓存，浏览器对带 `credentials` 请求和非凭据请求的预检缓存键处理不同，且 Chromium 对 `max-age` 上限有封顶（通常封顶为 7200 秒，超出的会被截断），需真机 WebView 实测验证；② 修改后网页版与所有端（Android/iOS）都会受影响，需在 `J:\MT-MUSIC` 仓库按手册改、验证、跑 sync-check，并注意 Vercel Hobby 12 个 Serverless Function 上限（改 `vercel.json` 不加 Function）。
2. **突破喜欢列表 500 首上限（分页或分批拉全量）**
   - 服务端 `/api/playlist`（需**同时改 `api/playlist.js` 与 `server/index.js` 双实现**，遵守项目手册铁律）支持可选 `limit`/`offset` 或自动多轮拉取参数；也可调研网易云 eapi 详情接口分页参数或「详情取 `trackIds` + 分批 `/song/detail`」的可行性（后者会显著增加上游调用次数与耗时，需要实测评估，不要想当然）。
   - 前端缓存结构需兼容「部分加载/完整加载」标记，避免把前 500 首当成完整歌单比对导致误判。
3. **服务端上游 eapi `fetch` 增加超时熔断（`AbortSignal.timeout`）**
   - `lib/netease.js` 的 `eapiRequest` 当前 `fetch` 未设超时（1.3 节），上游偶发 hang 住时会一直拖到 Vercel Serverless Function 触发平台最大执行时长限制才返回错误。加 `AbortSignal.timeout(...)`（注意 Node/Vercel 运行时兼容性验证）能更快失败并让前端 SWR/重试更早接管。
4. **`/api/playlists` 串行依赖链优化（需先解决 userId 依赖）**
   - 服务端 `/api/playlists` 先 `accountInfo`（`/api/nuser/account/get` 拿 `userId`）再 `userPlaylists`（`/api/user/playlist` 带 `uid`），两者存在数据依赖，**不能简单改成 `Promise.all` 并行**。
   - 可行思路（待验证上游接口）：若前端已有缓存的 `userId`（可将 `userId` 一并记入缓存），服务端支持显式传 `uid` 跳过 `accountInfo`；或调研网易云上游是否有单次请求同时返回当前账号 uid 与歌单列表的接口。属于服务端改动，需在网页仓推进。
5. **把临时目录测试夹具固化为仓库内可维护的开发测试工具（可选）**
   - 当前测试 harness 与结果都在 `%TEMP%`（见附录 B），系统磁盘清理可能随时把它们清掉。若团队希望长期回归 Bug #1 / #2，可将 JVM 焦点模型与基准脚本整理进 `J:\MTMUSIC\MT-MUSIC-Android\scripts\`（或单独测试目录）并写清运行说明，注意：① 绝不能被 `patch-android.mjs` 或 Android 构建打包流程误打进 APK；② 不要带进其他三个仓库目录；③ 放进 git 前需陛下/Muse 批准并跑 sync-check。

---

## 附录 A. 参考源码与官方文档 URL

### A.1 Android 官方文档（本轮复核 HTTP 200）

1. **Android 音频焦点官方指南**（涵盖焦点请求类型、`DELAYED` 与 `acceptsDelayedFocusGain`、Android 12/13/15 行为变更说明等）：  
   https://developer.android.com/media/optimize/audio-focus?hl=zh-cn （经系统代理实测 **HTTP 200**；本文引用其关于 `DELAYED`、跨 App 焦点丢失回调与延迟焦点语义的概念框架，具体源码行号均以 AOSP 源文件为准）
2. **Android 12+ 后台启动前台服务（FGS）限制专页【本轮必修 2 核心依据，新增】**：  
   https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start?hl=en  
   - **本轮核实情况**：2026-12-24 通过 PowerShell 走本机系统代理（`http://127.0.0.1:7690`，不加 `-NoProxy`）实测 **HTTP 200**；页面标注更新日期 **`2026-12-22`**（核实记录见本手册第 0 章与 §4.10.2）。
   - **本文引用的核心规则（针对 Android 12 / API 31 及以上）**：
     - App 在后台运行时不能启动新的前台服务，违反时系统抛出 `ForegroundServiceStartNotAllowedException`。
     - **官方列明的豁免情形包括**：用户与 App 相关的 UI 元素交互（**通知 `PendingIntent`、widget、`Activity`、气泡**——故点通知栏「播放」按钮恢复属豁免）、App 从可见状态转换、特定广播、FCM 高优先级消息、精确闹钟（exact alarm）、特定系统角色/设备 Companion Device Manager、用户关闭本 App 电池优化、悬浮窗权限等。
     - **不在官方豁免列表内（本文据此明确修正设计假设）**：**音频焦点归还（audio focus gain）**与**普通 MediaSession 媒体按键回调**（非用户直接点击通知按钮）未列入该豁免清单——因此外部焦点暂停的解法必须是「尽量保持前台不降级，使焦点归还时无需后台重新 `startForeground`」，对已降级后的非豁免恢复必须有重试/收停兜底，不能假定焦点归还必然能后台进前台。
3. **Android 前台服务总览页**：https://developer.android.com/develop/background-work/services/foreground-services?hl=en （介绍 `mediaPlayback` 类型、前台服务生命周期、Android 14+ `foregroundServiceType` 与 Android 15+ 媒体服务要求；**注意**：总览页并不展开完整的后台启动豁免列表，引用豁免规则请一律引上面的 `restrictions-bg-start` 专页 URL）。

### A.2 AOSP 源码（`android.googlesource.com`，分支 `refs/heads/master`）

以下 URL 均带 `?format=TEXT`（返回 base64 编码源码，可用 `[Convert]::FromBase64String` 解码），本轮全部经 PowerShell 实测 **HTTP 200**：

1. **`AudioManager.java`**（`clientId` 生成 `L4394`、`EXT_FOCUS_POLICY_TIMEOUT_MS = 250` 在 `L4464`、请求焦点 `L4948`、外部策略等待 `handleExternalAudioPolicyWaitIfNeeded` 调用 `L4754/L4967` 与定义 `L4982`）：  
   https://android.googlesource.com/platform/frameworks/base/+/refs/heads/master/media/java/android/media/AudioManager.java?format=TEXT
2. **`MediaFocusControl.java`**（`canReassignAudioFocus` `L595`、`isLockedFocusOwner` `L604`、`pushBelowLockedFocusOwnersAndPropagate` `L621` 与 `DELAYED` 返回 `L665`、`removeFocusStackEntry` `L469` / pop `L479` / 非栈顶静默移除 `L488–492`、`requestAudioFocus` 内锁定检查 `L1191`、外部策略 `L1207`、同 clientId 移除旧项 `L1249`、`new FocusRequester` `L1251`、`focusGrantDelayed` 分支 `L1282–1289`、propagate + push + handleFocusGain `L1292–1296`）：  
   https://android.googlesource.com/platform/frameworks/base/+/refs/heads/master/services/core/java/com/android/server/audio/MediaFocusControl.java?format=TEXT
3. **`FocusRequester.java`**（`frameworkHandleFocusLoss` 同 UID 直接 `return false` 不做框架淡出：`L474–480`，本轮实测 HTTP 200 并解码逐字核对 `if (frWinner.mCallingUid == this.mCallingUid)`）：  
   https://android.googlesource.com/platform/frameworks/base/+/refs/heads/master/services/core/java/com/android/server/audio/FocusRequester.java?format=TEXT
4. **`PlaybackActivityMonitor.java`**（`getFadeOutDurationMillis` `L1025`、`muteAwaitConnection` `L1581`、`MSG_L_TIMEOUT_MUTE_AWAIT_CONNECTION` `L1692` 与处理 `L1721`；**注**：本文件未找到 `RING_CALL_MUTING_ENFORCEMENT_DELAY_MS` 常量，全文未引用其行号）：  
   https://android.googlesource.com/platform/frameworks/base/+/refs/heads/master/services/core/java/com/android/server/audio/PlaybackActivityMonitor.java?format=TEXT

本地缓存位置（`%TEMP%` 根目录，均为解码后 UTF-8 纯文本，可直接按上述行号打开核对）：`AudioManager.java`（438,461B）、`MediaFocusControl.java`（67,742B）、`PlaybackActivityMonitor.java`（76,177B）。

### A.3 Chromium 源码（`chromium.googlesource.com`，分支 `main`）

以下 URL 均带 `?format=TEXT`，本轮全部实测 **HTTP 200**：

1. **`AudioFocusDelegate.java`**（焦点主代理，`abandonAudioFocus` `L107–117`、`isFocusTransient` `L120–122`、`requestAudioFocusInternal` 与 `setAcceptsDelayedFocusGain(true)`/`setWillPauseWhenDucked(false)` `L124–166`、**`return result == GRANTED || result == DELAYED` 于 `L159–165`**、`onAudioFocusChange` 全分支 `L181–209`）：  
   https://chromium.googlesource.com/chromium/src/+/main/content/public/android/java/src/org/chromium/content/browser/AudioFocusDelegate.java?format=TEXT  
   - 本地缓存：`%TEMP%\AudioFocusDelegate.java`（8,797B）。
2. **`audio_focus_delegate_android.cc`**（C++ 焦点桥：`RequestAudioFocus` `L39–63`、未可闻 `kGain` 返回 `kDelayed` `L46–51`、Java bool 映射 `kSuccess/kFailed` `L58–62`、`AbandonAudioFocus` `L65–70` **不改 C++ `audio_focus_state_`**、`GetCurrentFocusType` `L72–79`、`OnSuspend` `L85–92` 检查 `IsActive()` 后 `Suspend(kSystem)`、`OnResume` `L94–107` 与 `suspended_for_focus_loss_`、`OnAudioStateChanged` `L126–135`）：  
   https://chromium.googlesource.com/chromium/src/+/main/content/browser/media/session/audio_focus_delegate_android.cc?format=TEXT  
   - 本地缓存：`%TEMP%\audio_focus_delegate_android.cc`（4,977B）。对应头文件（同样实测 HTTP 200）：https://chromium.googlesource.com/chromium/src/+/main/content/browser/media/session/audio_focus_delegate_android.h?format=TEXT
3. **`media_session_impl.cc`**（`Suspend` `L759–773`（仅 `SuspendType::kUI` 查 `ShouldRouteAction`，`kSystem` 直通 `OnSuspendInternal`）、`Resume` `L724–757`、`IsActive` `L925`、`IsSuspended` `L929`、`RequestSystemAudioFocus` `L1085–1107`（`success = result != kFailed` → `SetAudioFocusState`；`kDelayed` 提前 return 不调 `OnSystemAudioFocusRequested`）、`AddPlayer` `L473`、`SetAudioFocusState` `L1572`）：  
   https://chromium.googlesource.com/chromium/src/+/main/content/browser/media/session/media_session_impl.cc?format=TEXT  
   - 本地缓存：`%TEMP%\media_session_impl.cc`（88,810B）。
4. **`media_switches.cc`**（特性默认值；**注意**：本地缓存文件 `%TEMP%\media_switches.cc` 120,256B **存的是未解码的 base64 字符串**，用 `[Convert]::FromBase64String` 解码后为 90,190B 纯文本，以下行号按**解码后文本**计）：
   - `kDeferAudioFocusUntilAudible`：解码后 **L471–478**，原文 `BASE_FEATURE(kDeferAudioFocusUntilAudible,` → `#if BUILDFLAG(IS_ANDROID)` → `base::FEATURE_ENABLED_BY_DEFAULT`（非 Android 为 `DISABLED`）——本轮已从本地 base64 缓存解码逐字复核；
   - `kFocusGainResumesOnlyFocusLossPauses`：解码后 **L1307–1308**，`base::FEATURE_ENABLED_BY_DEFAULT`——已解码复核；
   - `kRequestSystemAudioFocus`：解码后 **L1383**，`BASE_FEATURE(kRequestSystemAudioFocus, base::FEATURE_ENABLED_BY_DEFAULT);`——已解码复核。  
   URL：https://chromium.googlesource.com/chromium/src/+/main/media/base/media_switches.cc?format=TEXT （实测 HTTP 200）

### A.4 已失效 / 旧路径实证（HTTP 404，写给后人避坑）

- `https://chromium.googlesource.com/chromium/src/+/main/android_webview/java/src/org/chromium/android_webview/AudioFocusBridge.java?format=TEXT` → **本轮实测 HTTP 404**（老资料常提到的 WebView 自带 `AudioFocusBridge.java` 在该路径下已不存在）。
- `https://chromium.googlesource.com/chromium/src/+/main/media/base/android/java/src/org/chromium/media/AudioFocusBridge.java?format=TEXT` → **本轮实测 HTTP 404**（同样已不在该路径下）。

> 结论：网上大量「WebView 音频焦点看 `AudioFocusBridge.java`」的旧博客路径已失效；现代 `<audio>` 的系统焦点路径应以 `content/public/android/.../AudioFocusDelegate.java` + `content/browser/media/session/audio_focus_delegate_android.cc` + `media_session_impl.cc` 为准（见 3.2.1）。

### A.5 本仓库内源码文件相对路径与定稿精确规格（行数/字节/mtime 均经 `[System.IO.File]::ReadAllLines` 与 `Get-Item` 实测核对）

以下均为 `J:\MTMUSIC\MT-MUSIC-Android\` 下的相对路径，本文所有代码行号（除特别标注为历史快照行号或 base64 解码后行号外）均对应当前磁盘版本：

| 文件相对路径 | 行数（含空行，`ReadAllLines`） | 字节数 | 最后修改时间（北京时间 UTC+8） | 说明与本轮改动范围 |
| --- | --- | --- | --- | --- |
| `public/index.html` | **5,070** | **262,627** | 2026-12-27 20:22:59.914（`ReadAllLines` 口径 5,070 行；LF 换行；SHA-256 `2F1E1370902FBF4EB77559CCBC9A361208C4E74E30599A30B7CCFD688DE67279`） | 全部前端。**当前定稿（0.3.0 工作区，含横屏适配、Click Wheel 模式与 2026-12-27 CW 审查结论 B 返修）**：在 r5/`0.3.0` 基线（`3,571` 行 / `188,031` B / mtime `2026-12-24 06:51:11.282`，SHA-256 `AE6D1498...` 前 8 位）之上**纯增量插入 4 段 CW 块**（① CSS 块 `:510` 起，含 `body.cw-on:not(.cw-suspend) #switchStage` 兜底隐藏与 `html.android.app-hidden` 下 `#cwRoot` 隐藏、三处 backdrop-filter 置 none、`.cwAnimTile` 去 will-change 的后台释放规则 `:513–516`；② 设置页第一项「界面模式」`#uiModeRow` 及 CW 设置项 DOM；③ `#cwRoot` DOM，封面 `<img id="cwCoverImg" alt="" ... style="visibility:hidden">` 在 `:792`；④ 末尾独立 `<script>` 块 `:3771–5068`），原文件其余每一行逐字节未改。因此基线 `:1272`–`:3569`（`nativePlayAudio`、`playSong`、`SWITCH`、`playBtn.onclick`、`audio.onended`/`onerror`、后台释放等全部播放主脚本）现行行号 = r5 行号 **+201**（r5 规格保留备查：`nativePlayAudio` error 清源守卫 `:1313→:1514`、`playSong` `1448–1486→:1649–1687` 及 `.catch` 删缓存 `:1483→:1684`、`audio.onerror` `1978–1986→:2179–2187` 删缓存 `:1981–1982→:2182–2183`、`#playBtn` 守卫 `:1838→:2039`、`SWITCH.go` `1742–1768→:1943–1969`、后台释放 `2760→2961`）。CW 对切歌锁/歌词循环的接管只通过 `:5031–5058` 包装 `window.step` 与 `window.lyricLoopActive`、以及 `cwEnterMode` `:4768–4770` 调 `SWITCH.onHide()` 实现，详见 §2.5.1–§2.5.4、§2.6.3 |
| `src-tauri/android-media/MtMediaService.kt` | **897** | **39,070** | 2026-12-24 04:56:12.888 | **r4 本轮未改（字节与 mtime 与 r3 完全一致）**；原生前台服务 + MediaSession + WakeLock + `explicitPause` 分流/15min 焦点保持 + `enterForeground(): Boolean`（616–638）+ 15s 重试（`fgRetryRunnable` 204–235，非切歌才补 `play` `:218`，全败收停 224–234 / pause `:230`）+ 三层无 WebView 防僵尸（339–352）+ `MediaSession` 三处重激活（`:451`/`:465`/`:516`）。无音频焦点申请（注：`:467` 行注释残留「兜底无保护裸播」旧字样，为避免改动代码 mtime 未动，手册口径以 §7.2.5 为准）。本轮修改（**建议 1 原生守卫 + 建议 2**） |
| `src-tauri/android-media/MainActivity.kt` | **101** | **3,912** | 2026-12-24 03:55:38.837（本轮未改） | Activity 生命周期与 WebView 绑定/脱离回调（`onDestroy` 中按 `isChangingConfigurations` 调 `detachWebView` 生命周期逻辑）；`onCreate` 无冷启动权限请求，`MediaBridge.requestNotificationPermission()` 首次播放调用。前序轮次修改（建议 e），本轮未动 |
| `src-tauri/android-media/patch-android.mjs` | **209** | **9,139** | 2026-12-24 03:55:39.275（本轮未改） | 向 Tauri 生成的 Android 工程幂等写入 `MainActivity` 替换、`MtMediaService` 文件、manifest 5 项权限（含 `INTERNET`）与 service 声明（`mediaPlayback`）；自检 marker 校验。前序轮次修改，本轮未动 |
| `.github/workflows/build-android.yml` | — | — | — | CI 构建顺序与补丁执行时机（本轮未改此文件） |

- 只读参考（历史存档记录，未改动）：原记录为「仅在 `J:\MT-MUSIC` 网页仓内核对过接口实现：`J:\MT-MUSIC\api\playlists.js`、`api\playlist.js`、`api\lyric.js`、`api\song\url.js`、`lib\netease.js`、`lib\cookie.js`、`vercel.json`、`server\index.js`」。**注意（2026-12-25 起三仓新规）**：GitHub 旧仓 `ggl3322/MT-MUSIC` 已删除，本地旧目录 `J:\MT-MUSIC` 仅为不再使用的残留文件夹（不要再改、不要再推旧仓地址），上述接口文件的现行对应位置全部迁至 **Windows 仓 `J:\MTMUSIC\MT-MUSIC-Windows`**（对应 `ggl3322/MT-MUSIC-Windows`，网页与 exe 同源部署到 mtzoey.xyz）。

- **上一轮 r4 代码改动范围声明（存档）**：r4（四审复审 B 返修）只修改了 `public/index.html`（净增 10 行，3,558→3,568 行，186,838→187,541 B），Kotlin 与 patch 脚本未改。

---

- **本轮（2026-12-27 Click Wheel 审查结论 B 返修）代码改动范围声明（当前最新）**：Android 仓内本轮代码只改 `public/index.html`（纯增量 4 段 CW 块，`3,571→5,070` 行净增 1,499 行，`188,031→262,627 B`，原行零改动，指纹见上表首行与开头「本基线文件指纹」），并按活文档规矩原地更新本 `docs/android-playback-focus-and-liked-cache.md`（该 `docs/` 目录在本轮之前已作为未跟踪目录 `?? docs/` 存在，**不是本轮新建**）；另按陛下授权修改了 `J:\MTMUSIC\MT-MUSIC-iOS\public\index.html`（iOS 端同一套 CW 返修，不属本仓目录）。`MtMediaService.kt`（897 行 / 39,070 B / `04:56:12.888`）、`MainActivity.kt`（101 行 / 3,912 B）、`patch-android.mjs`（209 行 / 9,139 B）与 `.github/workflows/build-android.yml` 字节与 mtime 均未改变。全程未升版本号（Android 五处仍 `0.3.0`）、未 `git add`/`commit`/`push`、未动 git 暂存区、未发版、未触碰 `.signing`/`server/.cookie`；Windows 仓 `J:\MTMUSIC\MT-MUSIC-Windows` 未做任何写入。
- **上一轮 r5 代码改动范围声明（2026-12-24 当轮口径存档）**：r5（五轮复审 B 返修）**只修改了 `public/index.html` 一个代码文件**（净增 3 行，`3,568→3,571` 行，`187,541→188,031 B`，mtime 变为 `2026-12-24 06:51:11.282`）；`MtMediaService.kt`（897 行 / 39,070 B / `04:56:12.888`）、`MainActivity.kt`（101 行 / 3,912 B）、`patch-android.mjs`（209 行 / 9,139 B / `03:55:39.275`）与 `.github/workflows/build-android.yml`（7,178 B）的字节数与 mtime 均未改变。活文档 `docs/android-playback-focus-and-liked-cache.md` 原地同步更新，未在仓库新增任何其他文件。测试脚本与 JSON 全在 `%TEMP%`。五处版本号均仍为 `0.2.7`。

## 附录 B. 测试产物索引与实验方法

> **重要提醒**：本附录列出的测试脚本、模拟器源码与结果 JSON **全部位于本机系统临时目录 `%TEMP%`**（即 `H:\Users\Admin\AppData\Local\Temp`，不在 git 仓库内）。临时目录可能被系统磁盘清理或第三方清理软件删除。本文档正文已经把**全部关键数字、调用栈、时序表格和结论**完整内化保存——即使未来 `%TEMP%` 被清空，阅读本文档也能完整理解当时发生了什么；本附录则用于临时文件尚在时快速复跑，或按方法论重建夹具。

### B.1 Bug #1 相关产物（`%TEMP%\mt-e2e\` 与 `%TEMP%\mt-ktc\`）

#### B.1.1 结果 JSON 与运行脚本（位于 `%TEMP%\mt-e2e\`，均经实测核对存在）

| 文件名 | 大小 (B) | 修改时间 (UTC+8) | 内容与用途说明 |
| --- | --- | --- | --- |
| `results-pre.json` | 144,078 | 2026-12-24 02:15:34 | **修复前基线** T1–T5 共 5 场景完整记录（`audioEvents`、`nativeMediaCalls`、`timeline`、`statusSamples`、`firedLog`、`pageErrors`），`pageErrors` 全为 0。本文 4.4 节所有 pre 精确时序与数值出自此文件 |
| `results-post.json` | 98,639 | 2026-12-24 02:18:15 | **历史中间轮次存档**（第 1 轮修复后验证，T1–T5 5/5 通过）：早于本轮返修代码定稿（未含本轮必修 2 `explicitPause` 分流等），不作本轮定稿 post 引用 |
| `results-post2.json` | 99,278 | 2026-12-24 02:42:28 | **历史中间轮次存档**（第 2 轮修复后验证，5/5 通过）：同上，不作本轮定稿引用 |
| `results-post3.json` | 99,750 | 2026-12-24 02:50:43 | **历史中间轮次存档**（首版手册整理时的第 3 轮验证，5/5 通过）：虽晚于 02:49 的早期页面定稿，但**早于本轮 WorkBuddy 二轮审查返修代码最大 mtime（`04:03:25.128`）**，故保留作历史对比，本轮定稿引用 `results-final-r2.json` |
| `results-extra.json` | **187,857** | **2026-12-24 04:06:38**（精确 `04:06:38.974`） | **附加 6 组压力测试本轮定稿结果（重跑覆盖了同名旧文件）**：`M1`–`M6` 全量记录 6/6 `paused=false, fg=true, wl=true, pageErrors=0`，mtime 晚于代码最大 mtime。本文 4.9 节定稿 M1–M6 数据出自 `results-extra-final-r2.json`（与本文件同大小同内容） |
| `results-extra-pre-r2-backup.json` | 183,962 | 2026-12-24 02:19:13 | **重跑前对旧版 `results-extra.json` 的完整备份**（历史存档，用于追溯，不作定稿结果引用） |
| `results-final-r2.json` | **101,968** | 2026-12-24 04:05:44 | **上一轮 r2 的 T1–T5 结果存档**（5/5 PASS，`pageErrors=0`）：早于当前 r3 代码最大 mtime `04:56:26.711`，仅作历史追溯，**当前定稿引用 `results-final-r3.json`** |
| `results-extra-final-r2.json` | **187,857** | 2026-12-24 04:06:38 | **上一轮 r2 的 M1–M6 结果存档副本**（6/6 PASS）：同上，当前定稿引用 `results-extra-final-r3.json` |
| `results-final-r3.json` | **101,531** | **2026-12-24 04:59:58.513** | **上一轮 r3 历史存档 Bug #1 T1–T5 标准结果（5/5 PASS，`pageErrors=0`）**：由 `node canonical-4s-test.mjs final-r3` 生成，mtime 晚于当前代码最大 mtime `04:56:26.711`。本文 §4.9.1 定稿列全部出自此文件 ；**当前 r4 定稿请见下方 r4 专行（r4 已全量重跑覆盖结论）** |
| `results-extra-final-r3.json` | **191,452** | **2026-12-24 05:03:27.959** | **上一轮 r3 历史存档 M1–M6 结果归档副本**（6/6 终态在播，`pageErrors=0`）：与重跑覆盖后的 `results-extra.json` 字节内容一致，另存 `-final-r3` 防止后续覆盖。本文 §4.9.2 全部出自此文件 ；**当前 r4 定稿请见下方 r4 专行（r4 已全量重跑覆盖结论）** |
| `wb-r3-native.mjs` | **21,354** | 2026-12-24 04:58:38.220 | **当前 r3 原生 JVM 专项测试脚本 N1–N12**（第 3 行 `const PORT = 18926`，只连 18926 端口的 `BridgeServer`，不起浏览器、不占 443）。包含原 N1–N9 回归与**新增 N10**（建议 1 切歌间隙重试不发 play）、**N11**（建议 2 延迟销毁窗口同实例复用重激活 MediaSession）、**N12**（必修配套：15min 外部焦点保持中被失败显式暂停打断走 3s 降级）。第 345 行写盘 JSON ；**当前 r4 定稿请见下方 r4 专行（r4 已全量重跑覆盖结论）** |
| `wb-r3-native-results.json` | **8,612** | **2026-12-24 05:01:02.234** | **N1–N12 上一轮 r3 历史存档结果（12/12 `pass:true`）**：顶层为 `{ generatedAt, port: 18926, results: [...] }`（注意不是裸数组），原始断言 detail 完整保存。mtime 晚于代码定稿 ；**当前 r4 定稿请见下方 r4 专行（r4 已全量重跑覆盖结论）** |
| `error-scenarios-test.mjs` | **15,299** | 2026-12-24 05:02:33.018 | **本轮新增前端失败/出错场景专项脚本 E1–E4**：固定端口映射——E1 用 `bridgePort: 18930`（第 59 行）、E2 用 `18931`（第 102 行）、E3 用 `18932`（第 153 行）、E4 用 `18933`（第 201 行）。**复跑前必须先在 18930–18933 四个端口各起一个 `BridgeServer` JVM**（不在 `compile-all.ps1` 默认拉起的 18921–18926 内！）。第 259 行写盘结果 JSON ；**当前 r4 定稿请见下方 r4 专行（r4 已全量重跑覆盖结论）** |
| `error-scenarios-r3.json` | **11,687** | **2026-12-24 05:02:52.720** | **上一轮 r3 存档（E1–E4 4/4 PASS；其中 r3 E3 经四审建议 1 校准定性为「状态组合仿真」，不作真实坏源根因/恢复证据，见 §4.11 与 §4.12.1）** |
| `results-final-r4.json` | **108,540** | **2026-12-24 05:44:00.403** | **上一轮 r4 定稿存档（当前 r5 结果见下方 r5 专行） Bug #1 T1–T5 唯一标准结果（5/5 PASS）**：由 `node canonical-4s-test.mjs final-r4` 生成（控制台日志 `canonical-final-r4.out.log`），终态 `paused` 全为 `false`、`pageErrors` 全 `[]`、首次进前台后 `fg=false` 采样全 `0`。mtime 晚于 r4 代码最大 mtime `05:40:25.876`。本文 §4.9.1 定稿列全部出自此文件 |
| `results-extra-final-r4.json` | **195,411** | **2026-12-24 05:44:34.238** | **当前仍引用的 M1–M6 r4 基线标准结果（6/6 PASS）**：由 `extra-4s-r4.mjs` 生成，终态均在播、`pageErrors=0`。r5 未改音频焦点与 Kotlin 代码，本轮**未重跑** M1–M6，本文 §4.9 与 §4.13.5 的 M1–M6 数据继续引用此文件并标明 r4 基线归属 |
| `extra-4s-r4.mjs` | 4,091 | 2026-12-24 05:42:18.032 | **本轮 r4 M1–M6 运行脚本**：端口 M1/M2/M3 用 `18921/18922/18923` 并行，M4/M5/M6 用 `18924/18925/18926`；**第 74 行固定写盘 `results-extra-final-r4.json`**，不覆盖通用 `results-extra.json` |
| `wb-r4-native.mjs` | 21,354 | 2026-12-24 05:42:18.189 | **本轮 r4 原生 JVM 专项测试脚本 N1–N12**（第 3 行 `const PORT = 18926` 只连 `18926` 端口的 `BridgeServer`，不起浏览器、不占 443）。包含 N1–N9 回归与 N10（切歌间隙重试不发 `play`）、N11（同实例 `MediaSession` 重激活）、N12（外部焦点保持中被失败显式打断） |
| `wb-r4-native-results.json` | **8,615** | **2026-12-24 05:46:13.292** | **N1–N12 当前 r4 定稿结果（12/12 `pass:true`）**：顶层 `{ generatedAt, port: 18926, results: [...] }`，N10 `playSentAfterBaseline:0`（对照 `2`）、N11 `sameInstance:true` `msActive:false→true`、N12 3.5s 后 `fg/wl/notifOngoing` 全 `false`（见 §4.12.5），mtime 晚于代码定稿 |
| `error-scenarios-r4-test.mjs` | 24,585 | 2026-12-24 05:42:17.385 | **本轮 r4 前端失败/真实坏源专项脚本（6 场景）**：固定端口——E1 `18930`（第 53 行）、E2 `18931`（第 93 行）、E3a `18932`（第 143 行）、E3b `18933`（第 219 行）、E4 `18934`（第 293 行）、E5 `18935`（第 323 行）。**复跑前必须先在 `18930–18935` 六个端口各起一个 `sim.BridgeServer` JVM**（`compile-all.ps1` 默认只起 `18921–18926`，需手动另起这 6 个）。E3a/E3b/E5 在路由层 `fulfill({status:404})` 由 Chromium 原生产生 `MediaError`，零 `error` getter 替身 |
| `error-scenarios-r4.json` | **25,168** | **2026-12-24 05:43:02.448** | **E 系列上一轮 r4 存档结果（E1/E2/E3a/E3b/E4/E5 共 6 项，6/6 PASS，`pageErrors` 全 `[]`）**：E3a 实测 `pausedBeforeAppHandler:false, realMediaErrorCode=4` 且直接 `pause(); play()` 立即 reject `NotSupportedError`（`loadstart` 与新媒体请求均 0）；E3b `detail.clickCountFromDom === 1`（硬断言通过）、点击后发新 `id=777` URL 请求与新音频 `206` 请求并恢复 `errCode:null`；E5 桥 `play`/`toggle` 各一次指令恢复（`newUrlRequests777AfterBridgePlay:1`、`newUrlRequests778AfterBridgeToggle:1`）。详见 §4.12.4 |
| `syntax-check-r4.json` | 46 | 2026-12-24 05:40:38.997 | 上一轮 r4 前端 2 个内联 `<script>` 块 `vm.Script` 语法检查存档（当前 r5 独立语法检查见下方 `syntax-check-r5.json` 专行） |
| `results-final-r5.json` | **107,539** | **2026-12-24 07:04:02.444** | **当前 r5 定稿 Bug #1 T1–T5 标准结果（5/5 PASS）**：由 `node canonical-4s-test.mjs final-r5` 生成（需 `18921–18925` 五个端口 JVM），终态 `paused=false`、`playBtnPlaying=true`、`serviceForeground=true`、`pageErrors` 全 `[]`（T3 `ct=7.625s`）。mtime 严格晚于 r5 代码定稿 `06:51:11.282` |
| `wb-r5-native.mjs` | 21,354 | 2026-12-24 06:53:44.322 | **当前 r5 原生 JVM 专项测试脚本 N1–N12**（只连 `18926` 端口的 `BridgeServer`，不起浏览器、不占 443；与 r4 脚本同为 21,354 B，仅输出文件名改为 `wb-r5-native-results.json`） |
| `wb-r5-native-results.json` | **8,612** | **2026-12-24 07:03:02.865** | **N1–N12 当前 r5 结果（12/12 `pass:true`）**：顶层 `{ generatedAt, port: 18926, results: [...] }`，N10 `playSentAfterBaseline:0`（对照 `2`）、N11 `sameInstance:true` `msActive:false→true`、N12 3.5s 降级。mtime 严格晚于 r5 代码定稿 `06:51:11.282` |
| `error-scenarios-r5-test.mjs` | **41,689** | **2026-12-24 06:59:15.662** | **当前 r5 前端失败/真实坏源专项脚本（10 场景：E1/E2/E3a/E3b/E4/E5 + 新增 E6/E7/E8/E9）**：固定连接 `18930–18939` 十个独立 JVM（`bridgePort` 分别在第 53/93/143/219/293/323/382/470/546/598 行）。**必须先在 `18930–18939` 十个端口各起一个 `sim.BridgeServer` JVM 再运行**（脚本内部已固定 `const CONCURRENCY = 2` 在第 **666** 行，worker 池在第 **670** 行，第 **672** 行写盘路径；切勿改成全并行以免 CPU 过载导致 3s 定时器漂移误报）。含建议 3 加固断言（3 处请求次数 `=== 1` 与 E5 的 `readyState===4`、`notifOngoing===true`） |
| `error-scenarios-r5.json` | **39,221** | **2026-12-24 07:00:32.701** | **E 系列当前 r5 正式定稿结果（10/10 `pass:true`，`pageErrors` 全 `[]`）**：E3b 更新为 `cacheUrlBeforeClick:null` 断言后通过；E5 各恢复 1 次 URL 请求并满足 `readyState:4, notifOngoing:true`；E6/E7 桥指令不切歌动画且最终目标曲 781/783 起播；E8/E9 验证失败当下缓存精确清理。mtime `2026-12-24 07:00:32.701` 晚于代码定稿 `06:51:11.282` |
| `error-scenarios-r5-attempt1-overload.json` | 28,565 | 2026-12-24 06:55:34.569 | **r5 测试过程过载失败轮存档（不作为通过证据！）**：10 个场景全并行导致 CPU 打满、页面定时器漂移（0.5s 漂到约 4.26s）、3s 降级未在采样点落定造成 E1–E5 误报 FAIL 的那一轮原始输出。单独命名保留供复盘，正式通过证据以 `error-scenarios-r5.json`（10/10 PASS）为准 |
| `syntax-check-r5.json` | 160 | 2026-12-24 07:05:46.689 | **r5 前端 2 个内联 `<script>` 块 `vm.Script` 语法检查独立结果**：`checked:2, syntaxErrorCount:0, indexHtmlMtimeMs:1798066271282.1501`（字节数 160 B），mtime 晚于代码定稿 `05:40:25.876` 的旧 r4 时间且晚于当前 r5 定稿 `06:51:11.282` |
| `wb-r2-native.mjs` | **14,258** | 2026-12-24 04:04:31 | **本轮新增原生 JVM 专项测试脚本 N1–N9**（只连 `127.0.0.1:18926` 的 `BridgeServer`，不起浏览器、不占 443；测试通知权限时机、外部焦点保持前台、显式暂停降级后模拟 Android 12+ FGS 拒绝/15s 重试/全败收停、无 WebView 通知与媒体会话动作三层防线、detach 与旋转等） |
| `wb-r2-native-results.json` | **6,735** | **2026-12-24 04:05:41** | **N1–N9 定稿结果**：`N1`–`N9` 全部 `ok:true`（9/9 PASS），原始断言对象完整保存。本文 4.8/4.10 引用的 N1–N9 数值均出自此文件，mtime 晚于代码最大 mtime |
| `last-no-wv-focus.json` | 7,244 | 2026-12-24 02:03:00 | **关键对照组**：关闭 WebView 焦点事件模拟、仅原生申请焦点。`<audio>` 除初始 `playSong` 换歌外零暂停，连播至 `ct=10.522s, paused=false`，证明 4s 节流包本身无害 |
| `last-baseline.json` | 8,531 | 2026-12-24 02:01:19 | 早期基线探针结果 |
| `S1-defer-audible-3700ms-no-click.json`、`S2-defer-audible-3700ms-with-clicks.json`、`S3-lock-at-3.5s-off-at-7s-single-MT.json`、`S4-ext-focus-gain-at-3.6s.json`、`S5-defer-audible-3400ms-next-song.json` | 10K–20K 各 | 2026-12-24 02:10–02:11 | 早期单变量探索实验（可闻延迟 3.7s/3.4s 无点击/有点击、3.5s 锁单原生客户端焦点、3.6s 外部抢焦、3.4s 可闻切歌），用于收敛嫌疑范围 |
| `run-e2e.mjs` | **20,312** | **2026-12-24 05:01:11.497** | **核心场景执行器与夹具库**：导出 `runScenario(opts)`，负责启动桌面 Edge（加载当前页面并注入桥客户端与 `<audio>` 打点 hook）、连接指定 `bridgePort` 的 JVM `BridgeServer`、按 `opts.events` 时序触发动作并采集结果。本轮向后兼容增量：新增 `opts` 钩子 `e.run`、window capture 阶段 `__rawErrorSnapshots`（抢在业务 `onerror` 前记录 `paused`/`error`）、结果中的 `eSnapshots` / `urlReqLog` / `startWall` 字段——这些增量不影响既有 T1–T5 / M1–M6 流程（本轮 T/M 重跑已证实） |
| `canonical-4s-test.mjs` | 3,936 | 2026-12-24 02:15:04 | **五场景标准回归入口**：`node canonical-4s-test.mjs <phase>`（当前定稿用 `final-r3`）并行跑 T1–T5（连接端口 `18921`–`18925`），写盘为 `%TEMP%\mt-e2e\results-<phase>.json`，并打印终态摘要 |
| `extra-4s.mjs` | 4,082 | 2026-12-24 02:18:40 | 六组附加压力测试入口，连接 `18921`–`18926`（M1–M3 各用 18921/18922/18923 并行，M4–M6 用 18924–18926），**固定写盘 `results-extra.json`（复跑会覆盖同名文件，务必先备份或重跑后另存副本）** |
| `batch-matrix.mjs` | 3,603 | 2026-12-24 02:10:43 | 早期矩阵批次运行脚本（连 18921–18925） |
| `probe.mjs`、`probe2.mjs` | 215 / 342 | 2026-12-24 02:09 | 早期端口连通性小探针 |

#### B.1.2 JVM 真实 Kotlin 编译与仿真桥目录（`%TEMP%\mt-ktc\`，已核实目录结构）

该目录包含独立 JDK 17、Kotlin 编译器与真实 `MtMediaService.kt` 的编译运行全套环境（下表文件大小与 mtime 已于本轮定稿后实测核对）：

| 路径（相对 `%TEMP%\mt-ktc\`） | 说明 |
| --- | --- |
| `src\kotlin\mt\MtMediaService.kt`（**39,071 B**，mtime `2026-12-24 04:57:02.244`）与 `src\kotlin\mt\MainActivity.kt`（**3,913 B**，mtime `04:57:02.245`） | 由 `compile-all.ps1` 从仓库 `J:\MTMUSIC\MT-MUSIC-Android\src-tauri\android-media\` 现读并替换 `package __APP_PACKAGE__` → `package xyz.mtzoey.music` 后写入的真实被测源码（比仓库原文件 `39,070 B` 多 1 字节，原因是包名替换字符差；mtime `04:57:02` **晚于当前仓库代码定稿 `04:56:12.888` / `04:56:26.711`**，**当前存的就是本轮 r3 定稿代码副本**） |
| `gen\android\...`（约 45 个 `.java` 桩文件）与 `gen\R.java`、`gen\TauriActivity.java` | Android / AndroidX / WebKit 桩类。其中 **`gen\android\media\AudioManager.java`（7,377B）就是带栈顶/延迟队列/锁定派发/不同 listener 不同 `clientId` 的焦点栈模型**；**`gen\android\app\Service.java`（2,259B）已加入前台服务 `startForeground` 拒绝开关与 `internalIsInForeground` 跟踪**（模拟非前台状态下被 `rejectForegroundStart` 拒绝时抛异常，`foreground` 标志只在 `startForeground` 真正成功执行后才置 true）；**`gen\android\media\session\MediaSession.java`（28 行 / 1,357 B，mtime `2026-12-24 04:55:49.947`）本轮补入 `public boolean isActive()`**（与 `setActive(boolean)` 联动记录状态，使 `MtMediaService` 中 `mediaSession.isActive` Kotlin 属性语法在桩下可编译，对应真实 Android SDK 的 `isActive()`） |
| `gen\sim\BridgeServer.java`（**25,583 B**，mtime `2026-12-24 04:56:58.987`） | **HTTP 桥服务器（主入口，已支持 r3 新测试）**：内嵌 `com.sun.net.httpserver.HttpServer` 提供页面 ↔ JVM 服务的双向命令与状态接口。`/cmd` 指令除原有的 `attachWebView`、`detachWebView`、`detachWebViewConfig`、`focusLock`、`externalFocusRequest`、`externalAbandon`、`mediaSession`、`notificationAction`、`coldStartNotificationAction`、`coldStartMediaSessionAction`、`testMainActivityColdCreate`、`testMainActivityInvokePermBridge` 等之外，**本轮新增两条指令**：① **`setDeferStopDestroy`**（`:412–414`，设置 `SysHooks.deferStopDestroy = !o.has("defer") \|\| o.getBoolean("defer")`；当该标志为 `true` 时，见 `:171` `if (SysHooks.deferStopDestroy)`，服务停止动作后**人为挂起延迟调用 `onDestroy`**，让服务实例仍留在 `liveService` 槽位中，供 N11 模拟「`onDestroy` 前同实例被复用」窗口）；② **`deliverStateIntent`**（`:417` 起，向当前仍存活的同一 `liveService` 实例重新投递一次携带状态的 intent，走 `onStartCommand`/`applyState` 恢复路径，并记录 `serviceIdentityHash` 供核对实例未变）。`/status` 输出包含 `focusStack`、`focusLocked`、`liveServiceExists`、`serviceForeground`（简称 `fg`）、`wvState`、`wvPlayers`、`wvAudible`、`internalIsInForeground`、`wakeLockHeld`（简称 `wl`）、`notifPosted`、`notifOngoing`、`mediaSessionActive`（简称 `msActive`）、`startFgCalls`、`startFgFailures`（脚本记 `fgFails` 快照）、`rejectFgStartActive`、`activityPermRequests` 以及本轮新增的 **`serviceIdentityHash`（`:440`，`System.identityHashCode(liveService)`）**。`resetWorld` 时会重置 `SysHooks.deferStopDestroy = false`（`:117`）防跨用例残留 |
| `gen\sim\ChromiumWvModel.java`（10,207B，mtime `2026-12-24 01:58:45`） | Chromium WebView 焦点行为模型（按 `AudioFocusDelegate` 与 `audio_focus_delegate_android.cc` 实现 `DEFERRED until audible`、`OnSuspend`/`OnResume`、`LOSS`/`LOSS_TRANSIENT` 响应与 observer 事件派发）。已知简化见 4.8.2 |
| `gen\sim\SimClock.java`（2,301B）与 `SysHooks.java`（**10 行 / 655 B**，mtime **`2026-12-24 04:56:13.433`**） | 仿真时钟（支持实时流逝模式 `startRealTime()`）与系统钩子。`SysHooks.java` 含静态开关 `rejectForegroundStart`、`rejectFgServiceFromBackground`、**本轮新增 `deferStopDestroy`**（供 N11 延迟销毁窗口），以及 `SvcListener { void onStart(Context, Intent, boolean); void onStop(Object); }` 回调接口与 `onStartService`/`onStopService` 转发方法 |
| **`compile-all.ps1`**（**3,269 B**，mtime `2026-12-24 03:58:54.838`） | **三趟编译 + 自动重启桥 JVM 一键脚本**：Pass 1 `javac` 编除 `BridgeServer`/`ChromiumWvModel`/`EdgeToEdge` 外的 Java 桩到 `classes-java`（日志 `javac1.log`）；Pass 2 用 `java -cp "$libs\*" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 1.8 ...` 编译 `EdgeToEdge.kt` 与两个 `.kt` 到 `classes-kt`（日志 `ktc.log`）；Pass 3 `javac` 编 `BridgeServer.java` 与 `ChromiumWvModel.java` 到 `classes-java`（日志 `javac3.log`）。三趟任一步非 0 即 `exit 1` 中止。第 30–37 行自动停掉旧的 `sim.BridgeServer` 进程并启动 `18921`–`18926` 六个新 JVM（写 `bridge-<port>.pid`），第 39–40 行打印各端口 `/status` 探活结果（探活失败仅打印不退出） |
| `javac1.log`（**0 B，精确 mtime `2026-12-24 04:57:02.567`**） / `ktc.log`（**0 B，`04:57:04.219`**） / `javac3.log`（**0 B，`04:57:10.897`**） | 三趟编译日志**当前均为 0 B**（stdout/stderr 无任何警告或错误输出），mtime `04:57:02`–`04:57:10` 晚于 r3 Kotlin 代码定稿 `04:56:12.888`（对应 r3 代码基线 `04:56:26.711`）。**r4 仅改 `public/index.html` 未改 Kotlin，故未重跑 kotlinc**，本轮 r4 N1–N12 与 E1–E5 测试均直接运行在这批已编译且与当前 `.kt` 源码完全对应的类文件上（`classes-kt\` 下 9 个 `.class` 实测在位） |
| `run-patch-test.ps1`（**4,025 B**，mtime `04:07:16.932`）、`patch-test-result.json`（**147 B**，mtime **`04:57:26.099`**）、`verify-patch-and-syntax.mjs`（888 B，`04:07:04.697`）、`syntax-check-result.json`（**112 B**，mtime `05:43:28.813`（r4 已刷新；r5 语法检查独立存于 `mt-e2e\syntax-check-r5.json`））、`classes-kt-cross\`（**9 个 `.class`**，mtime **`04:57:25.869`–`.919`**） | patch 与语法验证产物：`syntax-check-result.json` 内容实测为 `{"total":2,"checked":2,"syntaxErrorCount":0,"errors":[],"mtime":"2026-12-23T20:57:18.293Z"}`（UTC，即本地 `04:57:18.293`，晚于代码定稿）；`run-patch-test.ps1` 在 `sim-patch-final\` 双跑 `patch-android.mjs`（生成后的 `MtMediaService.kt` 为 39,071 B，mtime `04:57:18.712`）并交叉编译出 `classes-kt-cross` 下 9 个 `.class`（位于 `xyz\mtzoey\music\` 包目录与 `EdgeToEdgeKt`：`MtMediaService.class` 32,751 B、`MainActivity.class` 7,039 B 等）。**注意 `patch-test-result.json` 中 `run1Exit:0` 与 `permissionCountsVerified:true` 均为脚本末尾硬编码字面量**，独立 manifest 正则复核与编译实物证据见 §4.11.5 第 3 条 |
| `classes-kt\`、`classes-java\` | 编译产物目录（`xyz.mtzoey.music.MtMediaService` 编译在 `classes-kt`；`sim\BridgeServer.class` 编译在 `classes-java`） |
| `libs\`（jar 依赖目录） | 含 `kotlin-compiler-embeddable-2.0.21.jar`、`kotlin-stdlib-2.0.21.jar`、`json-20240303.jar`、`kotlin-reflect-1.6.10.jar` 等（`compile-all.ps1` 中 kotlinc 通过 `-cp "$libs\*"` 调用主类 `org.jetbrains.kotlin.cli.jvm.K2JVMCompiler`） |
| **`jdk\jdk-17.0.21.1+2\`**、`android.jar`（26,361,808B） | 本地 JDK 17 与 Android 参考 jar。**注意 JDK 可执行文件路径是 `jdk\jdk-17.0.21.1+2\bin\java.exe` / `javac.exe`，不是旧文档示例里写的 `jdk\bin\java.exe`**（后者不存在！） |
| `bridge-18921.pid`～`bridge-18926.pid` 及 `.out/.err` | 上次运行各端口 JVM 桥实例留下的 pid/日志文件。**当前这些测试 JVM 进程均已停止**（`Get-CimInstance Win32_Process` 过滤 `Name='java.exe'` 且 `CommandLine -like '*sim.BridgeServer*'` 实测数量 **`0`**；`Get-NetTCPConnection -State Listen` 检查测试端口监听数为 **`0`**）。系统 443 端口上保持 **2 个**原有系统监听，全程未触碰（**r5 全部测试收尾后于 `2026-12-24 07:18:48` 再次实测**：`sim.BridgeServer` JVM 进程数 **`0`**、命令行含 `--headless` 的 `msedge.exe` 进程数 **`0`**、`18920–18940` 监听端口数 **`0`**，含 N 组 `18926` 与 E 组 `18930–18939` 在内的自起 JVM 均已停净） |

**如何复跑测试（推荐直接用 `compile-all.ps1` 一键完成编译 + 桥 JVM 启动）**：

1. 确认仓库 `J:\MTMUSIC\MT-MUSIC-Android\src-tauri\android-media\` 下是待测代码后，直接执行编译脚本（它会自动完成三趟编译并拉起 `18921`–`18926` 六个新 JVM）：

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File "$env:TEMP\mt-ktc\compile-all.ps1"
   # 检查脚本输出的 6 行 port xxxx ready（若显示 FAIL，先用 Test-NetConnection 127.0.0.1 -Port 18921 排查端口占用）
   ```

   若只想手动单独启动某个端口的 JVM（例如只起 `18926` 跑 N1–N12），正确 JDK 路径命令如下：

   ```powershell
   $ktc = Join-Path $env:TEMP 'mt-ktc'
   $jdkBin = "$ktc\jdk\jdk-17.0.21.1+2\bin"   # 注意：包含 jdk-17.0.21.1+2 子目录！
   $cp = "$ktc\classes-java;$ktc\classes-kt;$ktc\libs\kotlin-stdlib-2.0.21.jar;$ktc\libs\json-20240303.jar"
   Start-Process -FilePath "$jdkBin\java.exe" -ArgumentList "-cp", "`"$cp`"", "sim.BridgeServer", "xyz.mtzoey.music", "18926" -WindowStyle Hidden -RedirectStandardOutput "$ktc\bridge-18926.out" -RedirectStandardError "$ktc\bridge-18926.err"
   ```

   > 注意：`BridgeServer` 内部 `port` 与单例服务状态是按单进程隔离的，所以浏览器场景并行需要**独立的 JVM 进程 + 独立端口**（这就是为什么 T1–T5 要用 `18921`–`18925` 五个端口并行，而不是单端口并发跑 5 个场景互相污染状态）。
2. 确认桥端口均已 `Listen` 后，运行测试（Node 路径 `J:\NodeJS\node.exe`）：

   ```powershell
cd (Join-Path $env:TEMP 'mt-e2e')
& 'J:\NodeJS\node.exe' wb-r5-native.mjs               # 只需 18926 端口在跑；写 wb-r5-native-results.json（r5 结果，复跑先备份旧证据）
& 'J:\NodeJS\node.exe' canonical-4s-test.mjs final-r5  # 需 18921–18925；写 results-final-r5.json（r5 已重跑；换 tag 名可避免覆盖定稿证据）
# M1–M6 在 r5 本轮未重跑（当前引用 r4 基线 results-extra-final-r4.json）；如后续需重跑，先备份该 r4 文件再考虑换独立输出名：
& 'J:\NodeJS\node.exe' extra-4s-r4.mjs                # 需 18921–18926；固定写 results-extra-final-r4.json（会覆盖 r4 证据，慎用）
# E 系列 r5（10 场景：E1/E2/E3a/E3b/E4/E5/E6/E7/E8/E9）固定连接 18930–18939 十个独立 JVM！
# compile-all.ps1 默认只起 18921–18926，因此跑 E 系列前需先按上方第 1 步的 Start-Process 命令为 18930–18939 十个端口各起一个 sim.BridgeServer 进程：
& 'J:\NodeJS\node.exe' error-scenarios-r5-test.mjs     # 十个端口就绪后运行；写 error-scenarios-r5.json（脚本内置 CONCURRENCY=2，勿改全并行）
# E 系列跑完后停掉自起的 18930–18939 JVM（本轮收尾已全部停净，2026-12-24 07:18:48 实测 0 进程 / 0 监听）
   ```

3. 测完清理后台 JVM 进程（只按 PID 文件里的 PID 或精确匹配 `sim.BridgeServer` 命令行停止这 6 个测试 JVM，勿无差别杀系统其他 java 进程）：

   ```powershell
   (18921..18926) + (18930..18939) | ForEach-Object {
     $pidFile = Join-Path $env:TEMP "mt-ktc\bridge-$_.pid"
     if (Test-Path $pidFile) { Stop-Process -Id ([int](Get-Content $pidFile).Trim()) -Force -ErrorAction SilentlyContinue }
   }
   ```

### B.2 Bug #2 相关产物（`%TEMP%\mt-liked-perf\`，均经实测核对存在）

#### B.2.1 基准结果 JSON 与正确性 JSON

| 文件名 | 大小 (B) | 修改时间 (UTC+8) | 内容说明 |
| --- | --- | --- | --- |
| `index-pre-like-opt.html` | 177,832 | 2026-12-24 02:15:58 | **优化前前端快照**（#1 已修、#2 未动；精确 mtime `02:15:58.567`）。5.2 节优化前 `rowLiked`/`openPlaylist` 行号（3213–3249）均以此文件为准 |
| `local-bench-final-r3.json` | **14,690** | **2026-12-24 05:07:03**（精确 `05:07:03.976`） | **上一轮 r3 历史存档组 1 优化后基准**（`A`/`B`/`C`/`R`/`D`）：加载当前仓库 `public/index.html`（3558 行），全部 `pageErrors:0`。mtime 晚于代码最大 mtime `04:56:26.711`，本文 §5.6 表 final 列数据源 ；**当前 r4 定稿见下方 r4 专行** |
| `scen2-final-r3.json` | **12,635** | **2026-12-24 05:08:25**（精确 `05:08:25.780`） | **上一轮 r3 历史存档组 2 优化后基准**（`E`/`F`/`G`/`H`）：全部 `pageErrors:0`。mtime 晚于代码最大 mtime，本文 §5.6 表 E–H 列数据源 ；**当前 r4 定稿见下方 r4 专行** |
| `local-bench-pre-r3.json` | **14,678** | **2026-12-24 05:10:38**（精确 `05:10:38.417`） | **上一轮 r3 同批组 1 优化前基线对照基准**：跑在 `index-pre-like-opt.html` 上，用于与 `final-r3` 做同批 A/B 对照（脚本顺序先 final 后 pre，故 mtime 晚于 final-r3）。mtime 晚于代码最大 mtime ；**当前 r4 定稿见下方 r4 专行** |
| `scen2-pre-r3.json` | **12,680** | **2026-12-24 05:12:50**（精确 `05:12:50.667`） | **上一轮 r3 同批组 2 优化前基线对照基准**：跑在 `index-pre-like-opt.html` 上。mtime 晚于代码最大 mtime；串行批次日志 `bench-r3-run.log` 记录 `B1`–`B4` 全 `exit=0`、`ALL DONE 2026-12-24 05:12:50.686` ；**当前 r4 定稿见下方 r4 专行** |
| `liked-correctness-final-r3.json` | **3,976** | **2026-12-24 05:04:40**（精确 `05:04:40.045`） | **上一轮 r3 历史存档 13 项正确性唯一主证据 JSON**：13 条记录按 T1→T13 顺序，`pass` **全为 `true`**、`detail.errs` **全为 `[]`**，由单一主脚本一次跑出，无拼接。本文 §5.7.2 全部数据出自此文件 ；**当前 r4 定稿见下方 r4 专行** |
| `test-liked-correctness-r3.mjs` | **31,024** | **2026-12-24 05:04:15**（精确 `05:04:15.419`） | **当前 r3 十三项正确性主测试脚本**：加载当前定稿 `public/index.html` 跑 T1–T13（T11 期望首项 id 已修正为 `100700`，T13 补 Android UA 并在 detail 输出 `isAndroid`）；第 **541** 行**写死输出路径** `%TEMP%\mt-liked-perf\liked-correctness-final-r3.json`（**复跑会覆盖定稿证据文件，务必先备份**） ；**当前 r4 定稿见下方 r4 专行** |
| `local-bench-final-r4.json` | **14,690** | **2026-12-24 05:49:06.694** | **r4 基线定稿（r5 未重跑本基准，当前仍引用）组 1 优化后基准**（`A`/`B`/`C`/`R`/`D`）：加载 r4 定稿 `public/index.html`（**3,568 行** / mtime `05:40:25.876`），全部 `pageErrors:0`，mtime 晚于r4 代码基线 mtime `05:40:25.876`。本文 §5.6 表 final 列数据源（首行中位数 A `2024ms`、B `2217ms`、C `2727ms`、R `3ms`、D `787ms`） |
| `scen2-final-r4.json` | **12,635** | **2026-12-24 05:50:29.678** | **r4 基线定稿（r5 未重跑本基准，当前仍引用）组 2 优化后基准**（`E`/`F`/`G`/`H`）：全部 `pageErrors:0`，mtime 晚于代码最大 mtime。本文 §5.6 表 E–H 列数据源（E/F/G `4/3/4ms`、H `2044ms`） |
| `local-bench-pre-r4.json` | **14,678** | **2026-12-24 05:52:43.452** | **当前 r4 同批组 1 优化前基线对照基准**：跑在 `index-pre-like-opt.html` 上，与 `final-r4` 同批 A/B 对照（脚本顺序先 final 后 pre，故 mtime 晚于 final-r4）。mtime 晚于代码最大 mtime |
| `scen2-pre-r4.json` | **12,680** | **2026-12-24 05:54:55.854** | **当前 r4 同批组 2 优化前基线对照基准**：跑在 `index-pre-like-opt.html` 上，mtime 晚于代码最大 mtime；串行批次日志 `bench-r4-run.log`（`2026-12-24 05:54:55.872`，11,514 B）记录 `B1`–`B4` 全 `exit=0`、`ALL DONE 2026-12-24 05:54:55.872` |
| `liked-correctness-final-r4.json` | **3,976** | **2026-12-24 05:46:48.086** | **上一轮 r4 正确性存档 JSON（13/13 PASS，无拼接）**：由 `test-liked-correctness-r4.mjs` 在无并行负载下独跑一次性产出（其首轮高负载 T1 `firstRowMs:189` 记录见 §5.7.1 存档）。当前 r5 定稿正确性证据见下方 `liked-correctness-final-r5.json` 专行 |
| `test-liked-correctness-r4.mjs` | 31,024 | 2026-12-24 05:43:19.101 | 上一轮 r4 十三项正确性测试脚本存档（第 541 行写盘 `liked-correctness-final-r4.json`；当前 r5 脚本见下方 `test-liked-correctness-r5.mjs` 专行） |
| `liked-correctness-final-r5.json` | **3,976** | **2026-12-24 07:04:33.693** | **当前 r5 定稿 13 项正确性唯一主证据 JSON（无拼接，13/13 PASS）**：13 条记录按 T1→T13 顺序，`pass` **全为 `true`**、`detail.errs` **全为 `[]`**。由 `test-liked-correctness-r5.mjs` 在无并行负载下独跑一次产出（`exit=0`，耗时 24.47s，T1 `firstRowMs:77`、T7 `checkMs:222`、T8 `fastMs:42/afterMs:58`、T9 `uiMs:985`）。mtime 严格晚于 r5 代码定稿 `06:51:11.282`。本文 §5.7.2 全部数据出自此文件 |
| `test-liked-correctness-r5.mjs` | 31,024 | 2026-12-24 06:53:52.773 | **当前 r5 十三项正确性主测试脚本**：加载当前定稿 `public/index.html`（3,571 行）跑 T1–T13（与 r4 脚本同为 31,024 B，仅第 **541** 行固定写盘路径改为 `liked-correctness-final-r5.json`）；第 **121** 行保留 `firstRowMs < 100` 硬阈值，T11 期望首项 `100700`、T13 带 Android UA |
| `local-bench-pre.json` | 14,684 | 2026-12-24 02:37:09 | **历史早期 pre 存档**：组 1（`A`、`B`、`C`、`R`、`D`）早期优化前结果。仅存档追溯，不作当前定稿 pre 引用（当前 pre 引用 `local-bench-pre-r3.json`） |
| `local-bench-post.json` | 14,720 | 2026-12-24 02:41:00 | **历史早期 post 存档（WorkBuddy 建议 c 点名旧档）**：mtime `02:41:00` 早于定稿，**不再作为定稿结果引用** |
| `scen2-pre.json` | 12,680 | 2026-12-24 02:45:07 | **历史早期 pre 存档**：组 2（`E`、`F`、`G`、`H`）早期优化前结果，不作定稿引用 |
| `scen2-post.json` | 12,631 | 2026-12-24 02:46:27 | **历史早期 post 存档（WorkBuddy 建议 c 点名旧档）**：mtime `02:46:27` 早于定稿，**不再作为定稿结果引用** |
| `liked-correctness.json` | 1,821 | 2026-12-24 02:50:00 | **历史早期 8 项正确性测试结果存档**：只含 T1–T8 旧断言（且旧 T5 只测了 `playlistsData` 假 `memNull`），**不作 13 项正确性定稿结论引用** |
| `local-bench-final-r2.json` | 14,724 | 2026-12-24 04:09:22 | **上一轮 r2 历史存档**（组 1 优化后，基于当时 3547 行 `index.html` / `04:03` 代码基线）：早于当前 r3 定稿 mtime `04:56:26.711`，不再作为当前定稿引用 |
| `scen2-final-r2.json` | 12,631 | 2026-12-24 04:10:45 | **上一轮 r2 历史存档**（组 2 优化后）：同上，仅存档追溯 |
| `local-bench-pre-r2.json` | 14,684 | 2026-12-24 04:12:58 | **上一轮 r2 历史存档**（组 1 优化前对照）：同上，仅存档追溯 |
| `scen2-pre-r2.json` | 12,680 | 2026-12-24 04:15:11 | **上一轮 r2 历史存档**（组 2 优化前对照）：同上，仅存档追溯 |
| `liked-correctness-final-r2.json` | 3,956 | 2026-12-24 04:07:16.903 | **上一轮 r2 正确性首轮批量存档（未删改）**：其中 T11（id 期望笔误写成 700）与 T13（漏设 Android UA）首轮 `pass:false`，T1–T10、T12 为 `true`；保留作勘误审计证据（见 §5.7.1），当前定稿引用 `liked-correctness-final-r3.json` |
| `t11-t13-standalone.json` | 879 | 2026-12-24 04:08:33.271 | **上一轮 r2 时期 T11 / T13 独立补测脚本存档**（两项补测 `pass:true`）：r3 已把两处修正直接并入主脚本一次跑出 13/13，本文件不再参与定稿拼接 |
| `test-liked-correctness-r2.mjs` | 30,727 | 2026-12-24 04:05:05 | 上一轮 r2 正确性脚本（第 540 行写死 `liked-correctness-final-r2.json`），已被 `test-liked-correctness-r3.mjs` 取代 |
| `test-t11-t13-standalone.mjs` | 8,872 | 2026-12-24 04:08:25 | 上一轮 r2 时期 T11/T13 独立补测脚本（`page.route` fulfill 不占 443），仅历史存档 |
| `bench-local.mjs` | 14,677 | 2026-12-24 02:34:55 | 组 1 基准脚本（含 `PROFILES` 延迟档位表、本地 HTTPS 服务、120×120 JPEG 生成、指标采集与汇总逻辑）。命令行参数 `<htmlPath> <tag>`：读 `<htmlPath>` 并写盘 `local-bench-<tag>.json`（例如 r4 传 `final-r4` 写 `local-bench-final-r4.json`（r3 传 `final-r3`），传 `pre-r3` 写 `local-bench-pre-r3.json`） |
| `bench-scenarios2.mjs` | 14,518 | 2026-12-24 02:42:58 | 组 2 基准脚本（生成自 `gen-scen2.mjs`）。**坑提醒**：控制台打印文案里的 `Saved local-bench-...` 是硬编码误导，**实际写盘文件名严格按 `scen2-<tag>.json` 生成**（第 10–11 行参数为 `<htmlPath> <tag>`，默认 `index-pre-like-opt.html` 与 `pre`） |
| `bench-liked.mjs`、`bench-liked-scenarios.mjs`、`gen-scen2.mjs` | — | 2026-12-24 02:23–02:42 | 早期基准探索与组 2 生成脚本 |
| `test-liked-correctness.mjs` | 17,273 | 2026-12-24 02:49:44 | 历史早期 8 项正确性测试脚本（T1–T8 旧版断言，输出 `liked-correctness.json`），仅作历史追溯保留 |
| `cert.mjs`、`key.pem`、`cert.pem` | 3,179 / 1,700 / 1,094 | 2026-12-24 02:31–02:32 | 自签 TLS 证书生成脚本（`makeSelfSigned`）与密钥/证书文件（仅本地测试用，不入库） |
| `check-js-syntax.mjs`、`check-x509.mjs`、`diag.mjs`～`diag9.mjs`、`diag-t2.mjs`、`cdp-cors.mjs` | — | 2026-12-24 02:22–02:48 | 过程中排查 CORS 预检、端口与 T2 计数口径的辅助诊断脚本 |

**运行组 1 / 组 2 基准与正确性测试命令**（注意端口串行与文件备份纪律）：

```powershell
cd (Join-Path $env:TEMP 'mt-liked-perf')
$node = 'J:\NodeJS\node.exe'
$idx = 'J:\MTMUSIC\MT-MUSIC-Android\public\index.html'
$preHtml = (Join-Path (Get-Location) 'index-pre-like-opt.html')

# 1) 跑基准前先把当前定稿 JSON 备份到别处！脚本按 tag 写固定文件名，同名 tag 会覆盖（且脚本顺序先 final 后 pre）：（注：以下 B1–B4 基准命令为 r4 基线批次存档；r5 未重跑基准，如复跑基准请改用新 tag 避免覆盖 r4 存档）
& $node bench-local.mjs $idx final-r4          # 写 local-bench-final-r4.json（优化后 A/B/C/R/D）
& $node bench-scenarios2.mjs $idx final-r4     # 实际写 scen2-final-r4.json（忽略控制台打印的 local-bench-... 字样）
& $node bench-local.mjs $preHtml pre-r4        # 写 local-bench-pre-r4.json（优化前 A/B/C/R/D）
& $node bench-scenarios2.mjs $preHtml pre-r4   # 实际写 scen2-pre-r4.json
# 注意：组 1/组 2 脚本涉及本地 HTTPS 服务（占用 443）与浏览器 CPU 负载：四批基准务必串行跑（前一个进程完全退出后再跑下一个），
# 且所有基准跑完、浏览器/JVM 清理干净后，再独跑正确性测试（并行浏览器负载会把 T1 首行耗时推高超过 100ms 硬阈值）。
# 启动参数需带 --ignore-certificate-errors --no-proxy-server --host-resolver-rules="MAP tauri.localhost 127.0.0.1, ..."。

# 2) 正确性测试（主脚本一个文件一次跑完 13 项；r5 独跑版本，跑前务必备份现有 liked-correctness-final-r5.json，且无并行负载独跑）：
Copy-Item .\liked-correctness-final-r5.json .\liked-correctness-final-r5.backup-$(Get-Date -Format yyyyMMddHHmmss).json
& $node test-liked-correctness-r5.mjs          # 第 541 行写死输出 liked-correctness-final-r5.json（13 项全量，含本地 443 mock；不覆盖 r4 存档）
```

> 复现纪律与「建议 c」合规提醒：
> 1. **所有复跑都会写固定 JSON 文件名**（`local-bench-<tag>.json`、`scen2-<tag>.json`、`liked-correctness-final-r5.json` 等），本文引用的结果 JSON 是核心证据，**复跑前务必先复制到别的目录备份**，不要直接覆盖定稿证据。
> 2. **任何后续代码改动都必须重跑受影响的测试**：确保引用的结果 JSON 的 mtime 晚于最新源码 mtime。若改了代码却只改文档文字、沿用旧 mtime 的 `*-post.json` / `*-r2.json` / `*-r3.json` 充数，就是 WorkBuddy 建议 c 指出的时效错误。

#### B.2.2 本文档整理阶段补做的「B 场景双请求取证」诊断方法存档（原临时脚本 `diag-b.mjs` 已删）

写本文档第 5 章时，为查清 `pltFulfilledToFirstRowMs=1812ms` 是否为渲染慢，在 `%TEMP%\mt-liked-perf\` 运行过一次临时脚本 `diag-b.mjs`（LS 仅给 `mt-cookie`、`moderate` 延迟档，点 `#tabMine` 等 800ms 再点 `#rowLiked`）。该临时脚本按「用完即删、不污染目录」原则已在运行成功后删除，其页面注入核心打点代码如下，后续若需重现 5.3.2 那张双向时间线，把这段代码嵌回 `bench-local.mjs` 的页面初始化步骤即可原样复现：

```js
// 页面初始化注入（benchmark 里 page.goto 之后、触发点击之前 evaluate 注入，或 addInitScript）
window.__diag = { tClick: null, events: [] };
const dLog = (ev, extra) => window.__diag.events.push({ t: Math.round(performance.now()), ev, ...extra });
const origFetch = window.fetch;
window.fetch = function (input, init) {
  const url = typeof input === 'string' ? input : input.url;
  if (!url.includes('/api/')) return origFetch.apply(this, arguments);
  dLog('fetchCall', { url });
  return origFetch.apply(this, arguments).then(res => {
    if (url.includes('/api/playlist') || url.includes('/api/playlists')) dLog('fetchHeadersBack', { url, status: res.status });
    const oj = res.json.bind(res);
    res.json = () => oj().then(j => {
      if (url.includes('/api/playlist') || url.includes('/api/playlists')) dLog('jsonParsed', { url, tracks: j?.tracks?.length });
      return j;
    });
    return res;
  });
};
document.addEventListener('click', e => {
  if (e.target && e.target.closest && e.target.closest('#rowLiked')) {
    window.__diag.tClick = performance.now();
    dLog('likeClickEvent', {});
  }
}, true);
// 如需精确记录 openPlaylist 进出，可在页面加载完成后包装同名全局函数：
const op = window.openPlaylist;
if (typeof op === 'function') {
  window.openPlaylist = function (...args) {
    dLog('openPlaylistEnter', { id: args[0]?.id });
    try { return op.apply(this, args); }
    finally { /* async 函数返回 Promise，首行时刻用 MutationObserver 观察 #listBody .srow 更准确 */ }
  };
}
new MutationObserver(() => {
  const rows = document.querySelectorAll('#listBody .srow');
  if (rows.length && !window.__diag.firstRowLogged) {
    window.__diag.firstRowLogged = true;
    dLog('firstRowDOM', { rows: rows.length });
  }
}).observe(document.documentElement, { childList: true, subtree: true });
```

配合本地 HTTPS mock 服务端已有的 `reqLog`（记录每个请求的 `method`、`url`、`tIn`、`tOut`），导出 `reqLog` 与 `window.__diag` 后，把 `performance.now()` 的 `tClick` 记为 `0` 即得 5.3.2 的精确时间线（本次实测 `jsonParsed #1 tracks:500` 在 `tClick + 1833ms`，第 2 个请求 `jsonParsed` 在 `tClick + 3634ms`，`openPlaylist` 返回渲染完 40 行在 `tClick + 3636ms`）。服务端请求序号 `seq`（如 `#11`/`#12`/`#13`/`#14`）可让浏览器端 `fetch` 事件与服务端 `OPTIONS`/`GET` 一一配对，是看清「哪个 OPTIONS 对应哪个被推迟的 GET」的最有效技巧。

---

### 文档修订与维护说明

- **版本归属（当前最新，2026-12-28 A4 实测）**：本文当前对应 Android **`0.3.2`**（`package.json` 与 `APP_VERSION` 实测；仓库已发版 0.3.2 含 CW 手感修复）。本轮 A4 通知/PlaybackState 稳态去重只改 `MtMediaService.kt`（**926 行 / 41,198 B**），未升版（仍 `0.3.2`）、未 git 写操作、未推送、未发版；机制见 §2.7.6，本机无 Kotlin 工具链未编译/未真机验证 `[U]`，patch 7 marker 自检程序化复跑全过。下方 2026-12-27 与 r5 版本归属为历史口径存档。
- **版本归属（2026-12-27 实测，CW 历史口径）**：本文当前对应 Android **`0.3.0` 工作区代码基线**（五处版本号全部仍为 `0.3.0` 未升版：`package.json`、`package-lock.json`、`src-tauri/Cargo.toml`、`src-tauri/tauri.conf.json`、`public/index.html` 关于框与 `APP_VERSION='0.3.0'`）。当前工作区包含横屏适配、Click Wheel 模式（仅 APK/ipa）及 **2026-12-27 WorkBuddy「Click Wheel 审查结论 B」2 必修 + 4 建议返修**：`public/index.html` 为 **5,070 行 / 262,627 B**（`ReadAllLines` 口径），mtime **`2026-12-27 20:22:59.914`**，SHA-256 `2F1E1370902FBF4EB77559CCBC9A361208C4E74E30599A30B7CCFD688DE67279`。返修内容：① 必修 1——CW 可视期包装 `window.step` 直接 `stepNow(delta)`，使 `audio.onended`、外部 `step`、原生媒体键、MediaSession 等全部立即切歌并走 CW 560ms 封面转场，不再进 1140ms `SWITCH` 隐藏锁，播放键不被 `:2039` 守卫吞；② 必修 2——`cwEnterMode()` 入口（`:4768–4770`）对在飞 `SWITCH` 调 `SWITCH.onHide()` 同步落位目标歌并立即起播，`current` 在 CW 出现前即已确定，杜绝 1.14s 后静默二次换歌与播放键无响应；③ 建议 1（仅 APK）——补 `html.android.app-hidden` 下 `#cwRoot` 隐藏与 `#cwScreen/#cwWheel/#cwCenter` 去 backdrop-filter、`.cwAnimTile` 去 `will-change`（CSS `:514–516`）；④ 建议 2——包装 `window.lyricLoopActive` 在 CW 可视期返回 `false` 并在 `cwFrame` 内 `stopLyricLoop()` 兜底，杜绝 `renderLyric→startLyricLoop` 重启普通逐字 rAF 造成双 rAF；⑤ 建议 3——新增 `cwSyncMainNowPlayingSub()` 并在 `cwSlowSync` 每轮调用，主菜单「正在播放」副标题随外部切歌即时刷新；⑥ 建议 4——`#cwCoverImg` `alt=""` 且 `cwSetMainCover` 无封面时隐藏 `img`（不再露 alt「专辑封面」）。另将 `:512` 舞台隐藏 CSS 收窄为 `:not(.cw-suspend)`，保证搜索挂起时普通 `SWITCH` 舞台正常显示。验证：两端各自 16 组 CW 测试 + 2 组普通模式基线逐项对照共 **34/34 通过**（新增 G15/G16 覆盖上述全部场景并实测原 bug 现象消失），0 页面错误；未升版、未 git 写操作、未推送、未发版，未在真机打 APK/ipa 验证。
- **版本归属（r5 当轮历史口径存档，当前口径见上方首条）**：本文当时对应 Android **`0.2.7` 工作区代码基线**（五处版本号全部仍为 `0.2.7` 未升版：`package.json`、`package-lock.json` 顶层与包项、`src-tauri/Cargo.toml`、`src-tauri/tauri.conf.json`、`public/index.html` 关于框与 `APP_VERSION`；当前工作区代码最大 mtime 基线为 **`2026-12-24 06:51:11.282`**，对应 `public/index.html` **3,571 行 / 188,031 B**，`ReadAllLines` 口径）。本文最新一轮同步对应 **WorkBuddy 在四审（05:29–05:33，结论 B）之后继续给出的第五轮复审结论 B「还有问题（无阻塞必须修，剩 2 项中风险建议 + 1 项测试断言加固）」**——2 项中风险建议为「建议 1：错误态切歌动画期间桥 `play`/`toggle` 中止 `SWITCH` 并重播旧歌 A」与「建议 2：`audio.onerror` 自动跳下一首分支及 `playSong` `.catch` 未清理坏 URL 缓存」，1 项断言加固为「URL 请求次数断言收紧为 `=== 1` 并为 E5 恢复终态补 `readyState===4` / `notifOngoing` 断言」（本修订版简称 **r5**；五审起止时钟时间未在转述中给出，仅 WorkBuddy 自报用时 2m42s、自报消耗 7.97 积分，本文不臆造起止时刻）。前序 r3、r4 审查记录分别原样保留在 §4.11、§4.12 与变更记录第 4、5 条备查，本轮 r5 完整档案见新增 **§4.13**。
- **文档边界遵守声明（r5 当轮历史口径存档，本轮边界见开头「本轮边界声明」）**：本文首版为首版新增文件（`docs/android-playback-focus-and-liked-cache.md`）。**本轮（五轮审查返修 r5）严格在授权与 Muse 拍板范围内，只修改了仓库内 1 个代码文件**（`public/index.html`，`3,568→3,571` 行净增 3 行，`187,541→188,031 B`）——`MtMediaService.kt`（897 行 / 39,070 B）、`MainActivity.kt`（101 行 / 3,912 B）、`patch-android.mjs`（209 行 / 9,139 B）及 `.github/workflows/build-android.yml` **本轮一字未改**——并原地同步更新本活文档（其中 §4.10–§4.12 历史审查档案与 r4 原稿逐字节一致、原 5 条变更记录逐字节保留）；所有测试脚本、测试 JSON 与日志均存放在 `%TEMP%` 下，**未新增任何仓库文件**。全程未升版本号（仍为 `0.2.7`）、未执行任何 `git add`/`commit`/`push`/`checkout`/`restore`/`reset`、未改 git 暂存区、未发版、未触碰 `.signing` 或登录 cookie；其他三个端的仓库目录未做任何写入。
- **后续更新建议**：若后续在小米 12S 真机或其他设备上完成了 `logcat` 来电续播/第 4 秒/15s 重试回归，或网页仓加了 `Access-Control-Max-Age`、突破了 500 首上限，请直接在本文对应章节更新或追加**带日期与证据等级的新小节**（标注 `[S]/[E]/[U]`），并更新相关行号与限制说明，让这份文档持续作为 Android 播放与列表链路的权威参考。
- **活文档规矩（2026-12-24 作者拍板，已写入 Android 仓 `AGENTS.md`）**：凡改动播放底层（音频焦点、MediaSession、前台服务、切歌动画锁、歌单缓存）的任务，交付时必须同步更新本文对应章节，更新开头代码基线版本，并在下方变更记录加一条（日期、改动者、改了哪章、对应版本）；报告里写明更新了哪几节。审查播放底层改动时顺带核对本文与代码一致性。

### 变更记录

| 日期 | 改动者 | 内容 | 对应版本 |
| --- | --- | --- | --- |
| 2026-12-24 | 豆包（Kimi K3.2 Flash） | 首版：播放链路全图、AOSP/Chromium 源码发现、Bug #1/#2 完整档案、排查 SOP | 0.2.7 基线 |
| 2026-12-24 | Muse | 追加活文档规矩与本变更记录表 | 0.2.7 基线 |
| 2026-12-24 | 豆包 | 按 WorkBuddy 二轮审查（3 必修 + 建议 a–e）同步返修：更新 0.1–0.4 基线与 TL;DR、2.1–2.7（前端 pause/切歌锁/nativeExplicitPause 上报、原生焦点已退干净复核、MediaSession 与生命周期、喜欢列表缓存代次）、4.7–4.9 并新增 4.10（建议 a–e 裁定、必修 2 外部焦点保持前台≤15min + enterForeground Boolean + 15s 重试收停设计、必修 3 三层防僵尸、重跑后 T1–T5/M1–M6/N1–N9 定稿结果与未真机验证声明、patch 双跑幂等与交叉编译铁证）、5.5–5.8（lsSet 布尔返回值与配额重试、plCacheGen 代次、5.5.3 精确行号代码块、5.6 重跑后 pre-r2 vs final-r2 基准、5.7 十三项正确性 T1–T13 与首轮 T11/T13 脚本笔误披露、5.8 十一条踩坑经验）、6.3–6.6（explicitPause 分流 SOP、新行号、防僵尸与 Android 12+ 官方豁免核对、缓存与测试夹具清单）、7.1–7.2（未真机验证清单与设计取舍）、附录 A（官方 FGS 限制专页 URL 与 4 代码文件精确规格）、附录 B（`-r2` 定稿产物、BridgeServer 扩充、compile-all.ps1 三趟编译与 JDK 路径、清理后端口状态）；同步更新开头「代码基线」 | 0.2.7 工作区（待发 0.2.8，未升版） |
| 2026-12-24 | 豆包 | 按 WorkBuddy 04:48 三审（1 必修 + 3 建议）同步返修：① 必修——`syncNativeMedia` `playing` 补 `!audio.error`（`:1291`），新增 `settleNativePlaybackFailure()`（`:1301–1306` 先置 `nativeExplicitPause=true` 再 `pause()` 走 3s 显式降级）并接入 `nativePlayAudio`/`playSong` 无 URL 终态与 `.catch`/`audio.onerror` 终态 5 处调用点，`playBtn.onclick`（`:1830–1831`）/`nativePlayAudio`/`'toggle'` 补 `audio.error` 实现一次点击重试，纠正 §2.6.3「若 error 时」错误论断；② 建议 1——原生 `fgRetryRunnable`（`:218`）非切歌才补发 `play` + 前端 `__mtNativeMedia`（`:1333`）切歌守卫；③ 建议 2——`applyState`（`:451`/`:465`）与 `userPlay`（`:516`）三处补 `mediaSession.isActive` 检查重激活；④ 建议 3——全文「绝不无保护裸播/永远一致」校准为「3s 防抖窗口保留前台 + 降级后恢复被拒 15s 重试窗口内 `fg=false, wl=true` 由 WakeLock 兜底 + 15s 全败后主动 `pause` 收停」。手册更新章节：开头代码基线/指纹/权限边界、0.1–0.3、2.2–2.7（含 2.4 暂停全景补 P7 失败收停、2.5、2.6.3 勘误、2.7 全行号更新）、4.7（落点行号与来电结论）、4.9（更新为晚于 `04:56:26.711` 的 `results-final-r3.json` T1–T5 5/5 与 `results-extra-final-r3.json` M1–M6 6/6）、4.10（标为 r2 历史档案并校准绝对化措辞）、**新增 4.11**（三轮 1 必修 + 3 建议完整档案与 `error-scenarios-r3.json` E1–E4 4/4、`wb-r3-native-results.json` N1–N12 12/12 含 N10–N12）、5.5–5.7（缓存函数全行号按 +11 平移核准、`invalidatePlaylists` 触发点 `:1930`/`:2536`/`:3502`、4 个 `-r3` 基准文件对比表、`liked-correctness-final-r3.json` 单一主脚本一次 13/13 PASS 表与 r2 脚本笔误勘误）、6（相关行号与收停分支行号）、7.1–7.2（已验证清单全 r3 化、新增失败场景与 MediaSession 复用 `[U]` 真机项、7.2.4/7.2.5 完整时间轴与准确措辞、权限归属改为须陛下授权）、附录 A.5（四文件精确规格）、附录 B（B.1.1/B.1.2/B.2.1 全部 r3 产物规格、桩接口、三趟编译与交叉编译铁证、patch 脚本硬编码字段诚实披露、复跑端口 18930–18933 说明）及本维护说明（原 3 条记录与活文档规矩行原样保留） | 0.2.7 工作区（未升版，未提交，未推送） |
| 2026-12-24 | 豆包 | 按 WorkBuddy 05:29–05:33 四审复审 B（1 必修 + 2 建议）同步返修：① 必修——nativePlayAudio 最前（:1309–1318）对 audio.error 先删 songUrlCache 当前曲当前音质条目（:1314，避开 4min TTL）再走 playSong(current)（:1315）卸载清源重取 URL，无 current 兜底 settle（:1316），三入口（播放键 :1841、原生 play :1343、toggle :1347）统一生效；② 建议 1 与建议 2——E3 拆为 E3a 真实 404 根因探针、E3b 真实 404 无替身一次点击重试（硬断言 clickCountFromDom=1）与 E5 桥 play/toggle 恢复，r3 E3 定性校准为「状态组合仿真」（原样存档于 §4.11），更新 §0 基线指纹与 TL;DR、§2.2–§2.6（nativePlayAudio/playSong/播放键/onerror 代码与行号）、§4.3 注、§4.7（调用点 7 行 8 表达式）、§4.9（r4 T/M 数据）、新增 §4.12（四轮专章：根因与修法、真实 404 探针与 E 系列 6/6、N1–N12 12/12、回归矩阵与 [U] 边界）、§5.5–§5.7（r4 缓存行号与 3382 行号、§5.6 r4 基准与 mtime、§5.7 r4 正确性 13/13 及首轮并行负载 12/13 诚实披露）、§6 SOP 全部残留旧行号与 r4 复跑脚本端口、§7.1/§7.2 验证清单与残留坏源重试链路、附录 A.5/B.1/B.2 及本维护说明 | 0.2.7 工作区（未升版，未提交，未推送） |
| 2026-12-24 | 豆包 | 按 WorkBuddy 五轮复审结论 B（无阻塞必修，2 项中风险建议 + 1 项断言加固）同步返修：① 建议 1——`nativePlayAudio` 的 `audio.error` 分支首行 `:1313` 加 `SWITCH.running()` 守卫（仅作用于 error 分支，不改变正常无 error 切歌动画期桥行为；`#playBtn` 守卫在 `:1838`），防止错误态切歌动画期间桥 play/toggle 走 `playSong(current)` 触发 `SWITCH.abort()` 吞掉切歌并重播旧歌 A；② 建议 2——失败当下提前清坏 URL 缓存：`playSong` `.catch` 于 `:1483` 用闭包 `key`（`:1462`）在 `settle` 前删本次失败缓存，`audio.onerror` 于 `:1982`（注释 `:1981`）在 `failStreak++` 与 `step(1)` 改写 `current` 之前按当时 `current.id` 与 `currentQuality()` 删失败曲缓存（同时覆盖自动下一首与终态收停），点击处 `:1315` 保留为幂等兜底；③ 建议 3——测试脚本无 E3c 命名用例，将实际所在的 E3b/E5 共 3 处 URL 请求次数断言由 `>=1` 收紧为 `===1` 并为 E5 两段恢复补 `readyState===4` 与 `notifOngoing===true` 断言；E3b 因提前清缓存将点击前缓存断言更新为 `cacheUrlBeforeClick === null`。新增回归 E6–E9，重跑 E 系列 10/10、N1–N12 12/12、T1–T5 5/5、喜欢正确性独跑 13/13（T1 77ms）与 2 个内联脚本 0 语法错，产物 mtime 均晚于 `06:51:11.282`；如实披露测试夹具缺陷与 10 并发过载失败存档（不作证据），M1–M6 与喜欢性能基准未在 r5 重跑并标明 r4 基线；同步更新头部边界声明、§0、§2.2.4–§2.6.3、§4.7、§4.9、新增 §4.13、§5.6、§5.7、§6.6、§7.1、§7.2、附录 A.5、附录 B 与文末说明 | 0.2.7 基线 |
| 2026-12-24 | Muse | 作者拍板升版 `0.3.0` 推送发版：五处版本号 0.2.7→0.3.0，更新本文开头代码基线说明；代码内容与 r5 定稿一致，未改播放逻辑 | 0.3.0 |
| 2026-12-27 | 豆包 | Click Wheel 模式上线（仅 APK/ipa，工作区增量挂载）后按 WorkBuddy「Click Wheel 审查结论 B」返修（2 必修 + 4 建议全修，无弃修项）并同步本活文档：① 必修 1——`cwInstallGlobalHooks` 包装 `window.step` 在 `cwVisuallyOn()` 时直接 `stepNow(delta)`（保留 `opts.haptic` 与非可视期 `origStep` 回退），`audio.onended`/外部 `step`/原生媒体键/MediaSession 切歌不再走 1140ms `SWITCH` 隐藏锁、播放键 `:2039` 守卫不被误触发，视觉统一由 `cwSlowSync` + 560ms `cwPlayCoverTransition` 接管；② 必修 2——`cwEnterMode` 首行对 `SWITCH.running()` 调 `SWITCH.onHide()`（同步 `finish→done→playSong` 落位目标歌）并 `cwSyncNpAll` 预同步 `cwSeenSongKey`，消除 1.14s 后静默换歌与播放键无响应；③ 建议 1——补 `html.android.app-hidden` 下 CW 层 `visibility:hidden`、三处 `backdrop-filter:none` 与 `.cwAnimTile` `will-change:auto`；④ 建议 2——包装 `window.lyricLoopActive` + `cwFrame` 内 `stopLyricLoop()` 兜底消除 CW 双 rAF；⑤ 建议 3——`cwSyncMainNowPlayingSub` 同步主菜单「正在播放」副标题；⑥ 建议 4——`#cwCoverImg` `alt=""` 与空封面 `visibility:hidden`；另将 `#switchStage` 隐藏 CSS 收窄为 `:not(.cw-suspend)` 保证搜索挂起时普通舞台可见。**本次更新本手册的节**：开头「代码基线 / 本基线文件指纹 / 行号约定 / 本轮边界声明 / 三仓规矩变更提示」、§0.3 第 7 条（Vercel 网页改由 Windows 仓部署）、§0.4.1（三仓隔离与当前 `0.3.0` 版本号）、§2.5.1（`SWITCH`/`step` 现行行号与 `window.step` 包装）、§2.5.2（`playBtn` 现行行号与 CW 播放键守卫关系）、§2.5.3（后台释放现行行号 + CW `app-hidden` 释放规则与 CW `visibilitychange`）、**新增 §2.5.4**（CW 与 `SWITCH`/`step`/`lyricLoopActive` 协同专节，含切入在飞锁取舍、搜索挂起回退、双 rAF 拦截）、§2.6 行号口径说明与 §2.6.3（`audio.onended`/`onerror` 现行行号 + CW 下 `onended` 即时切与 `nativeTrackTransition` 保持说明）、附录 A.5（`public/index.html` 规格、只读参考路径迁往 Windows 仓说明、本轮改动范围声明）、文末维护说明版本归属与边界口径及本变更记录行；§4.7–§4.13、§5.x、§7 历史轮次行号与数值保留原存档未篡改。验证：两端 CW 套件 G01–G16 + 普通模式基线对照合计 34/34 PASS，0 页面错误。未升版本号、未 `git add`/`commit`/`push`、未发版、未碰 Kotlin/音频焦点/`.signing` | 0.3.0（未升版，未提交，未推送） |
| 2026-12-28 | 豆包 | TIER A 性能优化 **A4**（安卓媒体通知 / PlaybackState 稳态去重，动播放底层）：`MtMediaService.kt` **897→926 行 / 39,070→41,198 B**——① ② 真起播分支 `:480` 改 `val fgOk = if (isInForeground) true else enterForeground()`，稳态已在前台不重复 `startForeground`；② `refreshMediaSession`（`:696` 起）新增 PlaybackState 锚点去重（`:705` `needPb`），仅播放/暂停/倍速/切歌/位置跳变>1.5s 才 `setPlaybackState`，系统按 speed 锚点外推；③ `refreshNotification`（`:812` 起）内容戳去重（`:819`），title/artist/album/cover/playing/ongoing/artVersion 未变不 `notify`；元数据 `lastMetadataStamp` 去重沿用。**音频焦点 / 3s 降级 / 15min 保持 / 15s 重试 / 媒体键 / `setOngoing` 一字未动**。**本次更新本手册的节**：开头新增「2026-12-28 A4 基线更新」bullet、§2.7 标题指纹（897→926）与行号口径、§2.7.4 状态表 ② 分支与统一收尾两行注记、**新增 §2.7.6**（去重机制专节）、文末维护说明版本归属与本变更记录行；§2.7.2–§2.7.5 其余行号为 897 行版历史锚点（`:181` 后 +7、两 refresh 函数内部另增行），§4.x/§5.x 历史档案原样保留。验证：`patch-android.mjs` 7 marker 自检程序化复跑全过 + 括号 229/229·圆括号 595/595 配平；**本机无 Kotlin 工具链未编译、未真机验证通知刷新频率，标 `[U]`**。未升版本号（仍 `0.3.2`）、未 git 写操作、未推送、未发版、未碰 `.signing`/cookie/音频焦点 | 0.3.2（未升版，未提交，未推送） |
| 2026-12-28 | 豆包 | 全面扫 Bug（三端同步；Android 侧仅歌单列表缓存写回竞态，非播放主链）：① `refreshAccountState()` 补 `plCacheGen` 代次校验（:3665/:3667），旧代次 `/api/playlists` 慢响应不再写回；② `paintAccount()` 未登录时复位登录按钮文案（:3661）；③ 三端同修：`api/hot.js`/`server/index.js` 的 `refresh=1` 强制刷新被 15s 缓存短路、`api/search.js` 失败响应改 `no-store` 不交 CDN 缓存、`lib/netease.js` 上游 fetch 10s 超时（Android/iOS 与 Windows 对齐）；未升版（仍 0.3.2）、未提交/推送 | 0.3.2 |
| 2026-12-29 | 豆包 | APK 0.3.5 真机切歌闪黑修复（切歌动画背景/文字时序，仅改 `public/index.html`）：① `@keyframes swapin`（`:88`）改 `opacity:1` 起步，标题/歌手与封面同帧落位；② `html.android #bg2{background-color:transparent}`（`:493`）不再露 `#141014` 深色底；③ `setBg`（`:1313–1399`）Android 分支 2 帧 `opacity:0.02` 预热 + `0.02→1` 淡入 + `onfinish` 铺 `#bg`、`#bg2` 0.999 staged reveal 200ms 后收回（`bgReveal` 定时器，入口 `:1321` 清理）；④ `SWITCH` tick（`:1946–1950`）恢复 `bg0:330/bg:640`、`finish()`（`:1887`）兜底 `dur:T.bg`；⑤ `enterBackgroundRelease`（`:2983`）清 `bgReveal`。**本次更新本手册的节**：开头「基线更新（2026-12-29）」、§2.5.1 末尾新增「2026-12-29 切歌闪黑修复」小节、本变更记录行。验证：语法检查通过、headless Edge 探针标题同帧 `opacity=1`、背景亮度无暗谷、`cdp7.cjs` 21/21 PASS；**未在小米 12S 真机验证 64px 模糊栅格时序与亮度均值，标 `[U]`**。未升版（仍 0.3.5）、未提交/推送/发版 | 0.3.5（未升版，未提交，未推送） |
