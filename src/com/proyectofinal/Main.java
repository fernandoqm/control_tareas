package com.proyectofinal;

import com.sun.net.httpserver.HttpServer;
import com.proyectofinal.api.ControladorTareas;
import com.proyectofinal.infraestructura.RepositorioTareasSQLite;
import com.proyectofinal.servicio.GestorTareas;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        int puerto = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(puerto), 0);

        RepositorioTareasSQLite repositorio = new RepositorioTareasSQLite();
        GestorTareas gestor = new GestorTareas(repositorio);
        ControladorTareas controlador = new ControladorTareas(gestor);

        server.createContext("/api/tareas", controlador);

        // Archivos de servidor
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            // Evita la exploración de directorios
            if (path.contains("..")) {
                exchange.sendResponseHeaders(403, -1);
                return;
            }

            java.io.File file = new java.io.File("." + path);
            if (file.exists() && !file.isDirectory()) {
                String mimeType = "application/octet-stream";
                if (path.endsWith(".html"))
                    mimeType = "text/html";
                else if (path.endsWith(".css"))
                    mimeType = "text/css";
                else if (path.endsWith(".js"))
                    mimeType = "application/javascript";
                else if (path.endsWith(".jpg") || path.endsWith(".jpeg"))
                    mimeType = "image/jpeg";
                else if (path.endsWith(".png"))
                    mimeType = "image/png";

                exchange.getResponseHeaders().add("Content-Type", mimeType);
                exchange.sendResponseHeaders(200, file.length());
                try (java.io.InputStream is = new java.io.FileInputStream(file);
                        java.io.OutputStream os = exchange.getResponseBody()) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = is.read(buffer)) != -1) {
                        os.write(buffer, 0, len);
                    }
                }
            } else {
                exchange.sendResponseHeaders(404, -1);
            }
        });

        server.setExecutor(null);
        System.out.println("Servidor iniciado en http://localhost:" + puerto);
        server.start();
    }
}
