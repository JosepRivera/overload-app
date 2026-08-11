package com.rivera.overload.core.session

import android.content.Context
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.io.OutputStream

private const val DATA_STORE_FILE = "auth_tokens.json"
private const val KEYSET_NAME = "auth_tokens_keyset"
private const val PREF_FILE_NAME = "auth_tokens_prefs"
private const val MASTER_KEY_URI = "android-keystore://auth_tokens_master_key"

/**
 * Local persistence model, deliberately separate from the network DTOs: if the
 * backend changes its contract, storage does not care, and vice versa.
 */
@Serializable
data class AuthTokens(
    val accessToken: String = "",
    val refreshToken: String = "",
)

private object AuthTokensSerializer : Serializer<AuthTokens> {
    override val defaultValue = AuthTokens()

    override suspend fun readFrom(input: InputStream): AuthTokens = withContext(Dispatchers.IO) {
        Json.decodeFromString(input.readBytes().decodeToString())
    }

    override suspend fun writeTo(t: AuthTokens, output: OutputStream) =
        withContext(Dispatchers.IO) {
            output.write(Json.encodeToString(t).encodeToByteArray())
        }
}

/**
 * Stores session tokens encrypted on disk (DataStore for persistence, Tink +
 * Android Keystore for encryption).
 *
 * Lives in `core` rather than `auth` because both the auth feature and the
 * network layer consume it, and a shared layer must not depend on a feature.
 *
 * ponytail: the constructor performs blocking I/O (it reads or generates the
 * key in SharedPreferences). Hilt provides it as a singleton, so that cost is
 * paid once.
 */
class TokenStore(context: Context) {

    init {
        AeadConfig.register()
    }

    private val aead: Aead = AndroidKeysetManager.Builder()
        .withSharedPref(context, KEYSET_NAME, PREF_FILE_NAME)
        .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
        .withMasterKeyUri(MASTER_KEY_URI)
        .build()
        .keysetHandle
        .getPrimitive(RegistryConfiguration.get(), Aead::class.java)

    private val encryptedSerializer = AeadSerializer(
        aead = aead,
        wrappedSerializer = AuthTokensSerializer,
        associatedData = DATA_STORE_FILE.encodeToByteArray(),
    )

    private val dataStore = DataStoreFactory.create(
        serializer = encryptedSerializer,
        produceFile = { File(context.filesDir, "datastore/$DATA_STORE_FILE") },
    )

    /** Emits whenever the stored session changes. Drives the app's root screen. */
    val isLoggedIn: Flow<Boolean> = dataStore.data.map { it.accessToken.isNotBlank() }

    suspend fun save(accessToken: String, refreshToken: String) {
        dataStore.updateData { AuthTokens(accessToken, refreshToken) }
    }

    suspend fun getAccessToken(): String? =
        dataStore.data.first().accessToken.ifBlank { null }

    suspend fun getRefreshToken(): String? =
        dataStore.data.first().refreshToken.ifBlank { null }

    suspend fun clear() {
        dataStore.updateData { AuthTokens() }
    }
}
