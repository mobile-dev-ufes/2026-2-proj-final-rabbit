package com.mobile.rabbit.view.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mobile.rabbit.R

/**
 * Activity do fluxo da partida.
 *
 * Hospeda o grafo `nav_partida`, com Dicas, Jogo, Gabarito (senha e tela),
 * Resultado e Histórico. Recebe o id da partida pelo Intent; sem ele, é encerrada.
 */
class PartidaActivity : AppCompatActivity() {

    /** Id da partida recebido pelo Intent, ou [ID_INVALIDO] se não foi informado. */
    val idPartida: Long by lazy { intent.getLongExtra(EXTRA_ID_PARTIDA, ID_INVALIDO) }

    /**
     * Configura o layout com o host de navegação e aplica os insets das barras do sistema.
     *
     * @param savedInstanceState estado salvo da Activity, se existir.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (idPartida == ID_INVALIDO) {
            finish()
            return
        }
        enableEdgeToEdge()
        setContentView(R.layout.activity_partida)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host)) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }
    }

    companion object {
        /** Chave do extra com o id da partida. */
        const val EXTRA_ID_PARTIDA = "extra_id_partida"

        /** Valor usado quando nenhum id de partida foi informado. */
        const val ID_INVALIDO = -1L

        /**
         * Cria o Intent para abrir a partida indicada.
         *
         * @param contexto contexto de origem.
         * @param idPartida id da partida, salvo pelo Repository.
         * @return Intent pronto para `startActivity`.
         */
        fun criarIntent(contexto: Context, idPartida: Long): Intent =
            Intent(contexto, PartidaActivity::class.java).putExtra(EXTRA_ID_PARTIDA, idPartida)
    }
}