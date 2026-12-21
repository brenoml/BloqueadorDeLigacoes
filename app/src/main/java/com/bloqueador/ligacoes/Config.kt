package com.bloqueador.ligacoes

import android.content.Context

/** Preferências do app, num SharedPreferences pequeno. */
class Config(context: Context) {

    private val prefs = context.getSharedPreferences("config", Context.MODE_PRIVATE)

    var ativo: Boolean
        get() = prefs.getBoolean(KEY_ATIVO, true)
        set(valor) = prefs.edit().putBoolean(KEY_ATIVO, valor).apply()

    var bloquearOcultos: Boolean
        get() = prefs.getBoolean(KEY_OCULTOS, true)
        set(valor) = prefs.edit().putBoolean(KEY_OCULTOS, valor).apply()

    val totalBloqueadas: Int get() = prefs.getInt(KEY_TOTAL, 0)
    val ultimoNumero: String? get() = prefs.getString(KEY_ULTIMO_NUMERO, null)
    val ultimoHorario: Long get() = prefs.getLong(KEY_ULTIMO_HORARIO, 0L)

    fun registrarBloqueio(numero: String?) {
        prefs.edit()
            .putInt(KEY_TOTAL, totalBloqueadas + 1)
            .putString(KEY_ULTIMO_NUMERO, if (numero.isNullOrBlank()) "Número oculto" else numero)
            .putLong(KEY_ULTIMO_HORARIO, System.currentTimeMillis())
            .apply()
    }

    private companion object {
        const val KEY_ATIVO = "ativo"
        const val KEY_OCULTOS = "bloquear_ocultos"
        const val KEY_TOTAL = "total"
        const val KEY_ULTIMO_NUMERO = "ultimo_numero"
        const val KEY_ULTIMO_HORARIO = "ultimo_horario"
    }
}
