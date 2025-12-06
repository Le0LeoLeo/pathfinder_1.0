#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Android Debug Tool - Python 版本
專為 Cursor IDE 優化，讓 AI 能直接看到 Logcat 輸出
"""

import subprocess
import time
import sys
import os
import signal
from datetime import datetime

# ================= 配置區域 (Configuration) =================

# [必填] 您的 APP 包名
PACKAGE_NAME = "com.interviewapp"

# [必填] APK 檔案路徑 (建議使用絕對路徑，避免找不到)
# 如果是 Windows路徑，請用 r"..." 或雙反斜線 \\
APK_PATH = r"app\build\outputs\apk\debug\app-debug.apk"

# [選填] 啟動 Activity (通常是 .MainActivity)
MAIN_ACTIVITY = ".MainActivity"

# [選填] ADB 命令路徑 (如果 adb 不在環境變數中，請填寫絕對路徑)
# 例如: r"C:\Users\User\AppData\Local\Android\Sdk\platform-tools\adb.exe"
ADB_CMD = "adb" 

# [選填] 日誌過濾關鍵字 (除了包名外，還想看到的關鍵字)
FILTER_KEYWORDS = [
    PACKAGE_NAME,
    "AndroidRuntime",      # 崩潰訊息
    "System.err",          # 錯誤輸出
    "FATAL",               # 致命錯誤
    "InterviewActivity",   # 您的 Activity
    "BaiduAIService",      # 百度 AI 服務
    "TTSService",          # 語音服務
    "RecordingService",    # 錄音服務
    "E/",                  # Error 級別
]

# [選填] 是否保存日誌到文件
SAVE_LOG = True
LOG_DIR = "logs"

# ==========================================================

class Colors:
    """終端機顏色代碼"""
    HEADER = '\033[95m'
    OKBLUE = '\033[94m'
    OKCYAN = '\033[96m'
    OKGREEN = '\033[92m'
    WARNING = '\033[93m'
    FAIL = '\033[91m'
    ENDC = '\033[0m'
    BOLD = '\033[1m'
    UNDERLINE = '\033[4m'

def print_colored(text, color=Colors.ENDC):
    """彩色輸出"""
    print(f"{color}{text}{Colors.ENDC}")
    sys.stdout.flush()

def run_command(command, show_output=True, check_error=False):
    """執行命令並返回結果"""
    try:
        result = subprocess.run(
            command, 
            shell=True, 
            check=False, 
            stdout=subprocess.PIPE, 
            stderr=subprocess.PIPE,
            text=True,
            encoding='utf-8',
            errors='ignore'  # 忽略編碼錯誤
        )
        if show_output and result.stdout:
            print(result.stdout.strip())
            sys.stdout.flush()
        if check_error and result.stderr and result.returncode != 0:
            print_colored(f"錯誤輸出: {result.stderr.strip()}", Colors.FAIL)
        return result
    except Exception as e:
        print_colored(f"❌ 執行錯誤: {e}", Colors.FAIL)
        return None

def check_adb():
    """檢查 ADB 工具"""
    print_colored("🔍 檢查 ADB 工具...", Colors.OKCYAN)
    res = run_command(f"{ADB_CMD} version", show_output=False)
    if res and res.returncode == 0:
        version_line = res.stdout.splitlines()[0] if res.stdout.splitlines() else "未知版本"
        print_colored(f"✅ ADB 已就緒: {version_line}", Colors.OKGREEN)
        return True
    else:
        print_colored("❌ 找不到 ADB！", Colors.FAIL)
        print("💡 提示: 請確認 Android SDK Platform-tools 已安裝且在 PATH 環境變數中。")
        print(f"💡 或者在腳本上方的 ADB_CMD 變數中填寫 adb.exe 的完整路徑。")
        print(f"💡 例如: ADB_CMD = r\"C:\\Users\\YourName\\AppData\\Local\\Android\\Sdk\\platform-tools\\adb.exe\"")
        return False

def check_device():
    """檢查設備連接"""
    print_colored("📱 檢查設備連接...", Colors.OKCYAN)
    res = run_command(f"{ADB_CMD} devices", show_output=False)
    if res and "device\n" in res.stdout.replace("\r\n", "\n"):
        # 顯示設備信息
        devices = [line for line in res.stdout.splitlines() if '\tdevice' in line]
        for device in devices:
            device_id = device.split('\t')[0]
            print_colored(f"✅ 設備已連接: {device_id}", Colors.OKGREEN)
            
            # 獲取設備詳細信息
            model = run_command(f"{ADB_CMD} -s {device_id} shell getprop ro.product.model", show_output=False)
            android_ver = run_command(f"{ADB_CMD} -s {device_id} shell getprop ro.build.version.release", show_output=False)
            
            if model and model.stdout:
                print(f"   型號: {model.stdout.strip()}")
            if android_ver and android_ver.stdout:
                print(f"   Android 版本: {android_ver.stdout.strip()}")
        return True
    else:
        print_colored("❌ 未檢測到設備！", Colors.FAIL)
        print("💡 請檢查:")
        print("   1. USB 連接是否正常")
        print("   2. 手機是否開啟 USB 調試")
        print("   3. 是否授權此電腦進行調試")
        print("   4. 模擬器是否正在運行")
        return False

def check_apk():
    """檢查 APK 文件"""
    print_colored(f"📦 檢查 APK 文件...", Colors.OKCYAN)
    
    # 嘗試多種路徑
    possible_paths = [
        APK_PATH,
        os.path.join(os.getcwd(), APK_PATH),
    ]
    
    for path in possible_paths:
        if os.path.exists(path):
            size = os.path.getsize(path) / (1024 * 1024)  # MB
            print_colored(f"✅ APK 文件存在: {path}", Colors.OKGREEN)
            print(f"   大小: {size:.2f} MB")
            return path
    
    print_colored(f"⚠️ 警告: 找不到 APK 檔案", Colors.WARNING)
    print(f"   預期路徑: {APK_PATH}")
    print(f"   當前目錄: {os.getcwd()}")
    print("💡 提示: 請先編譯 APK，或修改腳本中的 APK_PATH")
    return APK_PATH  # 仍然返回，讓 adb install 自己報錯

def setup_log_file():
    """設置日誌文件"""
    if not SAVE_LOG:
        return None
    
    # 創建 logs 目錄
    if not os.path.exists(LOG_DIR):
        os.makedirs(LOG_DIR)
    
    # 生成日誌文件名
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    log_file = os.path.join(LOG_DIR, f"debug_{timestamp}.log")
    
    print_colored(f"📝 日誌將保存到: {log_file}", Colors.OKCYAN)
    return open(log_file, 'w', encoding='utf-8')

def should_show_line(line):
    """判斷是否應該顯示這行日誌"""
    # 空行不顯示
    if not line.strip():
        return False
    
    # 檢查是否包含任何關鍵字
    for keyword in FILTER_KEYWORDS:
        if keyword in line:
            return True
    
    return False

def format_log_line(line):
    """格式化日誌行，添加顏色"""
    # 錯誤訊息用紅色
    if any(keyword in line for keyword in ['E/', 'FATAL', 'Error', 'Exception', 'Crash']):
        return f"{Colors.FAIL}{line}{Colors.ENDC}"
    # 警告訊息用黃色
    elif 'W/' in line or 'Warning' in line:
        return f"{Colors.WARNING}{line}{Colors.ENDC}"
    # 重要訊息用綠色
    elif any(keyword in line for keyword in ['I/', 'Info', PACKAGE_NAME]):
        return f"{Colors.OKGREEN}{line}{Colors.ENDC}"
    # 其他訊息正常顯示
    else:
        return line

def main():
    """主函數"""
    print_colored("=" * 60, Colors.BOLD)
    print_colored("🚀 Android Debug Tool (Python 版本)", Colors.BOLD)
    print_colored(f"📦 目標應用: {PACKAGE_NAME}", Colors.BOLD)
    print_colored("=" * 60, Colors.BOLD)
    print()

    # 1. 環境檢查
    if not check_adb():
        return
    
    if not check_device():
        return
    
    apk_path = check_apk()
    print()

    # 2. 卸載舊版
    print_colored(f"🗑️  正在卸載舊版本...", Colors.OKCYAN)
    uninstall_res = run_command(f"{ADB_CMD} uninstall {PACKAGE_NAME}", show_output=False)
    if uninstall_res and "Success" in uninstall_res.stdout:
        print_colored("✅ 卸載成功", Colors.OKGREEN)
    else:
        print("ℹ️  未安裝舊版本或卸載失敗（可忽略）")
    print()

    # 3. 安裝新版
    print_colored(f"📦 正在安裝 APK...", Colors.OKCYAN)
    install_res = run_command(f'{ADB_CMD} install -r "{apk_path}"', show_output=True, check_error=True)
    
    if not install_res or install_res.returncode != 0:
        print_colored("❌ 安裝失敗！", Colors.FAIL)
        print("💡 可能的原因:")
        print("   1. APK 文件不存在或損壞")
        print("   2. 設備存儲空間不足")
        print("   3. 簽名問題")
        print("   4. 設備不支援該應用")
        return
    
    print_colored("✅ 安裝成功", Colors.OKGREEN)
    print()

    # 4. 啟動應用
    print_colored(f"🚀 正在啟動應用...", Colors.OKCYAN)
    activity_name = f"{PACKAGE_NAME}/{PACKAGE_NAME}{MAIN_ACTIVITY}"
    start_res = run_command(f'{ADB_CMD} shell am start -n "{activity_name}"', show_output=False)
    
    if start_res and start_res.returncode == 0:
        print_colored("✅ 應用已啟動", Colors.OKGREEN)
    else:
        print_colored("⚠️ 啟動可能失敗，請檢查 Activity 名稱", Colors.WARNING)
        print(f"   嘗試啟動: {activity_name}")
    
    # 等待應用初始化
    print("⏳ 等待應用初始化...")
    time.sleep(2)
    print()

    # 5. 監控 Logcat
    print_colored("=" * 60, Colors.BOLD)
    print_colored("📝 開始監控 Logcat (按 Ctrl+C 停止)", Colors.BOLD)
    print_colored("=" * 60, Colors.BOLD)
    print_colored(f"🔍 過濾關鍵字: {', '.join(FILTER_KEYWORDS[:5])}...", Colors.OKCYAN)
    print()
    
    # 清除舊日誌
    run_command(f"{ADB_CMD} logcat -c", show_output=False)
    
    # 設置日誌文件
    log_file = setup_log_file()
    
    try:
        # 使用 Popen 實時輸出日誌
        process = subprocess.Popen(
            f"{ADB_CMD} logcat -v threadtime",
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True,
            encoding='utf-8',
            errors='ignore',
            shell=True,
            bufsize=1  # 行緩衝
        )

        line_count = 0
        while True:
            output = process.stdout.readline()
            
            # 進程結束
            if output == '' and process.poll() is not None:
                break
            
            if output:
                line = output.strip()
                
                # 過濾並顯示
                if should_show_line(line):
                    formatted_line = format_log_line(line)
                    print(formatted_line)
                    sys.stdout.flush()  # 立即刷新，讓 AI 能看到
                    
                    # 保存到文件
                    if log_file:
                        log_file.write(line + '\n')
                        log_file.flush()
                    
                    line_count += 1

    except KeyboardInterrupt:
        print()
        print_colored("=" * 60, Colors.BOLD)
        print_colored("🛑 停止監控", Colors.WARNING)
        print_colored(f"📊 共顯示 {line_count} 行日誌", Colors.OKCYAN)
        if log_file:
            print_colored(f"💾 日誌已保存到: {log_file.name}", Colors.OKGREEN)
        print_colored("=" * 60, Colors.BOLD)
        process.terminate()
    
    finally:
        if log_file:
            log_file.close()

if __name__ == "__main__":
    try:
        main()
    except Exception as e:
        print_colored(f"❌ 發生未預期的錯誤: {e}", Colors.FAIL)
        import traceback
        traceback.print_exc()

