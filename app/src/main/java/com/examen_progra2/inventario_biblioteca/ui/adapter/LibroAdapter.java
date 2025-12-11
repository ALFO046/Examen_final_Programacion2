package com.examen_progra2.inventario_biblioteca.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.examen_progra2.inventario_biblioteca.R;
import com.examen_progra2.inventario_biblioteca.data.local.entity.Libro;
import java.util.ArrayList;
import java.util.List;

public class LibroAdapter extends RecyclerView.Adapter<LibroAdapter.LibroViewHolder> {

    private List<Libro> listaLibros = new ArrayList<>();
    private Context context;
    private OnLibroClickListener listener;

    public interface OnLibroClickListener {
        void onEditarClick(Libro libro);
        void onEliminarClick(Libro libro);
    }

    public LibroAdapter(Context context, OnLibroClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LibroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_libro, parent, false);
        return new LibroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LibroViewHolder holder, int position) {
        Libro libro = listaLibros.get(position);

        holder.tvTitulo.setText(libro.getTitulo());
        holder.tvAutor.setText(libro.getAutor());
        holder.tvIsbn.setText("ISBN: " + libro.getIsbn());
        holder.tvCategoria.setText(libro.getCategoria());

        // Estado de disponibilidad
        if (libro.isDisponible()) {
            holder.tvDisponible.setText("✓ Disponible");
            holder.tvDisponible.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.tvDisponible.setText("✗ No disponible");
            holder.tvDisponible.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        }

        // Cargar imagen de portada
        if (libro.getRutaImagen() != null && !libro.getRutaImagen().isEmpty()) {
            Glide.with(context)
                    .load(libro.getRutaImagen())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.ivPortada);
        } else {
            holder.ivPortada.setImageResource(R.drawable.ic_launcher_background);
        }

        // Botones de acción
        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditarClick(libro);
            }
        });

        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminarClick(libro);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaLibros.size();
    }

    public void setLibros(List<Libro> libros) {
        this.listaLibros = libros;
        notifyDataSetChanged();
    }

    public static class LibroViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPortada;
        TextView tvTitulo, tvAutor, tvIsbn, tvCategoria, tvDisponible;
        ImageButton btnEditar, btnEliminar;

        public LibroViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPortada = itemView.findViewById(R.id.ivPortada);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvAutor = itemView.findViewById(R.id.tvAutor);
            tvIsbn = itemView.findViewById(R.id.tvIsbn);
            tvCategoria = itemView.findViewById(R.id.tvCategoria);
            tvDisponible = itemView.findViewById(R.id.tvDisponible);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}