# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- 初始版本发布
- 完整的 Legado JSON 书源支持
- 多种解析规则支持（CSS、XPath、JSONPath、正则、JavaScript）
- 探索页功能
- 搜索功能
- 书籍详情解析
- 章节目录解析
- 正文内容解析
- 段评功能（基础版本）
- 书源导入 UI
- 书源管理界面
- GitHub Actions CI/CD
- 单元测试

### Changed
- 无

### Deprecated
- 无

### Removed
- 无

### Fixed
- 无

### Security
- 无

## [1.0.0] - 2026-05-29

### Added
- 首次发布
- 基于 Legado (lyc486版) 的解析引擎
- LNR 插件框架集成
- 完整的书源解析功能
- 段评功能支持
- 自动化构建和发布流程

---

## 版本说明

### 版本格式

- **MAJOR**: 不兼容的 API 更改
- **MINOR**: 向后兼容的功能添加
- **PATCH**: 向后兼容的 Bug 修复

### 变更类型

- **Added**: 新功能
- **Changed**: 现有功能的更改
- **Deprecated**: 即将移除的功能
- **Removed**: 已移除的功能
- **Fixed**: Bug 修复
- **Security**: 安全相关的更改

### 示例

```
## [1.2.0] - 2026-06-15

### Added
- 添加新的解析规则类型
- 支持自定义主题

### Fixed
- 修复搜索结果排序问题
- 修复某些书源解析失败的问题

### Changed
- 优化内存使用
- 更新依赖版本
```

---

## 如何更新 Changelog

1. 在 `[Unreleased]` 部分添加你的更改
2. 发布新版本时，将 `[Unreleased]` 的内容移到新版本部分
3. 更新版本号和日期
4. 创建新的 `[Unreleased]` 部分

---

## 链接

- [Keep a Changelog](https://keepachangelog.com/)
- [Semantic Versioning](https://semver.org/)
