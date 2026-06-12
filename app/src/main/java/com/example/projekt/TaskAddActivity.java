package com.example.projekt;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.URLUtil;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.UUID;

public class TaskAddActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etImageUrl;
    private Button btnDateTimePicker, btnDone, btnPreview; // btnPreview ćemo povezati na R.id.btnPick
    private Spinner spinner;
    private String selectedPriority, dateTimeString;
    private TextView tvDateTime;
    private ImageView ivImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_add);

        initViews();
        setupSpinner();

        btnPreview.setOnClickListener(v -> {
            String url = etImageUrl.getText().toString().trim();

            if (!url.isEmpty() && URLUtil.isValidUrl(url)) {
                Glide.with(this)
                        .load(url)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.stat_notify_error)
                        .into(ivImage);
            } else {
                Toast.makeText(this, "Please enter a valid Image URL!", Toast.LENGTH_SHORT).show();
            }
        });

        btnDateTimePicker.setOnClickListener(v -> showDateTimePicker());

        btnDone.setOnClickListener(v -> saveTaskInDB());
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etImageUrl = findViewById(R.id.etImageUrl);
        btnPreview = findViewById(R.id.btnPick); // Povezujemo na tvoj ID iz XML-a
        btnDateTimePicker = findViewById(R.id.dateTimePicker);
        spinner = findViewById(R.id.spinner);
        tvDateTime = findViewById(R.id.tvDateTime);
        ivImage = findViewById(R.id.ivImage);
        btnDone = findViewById(R.id.btnDone);
    }

    private void setupSpinner() {
        String[] options = {"High priority", "Medium priority", "Low priority"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        selectedPriority = options[0];
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedPriority = options[position];
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void showDateTimePicker() {
        final Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            new TimePickerDialog(this, (view1, hh, mm) -> {
                dateTimeString = String.format("%02d.%02d.%d. %02d:%02d", d, (m + 1), y, hh, mm);
                tvDateTime.setText("Selected: " + dateTimeString);
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTaskInDB() {
        String title = etTitle.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Title is required!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUrl.isEmpty()) {
            Toast.makeText(this, "Please provide an image URL!", Toast.LENGTH_SHORT).show();
            return;
        }

        TaskData task = new TaskData();
        task.id = UUID.randomUUID().toString();
        task.title = title;
        task.description = etDescription.getText().toString().trim();
        task.deadline = (dateTimeString != null) ? dateTimeString : "No deadline";
        task.priority = selectedPriority;
        task.image = imageUrl; // Spremaš URL direktno u Firestore
        task.done = "";

        saveToFirestore(task);
    }

    private void saveToFirestore(TaskData task) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance().collection(user.getEmail())
                .add(task)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Task saved successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(TaskAddActivity.this, ListActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}