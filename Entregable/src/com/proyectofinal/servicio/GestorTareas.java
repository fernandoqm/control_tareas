package com.proyectofinal.servicio;

import com.proyectofinal.dominio.Tarea;
import com.proyectofinal.repositorio.RepositorioTareas;
import java.util.List;

public class GestorTareas {
    private final RepositorioTareas repositorio;

    public GestorTareas(RepositorioTareas repositorio) {
        this.repositorio = repositorio;
    }

    // 1. agregarTarea(Tarea t)
    public void agregarTarea(Tarea t) {
        repositorio.guardar(t);
    }

    // Método auxiliar para crear tarea desde título y descripción (usado por la
    // API)
    public void crearNuevaTarea(String titulo, String descripcion) {
        Tarea t = new Tarea(titulo, descripcion);
        agregarTarea(t);
    }

    // 2. mostrarTareas()
    public List<Tarea> mostrarTareas() {
        return repositorio.listar();
    }

    // 3. buscar(int id)
    public Tarea buscar(int id) {
        return repositorio.buscar(id);
    }

    // 4. marcar(int id) - Marca como COMPLETADA
    public void marcar(int id) {
        repositorio.actualizarEstado(id, "COMPLETADA");
    }

    // Método auxiliar para cambiar a cualquier estado (usado por la API para Drag &
    // Drop)
    public void cambiarEstado(int id, String nuevoEstado) {
        repositorio.actualizarEstado(id, nuevoEstado);
    }

    // 5. eliminar(int id)
    public void eliminar(int id) {
        repositorio.eliminar(id);
    }
}
