# Create Reforged fa移植版（Minecraft 1.21.1 Fabric）

这是基于 Create 6.0.10.4 的 Minecraft 1.21.1 Fabric 非官方移植修复版，当前发布版本为 `6.0.10.10+1.21.1`。

- Minecraft：1.21.1
- 加载器：Fabric Loader 0.16.0+，Java 21
- 依赖：Fabric API、Architectury API 13.x
- 资源：需要把一份官方 Create 1.21.1 的资源包 jar 放入 `resourcepacks` 目录（成品 jar 不打包官方贴图、音效和模型）

本版本修复了原 Fabric 移植的物流配方/进度数据错误、Ponder accessor Mixin 崩溃、打包机拆包嵌套事务崩溃与物品保险库拆包失败、物流方块渲染、`pulse_timer` 与 `desk_bell` 缺失、部分物品被分到“机械动力丨建筑方块”创造页签的问题，并补上了高物流与脉冲计时器的思索入口；手机端（FCL / MobileGlues 等）会自动回退到 Flywheel 批处理后端以避开不兼容的实例化着色器。

## 源码仓库

https://github.com/deng-bo-tao/CreateReforged-Fabric-1.21.1

## 更新记录

每次更新的修复内容、成品 SHA-256 和验证结果见 [CHANGELOG.md](./CHANGELOG.md)。

## 致谢与许可

原 Create 的玩法设计、代码与美术归其原作者团队所有；本移植基于 Create Reforged 非官方 Fabric 源码继续修复。源码按 MIT 许可分发，原 Create 美术资源的权利归其原作者所有，未包含在本仓库的构建产物中。
