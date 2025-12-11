package com.examen_progra2.inventario_biblioteca.ui.libros;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.examen_progra2.inventario_biblioteca.R;
import com.examen_progra2.inventario_biblioteca.data.local.entity.Libro;
import com.examen_progra2.inventario_biblioteca.data.repository.LibroRepository;
import com.examen_progra2.inventario_biblioteca.viewmodel.LibroViewModel;
import com.google.android.material.textfield.TextInputEditText;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class AgregarLibroActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_IMAGE_CAPTURE = 101;

    private LibroViewModel viewModel;
    private TextInputEditText etTitulo, etAutor, etIsbn, etEditorial, etAnio;
    private AutoCompleteTextView actvCategoria;
    private CheckBox cbDisponible;
    private ImageView ivPortadaPreview;
    private Button btnTomarFoto, btnGuardar, btnCancelar;
    private TextView tvTituloPagina;

    private String rutaImagenGuardada = null;
    private boolean modoEdicion = false;
    private int libroId = -1;
    private Libro libroActual = null;

    private String[] categorias = {
            "Ficción", "No Ficción", "Ciencia", "Historia", "Biografía",
            "Tecnología", "Arte", "Filosofía", "Poesía", "Drama", "Romance",
            "Aventura", "Misterio", "Fantasía", "Terror", "Ciencia Ficción"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_libro);

        inicializarVistas();
        configurarViewModel();
        verificarModoEdicion();
        configurarCategorias();
        configurarBotones();
    }

    private void inicializarVistas() {
        tvTituloPagina = findViewById(R.id.tvTituloPagina);
        etTitulo = findViewById(R.id.etTitulo);
        etAutor = findViewById(R.id.etAutor);
        etIsbn = findViewById(R.id.etIsbn);
        etEditorial = findViewById(R.id.etEditorial);
        etAnio = findViewById(R.id.etAnio);
        actvCategoria = findViewById(R.id.actvCategoria);
        cbDisponible = findViewById(R.id.cbDisponible);
        ivPortadaPreview = findViewById(R.id.ivPortadaPreview);
        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
    }

    private void configurarViewModel() {
        viewModel = new ViewModelProvider(this).get(LibroViewModel.class);
    }

    private void verificarModoEdicion() {
        Intent intent = getIntent();
        modoEdicion = intent.getBooleanExtra("MODO_EDICION", false);
        libroId = intent.getIntExtra("LIBRO_ID", -1);

        if (modoEdicion && libroId != -1) {
            tvTituloPagina.setText("✏️ Editar Libro");
            btnGuardar.setText("💾 Actualizar");
            cargarDatosLibro();
        } else {
            tvTituloPagina.setText("📚 Agregar Nuevo Libro");
            btnGuardar.setText("💾 Guardar");
        }
    }

    private void cargarDatosLibro() {
        viewModel.obtenerLibroPorId(libroId, new LibroRepository.OnLibroLoadedListener() {
            @Override
            public void onLibroLoaded(Libro libro) {
                runOnUiThread(() -> {
                    if (libro != null) {
                        libroActual = libro;
                        etTitulo.setText(libro.getTitulo());
                        etAutor.setText(libro.getAutor());
                        etIsbn.setText(libro.getIsbn());
                        etEditorial.setText(libro.getEditorial());
                        etAnio.setText(String.valueOf(libro.getAnioPublicacion()));
                        actvCategoria.setText(libro.getCategoria(), false);
                        cbDisponible.setChecked(libro.isDisponible());

                        if (libro.getRutaImagen() != null && !libro.getRutaImagen().isEmpty()) {
                            rutaImagenGuardada = libro.getRutaImagen();
                            cargarImagenDesdeRuta(libro.getRutaImagen());
                        }
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(AgregarLibroActivity.this, "Error al cargar libro", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void cargarImagenDesdeRuta(String ruta) {
        try {
            Uri imageUri = Uri.parse(ruta);
            ivPortadaPreview.setImageURI(imageUri);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void configurarCategorias() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categorias
        );
        actvCategoria.setAdapter(adapter);
    }

    private void configurarBotones() {
        btnTomarFoto.setOnClickListener(v -> verificarPermisosCamara());

        btnGuardar.setOnClickListener(v -> guardarLibro());

        btnCancelar.setOnClickListener(v -> finish());
    }

    private void verificarPermisosCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            abrirCamara();
        }
    }

    private void abrirCamara() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } else {
            Toast.makeText(this, "No se puede abrir la cámara", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                abrirCamara();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            ivPortadaPreview.setImageBitmap(imageBitmap);

            // Guardar imagen en almacenamiento interno
            rutaImagenGuardada = guardarImagenEnAlmacenamiento(imageBitmap);
        }
    }

    private String guardarImagenEnAlmacenamiento(Bitmap bitmap) {
        try {
            File directorio = new File(getFilesDir(), "portadas");
            if (!directorio.exists()) {
                directorio.mkdirs();
            }

            String nombreArchivo = "portada_" + System.currentTimeMillis() + ".jpg";
            File archivoImagen = new File(directorio, nombreArchivo);

            FileOutputStream fos = new FileOutputStream(archivoImagen);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            fos.close();

            return archivoImagen.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar imagen", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void guardarLibro() {
        // Validaciones
        String titulo = etTitulo.getText().toString().trim();
        String autor = etAutor.getText().toString().trim();
        String isbn = etIsbn.getText().toString().trim();
        String editorial = etEditorial.getText().toString().trim();
        String anioStr = etAnio.getText().toString().trim();
        String categoria = actvCategoria.getText().toString().trim();

        if (titulo.isEmpty()) {
            etTitulo.setError("Ingrese el título");
            etTitulo.requestFocus();
            return;
        }

        if (autor.isEmpty()) {
            etAutor.setError("Ingrese el autor");
            etAutor.requestFocus();
            return;
        }

        if (isbn.isEmpty()) {
            etIsbn.setError("Ingrese el ISBN");
            etIsbn.requestFocus();
            return;
        }

        if (editorial.isEmpty()) {
            etEditorial.setError("Ingrese la editorial");
            etEditorial.requestFocus();
            return;
        }

        if (anioStr.isEmpty()) {
            etAnio.setError("Ingrese el año");
            etAnio.requestFocus();
            return;
        }

        if (categoria.isEmpty()) {
            Toast.makeText(this, "Seleccione una categoría", Toast.LENGTH_SHORT).show();
            return;
        }

        int anio;
        try {
            anio = Integer.parseInt(anioStr);
            if (anio < 1000 || anio > 2100) {
                etAnio.setError("Año inválido");
                etAnio.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etAnio.setError("Ingrese un año válido");
            etAnio.requestFocus();
            return;
        }

        boolean disponible = cbDisponible.isChecked();

        if (modoEdicion && libroActual != null) {
            // Actualizar libro existente
            libroActual.setTitulo(titulo);
            libroActual.setAutor(autor);
            libroActual.setIsbn(isbn);
            libroActual.setEditorial(editorial);
            libroActual.setAnioPublicacion(anio);
            libroActual.setCategoria(categoria);
            libroActual.setDisponible(disponible);

            if (rutaImagenGuardada != null) {
                libroActual.setRutaImagen(rutaImagenGuardada);
            }

            viewModel.actualizarLibro(libroActual, new LibroRepository.OnOperationCompleteListener() {
                @Override
                public void onSuccess(String message) {
                    runOnUiThread(() -> {
                        Toast.makeText(AgregarLibroActivity.this, message, Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        Toast.makeText(AgregarLibroActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            });
        } else {
            // Crear nuevo libro
            Libro nuevoLibro = new Libro(titulo, autor, isbn, editorial, anio, categoria);
            nuevoLibro.setDisponible(disponible);

            if (rutaImagenGuardada != null) {
                nuevoLibro.setRutaImagen(rutaImagenGuardada);
            }

            viewModel.insertarLibro(nuevoLibro, new LibroRepository.OnOperationCompleteListener() {
                @Override
                public void onSuccess(String message) {
                    runOnUiThread(() -> {
                        Toast.makeText(AgregarLibroActivity.this, message, Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        Toast.makeText(AgregarLibroActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            });
        }
    }
}