# 在 FCL（Fold Craft Launcher）上运行 OpenMoon 4.1.1

此分支把客户端移植到 **Android / FCL** 所需的运行环境：

- Java 21 字节码（FCL 内置 JRE 21）
- LWJGL 3.3.3（FCL 内置的 Android 版本）
- 用 **FreeType** 替换桌面端的 HarfBuzz 字体引擎（FCL 的 LWJGL 未编译 HarfBuzz）
- 移除桌面端 ImGui 依赖（FCL 无对应 Android 原生库）

> 桌面端仍请使用 `main` 分支的构建（HarfBuzz + LWJGL 3.4.3 + Java 27）。

## 环境要求

- FCL 1.3.5.2 或更新版本（内置 Java 21 / LWJGL 3.3.3）
- 渲染器选择 **MobileGlues**（首选）；若不可用，再试 **Krypton Wrapper (NG-GL4ES)** 或 **VirGL**。
- **Mali GPU 不要用 Zink**：Zink 在 Mali-G57 上缺少 `logicOp` / `fillModeNonSolid` / `shaderClipDistance` 等 Vulkan 特性，进入世界时会 SIGSEGV（崩溃在 `libzink_dri.so`）。
- 约 2 GB 内存

## 安装

发行包 `openmoon-4.1.1-FCL.zip` 内包含：

```text
versions/Moon-4.1.1-FCL/
libraries/moon/local/...
```

把压缩包内容解压到：

```text
/storage/emulated/0/FCL/.minecraft/
```

即最终存在：

```text
/storage/emulated/0/FCL/.minecraft/versions/Moon-4.1.1-FCL/
/storage/emulated/0/FCL/.minecraft/libraries/moon/local/
```

重启 FCL，在版本列表中选择 **Moon-4.1.1-FCL**。

## 启动设置

1. 版本设置 → Java：选择 **Java 21**（`jre21`）
2. 渲染器：**MobileGlues**（Mali GPU 不要选 Zink）
3. 分配内存：建议 2048 MB
4. 启动后按 **右 Shift** 打开 ClickGUI
5. 聊天栏命令以 `.` 开头，例如 `.bind <模块> <按键>`、`.toggle <模块>`

## 已在这个分支验证的内容

- 使用 `./gradlew :client:jar -PjavaRelease=21 -PlwjglVersion=3.3.3` 编译通过
- 14 个内置 TTF 均可通过 FreeType 加载，字形度量与轮廓提取正常
- 在 Linux + Mesa 软件 OpenGL 下，Java 21 运行客户端可完成着色器编译、SLUG 字体图集创建并稳定运行

FCL 真机日志位于：

```text
/storage/emulated/0/FCL/log/latest_game.log
```
