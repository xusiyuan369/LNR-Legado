#!/bin/bash

# LNR-Legado 构建脚本
# 使用方法: ./build.sh [command]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 打印带颜色的消息
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查 Java 环境
check_java() {
    if ! command -v java &> /dev/null; then
        print_error "Java 未安装，请先安装 JDK 17"
        echo "  Ubuntu/Debian: sudo apt install openjdk-17-jdk"
        echo "  macOS: brew install openjdk@17"
        echo "  Windows: 下载并安装 JDK 17"
        exit 1
    fi

    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -lt 17 ]; then
        print_error "Java 版本过低，需要 JDK 17，当前版本: $JAVA_VERSION"
        exit 1
    fi

    print_info "Java 版本检查通过: $(java -version 2>&1 | head -n 1)"
}

# 构建引擎库
build_engine() {
    print_info "构建引擎库..."
    ./gradlew :legado-engine:assembleRelease
    print_info "引擎库构建完成！"
    print_info "输出路径: legado-engine/build/outputs/aar/"
}

# 构建插件
build_plugin() {
    print_info "构建插件..."
    ./gradlew :plugin:assembleDebug
    print_info "插件构建完成！"
    print_info "输出路径: plugin/build/outputs/apk/debug/"
}

# 构建 Release 版本
build_release() {
    print_info "构建 Release 版本..."
    ./gradlew :plugin:assembleRelease
    print_info "Release 版本构建完成！"
    print_info "输出路径: plugin/build/outputs/apk/release/"
}

# 运行测试
run_tests() {
    print_info "运行测试..."
    ./gradlew :legado-engine:test :plugin:test
    print_info "测试完成！"
}

# 清理构建
clean() {
    print_info "清理构建文件..."
    ./gradlew clean
    print_info "清理完成！"
}

# 安装到设备
install() {
    print_info "安装插件到设备..."
    ./gradlew :plugin:runDebugHost
    print_info "安装完成！"
}

# 准备发布
prepare_release() {
    print_info "准备发布..."

    # 检查是否有未提交的更改
    if [ -n "$(git status --porcelain)" ]; then
        print_warn "有未提交的更改，建议先提交"
        git status
    fi

    # 构建 Release 版本
    build_release

    # 构建引擎库 AAR
    build_engine

    print_info "发布准备完成！"
    echo ""
    echo "下一步操作："
    echo "1. 提交代码: git add . && git commit -m 'Release v1.0.0'"
    echo "2. 创建标签: git tag v1.0.0"
    echo "3. 推送代码: git push origin main --tags"
    echo "4. 等待 GitHub Actions 自动构建和发布"
}

# 显示帮助
show_help() {
    echo "LNR-Legado 构建脚本"
    echo ""
    echo "使用方法: ./build.sh [command]"
    echo ""
    echo "可用命令:"
    echo "  engine      构建引擎库"
    echo "  plugin      构建插件 (Debug)"
    echo "  release     构建插件 (Release)"
    echo "  test        运行测试"
    echo "  clean       清理构建文件"
    echo "  install     安装到设备"
    echo "  prepare     准备发布"
    echo "  help        显示此帮助信息"
    echo ""
    echo "示例:"
    echo "  ./build.sh engine    # 构建引擎库"
    echo "  ./build.sh plugin    # 构建插件"
    echo "  ./build.sh test      # 运行测试"
}

# 主函数
main() {
    # 检查 Java 环境
    check_java

    # 解析命令
    case "${1:-help}" in
        engine)
            build_engine
            ;;
        plugin)
            build_plugin
            ;;
        release)
            build_release
            ;;
        test)
            run_tests
            ;;
        clean)
            clean
            ;;
        install)
            install
            ;;
        prepare)
            prepare_release
            ;;
        help|*)
            show_help
            ;;
    esac
}

# 运行主函数
main "$@"
