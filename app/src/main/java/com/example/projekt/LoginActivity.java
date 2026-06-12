package com.example.projekt;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoToRegister;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        checkUserSession();

        setupViews();

        setupClickListeners();
    }

    private void checkUserSession() {
        if (mAuth.getCurrentUser() != null) {
            navigateToMain();
        }
    }

    private void setupViews() {
        etEmail = findViewById(R.id.editTextUserame);
        etPassword = findViewById(R.id.editTextPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
    }

    private void setupClickListeners() {
        // Lambda izraz za Login gumb
        btnLogin.setOnClickListener(v -> handleLogin());

        // Lambda izraz za odlazak na Registraciju
        btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void handleLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validacija ulaznih podataka
        if (email.isEmpty()) {
            showToast("Unesite email adresu");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Unesite ispravan format emaila");
            return;
        }

        if (password.isEmpty()) {
            showToast("Unesite lozinku");
            return;
        }

        // Poziv Firebase prijave
        performFirebaseSignIn(email, password);
    }

    private void performFirebaseSignIn(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        navigateToMain();
                    } else {
                        String errorMessage = task.getException() != null ?
                                task.getException().getMessage() : "Neuspješna prijava";
                        showToast("Greška: " + errorMessage);
                    }
                });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, ListActivity.class);
        // Onemogućujemo povratak na Login ekran klikom na gumb 'Back'
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}