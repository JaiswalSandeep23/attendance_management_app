package com.example.attendance_system;

import android.os.Bundle;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


public class Date_Details_Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_date_details);


        // Retrieve data passed from the previous activity
        String datesType = getIntent().getStringExtra("dates_type");
        String[] dates = getIntent().getStringArrayExtra("dates");

        // Set up the TextView or any other UI elements to display the dates
        TextView titleTextView = findViewById(R.id.titleTextView);

        TextView datesTextView = findViewById(R.id.datesTextView);


        if ("present".equalsIgnoreCase(datesType)) {
            titleTextView.setText("Present Dates");
//            titleTextView.setPadding(16,16,16,16);



        } else if ("absent".equalsIgnoreCase(datesType)) {
            titleTextView.setText("Absent Dates");

        }


        // Display the dates inside the CardView
        StringBuilder datesStringBuilder = new StringBuilder();
        for (String date : dates) {

//            date = new TableRow(this);
            if (date != null && !date.isEmpty()) {
                datesStringBuilder.append("\n");
                datesStringBuilder.append(date).append("\n");
            }

        }

        // Set the dates in the TextView inside the CardView
        datesTextView.setText(datesStringBuilder.toString());


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}