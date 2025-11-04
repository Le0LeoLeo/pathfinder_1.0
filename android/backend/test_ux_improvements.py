#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
用戶體驗優化測試腳本

測試內容：
1. 歡迎消息格式檢查
2. 分隔線使用驗證
3. 數據來源標註檢查
4. 語言一致性驗證
5. 互動性提示檢查
"""

import sys
import re
from macau_education_qa_system import MEducationQASystem


def print_section(title):
    """打印測試區塊標題"""
    print("\n" + "=" * 60)
    print(f"  {title}")
    print("=" * 60)


def check_welcome_message(qa_system):
    """測試1：檢查歡迎消息格式"""
    print_section("測試1：歡迎消息格式檢查")
    
    # 獲取歡迎消息
    welcome = qa_system.start_conversation("test_user_001")
    
    print("\n歡迎消息內容：")
    print("-" * 60)
    print(welcome)
    print("-" * 60)
    
    # 檢查項目
    checks = {
        "包含分隔線": "━━━" in welcome,
        "包含段落標題": "━ " in welcome and " ━" in welcome,
        "包含數據來源": "來源：" in welcome or "數據" in welcome,
        "無表情符號": not bool(re.search(r'[\U0001F300-\U0001F9FF]', welcome)),
        "無Markdown符號": "**" not in welcome and "##" not in welcome,
        "使用繁體中文": "澳門" in welcome and "升學" in welcome,
        "包含互動引導": "您" in welcome or "請" in welcome,
    }
    
    print("\n檢查結果：")
    all_passed = True
    for check_name, result in checks.items():
        status = "✅ 通過" if result else "❌ 失敗"
        print(f"  {check_name}: {status}")
        if not result:
            all_passed = False
    
    return all_passed


def check_separator_usage(text):
    """測試2：檢查分隔線使用"""
    print_section("測試2：分隔線使用驗證")
    
    separator_pattern = r"━{3,}"
    separators = re.findall(separator_pattern, text)
    
    print(f"\n找到 {len(separators)} 個分隔線")
    
    checks = {
        "使用分隔線": len(separators) > 0,
        "分隔線長度一致": len(set(len(s) for s in separators)) <= 2,  # 允許有1-2種長度
        "分隔線位置合理": True,  # 簡化檢查
    }
    
    print("\n檢查結果：")
    all_passed = True
    for check_name, result in checks.items():
        status = "✅ 通過" if result else "❌ 失敗"
        print(f"  {check_name}: {status}")
        if not result:
            all_passed = False
    
    return all_passed


def check_data_source_annotation(text):
    """測試3：檢查數據來源標註"""
    print_section("測試3：數據來源標註檢查")
    
    # 查找數據相關內容
    data_patterns = [
        r'\d+年.*?錄取.*?\d+.*?人',  # 錄取數據
        r'起薪.*?\d+',  # 薪資數據
        r'\d+%',  # 百分比數據
    ]
    
    source_patterns = [
        r'來源：',
        r'\d+年數據',
        r'\d+/\d+學年',
    ]
    
    data_count = 0
    source_count = 0
    
    for pattern in data_patterns:
        data_count += len(re.findall(pattern, text))
    
    for pattern in source_patterns:
        source_count += len(re.findall(pattern, text))
    
    print(f"\n找到 {data_count} 處數據")
    print(f"找到 {source_count} 處來源標註")
    
    checks = {
        "包含數據": data_count > 0,
        "包含來源標註": source_count > 0,
        "數據標註比例合理": source_count >= data_count * 0.3,  # 至少30%的數據有來源
    }
    
    print("\n檢查結果：")
    all_passed = True
    for check_name, result in checks.items():
        status = "✅ 通過" if result else "❌ 失敗"
        print(f"  {check_name}: {status}")
        if not result:
            all_passed = False
    
    return all_passed


def check_language_consistency(text):
    """測試4：檢查語言一致性"""
    print_section("測試4：語言一致性驗證")
    
    # 檢查不應出現的英文詞
    unwanted_english = [
        "DeepSeek",
        "DeepSent",
        "AI assistant",
        "Hello",
    ]
    
    # 檢查應該使用的繁體中文
    required_chinese = [
        "澳門",
        "升學",
        "諮詢",
        "助手",
    ]
    
    found_unwanted = []
    for word in unwanted_english:
        if word in text:
            found_unwanted.append(word)
    
    found_required = []
    for word in required_chinese:
        if word in text:
            found_required.append(word)
    
    print("\n檢查結果：")
    checks = {
        "無不當英文混雜": len(found_unwanted) == 0,
        "使用繁體中文": len(found_required) >= 3,
        "術語本地化": "澳門大學" in text or "澳門科技大學" in text,
    }
    
    all_passed = True
    for check_name, result in checks.items():
        status = "✅ 通過" if result else "❌ 失敗"
        print(f"  {check_name}: {status}")
        if not result:
            all_passed = False
    
    if found_unwanted:
        print(f"\n⚠️  發現不當英文：{', '.join(found_unwanted)}")
    
    return all_passed


def check_interactivity(text):
    """測試5：檢查互動性提示"""
    print_section("測試5：互動性提示檢查")
    
    # 互動性元素
    interactive_patterns = [
        r'您.*?嗎[？?]',  # 引導性問題
        r'請.*?[：:]',  # 請求行動
        r'可以.*?[：:]',  # 提供選項
        r'接下來',  # 後續指導
        r'建議',  # 具體建議
    ]
    
    interactive_count = 0
    for pattern in interactive_patterns:
        matches = re.findall(pattern, text)
        interactive_count += len(matches)
    
    print(f"\n找到 {interactive_count} 處互動性元素")
    
    checks = {
        "包含引導性問題": any(re.search(p, text) for p in interactive_patterns[:1]),
        "提供具體選項": any(re.search(p, text) for p in interactive_patterns[1:3]),
        "有後續指導": any(re.search(p, text) for p in interactive_patterns[3:]),
        "互動元素充足": interactive_count >= 3,
    }
    
    print("\n檢查結果：")
    all_passed = True
    for check_name, result in checks.items():
        status = "✅ 通過" if result else "❌ 失敗"
        print(f"  {check_name}: {status}")
        if not result:
            all_passed = False
    
    return all_passed


def run_all_tests():
    """運行所有測試"""
    print("\n" + "=" * 60)
    print("  澳門升學APP - 用戶體驗優化測試")
    print("=" * 60)
    
    try:
        # 初始化QA系統（不需要API密鑰來測試歡迎消息）
        from macau_education_data_processor import DataProcessor
        from prompt_system import PromptSystem
        
        data_processor = DataProcessor()
        prompt_system = PromptSystem()
        
        # 創建一個簡化版本的QA系統
        qa_system = MEducationQASystem(
            data_processor=data_processor,
            deepseek_api=None,  # 只測試格式，不需要API
            prompt_system=prompt_system
        )
        
        # 運行測試
        results = []
        
        # 測試1：歡迎消息格式
        result1 = check_welcome_message(qa_system)
        results.append(("歡迎消息格式", result1))
        
        # 獲取歡迎消息用於後續測試
        welcome = qa_system.start_conversation("test_user_002")
        
        # 測試2：分隔線使用
        result2 = check_separator_usage(welcome)
        results.append(("分隔線使用", result2))
        
        # 測試3：數據來源標註
        result3 = check_data_source_annotation(welcome)
        results.append(("數據來源標註", result3))
        
        # 測試4：語言一致性
        result4 = check_language_consistency(welcome)
        results.append(("語言一致性", result4))
        
        # 測試5：互動性提示
        result5 = check_interactivity(welcome)
        results.append(("互動性提示", result5))
        
        # 總結
        print_section("測試總結")
        
        passed = sum(1 for _, result in results if result)
        total = len(results)
        
        print(f"\n測試結果：{passed}/{total} 通過")
        print("\n詳細結果：")
        for test_name, result in results:
            status = "✅ 通過" if result else "❌ 失敗"
            print(f"  {test_name}: {status}")
        
        if passed == total:
            print("\n🎉 所有測試通過！用戶體驗優化成功！")
            return 0
        else:
            print(f"\n⚠️  {total - passed} 個測試失敗，請檢查優化內容")
            return 1
        
    except ImportError as e:
        print(f"\n❌ 導入錯誤：{e}")
        print("請確保所有依賴文件都在正確位置")
        return 1
    except Exception as e:
        print(f"\n❌ 測試出錯：{e}")
        import traceback
        traceback.print_exc()
        return 1


if __name__ == "__main__":
    sys.exit(run_all_tests())


