package com.example.attendance_system;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;


public class SheetListActivity extends AppCompatActivity {
private ListView sheetList;
private ArrayAdapter adapter;

private ArrayList<StudentItem> studentItems = new ArrayList<>();
private ArrayList<String> listItems = new ArrayList();

private long cid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sheet_list);

        cid = getIntent().getLongExtra("cid",-1);
        loadListItems();



        sheetList = findViewById(R.id.sheetList);
        adapter = new ArrayAdapter(this,R.layout.sheet_list,R.id.date_list_item,listItems);
        sheetList.setAdapter(adapter);


        Toolbar toolbar = findViewById(R.id.toolbar); // ✅ Use correct ID

        TextView title = toolbar.findViewById(R.id.title_toolbar);
        TextView subtitle = toolbar.findViewById(R.id.subtitle_toolbar);
//        ImageButton back = toolbar.findViewById(R.id.back);
        ImageButton save = toolbar.findViewById(R.id.save);


        title.setText("SELECT MONTH");
        subtitle.setVisibility(View.INVISIBLE);
//        back.setVisibility(View.INVISIBLE);
        save.setVisibility(View.INVISIBLE);

        sheetList.setOnItemClickListener((adapterView, view, i, l) ->



                openSheetActivity(i));


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }



    private void openSheetActivity(int position) {
        long[] id_Array = getIntent().getLongArrayExtra("id_Array");
        int[] roll_Array = getIntent().getIntArrayExtra("roll_Array");
        String[] name_Array = getIntent().getStringArrayExtra("name_Array");

        Intent intent = new Intent(this,SheetActivity.class);
        intent.putExtra("id_Array",id_Array);
        intent.putExtra("roll_Array",roll_Array);
        intent.putExtra("name_Array",name_Array);
        intent.putExtra("month",listItems.get(position));



        startActivity(intent);


    }
    @SuppressLint("Range")
    private void loadListItems() {
        Cursor cursor = new DbHelper(this).getDistinctMonths(cid);
        while (cursor.moveToNext()){
            String date = cursor.getString(cursor.getColumnIndex(DbHelper.DATE_KEY));
            listItems.add(date.substring(3)); //substring 3 means it takes only month and year
        }
        cursor.close();
    }



}