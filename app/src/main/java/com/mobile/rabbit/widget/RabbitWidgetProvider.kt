package com.mobile.rabbit.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.PartidaActivity
import com.mobile.rabbit.view.ui.PreparacaoActivity

/**
 * Provedor do Widget do RABBIT para a tela inicial do sistema Android.
 *
 * Exibe um atalho rápido para abrir o aplicativo ou ir direto para a criação de equipes.
 */
class RabbitWidgetProvider : AppWidgetProvider() {

    /**
     * Atualiza os widgets ativos sempre que o sistema solicita uma atualização periódica.
     *
     * @param context contexto da aplicação.
     * @param appWidgetManager gerenciador de widgets do sistema.
     * @param appWidgetIds lista de identificadores dos widgets a atualizar.
     */
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            atualizarWidget(context, appWidgetManager, appWidgetId)
        }
    }

    /**
     * Configura as ações dos botões do widget:
     * - Clicar em qualquer lugar do widget abre a tela inicial do app ([PreparacaoActivity]).
     * - Clicar no botão "Jogue agora" vai direto para a criação de equipes ([PartidaActivity]).
     *
     * @param context contexto da aplicação.
     * @param appWidgetManager gerenciador de widgets do sistema.
     * @param appWidgetId identificador do widget específico.
     */
    private fun atualizarWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        // Intent para abrir o aplicativo na tela inicial (PreparacaoActivity)
        val intentOpenApp = PreparacaoActivity.criarIntent(context, pularSplash = true).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntentOpenApp = PendingIntent.getActivity(
            context,
            appWidgetId * 10 + 1,
            intentOpenApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent para ir direto para a tela de criar equipes (PartidaActivity)
        val intentPlayNow = PartidaActivity.criarIntent(context).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntentPlayNow = PendingIntent.getActivity(
            context,
            appWidgetId * 10 + 2,
            intentPlayNow,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val views = RemoteViews(context.packageName, R.layout.widget_rabbit).apply {
            setOnClickPendingIntent(R.id.widget_root, pendingIntentOpenApp)
            setOnClickPendingIntent(R.id.widget_play_button, pendingIntentPlayNow)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
