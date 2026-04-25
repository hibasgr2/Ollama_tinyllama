package com.example.ollama_saghirhiba;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.converter.gson.GsonConverterFactory;

import retrofit2.Retrofit;
public class MainActivity extends AppCompatActivity {

    private EditText promptEditText;
    private Button sendButton;
    private TextView responseTextView;
    private OllamaService ollamaService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        promptEditText = findViewById(R.id.promptEditText);
        sendButton = findViewById(R.id.sendButton);
        responseTextView = findViewById(R.id.responseTextView);

        // Configuration de Retrofit pour Ollama
        // 10.0.2.2 est l'adresse pour accéder au localhost de la machine hôte depuis l'émulateur
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.143.165:11434/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ollamaService = retrofit.create(OllamaService.class);

        sendButton.setOnClickListener(v -> {
            String prompt = promptEditText.getText().toString().trim();
            if (!prompt.isEmpty()) {
                generateResponse(prompt);
            } else {
                Toast.makeText(MainActivity.this, getString(R.string.empty_prompt_error), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateResponse(String prompt) {
        responseTextView.setText(getString(R.string.generating));
        sendButton.setEnabled(false);

        // Utilisation du modèle tinyllama
        OllamaRequest request = new OllamaRequest("tinyllama", prompt, false);

        ollamaService.generate(request).enqueue(new Callback<OllamaResponse>() {
            @Override
            public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                sendButton.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    responseTextView.setText(response.body().getResponse());
                } else {
                    responseTextView.setText(getString(R.string.error_code, response.code()));
                    Log.e("Ollama", "Error: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<OllamaResponse> call, Throwable t) {
                sendButton.setEnabled(true);
                responseTextView.setText(getString(R.string.connection_failure, t.getMessage()));
                Log.e("Ollama", "Failure", t);
            }
        });
    }
}