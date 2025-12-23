package com.example.attendance_system;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;

import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;

public class StudentActivity extends AppCompatActivity {


    private String className;
    private String subName;
    private int position;
    private RecyclerView recyclerView;
    private StudentAdaptor adaptor;
    private RecyclerView.LayoutManager layoutManager;
    private ArrayList<StudentItem> studentItems = new ArrayList<>();
    private DbHelper dbHelper;
    private long cid;
   private MyCalender calender;
   private   TextView subtitle;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student);

        calender = new MyCalender();
        dbHelper = new DbHelper(this);
        Intent intent = getIntent();
        className = intent.getStringExtra("className");
        subName = intent.getStringExtra("subjName");
        position = intent.getIntExtra("position", -1);
        cid = intent.getLongExtra("cid", -1);



        setToolbar();
        loadData();
        recyclerView = findViewById(R.id.student_recycler);
        recyclerView.setHasFixedSize(false);
        layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        adaptor = new StudentAdaptor(this,studentItems);
        recyclerView.setAdapter(adaptor);
        adaptor.setOnItemClickListener(position -> changeStatus(position));
        loadStatusData();


        Button clearAttendanceForDateButton = findViewById(R.id.btn_clear_attendance_for_date);
        clearAttendanceForDateButton.setOnClickListener(v -> clearAllAttendanceForDate());


//        Holidays  button code

//        Button btnAddHoliday = findViewById(R.id.btnAddHoliday);
//        HolidayManager holidayManager = new HolidayManager(this);
//
//        btnAddHoliday.setOnClickListener(v -> {
//            Calendar calendar = Calendar.getInstance();
//
//            DatePickerDialog datePickerDialog = new DatePickerDialog(
//                    this,
//                    (view, year, monthOfYear, dayOfMonth) -> {
//                        String dateStr = (dayOfMonth < 10 ? "0" : "") + dayOfMonth + "-" +
//                                ((monthOfYear + 1) < 10 ? "0" : "") + (monthOfYear + 1);
//                        holidayManager.addHoliday(dateStr); // ✅ save holiday
//                        Toast.makeText(this, "Holiday Added: " + dateStr, Toast.LENGTH_SHORT).show();
//                        // Table refresh karo yahan
//                    },
//                    calendar.get(Calendar.YEAR),
//                    calendar.get(Calendar.MONTH),
//                    calendar.get(Calendar.DAY_OF_MONTH)
//            );
//
//            datePickerDialog.show();
//        });



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void clearAllAttendanceForDate() {

        String selectedDate = calender.getDate(); // Get selected date
        dbHelper.deleteAllAttendanceForDate(cid, selectedDate); // Call DataBase method

        for (StudentItem student : studentItems) {
            student.setStatus(""); // Reset status in UI
        }

        adaptor.notifyDataSetChanged(); // Refresh RecyclerView

        Toast.makeText(this, "All attendance records cleared for " + selectedDate, Toast.LENGTH_SHORT).show();

    }

    @SuppressLint("Range")

    private void loadData() {
        long userId = getCurrentUserId(); // Pehle logged-in user ka ID lo
        Cursor cursor = dbHelper.getStudentTable(cid, userId); // ✅ Ab dono parameters pass karo

        if (cursor != null) {
            studentItems.clear();
            while (cursor.moveToNext()) {
                long sid = cursor.getLong(cursor.getColumnIndex(DbHelper.S_ID));
                int roll = cursor.getInt(cursor.getColumnIndex(DbHelper.STUDENT_ROLL_KEY));
                String name = cursor.getString(cursor.getColumnIndex(DbHelper.STUDENT_NAME_KEY));

                studentItems.add(new StudentItem(sid, roll, name));
            }
            cursor.close();
        }
    }

    private long getCurrentUserId() {

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        return prefs.getLong("USER_ID", -1);
//        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
//        return prefs.getLong("USER_ID", -1); // Default -1 agar user login nahi hai

    }



    private void changeStatus(int position) {

        String status = studentItems.get(position).getStatus();

        if (status.equals("P")) status = "A";
        else  status = "P";

        studentItems.get(position).setStatus(status);
        adaptor.notifyItemChanged(position);

    }



    private void setToolbar() {
//        toolbar=findViewById(R.id.toolbar);
        Toolbar toolbar = findViewById(R.id.toolbar); // ✅ Use correct ID
//        setSupportActionBar(toolbar);
        TextView title = toolbar.findViewById(R.id.title_toolbar);
        subtitle = toolbar.findViewById(R.id.subtitle_toolbar);
//        ImageButton back = toolbar.findViewById(R.id.back);
        ImageButton save = toolbar.findViewById(R.id.save);

        save.setOnClickListener(v->saveStatus());
        title.setText(className);
        subtitle.setText(subName+" |  "+calender.getDate());

//        back.setOnClickListener(v->onBackPressed());

        toolbar.inflateMenu(R.menu.student_menu);
        toolbar.setOnMenuItemClickListener(menuItem->onMenuItemClick(menuItem));

    }



    private void saveStatus() {
        for (StudentItem studentItem : studentItems) {
            String status = studentItem.getStatus();
            if (!status.equals("A")) status = "P"; // Default to "P" if not selected

            boolean exists = dbHelper.isStatusExists(studentItem.getSid(), cid, calender.getDate());

            if (exists) {
                // Update existing record
                long rowsAffected = dbHelper.updateStatus(studentItem.getSid(), cid, calender.getDate(), status);
                if (rowsAffected > 0) {
                    Log.d("DB_UPDATE", "Status updated for SID: " + studentItem.getSid());
                    Toast.makeText(this, "Status Updated", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e("DB_UPDATE", "Update failed for SID: " + studentItem.getSid());
                }
            } else {
                // Insert new record
                dbHelper.addStatus(studentItem.getSid(), cid, calender.getDate(), status);
            }
        }
        Toast.makeText(this, "Attendance Saved", Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadStatusData(){
        for (StudentItem studentItem : studentItems){
            String status = dbHelper.getStatus(studentItem.getSid(),calender.getDate());
            if (status != null) {
                studentItem.setStatus(status);

            } else {
                Toast.makeText(this, "Attendance is Not Save Yet", Toast.LENGTH_SHORT).show();
                studentItem.setStatus("");
            }
        }
        adaptor.notifyDataSetChanged();
    }

    private boolean onMenuItemClick(MenuItem menuItem) {
        if (menuItem.getItemId()==R.id.add_student) {

            showAddStudentDialog();

        }else if (menuItem.getItemId()==R.id.show_Calender) {
            showCalendar();
        }
        else if (menuItem.getItemId()==R.id.show_attendance_sheet) {
            openSheetList();
        }
        return true;
    }

    private void openSheetList() {

        long[] id_Array =new long[studentItems.size()];
        int[] roll_Array = new int[studentItems.size()];
        String[] name_Array = new String[studentItems.size()];

        for (int i=0; i<id_Array.length; i++)
            id_Array[i] = studentItems.get(i).getSid();

        for (int i=0; i<roll_Array.length; i++)
            roll_Array[i] = studentItems.get(i).getRoll();

        for (int i=0; i<name_Array.length; i++)
            name_Array[i] = studentItems.get(i).getName();

        Intent intent = new Intent(this,SheetListActivity.class);
        intent.putExtra("cid",cid);
        intent.putExtra("id_Array",id_Array);
        intent.putExtra("roll_Array",roll_Array);
        intent.putExtra("name_Array",name_Array);
        startActivity(intent);


    }

//    ==================================================

//    Log.i("3453253","Show Data"+variable name);

    private void showCalendar() {

        calender.show(getSupportFragmentManager(),"");
        calender.setOnCalendarOkClickListner(this::onCalendarOkClick);
    }

    private void onCalendarOkClick(int year, int month, int day) {
        calender.setDate(year,month,day);
        subtitle.setText(subName+" | "+ calender.getDate());
        loadStatusData();
    }


    @SuppressLint("NotifyDataSetChanged")
    private void addStudent(String roll_string, String name) {
        int roll = Integer.parseInt(roll_string);
        // Get the current logged-in user ID
        long userId = getCurrentUserId();
        long sid= dbHelper.addStudent(cid,roll,name,userId);
       StudentItem studentItem = new StudentItem(sid,roll,name);
        studentItems.add(studentItem);
        adaptor.notifyDataSetChanged();


    }


    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()){
            case 0:
                showUpdateStudentDialog(item.getGroupId());
                break;
            case 1:
                deleteStudent(item.getGroupId());
        }
        return super.onContextItemSelected(item);
    }

    private void showUpdateStudentDialog(int position) {
        MyDialog dialog =new MyDialog(studentItems.get(position).getRoll(),studentItems.get(position).getName());
        dialog.show(getSupportFragmentManager(),MyDialog.STUDENT_UPDATE_DIALOG);
        dialog.setListener((roll_string,name)->updateStudent(position,name));
    }

    private void updateStudent(int position, String name) {
        dbHelper.updateStudent(studentItems.get(position).getSid(),name);
        studentItems.get(position).setName(name);
        adaptor.notifyItemChanged(position);
    }

    private void deleteStudent(int position) {
        dbHelper.deleteStudent(studentItems.get(position).getSid());
        studentItems.remove(position);
        adaptor.notifyItemRemoved(position);
    }

    private void showAddStudentDialog() {

        MyDialog dialog = new MyDialog();
        dialog.show(getSupportFragmentManager(),MyDialog.STUDENT_ADD_DIALOG);
        dialog.setListener((roll,name)-> addStudent(roll,name));

    }

//    private int getNextRollNumber() {
//        // Use your class ID to get the last roll number from the database
//        int lastRoll = dbHelper.getLastRollNumber((int) cid); // Cast cid to int
//        return lastRoll + 1;
//    }


}