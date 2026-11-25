package com.mobile.rabbit.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mobile.rabbit.data.dao.CartaDAO
import com.mobile.rabbit.data.dao.EquipeDAO
import com.mobile.rabbit.data.dao.PalavraDAO
import com.mobile.rabbit.data.dao.PartidaDAO
import com.mobile.rabbit.data.dao.RodadaDAO
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.data.model.EquipeModel
import com.mobile.rabbit.data.model.PalavraModel
import com.mobile.rabbit.data.model.PartidaModel
import com.mobile.rabbit.data.model.RodadaModel

/** Banco de dados local do aplicativo (Singleton). */
@Database(
    entities = [PartidaModel::class, EquipeModel::class, RodadaModel::class, CartaModel::class, PalavraModel::class],
    version = 1,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun partidaDao(): PartidaDAO
    abstract fun equipeDao(): EquipeDAO
    abstract fun rodadaDao(): RodadaDAO
    abstract fun cartaDao(): CartaDAO
    abstract fun palavraDao(): PalavraDAO

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        /** Devolve a única instância do banco, criando-a na primeira chamada. */
        fun getInstance(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rabbit.db"
                ).build().also { instancia = it }
            }
    }
}