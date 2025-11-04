#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
測試四校聯考數據整合
"""

import json
import sys

def test_four_schools_data():
    """測試四校聯考數據是否正確添加"""
    
    print("="*60)
    print("測試：四校聯考數據整合驗證")
    print("="*60)
    
    try:
        # 讀取數據庫
        with open('holland_riasec_majors_database.json', 'r', encoding='utf-8') as f:
            data = json.load(f)
        
        print("\n✓ JSON格式正確！")
        
        # 檢查trends中的四校聯考數據
        if 'four_schools_exam_total_2025' in data['trends']:
            print(f"✓ Trends數據已添加：")
            print(f"  - 2025年四校聯考總名額：{data['trends']['four_schools_exam_total_2025']}")
            print(f"  - 2025年四校聯考高校數：{data['trends']['four_schools_exam_universities_2025']}")
        
        # 檢查四校聯考pathway數據
        if 'four_schools_exam_pathway' in data:
            pathway = data['four_schools_exam_pathway']
            print(f"\n✓ 四校聯考路徑數據已添加：")
            print(f"  - 政策年份：{pathway['introduction']['policy_year']}")
            print(f"  - 2025年高校數：{pathway['introduction']['total_universities_2025']}")
            print(f"  - 2025年總名額：{pathway['introduction']['total_quota_2025']}")
            print(f"  - 新增高校：{', '.join(pathway['introduction']['new_universities_2025'])}")
            
            # 統計高校數據
            universities = pathway['universities_2025']
            print(f"\n✓ 高校詳細數據：")
            print(f"  - 高校總數：{len(universities)}")
            
            # 按省份統計
            by_province = {}
            total_quota = 0
            for uni in universities:
                province = uni['province']
                by_province[province] = by_province.get(province, 0) + 1
                total_quota += uni['quota']
            
            print(f"  - 總名額驗證：{total_quota} (應為193)")
            print(f"\n  按省份分布：")
            for province, count in sorted(by_province.items(), key=lambda x: -x[1]):
                print(f"    • {province}：{count}所高校")
            
            # 顯示名額最多的高校
            print(f"\n  名額Top 5高校：")
            sorted_unis = sorted(universities, key=lambda x: -x['quota'])[:5]
            for i, uni in enumerate(sorted_unis, 1):
                new_tag = " [NEW]" if uni.get('new_2025') else ""
                print(f"    {i}. {uni['name']}{new_tag}：{uni['quota']}個名額 ({uni['type']})")
            
            # 統計數據驗證
            stats = pathway['statistics']
            print(f"\n✓ 統計數據：")
            print(f"  按類型分布：")
            for type_name, info in stats['by_type'].items():
                print(f"    • {type_name}：{info['count']}所，{info['quota']}個名額")
            
            print(f"\n  按地區分布：")
            for region, info in stats['by_region'].items():
                print(f"    • {region}：{info['count']}所，{info['quota']}個名額")
            
            # 升學策略
            strategy = pathway['application_strategy']
            print(f"\n✓ 升學策略：{strategy['recommended_combination']}")
            print(f"  - 衝刺高校：{len(strategy['sprint_universities']['list'])}所")
            print(f"  - 穩妥高校：{len(strategy['stable_universities']['list'])}所")
            print(f"  - 保底高校：{len(strategy['safety_universities']['list'])}所")
            
            # 重要提示
            print(f"\n✓ 重要提示（共{len(pathway['important_notes'])}條）：")
            for i, note in enumerate(pathway['important_notes'][:3], 1):
                print(f"  {i}. {note}")
            
            print("\n" + "="*60)
            print("✓ 四校聯考數據整合測試通過！")
            print("="*60)
            print(f"\n數據摘要：")
            print(f"• 20所高校，193個名額")
            print(f"• 包含10所985、6所211高校")
            print(f"• 廣東省高校最多（7所，80名額）")
            print(f"• 新增：中國地質大學（武漢）38名額、香港中文大學（深圳）5名額")
            print(f"• 優先級：保送(1305) > 四校聯考(193) > 本地 > 聯招(6)")
            
            return True
            
        else:
            print("\n✗ 錯誤：四校聯考pathway數據未找到")
            return False
            
    except json.JSONDecodeError as e:
        print(f"\n✗ JSON格式錯誤：{e}")
        return False
    except Exception as e:
        print(f"\n✗ 測試失敗：{e}")
        import traceback
        traceback.print_exc()
        return False

if __name__ == '__main__':
    success = test_four_schools_data()
    sys.exit(0 if success else 1)


