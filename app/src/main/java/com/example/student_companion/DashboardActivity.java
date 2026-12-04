
package com.example.student_companion;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.TextView;
import com.google.firebase.firestore.FirebaseFirestore;

import com.google.firebase.auth.FirebaseAuth;

public class DashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_dashboard);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();

        loadStudentName();

        // Connect Logout button
        btnLogout = findViewById(R.id.btnLogout);

        //Attendance click Listener
        TextView tvAttendance = findViewById(R.id.tvAttendance);

        tvAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AttendanceActivity.class);
            startActivity(intent);
        });

        //Timetable click Listener
        TextView tvTimetable = findViewById(R.id.tvTimetable);

        tvTimetable.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    TimetableActivity.class
            );

            startActivity(intent);
        });

        //Assignment click Listener
        TextView tvAssignments = findViewById(R.id.tvAssignments);

        tvAssignments.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    AssignmentsActivity.class
            );
            startActivity(intent);
        });

        //Notification click Listener
        TextView tvNotifications = findViewById(R.id.tvNotifications);

        tvNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    NotificationsActivity.class
            );
            startActivity(intent);
        });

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

        // Logout functionality
        btnLogout.setOnClickListener(v -> logoutUser());
    }

    private void logoutUser() {

        mAuth.signOut();

        Toast.makeText(this,
                "Logged out successfully!",
                Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(
                DashboardActivity.this,
                MainActivity.class
        );

        // Prevent returning to Dashboard using Back button
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void loadStudentName() {

        String userId = mAuth.getCurrentUser().getUid();

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {

                        String name = documentSnapshot.getString("name");

                        if (name != null && !name.isEmpty()) {

                            TextView tvWelcome = findViewById(R.id.tvWelcome);

                            tvWelcome.setText("Hello, " + name + "! 👋");
                        }
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Unable to load profile",
                            Toast.LENGTH_SHORT).show();

                });
    }

}
