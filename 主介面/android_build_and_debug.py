#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Android 編譯並調試工具 - Python 版
功能：調用 编译.cmd 編譯 → 安裝 → 啟動 → 監控日誌
"""

import subprocess
import sys
import os
import time
from datetime import datetime
import re

# ================= 配置區域 =================

# [必填] 您的 APP 包名
PACKAGE_NAME = "com.interviewapp"

# [必填] APK 檔案路徑
APK_PATH = r"app\build\outputs\apk\debug\app-debug.apk"

# [選填] 啟動 Activity（相對於包名）
MAIN_ACTIVITY = ".MainActivity"

# [選填] ADB 命令路徑
ADB_CMD = "adb"
# 如果找不到 adb，可以設置完整路徑：
# ADB_CMD = r"C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools\adb.exe"

# [選填] 編譯腳本路徑
BUILD_SCRIPT = r"编译.cmd"

# [選填] 日誌過濾關鍵字
FILTER_KEYWORDS = [
    PACKAGE_NAME,
    "AndroidRuntime",      # 崩潰訊息
    "System.err",          # 錯誤輸出
    "FATAL",               # 致命錯誤
    "InterviewActivity",   # 您的 Activity
    "BaiduAIService",      # AI 服務
    "TTSService",          # 語音服務
    "E/",                  # Error 級別
]

# [選填] 是否保存日誌到文件
SAVE_LOG = True
LOG_DIR = "logs"

# [選填] 是否編譯
BUILD_BEFORE_DEBUG = True

# ================= 顏色定義 =================

class Colors:
    """ANSI 顏色代碼"""
    RESET = '\033[0m'
    BOLD = '\033[1m'
    
    # 前景色
    BLACK = '\033[30m'
    RED = '\033[31m'
    GREEN = '\033[32m'
    YELLOW = '\033[33m'
    BLUE = '\033[34m'
    MAGENTA = '\033[35m'
    CYAN = '\033[36m'
    WHITE = '\033[37m'
    
    # 背景色
    BG_RED = '\033[41m'
    BG_GREEN = '\033[42m'
    BG_YELLOW = '\033[43m'

# ================= 輔助函數 =================

def print_header(text):
    """打印標題"""
    print()
    print("=" * 70)
    print(f"  {text}")
    print("=" * 70)
    print()

def print_step(step_num, total_steps, text):
    """打印步驟"""
    print()
    print(f"┌{'─' * 68}┐")
    print(f"│  步驟 {step_num}/{total_steps}: {text:<55}│")
    print(f"└{'─' * 68}┘")
    print()

def print_success(text):
    """打印成功訊息"""
    print(f"{Colors.GREEN}✅ {text}{Colors.RESET}")

def print_error(text):
    """打印錯誤訊息"""
    print(f"{Colors.RED}❌ {text}{Colors.RESET}")

def print_warning(text):
    """打印警告訊息"""
    print(f"{Colors.YELLOW}⚠️  {text}{Colors.RESET}")

def print_info(text):
    """打印訊息"""
    print(f"{Colors.CYAN}ℹ️  {text}{Colors.RESET}")

def run_command(cmd, check=True, capture_output=False):
    """執行命令"""
    try:
        if capture_output:
            result = subprocess.run(
                cmd,
                shell=True,
                check=check,
                capture_output=True,
                text=True,
                encoding='utf-8',
                errors='ignore'
            )
            return result
        else:
            result = subprocess.run(cmd, shell=True, check=check)
            return result
    except subprocess.CalledProcessError as e:
        if check:
            raise
        return None

def colorize_log(line):
    """為日誌行添加顏色"""
    line_upper = line.upper()
    
    # 錯誤（紅色）
    if any(keyword in line_upper for keyword in ['ERROR', 'FATAL', 'EXCEPTION', 'CRASH', 'E/']):
        return f"{Colors.RED}{line}{Colors.RESET}"
    
    # 警告（黃色）
    if any(keyword in line_upper for keyword in ['WARN', 'WARNING', 'W/']):
        return f"{Colors.YELLOW}{line}{Colors.RESET}"
    
    # 重要訊息（綠色）
    if any(keyword in line for keyword in [PACKAGE_NAME, 'I/']):
        return f"{Colors.GREEN}{line}{Colors.RESET}"
    
    # 一般訊息
    return line

def should_show_log(line):
    """判斷是否應該顯示這行日誌"""
    if not FILTER_KEYWORDS:
        return True
    
    line_lower = line.lower()
    return any(keyword.lower() in line_lower for keyword in FILTER_KEYWORDS)

# ================= 主要功能 =================

def check_build_script():
    """檢查編譯腳本"""
    print_info("檢查編譯腳本...")
    
    if not os.path.exists(BUILD_SCRIPT):
        print_error(f"找不到編譯腳本: {BUILD_SCRIPT}")
        print_info("請確認您在正確的專案目錄中")
        return False
    
    print_success(f"找到編譯腳本: {BUILD_SCRIPT}")
    return True

def build_apk():
    """調用 编译.cmd 編譯 APK"""
    print_info("開始編譯 APK...")
    print_info(f"調用腳本: {BUILD_SCRIPT}")
    print()
    
    try:
        # 調用原有的編譯腳本
        result = subprocess.run(BUILD_SCRIPT, shell=True)
        
        if result.returncode != 0:
            print()
            print_error("編譯失敗！")
            print_info("請檢查上方的編譯錯誤訊息")
            return False
        
        print()
        print_success("編譯成功！")
        
        # 檢查 APK 是否生成
        if os.path.exists(APK_PATH):
            size = os.path.getsize(APK_PATH)
            size_mb = size / (1024 * 1024)
            print_info(f"APK 路徑: {APK_PATH}")
            print_info(f"APK 大小: {size:,} bytes ({size_mb:.2f} MB)")
            return True
        else:
            print_error(f"找不到編譯好的 APK: {APK_PATH}")
            return False
            
    except Exception as e:
        print_error(f"編譯過程出錯: {e}")
        return False

def check_adb():
    """檢查 ADB 是否可用"""
    print_info("檢查 ADB 工具...")
    
    try:
        result = run_command(f"{ADB_CMD} version", capture_output=True)
        version_line = result.stdout.split('\n')[0] if result.stdout else "Unknown"
        print_success(f"ADB 已就緒: {version_line}")
        return True
    except:
        print_error("找不到 ADB！")
        print()
        print_info("請確認：")
        print("   1. 已安裝 Android SDK Platform-tools")
        print("   2. ADB 已加入系統 PATH")
        print("   3. 或在腳本中設置 ADB_CMD 為完整路徑")
        return False

def check_device():
    """檢查設備連接"""
    print_info("檢查設備連接...")
    
    try:
        result = run_command(f"{ADB_CMD} devices", capture_output=True)
        lines = result.stdout.strip().split('\n')
        
        devices = [line for line in lines[1:] if line.strip() and 'device' in line]
        
        if not devices:
            print_error("未檢測到設備！")
            print()
            print_info("請確認：")
            print("   1. 手機已通過 USB 連接")
            print("   2. 手機已開啟 USB 調試")
            print("   3. 已在手機上授權此電腦")
            print()
            print_info("可以執行以下命令重試：")
            print(f"   {ADB_CMD} kill-server")
            print(f"   {ADB_CMD} start-server")
            return False
        
        device_id = devices[0].split()[0]
        print_success(f"設備已連接: {device_id}")
        
        # 獲取設備信息
        try:
            model_result = run_command(f"{ADB_CMD} shell getprop ro.product.model", capture_output=True)
            android_result = run_command(f"{ADB_CMD} shell getprop ro.build.version.release", capture_output=True)
            
            model = model_result.stdout.strip() if model_result else "Unknown"
            android_version = android_result.stdout.strip() if android_result else "Unknown"
            
            print_info(f"設備型號: {model}")
            print_info(f"Android 版本: {android_version}")
        except:
            pass
        
        return True
    except Exception as e:
        print_error(f"檢查設備時出錯: {e}")
        return False

def check_apk():
    """檢查 APK 文件"""
    print_info("檢查 APK 文件...")
    
    if not os.path.exists(APK_PATH):
        print_error(f"找不到 APK 文件: {APK_PATH}")
        print()
        print_info("請先編譯 APK")
        return False
    
    size = os.path.getsize(APK_PATH)
    size_mb = size / (1024 * 1024)
    
    print_success("APK 文件存在")
    print_info(f"路徑: {APK_PATH}")
    print_info(f"大小: {size:,} bytes ({size_mb:.2f} MB)")
    
    return True

def uninstall_app():
    """卸載舊版本"""
    print_info("卸載舊版本...")
    
    try:
        result = run_command(f"{ADB_CMD} uninstall {PACKAGE_NAME}", check=False, capture_output=True)
        
        if result and "Success" in result.stdout:
            print_success("已卸載舊版本")
        else:
            print_warning("未安裝舊版本（或卸載失敗）")
    except:
        print_warning("卸載時出現問題（可能未安裝舊版本）")

def install_apk():
    """安裝 APK"""
    print_info("安裝 APK...")
    
    try:
        result = run_command(f"{ADB_CMD} install -r \"{APK_PATH}\"", capture_output=True)
        
        if "Success" in result.stdout:
            print_success("安裝成功！")
            return True
        else:
            print_error("安裝失敗！")
            print()
            print("輸出:")
            print(result.stdout)
            if result.stderr:
                print(result.stderr)
            return False
    except Exception as e:
        print_error(f"安裝時出錯: {e}")
        return False

def start_app():
    """啟動應用"""
    print_info("啟動應用...")
    
    try:
        activity = f"{PACKAGE_NAME}{MAIN_ACTIVITY}"
        result = run_command(f"{ADB_CMD} shell am start -n {activity}", capture_output=True)
        
        if "Error" not in result.stdout:
            print_success(f"應用已啟動: {activity}")
            return True
        else:
            print_error("啟動失敗！")
            print()
            print("輸出:")
            print(result.stdout)
            return False
    except Exception as e:
        print_error(f"啟動時出錯: {e}")
        return False

def monitor_logcat():
    """監控 Logcat"""
    print_info("開始監控 Logcat...")
    print_info(f"過濾關鍵字: {', '.join(FILTER_KEYWORDS)}")
    print()
    print(f"{Colors.CYAN}{'=' * 70}{Colors.RESET}")
    print(f"{Colors.CYAN}Logcat 輸出（按 Ctrl+C 停止）{Colors.RESET}")
    print(f"{Colors.CYAN}{'=' * 70}{Colors.RESET}")
    print()
    
    # 準備日誌文件
    log_file = None
    if SAVE_LOG:
        if not os.path.exists(LOG_DIR):
            os.makedirs(LOG_DIR)
        
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        log_filename = os.path.join(LOG_DIR, f"debug_{timestamp}.log")
        log_file = open(log_filename, 'w', encoding='utf-8')
        print_info(f"日誌將保存到: {log_filename}")
        print()
    
    try:
        # 清空 logcat 緩衝區
        run_command(f"{ADB_CMD} logcat -c", check=False)
        
        # 開始監控
        process = subprocess.Popen(
            f"{ADB_CMD} logcat",
            shell=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True,
            encoding='utf-8',
            errors='ignore'
        )
        
        for line in process.stdout:
            line = line.rstrip()
            
            if not line:
                continue
            
            # 保存到文件
            if log_file:
                log_file.write(line + '\n')
                log_file.flush()
            
            # 過濾並顯示
            if should_show_log(line):
                colored_line = colorize_log(line)
                print(colored_line)
                sys.stdout.flush()
        
    except KeyboardInterrupt:
        print()
        print()
        print(f"{Colors.CYAN}{'=' * 70}{Colors.RESET}")
        print_info("監控已停止")
        print(f"{Colors.CYAN}{'=' * 70}{Colors.RESET}")
    finally:
        if log_file:
            log_file.close()
            print_success(f"日誌已保存到: {log_filename}")

# ================= 主程序 =================

def main():
    """主程序"""
    print_header("🚀 Android 編譯並調試工具")
    
    total_steps = 8 if BUILD_BEFORE_DEBUG else 6
    current_step = 0
    
    # 步驟 1: 檢查編譯腳本（如果需要編譯）
    if BUILD_BEFORE_DEBUG:
        current_step += 1
        print_step(current_step, total_steps, "檢查編譯腳本")
        if not check_build_script():
            print_error("編譯腳本檢查失敗！")
            return 1
    
    # 步驟 2: 編譯 APK（如果需要）
    if BUILD_BEFORE_DEBUG:
        current_step += 1
        print_step(current_step, total_steps, "編譯 APK")
        if not build_apk():
            print_error("編譯失敗！")
            return 1
    
    # 步驟 3: 檢查 ADB
    current_step += 1
    print_step(current_step, total_steps, "檢查 ADB")
    if not check_adb():
        return 1
    
    # 步驟 4: 檢查設備
    current_step += 1
    print_step(current_step, total_steps, "檢查設備")
    if not check_device():
        return 1
    
    # 步驟 5: 檢查 APK
    current_step += 1
    print_step(current_step, total_steps, "檢查 APK")
    if not check_apk():
        return 1
    
    # 步驟 6: 卸載舊版本
    current_step += 1
    print_step(current_step, total_steps, "卸載舊版本")
    uninstall_app()
    
    # 步驟 7: 安裝 APK
    current_step += 1
    print_step(current_step, total_steps, "安裝 APK")
    if not install_apk():
        return 1
    
    # 步驟 8: 啟動應用
    current_step += 1
    print_step(current_step, total_steps, "啟動應用")
    if not start_app():
        return 1
    
    # 等待應用啟動
    print()
    print_info("等待應用啟動...")
    time.sleep(2)
    
    # 步驟 9: 監控 Logcat
    print_step(current_step + 1, total_steps + 1, "監控 Logcat")
    monitor_logcat()
    
    print()
    print_header("🎉 調試完成")
    
    return 0

if __name__ == "__main__":
    try:
        sys.exit(main())
    except KeyboardInterrupt:
        print()
        print()
        print_info("程序已中斷")
        sys.exit(0)
    except Exception as e:
        print()
        print_error(f"發生錯誤: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)
