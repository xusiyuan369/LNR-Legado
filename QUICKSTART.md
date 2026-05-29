# 快速开始指南

本指南将帮助你快速上手 LNR-Legado 插件。

## 前提条件

- 已安装 [LightNovelReader (LNR)](https://github.com/dmzz-yyhyy/LightNovelReader)
- Android 设备或模拟器
- Legado JSON 书源文件

## 方式一：直接安装 APK

### 1. 下载插件

从 GitHub Releases 下载最新的 `.apk` 或 `.lnrp` 文件。

### 2. 安装插件

```bash
# 使用 ADB 安装
adb install -r LNR-Legado-1.0.0.apk

# 或者直接在设备上点击安装
```

### 3. 启用插件

1. 打开 LightNovelReader 应用
2. 进入设置 -> 插件管理
3. 找到 "Legado" 插件并启用

## 方式二：从源码构建

### 1. 克隆项目

```bash
git clone https://github.com/YOUR_USERNAME/LNR-Legado.git
cd LNR-Legado
```

### 2. 构建插件

```bash
# 构建 Debug 版本
./gradlew :plugin:assembleDebug

# 或使用构建脚本
./build.sh plugin
```

### 3. 安装插件

```bash
# 安装到设备
./gradlew :plugin:runDebugHost

# 或使用构建脚本
./build.sh install
```

## 使用方法

### 导入书源

#### 方式一：文件导入

1. 打开 LightNovelReader
2. 进入 Legado 插件页面
3. 点击 "导入书源"
4. 选择包含书源的 JSON 文件

#### 方式二：剪贴板导入

1. 复制书源 JSON 到剪贴板
2. 打开 Legado 插件页面
3. 点击 "从剪贴板导入"

### 书源格式示例

```json
{
  "bookSourceName": "示例书源",
  "bookSourceUrl": "https://example.com",
  "bookSourceGroup": "小说",
  "enabled": true,
  "searchUrl": "https://example.com/search?keyword={{key}}",
  "exploreUrl": "https://example.com/explore",
  "ruleSearch": {
    "bookList": ".book-item",
    "name": ".book-title",
    "author": ".book-author",
    "coverUrl": ".book-cover img@src",
    "intro": ".book-intro",
    "bookUrl": "a@href"
  },
  "ruleBookInfo": {
    "name": "h1.title",
    "author": ".author",
    "coverUrl": ".cover img@src",
    "intro": ".intro",
    "tocUrl": "a.toc-link@href"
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

### 搜索书籍

1. 在 LNR 中使用搜索功能
2. 输入关键词
3. 选择 Legado 书源
4. 查看搜索结果

### 浏览探索页

1. 在 LNR 中进入探索页
2. 选择 Legado 书源
3. 浏览推荐书籍

### 阅读书籍

1. 点击书籍进入详情页
2. 查看书籍信息
3. 点击章节开始阅读

## 书源管理

### 查看书源列表

1. 进入 Legado 插件页面
2. 点击 "书源管理"
3. 查看所有已导入的书源

### 启用/禁用书源

在书源列表中，点击书源右侧的开关按钮。

### 搜索书源

在书源列表顶部的搜索框中输入关键词。

### 删除书源

1. 在书源列表中点击书源
2. 进入详情页
3. 点击删除按钮

## 段评功能

### 使用段评

1. 阅读书籍时，段落右侧会显示评论图标
2. 点击图标打开评论面板
3. 查看或发表评论

### 段评设置

段评数据保存在本地，支持：
- 添加评论
- 删除评论
- 查看评论历史

## 高级功能

### JavaScript 动态规则

书源支持 JavaScript 动态规则：

```json
{
  "searchUrl": "js:var url = 'https://example.com/search'; return url + '?keyword=' + keyword;"
}
```

### 正则替换规则

支持正则表达式替换：

```json
{
  "ruleContent": {
    "content": ".content",
    "replaceRegex": "广告内容##\n##"
  }
}
```

### XPath 规则

支持 XPath 选择器：

```json
{
  "ruleBookInfo": {
    "name": "//h1[@class='title']",
    "author": "//span[@class='author']"
  }
}
```

### JSONPath 规则

支持 JSONPath 选择器：

```json
{
  "ruleSearch": {
    "bookList": "$.data.books",
    "name": "$.title",
    "author": "$.author"
  }
}
```

## 故障排除

### 插件无法加载

1. 检查 LNR 版本是否支持插件
2. 检查插件是否正确安装
3. 重启 LNR 应用

### 书源导入失败

1. 检查 JSON 格式是否正确
2. 检查文件编码是否为 UTF-8
3. 查看错误日志

### 搜索无结果

1. 检查书源是否启用
2. 检查搜索规则是否正确
3. 尝试其他书源

### 章节内容为空

1. 检查正文规则是否正确
2. 检查网页是否需要登录
3. 查看网络请求日志

### 段评不显示

1. 检查 JavaScript 是否启用
2. 检查 custom.js 是否正确加载
3. 查看控制台日志

## 获取帮助

- GitHub Issues: 报告 Bug 或功能请求
- GitHub Discussions: 讨论和问答
- 文档: 查看详细文档

## 示例书源

以下是一些可用的 Legado 书源：

1. **起点中文网**: 官方书源
2. **笔趣阁**: 第三方书源
3. **书客**: 第三方书源

你可以在 Legado 社区或相关论坛找到更多书源。

## 贡献

欢迎贡献代码、报告 Bug 或提出功能请求！

请查看 [CONTRIBUTING.md](CONTRIBUTING.md) 了解详情。

## 许可证

本项目基于 GPL-3.0 许可证。

请查看 [LICENSE](LICENSE) 了解详情。
