# ChunkerSpigot

基于 Chunker 的 Spigot 服务端地图转换插件。

## 功能

在 Spigot 服务端中提供地图转换命令：

- **导入** - 将外部世界（Java/Bedrock）导入到服务器
- **导出** - 将当前世界导出为指定格式
- **版本列表** - 显示支持的 Minecraft 版本

## 版本要求

| 组件 | 版本 |
|------|------|
| Spigot API | 1.16.5+ |
| Java | 17+ |
| Chunker | 1.14.0 |

## 支持的 Minecraft 版本

- **Java**: 1.8.8 - 1.21.11
- **Bedrock**: 1.12.0 - 1.21.130

## 命令

### 导入世界

```
/chunker import <世界名> <源路径> [目标版本]
```

- `世界名` - 新世界的名称
- `源路径` - 外部世界的文件路径
- `目标版本` - 可选，目标 Java 版本（默认为当前服务器版本）

示例：
```
/chunker import myworld /path/to/bedrock/world
/chunker import myworld /path/to/world JAVA_1_20_4
```

### 导出世界

```
/chunker export [目标版本]
```

- `目标版本` - 可选，默认为 `BEDROCK_R21_50`

示例：
```
/chunker export
/chunker export BEDROCK_R20
/chunker export JAVA_1_21
```

导出目录：`chunker_export/<世界名>-<时间戳>/`

### 查看版本列表

```
/chunker versions
```

## 权限

| 权限 | 说明 | 默认 |
|------|------|------|
| `chunker.use` | 使用 chunker 命令 | OP |
| `chunker.import` | 导入世界 | OP |
| `chunker.export` | 导出世界 | OP |

## 特性

- **自动版本检测** - 导入时默认转换为当前服务器版本
- **Multiverse 集成** - 导入完成后自动调用 `mv import` 加载世界
- **网易版支持** - 默认启用未知实体/方块实体保留
- **异步转换** - 不阻塞服务器主线程
- **实时进度** - 每 500ms 更新转换进度

## 安装

1. 将 `ChunkerSpigot-1.0.0.jar` 放入 `plugins` 目录
2. 重启服务器

## 构建

### 前置条件

先构建 ChunkerPatch：

```bash
cd ../ChunkerPatch/Chunker
git apply ../0001-Implement-netease-support.patch
./gradlew :cli:publishToMavenLocal
```

### 构建插件

```bash
cd ChunkerSpigot
./gradlew shadowJar
```

构建产物在 `build/libs/ChunkerSpigot-1.0.0.jar`。

## 与 Fabric 版的区别

| 特性 | ChunkerSpigot | ChunkerFabric |
|------|---------------|---------------|
| 多世界 | Multiverse（标准目录） | multiworld（维度机制） |
| 命令系统 | Bukkit API | Brigadier |
| 语言 | Java | Kotlin |
| 复制功能 | 不支持 | 支持 |

## 依赖

- [Chunker](https://github.com/HiveGamesOSS/Chunker) - 核心转换库
- [ChunkerPatch](../ChunkerPatch) - 网易版支持补丁
- [Multiverse-Core](https://github.com/Multiverse/Multiverse-Core) - 可选，多世界支持

## 相关项目

- [ChunkerPatch](../ChunkerPatch) - Chunker 补丁项目
- [ChunkerFabric](../ChunkerFabric) - Fabric 版本
