package com.mobile.rabbit.view.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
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
import com.mobile.rabbit.R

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
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }
        drawerLayout = findViewById(R.id.drawer_layout)
        val navController = (supportFragmentManager.findFragmentById(R.id.nav_host)
            as NavHostFragment).navController
        configurarDrawer(findViewById(R.id.nav_view), navController)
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
        /**
         * Cria o Intent para abrir o fluxo de preparação (por exemplo, "Nova partida").
         *
         * @param contexto contexto de origem.
         * @return Intent pronto para `startActivity`.
         */
        fun criarIntent(contexto: Context): Intent =
            Intent(contexto, PreparacaoActivity::class.java)
    }
}
