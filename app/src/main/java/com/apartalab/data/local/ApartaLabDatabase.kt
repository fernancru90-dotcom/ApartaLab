package com.apartalab.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.apartalab.data.model.Recurso
import com.apartalab.data.model.Reserva

/**
 * Base de datos local de ApartaLab. Funciona sin internet.
 * El esquema se exporta a app/schemas (configurado en build.gradle.kts)
 * para poder escribir migraciones cuando cambie la versión.
 */
@Database(
    entities = [Recurso::class, Reserva::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ApartaLabDatabase : RoomDatabase() {

    abstract fun recursoDao(): RecursoDao
    abstract fun reservaDao(): ReservaDao

    companion object {
        private const val NOMBRE_ARCHIVO = "apartalab.db"

        @Volatile
        private var instancia: ApartaLabDatabase? = null

        /** Devuelve la única instancia de la base de datos (singleton). */
        fun obtener(context: Context): ApartaLabDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    ApartaLabDatabase::class.java,
                    NOMBRE_ARCHIVO
                ).build().also { instancia = it }
            }
    }
}
