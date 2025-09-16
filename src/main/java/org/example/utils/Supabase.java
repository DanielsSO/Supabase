package org.example.utils;

import java.net.URI;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.*;
import com.google.gson.*;
import org.example.models.contacto;
import org.json.JSONArray;
import org.json.JSONObject;

public class Supabase {

    private static final String SUPABASE_URL = "https://zqvnqxmdeobupnjyckci.supabase.co";
    private static final String API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inpxdm5xeG1kZW9idXBuanlja2NpIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTc2Mzc2OTcsImV4cCI6MjA3MzIxMzY5N30.6jPEh1GNW8XzQIeT7OOMHd4ZtFec--LOgGiIpnoEHGM"; // anon/public key
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    private String accessToken;

    // ---------------- LOGIN ----------------
    public boolean login(String email, String password) {
        try {
            String json = gson.toJson(Map.of("email", email, "password", password));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/auth/v1/token?grant_type=password"))
                    .header("apikey", API_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject obj = gson.fromJson(response.body(), JsonObject.class);
                accessToken = obj.get("access_token").getAsString();
                return true;
            } else {
                System.out.println("Login fallido: " + response.body());
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- OBTENER CONTACTOS ----------------
    public List<contacto> obtenerContactos() {
        List<contacto> lista = new ArrayList<>();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/contactos"))
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
            String body = response.body().trim();

            if (!body.startsWith("[")) {
                body = "[]"; // respuesta vacía segura
            }

            JSONArray arr = new JSONArray(body);

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                lista.add(new contacto(
                        obj.getInt("id"),
                        obj.getString("nombre"),
                        obj.getString("email"),
                        obj.getString("telefono")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ---------------- AGREGAR CONTACTO ----------------
    public void agregarContacto(contacto c) {
        try {
            JSONObject json = new JSONObject()
                    .put("nombre", c.getNombre())
                    .put("email", c.getEmail())
                    .put("telefono", c.getTelefono());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/contactos"))
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer " + API_KEY) // usa anon key
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=representation")
                    .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                    .build();

            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
            System.out.println(response.body()); // para depuración

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- EDITAR CONTACTO ----------------
    public void editarContacto(contacto c) {
        try {
            JSONObject json = new JSONObject()
                    .put("nombre", c.getNombre())
                    .put("email", c.getEmail())
                    .put("telefono", c.getTelefono());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/contactos?id=eq." + c.getId()))
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(json.toString()))
                    .build();

            client.send(request, BodyHandlers.ofString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- ELIMINAR CONTACTO ----------------
    public void eliminarContacto(int id) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/contactos?id=eq." + id))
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