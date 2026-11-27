package com.mobile.rabbit.export

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

/**
 * Cria os arquivos PDF temporários usados no compartilhamento e entrega um [Uri] seguro
 * (via FileProvider) para outros apps lerem.
 */
object ArquivosPdf {

    private const val PASTA = "pdfs"

    /**
     * Nome sugerido para o arquivo de cada tipo de conteúdo.
     *
     * @param conteudo tipo de conteúdo do PDF.
     * @return nome do arquivo, com extensão.
     */
    fun nomePara(conteudo: ConteudoPdf): String = when (conteudo) {
        ConteudoPdf.TABULEIRO -> "rabbit-tabuleiro.pdf"
        ConteudoPdf.GABARITO -> "rabbit-gabarito.pdf"
        ConteudoPdf.RESUMO_E_GABARITO -> "rabbit-resumo.pdf"
    }

    /**
     * Gera o PDF na pasta de cache do app, substituindo uma versão anterior.
     *
     * @param contexto contexto do app.
     * @param partida dados da partida a exportar.
     * @param conteudo o que o PDF deve conter.
     * @return o arquivo gerado.
     * @throws IOException se a pasta ou o arquivo não puderem ser escritos.
     */
    @Throws(IOException::class)
    fun criarTemporario(contexto: Context, partida: PartidaPdf, conteudo: ConteudoPdf): File {
        val pasta = File(contexto.cacheDir, PASTA)
        if (!pasta.exists() && !pasta.mkdirs()) throw IOException("Pasta de PDFs indisponivel")
        val arquivo = File(pasta, nomePara(conteudo))
        arquivo.outputStream().use { PdfExporter.gerar(contexto, partida, conteudo, it) }
        return arquivo
    }

    /**
     * Converte um arquivo da pasta de PDFs em um [Uri] compartilhável.
     *
     * @param contexto contexto do app.
     * @param arquivo arquivo criado por [criarTemporario].
     * @return Uri de conteúdo (`content://`) apontando para o arquivo.
     */
    fun obterUri(contexto: Context, arquivo: File): Uri =
        FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", arquivo)
}
