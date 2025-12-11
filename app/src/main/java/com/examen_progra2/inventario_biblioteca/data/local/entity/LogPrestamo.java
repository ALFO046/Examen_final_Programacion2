package com.examen_progra2.inventario_biblioteca.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "log_prestamos")
public class LogPrestamo {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int libroId;
    private String accion;
    private String usuario;
    private String detalles;
    private long timestamp;

    public LogPrestamo() {
        this.timestamp = System.currentTimeMillis();
    }

    public LogPrestamo(int libroId, String accion, String usuario, String detalles) {
        this.libroId = libroId;
        this.accion = accion;
        this.usuario = usuario;
        this.detalles = detalles;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLibroId() { return libroId; }
    public void setLibroId(int libroId) { this.libroId = libroId; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getDetalles() { return detalles; }
    public void setDetalles(String detalles) { this.detalles = detalles; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}