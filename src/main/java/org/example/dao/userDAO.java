package org.example.dao;
import com.google.gson.Gson;
import org.json.JSONArray;
import org.example.utils.Supabase;

public class userDAO {
    private Supabase supabaseClient = new Supabase();
    private Gson gson = new Gson();

    public boolean autenticar(String email, String password) {
        return supabaseClient.login(email, password);
    }
}
