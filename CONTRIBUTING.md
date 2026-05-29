# 贡献指南

感谢你对 LNR-Legado 项目的关注！以下是参与贡献的指南。

## 开发环境

### 必需工具

- JDK 17 或更高版本
- Android Studio Hedgehog (2023.1.1) 或更高版本
- Git

### 可选工具

- ADB (用于设备调试)
- Gradle 9.2.1 (项目自带 Gradle Wrapper)

## 开发流程

### 1. Fork 项目

```bash
# 在 GitHub 上 Fork 项目
# 然后克隆你的 Fork
git clone https://github.com/YOUR_USERNAME/LNR-Legado.git
cd LNR-Legado
```

### 2. 创建分支

```bash
# 创建并切换到新分支
git checkout -b feature/your-feature-name
```

### 3. 进行开发

- 遵循项目的代码风格
- 添加必要的测试
- 更新文档

### 4. 提交更改

```bash
# 添加更改
git add .

# 提交更改
git commit -m "feat: 添加新功能"

# 推送到远程
git push origin feature/your-feature-name
```

### 5. 创建 Pull Request

在 GitHub 上创建 Pull Request，描述你的更改。

## 代码规范

### Kotlin 代码风格

- 使用 4 空格缩进
- 使用 camelCase 命名变量和函数
- 使用 PascalCase 命名类
- 添加必要的注释

### 提交信息格式

使用 [Conventional Commits](https://www.conventionalcommits.org/) 格式：

```
<type>(<scope>): <subject>

<body>

<footer>
```

类型 (type)：
- `feat`: 新功能
- `fix`: 修复 Bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具相关

示例：
```
feat(parser): 添加 XPath 解析支持

- 实现 AnalyzeByXPath 类
- 添加单元测试
- 更新文档

Closes #123
```

## 测试

### 运行测试

```bash
# 运行所有测试
./gradlew test

# 运行引擎库测试
./gradlew :legado-engine:test

# 运行插件测试
./gradlew :plugin:test

# 运行特定测试
./gradlew :legado-engine:test --tests "io.legado.app.model.analyzeRule.RuleAnalyzerTest"
```

### 编写测试

- 为新功能添加测试
- 为 Bug 修复添加回归测试
- 使用 JUnit 4 进行单元测试

示例：
```kotlin
import org.junit.Assert.*
import org.junit.Test

class MyTest {
    @Test
    fun `test feature`() {
        val result = myFunction()
        assertEquals(expected, result)
    }
}
```

## 报告 Bug

### 使用 Issue 模板

请使用提供的 Issue 模板报告 Bug。

### Bug 报告内容

- 问题描述
- 复现步骤
- 期望行为
- 实际行为
- 环境信息（OS、Java 版本、Android 版本等）
- 日志/错误信息

## 功能请求

### 使用 Feature Request 模板

请使用提供的 Feature Request 模板提交功能请求。

### 功能请求内容

- 功能描述
- 使用场景
- 实现建议（可选）

## 文档

### 更新文档

- 更新 README.md
- 更新 API 文档
- 添加示例代码

### 文档风格

- 使用简洁明了的语言
- 提供代码示例
- 使用 Markdown 格式

## 发布流程

### 版本号

使用 [语义化版本](https://semver.org/)：

- MAJOR.MINOR.PATCH
- 例如：1.0.0、1.1.0、1.0.1

### 发布步骤

1. 更新版本号
2. 更新 CHANGELOG.md
3. 创建 Release 标签
4. 推送到 GitHub
5. 等待 CI/CD 自动构建和发布

```bash
# 更新版本号
# 编辑 build.gradle.kts 中的 versionCode 和 versionName

# 提交更改
git add .
git commit -m "chore: bump version to 1.0.0"

# 创建标签
git tag v1.0.0

# 推送
git push origin main --tags
```

## 许可证

本项目基于 GPL-3.0 许可证。贡献代码即表示你同意你的代码也以 GPL-3.0 许可证发布。

## 联系方式

- Issue: GitHub Issues
- Discussion: GitHub Discussions
- Email: your-email@example.com

## 致谢

感谢所有贡献者的付出！
