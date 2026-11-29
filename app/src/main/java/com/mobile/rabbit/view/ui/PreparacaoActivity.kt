package com.mobile.rabbit.view.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.navigation.NavigationView
import com.google.firebase.firestore.FirebaseFirestore
import com.mobile.rabbit.BuildConfig
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.data.model.CorCarta
import com.mobile.rabbit.data.model.EquipeModel
import com.mobile.rabbit.data.model.PartidaModel
import com.mobile.rabbit.data.model.RodadaModel
import com.mobile.rabbit.data.repository.PartidaRepository
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

/**
 * Activity do fluxo de preparação do jogo.
 *
 * Hospeda o grafo `nav_preparacao` (Splash, Início, Criar equipes, Configurações,
 * Como jogar e Histórico) e o *drawer* lateral com Início, Como jogar e Configurações.
 * É a Activity de entrada do aplicativo.
 */
class PreparacaoActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout

    /** Destinos que aparecem no drawer e, por isso, permitem abri-lo. */
    private val destinosDoMenu =
        setOf(R.id.inicioFragment, R.id.configFragment, R.id.comoJogarFragment)

    /** Faz o botão voltar fechar o drawer enquanto ele estiver aberto. */
    private val fecharDrawerAoVoltar = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            drawerLayout.closeDrawer(GravityCompat.START)
        }
    }

    /**
     * Configura o layout, os insets das barras do sistema e o drawer de navegação.
     *
     * @param savedInstanceState estado salvo da Activity, se existir.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_preparacao)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host)) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }
        drawerLayout = findViewById(R.id.drawer_layout)
        val navController = (supportFragmentManager.findFragmentById(R.id.nav_host)
            as NavHostFragment).navController
        configurarDrawer(findViewById(R.id.nav_view), navController)
        if (savedInstanceState == null && intent.getBooleanExtra(EXTRA_PULAR_SPLASH, false)) {
            navController.navigate(R.id.action_splash_to_inicio)
        }


        /**
         * esse teste verifica se o repository ta salvando de fato as coisas no room
         * (ate o momento, as palavras apeans)
        val idioma = "pt"
        lifecycleScope.launch {
            when (val r = PalavraRepository(applicationContext).getPalavras(idioma)) {
                is Resource.Success -> Log.d("Palavras", "${idioma} = ${r.data.size}")
                is Resource.Empty -> Log.d("Palavras", "vazio")
                is Resource.Error -> Log.e("Palavras", "erro", r.cause)
                is Resource.Loading -> Unit
            }
        }
        */


        /**
         * teste do historico !!
        Log.d("TesteHistorico", "antes do oncreate")
        if (BuildConfig.DEBUG) {
            Log.d("TesteHistorico", "onCreate da PreparacaoActivity rodou")
            val repo = PartidaRepository(applicationContext)
            repeat(7) {
                val id = repo.iniciarPartida(
                    partida = PartidaModel(dataInicio = System.currentTimeMillis(), idioma = "pt"),
                    equipes = listOf(
                        EquipeModel(
                            partidaId = 0,
                            numero = 1,
                            nome = "rayssa's team",
                            mestre = "ray"
                        ),
                        EquipeModel(partidaId = 0, numero = 2, nome = "abaporu da sorte", mestre = "pe grande"),
                    ),
                    cartas = List(25) { i ->
                        CartaModel(
                            partidaId = 0,
                            posicao = i,
                            palavra = "palavra$i",
                            cor = if (i == 0) CorCarta.ASSASSINO else CorCarta.NEUTRA,
                            revelada = i == 0,
                        )
                    },
                )
                repo.registrarRodada(
                    RodadaModel(
                        partidaId = id,
                        equipe = 0,
                        numero = 1,
                        dica = "teste",
                        palpitesPermitidos = 3,
                        acertos = 2
                    )
                )
                repo.registrarRodada(RodadaModel(partidaId = id, equipe = 1, numero = 2, dica = "teste", palpitesPermitidos = 2, acertos = 1))
                repo.finalizarPartida(id, equipeVencedora = 1)
                Log.d("TesteHistorico", "finalizadas = ${repo.getFinalizada()}")
            }
        }
        */
    }

    /**
     * Liga o menu lateral ao grafo de navegação e controla quando o drawer pode abrir.
     *
     * @param navView menu lateral cujos itens têm o mesmo id dos destinos do grafo.
     * @param navController controlador de navegação do host.
     */
    private fun configurarDrawer(navView: NavigationView, navController: NavController) {
        navView.setNavigationItemSelectedListener { item ->
            val opcoes = NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setPopUpTo(R.id.inicioFragment, false)
                .build()
            navController.navigate(item.itemId, null, opcoes)
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
        navController.addOnDestinationChangedListener { _, destino, _ ->
            val noMenu = destino.id in destinosDoMenu
            drawerLayout.setDrawerLockMode(
                if (noMenu) DrawerLayout.LOCK_MODE_UNLOCKED
                else DrawerLayout.LOCK_MODE_LOCKED_CLOSED
            )
            if (noMenu) navView.setCheckedItem(destino.id)
        }
        onBackPressedDispatcher.addCallback(this, fecharDrawerAoVoltar)
        drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                fecharDrawerAoVoltar.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: View) {
                fecharDrawerAoVoltar.isEnabled = false
            }
        })
    }

    /** Abre o *drawer* lateral (chamado pelo ícone de menu dos Fragments). */
    fun abrirDrawer() {
        drawerLayout.openDrawer(GravityCompat.START)
    }

    companion object {
        private const val EXTRA_PULAR_SPLASH = "extra_pular_splash"

        /**
         * Cria o Intent para abrir o fluxo de preparação.
         *
         * @param contexto contexto de origem.
         * @param pularSplash `true` para abrir direto no Início (por exemplo, ao voltar de uma partida).
         * @return Intent pronto para `startActivity`.
         */
        fun criarIntent(contexto: Context, pularSplash: Boolean = false): Intent =
            Intent(contexto, PreparacaoActivity::class.java)
                .putExtra(EXTRA_PULAR_SPLASH, pularSplash)
    }

    /** script para inserir as palavras no firestore */
    object WordSeeder {
        private val arquivos = mapOf(
            "en" to "words_en.json",
            "pt" to "words_pt_br.json"
        )

        suspend fun semear(context: Context) {
            val firestore = FirebaseFirestore.getInstance()
            for ((idioma, arquivo) in arquivos) {
                val json = context.assets.open(arquivo).bufferedReader().use { it.readText() }
                val obj = JSONObject(json)
                val arr = obj.getJSONArray("words")
                val words = List(arr.length()) { arr.getString(it) }

                firestore.collection("palavras").document(idioma)
                    .set(mapOf(
                            "lang" to obj.getString("lang"),
                            "version" to obj.getLong("version"),
                            "words" to words
                    )).await()
            }
        }
    }
}
