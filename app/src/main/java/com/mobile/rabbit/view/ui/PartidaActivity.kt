package com.mobile.rabbit.view.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mobile.rabbit.data.model.EquipeModel
import com.mobile.rabbit.databinding.ActivityPartidaBinding
import com.mobile.rabbit.view.viewModel.JogoViewModel

/**
 * Activity do fluxo da partida.
 *
 * Hospeda o grafo `nav_partida`, com Dicas, Jogo, Gabarito (senha e tela),
 * Resultado e Histórico. Recebe o id da partida pelo Intent; sem ele, é encerrada.
 */
class PartidaActivity : AppCompatActivity() {

    /** Id da partida recebido pelo Intent, ou [ID_INVALIDO] se não foi informado. */
    val idPartida: Long by lazy { intent.getLongExtra(EXTRA_ID_PARTIDA, ID_INVALIDO) }
    private val viewModel: JogoViewModel by viewModels()
    private lateinit var binding: ActivityPartidaBinding

    /**
     * Configura o layout com o host de navegação e aplica os insets das barras do sistema.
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

        viewModel.iniciarPartida(
            palavras = palavrasTeste,
            idioma = "pt",
            equipe1 = EquipeModel(partidaId = 0, numero = 1, nome = "Fire Ears", mestre = "Rafa"),
            equipe2 = EquipeModel(partidaId = 0, numero = 2, nome = "Lucky Clovers", mestre = "Bia"),
            senha = "RABBIT"
        )
    }

    // TEMPORÁRIO
    private val palavrasTeste = listOf(
        "MAR", "LUA", "SOL", "CASA", "FOGO", "ÁGUA", "TERRA", "VENTO", "PEDRA", "ÁRVORE",
        "LIVRO", "PONTE", "CHAVE", "RELÓGIO", "ESPELHO", "JANELA", "PORTA", "CAMINHO", "TOCA",
        "CENOURA", "COUVE", "CHAPÉU", "ESTRELA", "NUVEM", "RIO", "MONTANHA", "FLORESTA",
        "CASTELO", "DRAGÃO", "BARCO", "SINO"
    )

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