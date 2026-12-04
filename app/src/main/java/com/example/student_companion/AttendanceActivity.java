package com.example.student_companion;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Map;

public class AttendanceActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_attendance);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadAttendance();

        TextView btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    private void loadAttendance() {

        TextView tvTotalClasses = findViewById(R.id.tvTotalClasses);
        TextView tvClassesAttended = findViewById(R.id.tvClassesAttended);
        TextView tvOverallPercentage = findViewById(R.id.tvOverallPercentage);
        ProgressBar pbOverallAttendance = findViewById(R.id.pbOverallAttendance);

        tvTotalClasses.setText("0");
        tvClassesAttended.setText("0");
        tvOverallPercentage.setText("0%");
        pbOverallAttendance.setProgress(0);

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {

                        // Subject-wise attendance
                        Map<String, Object> attendance =
                                (Map<String, Object>) documentSnapshot.get("attendance");

                        if (attendance != null) {

                            int totalClasses = 0;
                            int classesAttended = 0;

                            // Calculate totals from all subjects
                            for (Object subjectObject : attendance.values()) {

                                if (subjectObject instanceof Map) {

                                    Map<String, Object> subjectData =
                                            (Map<String, Object>) subjectObject;

                                    Number attended = (Number) subjectData.get("attended");
                                    Number total = (Number) subjectData.get("total");

                                    if (attended != null && total != null) {
                                        classesAttended += attended.intValue();
                                        totalClasses += total.intValue();
                                    }
                                }
                            }

                            // Update overall attendance
                            tvTotalClasses.setText(String.valueOf(totalClasses));
                            tvClassesAttended.setText(String.valueOf(classesAttended));

                            int percentage = totalClasses > 0
                                    ? (classesAttended * 100) / totalClasses
                                    : 0;

                            tvOverallPercentage.setText(percentage + "%");
                            pbOverallAttendance.setProgress(percentage);

                            updateSubject(attendance, "Java Programming",
                                    R.id.tvJavaCount, R.id.pbJavaAttendance);

                            updateSubject(attendance, "Database Management",
                                    R.id.tvDatabaseCount, R.id.pbDatabaseAttendance);

                            updateSubject(attendance, "Machine Learning",
                                    R.id.tvMLCount, R.id.pbMLAttendance);

                            updateSubject(attendance, "Python Programming",
                                    R.id.tvPythonCount, R.id.pbPythonAttendance);
                        }

                    } else {
                        Toast.makeText(this, "Attendance record not found",
                                Toast.LENGTH_SHORT).show();
                    }

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Unable to load attendance: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void updateSubject(
            Map<String, Object> attendance,
            String subjectName,
            int countId,
            int progressId) {

        Map<String, Object> subject =
                (Map<String, Object>) attendance.get(subjectName);

        if (subject == null) return;

        Number attended = (Number) subject.get("attended");
        Number total = (Number) subject.get("total");

        if (attended == null || total == null) return;

        int attendedClasses = attended.intValue();
        int totalClasses = total.intValue();

        int percentage = totalClasses > 0
                ? (attendedClasses * 100) / totalClasses
                : 0;

        TextView countText = findViewById(countId);
        ProgressBar progressBar = findViewById(progressId);

        countText.setText(attendedClasses + "/" + totalClasses);

        progressBar.setMax(100);
        progressBar.setProgress(percentage);
    }
}