
package com.example.student_companion;

import android.os.Bundle;
import android.view.View;
import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class NotificationsActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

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

        loadNotifications();
    }

    private void loadNotifications() {

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        //String userId = mAuth.getCurrentUser().getUid();

        LinearLayout llNotificationsList =
                findViewById(R.id.llNotificationsList);

        db.collection("notifications")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    llNotificationsList.removeAllViews();

                    if (querySnapshot.isEmpty()) {
                        TextView emptyMessage = new TextView(this);
                        emptyMessage.setText("No notifications available yet.");
                        emptyMessage.setTextSize(15);
                        emptyMessage.setTextColor(Color.GRAY);
                        emptyMessage.setPadding(0, 30, 0, 30);

                        llNotificationsList.addView(emptyMessage);
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentSnapshot document
                            : querySnapshot.getDocuments()) {

                        View notificationView = getLayoutInflater().inflate(
                                R.layout.item_notification,
                                llNotificationsList,
                                false
                        );

                        TextView tvTitle =
                                notificationView.findViewById(R.id.tvNotificationTitle);

                        TextView tvMessage =
                                notificationView.findViewById(R.id.tvNotificationMessage);

                        TextView tvDate =
                                notificationView.findViewById(R.id.tvNotificationDate);

                        String title = document.getString("title");
                        String message = document.getString("message");
                        String date = document.getString("date");

                        tvTitle.setText(title != null ? title : "Notification");
                        tvMessage.setText(message != null ? message : "");
                        tvDate.setText(date != null ? date : "");

                        llNotificationsList.addView(notificationView);
                    }

                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                NotificationsActivity.this,
                                "Failed to load notifications.",
                                Toast.LENGTH_SHORT
                        ).show()
                );
    }
}
