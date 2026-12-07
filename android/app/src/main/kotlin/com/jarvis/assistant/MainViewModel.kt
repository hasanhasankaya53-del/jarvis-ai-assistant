package com.jarvis.assistant

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.ApiException
import com.jarvis.assistant.data.ErrorKind
import com.jarvis.assistant.data.JarvisApi
import com.jarvis.assistant.data.MemoryItem
import com.jarvis.assistant.data.Role
import com.jarvis.assistant.data.ServerUrl
import com.jarvis.assistant.settings.SecureStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UiMessage(val id: Long, val role: Role, val text: String, val detail: String = "")

enum class Connection { UNKNOWN, CHECKING, ONLINE, OFFLINE, UNAUTHORIZED, NOT_CONFIGURED }

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SecureStore(app)
    private var nextId = 1L

    var messages by mutableStateOf(listOf<UiMessage>()); private set
    var sending by mutableStateOf(false); private set
    var connection by mutableStateOf(Connection.UNKNOWN); private set
    var banner by mutableStateOf<String?>(null); private set
    var canRetry by mutableStateOf(false); private set
    var demoMode by mutableStateOf(false); private set
    var brainName by mutableStateOf(""); private set
    var serverUrl by mutableStateOf(store.serverUrl); private set
    var tokenSet by mutableStateOf(store.hasToken()); private set
    var memory by mutableStateOf(listOf<MemoryItem>()); private set
    var memoryError by mutableStateOf<String?>(null); private set
    var memoryLoading by mutableStateOf(false); private set

    private var lastFailedText: String? = null

    private fun api(): JarvisApi? = try {
        JarvisApi(store.serverUrl, store.loadToken(), store.clientId)
    } catch (e: ApiException) {
        connection = Connection.NOT_CONFIGURED
        banner = if (store.serverUrl.isBlank()) "Sunucu adresi ayarlanmadı. Ayarlar'dan ekleyin." else e.userMessage
        canRetry = false
        null
    }

    private fun applyError(e: ApiException) {
        connection = when (e.kind) {
            ErrorKind.UNAUTHORIZED -> Connection.UNAUTHORIZED
            ErrorKind.NETWORK, ErrorKind.TIMEOUT -> Connection.OFFLINE
            ErrorKind.NOT_CONFIGURED -> Connection.NOT_CONFIGURED
            else -> connection
        }
        banner = e.userMessage
        canRetry = e.retryable
    }

    private fun fail(ex: Throwable, offline: Boolean) {
        if (ex is ApiException) {
            applyError(ex)
        } else {
            banner = "Beklenmeyen hata."
            canRetry = true
            if (offline) connection = Connection.OFFLINE
        }
    }

    val clientId: String get() = store.clientId

    /** Bağlantıyı kontrol eder ve sunucudaki sohbet geçmişini yükler. */
    fun refresh() {
        val a = api() ?: return
        connection = Connection.CHECKING
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { runCatching { a.state() } }
            r.onSuccess { s ->
                connection = Connection.ONLINE
                demoMode = s.demoMode
                brainName = s.brainName
                banner = null; canRetry = false
                if (!sending) messages = s.messages.map { UiMessage(nextId++, it.role, it.text, it.detail) }
            }.onFailure { fail(it, offline = true) }
        }
    }

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty() || sending) return
        val a = api() ?: return
        messages = messages + UiMessage(nextId++, Role.USER, t)
        sending = true; banner = null; canRetry = false; lastFailedText = null
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { runCatching { a.chat(t) } }
            r.onSuccess { res ->
                connection = Connection.ONLINE
                messages = messages + UiMessage(nextId++, Role.ASSISTANT, res.reply.text, res.reply.detail)
            }.onFailure { ex ->
                lastFailedText = t
                fail(ex, offline = false)
            }
            sending = false
        }
    }

    /** Başarısız son mesajı yeniden gönderir (kullanıcı mesajı listede zaten var; yinelenmesin). */
    fun retry() {
        val t = lastFailedText
        if (t == null) { refresh(); return }
        val last = messages.lastOrNull()
        if (last != null && last.role == Role.USER && last.text == t) messages = messages.dropLast(1)
        send(t)
    }

    fun saveSettings(url: String, token: String?): String? {
        when (val v = ServerUrl.validate(url)) {
            is ServerUrl.Result.Error -> return v.message
            is ServerUrl.Result.Ok -> store.serverUrl = v.url
        }
        if (token != null) store.saveToken(token)
        serverUrl = store.serverUrl; tokenSet = store.hasToken()
        refresh()
        return null
    }

    fun clearToken() { store.saveToken(""); tokenSet = false; connection = Connection.UNKNOWN }

    // ---- Hafıza (yalnızca kullanıcının açık eylemiyle yazılır/silinir) ----
    fun loadMemory() {
        val a = api() ?: run { memoryError = "Önce Ayarlar'dan sunucuyu yapılandırın."; return }
        memoryLoading = true; memoryError = null
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { runCatching { a.profile() } }
            r.onSuccess { memory = it.memory }.onFailure { memoryError = (it as? ApiException)?.userMessage ?: "Hafıza yüklenemedi." }
            memoryLoading = false
        }
    }

    fun addMemory(text: String) = memoryOp { it.addMemory(text) }
    fun deleteMemory(id: String) = memoryOp { it.deleteMemory(id) }

    private fun memoryOp(op: (JarvisApi) -> List<MemoryItem>) {
        val a = api() ?: return
        memoryError = null
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { runCatching { op(a) } }
            r.onSuccess { memory = it }.onFailure { memoryError = (it as? ApiException)?.userMessage ?: "İşlem başarısız." }
        }
    }
}
