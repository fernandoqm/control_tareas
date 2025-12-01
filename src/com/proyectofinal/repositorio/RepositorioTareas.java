package com.proyectofinal.repositorio;

import com.proyectofinal.dominio.Tarea;
import java.util.List;

public interface RepositorioTareas {
    void guardar(Tarea tarea);

    List<Tarea> listar();

    Tarea buscar(int id);

    void eliminar(int id);

    void actualizarEstado(int id, String estado);
}
