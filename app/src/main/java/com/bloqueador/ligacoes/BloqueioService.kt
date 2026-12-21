package com.bloqueador.ligacoes

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract.PhoneLookup
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log

/**
 * Chamado pelo Android para cada ligação recebida, antes do telefone tocar.
 *
 * - Número na agenda: a ligação segue normalmente.
 * - Número fora da agenda (ou oculto, se a opção estiver ligada): a ligação é
 *   rejeitada sem tocar e sem notificação. Ela continua aparecendo no
 *   histórico de chamadas, para você conferir depois.
 *
 * Se algo der errado (sem permissão, erro na consulta), a ligação é LIBERADA:
 * é melhor deixar passar um desconhecido do que perder uma ligação importante.
 */
class BloqueioService : CallScreeningService() {

    override fun onScreenCall(details: Call.Details) {
        val bloquear = try {
            deveBloquear(details)
        } catch (e: Exception) {
            Log.w(TAG, "Falha ao avaliar a chamada; liberando.", e)
            false
        }

        val resposta = CallResponse.Builder()
            .setDisallowCall(bloquear)
            .setRejectCall(bloquear)
            .setSkipNotification(bloquear)
            .setSkipCallLog(false)
            .build()
        respondToCall(details, resposta)

        if (bloquear) {
            Config(this).registrarBloqueio(details.handle?.schemeSpecificPart)
        }
    }

    private fun deveBloquear(details: Call.Details): Boolean {
        if (details.callDirection != Call.Details.DIRECTION_INCOMING) return false

        val config = Config(this)
        if (!config.ativo) return false

        val numero = details.handle?.schemeSpecificPart
        if (numero.isNullOrBlank()) return config.bloquearOcultos

        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) !=
            PackageManager.PERMISSION_GRANTED
        ) return false

        return !estaNaAgenda(numero)
    }

    /** Consulta indexada do próprio Android: rápida e já ignora formatação (+55, DDD, traços). */
    private fun estaNaAgenda(numero: String): Boolean {
        val uri = Uri.withAppendedPath(PhoneLookup.ENTERPRISE_CONTENT_FILTER_URI, Uri.encode(numero))
        return contentResolver.query(uri, arrayOf(PhoneLookup._ID), null, null, null)
            ?.use { it.moveToFirst() }
            ?: false
    }

    private companion object {
        const val TAG = "BloqueioService"
    }
}
