package com.proyectofinal.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.proyectofinal.dominio.Tarea;
import com.proyectofinal.servicio.GestorTareas;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

public class ControladorTareas implements HttpHandler {
    private final GestorTareas gestor;

    public ControladorTareas(GestorTareas gestor) {
        this.gestor = gestor;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // CORS headers
        // Permite que cualquier origen acceda a la API
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        // Permite los metodos GET, POST, PUT, DELETE, OPTIONS
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        // Permite los headers Content-Type
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            // Si es una peticion OPTIONS, se envia un codigo 204
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (method.equals("GET") && path.equals("/api/tareas")) {
                handleGet(exchange);
            } else if (method.equals("POST") && path.equals("/api/tareas")) {
                handlePost(exchange);
            } else if (method.equals("PUT") && path.startsWith("/api/tareas/")) {
                handlePut(exchange);
            } else if (method.equals("DELETE") && path.startsWith("/api/tareas/")) {
                handleDelete(exchange);
            } else {
                sendResponse(exchange, 404, "{\"error\": \"Ruta no encontrada\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "{\"error\": \"Error interno del servidor: " + e.getMessage() + "\"}");
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        List<Tarea> tareas = gestor.mostrarTareas();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < tareas.size(); i++) {
            Tarea t = tareas.get(i);
            json.append(String.format("{\"id\":%d,\"titulo\":\"%s\",\"descripcion\":\"%s\",\"estado\":\"%s\"}",
                    t.getId(),
                    t.getTitulo().replace("\"", "\\\""),
                    t.getDescripcion().replace("\"", "\\\""),
                    t.getEstado()));
            if (i < tareas.size() - 1)
                json.append(",");
        }
        json.append("]");
        sendResponse(exchange, 200, json.toString());
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        String body = readBody(exchange.getRequestBody());
        String titulo = extractJsonValue(body, "titulo");
        String descripcion = extractJsonValue(body, "descripcion");

        if (titulo == null) {
            sendResponse(exchange, 400, "{\"error\": \"Titulo requerido\"}");
            return;
        }

        gestor.crearNuevaTarea(titulo, descripcion);
        sendResponse(exchange, 201, "{\"mensaje\": \"Tarea creada\"}");
    }

    private void handlePut(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));

        String body = readBody(exchange.getRequestBody());
        String nuevoEstado = extractJsonValue(body, "estado");

        if (nuevoEstado != null) {
            gestor.cambiarEstado(id, nuevoEstado);
            sendResponse(exchange, 200, "{\"mensaje\": \"Estado actualizado\"}");
        } else {
            sendResponse(exchange, 400, "{\"error\": \"Estado requerido\"}");
        }
    }

    private void handleDelete(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
        gestor.eliminar(id);
        sendResponse(exchange, 200, "{\"mensaje\": \"Tarea eliminada\"}");
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String readBody(InputStream is) {
        try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
            return scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
        }
    }

    private String extractJsonValue(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search);
        if (start == -1)
            return null;
        start += search.length();

        // Salta los espacios en blanco
        while (start < json.length() && json.charAt(start) == ' ') {
            start++;
        }

        // Verifica si el valor es una cadena (empieza con ")
        if (start < json.length() && json.charAt(start) == '"') {
            start++; // Skip opening quote
            int end = json.indexOf('"', start);
            if (end == -1)
                return "";
            return json.substring(start, end).trim();
        }

        // Si no es una cadena, encuentra el final por coma o }
        int end = json.indexOf(",", start);
        if (end == -1)
            end = json.indexOf("}", start);
        if (end == -1)
            return "";

        return json.substring(start, end).trim();
    }
}
