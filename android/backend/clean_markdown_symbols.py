#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
清理数据库和欢迎语中的 Markdown 符号
"""

import json
import re
import os
from pathlib import Path

def clean_text(text):
    """清理文本中的 Markdown 符号"""
    if not isinstance(text, str):
        return text
    
    # 移除 ** 粗体符号
    text = re.sub(r'\*\*([^*]+?)\*\*', r'\1', text)
    
    # 移除孤立的 **
    text = re.sub(r'\*\*', '', text)
    
    # 移除 ## 标题符号
    text = re.sub(r'^#{1,6}\s+', '', text, flags=re.MULTILINE)
    
    # 移除行内的 ##
    text = re.sub(r'##\s*', '', text)
    
    # 移除 ` 代码符号
    text = re.sub(r'`([^`]+?)`', r'\1', text)
    
    # 移除孤立的 `
    text = re.sub(r'`', '', text)
    
    # 移除 _ 斜体符号
    text = re.sub(r'_([^_]+?)_', r'\1', text)
    
    # 移除多余的空行
    text = re.sub(r'\n{3,}', '\n\n', text)
    
    return text.strip()

def clean_dict(data):
    """递归清理字典中的所有字符串值"""
    if isinstance(data, dict):
        return {key: clean_dict(value) for key, value in data.items()}
    elif isinstance(data, list):
        return [clean_dict(item) for item in data]
    elif isinstance(data, str):
        return clean_text(data)
    else:
        return data

def backup_file(file_path):
    """备份文件"""
    backup_path = f"{file_path}.backup"
    if os.path.exists(file_path):
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        with open(backup_path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"✅ 已备份: {backup_path}")
        return True
    return False

def clean_json_file(file_path):
    """清理 JSON 文件中的 Markdown 符号"""
    print(f"\n📂 处理文件: {file_path}")
    
    if not os.path.exists(file_path):
        print(f"❌ 文件不存在: {file_path}")
        return False
    
    # 备份原文件
    backup_file(file_path)
    
    # 读取 JSON
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            data = json.load(f)
        
        # 清理数据
        cleaned_data = clean_dict(data)
        
        # 写回文件
        with open(file_path, 'w', encoding='utf-8') as f:
            json.dump(cleaned_data, f, ensure_ascii=False, indent=2)
        
        print(f"✅ 已清理: {file_path}")
        return True
        
    except Exception as e:
        print(f"❌ 处理失败: {e}")
        return False

def clean_python_file_welcome_message(file_path):
    """清理 Python 文件中的欢迎消息"""
    print(f"\n📂 处理文件: {file_path}")
    
    if not os.path.exists(file_path):
        print(f"❌ 文件不存在: {file_path}")
        return False
    
    # 备份原文件
    backup_file(file_path)
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 查找欢迎消息的位置
        pattern = r'(welcome_message\s*=\s*""")(.*?)(""")'
        
        def replace_welcome(match):
            prefix = match.group(1)
            message = match.group(2)
            suffix = match.group(3)
            
            # 清理消息内容
            cleaned_message = clean_text(message)
            
            return prefix + cleaned_message + suffix
        
        # 替换
        new_content = re.sub(pattern, replace_welcome, content, flags=re.DOTALL)
        
        # 写回文件
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        
        print(f"✅ 已清理欢迎消息: {file_path}")
        return True
        
    except Exception as e:
        print(f"❌ 处理失败: {e}")
        return False

def preview_changes(file_path):
    """预览更改"""
    print(f"\n🔍 预览更改: {file_path}")
    
    if not os.path.exists(file_path):
        return
    
    backup_path = f"{file_path}.backup"
    if not os.path.exists(backup_path):
        print("⚠️  没有备份文件")
        return
    
    with open(backup_path, 'r', encoding='utf-8') as f:
        old_content = f.read()
    
    with open(file_path, 'r', encoding='utf-8') as f:
        new_content = f.read()
    
    if old_content == new_content:
        print("✅ 文件内容没有变化")
    else:
        print("📝 文件已更改")
        
        # 显示符号数量变化
        old_stars = old_content.count('**')
        new_stars = new_content.count('**')
        old_hashes = old_content.count('##')
        new_hashes = new_content.count('##')
        
        print(f"  ** 符号: {old_stars} → {new_stars} (减少 {old_stars - new_stars})")
        print(f"  ## 符号: {old_hashes} → {new_hashes} (减少 {old_hashes - new_hashes})")

def main():
    """主函数"""
    print("=" * 60)
    print("🧹 清理数据库和欢迎语中的 Markdown 符号")
    print("=" * 60)
    
    # 文件列表
    files_to_clean = [
        {
            "path": "澳門升學數據庫.json",
            "type": "json",
            "description": "升学数据库"
        },
        {
            "path": "holland_riasec_majors_database.json",
            "type": "json",
            "description": "霍兰德专业数据库"
        },
        {
            "path": "macau_education_qa_system.py",
            "type": "python",
            "description": "QA系统（欢迎消息）"
        }
    ]
    
    # 处理每个文件
    success_count = 0
    for file_info in files_to_clean:
        file_path = file_info["path"]
        file_type = file_info["type"]
        description = file_info["description"]
        
        print(f"\n{'='*60}")
        print(f"📋 {description}")
        print(f"{'='*60}")
        
        if file_type == "json":
            if clean_json_file(file_path):
                success_count += 1
                preview_changes(file_path)
        elif file_type == "python":
            if clean_python_file_welcome_message(file_path):
                success_count += 1
                preview_changes(file_path)
    
    # 总结
    print(f"\n{'='*60}")
    print(f"✨ 清理完成！")
    print(f"{'='*60}")
    print(f"✅ 成功处理: {success_count}/{len(files_to_clean)} 个文件")
    print(f"\n💾 备份文件已保存（*.backup）")
    print(f"⚠️  如果需要恢复，可以将 .backup 文件重命名回原文件名")
    print(f"\n📝 建议：")
    print(f"  1. 检查清理后的文件")
    print(f"  2. 运行测试验证功能正常")
    print(f"  3. 重启服务应用更改")

if __name__ == "__main__":
    main()


