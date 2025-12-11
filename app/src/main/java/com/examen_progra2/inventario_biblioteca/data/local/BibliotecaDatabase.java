package com.examen_progra2.inventario_biblioteca.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.examen_progra2.inventario_biblioteca.data.local.dao.LibroDao;
import com.examen_progra2.inventario_biblioteca.data.local.dao.LogPrestamoDao;
import com.examen_progra2.inventario_biblioteca.data.local.entity.Libro;
import com.examen_progra2.inventario_biblioteca.data.local.entity.LogPrestamo;

@Database(
        entities = {Libro.class, LogPrestamo.class},
        version = 1,
        exportSchema = false
)
public abstract class BibliotecaDatabase extends RoomDatabase {

    private static volatile BibliotecaDatabase INSTANCE;

    public abstract LibroDao libroDao();
    public abstract LogPrestamoDao logPrestamoDao();

    public static BibliotecaDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (BibliotecaDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    BibliotecaDatabase.class,
                                    "biblioteca_database"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
