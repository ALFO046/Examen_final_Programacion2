package com.examen_progra2.inventario_biblioteca.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.examen_progra2.inventario_biblioteca.data.local.entity.Libro;
import com.examen_progra2.inventario_biblioteca.data.local.entity.LogPrestamo;
import com.examen_progra2.inventario_biblioteca.data.repository.LibroRepository;
import java.util.List;

public class LibroViewModel extends AndroidViewModel {

    private LibroRepository repository;
    private LiveData<List<Libro>> todosLosLibros;
    private LiveData<List<LogPrestamo>> todosLosLogs;

    public LibroViewModel(@NonNull Application application) {
        super(application);
        repository = new LibroRepository(application);
        todosLosLibros = repository.getTodosLosLibros();
        todosLosLogs = repository.getTodosLosLogs();
    }

    // Obtener todos los libros
    public LiveData<List<Libro>> getTodosLosLibros() {
        return todosLosLibros;
    }

    // Obtener todos los logs
    public LiveData<List<LogPrestamo>> getTodosLosLogs() {
        return todosLosLogs;
    }

    // Insertar libro
    public void insertarLibro(Libro libro, LibroRepository.OnOperationCompleteListener listener) {
        repository.insertarLibro(libro, listener);
    }

    // Actualizar libro
    public void actualizarLibro(Libro libro, LibroRepository.OnOperationCompleteListener listener) {
        repository.actualizarLibro(libro, listener);
    }

    // Eliminar libro
    public void eliminarLibro(Libro libro, LibroRepository.OnOperationCompleteListener listener) {
        repository.eliminarLibro(libro, listener);
    }

    // Sincronizar con servidor
    public void sincronizarConServidor(LibroRepository.OnSyncCompleteListener listener) {
        repository.sincronizarConServidor(listener);
    }

    // Obtener logs por libro
    public LiveData<List<LogPrestamo>> obtenerLogsPorLibro(int libroId) {
        return repository.obtenerLogsPorLibro(libroId);
    }

    // Obtener libro por ID
    public void obtenerLibroPorId(int id, LibroRepository.OnLibroLoadedListener listener) {
        repository.obtenerLibroPorId(id, listener);
    }
}