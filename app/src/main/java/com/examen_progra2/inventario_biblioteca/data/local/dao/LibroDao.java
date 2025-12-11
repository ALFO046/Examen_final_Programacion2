package com.examen_progra2.inventario_biblioteca.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.examen_progra2.inventario_biblioteca.data.local.entity.Libro;
import java.util.List;

@Dao
public interface LibroDao {

    @Query("SELECT * FROM libros ORDER BY fechaCreacion DESC")
    LiveData<List<Libro>> getAllLibros();

    @Query("SELECT * FROM libros WHERE id = :id")
    Libro getLibroById(int id);

    @Query("SELECT * FROM libros WHERE sincronizado = 0")
    List<Libro> getLibrosNoSincronizados();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertLibro(Libro libro);

    @Update
    void updateLibro(Libro libro);

    @Delete
    void deleteLibro(Libro libro);

    @Query("UPDATE libros SET sincronizado = 1 WHERE id = :id")
    void marcarComoSincronizado(int id);

    @Query("SELECT COUNT(*) FROM libros")
    int contarLibros();
}
