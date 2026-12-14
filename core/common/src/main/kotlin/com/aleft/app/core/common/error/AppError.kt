package com.aleft.app.core.common.error

/**
 * 应用统一错误模型（PRD §10 / ARCHITECTURE §10）。
 * 所有 DataSource 异常在 Repository 边界被转换为 AppError，绝不穿透到 UI 层。
 */
sealed class AppError(open val message: String) {
    data class Db(val cause: Throwable) : AppError("database error")
    data class DataStore(val cause: Throwable) : AppError("datastore error")
    data class IllegalTransition(val from: String, val event: String) : AppError("illegal state transition")
    data object Unknown : AppError("unknown error")
}
