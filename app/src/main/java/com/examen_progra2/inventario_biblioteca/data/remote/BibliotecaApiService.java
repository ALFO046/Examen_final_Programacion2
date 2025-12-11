package com.examen_progra2.inventario_biblioteca.data.remote;

import com.examen_progra2.inventario_biblioteca.data.local.entity.Libro;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface BibliotecaApiService {

    @POST("posts")
    Call<ApiResponse> sincronizarLibro(@Body Libro libro);

    @PUT("posts/{id}")
    Call<ApiResponse> actualizarLibro(@Path("id") int id, @Body Libro libro);

    @GET("posts")
    Call<List<Libro>> obtenerLibros();

    @DELETE("posts/{id}")
    Call<ApiResponse> eliminarLibro(@Path("id") int id);
}
