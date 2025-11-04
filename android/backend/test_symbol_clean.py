#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""测试符号清理效果"""

import sys
import os

# 添加当前目录到路径
sys.path.insert(0, os.path.dirname(__file__))

from macau_education_qa_system import MacauEducationQASystem

def test_context_building():
    """测试数据库上下文构建是否包含符号"""
    print("=" * 60)
    print("测试数据库上下文构建 - 符号清理验证")
    print("=" * 60)
    print()
    
    try:
        # 初始化系统
        print("初始化系统...")
        system = MacauEducationQASystem()
        print("✅ 系统初始化成功")
        print()
        
        # 构建上下文
        print("构建数据库上下文...")
        context = system._build_context_from_database("升学途径")
        print("✅ 上下文构建成功")
        print()
        
        # 检查符号
        print("-" * 60)
        print("符号检查结果：")
        print("-" * 60)
        
        has_markdown_bold = "**" in context
        has_markdown_header = "##" in context
        
        # 检查常见表情符号
        emojis = ["✨", "📚", "📊", "🎓", "💡", "🎯", "⚠️", "🤔", "🌏", 
                  "✅", "👤", "🏫", "📋", "3️⃣", "4️⃣", "5️⃣"]
        found_emojis = [emoji for emoji in emojis if emoji in context]
        
        print(f"1. Markdown粗体符号 (**): {'❌ 发现' if has_markdown_bold else '✅ 无'}")
        print(f"2. Markdown标题符号 (##): {'❌ 发现' if has_markdown_header else '✅ 无'}")
        print(f"3. 表情符号: {'❌ 发现 ' + ', '.join(found_emojis) if found_emojis else '✅ 无'}")
        print()
        
        # 显示上下文片段
        print("-" * 60)
        print("上下文内容预览（前1000字符）：")
        print("-" * 60)
        print(context[:1000])
        print()
        print("..." if len(context) > 1000 else "")
        print()
        
        # 总结
        print("=" * 60)
        if not has_markdown_bold and not has_markdown_header and not found_emojis:
            print("✅ 测试通过：数据库上下文已清理所有符号！")
        else:
            print("❌ 测试失败：数据库上下文仍包含符号")
            print("   请检查 _build_context_from_database() 函数")
        print("=" * 60)
        
        return not (has_markdown_bold or has_markdown_header or found_emojis)
        
    except Exception as e:
        print(f"❌ 测试出错: {str(e)}")
        import traceback
        traceback.print_exc()
        return False

def test_welcome_message():
    """测试欢迎消息是否包含符号"""
    print()
    print("=" * 60)
    print("测试欢迎消息 - 符号清理验证")
    print("=" * 60)
    print()
    
    try:
        # 初始化系统
        system = MacauEducationQASystem()
        welcome = system.welcome_message
        
        # 检查符号
        print("-" * 60)
        print("符号检查结果：")
        print("-" * 60)
        
        has_markdown_bold = "**" in welcome
        has_markdown_header = "##" in welcome
        
        emojis = ["✨", "📚", "📊", "🎓", "💡", "🎯", "⚠️", "🤔", "🌏", 
                  "✅", "👤", "🏫", "📋", "3️⃣", "4️⃣", "5️⃣"]
        found_emojis = [emoji for emoji in emojis if emoji in welcome]
        
        print(f"1. Markdown粗体符号 (**): {'❌ 发现' if has_markdown_bold else '✅ 无'}")
        print(f"2. Markdown标题符号 (##): {'❌ 发现' if has_markdown_header else '✅ 无'}")
        print(f"3. 表情符号: {'❌ 发现 ' + ', '.join(found_emojis) if found_emojis else '✅ 无'}")
        print()
        
        # 显示欢迎消息
        print("-" * 60)
        print("欢迎消息内容：")
        print("-" * 60)
        print(welcome)
        print()
        
        # 总结
        print("=" * 60)
        if not has_markdown_bold and not has_markdown_header and not found_emojis:
            print("✅ 测试通过：欢迎消息已清理所有符号！")
        else:
            print("❌ 测试失败：欢迎消息仍包含符号")
        print("=" * 60)
        
        return not (has_markdown_bold or has_markdown_header or found_emojis)
        
    except Exception as e:
        print(f"❌ 测试出错: {str(e)}")
        import traceback
        traceback.print_exc()
        return False

if __name__ == "__main__":
    print()
    print("╔" + "=" * 58 + "╗")
    print("║" + " " * 10 + "澳门升学AI - 符号清理测试" + " " * 21 + "║")
    print("╚" + "=" * 58 + "╝")
    print()
    
    # 运行测试
    test1_passed = test_context_building()
    test2_passed = test_welcome_message()
    
    # 最终总结
    print()
    print("╔" + "=" * 58 + "╗")
    print("║" + " " * 22 + "测试总结" + " " * 28 + "║")
    print("╠" + "=" * 58 + "╣")
    print(f"║  数据库上下文测试: {'✅ 通过' if test1_passed else '❌ 失败'}" + " " * (38 - len('数据库上下文测试: ')) + "║")
    print(f"║  欢迎消息测试:     {'✅ 通过' if test2_passed else '❌ 失败'}" + " " * (38 - len('欢迎消息测试:     ')) + "║")
    print("╠" + "=" * 58 + "╣")
    
    if test1_passed and test2_passed:
        print("║" + " " * 16 + "✅ 所有测试通过！" + " " * 24 + "║")
        print("║" + " " * 10 + "符号清理工作已成功完成" + " " * 24 + "║")
    else:
        print("║" + " " * 16 + "❌ 部分测试失败" + " " * 24 + "║")
        print("║" + " " * 10 + "请检查代码并重新清理" + " " * 24 + "║")
    
    print("╚" + "=" * 58 + "╝")
    print()
    
    sys.exit(0 if (test1_passed and test2_passed) else 1)


