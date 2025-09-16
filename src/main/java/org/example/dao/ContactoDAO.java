package org.example.dao;

import com.google.gson.Gson;
import org.example.models.contacto;
import java.net.http.*;
import java.net.URI;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.*;

public class ContactoDAO {

    private static final String SUPABASE_URL = "https://zqvnqxmdeobupnjyckci.supabase.co";
    private static final String API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inpxdm5xeG1kZW9idXBuanlja2NpIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTc2Mzc2OTcsImV4cCI6MjA3MzIxMzY5N30.6jPEh1GNW8XzQIeT7OOMHd4ZtFec--LOgGiIpnoEHGM";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    // Obtener todos los contactos
    public List<contacto> obtenerTodos() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "?select=*"))
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());

            contacto[] contactosArray = gson.fromJson(response.body(), contacto[].class);
            return Arrays.asList(contactosArray);

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Agregar contacto
    public void agregar(contacto c) {
        try {
            String json = gson.toJson(Map.of(
                    "nombre", c.getNombre(),
                    "email", c.getEmail(),
                    "telefono", c.getTelefono()
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL))
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.send(request, BodyHandlers.ofString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Editar contacto
    public void editar(contacto c) {
        try {
            String json = gson.toJson(Map.of(
                    "nombre", c.getNombre(),
                    "email", c.getEmail(),
                    "telefono", c.getTelefono()
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "?id=eq." + c.getId()))
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.send(request, BodyHandlers.ofString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Eliminar contacto
    public void eliminar(int id) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "?id=eq." + id))
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer " + API_KEY)
                    .DELETE()
                    .build();

            client.send(request, BodyHandlers.ofString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

