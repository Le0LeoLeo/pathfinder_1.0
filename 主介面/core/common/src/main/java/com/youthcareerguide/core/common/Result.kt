package com.youthcareerguide.core.common

/**
 * 通用結果封裝類別
 * 用於統一處理成功和失敗的結果
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable) : Result<Nothing>()
    object Loading : Result<Nothing>()
    
    companion object {
        /**
         * 創建成功結果
         */
        fun <T> success(data: T): Result<T> = Success(data)
        
        /**
         * 創建失敗結果
         */
        fun <T> failure(exception: Throwable): Result<T> = Error(exception)
    }
}

/**
 * 結果處理擴展函數
 */
inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) {
        action(data)
    }
    return this
}

inline fun <T> Result<T>.onError(action: (Throwable) -> Unit): Result<T> {
    if (this is Result.Error) {
        action(exception)
    }
    return this
}

inline fun <T> Result<T>.onLoading(action: () -> Unit): Result<T> {
    if (this is Result.Loading) {
        action()
    }
    return this
}
/**
 * 獲取結果中的數據，如果失敗或加載中則返回 null
 */
fun <T> Result<T>.getOrNull(): T? = when (this) {
    is Result.Success -> data
    else -> null
}

/**
 * 獲取結果中的數據，如果失敗或加載中則執行 onFailure 並返回其結果
 */
inline fun <T> Result<T>.getOrElse(onFailure: (Throwable) -> T): T = when (this) {
    is Result.Success -> data
    is Result.Error -> onFailure(exception)
    is Result.Loading -> throw IllegalStateException("Result is still loading")
}

/**
 * 獲取結果中的異常，如果不是錯誤則返回 null
 */
fun <T> Result<T>.exceptionOrNull(): Throwable? = when (this) {
    is Result.Error -> exception
    else -> null
}

/**
 * 映射結果中的數據
 */
inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
    is Result.Success -> Result.success(transform(data))
    is Result.Error -> Result.failure(exception)
    is Result.Loading -> Result.Loading
}

