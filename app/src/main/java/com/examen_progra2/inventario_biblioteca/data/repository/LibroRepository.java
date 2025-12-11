package com.examen_progra2.inventario_biblioteca.data.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.examen_progra2.inventario_biblioteca.data.local.BibliotecaDatabase;
import com.examen_progra2.inventario_biblioteca.data.local.dao.LibroDao;
import com.examen_progra2.inventario_biblioteca.data.local.dao.LogPrestamoDao;
import com.examen_progra2.inventario_biblioteca.data.local.entity.Libro;
import com.examen_progra2.inventario_biblioteca.data.local.entity.LogPrestamo;
import com.examen_progra2.inventario_biblioteca.data.remote.ApiResponse;
import com.examen_progra2.inventario_biblioteca.data.remote.RetrofitClient;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LibroRepository {

    private static final String TAG = "LibroRepository";
    private final LibroDao libroDao;
    private final LogPrestamoDao logDao;
    private final LiveData<List<Libro>> todosLosLibros;
    private final LiveData<List<LogPrestamo>> todosLosLogs;
    private final ExecutorService executorService;

    public LibroRepository(Application application) {
        BibliotecaDatabase database = BibliotecaDatabase.getDatabase(application);
        libroDao = database.libroDao();
        logDao = database.logPrestamoDao();
        todosLosLibros = libroDao.getAllLibros();
        todosLosLogs = logDao.getAllLogs();
        executorService = Executors.newFixedThreadPool(4);
    }

    public LiveData<List<Libro>> getTodosLosLibros() {
        return todosLosLibros;
    }

    public LiveData<List<LogPrestamo>> getTodosLosLogs() {
        return todosLosLogs;
    }

    // CREATE
    public void insertarLibro(Libro libro, OnOperationCompleteListener listener) {
        executorService.execute(() -> {
            try {
                long id = libroDao.insertLibro(libro);
                libro.setId((int) id);
                registrarLog((int) id, "CREACION", "Usuario", "Libro creado: " + libro.getTitulo());
                if (listener != null) {
                    listener.onSuccess("Libro agregado exitosamente");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error al insertar libro", e);
                if (listener != null) {
                    listener.onError("Error: " + e.getMessage());
                }
            }
        });
    }

    // READ
    public void obtenerLibroPorId(int id, OnLibroLoadedListener listener) {
        executorService.execute(() -> {
            try {
                Libro libro = libroDao.getLibroById(id);
                if (listener != null) {
                    listener.onLibroLoaded(libro);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError("Error: " + e.getMessage());
                }
            }
        });
    }

    // UPDATE
    public void actualizarLibro(Libro libro, OnOperationCompleteListener listener) {
        executorService.execute(() -> {
            try {
                libro.setFechaActualizacion(System.currentTimeMillis());
                libro.setSincronizado(false);
                libroDao.updateLibro(libro);
                registrarLog(libro.getId(), "ACTUALIZACION", "Usuario", "Libro actualizado: " + libro.getTitulo());
                if (listener != null) {
                    listener.onSuccess("Libro actualizado exitosamente");
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError("Error: " + e.getMessage());
                }
            }
        });
    }

    // DELETE
    public void eliminarLibro(Libro libro, OnOperationCompleteListener listener) {
        executorService.execute(() -> {
            try {
                libroDao.deleteLibro(libro);
                registrarLog(libro.getId(), "ELIMINACION", "Usuario", "Libro eliminado: " + libro.getTitulo());
                if (listener != null) {
                    listener.onSuccess("Libro eliminado");
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError("Error: " + e.getMessage());
                }
            }
        });
    }

    // SINCRONIZAR
    public void sincronizarConServidor(OnSyncCompleteListener listener) {
        executorService.execute(() -> {
            try {
                List<Libro> librosNoSincronizados = libroDao.getLibrosNoSincronizados();

                if (librosNoSincronizados.isEmpty()) {
                    if (listener != null) {
                        listener.onSyncComplete("No hay libros pendientes");
                    }
                    return;
                }

                final int[] sincronizados = {0};
                final int[] errores = {0};
                final int total = librosNoSincronizados.size();

                for (Libro libro : librosNoSincronizados) {
                    Call<ApiResponse> call = RetrofitClient.getInstance()
                            .getApiService()
                            .sincronizarLibro(libro);

                    call.enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (response.isSuccessful()) {
                                executorService.execute(() -> {
                                    libroDao.marcarComoSincronizado(libro.getId());
                                    registrarLog(libro.getId(), "SINCRONIZACION", "Sistema",
                                            "Sincronizado exitosamente");
                                });
                                sincronizados[0]++;
                            } else {
                                errores[0]++;
                                registrarLog(libro.getId(), "ERROR", "Sistema",
                                        "Error HTTP " + response.code());
                            }
                            checkSyncComplete(sincronizados[0], errores[0], total, listener);
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            errores[0]++;
                            registrarLog(libro.getId(), "ERROR", "Sistema",
                                    "Error: " + t.getMessage());
                            checkSyncComplete(sincronizados[0], errores[0], total, listener);
                        }
                    });
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onSyncError("Error: " + e.getMessage());
                }
            }
        });
    }

    private void checkSyncComplete(int sincronizados, int errores, int total, OnSyncCompleteListener listener) {
        if (sincronizados + errores >= total) {
            String mensaje = sincronizados + " sincronizados";
            if (errores > 0) {
                mensaje += ", " + errores + " errores";
            }
            if (listener != null) {
                listener.onSyncComplete(mensaje);
            }
        }
    }

    private void registrarLog(int libroId, String accion, String usuario, String detalles) {
        executorService.execute(() -> {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
                String fechaHora = dateFormat.format(new Date());

                LogPrestamo log = new LogPrestamo();
                log.setLibroId(libroId);
                log.setAccion(accion);
                log.setUsuario(usuario);
                log.setDetalles(fechaHora + " - " + detalles);

                logDao.insertLog(log);
            } catch (Exception e) {
                Log.e(TAG, "Error al registrar log", e);
            }
        });
    }

    public LiveData<List<LogPrestamo>> obtenerLogsPorLibro(int libroId) {
        return logDao.getLogsByLibro(libroId);
    }

    // Interfaces
    public interface OnOperationCompleteListener {
        void onSuccess(String message);
        void onError(String error);
    }

    public interface OnLibroLoadedListener {
        void onLibroLoaded(Libro libro);
        void onError(String error);
    }

    public interface OnSyncCompleteListener {
        void onSyncComplete(String message);
        void onSyncError(String error);
    }
}
