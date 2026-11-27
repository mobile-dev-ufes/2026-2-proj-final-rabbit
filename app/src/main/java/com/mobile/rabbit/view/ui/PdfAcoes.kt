package com.mobile.rabbit.view.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.export.ArquivosPdf
import com.mobile.rabbit.export.ConteudoPdf
import com.mobile.rabbit.export.PartidaPdf
import com.mobile.rabbit.export.PdfExporter
import java.io.IOException

/**
 * Gera o PDF e abre o menu de compartilhamento do Android (Intent implícito `ACTION_SEND`).
 *
 * @param partida dados da partida a exportar.
 * @param conteudo o que o PDF deve conter.
 */
fun Fragment.compartilharPdf(partida: PartidaPdf, conteudo: ConteudoPdf) {
    val contexto = requireContext()
    try {
        val arquivo = ArquivosPdf.criarTemporario(contexto, partida, conteudo)
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, ArquivosPdf.obterUri(contexto, arquivo))
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.summary_share_subject))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(envio, getString(R.string.summary_share_chooser)))
    } catch (erro: IOException) {
        Toast.makeText(contexto, R.string.pdf_error_generate, Toast.LENGTH_SHORT).show()
    }
}

/**
 * Grava o PDF no local escolhido pelo usuário (resultado do seletor de documentos).
 *
 * @param destino Uri devolvido pelo `CreateDocument`.
 * @param partida dados da partida a exportar.
 * @param conteudo o que o PDF deve conter.
 */
fun Fragment.gravarPdf(destino: Uri, partida: PartidaPdf, conteudo: ConteudoPdf) {
    val contexto = requireContext()
    try {
        val saida = contexto.contentResolver.openOutputStream(destino) ?: throw IOException()
        saida.use { PdfExporter.gerar(contexto, partida, conteudo, it) }
        Toast.makeText(contexto, R.string.pdf_saved, Toast.LENGTH_SHORT).show()
    } catch (erro: IOException) {
        Toast.makeText(contexto, R.string.pdf_error_generate, Toast.LENGTH_SHORT).show()
    }
}
