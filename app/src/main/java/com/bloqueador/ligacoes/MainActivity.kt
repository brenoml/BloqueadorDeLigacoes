package com.bloqueador.ligacoes

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.format.DateFormat
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import java.util.Date

/**
 * Tela só de configuração. Depois de ativado, o app não precisa ficar aberto:
 * o bloqueio funciona com a tela fechada e após reiniciar o celular.
 */
class MainActivity : Activity() {

    private lateinit var config: Config
    private lateinit var roleManager: RoleManager

    private lateinit var txtStatus: TextView
    private lateinit var txtHistorico: TextView
    private lateinit var btnContatos: Button
    private lateinit var btnTriagem: Button
    private lateinit var swAtivo: Switch
    private lateinit var swOcultos: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        config = Config(this)
        roleManager = getSystemService(RoleManager::class.java)

        txtStatus = findViewById(R.id.txtStatus)
        txtHistorico = findViewById(R.id.txtHistorico)
        btnContatos = findViewById(R.id.btnContatos)
        btnTriagem = findViewById(R.id.btnTriagem)
        swAtivo = findViewById(R.id.swAtivo)
        swOcultos = findViewById(R.id.swOcultos)

        btnContatos.setOnClickListener {
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), REQ_CONTATOS)
        }
        btnTriagem.setOnClickListener {
            @Suppress("DEPRECATION")
            startActivityForResult(
                roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),
                REQ_TRIAGEM
            )
        }
        swAtivo.setOnCheckedChangeListener { _, marcado -> config.ativo = marcado; atualizar() }
        swOcultos.setOnCheckedChangeListener { _, marcado -> config.bloquearOcultos = marcado }
    }

    override fun onResume() {
        super.onResume()
        atualizar()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        atualizar()
    }

    @Deprecated("Activity simples, sem AndroidX")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        atualizar()
    }

    private fun atualizar() {
        val temContatos = checkSelfPermission(Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED
        val temTriagem = roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
            roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)

        btnContatos.isEnabled = !temContatos
        btnContatos.setText(if (temContatos) R.string.contatos_ok else R.string.contatos_pedir)
        btnTriagem.isEnabled = !temTriagem
        btnTriagem.setText(if (temTriagem) R.string.triagem_ok else R.string.triagem_pedir)

        swAtivo.isChecked = config.ativo
        swOcultos.isChecked = config.bloquearOcultos

        txtStatus.setText(
            when {
                !temContatos || !temTriagem -> R.string.status_falta_permissao
                !config.ativo -> R.string.status_pausado
                else -> R.string.status_ativo
            }
        )

        txtHistorico.text = if (config.totalBloqueadas == 0) {
            getString(R.string.historico_vazio)
        } else {
            val quando = DateFormat.getDateFormat(this).format(Date(config.ultimoHorario)) + " " +
                DateFormat.getTimeFormat(this).format(Date(config.ultimoHorario))
            getString(R.string.historico, config.totalBloqueadas, config.ultimoNumero, quando)
        }
    }

    private companion object {
        const val REQ_CONTATOS = 1
        const val REQ_TRIAGEM = 2
    }
}
