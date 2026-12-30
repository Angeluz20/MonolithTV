package com.monolith.tv.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LauncherApp(
    val packageName: String,
    val activity: String,
    val label: String,
    val icon: ImageBitmap?,
    val color: Int,
    val banner: ImageBitmap? = null,
)

interface LauncherRepository {
    suspend fun apps(): List<LauncherApp>
    fun launch(app: LauncherApp): Boolean
}

class LauncherRepositoryImpl(
    private val context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LauncherRepository {
    private var cache = emptyMap<String, Pair<Long, LauncherApp>>()

    override suspend fun apps(): List<LauncherApp> = withContext(io) {
        val manager = context.packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val loaded = manager.queryIntentActivities(query, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map(::load)
        cache = loaded.associateBy { it.second.packageName }
        loaded.map { it.second }.sortedBy { it.label.lowercase() }
    }

    override fun launch(app: LauncherApp): Boolean {
        val intent = Intent(Intent.ACTION_MAIN)
            .setComponent(ComponentName(app.packageName, app.activity))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    private fun load(info: ResolveInfo): Pair<Long, LauncherApp> {
        val manager = context.packageManager
        val packageName = info.activityInfo.packageName
        val updated = manager.getPackageInfo(packageName, 0).lastUpdateTime
        cache[packageName]?.takeIf { it.first == updated }?.let { return it }
        val bitmap = runCatching { info.loadIcon(manager).toBitmap(ICON_SIZE, ICON_SIZE) }.getOrNull()
        val color = bitmap?.let {
            val pixels = IntArray(it.width * it.height)
            it.getPixels(pixels, 0, it.width, 0, 0, it.width, it.height)
            dominantColor(pixels)
        } ?: dominantColor(IntArray(0))
        val banner = runCatching {
            (info.activityInfo.loadBanner(manager) ?: info.activityInfo.applicationInfo.loadBanner(manager))
                ?.toBitmap(BANNER_WIDTH, BANNER_HEIGHT)
        }.getOrNull()
        val app = LauncherApp(
            packageName = packageName,
            activity = info.activityInfo.name,
            label = info.loadLabel(manager).toString(),
            icon = bitmap?.asImageBitmap(),
            color = color,
            banner = banner?.asImageBitmap(),
        )
        return updated to app
    }

    private companion object {
        const val ICON_SIZE = 160
        const val BANNER_WIDTH = 320
        const val BANNER_HEIGHT = 180
    }
}
