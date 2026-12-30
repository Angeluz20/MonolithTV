package com.monolith.tv.data

import android.content.Context
import android.content.Intent
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class SourceState { CONNECTED, STANDBY, DISCONNECTED }

data class TvSource(val id: String, val label: String, val passthrough: Boolean, val state: SourceState)

interface InputRepository {
    suspend fun sources(): List<TvSource>
    fun open(source: TvSource): Boolean
}

class InputRepositoryImpl(
    private val context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : InputRepository {
    override suspend fun sources(): List<TvSource> = withContext(io) {
        val manager = context.getSystemService(TvInputManager::class.java) ?: return@withContext emptyList()
        manager.tvInputList
            .filter { it.isPassthroughInput || it.isHardwareTuner() }
            .map { info ->
                TvSource(
                    id = info.id,
                    label = info.loadLabel(context).toString(),
                    passthrough = info.isPassthroughInput,
                    state = when (runCatching { manager.getInputState(info.id) }.getOrNull()) {
                        TvInputManager.INPUT_STATE_CONNECTED -> SourceState.CONNECTED
                        TvInputManager.INPUT_STATE_CONNECTED_STANDBY -> SourceState.STANDBY
                        else -> SourceState.DISCONNECTED
                    },
                )
            }
            .sortedWith(compareBy({ !it.passthrough }, { it.state }, { it.label }))
    }

    override fun open(source: TvSource): Boolean {
        val uri = if (source.passthrough) {
            TvContract.buildChannelUriForPassthroughInput(source.id)
        } else {
            TvContract.buildChannelsUriForInput(source.id)
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    private fun TvInputInfo.isHardwareTuner() = type == TvInputInfo.TYPE_TUNER && "/HW" in id
}
