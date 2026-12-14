# ViaBackwardsZH

给 Minecraft Java 版 26.4 服务端使用的 ViaBackwards 简体中文扩展。当旧客户端缺少新版内容的翻译时，ViaBackwards 会提供回退文本。本插件把这些文本换成简体中文，例如将 `Ice Ball` 显示为「冰球」。

## 安装

1. 在支持 Bukkit 插件的服务端安装 [ViaVersion](https://github.com/ViaVersion/ViaVersion) 和 [ViaBackwards](https://github.com/ViaVersion/ViaBackwards)。已有这两个插件时，保留原 JAR 即可。
2. 将 `ViaBackwardsZH.jar` 直接放进服务端的 `plugins/` 目录，与两个前置插件并列。
3. 完整重启服务端，在控制台查找 `简体中文已启用`。

语言数据已打包进 JAR，无需在 `plugins/ViaBackwards/` 放置 `translation-mappings.json`，也无需配置、命令或客户端资源包。

使用 ViaVersion 和 ViaBackwards 5.13.0 时，启动日志示例：

```text
[ViaBackwardsZH] 简体中文已启用：6455 条文本，1060 项物品，51 项实体，15 项附魔。
```

卸载时移除 `ViaBackwardsZH.jar` 并完整重启服务端。

## 生效范围

- 覆盖 ViaBackwards 降级时使用的翻译文本、物品名、实体名、附魔名和旧版颜色名，保留玩家自定义物品名。
- 回退文本统一使用简体中文，不随玩家的语言设置切换。客户端已有的原版翻译仍由客户端显示。同版本直连不经过 ViaBackwards 降级。
- 已用 Java 25、ViaVersion 5.13.0 和 ViaBackwards 5.13.0 对 26.4 服务端至 1.9–26.3 客户端的 49 条协议路径做过物品和系统消息转换测试。可连接的版本范围由前置插件决定。

插件启动时等待协议映射加载完成，再更新内存中的映射表，不改动前置插件的 JAR。部分映射通过反射写入；若升级后出现 `NoSuchFieldException`，请核对 ViaBackwards 版本与报错中的字段名。

## 从源码构建

需要 JDK 21 或更高版本、POSIX Shell 和 `curl`。在仓库根目录执行：

```sh
./build.sh
```

首次构建会下载编译依赖，生成 `build/ViaBackwardsZH.jar`。部署时只需复制该 JAR，无需复制 `build/deps/`。

## 数据来源与许可

本项目原创代码采用 [MIT 许可证](LICENSE)。内置语言数据取自 Minecraft Java 版原版简体中文资源，按 [ViaBackwards 翻译映射](https://github.com/ViaVersion/ViaBackwards/blob/7bc10f3679a6c4447b89ebdbeb29de3d22814485/common/src/main/resources/assets/viabackwards/data/translation-mappings.json) 整理。第三方资源和依赖的权利归各自权利人所有，适用各自的许可条款。
