#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學AI諮詢系統 - Web應用
基於Flask的網頁界面
"""

from flask import Flask, render_template, request, jsonify, session
from flask_cors import CORS
import os
import logging
from datetime import datetime
from macau_education_qa_system import MacauEducationQASystem
from personality_quiz_system import PersonalityQuizSystem
from text_cleaner import TextCleaner

# 配置日誌
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# 創建Flask應用
app = Flask(__name__)
app.secret_key = os.urandom(24)
CORS(app)

# 初始化QA系統
qa_system = None
quiz_system = None

def initialize_qa_system():
    """初始化QA系統"""
    global qa_system, quiz_system
    try:
        qa_system = MacauEducationQASystem()
        logger.info("QA系統初始化成功")
    except Exception as e:
        logger.error(f"QA系統初始化失敗: {e}")
        qa_system = None
    
    try:
        quiz_system = PersonalityQuizSystem()
        logger.info("人格測試系統初始化成功")
    except Exception as e:
        logger.error(f"人格測試系統初始化失敗: {e}")
        quiz_system = None

@app.route('/')
def index():
    """主頁"""
    return render_template('index.html')

@app.route('/quiz')
def quiz_page():
    """人格測試頁面"""
    return render_template('quiz.html')

@app.route('/chat', methods=['POST'])
def chat():
    """處理聊天請求"""
    try:
        if not qa_system:
            return jsonify({
                'success': False,
                'error': 'QA系統未初始化，請確認DEEPSEEK API密鑰已配置'
            })
        
        data = request.get_json()
        user_id = data.get('user_id')
        message = data.get('message')
        is_first_message = data.get('is_first_message', False)
        
        if not user_id or not message:
            return jsonify({
                'success': False,
                'error': '缺少必要參數'
            })
        
        # 如果是第一次對話，返回歡迎消息
        if is_first_message:
            response = qa_system.start_conversation(user_id)
            if 'conversations' not in session:
                session['conversations'] = {}
            session['conversations'][user_id] = True
        else:
            # 處理用戶訊息，調用DEEPSEEK API生成回應
            response = qa_system.process_message(user_id, message)
        
        # 獲取用戶檔案和推薦
        profile = qa_system.get_user_profile(user_id)
        recommendations = qa_system.get_recommendations(user_id)
        
        return jsonify({
            'success': True,
            'response': response,
            'profile': profile,
            'recommendations': recommendations
        })
        
    except Exception as e:
        logger.error(f"聊天處理錯誤: {e}")
        return jsonify({
            'success': False,
            'error': f'系統錯誤：{str(e)}',
            'response': '抱歉，系統暫時無法處理您的請求。請檢查DEEPSEEK API配置或稍後再試。'
        })

@app.route('/profile/<user_id>')
def get_profile(user_id):
    """獲取用戶檔案"""
    try:
        if not qa_system:
            return jsonify({'error': 'QA系統未初始化'})
        
        profile = qa_system.get_user_profile(user_id)
        return jsonify(profile or {})
        
    except Exception as e:
        logger.error(f"獲取檔案錯誤: {e}")
        return jsonify({'error': '獲取檔案失敗'})

@app.route('/recommendations/<user_id>')
def get_recommendations(user_id):
    """獲取推薦"""
    try:
        if not qa_system:
            return jsonify({'error': 'QA系統未初始化'})
        
        recommendations = qa_system.get_recommendations(user_id)
        return jsonify(recommendations or [])
        
    except Exception as e:
        logger.error(f"獲取推薦錯誤: {e}")
        return jsonify({'error': '獲取推薦失敗'})

# ===== 人格測試系統 API =====

@app.route('/quiz/start', methods=['POST'])
def quiz_start():
    """開始人格測試"""
    try:
        if not quiz_system:
            return jsonify({
                'success': False,
                'error': '人格測試系統未初始化'
            })
        
        data = request.get_json()
        user_id = data.get('user_id')
        
        if not user_id:
            return jsonify({
                'success': False,
                'error': '缺少用戶ID'
            })
        
        result = quiz_system.start_quiz(user_id)
        return jsonify(result)
        
    except Exception as e:
        logger.error(f"開始測試錯誤: {e}")
        return jsonify({
            'success': False,
            'error': f'系統錯誤：{str(e)}'
        })

@app.route('/quiz/question', methods=['POST'])
def quiz_get_question():
    """獲取當前問題"""
    try:
        if not quiz_system:
            return jsonify({
                'success': False,
                'error': '人格測試系統未初始化'
            })
        
        data = request.get_json()
        user_id = data.get('user_id')
        
        if not user_id:
            return jsonify({
                'success': False,
                'error': '缺少用戶ID'
            })
        
        result = quiz_system.get_question(user_id)
        return jsonify(result)
        
    except Exception as e:
        logger.error(f"獲取問題錯誤: {e}")
        return jsonify({
            'success': False,
            'error': f'系統錯誤：{str(e)}'
        })

@app.route('/quiz/answer', methods=['POST'])
def quiz_answer():
    """回答問題"""
    try:
        if not quiz_system:
            return jsonify({
                'success': False,
                'error': '人格測試系統未初始化'
            })
        
        data = request.get_json()
        user_id = data.get('user_id')
        question_id = data.get('question_id')
        answer = data.get('answer')
        
        if not all([user_id, question_id, answer is not None]):
            return jsonify({
                'success': False,
                'error': '缺少必要參數'
            })
        
        result = quiz_system.answer_question(user_id, question_id, answer)
        return jsonify(result)
        
    except Exception as e:
        logger.error(f"回答問題錯誤: {e}")
        return jsonify({
            'success': False,
            'error': f'系統錯誤：{str(e)}'
        })

@app.route('/quiz/previous', methods=['POST'])
def quiz_previous():
    """返回上一題"""
    try:
        if not quiz_system:
            return jsonify({
                'success': False,
                'error': '人格測試系統未初始化'
            })
        
        data = request.get_json()
        user_id = data.get('user_id')
        
        if not user_id:
            return jsonify({
                'success': False,
                'error': '缺少用戶ID'
            })
        
        result = quiz_system.previous_question(user_id)
        return jsonify(result)
        
    except Exception as e:
        logger.error(f"返回上一題錯誤: {e}")
        return jsonify({
            'success': False,
            'error': f'系統錯誤：{str(e)}'
        })

@app.route('/health')
def health_check():
    """健康檢查"""
    return jsonify({
        'status': 'healthy',
        'qa_system': qa_system is not None,
        'quiz_system': quiz_system is not None,
        'timestamp': str(datetime.now())
    })

@app.errorhandler(404)
def not_found(error):
    """404錯誤處理"""
    return render_template('404.html'), 404

@app.errorhandler(500)
def internal_error(error):
    """500錯誤處理"""
    logger.error(f"內部錯誤: {error}")
    return render_template('500.html'), 500

if __name__ == '__main__':
    # 初始化QA系統
    initialize_qa_system()
    
    # 啟動應用
    port = int(os.environ.get('PORT', 5000))
    debug = os.environ.get('DEBUG', 'False').lower() == 'true'
    
    print("=== 澳門升學AI諮詢系統 ===")
    print(f"啟動網頁服務器: http://localhost:{port}")
    print("按 Ctrl+C 停止服務器")
    
    app.run(
        host='0.0.0.0',
        port=port,
        debug=debug,
        threaded=True
    )
