package com.examen_progra2.inventario_biblioteca.ui.libros;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.examen_progra2.inventario_biblioteca.R;
import com.examen_progra2.inventario_biblioteca.ui.adapter.LogAdapter;
import com.examen_progra2.inventario_biblioteca.viewmodel.LibroViewModel;

public class LogsActivity extends AppCompatActivity {

    private LibroViewModel viewModel;
    private LogAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvContadorLogs;
    private LinearLayout layoutVacio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logs);

        inicializarVistas();
        configurarRecyclerView();
        configurarViewModel();
    }

    private void inicializarVistas() {
        recyclerView = findViewById(R.id.recyclerViewLogs);
        tvContadorLogs = findViewById(R.id.tvContadorLogs);
        layoutVacio = findViewById(R.id.layoutVacio);
    }

    private void configurarRecyclerView() {
        adapter = new LogAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void configurarViewModel() {
        viewModel = new ViewModelProvider(this).get(LibroViewModel.class);

        viewModel.getTodosLosLogs().observe(this, logs -> {
            adapter.setLogs(logs);

            if (logs == null || logs.isEmpty()) {
                layoutVacio.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                tvContadorLogs.setText("0 registros");
            } else {
                layoutVacio.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                tvContadorLogs.setText(logs.size() + " registros");
            }
        });
    }
}