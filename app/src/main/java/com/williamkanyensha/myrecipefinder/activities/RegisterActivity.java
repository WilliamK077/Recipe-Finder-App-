package com.williamkanyensha.myrecipefinder.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.williamkanyensha.myrecipefinder.MainActivity;
import com.williamkanyensha.myrecipefinder.databinding.ActivityRegisterBinding;
import com.williamkanyensha.myrecipefinder.models.User;
import com.williamkanyensha.myrecipefinder.utils.Constants;

public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.registerButton.setOnClickListener(v -> registerUser());
        
        binding.loginText.setOnClickListener(v -> {
            finish();
        });
    }
    
    private void registerUser() {
        String name = binding.nameEditText.getText().toString().trim();
        String email = binding.emailEditText.getText().toString().trim();
        String password = binding.passwordEditText.getText().toString().trim();
        String confirmPassword = binding.confirmPasswordEditText.getText().toString().trim();
        
        if (TextUtils.isEmpty(name)) {
            binding.nameEditText.setError("Name is required");
            return;
        }
        
        if (TextUtils.isEmpty(email)) {
            binding.emailEditText.setError("Email is required");
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            binding.passwordEditText.setError("Password is required");
            return;
        }
        
        if (password.length() < 6) {
            binding.passwordEditText.setError("Password must be at least 6 characters");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            binding.confirmPasswordEditText.setError("Passwords do not match");
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.registerButton.setEnabled(false);
        
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            saveUserToFirestore(firebaseUser.getUid(), email, name);
                        }
                    } else {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.registerButton.setEnabled(true);
                        String errorMessage = task.getException() != null ? 
                                task.getException().getMessage() : "Registration failed";
                        Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }
    
    private void saveUserToFirestore(String userId, String email, String name) {
        User user = new User(userId, email, name);
        
        firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .set(user)
                .addOnCompleteListener(task -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.registerButton.setEnabled(true);
                    
                    if (task.isSuccessful()) {
                        Toast.makeText(RegisterActivity.this, 
                                "Registration successful!", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    } else {
                        String errorMessage = task.getException() != null ? 
                                task.getException().getMessage() : "Failed to save user data";
                        Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }
    
    private void navigateToMain() {
        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
