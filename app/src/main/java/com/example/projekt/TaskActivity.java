package com.example.projekt;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;

public class TaskActivity extends AppCompatActivity {
    private String taskId, taskImage, dateTime;
    private TextView tvTitle, tvDescription, tvDateTime, tvPriority;
    private Button btnBack, btnTaskDone, btnDateTime;
    private ImageView ivImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task);

        initViews();
        setupTaskData();

        btnBack.setOnClickListener(v -> goToListActivity(""));

        btnDateTime.setOnClickListener(v -> showDateTimePicker());

        btnTaskDone.setOnClickListener(v -> {
            TaskData task = getTaskFromUI();
            String doneDate = Calendar.getInstance(TimeZone.getDefault()).getTime().toString().substring(4, 16);
            task.done = doneDate;
            updateUserInFirebase(task, "done");
        });
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvPriority = findViewById(R.id.tvPriority);
        btnBack = findViewById(R.id.btnBack);
        btnTaskDone = findViewById(R.id.btnTaskDone);
        btnDateTime = findViewById(R.id.btnDateTime);
        ivImage = findViewById(R.id.ivImage);
    }

    private void setupTaskData() {
        taskId = getIntent().getStringExtra("id");
        taskImage = getIntent().getStringExtra("image");

        tvTitle.setText(getIntent().getStringExtra("title"));
        tvDescription.setText(getIntent().getStringExtra("description"));

        String priority = getIntent().getStringExtra("priority");
        tvPriority.setText(priority);
        applyPriorityColor(priority);

        String doneStatus = getIntent().getStringExtra("done");
        if (doneStatus == null || doneStatus.isEmpty()) {
            btnDateTime.setVisibility(View.VISIBLE);
            btnTaskDone.setVisibility(View.VISIBLE);
            tvDateTime.setText(getIntent().getStringExtra("deadline"));
        } else {
            btnDateTime.setVisibility(View.GONE);
            btnTaskDone.setVisibility(View.GONE);
            tvDateTime.setText("ZAVRŠENO: " + doneStatus);
            tvDateTime.setTextColor(Color.GRAY);
        }

        Glide.with(this).load(taskImage).placeholder(R.drawable.rounded_corners).into(ivImage);
    }

    private void applyPriorityColor(String priority) {
        if (priority == null) return;
        String p = priority.toLowerCase();
        if (p.contains("visok") || p.contains("high")) tvPriority.setTextColor(Color.RED);
        else if (p.contains("srednji") || p.contains("medium")) tvPriority.setTextColor(Color.parseColor("#FFA500"));
        else if (p.contains("nizak") || p.contains("low")) tvPriority.setTextColor(Color.GREEN);
    }

    private TaskData getTaskFromUI() {
        TaskData task = new TaskData();
        task.id = taskId;
        task.title = tvTitle.getText().toString();
        task.description = tvDescription.getText().toString();
        task.deadline = tvDateTime.getText().toString();
        task.priority = tvPriority.getText().toString();
        task.image = taskImage;
        task.done = "";
        return task;
    }

    private void updateUserInFirebase(TaskData task, String updateType) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        CollectionReference ref = FirebaseFirestore.getInstance().collection(user.getEmail());
        ref.whereEqualTo("id", task.id).get().addOnCompleteListener(this, t -> {
            if (t.isSuccessful() && !t.getResult().isEmpty()) {
                String docId = t.getResult().getDocuments().get(0).getId();
                ref.document(docId).set(task).addOnCompleteListener(this, t2 -> {
                    if (t2.isSuccessful()) {
                        if (updateType.equals("done")) {
                            goToListActivity("done");
                        } else {
                            Toast.makeText(this, "Datum ažuriran!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Ažuriranje neuspješno!", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void showDateTimePicker() {
        final Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            new TimePickerDialog(this, (view1, hh, mm) -> {
                dateTime = String.format("%d-%02d-%02d %02d:%02d", y, (m + 1), d, hh, mm);
                tvDateTime.setText(dateTime);
                updateUserInFirebase(getTaskFromUI(), "deadline");
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void goToListActivity(String updated) {
        Intent intent = new Intent(this, ListActivity.class);
        if (!updated.isEmpty()) {
            intent.putExtra("updated", updated);
        }
        startActivity(intent);
        finish();
    }
}