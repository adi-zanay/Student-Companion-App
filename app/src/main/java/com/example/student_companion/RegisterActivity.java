
package com.example.student_companion;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    private EditText etName, etRegEmail;
    private EditText etRegPassword, etConfirmPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_register);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();

        // Connect XML fields
        etName = findViewById(R.id.etName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);

        TextView tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Handle screen spacing
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.rootLayout), (v, insets) -> {

                    int top = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars() |
                                    WindowInsetsCompat.Type.displayCutout()
                    ).top;

                    v.setPadding(
                            v.getPaddingLeft(),
                            top,
                            v.getPaddingRight(),
                            v.getPaddingBottom()
                    );

                    return insets;
                });

        // Return to Login screen
        tvBackToLogin.setOnClickListener(v -> finish());

        // Register button
        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        String name = etName.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String password = etRegPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (name.isEmpty() || email.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty()) {

            Toast.makeText(this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etRegEmail.setError("Enter a valid email address");
            return;
        }

        if (password.length() < 6) {
            etRegPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        btnRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    btnRegister.setEnabled(true);


                    if (task.isSuccessful()) {

                        // Get the newly registered user's Firebase ID
                        String userId = mAuth.getCurrentUser().getUid();

                        // Create a student profile
                        java.util.HashMap<String, Object> student = new java.util.HashMap<>();

                        student.put("name", name);
                        student.put("email", email);
                        student.put("userId", userId);

                        // Save student profile to Firestore
                        com.google.firebase.firestore.FirebaseFirestore db =
                                com.google.firebase.firestore.FirebaseFirestore.getInstance();

                        db.collection("users")
                                .document(userId)
                                .set(student)
                                .addOnSuccessListener(aVoid -> {

                                    Toast.makeText(this,
                                            "Account created successfully!",
                                            Toast.LENGTH_LONG).show();

                                    finish();

                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(this,
                                            "Profile saving failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();

                                });

                    }
                    else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed";

                        Toast.makeText(this,
                                error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
