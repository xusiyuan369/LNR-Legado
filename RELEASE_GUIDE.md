# 发布指南

本指南将帮助你将 LNR-Legado 项目发布到 GitHub 和 JitPack。

## 前提条件

- GitHub 账号
- 已安装 Git
- 已安装 JDK 17
- 项目代码已完成

## 步骤 1: 创建 GitHub 仓库

1. 访问 [GitHub](https://github.com)
2. 点击右上角的 "+" 按钮，选择 "New repository"
3. 填写仓库信息：
   - **Repository name**: `LNR-Legado`
   - **Description**: `LNR 插件，支持 Legado JSON 书源`
   - **Visibility**: Public（JitPack 需要公开仓库）
   - **不要**勾选 "Add a README file"（我们已经有了）
4. 点击 "Create repository"

## 步骤 2: 初始化本地仓库

```bash
# 进入项目目录
cd /storage/emulated/0/Download/LNR

# 初始化 Git 仓库（如果还没有）
git init

# 添加所有文件
git add .

# 创建初始提交
git commit -m "feat: 初始版本发布

- 完整的 Legado JSON 书源支持
- 多种解析规则支持
- 探索页、搜索、详情、目录、正文解析
- 段评功能
- 书源导入和管理 UI
- GitHub Actions CI/CD
- 单元测试"

# 设置主分支
git branch -M main

# 添加远程仓库（替换 YOUR_USERNAME）
git remote add origin https://github.com/YOUR_USERNAME/LNR-Legado.git
```

## 步骤 3: 推送代码

```bash
# 推送到 GitHub
git push -u origin main
```

## 步骤 4: 创建 Release 标签

```bash
# 创建标签
git tag -a v1.0.0 -m "v1.0.0: 首次发布"

# 推送标签
git push origin v1.0.0
```

## 步骤 5: 创建 GitHub Release

1. 访问你的 GitHub 仓库
2. 点击 "Releases" 标签
3. 点击 "Create a new release"
4. 填写信息：
   - **Tag version**: `v1.0.0`
   - **Release title**: `v1.0.0 - 首次发布`
   - **Description**: 从 CHANGELOG.md 复制相关内容
5. 点击 "Publish release"

## 步骤 6: 配置 JitPack

### 6.1 访问 JitPack

1. 访问 [JitPack](https://jitpack.io)
2. 使用 GitHub 账号登录
3. 输入你的仓库地址：`YOUR_USERNAME/LNR-Legado`
4. 点击 "Look up"

### 6.2 触发构建

1. 在 JitPack 页面点击 "Get it" 按钮
2. 等待构建完成（通常需要几分钟）
3. 构建成功后，你将看到依赖坐标

### 6.3 获取依赖坐标

构建成功后，JitPack 会显示依赖坐标：

```kotlin
// 在 settings.gradle.kts 中添加
maven { url = uri("https://jitpack.io") }

// 在 build.gradle.kts 中添加
implementation("com.github.YOUR_USERNAME:LNR-Legado:legado-engine:v1.0.0")
```

## 步骤 7: 验证发布

### 7.1 检查 GitHub

- 确认代码已推送
- 确认 Release 已创建
- 确认 Actions 工作流已运行

### 7.2 检查 JitPack

- 确认构建成功
- 确认可以获取依赖

### 7.3 测试依赖

创建一个测试项目，添加依赖并验证：

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

// build.gradle.kts
dependencies {
    implementation("com.github.YOUR_USERNAME:LNR-Legado:legado-engine:v1.0.0")
}
```

## 步骤 8: 更新文档

### 8.1 更新 README.md

更新 README.md 中的：
- GitHub 仓库链接
- JitPack 依赖坐标
- 版本号

### 8.2 更新 CHANGELOG.md

将 `[Unreleased]` 部分移到 `[1.0.0]` 部分。

## 常见问题

### Q: JitPack 构建失败怎么办？

A: 检查以下几点：
1. 仓库是否公开
2. 代码是否可以正常编译
3. 是否有正确的 `build.gradle.kts` 配置
4. 查看 JitPack 的构建日志

### Q: 如何发布新版本？

A: 按照以下步骤：
1. 更新版本号（在 `build.gradle.kts` 中）
2. 更新 CHANGELOG.md
3. 提交更改
4. 创建新的标签：`git tag v1.1.0`
5. 推送标签：`git push origin v1.1.0`
6. 在 GitHub 创建新的 Release
7. 在 JitPack 触发新的构建

### Q: 如何撤回发布？

A: 
1. 在 GitHub 删除 Release
2. 删除标签：`git tag -d v1.0.0 && git push origin :refs/tags/v1.0.0`
3. JitPack 会自动移除旧版本

### Q: 如何发布 SNAPSHOT 版本？

A: 
1. 使用 `-SNAPSHOT` 后缀：`v1.1.0-SNAPSHOT`
2. 创建标签并推送
3. 在 JitPack 启用 SNAPSHOT 支持

## 自动化发布

本项目已配置 GitHub Actions 自动化发布：

1. 推送代码到 `main` 分支会触发构建和测试
2. 推送 `v*` 标签会触发自动发布
3. Release APK 和 AAR 会自动上传到 GitHub Release

### 手动触发构建

```bash
# 构建并测试
./gradlew :legado-engine:test :plugin:test

# 构建 Release
./gradlew :plugin:assembleRelease

# 准备发布
./build.sh prepare
```

## 发布检查清单

- [ ] 代码已提交并推送
- [ ] 所有测试通过
- [ ] 版本号已更新
- [ ] CHANGELOG.md 已更新
- [ ] README.md 已更新
- [ ] GitHub Release 已创建
- [ ] JitPack 构建成功
- [ ] 依赖坐标已验证

## 联系方式

如有问题，请通过以下方式联系：
- GitHub Issues
- GitHub Discussions

---

祝你发布顺利！🎉
