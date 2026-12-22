# 更新记录

每次更新都会在这里记录修复内容、成品信息和验证情况；最新记录在最上方。

## 2026-12-22 第十二轮（6.0.10.10）：手机端 Flywheel 实例化着色器编译崩溃

- 提交：`0010522`（`fa移植版：兼容手机端渲染，自动回退 Flywheel 批处理后端`）
- 成品：`create-fabric-6.0.10.10+1.21.1.jar`，14,239,286 字节
- SHA-256：`09DE4E10A160A903657197CF0E5065726ED62F04C28C681040326D0C163DDA17`
- 版本：`6.0.10.9+1.21.1` → `6.0.10.10+1.21.1`
- 用户日志：FCL（Android 17 / arm64 / Mali-G925-Immortalis MC12 / MobileGlues 2.0.1·Dev1）进入世界后崩溃：
  `com.jozufozu.flywheel.core.source.ShaderLoadingException: Could not compile flywheel:block.frag`，栈为 `GlShader.<init> → FragmentCompiler._create → InstancedMaterialGroup.renderAll → InstancingEngine.render`。
- 根因：6.0.10.4 Fabric 移植使用旧 Flywheel 0.9.0 的 GL33 Instanced Arrays 后端，其 GLSL 330 实例化程序在手机 MobileGlues / Mali 翻译层编译失败；旧 Flywheel 的 BatchingEngine 走原版 RenderType，不依赖该自定义着色器。
- 修复：
  - `Backend.chooseEngine`：检测 Android（os.name/os.version 含 android）或手机 GL 包装层（GL_RENDERER/VENDOR/VERSION 含 MobileGlues、GL4ES、Krypton、OpenGL ES、GLES、Simple FPE、SFPEW、ANGLE）；配置为 INSTANCING 时自动改用 BATCHING 并输出日志。显式 `off` 仍生效。
  - `CrumblingRenderer.render`：仅 INSTANCING 后端绘制方块破坏覆盖层，避免其在 batching / 手机模式下单独创建的 InstancingEngine 再次编译 `flywheel:block.frag`。
  - `GlShader`：编译失败时输出 GLSL info log 与源码，便于后续定位。
- 验证（桌面测试客户端 + 隔离服）：用 `-Dos.version=Android-17` 模拟 Android（flywheel.json 仍 INSTANCING）→ 日志出现 `Mobile OpenGL environment detected ... using the Batching backend instead of Instancing for compatibility.`，放置 create:cogwheel×2、create:shaft、create:creative_motor 并正常渲染，无 ShaderLoadingException、无崩溃；桌面正常环境仍用 INSTANCING，无手机回退日志、渲染正常。详见 `测试证据/手机渲染-自动回退Flywheel批处理-修复验证.txt`。

## 2026-12-20 第十一轮（6.0.10.9）：物品保险库拆包失败、蛙港积压整批回滚

- 提交：`83ac327`（`fa移植版：修复物品保险库拆包空槽只收1个与蛙港整批回滚`）
- 成品：`create-fabric-6.0.10.9+1.21.1.jar`，14,238,085 字节
- SHA-256：`82455096528CE45119DB8D13EDC11A761EEE6A3B3735D0207559C3135BA8DC98`
- 版本：`6.0.10.8+1.21.1` → `6.0.10.9+1.21.1`
- 现象：用户存档中蛙港 (215,66,-124) 积压 18 个圆石包裹（共 1618 个圆石），下方打包机 (215,65,-124) 的目标为单格物品保险库 (215,64,-124)（20 格）；保险库为空，包裹却拆不了，`FailedLastExport=1`。
- 根因 1（容量）：捆绑的 `porting_lib_ufo` `ItemStackHandler.getSlotLimit` 直接返回 `getStackInSlot(slot).getMaxStackSize()`；1.21.1 中空 `ItemStack` 的 `getMaxStackSize()` 为 1，导致通过 Fabric Storage API 向空保险库/空背包插入时每个空槽只收 1 个物品（64 圆石只插入 20）。`DefaultUnpackingHandler` 因插入数不等于整组数量而判失败，只有总量 ≤20 的小包裹可能成功，表现为“部分包裹拆不了”。
- 根因 2（整批回滚）：`FrogportBlockEntity.tryPushingToAdjacentInventories` 把整批包裹放在一个事务中，任一包裹失败就 `break` 且不提交，导致前面已经成功拆开的包裹也被回滚；官方是对每个包裹独立推送。
- 修复：
  - `ItemStackHandler.getSlotLimit`：空槽返回 `Item.ABSOLUTE_MAX_STACK_SIZE`，`getStackLimit` 再与物品最大堆叠数取小；非空槽保持原有堆叠上限。保险库及其他基于该处理器的容器恢复正常整组容量。
  - 蛙港推送改为在一个外层事务下为每个包裹开 nested 子事务：成功的包裹逐个提交，失败的保留在蛙港并继续尝试后续包裹，最后 commit 外层并通知方块实体变更；拆包动画回调仍在外层提交后执行。
- 验证（6.0.10.9 隔离服，使用与用户存档相同的 18 个包裹内容/数量）：
  - 单格保险库（20 槽）为空时一次拆入 14 个包裹共 1270 圆石（19 组 64 + 54），蛙港剩 4 个包裹（348 圆石）；清空保险库后剩余 4 个继续拆入，蛙港清空。1270+348=1618，总数守恒、无异常日志。
  - 3 格长物品保险库（60 槽）可一次拆完全部 18 个包裹（LastSummary=1618，蛙港清空）。
  - 回归：单包裹 64 与 9×64 入保险库、箱子满/部分空间重试、双包裹一成一留（不再整批回滚）、盆目标均正常。

## 2026-12-20 第十轮（6.0.10.8）：打包机拆包时嵌套事务崩溃

- 提交：`ba9f619`（`fa移植版：修复打包机拆包嵌套事务崩溃`）
- 成品：`create-fabric-6.0.10.8+1.21.1.jar`，14,237,927 字节
- SHA-256：`498B1E6099DF0D7FC34B08DDE4AC4F64565896863AA1BE70ADFBCA4D17602650`
- 版本：`6.0.10.7+1.21.1` → `6.0.10.8+1.21.1`
- 崩溃报告指认：`java.lang.IllegalStateException: An outer transaction is already active on this thread.`；栈为 `FrogportBlockEntity.tryPushingToAdjacentInventories → PackagerItemHandler.insert → PackagerBlockEntity.unwrapBox → DefaultUnpackingHandler.unpack`。
- 根因：蛙港推包时已开启 Fabric `Transaction` 外层事务，打包机 `unwrapBox` 的模拟拆包中 `DefaultUnpackingHandler.unpack` 又调用 `Transaction.openOuter()`，而 Fabric 禁止同一线程再开 outer 事务；真正的拆包此前还被延迟到 `TransactionSuccessCallback` 的最终提交回调（`OUTER_CLOSING` 阶段同样无法开事务）。此外 `unwrapBox` 模拟失败仍返回 `true`，目标满时会吞掉包裹。
- 修复：`DefaultUnpackingHandler` 与蛙港/打包机/重打包机/库存终端等物流代码改用可重入的 `TransferUtil.getTransaction()`（已有事务则 nested，否则 outer），`TransferUtil.insert` / `clear` / `commit` / `simulate` 同步改为可重入；`unwrapBox` 在当前事务内完成模拟与实际拆包（nested 提交随外层回滚），成功回调只保留动画/状态更新，模拟或实际失败返回 `false`；`PackagerBlock.useItemOn` 合并为一次事务。
- 验证：6.0.10.7 隔离服对“蛙港→打包机→箱子”场景复现同一条崩溃；6.0.10.8 同场景拆包成功（圆石进入箱子、蛙港清空）。另验证目标满/仅部分空间时包裹保留且无部分插入、清空后自动重试成功；两包裹原子回滚（仅 1 格空间时首个包裹的 nested 提交随外层回滚，箱子仍为 63 圆石）；盆目标与 PonderBot 客户端手动右键打包机均正常。详见 `测试证据/打包机-嵌套事务崩溃修复验证.txt`。

## 2026-12-20 第九轮（6.0.10.7）：蛙港把包裹推入打包机时 Mixin 崩溃

- 提交：`00587f8`（`fa移植版：修复打包机拆包时 StateHolderAccessor 缺失崩溃`）
- 成品：`create-fabric-6.0.10.7+1.21.1.jar`，14,237,859 字节
- SHA-256：`B088CE028ADE22793EF20FF2AF35117562E143C51FE776EFC615DB502045B963`
- 版本：`6.0.10.6+1.21.1` → `6.0.10.7+1.21.1`
- 崩溃报告指认：`StateHolderAccessor` 的 Mixin 变换失败；栈为 `FrogportBlockEntity.tryPushingToAdjacentInventories → PackagerBlockEntity.unwrapBox → SimpleRegistryImpl.get`。
- 根因：`StateHolderAccessor` 已存在且被 `SimpleRegistryImpl.get(StateHolder)` 使用，但 Fabric 的 `create.mixins.json` 漏登记；官方配置包含 `accessor.StateHolderAccessor`。打包机拆包查询 `UnpackingHandler.REGISTRY.get(targetState)` 时首次加载该 accessor 导致崩溃。
- 修复：将 `accessor.StateHolderAccessor` 加入 `create.mixins.json` 的 `mixins` 列表。
- 验证：6.0.10.7 隔离服中把带圆石内容物的 `HELLO` 纸箱从蛙港推入下方打包机；4 秒后拆包完成、蛙港库存清空、服务端正常且无异常日志。

## 2026-12-20 第八轮（6.0.10.6）：蛙港不接收链式传送带包裹

- 提交：`7cb03f7`（`fa移植版：修复蛙港不接收链式传送带包裹`）
- 成品：`create-fabric-6.0.10.6+1.21.1.jar`，14,237,853 字节
- SHA-256：`60D23B6416984E2C7F00C4FD54C5A2F7A86EF7E349D02C8E94929D3C07F2614C`
- 版本：`6.0.10.5+1.21.1` → `6.0.10.6+1.21.1`
- 现象：链式传送带上的包裹经过已绑定目标的蛙港时不接收，仍留在链上循环/穿行。
- 根因：`ChainConveyorBlockEntity` 的 `exportToPort()` 为空桩（恒 `return false`）、`notifyPortToAnticipate()` 为空方法，包裹经过端口不触发蛙港接收，也不从链上移除。
- 修复：按官方 6.0.10.4 实现 `exportToPort`（检查蛙港、动画/备份状态后调用 `startAnimation(box.item, false)`）与 `notifyPortToAnticipate`（调用 `sendAnticipate()`），补回导入。
- 验证：隔离服用创意马达驱动链式传送带（Speed -16），注入地址 `HELLO` 的纸箱包裹；9 秒后 `LoopingPackages` 清空，蛙港 Inventory Slot 0 出现该包裹。

## 2026-12-20 版本号更新：6.0.10.4 → 6.0.10.5

- 成品：`create-fabric-6.0.10.5+1.21.1.jar`，14,237,598 字节
- SHA-256：`4D55C7A9A942B807E5DAEEAF75B4C21BB0CEE40F7E03BF45708EF96780B95E73`
- 按约定从本轮起每次更新递增模组版本号：`gradle.properties` 的 `mod_version` 改为 `6.0.10.5`，`fabric.mod.json` 的 `version` 改为 `6.0.10.5+1.21.1`。
- `finalize_jar.py` 改为自动读取 `gradle.properties` 的 `mod_version`，避免后续版本升级漏改文件名。
- 本版本包含第一至第七轮全部修复：物流数据/注册/渲染/Ponder/页签/中文/链接、蛙港锁链目标、动力锯装置渲染、蛙港保存与同步、蛙港目标栏与收发按钮高亮。
- 校验：成品内 `fabric.mod.json` 为 `id=create`、`version=6.0.10.5+1.21.1`；主实例与交付目录只保留 6.0.10.5 jar。

## 2026-12-20 第七轮：蛙港收发按钮无高亮、看似不能点击

- 提交：`cc8c2ef`（`fa移植版：修复蛙港收发按钮无高亮、看似不可点击`）
- 成品：`create-fabric-6.0.10.4+1.21.1.jar`，14,237,598 字节
- SHA-256：`8201449A93B2DF35852A786067EB7920C594225278FB3BA894A11D4D80C35F37`
- 现象：蛙港底部“发送且接收包裹”/“仅发送包裹”按钮始终灰色，点击没有绿色高亮反馈，看起来无法点击。
- 根因：`IconButton.doRender` 缺少官方 6.0.10.4 的 `green` 状态分支以及悬停/按下/禁用状态；点击回调虽修改 `green` 字段，界面仍只画灰色按钮。
- 修复：按官方实现补回 `BUTTON_DISABLED` / `BUTTON_DOWN` / `BUTTON_HOVER` / `BUTTON_GREEN` / `BUTTON` 状态选择，并用 `AllKeys.isMouseButtonDown(0)` 判断按下。同时修复所有使用 `green` 的 IconButton（Redstone Requester、Factory Panel 等）。
- 验证：默认“发送且接收”按钮绿色；点击“仅发送”后第一颗变灰、第二颗高亮并显示 `Only send packages`；退出后服务端 `AcceptsPackages` 保存为 `0b`，方块正常保留。

## 2026-12-20 第六轮：蛙港地址不保存、目标界面缺失

- 提交：`edf0341`（`fa移植版：修复蛙港地址不保存与目标界面缺失`）
- 成品：`create-fabric-6.0.10.4+1.21.1.jar`，14,237,521 字节
- SHA-256：`05CB5DD8216F75236B4B0F56D9A61C6E9D3D0452DDCA208AE84D018D9F5556F1`
- 现象：蛙港界面缺少底部目标图标与“收发/仅发送”按钮；填写地址退出后还原，世界中的地址标签也一直为空。
- 根因：`SmartBlockEntity.saveAdditional` 与 `writeClient` 仍调用旧的 2 参 `write(tag, clientPacket)`；6.0.10.4 移植的方块实体覆写的是 3 参 `write(tag, Provider, clientPacket)`，导致字段既不写入存档，也不进入客户端方块实体更新包。存档中蛙港 NBT 只剩 `x/y/z/id/Owner`，缺少 `AddressFilter`、`Target`、`AcceptsPackages`、`Inventory`。
- 修复：`saveAdditional` 改为调用 3 参 `write(tag, registries, false)`，`writeClient` 改为调用 3 参 `write(tag, registries, true)`；3 参默认实现继续转调 2 参 `write`，兼容旧移植方块实体。修复同时覆盖蛙港/邮筒、Factory Panel、Packager、Packager Link、Redstone Requester、Stock Ticker、Table Cloth、Desk Bell、LinkWithBulb 等同类方块实体。
- 验证：隔离测试服中蛙港 NBT 保存了 `AcceptsPackages`/`AddressFilter`/`Inventory`；地址设为 `HELLO` 并重载区块后，世界地址标签和界面地址栏都显示 `HELLO`；退出界面时回传的 C2S 地址 `HELLO` 原样保存。写入 `chain_conveyor` 目标后重开界面，底部目标图标与“收发/仅发送”按钮正常出现，与参考图一致；该目标栏是官方 `PackagePortScreen` 在 `target != null` 时的原生 UI，并非附属包。

## 2026-12-20 第五轮：动力锯在旋转装置中锯片飞离

- 提交：`97de2ac`（`fa移植版：修复装置旋转时动力锯锯片飞离`）
- 成品：`create-fabric-6.0.10.4+1.21.1.jar`，14,237,528 字节
- SHA-256：`553D8A5A6E4C29B22FBDA5D53F06B81647CB4EB1823F25A440ADCC0318941D73`
- 根因：实体渲染阶段复用了 Flywheel 世界渲染层的 `ContraptionMatrices`（其中 `viewProjection` 已包含相机视角），实体管线又应用了一次相机变换，导致装置中的锯片顶点被多旋转一次而飞到空中。静止摆放的动力锯走独立的方块实体渲染路径，因此正常。
- 修复：`ContraptionEntityRenderer` 将实体渲染的 `PoseStack` 传给 `renderFromEntity`；`ContraptionRenderDispatcher` 用 `ContraptionMatrices.setup(entityPose, entity)` 为该阶段单独建立矩阵，再渲染特殊方块实体和装置 actor，不再复用世界层的 view 矩阵。同时纠正其他装置 actor / 特殊方块实体的同类双重变换。
- 验证：机械轴承旋转一台带偏置动力锯的装置，连续多角度截图确认锯片贴合锯体并随轴承旋转，天空不再出现飞片。

## 2026-12-20 第四轮：蛙港无法锁定锁链

- 提交：`cee0383`（`fa移植版：修复蛙港锁定锁链与目标选择流程`）
- 成品：`create-fabric-6.0.10.4+1.21.1.jar`，14,237,446 字节
- SHA-256：`43A699AA282553FDC2896651407FD54990FB80B4873AFA04FF6D8A2F8F6EA42A`
- 根因：沿用的旧版 `ChainConveyorInteractionHandler` 缺少 6.0.10 的蛙港目标选择逻辑：`isActive()` 未把手持蛙港视为可选择目标，右键锁链时也不会写入 `PackagePortTargetSelectionHandler.activePackageTarget`。
- 修复：按官方 6.0.10 补齐 `PACKAGE_FROGPORT` 的选点启用与右键锁定分支；`InputEvents.onUse()` 同时补上 `PackagePortTargetSelectionHandler.onUse()`（恢复邮筒绑定车站的选点入口）。
- 用法：手持蛙港对准锁链选点 → 右键锁定 → 再在附近放下蛙港；此前已经放下的蛙港需要拆掉重放。

## 2026-12-18 第三轮：思索、创造页签、中文与链接

- 提交：`8eca888`（初始 Git 快照）
- 成品：`create-fabric-6.0.10.4+1.21.1.jar`，14,237,135 字节
- SHA-256：`AF23FDFB7639C8018EAD324C93B4FA7D120FD974E239A128CB2D54FA8925B979`
- 思索（按 W）：补齐 14 个高物流组件及脉冲计时器的 Ponder 入口（`HighLogisticsScenes`），场景标题 ID 对齐官方中文语言键；以官方探索结构做概览式场景，不是完整逐步骤动画。
- 创造页签：在物流区段前重置 Registrate 默认创造页签并移动 `DESK_BELL`，新物流方块、桌布、邮筒、`desk_bell` 等归入主“机械动力”页签。
- 中文本地化：补齐官方 6.0.10 中文资源包缺失的库存终端 JEI 同步、修饰键、面团标签等 13 个可见键；缺资源提示页改为中文。
- 名称与链接：显示名改为 `Create Reforged fa移植版`；移除 CurseForge、Modrinth、原作者源码/Issue 链接和按钮，新增 Git 仓库链接与主菜单“Git 仓库”按钮。

## 早期（Git 建库前，仍包含在成品中）

- 修复 `create:transmitter`、`create:package_filter` 注册、包过滤逻辑与配方；`stock_link` 配方错误清零。
- 修复 `package_chute_throw` 进度与缺失父节点。
- 接入 Ponder Mixin，修复打开蛙港/邮筒界面的 `ItemRendererAccessor` 强转崩溃。
- 恢复打包机、蛙港、邮筒、桌布、工厂仪表、Stock Link、Item Hatch 等渲染器；补回 `pulse_timer`、`desk_bell` 方块及其方块实体、渲染、音效和数据。
