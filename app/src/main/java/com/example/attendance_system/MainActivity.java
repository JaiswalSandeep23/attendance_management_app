package com.example.attendance_system;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
FloatingActionButton fab;
RecyclerView recyclerView;
ClassAdaptor   classAdaptor;
ArrayList<ClassItem> classItems = new ArrayList<>();

Toolbar toolbar;
DbHelper dbHelper;

RecyclerView.LayoutManager layoutManager;
    @SuppressLint("NotifyDataSetChanged")
    private void addClass(String className, String subName){
        //return row id or class id

        // SharedPreferences se userId lena
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        long userId = prefs.getLong("USER_ID", -1);  // Agar userId nahi mila to -1 return hoga

        if (userId == -1) {
            Toast.makeText(this, "User not found. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }
        long cid = dbHelper.addClass(className,subName,userId);
        if (cid == -1) {
            Toast.makeText(this, "Class could not be added!", Toast.LENGTH_SHORT).show();
            return;
        }

        ClassItem classItem= new ClassItem(cid,className,subName);
        classItems.add(classItem);
        classAdaptor.notifyDataSetChanged();
    }




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);



        dbHelper = new DbHelper(this);

        fab = findViewById(R.id.fab_main);
        fab.setOnClickListener(v -> showDialog());

        loadData();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        classAdaptor = new ClassAdaptor(this,classItems);
        recyclerView.setAdapter(classAdaptor);
        classAdaptor.setOnItemClickListener(position -> gotoItemActivity(position));


        setToolbar();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }



    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        AlertDialog.Builder bulider1= new AlertDialog.Builder(this);
        bulider1.setTitle("Are You Sure ?");
        bulider1.setMessage("Do You want to Close the App");
        bulider1.setIcon(R.drawable.exit1);
//        bulider1.setCancelable(false);
        bulider1.setPositiveButton("Yes", (dialogInterface, i) -> finish());
        bulider1.setNegativeButton("No", (dialogInterface, i) -> Toast.makeText(MainActivity.this,"Stay With App",Toast.LENGTH_SHORT).show());

        AlertDialog alertDialog1 = bulider1.create();
        alertDialog1.show();
    }



    private void loadData() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        long userId = prefs.getLong("USER_ID", -1);  // Agar userId nahi mila to -1 return hoga

        if (userId == -1) {
            Toast.makeText(this, "User not found. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = dbHelper.getClassTable(userId);  // userId pass karein
//        Cursor cursor = dbHelper.getClassTable();

        classItems.clear();

        while (cursor.moveToNext()){


            @SuppressLint("Range") int id = cursor.getInt(cursor.getColumnIndex(DbHelper.C_ID));
            @SuppressLint("Range") String className= String.valueOf(cursor.getString(cursor.getColumnIndex(DbHelper.CLASS_NAME_KEY)));
            @SuppressLint("Range") String subjectName= String.valueOf(cursor.getString(cursor.getColumnIndex(DbHelper.SUBJECT_NAME_KEY)));

            classItems.add(new ClassItem(id,className,subjectName));

        }



    }

    @SuppressLint("SetTextI18n")
    private void setToolbar() {

        toolbar=findViewById(R.id.toolbar);
        TextView title = toolbar.findViewById(R.id.title_toolbar);
        TextView subtitle = toolbar.findViewById(R.id.subtitle_toolbar);
//        ImageButton back = toolbar.findViewById(R.id.back);
        ImageButton save = toolbar.findViewById(R.id.save);


        title.setText("ATTENDANCE APP");
        subtitle.setVisibility(View.GONE);
//        back.setVisibility(View.INVISIBLE);
        save.setVisibility(View.INVISIBLE);



    }

    private void gotoItemActivity(int position) {
        Intent intent = new Intent(this, StudentActivity.class);
        intent.putExtra("className", classItems.get(position).getClassname());
        intent.putExtra("subjName", classItems.get(position).getSub_name());
        intent.putExtra("position", position);
        intent.putExtra("cid", classItems.get(position).getCid());
        startActivity(intent);
    }

    private void showDialog() {
MyDialog dialog = new MyDialog();
dialog.show(getSupportFragmentManager(),MyDialog.CLASS_ADD_DIALOG);
dialog.setListener((className,subName)->addClass(className,subName));
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()){
            case 0:
                shoeUpdateDialog(item.getGroupId());
                break;
            case 1:
                deleteClass(item.getGroupId());
        }
        return super.onContextItemSelected(item);
    }

    private void shoeUpdateDialog(int position) {
        MyDialog dialog = new MyDialog();
        dialog.show(getSupportFragmentManager(),MyDialog.CLASS_UPDATE_DIALOG);
        dialog.setListener((className,subjectName)->updateClass(position,className,subjectName));

    }

    private void updateClass(int position, String className, String subjectName) {
        dbHelper.updateClass(classItems.get(position).getCid(),className,subjectName);
        classItems.get(position).setClassname(className);
        classItems.get(position).setSub_name(subjectName);
        classAdaptor.notifyItemChanged(position);
    }

    private void deleteClass(int position) {
        dbHelper.deleteClass(classItems.get(position).getCid());
        classItems.remove(position);
        classAdaptor.notifyItemRemoved(position);
    }
}