package com.example.attendance_system;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;

public class SheetActivity extends AppCompatActivity {
    private long[] full_id_Array;
    private int[] full_roll_Array;
    private String[] full_name_Array;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sheet);

        full_id_Array = getIntent().getLongArrayExtra("id_Array");
        full_roll_Array = getIntent().getIntArrayExtra("roll_Array");
        full_name_Array = getIntent().getStringArrayExtra("name_Array");


//        Holiday wala
//        final DbHelper dbHelper = new DbHelper(this);
//        Button btnHoliday = findViewById(R.id.btnHoliday);
//        btnHoliday.setOnClickListener(v -> {
//            long currentClassId = getIntent().getLongExtra("cid", -1); // or however you're storing class ID
//            new SheetTableRenderer(this).showHolidayDialog(currentClassId);
//
//        });



//        Button holidayButton = findViewById(R.id.btnMarkHoliday);
//        SheetTableRenderer renderer = new SheetTableRenderer(this);
//
//        holidayButton.setOnClickListener(v -> {
//            renderer.showHolidayDialog(full_id_Array);  // Pass all student IDs
//        });

// click button yahan tak


        EditText searchInput = findViewById(R.id.searchInput);
        ImageButton searchButton = findViewById(R.id.searchButton);

        searchButton.setOnClickListener(v -> {
            String query = searchInput.getText().toString().trim();
            showTable(query);
            searchInput.setText("");
        });

        ImageButton myImageButton = findViewById(R.id.print);
        if (myImageButton != null) {
            myImageButton.setVisibility(View.VISIBLE);
        }

        showTable();

        Toolbar toolbar = findViewById(R.id.toolbar);
        TextView title = toolbar.findViewById(R.id.title_toolbar);
        ImageButton save = toolbar.findViewById(R.id.save);
        title.setText("Attendance Sheet");
        save.setVisibility(View.INVISIBLE);

        myImageButton.setOnClickListener(v -> {
            generatePDF();
            File file = new File(getExternalFilesDir(null), "Attendance_Sheet.pdf");
            if (file.exists()) {
                openPDF(file);
            } else {
                Toast.makeText(SheetActivity.this, "PDF not found!", Toast.LENGTH_SHORT).show();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void openPDF(File file) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(androidx.core.content.FileProvider.getUriForFile(this, "com.example.attendance_system.fileprovider", file), "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NO_HISTORY);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer installed!", Toast.LENGTH_SHORT).show();
        }
    }

    private void generatePDF() {
        TableLayout tableLayout = findViewById(R.id.tableLayout);
        tableLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        tableLayout.layout(0, 0, tableLayout.getMeasuredWidth(), tableLayout.getMeasuredHeight());

        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        int pageNumber = 1;
        int width = tableLayout.getMeasuredWidth();
        int height = tableLayout.getMeasuredHeight();

        if (width == 0 || height == 0) {
            Toast.makeText(this, "Error: TableLayout size is 0", Toast.LENGTH_SHORT).show();
            return;
        }

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(width, height, pageNumber).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        tableLayout.draw(canvas);
        pdfDocument.finishPage(page);

        File file = new File(getExternalFilesDir(null), "Attendance_Sheet.pdf");

        try {
            FileOutputStream fos = new FileOutputStream(file);
            pdfDocument.writeTo(fos);
            fos.close();
            pdfDocument.close();
            Toast.makeText(this, "PDF saved to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error generating PDF", Toast.LENGTH_SHORT).show();
        }
    }

//    private boolean isPastSunday(String dateStr) {
//        try {
//            String[] parts = dateStr.split("-");
//            int day = Integer.parseInt(parts[0]);
//            int month = Integer.parseInt(parts[1]) - 1;
//            int year = Integer.parseInt(parts[2]);
//
//            Calendar calendar = Calendar.getInstance();
//            calendar.set(year, month, day);
//            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
//            Calendar today = Calendar.getInstance();
//            today.set(Calendar.HOUR_OF_DAY, 0);
//            today.set(Calendar.MINUTE, 0);
//            today.set(Calendar.SECOND, 0);
//            today.set(Calendar.MILLISECOND, 0);
//            return dayOfWeek == Calendar.SUNDAY && calendar.before(today);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return false;
//        }
//    }

//    private int getDayInMonth(String month) {
//        String[] parts = month.split("-");
//        int monthIndex = Integer.parseInt(parts[0]) - 1;
//        int year = Integer.parseInt(parts[1]);
//
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.YEAR, year);
//        calendar.set(Calendar.MONTH, monthIndex);
//
//        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
//    }

    void showTable() {
        showTable("");
    }

    private void showTable(String searchQuery) {
        SheetTableRenderer renderer = new SheetTableRenderer(this);
        renderer.renderTable(full_id_Array, full_roll_Array, full_name_Array,searchQuery,true);
    }
}


//SheetTableRenderer
//package com.example.attendance_system;
//
//import android.content.Context;
//import android.content.Intent;
//import android.graphics.Color;
//import android.graphics.Typeface;
//import android.widget.TableLayout;
//import android.widget.TableRow;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import java.util.Calendar;
//
//public class SheetTableRenderer {
//    private final Context context;
//    private final DbHelper dbHelper;
//    private final TableLayout tableLayout;
//
//    public SheetTableRenderer(Context context) {
//        this.context = context;
//        this.dbHelper = new DbHelper(context);
//        this.tableLayout = ((SheetActivity) context).findViewById(R.id.tableLayout);
//    }
//
//    private boolean isPastSunday(String dateStr) {
//        try {
//            String[] parts = dateStr.split("-");
//            int day = Integer.parseInt(parts[0]);
//            int month = Integer.parseInt(parts[1]) - 1;
//            int year = Integer.parseInt(parts[2]);
//
//            Calendar calendar = Calendar.getInstance();
//            calendar.set(year, month, day);
//            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
//            Calendar today = Calendar.getInstance();
//            today.set(Calendar.HOUR_OF_DAY, 0);
//            today.set(Calendar.MINUTE, 0);
//            today.set(Calendar.SECOND, 0);
//            today.set(Calendar.MILLISECOND, 0);
//            return dayOfWeek == Calendar.SUNDAY && calendar.before(today);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//
//    private int getDayInMonth(String month) {
//        String[] parts = month.split("-");
//        int monthIndex = Integer.parseInt(parts[0]) - 1;
//        int year = Integer.parseInt(parts[1]);
//
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.YEAR, year);
//        calendar.set(Calendar.MONTH, monthIndex);
//
//        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
//    }
//
//    public void renderTable(long[] id_Array, int[] roll_Array, String[] name_Array, String searchQuery, boolean includeTotals) {
//        tableLayout.removeAllViews();
//
//        String month = ((SheetActivity) context).getIntent().getStringExtra("month");
//        if (id_Array == null || roll_Array == null || name_Array == null || month == null) {
//            Toast.makeText(context, "No student data available", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
//            searchQuery = searchQuery.trim().toLowerCase();
//            boolean matchFound = false;
//            for (int i = 0; i < name_Array.length; i++) {
//                String name = name_Array[i].toLowerCase();
//                String roll = String.valueOf(roll_Array[i]);
//                if (name.contains(searchQuery) || roll.equals(searchQuery)) {
//                    id_Array = new long[]{id_Array[i]};
//                    roll_Array = new int[]{roll_Array[i]};
//                    name_Array = new String[]{name_Array[i]};
//                    matchFound = true;
//                    break;
//                }
//            }
//            if (!matchFound) {
//                Toast.makeText(context, "No student found", Toast.LENGTH_SHORT).show();
//                return;
//            }
//        }
//
//        int DAY_IN_MONTH = getDayInMonth(month);
//        TableRow[] rows = new TableRow[id_Array.length + 1];
//        TextView[][] cells = new TextView[rows.length][DAY_IN_MONTH + 4];
//
//        int[] totalPresent = new int[DAY_IN_MONTH + 1];
//        int[] totalAbsent = new int[DAY_IN_MONTH + 1];
//
//        for (int i = 0; i < rows.length; i++) {
//            rows[i] = new TableRow(context);
//            for (int j = 0; j < DAY_IN_MONTH + 4; j++) {
//                cells[i][j] = new TextView(context);
//                cells[i][j].setPadding(8, 8, 8, 8);
//                rows[i].addView(cells[i][j]);
//            }
//            tableLayout.addView(rows[i]);
//        }
//
//        cells[0][0].setText("Roll");
//        cells[0][1].setText("Name");
//        for (int j = 1; j <= DAY_IN_MONTH; j++) {
//            String dayStr = (j < 10 ? "0" : "") + j + "-" + month;
//            String label = String.valueOf(j);
//            if (isPastSunday(dayStr)) {
//                label += "\nSun";
//            }
//            cells[0][j + 1].setText(label);
//            if (label.contains("Sun")) {
//                cells[0][j + 1].setTextColor(Color.RED);
//            }
//        }
//        cells[0][DAY_IN_MONTH + 2].setText("P");
//        cells[0][DAY_IN_MONTH + 3].setText("A");
//
//        for (int i = 0; i < id_Array.length; i++) {
//            int present = 0, absent = 0;
//            cells[i + 1][0].setText(String.valueOf(roll_Array[i]));
//            cells[i + 1][1].setText(name_Array[i]);
//
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                String day = (j < 10 ? "0" : "") + j + "-" + month;
//                if (isPastSunday(day)) {
//                    cells[i + 1][j + 1].setText("S");
//                    cells[i + 1][j + 1].setTextColor(Color.RED);
//                    continue;
//                }
//                String status = dbHelper.getStatus(id_Array[i], day);
//                cells[i + 1][j + 1].setText(status);
//                if ("P".equalsIgnoreCase(status)) {
//                    present++;
//                    totalPresent[j]++;
//                } else if ("A".equalsIgnoreCase(status)) {
//                    absent++;
//                    totalAbsent[j]++;
//                }
//            }
//            cells[i + 1][DAY_IN_MONTH + 2].setText(String.valueOf(present));
//            cells[i + 1][DAY_IN_MONTH + 3].setText(String.valueOf(absent));
//        }
//
//        if (includeTotals) {
//            TableRow totalRowP = new TableRow(context);
//            TextView totalLabelP = new TextView(context);
//            totalLabelP.setText("Total P");
//            totalLabelP.setTypeface(null, Typeface.BOLD);
//            totalLabelP.setPadding(8, 8, 8, 8);
//            totalRowP.addView(totalLabelP);
//            totalRowP.addView(new TextView(context));
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                TextView tv = new TextView(context);
//                tv.setText(String.valueOf(totalPresent[j]));
//                tv.setPadding(8, 8, 8, 8);
//                totalRowP.addView(tv);
//            }
//            totalRowP.addView(new TextView(context));
//            totalRowP.addView(new TextView(context));
//            tableLayout.addView(totalRowP);
//
//            TableRow totalRowA = new TableRow(context);
//            TextView totalLabelA = new TextView(context);
//            totalLabelA.setText("Total A");
//            totalLabelA.setTypeface(null, Typeface.BOLD);
//            totalLabelA.setPadding(8, 8, 8, 8);
//            totalRowA.addView(totalLabelA);
//            totalRowA.addView(new TextView(context));
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                TextView tv = new TextView(context);
//                tv.setText(String.valueOf(totalAbsent[j]));
//                tv.setPadding(8, 8, 8, 8);
//                totalRowA.addView(tv);
//            }
//            totalRowA.addView(new TextView(context));
//            totalRowA.addView(new TextView(context));
//            tableLayout.addView(totalRowA);
//        }
//
//        tableLayout.setShowDividers(TableLayout.SHOW_DIVIDER_MIDDLE);
//    }
//}


//main code

//package com.example.attendance_system;
//
//import android.annotation.SuppressLint;
//import android.content.Intent;
//import android.graphics.Canvas;
//import android.graphics.Color;
//import android.graphics.Paint;
//import android.graphics.Typeface;
//import android.graphics.pdf.PdfDocument;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.EditText;
//import android.widget.ImageButton;
//import android.widget.TableLayout;
//import android.widget.TableRow;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.activity.EdgeToEdge;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.appcompat.widget.Toolbar;
//import androidx.core.graphics.Insets;
//import androidx.core.view.ViewCompat;
//import androidx.core.view.WindowInsetsCompat;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.util.Calendar;
//
//public class SheetActivity extends AppCompatActivity {
//    File file;
//    private long[] full_id_Array;
//    private int[] full_roll_Array;
//    private String[] full_name_Array;
//
//    @SuppressLint("SetTextI18n")
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_sheet);
//
//        full_id_Array = getIntent().getLongArrayExtra("id_Array");
//        full_roll_Array = getIntent().getIntArrayExtra("roll_Array");
//        full_name_Array = getIntent().getStringArrayExtra("name_Array");
//
//        EditText searchInput = findViewById(R.id.searchInput);
//        ImageButton searchButton = findViewById(R.id.searchButton);
//
//        searchButton.setOnClickListener(v -> {
//            String query = searchInput.getText().toString().trim();
//            if (!query.isEmpty()) {
//                showTable(query);
//                searchInput.setText("");
//            } else {
//                showTable();
//            }
//        });
//
//        ImageButton myImageButton = findViewById(R.id.print);
//        if (myImageButton != null) {
//            myImageButton.setVisibility(View.VISIBLE);
//        }
//
//        showTable();
//
//        Toolbar toolbar = findViewById(R.id.toolbar);
//        TextView title = toolbar.findViewById(R.id.title_toolbar);
//        ImageButton save = toolbar.findViewById(R.id.save);
//        title.setText("Attendance Sheet");
//        save.setVisibility(View.INVISIBLE);
//
//        myImageButton.setOnClickListener(v -> {
//            generatePDF();
//            File file = new File(getExternalFilesDir(null), "Attendance_Sheet.pdf");
//            if (file.exists()) {
//                openPDF(file);
//            } else {
//                Toast.makeText(SheetActivity.this, "PDF not found!", Toast.LENGTH_SHORT).show();
//            }
//        });
//
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//    }
//
//    private void openPDF(File file) {
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setDataAndType(androidx.core.content.FileProvider.getUriForFile(this, "com.example.attendance_system.fileprovider", file), "application/pdf");
//        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NO_HISTORY);
//        try {
//            startActivity(intent);
//        } catch (Exception e) {
//            Toast.makeText(this, "No PDF viewer installed!", Toast.LENGTH_SHORT).show();
//        }
//    }
//
//    private void generatePDF() {
//        TableLayout tableLayout = findViewById(R.id.tableLayout);
//        tableLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
//                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
//        tableLayout.layout(0, 0, tableLayout.getMeasuredWidth(), tableLayout.getMeasuredHeight());
//
//        PdfDocument pdfDocument = new PdfDocument();
//        Paint paint = new Paint();
//        int pageNumber = 1;
//        int width = tableLayout.getMeasuredWidth();
//        int height = tableLayout.getMeasuredHeight();
//
//        if (width == 0 || height == 0) {
//            Toast.makeText(this, "Error: TableLayout size is 0", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(width, height, pageNumber).create();
//        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
//        Canvas canvas = page.getCanvas();
//        tableLayout.draw(canvas);
//        pdfDocument.finishPage(page);
//
//        File file = new File(getExternalFilesDir(null), "Attendance_Sheet.pdf");
//
//        try {
//            FileOutputStream fos = new FileOutputStream(file);
//            pdfDocument.writeTo(fos);
//            fos.close();
//            pdfDocument.close();
//            Toast.makeText(this, "PDF saved to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
//        } catch (IOException e) {
//            e.printStackTrace();
//            Toast.makeText(this, "Error generating PDF", Toast.LENGTH_SHORT).show();
//        }
//    }
//
//    private boolean isPastSunday(String dateStr) {
//        try {
//            String[] parts = dateStr.split("-");
//            int day = Integer.parseInt(parts[0]);
//            int month = Integer.parseInt(parts[1]) - 1;
//            int year = Integer.parseInt(parts[2]);
//
//            Calendar calendar = Calendar.getInstance();
//            calendar.set(year, month, day);
//            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
//            Calendar today = Calendar.getInstance();
//            return dayOfWeek == Calendar.SUNDAY && calendar.before(today);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//
//    private int getDayInMonth(String month) {
//        String[] parts = month.split("-");
//        int monthIndex = Integer.parseInt(parts[0]) - 1;
//        int year = Integer.parseInt(parts[1]);
//
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.YEAR, year);
//        calendar.set(Calendar.MONTH, monthIndex);
//
//        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
//    }
//
////    private void showTable() {
////        showTable("");
////    }
//
//    private void showTable() {
//        DbHelper dbHelper = new DbHelper(this);
//        TableLayout tableLayout = findViewById(R.id.tableLayout);
//
//        long[] id_Array = getIntent().getLongArrayExtra("id_Array");
//        int[] roll_Array = getIntent().getIntArrayExtra("roll_Array");
//        String[] name_Array = getIntent().getStringArrayExtra("name_Array");
//        String month = getIntent().getStringExtra("month");
//
//        Toolbar toolbar = findViewById(R.id.toolbar);
//        TextView subtitle = toolbar.findViewById(R.id.subtitle_toolbar);
//        subtitle.setText(month);
//        int DAY_IN_MONTH = getDayInMonth(month);
//
//        int rowSize = id_Array.length + 1; // Adding one row for the header
//        TableRow[] rows = new TableRow[rowSize];
//        TextView[] roll_tvs = new TextView[rowSize];
//        TextView[] name_tvs = new TextView[rowSize];
//        TextView[][] status_tvs = new TextView[rowSize][DAY_IN_MONTH + 1];
//        TextView[] present_tvs = new TextView[rowSize]; // To store Present count
//        TextView[] absent_tvs = new TextView[rowSize]; // To store Absent count
//
//        // Arrays to store present and absent counts for each day
//        int[] presentCounts = new int[DAY_IN_MONTH + 1]; // To store total presents for each day
//        int[] absentCounts = new int[DAY_IN_MONTH + 1]; // To store total absents for each day
//
//        // Initialize arrays
//        for (int i = 0; i < rowSize; i++) {
//            roll_tvs[i] = new TextView(this);
//            name_tvs[i] = new TextView(this);
//            present_tvs[i] = new TextView(this);
//            absent_tvs[i] = new TextView(this);
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                status_tvs[i][j] = new TextView(this);
//            }
//        }
//
//        // Header setup
//        roll_tvs[0].setText("Roll");
//        roll_tvs[0].setTypeface(roll_tvs[0].getTypeface(), Typeface.BOLD_ITALIC);
//        name_tvs[0].setText("Name");
//        name_tvs[0].setTypeface(name_tvs[0].getTypeface(), Typeface.BOLD);
//        for (int i = 1; i <= DAY_IN_MONTH; i++) {
//            status_tvs[0][i].setText(String.valueOf(i));
//            status_tvs[0][i].setTypeface(status_tvs[0][i].getTypeface(), Typeface.BOLD_ITALIC);
//        }
//
//        present_tvs[0].setText("Present");
//        present_tvs[0].setTypeface(present_tvs[0].getTypeface(), Typeface.BOLD);
//        absent_tvs[0].setText("Absent");
//        absent_tvs[0].setTypeface(absent_tvs[0].getTypeface(), Typeface.BOLD);
//
//        // Data rows setup
//        for (int i = 1; i < rowSize; i++) {
//            roll_tvs[i].setText(String.valueOf(roll_Array[i - 1]));
//            name_tvs[i].setText(name_Array[i - 1]);
//
//            int presentCount = 0;
//            int absentCount = 0;
//            String[] presentDates = new String[DAY_IN_MONTH];
//            String[] absentDates = new String[DAY_IN_MONTH];
//            int presentIndex = 0;
//            int absentIndex = 0;
//
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                String day = String.valueOf(j);
//                if (day.length() == 1) day = "0" + day;
//                String date = day + "-" + month;
//                String status = dbHelper.getStatus(id_Array[i - 1], date);
//                status_tvs[i][j].setText(status);
//
//                if ("P".equalsIgnoreCase(status)) {
//                    presentCount++;
//                    presentDates[presentIndex++] = date;  // Store present dates
//                    presentCounts[j]++;  // Increment the present count for the day
//                } else if ("A".equalsIgnoreCase(status)) {
//                    absentCount++;
//                    absentDates[absentIndex++] = date;  // Store absent dates
//                    absentCounts[j]++;  // Increment the absent count for the day
//                }
//            }
//
//            present_tvs[i].setText(String.valueOf(presentCount));
//            absent_tvs[i].setText(String.valueOf(absentCount));
//
//            final int studentId = (int) id_Array[i - 1];
//            final String[] finalPresentDates = presentDates;
//            final String[] finalAbsentDates = absentDates;
//
//            // Set the click listener to show present dates
//            present_tvs[i].setOnClickListener(v -> {
//                Intent intent = new Intent(SheetActivity.this, Date_Details_Activity.class);
//                intent.putExtra("dates_type", "present");
//                intent.putExtra("dates", finalPresentDates);
//                startActivity(intent);
//
//            });
//
//            // Set the click listener to show absent dates
//            absent_tvs[i].setOnClickListener(v -> {
//                Intent intent = new Intent(SheetActivity.this, Date_Details_Activity.class);
//                intent.putExtra("dates_type", "absent");
//                intent.putExtra("dates", finalAbsentDates);
//                startActivity(intent);
//
//            });
//
//            final int finalI = i;
//            name_tvs[i].setOnClickListener(v -> {
//                // Start the new activity to show attendance details for the selected student
//                Intent intent = new Intent(SheetActivity.this, AttendanceDetailActivity.class);
//                intent.putExtra("studentId", studentId);
//                intent.putExtra("name", name_Array[finalI - 1]);
//                intent.putExtra("month", month);
//                startActivity(intent);
//            });
//        }
//
//        // Add rows to the TableLayout (same as before)
//        for (int i = 0; i < rowSize; i++) {
//            rows[i] = new TableRow(this);
//
////            if (i % 2 == 0)
////                rows[i].setBackgroundColor(Color.parseColor("#FF000000"));
////            else
////                rows[i].setBackgroundColor(Color.parseColor("#FF000000"));
//
//            roll_tvs[i].setPadding(16, 16, 16, 16);
//            name_tvs[i].setPadding(16, 16, 16, 16);
//            present_tvs[i].setPadding(16, 16, 16, 16);
//
//            rows[i].addView(roll_tvs[i]);
//            rows[i].addView(name_tvs[i]);
//
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                status_tvs[i][j].setPadding(16, 16, 16, 16);
//                rows[i].addView(status_tvs[i][j]);
//            }
//
//            rows[i].addView(present_tvs[i]);
//            rows[i].addView(absent_tvs[i]);
//
//            tableLayout.addView(rows[i]);
//        }
//
//
//        // Adding a new row for totals (Present and Absent across all students)
//        TableRow totalRow = new TableRow(this);
//        TextView totalText = new TextView(this);
//        totalText.setText("Total Present");
//        totalText.setTypeface(totalText.getTypeface(), Typeface.BOLD);
//        totalText.setPadding(16, 16, 16, 16);
//        totalRow.addView(totalText);
//
//        // Add total present counts for each day
//        for (int i = 0; i <= DAY_IN_MONTH; i++) {
//            TextView dayTotalPresent = new TextView(this);
//            dayTotalPresent.setText(String.valueOf(presentCounts[i]));
//            dayTotalPresent.setPadding(16, 16, 16, 16);
//            totalRow.addView(dayTotalPresent);
//        }
//
//        // Add the total row to the TableLayout
//        tableLayout.addView(totalRow);
//
//        // Adding another row for total absent counts (across all students)
//        TableRow totalRowAbsent = new TableRow(this);
//        TextView totalTextAbsent = new TextView(this);
//        totalTextAbsent.setText("Total Absent");
//        totalTextAbsent.setTypeface(totalTextAbsent.getTypeface(), Typeface.BOLD);
//        totalTextAbsent.setPadding(16, 16, 16, 16);
//        totalRowAbsent.addView(totalTextAbsent);
//
//        // Add total absent counts for each day
//        for (int i = 0; i <= DAY_IN_MONTH; i++) {
//            TextView dayTotalAbsent = new TextView(this);
//            dayTotalAbsent.setText(String.valueOf(absentCounts[i]));
//            dayTotalAbsent.setPadding(16, 16, 16, 16);
//            totalRowAbsent.addView(dayTotalAbsent);
//        }
//
//        // Add the absent total row to the TableLayout
//        tableLayout.addView(totalRowAbsent);
//
//        tableLayout.setShowDividers(TableLayout.SHOW_DIVIDER_MIDDLE);
//    }
//
//    private void showTable(String searchQuery) {
//        DbHelper dbHelper = new DbHelper(this);
//        TableLayout tableLayout = findViewById(R.id.tableLayout);
//        tableLayout.removeAllViews();
//
//        long[] id_Array = full_id_Array;
//        int[] roll_Array = full_roll_Array;
//        String[] name_Array = full_name_Array;
//        String month = getIntent().getStringExtra("month");
//
//        if (id_Array == null || roll_Array == null || name_Array == null || month == null) {
//            Toast.makeText(this, "No student data available", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
//            searchQuery = searchQuery.trim().toLowerCase();
//            boolean matchFound = false;
//
//            for (int i = 0; i < name_Array.length; i++) {
//                String name = full_name_Array[i].toLowerCase();
//                String roll = String.valueOf(full_roll_Array[i]);
//
//                if (name.contains(searchQuery) || roll.equals(searchQuery)) {
//                    id_Array = new long[]{full_id_Array[i]};
//                    roll_Array = new int[]{full_roll_Array[i]};
//                    name_Array = new String[]{full_name_Array[i]};
//                    matchFound = true;
//                    break;
//                }
//            }
//
//            if (!matchFound) {
//                Toast.makeText(this, "No student found", Toast.LENGTH_SHORT).show();
//                return;
//            }
//        }
//
//        int DAY_IN_MONTH = getDayInMonth(month);
//
//        TableRow[] rows = new TableRow[id_Array.length + 1];
//        TextView[][] cells = new TextView[rows.length][DAY_IN_MONTH + 4];
//
//        for (int i = 0; i < rows.length; i++) {
//            rows[i] = new TableRow(this);
//            for (int j = 0; j < DAY_IN_MONTH + 4; j++) {
//                cells[i][j] = new TextView(this);
//                cells[i][j].setPadding(8, 8, 8, 8);
//                rows[i].addView(cells[i][j]);
//            }
//            tableLayout.addView(rows[i]);
//        }
//
//        cells[0][0].setText("Roll");
//        cells[0][1].setText("Name");
//        for (int j = 1; j <= DAY_IN_MONTH; j++) {
//            String dayStr = (j < 10 ? "0" : "") + j + "-" + month;
//            String label = String.valueOf(j);
//            if (isPastSunday(dayStr)) {
//                label += "";
//            }
//            cells[0][j + 1].setText(label);
//            if (label.contains("S")) {
//                cells[0][j + 1].setTextColor(Color.RED);
//            }
//        }
//        cells[0][DAY_IN_MONTH + 2].setText("P");
//        cells[0][DAY_IN_MONTH + 3].setText("A");
//
//        for (int i = 0; i < id_Array.length; i++) {
//            int present = 0, absent = 0;
//            cells[i + 1][0].setText(String.valueOf(roll_Array[i]));
//            cells[i + 1][1].setText(name_Array[i]);
//
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                String day = (j < 10 ? "0" : "") + j + "-" + month;
//                if (isPastSunday(day)) {
//                    cells[i + 1][j + 1].setText("S");
//                    cells[i + 1][j + 1].setTextColor(Color.RED);
//                    continue;
//                }
//                String status = dbHelper.getStatus(id_Array[i], day);
//                cells[i + 1][j + 1].setText(status);
//                if ("P".equalsIgnoreCase(status)) present++;
//                else if ("A".equalsIgnoreCase(status)) absent++;
//            }
//
//            cells[i + 1][DAY_IN_MONTH + 2].setText(String.valueOf(present));
//            cells[i + 1][DAY_IN_MONTH + 3].setText(String.valueOf(absent));
//        }
//    }
//}








/*

package com.example.attendance_system;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.EditText;


import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Objects;

public class SheetActivity extends AppCompatActivity {
    File file;

    private long[] full_id_Array;
    private int[] full_roll_Array;
    private String[] full_name_Array;



    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sheet);

//        Search query


        full_id_Array = getIntent().getLongArrayExtra("id_Array");
        full_roll_Array = getIntent().getIntArrayExtra("roll_Array");
        full_name_Array = getIntent().getStringArrayExtra("name_Array");


        EditText searchInput = findViewById(R.id.searchInput);
        ImageButton searchButton = findViewById(R.id.searchButton);

        searchButton.setOnClickListener(v -> {
            String query = searchInput.getText().toString().trim();
            if (!query.isEmpty()) {
                showTable(query); // ✅ Filtered call
                searchInput.setText("");
            } else {
                showTable(); // ✅ Show all students
            }
        });

//        search query end

        ImageButton myImageButton = findViewById(R.id.print);

        if (myImageButton != null) {
            myImageButton.setVisibility(View.VISIBLE);
        } else {
            Log.e("SheetActivity", "ImageButton is null! Check XML ID.");
        }

        showTable();
        Toolbar toolbar = findViewById(R.id.toolbar); // ✅ Use correct ID
//        setSupportActionBar(toolbar);
        TextView title = toolbar.findViewById(R.id.title_toolbar);
//        TextView subtitle = toolbar.findViewById(R.id.subtitle_toolbar);
//        ImageButton back = toolbar.findViewById(R.id.back);
        ImageButton save = toolbar.findViewById(R.id.save);
        title.setText("Attendance Sheet");
//        back.setVisibility(View.INVISIBLE);


        myImageButton.setOnClickListener(v -> {
            generatePDF();
            File file = new File(getExternalFilesDir(null), "Attendance_Sheet.pdf");
            if (file.exists()) {
                openPDF(file);
            } else {
                Toast.makeText(SheetActivity.this, "PDF not found!", Toast.LENGTH_SHORT).show();
            }
        });


        save.setVisibility(View.INVISIBLE);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void openPDF(File file) {

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(androidx.core.content.FileProvider.getUriForFile(this, "com.example.attendance_system.fileprovider", file), "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NO_HISTORY);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer installed!", Toast.LENGTH_SHORT).show();
        }

    }


    //    for print pdf format
    private void generatePDF() {
        TableLayout tableLayout = findViewById(R.id.tableLayout);

        // Ensure tableLayout is measured correctly
        tableLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        tableLayout.layout(0, 0, tableLayout.getMeasuredWidth(), tableLayout.getMeasuredHeight());

        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        int pageNumber = 1;

        // Use actual width & height of TableLayout
        int width = tableLayout.getMeasuredWidth();
        int height = tableLayout.getMeasuredHeight();

        if (width == 0 || height == 0) {
            Toast.makeText(this, "Error: TableLayout size is 0", Toast.LENGTH_SHORT).show();
            return;
        }

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(width, height, pageNumber).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // Draw the table layout onto the PDF canvas
        tableLayout.draw(canvas);

        pdfDocument.finishPage(page);

        // Save PDF to storage
        File file = new File(getExternalFilesDir(null), "Attendance_Sheet.pdf");
//    File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Attendance_Sheet.pdf");

        try {
            FileOutputStream fos = new FileOutputStream(file);
            pdfDocument.writeTo(fos);
            fos.close();
            pdfDocument.close();

            Toast.makeText(this, "PDF saved to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error generating PDF", Toast.LENGTH_SHORT).show();
        }
    }


    private void showTable() {
        DbHelper dbHelper = new DbHelper(this);
        TableLayout tableLayout = findViewById(R.id.tableLayout);

        long[] id_Array = getIntent().getLongArrayExtra("id_Array");
        int[] roll_Array = getIntent().getIntArrayExtra("roll_Array");
        String[] name_Array = getIntent().getStringArrayExtra("name_Array");
        String month = getIntent().getStringExtra("month");

        Toolbar toolbar = findViewById(R.id.toolbar);
        TextView subtitle = toolbar.findViewById(R.id.subtitle_toolbar);
        subtitle.setText(month);
        int DAY_IN_MONTH = getDayInMonth(month);

        int rowSize = id_Array.length + 1; // Adding one row for the header
        TableRow[] rows = new TableRow[rowSize];
        TextView[] roll_tvs = new TextView[rowSize];
        TextView[] name_tvs = new TextView[rowSize];
        TextView[][] status_tvs = new TextView[rowSize][DAY_IN_MONTH + 1];
        TextView[] present_tvs = new TextView[rowSize]; // To store Present count
        TextView[] absent_tvs = new TextView[rowSize]; // To store Absent count

        // Arrays to store present and absent counts for each day
        int[] presentCounts = new int[DAY_IN_MONTH + 1]; // To store total presents for each day
        int[] absentCounts = new int[DAY_IN_MONTH + 1]; // To store total absents for each day

        // Initialize arrays
        for (int i = 0; i < rowSize; i++) {
            roll_tvs[i] = new TextView(this);
            name_tvs[i] = new TextView(this);
            present_tvs[i] = new TextView(this);
            absent_tvs[i] = new TextView(this);
            for (int j = 1; j <= DAY_IN_MONTH; j++) {
                status_tvs[i][j] = new TextView(this);
            }
        }

        // Header setup
        roll_tvs[0].setText("Roll");
        roll_tvs[0].setTypeface(roll_tvs[0].getTypeface(), Typeface.BOLD_ITALIC);
        name_tvs[0].setText("Name");
        name_tvs[0].setTypeface(name_tvs[0].getTypeface(), Typeface.BOLD);
        for (int i = 1; i <= DAY_IN_MONTH; i++) {
            status_tvs[0][i].setText(String.valueOf(i));
            status_tvs[0][i].setTypeface(status_tvs[0][i].getTypeface(), Typeface.BOLD_ITALIC);
        }

        present_tvs[0].setText("Present");
        present_tvs[0].setTypeface(present_tvs[0].getTypeface(), Typeface.BOLD);
        absent_tvs[0].setText("Absent");
        absent_tvs[0].setTypeface(absent_tvs[0].getTypeface(), Typeface.BOLD);

        // Data rows setup
        for (int i = 1; i < rowSize; i++) {
            roll_tvs[i].setText(String.valueOf(roll_Array[i - 1]));
            name_tvs[i].setText(name_Array[i - 1]);

            int presentCount = 0;
            int absentCount = 0;
            String[] presentDates = new String[DAY_IN_MONTH];
            String[] absentDates = new String[DAY_IN_MONTH];
            int presentIndex = 0;
            int absentIndex = 0;

            for (int j = 1; j <= DAY_IN_MONTH; j++) {
                String day = String.valueOf(j);
                if (day.length() == 1) day = "0" + day;
                String date = day + "-" + month;
                String status = dbHelper.getStatus(id_Array[i - 1], date);
                status_tvs[i][j].setText(status);

                if ("P".equalsIgnoreCase(status)) {
                    presentCount++;
                    presentDates[presentIndex++] = date;  // Store present dates
                    presentCounts[j]++;  // Increment the present count for the day
                } else if ("A".equalsIgnoreCase(status)) {
                    absentCount++;
                    absentDates[absentIndex++] = date;  // Store absent dates
                    absentCounts[j]++;  // Increment the absent count for the day
                }
            }

            present_tvs[i].setText(String.valueOf(presentCount));
            absent_tvs[i].setText(String.valueOf(absentCount));

            final int studentId = (int) id_Array[i - 1];
            final String[] finalPresentDates = presentDates;
            final String[] finalAbsentDates = absentDates;

            // Set the click listener to show present dates
            present_tvs[i].setOnClickListener(v -> {
                Intent intent = new Intent(SheetActivity.this, Date_Details_Activity.class);
                intent.putExtra("dates_type", "present");
                intent.putExtra("dates", finalPresentDates);
                startActivity(intent);

            });

            // Set the click listener to show absent dates
            absent_tvs[i].setOnClickListener(v -> {
                Intent intent = new Intent(SheetActivity.this, Date_Details_Activity.class);
                intent.putExtra("dates_type", "absent");
                intent.putExtra("dates", finalAbsentDates);
                startActivity(intent);

            });

            final int finalI = i;
            name_tvs[i].setOnClickListener(v -> {
                // Start the new activity to show attendance details for the selected student
                Intent intent = new Intent(SheetActivity.this, AttendanceDetailActivity.class);
                intent.putExtra("studentId", studentId);
                intent.putExtra("name", name_Array[finalI - 1]);
                intent.putExtra("month", month);
                startActivity(intent);
            });
        }

        // Add rows to the TableLayout (same as before)
        for (int i = 0; i < rowSize; i++) {
            rows[i] = new TableRow(this);

//            if (i % 2 == 0)
//                rows[i].setBackgroundColor(Color.parseColor("#FF000000"));
//            else
//                rows[i].setBackgroundColor(Color.parseColor("#FF000000"));

            roll_tvs[i].setPadding(16, 16, 16, 16);
            name_tvs[i].setPadding(16, 16, 16, 16);
            present_tvs[i].setPadding(16, 16, 16, 16);

            rows[i].addView(roll_tvs[i]);
            rows[i].addView(name_tvs[i]);

            for (int j = 1; j <= DAY_IN_MONTH; j++) {
                status_tvs[i][j].setPadding(16, 16, 16, 16);
                rows[i].addView(status_tvs[i][j]);
            }

            rows[i].addView(present_tvs[i]);
            rows[i].addView(absent_tvs[i]);

            tableLayout.addView(rows[i]);
        }


        // Adding a new row for totals (Present and Absent across all students)
        TableRow totalRow = new TableRow(this);
        TextView totalText = new TextView(this);
        totalText.setText("Total Present");
        totalText.setTypeface(totalText.getTypeface(), Typeface.BOLD);
        totalText.setPadding(16, 16, 16, 16);
        totalRow.addView(totalText);

        // Add total present counts for each day
        for (int i = 0; i <= DAY_IN_MONTH; i++) {
            TextView dayTotalPresent = new TextView(this);
            dayTotalPresent.setText(String.valueOf(presentCounts[i]));
            dayTotalPresent.setPadding(16, 16, 16, 16);
            totalRow.addView(dayTotalPresent);
        }

        // Add the total row to the TableLayout
        tableLayout.addView(totalRow);

        // Adding another row for total absent counts (across all students)
        TableRow totalRowAbsent = new TableRow(this);
        TextView totalTextAbsent = new TextView(this);
        totalTextAbsent.setText("Total Absent");
        totalTextAbsent.setTypeface(totalTextAbsent.getTypeface(), Typeface.BOLD);
        totalTextAbsent.setPadding(16, 16, 16, 16);
        totalRowAbsent.addView(totalTextAbsent);

        // Add total absent counts for each day
        for (int i = 0; i <= DAY_IN_MONTH; i++) {
            TextView dayTotalAbsent = new TextView(this);
            dayTotalAbsent.setText(String.valueOf(absentCounts[i]));
            dayTotalAbsent.setPadding(16, 16, 16, 16);
            totalRowAbsent.addView(dayTotalAbsent);
        }

        // Add the absent total row to the TableLayout
        tableLayout.addView(totalRowAbsent);

        tableLayout.setShowDividers(TableLayout.SHOW_DIVIDER_MIDDLE);
    }


//    Search student query


    private void showTable(String searchQuery) {
        DbHelper dbHelper = new DbHelper(this);
        TableLayout tableLayout = findViewById(R.id.tableLayout);
        tableLayout.removeAllViews();


        long[] id_Array = full_id_Array;
        int[] roll_Array = full_roll_Array;
        String[] name_Array = full_name_Array;

        String month = getIntent().getStringExtra("month");

        if (id_Array == null || roll_Array == null || name_Array == null || month == null) {
            Toast.makeText(this, "No student data available", Toast.LENGTH_SHORT).show();
            return;
        }

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            searchQuery = searchQuery.trim().toLowerCase();
            boolean matchFound = false;


            for (int i = 0; i < name_Array.length; i++) {
                String name = full_name_Array[i].toLowerCase();
//                String roll = String.valueOf(roll_Array[i]);
                String roll = String.valueOf(full_roll_Array[i]);

                if (name.contains(searchQuery) || roll.equals(searchQuery)) {
                    id_Array = new long[]{full_id_Array[i]};
                    roll_Array = new int[]{full_roll_Array[i]};
                    name_Array = new String[]{full_name_Array[i]};
                    matchFound = true;
                    break;
                }
            }

            if (!matchFound) {
                Toast.makeText(this, "No student found", Toast.LENGTH_SHORT).show();
                return;
            }
        }



        // ✅ Start drawing the filtered/full table
        int DAY_IN_MONTH = getDayInMonth(month);
        int rowSize = id_Array.length + 1;
        TableRow[] rows = new TableRow[rowSize];
        TextView[] roll_tvs = new TextView[rowSize];
        TextView[] name_tvs = new TextView[rowSize];
        TextView[][] status_tvs = new TextView[rowSize][DAY_IN_MONTH + 1];
        TextView[] present_tvs = new TextView[rowSize];
        TextView[] absent_tvs = new TextView[rowSize];

        int[] presentCounts = new int[DAY_IN_MONTH + 1];
        int[] absentCounts = new int[DAY_IN_MONTH + 1];


        for (int i = 0; i < rowSize; i++) {
            roll_tvs[i] = new TextView(this);
            name_tvs[i] = new TextView(this);
            present_tvs[i] = new TextView(this);
            absent_tvs[i] = new TextView(this);
            for (int j = 1; j <= DAY_IN_MONTH; j++) {
                status_tvs[i][j] = new TextView(this);
            }
        }

        // Header
        roll_tvs[0].setText("Roll");
        roll_tvs[0].setTypeface(roll_tvs[0].getTypeface(), Typeface.BOLD);
        name_tvs[0].setText("Name");
        name_tvs[0].setTypeface(name_tvs[0].getTypeface(), Typeface.BOLD);
        for (int i = 1; i <= DAY_IN_MONTH; i++) {
            status_tvs[0][i].setText(String.valueOf(i));
            status_tvs[0][i].setTypeface(status_tvs[0][i].getTypeface(), Typeface.BOLD);
        }
        present_tvs[0].setText("Present");
        present_tvs[0].setTypeface(present_tvs[0].getTypeface(), Typeface.BOLD);
        absent_tvs[0].setText("Absent");
        absent_tvs[0].setTypeface(absent_tvs[0].getTypeface(), Typeface.BOLD);

        tableLayout.removeAllViews();
        for (int i = 1; i < rowSize; i++) {
            roll_tvs[i].setText(String.valueOf(roll_Array[i - 1]));
            name_tvs[i].setText(name_Array[i - 1]);

            int presentCount = 0;
            int absentCount = 0;
            String[] presentDates = new String[DAY_IN_MONTH];
            String[] absentDates = new String[DAY_IN_MONTH];
            int presentIndex = 0;
            int absentIndex = 0;

            for (int j = 1; j <= DAY_IN_MONTH; j++) {
                String day = (j < 10 ? "0" : "") + j;
                String date = day + "-" + month;
                String status = dbHelper.getStatus(id_Array[i - 1], date);
                status_tvs[i][j].setText(status);

                if ("P".equalsIgnoreCase(status)) {
                    presentCount++;
                    presentDates[presentIndex++] = date;
                    presentCounts[j]++;
                } else if ("A".equalsIgnoreCase(status)) {
                    absentCount++;
                    absentDates[absentIndex++] = date;
                    absentCounts[j]++;
                }
            }

            present_tvs[i].setText(String.valueOf(presentCount));
            absent_tvs[i].setText(String.valueOf(absentCount));

            final int studentId = (int) id_Array[i - 1];


            final int finalI = i;
            String[] finalName_Array = name_Array;
            name_tvs[i].setOnClickListener(v -> {
                Intent intent = new Intent(SheetActivity.this, AttendanceDetailActivity.class);
                intent.putExtra("studentId", studentId);
                intent.putExtra("name", finalName_Array[finalI - 1]);
                intent.putExtra("month", month);
                startActivity(intent);
            });
        }

            for (int i = 0; i < rowSize; i++) {
                rows[i] = new TableRow(this);
                roll_tvs[i].setPadding(16, 16, 16, 16);
                name_tvs[i].setPadding(16, 16, 16, 16);
                rows[i].addView(roll_tvs[i]);
                rows[i].addView(name_tvs[i]);
                for (int j = 1; j <= DAY_IN_MONTH; j++) {
                    status_tvs[i][j].setPadding(16, 16, 16, 16);
                    rows[i].addView(status_tvs[i][j]);
                }
                present_tvs[i].setPadding(16, 16, 16, 16);
                absent_tvs[i].setPadding(16, 16, 16, 16);
                rows[i].addView(present_tvs[i]);
                rows[i].addView(absent_tvs[i]);
                tableLayout.addView(rows[i]);
            }

    }




    //    Search student query end


    private int getDayInMonth(String month) {
        String[] parts = month.split("-");
        int monthIndex = Integer.parseInt(parts[0]) - 1;
        int year = Integer.parseInt(parts[1]);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, monthIndex);

        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }


}
 */