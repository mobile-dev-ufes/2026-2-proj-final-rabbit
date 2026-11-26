package com.mobile.rabbit.view.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mobile.rabbit.databinding.ActivityPartidaBinding

/**
 * Activity do fluxo da partida.
 *
 * Hospeda o grafo `nav_partida`, que inicia na tela de criação de equipes ([com.mobile.rabbit.view.ui.fragments.CriarEquipesFragment])
 * e segue para Dicas, Jogo, Gabarito e Resultado compartilhando a mesma ViewModel.
 */
class PartidaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPartidaBinding

    /**
     * Configura o layout da partida com o host de navegação.
     *
     * @param savedInstanceState estado salvo da Activity, se existir.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // TODO: reativar na integração, quando o id vier da tela de equipes
//        if (idPartida == ID_INVALIDO) {
//            finish()
//            return
//        }
        enableEdgeToEdge()
        binding = ActivityPartidaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.navHost) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }
    }

    companion object {
        /** Chave do extra com o id da partida, se houver. */
        const val EXTRA_ID_PARTIDA = "extra_id_partida"

        /** Valor usado quando nenhum id de partida foi informado. */
        const val ID_INVALIDO = -1L

        /**
         * Cria o Intent para abrir a partida indicada.
         *
         * @param contexto contexto de origem.
         * @param idPartida id opcional da partida.
         * @return Intent pronto para `startActivity`.
         */
        fun criarIntent(
            contexto: Context,
            idPartida: Long = ID_INVALIDO
        ): Intent = Intent(contexto, PartidaActivity::class.java).apply {
            putExtra(EXTRA_ID_PARTIDA, idPartida)
        }
    }
}
