#!/usr/bin/env python3
"""
测试文本清理器是否能正确移除 ** 符号
"""

from text_cleaner import TextCleaner

def test_bold_removal():
    """测试 ** 符号移除"""
    
    test_cases = [
        {
            "name": "配对的粗体符号",
            "input": "**內地保送機會分析**",
            "expected": "內地保送機會分析"
        },
        {
            "name": "多个粗体符号",
            "input": "**保送生招生**：最主流選擇，2025年錄取1301人",
            "expected": "保送生招生：最主流選擇，2025年錄取1301人"
        },
        {
            "name": "嵌套粗体符号",
            "input": "**全國聯招**：2025年**134人報名僅6人錄取**（錄取率4.5%），競爭激烈",
            "expected": "全國聯招：2025年134人報名僅6人錄取（錄取率4.5%），競爭激烈"
        },
        {
            "name": "完整段落",
            "input": """**內地保送機會分析**

**保送生招生**：最主流選擇，2025年錄取1301人，囊括相當多優質985/211名校（錄取率4.5%），競爭較為激烈

• **院校自主招生**：部分985院校直接招生名額""",
            "expected": """內地保送機會分析
保送生招生：最主流選擇，2025年錄取1301人，囊括相當多優質985/211名校（錄取率4.5%），競爭較為激烈
• 院校自主招生：部分985院校直接招生名額"""
        },
        {
            "name": "孤立的星号",
            "input": "這是**重要的**，還有**這個**也很重要",
            "expected": "這是重要的，還有這個也很重要"
        },
        {
            "name": "混合格式",
            "input": "## **標題** 和 **內容**\n\n• **項目1**\n• **項目2**",
            "expected": "標題 和 內容\n• 項目1\n• 項目2"
        }
    ]
    
    print("=" * 70)
    print("测试文本清理器 - ** 符号移除")
    print("=" * 70)
    
    all_passed = True
    
    for i, test in enumerate(test_cases, 1):
        print(f"\n测试 {i}: {test['name']}")
        print("-" * 70)
        print(f"输入：{repr(test['input'])}")
        
        result = TextCleaner.clean_for_app(test['input'])
        
        print(f"\n输出：{repr(result)}")
        print(f"期望：{repr(test['expected'])}")
        
        passed = result == test['expected']
        print(f"\n结果：{'✓ 通过' if passed else '✗ 失败'}")
        
        if not passed:
            all_passed = False
            print("\n差异:")
            print(f"  实际长度: {len(result)}")
            print(f"  期望长度: {len(test['expected'])}")
            print(f"\n  实际内容:\n{result}")
            print(f"\n  期望内容:\n{test['expected']}")
            
            # 显示字符差异
            for j, (c1, c2) in enumerate(zip(result, test['expected'])):
                if c1 != c2:
                    print(f"  第 {j} 个字符不同: 实际='{c1}' ({ord(c1)}), 期望='{c2}' ({ord(c2)})")
    
    print("\n" + "=" * 70)
    if all_passed:
        print("✓ 所有测试通过！")
    else:
        print("✗ 有测试失败")
    print("=" * 70)
    
    return all_passed


if __name__ == "__main__":
    success = test_bold_removal()
    exit(0 if success else 1)


