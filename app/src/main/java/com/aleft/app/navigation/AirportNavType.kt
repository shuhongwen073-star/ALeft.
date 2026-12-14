package com.aleft.app.navigation

import android.os.Bundle
import androidx.navigation.NavType
import com.aleft.app.core.common.model.Airport
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.reflect.KType
import kotlin.reflect.typeOf

private val routeJson = Json { ignoreUnknownKeys = true }

/** Airport 的自定义 NavType：序列化为 JSON 字符串，供类型安全路由传参。 */
val AirportNavType: NavType<Airport> = object : NavType<Airport>(false) {
    override fun put(bundle: Bundle, key: String, value: Airport) {
        bundle.putString(key, routeJson.encodeToString(value))
    }

    override fun get(bundle: Bundle, key: String): Airport =
        routeJson.decodeFromString(bundle.getString(key)!!)

    override fun parseValue(value: String): Airport = routeJson.decodeFromString(value)

    override fun serializeAsValue(value: Airport): String = routeJson.encodeToString(value)
}

/** 用于 composable 的 typeMap 注册。 */
val airportTypeMap: Map<KType, NavType<*>> = mapOf(typeOf<Airport>() to AirportNavType)
