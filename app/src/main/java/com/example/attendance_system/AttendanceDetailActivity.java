package com.example.attendance_system;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AttendanceDetailActivity extends AppCompatActivity {
    private TextView studentNameTextView, rollNumberTextView, attendanceDetailsTextView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_attendance_detail);


        // Get student details from intent
        Intent intent = getIntent();
        int studentId = intent.getIntExtra("studentId", -1);
        String name = intent.getStringExtra("name");
        String month = intent.getStringExtra("month");



        Toolbar toolbar = findViewById(R.id.toolbar); // ✅ Use correct ID
//        setSupportActionBar(toolbar);
        TextView title = toolbar.findViewById(R.id.title_toolbar);
        TextView subtitle = toolbar.findViewById(R.id.subtitle_toolbar);
//        ImageButton back = toolbar.findViewById(R.id.back);
        ImageButton save = toolbar.findViewById(R.id.save);


        title.setText(name);
        subtitle.setText("Attendance");
        save.setVisibility(View.INVISIBLE);



        // Initialize the DBHelper
        DbHelper dbHelper = new DbHelper(this);

// Get the reference to the TableLayout where you want to display the data
        TableLayout attendanceTable = findViewById(R.id.attendanceTable);

// Create the header row (optional, for better readability)
        TableRow headerRow = new TableRow(this);
        TextView headerDate = new TextView(this);
        headerDate.setText("Date");
        headerDate.setTypeface(Typeface.DEFAULT_BOLD);
        headerDate.setPadding(19, 19, 19, 19); // Add padding for better spacing
//        headerRow.setTypeface(Typeface.DEFAULT_BOLD);
        headerRow.addView(headerDate);

        TextView headerStatus = new TextView(this);
        headerStatus.setText("Status");
        headerStatus.setTypeface(Typeface.DEFAULT_BOLD);
        headerStatus.setPadding(19, 19, 19, 19);
        headerRow.addView(headerStatus);

// Add the header row to the TableLayout
        attendanceTable.addView(headerRow);

// Loop through each day of the month
        for (int i = 1; i <= 31; i++) {
            String day = (i < 10 ? "0" : "") + i;
            String date = day + "-" + month;

            // Get the attendance status from the database
            String status = dbHelper.getStatus(studentId, date);

            if (status != null && !status.isEmpty()) {
                // Create a new row for each day's record
                TableRow row = new TableRow(this);

                // Create a TextView for the date
                TextView dateView = new TextView(this);
                dateView.setText(date);
                dateView.setPadding(16, 16, 16, 16);
                row.addView(dateView);

                // Create a TextView for the status
                TextView statusView = new TextView(this);
                statusView.setText(status);
                statusView.setPadding(16, 16, 16, 16);
                row.addView(statusView);

                // Add the row to the TableLayout
                attendanceTable.addView(row);
            }
        }




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}