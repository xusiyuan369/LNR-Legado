# LNR-Legado

[English](README_EN.md) | 中文

## 项目简介

LNR-Legado 是一个 [LightNovelReader (LNR)](https://github.com/dmzz-yyhyy/LightNovelReader) 插件，支持导入和使用 [Legado (lyc486版)](https://gitee.com/lyc486/legado) 的 JSON 书源。

## 功能特性

- ✅ **完整支持 Legado JSON 书源** - 直接导入即可使用，无需修改格式
- ✅ **多种解析规则** - 支持 CSS、XPath、JSONPath、正则、JavaScript 动态规则
- ✅ **探索页** - 动态加载书源的发现页规则
- ✅ **搜索功能** - 支持书源搜索规则
- ✅ **书籍详情** - 解析书籍信息、封面、简介等
- ✅ **章节目录** - 获取完整章节目录
- ✅ **正文解析** - 支持复杂的正文提取和清理规则
- ✅ **段评功能** - 支持段落评论（开发中）

## 技术架构

本项目由两个模块组成：

### 1. Legado Engine (`legado-engine`)

纯净版 Legado 解析引擎库，从 [lyc486 版 Legado](https://gitee.com/lyc486/legado) 提取核心解析逻辑，移除 Android 依赖。

**核心组件：**
- `RuleAnalyzer` - 规则解析器
- `AnalyzeByJSoup` - CSS 选择器解析
- `AnalyzeByXPath` - XPath 解析
- `AnalyzeByJSonPath` - JSONPath 解析
- `AnalyzeByRegex` - 正则表达式解析
- `RhinoHelper` - Rhino JavaScript 引擎
- `RhinoClassShutter` - JS 安全沙箱

**外部依赖：**
- [Rhino](https://github.com/mozilla/rhino) 1.8.1 - JavaScript 引擎
- [Jsoup](https://jsoup.org/) 1.16.2 - HTML 解析
- [json-path](https://github.com/jayway/JsonPath) 2.10.0 - JSONPath 解析
- [JsoupXpath](https://github.com/zhegexiaohuozi/JsoupXpath) 2.5.3 - XPath 解析
- [OkHttp](https://square.github.io/okhttp/) 5.3.2 - HTTP 客户端

### 2. LNR Plugin (`plugin`)

基于 [LNR 插件模板](https://github.com/dmzz-yyhyy/LightNovelReaderPlguin-Template) 开发的插件。

**核心组件：**
- `LegadoPlugin` - 插件入口
- `LegadoWebDataSource` - Web 数据源实现
- `ExploreAdapter` - 探索页适配器
- `SearchAdapter` - 搜索适配器
- `BookInfoAdapter` - 书籍信息适配器
- `TocAdapter` - 目录适配器
- `ContentAdapter` - 正文适配器
- `SourceManager` - 书源管理器

## 开发指南

### 环境要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 36
- Gradle 9.2.1

### 构建步骤

1. **克隆项目**
   ```bash
   git clone https://github.com/your-repo/LNR-Legado.git
   cd LNR-Legado
   ```

2. **构建插件**
   ```bash
   ./gradlew :plugin:assembleDebug
   ```

3. **安装插件**
   ```bash
   ./gradlew :plugin:runDebugHost
   ```

### 导入书源

1. 准备 Legado JSON 书源文件
2. 在 LNR 中打开 Legado 插件
3. 点击"导入书源"按钮
4. 选择 JSON 文件

### 书源格式

支持标准的 Legado JSON 书源格式：

```json
{
  "bookSourceName": "示例书源",
  "bookSourceUrl": "https://example.com",
  "searchUrl": "https://example.com/search?keyword={{key}}",
  "exploreUrl": "https://example.com/explore",
  "ruleSearch": {
    "bookList": ".book-item",
    "name": ".book-title",
    "author": ".book-author",
    "bookUrl": "a@href"
  },
  "ruleBookInfo": {
    "name": "h1.title",
    "author": ".author",
    "intro": ".intro"
  },
  "ruleToc": {
    "list": ".chapter-list a",
    "name": "text",
    "bookUrl": "href"
  },
  "ruleContent": {
    "content": ".content"
  }
}
```

## 项目结构

```
LNR-Legado/
├── legado-engine/                    # 解析引擎库
│   ├── build.gradle.kts
│   └── src/main/
│       ├── kotlin/
│       │   └── io/legado/app/
│       │       ├── model/analyzeRule/  # 规则解析器
│       │       ├── help/book/          # 内容辅助
│       │       ├── help/coroutine/     # 协程工具
│       │       └── utils/              # 工具类
│       └── java/
│           └── com/script/rhino/       # Rhino 沙箱
├── plugin/                           # LNR 插件
│   ├── build.gradle.kts
│   └── src/main/
│       ├── kotlin/
│       │   └── com/legado/lnr/
│       │       ├── LegadoPlugin.kt      # 插件入口
│       │       ├── LegadoWebDataSource.kt # 数据源
│       │       ├── adapter/             # 适配器
│       │       ├── model/               # 数据模型
│       │       └── utils/               # 工具类
│       ├── assets/
│       │   └── custom.js               # 段评脚本
│       └── res/
│           └── values/
│               └── strings.xml
├── gradle/
│   ├── wrapper/
│   │   └── gradle-wrapper.properties
│   └── libs.versions.toml
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── LICENSE
└── README.md
```

## 许可证

本项目基于 [GNU General Public License v3.0](LICENSE) 开源。

**重要声明：** 本项目是基于 GPL-3.0 许可证的 [Legado (lyc486版)](https://gitee.com/lyc486/legado) 的衍生作品。根据 GPL-3.0 许可证的要求，本项目的源代码也必须以 GPL-3.0 许可证发布。

## 致谢

- [Legado](https://gitee.com/lyc486/legado) - 原始书源解析引擎
- [LightNovelReader](https://github.com/dmzz-yyhyy/LightNovelReader) - LNR 应用框架
- [LNR Plugin Template](https://github.com/dmzz-yyhyy/LightNovelReaderPlguin-Template) - 插件开发模板

## 联系方式

- 问题反馈：[GitHub Issues](https://github.com/your-repo/LNR-Legado/issues)
- 邮箱：your-email@example.com

## 免责声明

本项目仅供学习和研究使用。使用本项目时请遵守相关法律法规和网站的使用条款。本项目开发者不对因使用本项目而产生的任何问题负责。
