package com.examen_progra2.inventario_biblioteca.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.examen_progra2.inventario_biblioteca.R;
import com.examen_progra2.inventario_biblioteca.data.local.entity.LogPrestamo;
import java.util.ArrayList;
import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {

    private List<LogPrestamo> listaLogs = new ArrayList<>();
    private Context context;

    public LogAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        LogPrestamo log = listaLogs.get(position);

        holder.tvAccion.setText(log.getAccion());
        holder.tvDetalles.setText(log.getDetalles());
        holder.tvUsuario.setText("Usuario: " + log.getUsuario());

        // Colores según el tipo de acción
        int color;
        switch (log.getAccion()) {
            case "CREACION":
                color = 0xFF4CAF50; // Verde
                break;
            case "ACTUALIZACION":
                color = 0xFF2196F3; // Azul
                break;
            case "ELIMINACION":
                color = 0xFFF44336; // Rojo
                break;
            case "SINCRONIZACION":
                color = 0xFF9C27B0; // Morado
                break;
            case "ERROR":
                color = 0xFFFF9800; // Naranja
                break;
            case "PRESTAMO":
                color = 0xFF00BCD4; // Cyan
                break;
            case "DEVOLUCION":
                color = 0xFF8BC34A; // Verde claro
                break;
            default:
                color = 0xFF757575; // Gris
                break;
        }
        holder.tvAccion.setBackgroundColor(color);
    }

    @Override
    public int getItemCount() {
        return listaLogs.size();
    }

    public void setLogs(List<LogPrestamo> logs) {
        this.listaLogs = logs;
        notifyDataSetChanged();
    }

    public static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvAccion, tvDetalles, tvUsuario;

        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAccion = itemView.findViewById(R.id.tvAccion);
            tvDetalles = itemView.findViewById(R.id.tvDetalles);
            tvUsuario = itemView.findViewById(R.id.tvUsuario);
        }
    }
}
