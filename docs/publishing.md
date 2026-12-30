# 发布流程

## 1. 版本号

`app/build.gradle.kts` 里的 `versionCode` / `versionName` 与 `app/src/main/.../BuildConfig` 保持递增。

## 2. 构建

```bash
export JAVA_HOME=/path/to/jdk-21
./gradlew :app:assembleDebug :app:assembleRelease
```

产物：

```
app/build/outputs/apk/debug/Glacier-debug.apk
app/build/outputs/apk/release/Glacier-release.apk
```

Release 签名来自仓库根目录的 `signing.properties`（含 storeFile / storePassword / keyAlias / keyPassword），
该文件与 `keystore/` 已被 `.gitignore` 排除，**不要提交**。丢失密钥将无法覆盖升级已发布的版本。

## 3. 校验

```bash
apksigner verify --print-certs app/build/outputs/apk/release/Glacier-release.apk
sha256sum app/build/outputs/apk/release/Glacier-release.apk
```

## 4. 推送源码

优先直接 `git push`。若本机到 `github.com` 的连接被拦截（`Recv failure: Connection was reset`、
`Failed to connect to github.com:443`，此时 `api.github.com` 往往仍可用），改用 Git Data API：

```bash
python tools/push.py . Ayang233/Glacier /path/to/gh      # 需要 gh
python tools/push_api.py . Ayang233/Glacier main         # 无 gh：直接 urllib + token
```

`tools/push_api.py` 是 1.4.0 起补的免 gh 版本：token 取 `GITHUB_TOKEN` 或 git credential
manager 里记住的 github.com 凭据，把本地提交的 author/committer（含 ISO 时间）原样带上，
**远端生成的提交 SHA 与本地一致**，推完不需要再 `git fetch` 对齐引用。

两个脚本都用 Git Data API 的 `base_tree`，**只上传相对远端最新树发生变化的文件**，
一次 4 文件的文档提交通常 3~5 秒完成。`tools/publish.py` 是早期的全量版（每提交重传整棵树），
只在需要从空仓库初始化或修复异常状态时使用。

脚本按 tree sha 判断哪些提交已存在于远端，因此本地与远端 SHA 不同也能增量推送；
首次经 API 推送会重建提交 SHA（内容一致），之后 `git fetch` 再决定是否对齐本地引用。

## 5. 发 Release

标准流程（GitHub CLI）：

```bash
gh release create v1.1.0 \
  app/build/outputs/apk/release/Glacier-release.apk \
  SHA256SUMS.txt \
  --title "Glacier 1.1.0" \
  --notes-file docs/release-notes/1.1.0.md \
  --target main
```

**本机记录（1.1.0 发布时）**：`tools/gh/bin/gh.exe`（2.105.0）执行 `gh release create` 曾在本地校验阶段
报 ``no matches found for `v1.1.0` ``，因此当时改用 REST API 直接发布。**1.2.0 发布时 `gh release create`
已可直接使用**，指定 `--target <远端提交 SHA>` 即可（tag 由 gh 创建），无需再手写 REST：

```bash
gh release create v1.2.0 \
  app/build/outputs/apk/release/Glacier-release.apk \
  SHA256SUMS.txt \
  --title "Glacier 1.2.0" \
  --notes-file docs/release-notes/1.2.0.md \
  --target <远端 main 的提交 SHA>
```

本机没有 gh 时（1.4.0 / 1.5.0 发布都是这种状态），用 `tools/release_api.py` 走同一套 REST：

```bash
python tools/release_api.py v1.5.0 <远端 main 的提交 SHA> \
  docs/release-notes/1.5.0.md \
  app/build/outputs/apk/release/Glacier-release.apk SHA256SUMS.txt
```

脚本只碰 `api.github.com` 与 `uploads.github.com`，token 取 `GITHUB_TOKEN` 或 git credential manager
里存好的 github.com 凭据。它打印的 asset `digest` 应与本地 `sha256sum` 一致。

下面的手工脚本版本保留作为备选（`api.github.com` 与 `uploads.github.com` 均放行）：

```powershell
$tok = (gh auth token)
$hdr = @{Authorization="token $tok"; 'User-Agent'='glacier-release'; 'Accept'='application/vnd.github+json'}
$notes = Get-Content docs/release-notes/1.1.0.md -Raw
$body = @{ tag_name='v1.1.0'; target_commitish='main'; name='Glacier 1.1.0'; body=$notes; draft=$false; prerelease=$false } | ConvertTo-Json
$rel = Invoke-RestMethod -Uri 'https://api.github.com/repos/Ayang233/Glacier/releases' -Method Post -Headers $hdr `
  -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($body))

$base = "https://uploads.github.com/repos/Ayang233/Glacier/releases/$($rel.id)/assets"
Invoke-RestMethod -Uri "$base?name=Glacier-release.apk" -Method Post -Headers $hdr `
  -ContentType 'application/vnd.android.package-archive' -InFile app/build/outputs/apk/release/Glacier-release.apk
Invoke-RestMethod -Uri "$base?name=SHA256SUMS.txt" -Method Post -Headers $hdr `
  -ContentType 'text/plain' -InFile SHA256SUMS.txt
```

tag 由 `target_commitish = main` 自动创建，指向远端 main 的最新提交；
发布后必须核对 tag/主分支 SHA、附件大小与下载文件的 SHA-256（见第 6 节）。

## 6. 发布后自查

- Release 页面附件大小与本地一致；
- `SHA256SUMS.txt` 与 APK 匹配；
- 在干净设备上 `adb install` 一次（覆盖安装验证签名链路）。

## 7. 发布记录

| 版本 | 日期 | 远端提交 | Release | 说明 |
|---|---|---|---|---|
| 1.0.0 | 2026-11-19 | 8ef81e9 | v1.0.0 | 首个公开版本 |
| 1.1.0 | 2026-11-19 | 6efc12 | v1.1.0 | MIUIX OS4 结构整改 |
| 1.2.0 | 2026-11-20 | c8d21be | v1.2.0 | R4 体验整改：长按叠层/标签栏/About 动效/滚动与转场/文案 |
| 1.3.0 | 2026-11-20 | 763a269 | v1.3.0 | MIUIX 基线升级 v0.9.5-beta02（渐进模糊/GlassTextField/标题避让） |
| 1.4.0 | 2026-11-22 | 9b8caa9 | v1.4.0 | R6 界面底子重做（官方 inset 契约）+ MIUIX 基线 `44f1d315` |
| 1.5.0 | 2026-11-22 | d45e5a3 | v1.5.0 | R7 交互整改（底栏归属 / 应用页点选 / 动作动画）+ R8 宽屏间距与自定值清查 |
| 1.6.0 | 2026-11-23 | 37d8c9a | v1.6.0 | R9 按压反馈与选中态 + R10 主页/应用页菜单分工 |
| 1.6.1 | 2026-11-25 | c631ef4 | v1.6.1 | R11 基线对齐 `v0.9.5-beta04` + 自造轮子清查 + 冻结交互；R12 长按菜单按选中状态分流 |
| 1.6.2 | 2026-11-25 | 325b523 | v1.6.2 | R13 基线升到 MIUIX main `542463a0` + 长按菜单换官方锚点浮层；R14 浮层宽度/首次动画/横屏侧栏让位收尾 |
| 1.6.3 | 2026-11-25 | a33ea0f | v1.6.3 | R15 底部弹层避开屏幕大 R 角与隐藏手势提示线；R16 设置顺序/预测性返回开关/对称雪花图标/隐藏应用名称；R17 冻结按钮雪花 + 设置页分级；R18 冷启动首帧显示主页应用 |

1.2.0 发布细节：
- 源码经 Git Data API 推送（github.com 直连被拦），远端 main 树与本地 HEAD 树一致（1620cc3c…）；
- Release 由 gh release create --target c8d21be… 创建，附件 Glacier-release.apk
  （4,287,936 B，sha256:66fea1c4…07b1）与 SHA256SUMS.txt；
- 仓库 Description 与 topics 同步更新；
- 发布前做过覆盖升级测试：线上 1.1.0 → 1.2.0，首页数据保留（见
  docs/verification/miuix-os4-r4/README.md D8）；
- 历史 Release（1.0.0 / 1.1.0）正文未回溯改写。

1.3.0 发布细节：
- 源码经 Git Data API 推送（github.com 直连不可用），远端 main = 763a269（API 重写了提交 SHA），
  远端树与本地 HEAD 树一致（bd92ca71…）；
- Release 由 `gh release create --target 763a269…` 创建，附件 Glacier-release.apk
  （4,369,372 B，sha256:bee840fd…75eb）与 SHA256SUMS.txt；
- 基线见仓库根目录 `MIUIX_BASELINE.md`（MIUIX `66248bac` / `v0.9.5-beta02`）；
- 发布前做过覆盖升级测试：线上 1.2.0 → 1.3.0，同签名覆盖安装成功、版本号 1.3.0、数据保留；
- 本轮新增 `.github` 之外的 CI 方案记录在 `MIUIX_BASELINE.md` §9.1（token 缺 `workflow` scope，
  含 workflow 的树会被 Git Data API 拒绝为 404）。

1.4.0 发布细节：
- 源码经 Git Data API 推送（`git push` 仍报 `RPC failed; curl 55 Send failure: Connection was reset`）。
  本轮新增免 gh 的 `tools/push_api.py`，两个提交的 **SHA 与本地完全一致**
  （`c89212a` / `9b8caa9`），远端 main = `9b8caa9`，无需事后对齐引用；
- 本机没有 `gh`，Release 由 REST 创建：`POST /releases`（`tag_name=v1.4.0`、
  `target_commitish=9b8caa9`）+ `uploads.github.com` 上传附件；
  tag `v1.4.0` → `9b8caa9`；
- 附件：`Glacier-release.apk` 4,418,528 B（sha256 `38a613da…e53d`）、`SHA256SUMS.txt`；
  API 返回的 asset `digest` 与本地 `sha256sum` 一致；
- 覆盖升级实测：从线上 v1.3.0 的 release APK（`bee840fd…75eb`）`adb install -r` 到 1.4.0，
  同签名覆盖成功，`versionCode 4 → 5`、`versionName 1.3.0 → 1.4.0`，启动无 crash；
- 基线见 `MIUIX_BASELINE.md`（MIUIX `44f1d315` / `v0.9.5-beta03` + 18）。

1.5.0 发布细节：
- 源码用 `tools/push_api.py` 推送，6 个提交的 SHA 与本地完全一致，远端 main = `d45e5a3`；
- Release 由 `tools/release_api.py` 创建（本机仍无 gh）：`POST /releases`（`tag_name=v1.5.0`、
  `target_commitish=d45e5a3`）+ `uploads.github.com` 上传附件，tag `v1.5.0` → `d45e5a3`；
- 附件：`Glacier-release.apk` 4,434,912 B（sha256 `6b8b90c7…e13c`）、`SHA256SUMS.txt`（172 B）；
  API 返回的 asset `digest` 与本地一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：从已装的 1.4.0 release 包 `adb install -r` 到 1.5.0，
  同签名覆盖成功，`versionCode 5 → 6`、`versionName 1.4.0 → 1.5.0`，启动无 crash；
- README 同步重写了交互说明与 Glass 结构（底栏现在装在一级页里）。

1.6.0 发布细节：
- 源码用 `tools/push_api.py` 推送，6 个提交的 SHA 与本地完全一致（R9 / R10 三轮交互改动），
  远端 main = `37d8c9a`；
- Release 由 `tools/release_api.py` 创建：tag `v1.6.0` → `37d8c9a`；
- 附件：`Glacier-release.apk` 4,452,792 B（sha256 `f7560506…51ce`）、`SHA256SUMS.txt`（86 B）；
  API 返回的 asset `digest` 与本地 `sha256sum` 一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器上从已装的 1.5.0 release 包 `adb install -r` 到 1.6.0，
  同签名覆盖成功，`versionCode 6 → 7`、`versionName 1.5.0 → 1.6.0`，启动无 crash；
- README 重写，并补了 `docs/screenshots/` 下 6 张 1.6.0 实拍（主页 / 应用页 / 多选 / 两个菜单 / 关于）。

1.6.1 发布细节：
- 源码用 `tools/push_api.py` 推送（`git ls-remote` 仍报 `schannel: server closed abruptly`），
  3 个提交的 SHA 与本地完全一致，远端 main = `c631ef4`；
- Release 由 `tools/release_api.py` 创建：tag `v1.6.1` → `c631ef4`；
- 附件：`Glacier-release.apk` 4,520,712 B（sha256 `b377aecc…6b9b`）、`SHA256SUMS.txt`（86 B）；
  API 返回的 asset `digest` 与本地 `sha256sum` 一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器上从已装的 1.6.0 release 包 `adb install -r` 到 1.6.1，
  同签名覆盖成功，`versionCode 7 → 8`、`versionName 1.6.0 → 1.6.1`，启动无 crash；
- 已知未交付项：锚点浮层（`GlassTransformPopup`）在无硬件 `RenderEffect` 支持的环境会崩在
  RenderThread，本版未启用，长按菜单仍是底部弹层（见 `docs/audit/miuix-os4-r12-audit.md` §3）。

1.6.2 发布细节：
- 源码 `git push` 直连成功（github.com:443 连接不稳，`ls-remote` 重试到第 5 次才通；push 首次即成功），
  3 个提交（`ecd2bfe` R13 / `ef48b42` R14 / `325b523` 发版）推上去，远端 main = `325b523`；
- Release 由 `gh release create v1.6.2 --target 325b5239…` 创建：tag `v1.6.2` → `325b523`，
  与远端 main 一致；注意 `--target` 传短 SHA 会被 API 拒为 `target_commitish is invalid`，必须给完整 SHA；
- 附件：`Glacier-release.apk` 4,569,869 B（sha256 `238d310d…ddbc`）、`SHA256SUMS.txt`（86 B）；
  重新下载线上附件核对 sha256 一致，API 返回的 asset `digest` 也一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器上从已装的 1.6.1 release 包 `adb install -r` 到 1.6.2，
  同签名覆盖成功，`versionCode 8 → 9`、`versionName 1.6.1 → 1.6.2`，启动无 crash；
- 本轮首次启用 `GlassTransformPopup`：需要硬件 `RenderEffect`，验证在接宿主 GPU 的模拟器上完成，
  软渲染环境仍会崩（原因见 `docs/audit/miuix-os4-r13-audit.md`、`docs/audit/miuix-os4-r14-audit.md`）。

1.6.3 发布细节：
- 源码 `git push` 直连成功（github.com:443 前 4 次连接被重置，第 6 次推上），
  远端 main = `a33ea0f`（包含 R15–R18 与发版提交）；
- Release 由 `gh release create v1.6.3 <apk> SHA256SUMS.txt --target a33ea0fb25ff…` 创建：
  tag `v1.6.3` → `a33ea0f`，与远端 main 一致（`--target` 仍必须给完整 SHA）；
- 附件：`Glacier-release.apk` 4,575,177 B（sha256 `9f9bdff5…e51e`）、`SHA256SUMS.txt`（86 B）；
  重新下载线上附件核对 sha256 一致，API 返回的 asset `digest` 也一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器上从已装的 1.6.2（versionCode 9）`adb install -r` 到 1.6.3（versionCode 10），
  同签名覆盖成功、启动无 crash；冷启动首帧直接显示主页应用（R18），冻结 FAB 为雪花（R17）；
- 本轮重点：隐藏手势提示线的设备底部弹层不再被屏幕圆角裁掉（R15）、设置页改为一级入口 + 二级页（R17）、
  预测性返回开关与隐藏应用名称（R16）。

1.7.1 发布细节：
- 本地提交 `bf0d264`（18 files，含 R22/R23 审计、1.7.1 release notes、版本号 13/1.7.1）；
  直连 `git push` 超时被拦（github.com:443 连不上），`tools/push_api.py` 回显
  `remote bf0d26404b` / `already up to date`，远端 main = `bf0d264`；
- Release 由 `tools/release_api.py v1.7.1 bf0d264… docs/release-notes/1.7.1.md <apk> SHA256SUMS.txt`
  创建：tag `v1.7.1` → `bf0d264`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.7.1
- 附件：`Glacier-release.apk` 4,604,789 B（sha256 `d533e68c…e437b`，API asset digest 一致）、
  `SHA256SUMS.txt` 87 B（sha256 `481a84f7…36c2`）；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器上从 1.7.0（versionCode 12）`adb install -r` 到 1.7.1（versionCode 13），
  同签名覆盖成功、启动无 crash，`versionName=1.7.1`；
- 本轮重点（R22/R23）：关闭预测性返回后不再闪系统窗口预览；开关切换不再 `recreate()`
  Activity（避免整窗空白帧），改为只写偏好 + 提示重启生效；页面转场固定官方
  `NavTransitions.MiuixDefault`，一级页补返回权。

1.7.0 发布细节：
- 本地提交 `6dc75cc`（30 files，含 R21 审计、验收截图、1.7.0 release notes）；
  直连 `git push` 仍被拦（github.com:443 连不上），改用 `tools/push_api.py` 增量推送，
  远端 main = `6dc75cc`，与本地 HEAD 一致（脚本回显 "sha 与本地一致"）；
- Release 由 `tools/release_api.py v1.7.0 6dc75cc… docs/release-notes/1.7.0.md <apk> SHA256SUMS.txt` 创建：
  tag `v1.7.0` → `6dc75cc`，draft=false、prerelease=false；
- 附件：`Glacier-release.apk` 4,604,233 B（sha256 `61831671…d6d4`）、`SHA256SUMS.txt`（87 B）；
- 覆盖升级实测：模拟器上从 1.6.4（versionCode 11）`adb install -r` 到 1.7.0（versionCode 12），
  同签名覆盖成功、启动无 crash；主页/应用页/关于页/预测性返回/冻结启动均通过；
- 本轮重点：MIUIX 基线升到 `e7c108ee`（AGP 9.5.3）、底部弹层显式开启 `progressiveBlur`、
  标签 >4 用 `GlassScrollableTabRow`；冻结应用点按立即启动；应用页删除「· 不在主页」；
  预测性返回照 InstallerX 重做（manifest 常开 + 只切 predictivePop，删除 HiddenApiBypass/recreate）；
  关于页去小标题与重复行。
- 发布脚本修复：`release_api.py` 在 Windows 下把路径反斜杠当成文件名，附件被传成
  `app.build.outputs.apk.release.Glacier-release.apk`；已删除该附件、按正确文件名重传，
  并在脚本里统一 `path.replace("\\", "/")` 取 basename。

1.6.4 发布细节：
- 源码 `git push` 直连再次被拦（github.com:443 连续 8 次 timeout / reset），改用 `tools/push_api.py`
  增量推送：R19/R20 修复提交与发版提交共 3 个，远端 main = `4aec46b`，与本地 HEAD 一致；
- Release 由 `gh release create v1.6.4 <apk> SHA256SUMS.txt --target 4aec46bef561…` 创建：
  tag `v1.6.4` → `4aec46b`（`--target` 仍必须给完整 SHA）；
- 附件：`Glacier-release.apk` 4,575,173 B（sha256 `70ac5fe9…f6e7`）、`SHA256SUMS.txt`（85 B）；
  重新下载线上附件核对 sha256 一致，API 返回的 asset `digest` 也一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器上从已装的 1.6.3（versionCode 10）`adb install -r` 到 1.6.4（versionCode 11），
  同签名覆盖成功、启动无 crash、主页应用与图标正常；
- 本轮重点：冻结状态随首帧一起到位（R19）、预测性返回开关不再闪（R20，真机录屏逐帧定位到
  「重建后首帧 WindowInsets 未下发」）、设置 dependent-option 行改用官方 enter/exit（R20）。
- 待真机确认：R20 的首帧闪烁修复在模拟器上复现不出（模拟器首帧 inset 已就绪）。

1.7.2 发布细节：
- 本地提交 `7f52905`（17 files，含 R24/R25 审计、验收截图、1.7.2 release notes、版本号 14/1.7.2）；
  直连 `git push` 被拦（github.com:443 连不上），`tools/push_api.py` 增量推送，
  远端 main = `7f52905`，脚本回显 "sha 与本地一致"；
- Release 由 `tools/release_api.py v1.7.2 7f52905… docs/release-notes/1.7.2.md <apk> SHA256SUMS.txt`
  创建：tag `v1.7.2` → `7f52905`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.7.2
- 附件：`Glacier-release.apk` 4,604,785 B（sha256 `da141740…c4af`，API asset digest 一致）、
  `SHA256SUMS.txt` 87 B（sha256 `0036e08b…6c9f`）；通过 API 下载两个附件复核 sha256 一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器上从 1.7.1（versionCode 13）`adb install -r` 到 1.7.2（versionCode 14），
  同签名覆盖成功、启动无 crash，`versionName=1.7.2`；
- 本轮重点（R24/R25）：关于页上下滑对齐 MIUIX AboutPage（背景/品牌固定、列表真实滚动、
  品牌淡出与顶栏标题由滚动进度驱动）；关闭玻璃后非玻璃顶栏按官方 `AdaptiveTopAppBar`
  把 surface 底色铺到状态栏安全区，上滑不再透出列表内容。

1.8.0 发布细节：
- 本地提交 `1890513`（31 files，含 R26 审计、`docs/verification/miuix-os4-r26/` 验收截图、
  1.8.0 release notes、版本号 15/1.8.0）；直连 `git push` 仍不可用，
  `tools/push_api.py` 增量推送（31 paths / 626.6 KiB），远端 main = `1890513`，
  脚本回显 "sha 与本地一致"；
- Release 由 `tools/release_api.py v1.8.0 1890513… docs/release-notes/1.8.0.md <apk> SHA256SUMS.txt`
  创建：tag `v1.8.0` → `1890513`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.8.0
- 附件：`Glacier-release.apk` 4,573,253 B（sha256 `6d03faaa…412b`，API asset digest 一致）、
  `SHA256SUMS.txt` 86 B（sha256 `1b19cb81…ac6e`）；通过 API 下载两个附件复核 sha256 一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器先装线上下载的 1.7.2（versionCode 14），`adb install -r` 到 1.8.0
  （versionCode 15），同签名覆盖成功、启动无 crash，`versionName=1.8.0`；R8 后顶栏/底栏的
  符号图标与自绘雪花 FAB 均正常渲染（没有被裁空）；
- 本轮重点（R26）：基线升到官方 tag `v0.9.5-rc04`（Kotlin 2.5.0 / CMP 1.13.0 正式版），
  官方删除 `miuix-icons` / `miuix-glass-icons` 合并为 `miuix-icons-symbol`，全项目 26 个图标
  迁到可变符号；底部导航的底部留白交回组件内建 inset、关于页改官方单遍 `Layout` 消首帧跳变、
  雪花统一为填充字形（FAB 30dp / 磁贴 18dp）；顺带修 Android 13 磁贴点击崩溃、lint 4 error 清零。

1.8.1 发布细节：
- 本地提交 `7c7e54f`（8 files：R27 基线记录 + 8 处自造轮子等价替换 + 1.8.1 release notes +
  版本号 16/1.8.1 + SHA256SUMS）；`git push` 直连不可用（沙箱/宿主 git 凭据
  `SEC_E_NO_CREDENTIALS`），`tools/push_api.py` 增量推送（8 paths / 187.9 KiB），
  远端 main = `7c7e54f`，脚本回显 "sha 与本地一致"；
- Release 由 `tools/release_api.py v1.8.1 7c7e54f… docs/release-notes/1.8.1.md <apk> SHA256SUMS.txt`
  创建：tag `v1.8.1` → `7c7e54f`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.8.1
- 附件：`Glacier-release.apk` 4,573,249 B（sha256 `ab54a1bc…14ab`，API asset digest 一致）、
  `SHA256SUMS.txt` 86 B（sha256 `fb456191…0cf5`）；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 本轮重点（R27）：基线从 tag `v0.9.5-rc04` 跟到 main 最新 `d15a2e27`（rc04 + 3，
  只动 docs / example / chore(deps)，库源码零变化）；全项目自造轮子复查后完成 8 处低风险
  等价替换（squircleSurface 品牌容器、CardDefaults.CornerRadius、textStyles.body2、
  folmeSpring 标题淡入、网格圆角 12dp、标签行纵向 token、GlassMotion 显隐动画、
  TopBarActionIcon、GroupCard 去冗余 Column）。

1.9.0 发布细节：
- 本地提交 `8bb964b`（4 files：主页启动路径按压反馈 + 1.9.0 release notes +
  版本号 17/1.9.0 + SHA256SUMS）；`tools/push_api.py` 增量推送（4 paths / 70.4 KiB），
  远端 main = `8bb964b`，脚本回显 "sha 与本地一致"；
- Release 由 `tools/release_api.py v1.9.0 8bb964b… docs/release-notes/1.9.0.md <apk> SHA256SUMS.txt`
  创建：tag `v1.9.0` → `8bb964b`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.9.0
- 附件：`Glacier-release.apk` 4,573,253 B（sha256 `c72f4e7c…ba868`，API asset digest 一致）、
  `SHA256SUMS.txt` 86 B（sha256 `3a2b58ef…9d24a`）；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 方案选型：先在 debug 包里做「按压反馈实验室」页（6 个方案并排 + 模拟耗时 / 模拟失败），
  用户在模拟器上实测后选定 **A+B+C**（触感 + 官方 SinkFeedback 下沉 + HoldDown 保持按下），
  随后落到主页真实启动路径并删除实验室页（源文件移出仓库备份在
  `.workbuddy/removed/PressFeedbackLabScreen.kt`）；
- 实测：模拟器点击主页应用 → `GlacierLaunch` 日志 `startActivity … requested=true in 14ms`，
  无崩溃，按下态正常释放；设置页已无实验室入口。

1.10.0 发布细节：
- 本地提交 `a0da0ec`（29 files：MIUIX 基线 `73b8e854` 文档、R28 七维度审计、16 张验证截图、
  官方组件/token/动效适配、1.10.0 release notes、版本号 18/1.10.0、SHA256SUMS）；
  `git push origin main` 直连成功（`8ebf9b2..a0da0ec`），远端 main = `a0da0ec`，与本地 HEAD 一致；
- Release 由 `tools/release_api.py v1.10.0 a0da0ec… docs/release-notes/1.10.0.md <apk> SHA256SUMS.txt`
  创建：tag `v1.10.0` → `a0da0ec…`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.10.0
- 附件：`Glacier-release.apk` 4,196,191 B（sha256 `bdfb5f11…96e2b`，API asset digest 一致，
  下载复核一致）、`SHA256SUMS.txt` 86 B（sha256 `3fcd28cf…f2a`，下载复核一致）；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器从已装 1.8.0（versionCode 15）`adb install -r` 到 1.10.0（versionCode 18），
  同签名覆盖成功、启动无 crash，`dumpsys package` 显示 `versionName=1.10.0`；
- 本轮重点（R28）：MIUIX 基线升到 main `73b8e854`（`v0.9.5-rc06` + 50），全项目按七维度清查
  自造轮子并替换为官方组件/token/动效；`rememberLayerBackdrop` 迁到 `backgroundColor` 新 API，
  主页网格单元改官方交互 `Card`，底栏接入官方 `maxWidth(items)` / `capsuleMaxWidth`，
  关于页模糊裁切改 `GlassShape + rememberSquircleShape`，只读复选框改 Boolean 重载，
  FAB 显隐改用 `GlassMotion.fadeIn/fadeOut` 与 `scaleIn/scaleOut`；品牌雪花在实机核对官方
  `Frost` / `SnowSnowing` 后保留自绘纯六向雪花。

1.10.1 发布细节：
- 本地提交 `cfcaddd`（10 files：R29 主页网格按压态去整格叠层、`MIUIX_BASELINE.md` 同步、
  `docs/audit/miuix-os4-r29-audit.md`、`docs/verification/r29/` 4 张验证截图、
  1.10.1 release notes、版本号 19/1.10.1、SHA256SUMS）；
  `git push origin main` 直连成功（`e007bde..cfcaddd`），`git ls-remote` 回读远端 main =
  `cfcaddd6cdbbdb6695b8ae8d61ae35ff95e2ff8f`，与本地 HEAD 一致；
- Release 由 `tools/release_api.py v1.10.1 cfcaddd6cdb… docs/release-notes/1.10.1.md <apk> SHA256SUMS.txt`
  创建：tag `v1.10.1` → `cfcaddd6cdb…`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.10.1
  （创建请求返回时 `api.github.com` 出现一次 TLS EOF，发布实际已建立；复查 `releases/tags/v1.10.1`
  确认 release 存在、assets 为空后，按 release id 单独重传两个附件成功）；
- 附件：`Glacier-release.apk` 4,196,187 B（sha256 `24fcdcea…b67158`，API asset digest 一致）、
  `SHA256SUMS.txt` 86 B（sha256 `309f8262…f0310e`，API asset digest 一致）；以
  `Accept: application/octet-stream` 下载两个附件复核，与本地 `sha256sum` 一致；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 本轮重点（R29）：主页网格单元 `showIndication = true → false`，去掉整格 `MiuixIndication` 灰块
  （88×82dp，比 56dp 图标大一圈且不同心），只保留官方 `Card` 的 `Sink` 下沉 + `holdDownState`
  启动保持 + 点击触感，无自建代码；`assembleDebug` / `testDebugUnitTest`（13/13）/ `lintDebug`
  （0 errors）/ `tools/miuix-baseline.sh verify` 通过；模拟器浅/深色按住实测图标 56dp → 约 52.9dp、
  不再出现灰块，长按菜单与点按启动正常；
- 未做项：本轮没有在模拟器做覆盖升级实测（`adb` 调用被宿主权限拦截），release APK 只核对了
  `apksigner verify` 证书、`output-metadata.json` 的 `versionCode 19 / versionName 1.10.1` 与 SHA-256。

1.11.0 发布细节：
- 本地提交 `ebdf886`（22 files：MIUIX 基线 `2cbbe810` 文档与符号迁移、R30 七维度审计、
  `docs/verification/r30/` 15 张验证截图、代码改动 2 个文件、1.11.0 release notes、
  版本号 19/1.10.1 → 20/1.11.0、SHA256SUMS）；`git push origin main` 直连被拦
  （`Recv failure: Connection was reset`），改用 `tools/push_api.py` 增量推送
  （22 paths / 3644.2 KiB），脚本回显 "sha 与本地一致"，远端 main =
  `ebdf886e583bd1566a79833aee5a961776e044cb`，与本地 HEAD 一致（API 回读确认）；
- Release 由 `tools/release_api.py v1.11.0 ebdf886e583b… docs/release-notes/1.11.0.md <apk> SHA256SUMS.txt`
  创建：tag `v1.11.0` → `ebdf886e583b…`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.11.0
- 附件：`Glacier-release.apk` 4,228,956 B（sha256 `a2887882…d1b5`，API asset digest 一致，
  以 `Accept: application/octet-stream` 下载复核一致）、`SHA256SUMS.txt` 86 B
  （sha256 `fbea4a00…8d68`，下载复核一致，内容为 APK 的 sha256）；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器从已装 1.10.0（versionCode 18）`adb install -r` 到 1.11.0（versionCode 20），
  同签名覆盖成功、启动无 crash，`dumpsys package` 显示 `versionName=1.11.0`，
  主页正常渲染（`docs/verification/r30/16-release-1.11.0-home.png`）；
- 本轮重点（R30）：基线升到 main 最新 `2cbbe810`（`v0.9.5-rc07` + 4，24 个提交），迁移 5 个
  重命名符号（`HomeScreen`→`HomeFill`、`Sort1`→`Sort`、`Close1`→`Close`、`Security1`→`SecurityBolt`、
  `Remove1`→`Export`），按官方图标规范拆出 `HomeFill`（导航目的地）/`Home`（菜单动作），
  「从主页移除」改用 `RemoveCircle`；七维度复查未发现新的自造轮子；基于新基线编译并安装官方
  example APK 到模拟器对照；`assembleDebug` / `testDebugUnitTest`（13/13）/ `lintDebug`
  （0 errors）/ `tools/miuix-baseline.sh verify` 通过。

1.12.0 发布细节：
- 本地提交 `8841ab1`（26 files：MIUIX 基线 `14a5fe7c` / `v0.9.5-rc08` 文档、R31 七维度审计、
  `docs/verification/r31/` 16 张验证截图（含官方 example APK 对照与 1.12.0 覆盖安装）、代码改动 4 个文件、
  1.12.0 release notes、版本号 20/1.11.0 → 21/1.12.0、SHA256SUMS）；`git push origin main` 直连成功
  （`4d385c7..8841ab1`），`git ls-remote` 回读远端 main =
  `8841ab1c7bee285503a971ddca0ed44a677d85ae`，与本地 HEAD 一致；
- Release 由 `tools/release_api.py v1.12.0 8841ab1c7bee… docs/release-notes/1.12.0.md <apk> SHA256SUMS.txt`
  创建：tag `v1.12.0` → `8841ab1c7bee…`，draft=false、prerelease=false；
  https://github.com/Ayang233/Glacier/releases/tag/v1.12.0
- 附件：`Glacier-release.apk` 4,212,576 B（sha256 `042beb55…41ea9`，API asset digest 一致，
  以 `Accept: application/octet-stream` 下载复核一致）、`SHA256SUMS.txt` 86 B
  （sha256 `5c4434f0…1607d`，下载复核一致，内容为 APK 的 sha256）；
- 签名证书未变（`CN=Glacier, OU=Release, O=Ayang, C=CN`，证书 sha256 `46b3f848…82cf4`）；
- 覆盖升级实测：模拟器从已装 1.11.0（versionCode 20）`adb install -r` 到 1.12.0（versionCode 21），
  同签名覆盖成功、启动无 crash，`dumpsys package` 显示 `versionName=1.12.0`，
  主页正常渲染（`docs/verification/r31/16-release-1.12.0-home.png`）；
- 本轮重点（R31）：基线升到官方最新 release `v0.9.5-rc08`（`14a5fe7c`，与 main 最新重合，共 12 个提交，
  无破坏性 API 变化）；七维度复查确认 3 处偏差并替换——底栏/侧栏「设置」目的地改用官方填充符号
  `SettingsFill`，`GlassScrollableTabRow` 补 `overScrollHorizontal()` + 组件外 `LocalOverscrollFactory provides null`，
  `searchTop` 对齐官方 `(safeTop: Dp) -> Dp` 契约并用 `GlassNavigationRailDefaults.MinTopInset` 计算折叠胶囊让位；
  基于新基线编译并安装官方 example APK（`Miuix-v1.1.0(1642)-debug.apk`）对照底栏 `SettingsFill`；
  `assembleDebug` / `testDebugUnitTest`（13/13）/ `lintDebug`（0 errors）/ `tools/miuix-baseline.sh verify` 通过。
