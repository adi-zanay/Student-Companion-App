
package com.example.student_companion;

import android.os.Bundle;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashMap;
import java.util.Map;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AssignmentsActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignments);

        WindowCompat.enableEdgeToEdge(getWindow());

        View rootLayout = findViewById(R.id.rootLayout);

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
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

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        TextView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        loadAssignments();
    }


    private void loadAssignments() {

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        LinearLayout llAssignmentsList =
                findViewById(R.id.llAssignmentsList);

        // First, load this student's individual submission statuses
        db.collection("users")
                .document(userId)
                .collection("assignments")
                .get()
                .addOnSuccessListener(personalSnapshot -> {

                    Map<String, String> statusMap = new HashMap<>();

                    for (com.google.firebase.firestore.DocumentSnapshot personalDocument
                            : personalSnapshot.getDocuments()) {

                        String status = personalDocument.getString("status");

                        if (status != null) {
                            statusMap.put(personalDocument.getId(), status);
                        }
                    }

                    // Now load the common assignments
                    db.collection("assignments")
                            .get()
                            .addOnSuccessListener(querySnapshot -> {

                                llAssignmentsList.removeAllViews();

                                if (querySnapshot.isEmpty()) {
                                    TextView emptyMessage = new TextView(this);
                                    emptyMessage.setText("No assignments available yet.");
                                    emptyMessage.setTextSize(15);
                                    emptyMessage.setTextColor(Color.GRAY);
                                    emptyMessage.setPadding(0, 30, 0, 30);

                                    llAssignmentsList.addView(emptyMessage);
                                    return;
                                }

                                for (com.google.firebase.firestore.DocumentSnapshot document
                                        : querySnapshot.getDocuments()) {

                                    View assignmentView = getLayoutInflater().inflate(
                                            R.layout.item_assignment,
                                            llAssignmentsList,
                                            false
                                    );

                                    TextView tvTitle =
                                            assignmentView.findViewById(R.id.tvAssignmentTitle);

                                    TextView tvSubject =
                                            assignmentView.findViewById(R.id.tvAssignmentSubject);

                                    TextView tvDueDate =
                                            assignmentView.findViewById(R.id.tvDueDate);

                                    TextView tvStatus =
                                            assignmentView.findViewById(R.id.tvSubmissionStatus);

                                    String title = document.getString("title");
                                    String subject = document.getString("subject");
                                    String dueDate = document.getString("dueDate");

                                    tvTitle.setText(title != null ? title : "Untitled Assignment");
                                    tvSubject.setText(subject != null ? subject : "Subject not specified");
                                    tvDueDate.setText("Due: " +
                                            (dueDate != null ? dueDate : "Date not specified"));

                                    // Get this student's status for this assignment
                                    String assignmentStatus =
                                            statusMap.getOrDefault(document.getId(), "Pending");

                                    tvStatus.setText(assignmentStatus);

                                    if (assignmentStatus.equalsIgnoreCase("Submitted")) {
                                        tvStatus.setBackgroundTintList(
                                                ColorStateList.valueOf(Color.parseColor("#16A34A"))
                                        );
                                    } else {
                                        tvStatus.setBackgroundTintList(
                                                ColorStateList.valueOf(Color.parseColor("#DC2626"))
                                        );
                                    }

                                    llAssignmentsList.addView(assignmentView);
                                }

                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            AssignmentsActivity.this,
                                            "Failed to load shared assignments.",
                                            Toast.LENGTH_SHORT
                                    ).show()
                            );

                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                AssignmentsActivity.this,
                                "Failed to load your submission status.",
                                Toast.LENGTH_SHORT
                        ).show()
                );
    }


}
