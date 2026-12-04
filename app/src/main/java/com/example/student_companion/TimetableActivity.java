package com.example.student_companion;

import android.os.Bundle;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class TimetableActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_timetable);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        TextView btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

// Find all day buttons
        TextView[] dayButtons = {
                findViewById(R.id.tvMonday),
                findViewById(R.id.tvTuesday),
                findViewById(R.id.tvWednesday),
                findViewById(R.id.tvThursday),
                findViewById(R.id.tvFriday),
                findViewById(R.id.tvSaturday)
        };

        String[] days = {
                "Monday", "Tuesday", "Wednesday",
                "Thursday", "Friday", "Saturday"
        };

        TextView tvSelectedDay = findViewById(R.id.tvSelectedDay);

// Make each day clickable
        for (int i = 0; i < dayButtons.length; i++) {

            final int position = i;

            dayButtons[i].setOnClickListener(v -> {

                // Reset all buttons in circular white background
                for (TextView button : dayButtons) {
                    button.setBackgroundResource(
                            R.drawable.circle_day_background
                    );

                    button.setTextColor(
                            android.graphics.Color.parseColor("#183B70")
                    );
                }

                // Highlight selected day
                dayButtons[position].setBackgroundResource(
                        R.drawable.button_background
                );

                dayButtons[position].setTextColor(
                        android.graphics.Color.WHITE
                );

                // Update heading
                tvSelectedDay.setText(
                        days[position] + "'s Classes"
                );
                loadTimetable(days[position]);
            });
        }

        // Load Monday's classes when the page opens
        loadTimetable("Monday");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }


    private void loadTimetable(String selectedDay) {

        //String userId = mAuth.getCurrentUser().getUid();

        LinearLayout timetableList = findViewById(R.id.llTimetableList);

        timetableList.removeAllViews();

        db.collection("timetable")
                .whereEqualTo("day", selectedDay)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    if (querySnapshot.isEmpty()) {

                        TextView emptyMessage = new TextView(this);
                        emptyMessage.setText(getString(R.string.no_classes_scheduled, selectedDay));
                        emptyMessage.setTextColor(
                                android.graphics.Color.parseColor("#64748B"));
                        emptyMessage.setTextSize(14);
                        emptyMessage.setGravity(android.view.Gravity.CENTER);
                        emptyMessage.setPadding(20, 40, 20, 40);

                        timetableList.addView(emptyMessage);

                        return;
                    }

                    for (DocumentSnapshot document : querySnapshot.getDocuments()) {

                        View card = getLayoutInflater().inflate(
                                R.layout.item_timetable,
                                timetableList,
                                false
                        );

                        TextView tvStartTime = card.findViewById(R.id.tvStartTime);
                        TextView tvEndTime = card.findViewById(R.id.tvEndTime);
                        TextView tvSubjectName = card.findViewById(R.id.tvSubjectName);
                        TextView tvClassDetails = card.findViewById(R.id.tvClassDetails);

                        String startTime = document.getString("startTime");
                        String endTime = document.getString("endTime");
                        String subject = document.getString("subject");
                        String room = document.getString("room");
                        String teacher = document.getString("teacher");

                        tvStartTime.setText(startTime != null ? startTime : "");
                        tvEndTime.setText(endTime != null ? endTime : "");
                        tvSubjectName.setText(subject != null ? subject : "");

                        tvClassDetails.setText((room != null ? room : "") + " · " + (teacher != null ? teacher : "")
                        );

                        timetableList.addView(card);
                    }

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Unable to load timetable: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }

}