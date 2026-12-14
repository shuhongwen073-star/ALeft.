package com.aleft.app.core.common.result

import com.aleft.app.core.common.error.AppError

/**
 * 统一结果类型：成功携带数据，失败携带 [AppError]。
 * Repository 返回 Flow<Result<T>> 或 Result<T>。
 */
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val error: AppError) : Result<Nothing>
}

inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <T> Result<T>.onError(action: (AppError) -> Unit): Result<T> {
    if (this is Result.Error) action(error)
    return this
}
