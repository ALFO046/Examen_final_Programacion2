package com.examen_progra2.inventario_biblioteca;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.examen_progra2.inventario_biblioteca.data.local.entity.Libro;
import com.examen_progra2.inventario_biblioteca.data.repository.LibroRepository;
import com.examen_progra2.inventario_biblioteca.ui.adapter.LibroAdapter;
import com.examen_progra2.inventario_biblioteca.ui.libros.AgregarLibroActivity;
import com.examen_progra2.inventario_biblioteca.ui.libros.LogsActivity;
import com.examen_progra2.inventario_biblioteca.viewmodel.LibroViewModel;
import com.google.android.material.button.MaterialButton;
import android.widget.TextView;
import android.widget.LinearLayout;

public class MainActivity extends AppCompatActivity implements LibroAdapter.OnLibroClickListener {

    private LibroViewModel viewModel;
    private LibroAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvContadorLibros;
    private LinearLayout layoutVacio;
    private MaterialButton btnAgregarLibro, btnSincronizar, btnVerLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inicializarVistas();
        configurarRecyclerView();
        configurarViewModel();
        configurarBotones();
    }

    private void inicializarVistas() {
        recyclerView = findViewById(R.id.recyclerViewLibros);
        tvContadorLibros = findViewById(R.id.tvContadorLibros);
        layoutVacio = findViewById(R.id.layoutVacio);
        btnAgregarLibro = findViewById(R.id.btnAgregarLibro);
        btnSincronizar = findViewById(R.id.btnSincronizar);
        btnVerLogs = findViewById(R.id.btnVerLogs);
    }

    private void configurarRecyclerView() {
        adapter = new LibroAdapter(this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void configurarViewModel() {
        viewModel = new ViewModelProvider(this).get(LibroViewModel.class);

        viewModel.getTodosLosLibros().observe(this, libros -> {
            adapter.setLibros(libros);

            if (libros == null || libros.isEmpty()) {
                layoutVacio.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                tvContadorLibros.setText("0 libros registrados");
            } else {
                layoutVacio.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                tvContadorLibros.setText(libros.size() + " libros registrados");
            }
        });
    }

    private void configurarBotones() {
        btnAgregarLibro.setOnClickListener(v -> {
            Intent intent = new Intent(this, AgregarLibroActivity.class);
            startActivity(intent);
        });

        btnSincronizar.setOnClickListener(v -> sincronizarConServidor());

        btnVerLogs.setOnClickListener(v -> {
            Intent intent = new Intent(this, LogsActivity.class);
            startActivity(intent);
        });
    }

    private void sincronizarConServidor() {
        Toast.makeText(this, "Sincronizando con servidor...", Toast.LENGTH_SHORT).show();

        viewModel.sincronizarConServidor(new LibroRepository.OnSyncCompleteListener() {
            @Override
            public void onSyncComplete(String message) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onSyncError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    public void onEditarClick(Libro libro) {
        Intent intent = new Intent(this, AgregarLibroActivity.class);
        intent.putExtra("LIBRO_ID", libro.getId());
        intent.putExtra("MODO_EDICION", true);
        startActivity(intent);
    }

    @Override
    public void onEliminarClick(Libro libro) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Libro")
                .setMessage("¿Estás seguro de eliminar '" + libro.getTitulo() + "'?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    viewModel.eliminarLibro(libro, new LibroRepository.OnOperationCompleteListener() {
                        @Override
                        public void onSuccess(String message) {
                            runOnUiThread(() -> {
                                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                Toast.makeText(MainActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}