#!/bin/bash
# UTF-8 编码和字符串资源验证脚本

echo "🔍 开始验证 UTF-8 编码和字符串资源实施..."
echo ""

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 计数器
PASS=0
FAIL=0
WARN=0

# 检查函数
check_pass() {
    echo -e "${GREEN}✅ PASS${NC}: $1"
    ((PASS++))
}

check_fail() {
    echo -e "${RED}❌ FAIL${NC}: $1"
    ((FAIL++))
}

check_warn() {
    echo -e "${YELLOW}⚠️  WARN${NC}: $1"
    ((WARN++))
}

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📋 检查 1: 配置文件存在性"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

if [ -f ".editorconfig" ]; then
    check_pass ".editorconfig 文件存在"
else
    check_fail ".editorconfig 文件不存在"
fi

if [ -f "gradle.properties" ]; then
    check_pass "gradle.properties 文件存在"
else
    check_fail "gradle.properties 文件不存在"
fi

if [ -f "app/build.gradle" ]; then
    check_pass "app/build.gradle 文件存在"
else
    check_fail "app/build.gradle 文件不存在"
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "🔧 检查 2: UTF-8 编码配置"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

if grep -q "charset = utf-8" .editorconfig 2>/dev/null; then
    check_pass ".editorconfig 配置了 UTF-8"
else
    check_fail ".editorconfig 未配置 UTF-8"
fi

if grep -q "file.encoding=UTF-8" gradle.properties 2>/dev/null; then
    check_pass "gradle.properties 配置了 UTF-8"
else
    check_fail "gradle.properties 未配置 UTF-8"
fi

if grep -q "encoding = 'UTF-8'" app/build.gradle 2>/dev/null; then
    check_pass "app/build.gradle 配置了 UTF-8 编码"
else
    check_warn "app/build.gradle 可能未配置 UTF-8 编码"
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📝 检查 3: 硬编码检测"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# 检查 Kotlin/Java 代码中的硬编码中文
HARDCODED_CN=$(find app/src/main/java -name "*.kt" -o -name "*.java" | xargs grep -n "\"[^\"]*[\u4e00-\u9fa5]" 2>/dev/null | wc -l)
if [ "$HARDCODED_CN" -eq 0 ]; then
    check_pass "未发现硬编码中文 (Java/Kotlin)"
else
    check_warn "发现 $HARDCODED_CN 处可能的硬编码中文 (需要手动检查)"
fi

# 检查 Kotlin/Java 代码中的硬编码 Emoji
HARDCODED_EMOJI=$(find app/src/main/java -name "*.kt" -o -name "*.java" | xargs grep -nP '".*[\x{1F300}-\x{1F9FF}].*"' 2>/dev/null | wc -l)
if [ "$HARDCODED_EMOJI" -eq 0 ]; then
    check_pass "未发现硬编码 Emoji (Java/Kotlin)"
else
    check_warn "发现 $HARDCODED_EMOJI 处可能的硬编码 Emoji (需要手动检查)"
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📱 检查 4: XML 资源文件"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

if [ -f "app/src/main/res/values/strings.xml" ]; then
    check_pass "strings.xml 文件存在"
    
    # 检查 strings.xml 是否包含 UTF-8 声明
    if head -1 app/src/main/res/values/strings.xml | grep -q "utf-8"; then
        check_pass "strings.xml 包含 UTF-8 编码声明"
    else
        check_warn "strings.xml 可能缺少 UTF-8 编码声明"
    fi
    
    # 统计字符串资源数量
    STRING_COUNT=$(grep -c "<string name=" app/src/main/res/values/strings.xml)
    echo -e "${GREEN}ℹ️  INFO${NC}: strings.xml 包含 $STRING_COUNT 个字符串资源"
else
    check_fail "strings.xml 文件不存在"
fi

# 检查布局文件中的硬编码文本 (android:text)
HARDCODED_XML=$(find app/src/main/res/layout -name "*.xml" | xargs grep 'android:text="[^@]' 2>/dev/null | grep -v 'tools:text' | wc -l)
if [ "$HARDCODED_XML" -eq 0 ]; then
    check_pass "布局文件未发现硬编码文本"
else
    check_warn "布局文件发现 $HARDCODED_XML 处可能的硬编码文本"
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📚 检查 5: 文档文件"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

if [ -f "CODING_STANDARDS.md" ]; then
    check_pass "编码规范文档存在"
else
    check_warn "编码规范文档不存在"
fi

if [ -f "QUICK_REFERENCE.md" ]; then
    check_pass "快速参考文档存在"
else
    check_warn "快速参考文档不存在"
fi

if [ -f "UTF8_IMPLEMENTATION_SUMMARY.md" ]; then
    check_pass "实施总结文档存在"
else
    check_warn "实施总结文档不存在"
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📊 验证总结"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo -e "${GREEN}✅ 通过: $PASS${NC}"
echo -e "${YELLOW}⚠️  警告: $WARN${NC}"
echo -e "${RED}❌ 失败: $FAIL${NC}"
echo ""

# 总体结果
TOTAL=$((PASS + WARN + FAIL))
if [ "$FAIL" -eq 0 ]; then
    if [ "$WARN" -eq 0 ]; then
        echo -e "${GREEN}🎉 完美！所有检查都通过了！${NC}"
        exit 0
    else
        echo -e "${YELLOW}⚠️  大部分检查通过，但有一些警告需要注意${NC}"
        exit 0
    fi
else
    echo -e "${RED}❌ 发现错误，请检查失败的项目${NC}"
    exit 1
fi

