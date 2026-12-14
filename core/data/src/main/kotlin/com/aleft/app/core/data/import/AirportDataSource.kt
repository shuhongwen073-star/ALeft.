package com.aleft.app.core.data.import

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.InputStream
import javax.inject.Inject

/**
 * 机场数据源抽象：正式实现从资产/网络读取 OurAirports 数据（PRD §3.3「数据导入/更新机制」）。
 */
interface AirportDataSource {
    fun open(): InputStream
    val version: String
}

/** 从打包资产读取精简后的 OurAirports 数据。 */
class AssetAirportDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : AirportDataSource {
    override fun open(): InputStream = context.assets.open(ASSET_NAME)
    override val version: String get() = OurAirports.DATA_VERSION

    companion object {
        const val ASSET_NAME = "airports.csv"
    }
}
