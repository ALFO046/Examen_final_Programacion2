package com.examen_progra2.inventario_biblioteca.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.examen_progra2.inventario_biblioteca.data.local.entity.LogPrestamo;
import java.util.List;

@Dao
public interface LogPrestamoDao {

    @Query("SELECT * FROM log_prestamos ORDER BY timestamp DESC")
    LiveData<List<LogPrestamo>> getAllLogs();

    @Query("SELECT * FROM log_prestamos WHERE libroId = :libroId ORDER BY timestamp DESC")
    LiveData<List<LogPrestamo>> getLogsByLibro(int libroId);

    @Insert
    void insertLog(LogPrestamo log);

    @Query("DELETE FROM log_prestamos WHERE timestamp < :timestamp")
    void deleteLogsAnteriores(long timestamp);

    @Query("SELECT COUNT(*) FROM log_prestamos")
    int contarLogs();
}
