package com.example.attendance_system;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.DatePicker;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

public class SheetTableRenderer {
    private final Context context;
    private final DbHelper dbHelper;
    private final TableLayout tableLayout;

    public SheetTableRenderer(Context context) {
        this.context = context;
        this.dbHelper = new DbHelper(context);
        this.tableLayout = ((SheetActivity) context).findViewById(R.id.tableLayout);
    }

    private boolean isPastSunday(String dateStr) {
        try {
            String[] parts = dateStr.split("-");
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]) - 1;
            int year = Integer.parseInt(parts[2]);

            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, day);
            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);
            return dayOfWeek == Calendar.SUNDAY && calendar.before(today);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private int getDayInMonth(String monthYear) {
        String[] parts = monthYear.split("-");
        int monthIndex = Integer.parseInt(parts[0]) - 1; // 0-based
        int year = Integer.parseInt(parts[1]);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, monthIndex);
        calendar.set(Calendar.DAY_OF_MONTH, 1); // ✅ Important to avoid auto-rollover

        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }


    public void renderTable(long[] id_Array, int[] roll_Array, String[] name_Array, String searchQuery, boolean includeTotals) {
        tableLayout.removeAllViews();

        String month = ((SheetActivity) context).getIntent().getStringExtra("month");
        if (id_Array == null || roll_Array == null || name_Array == null || month == null) {
            Toast.makeText(context, "No student data available", Toast.LENGTH_SHORT).show();
            return;
        }

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            searchQuery = searchQuery.trim().toLowerCase();
            boolean matchFound = false;
            for (int i = 0; i < name_Array.length; i++) {
                String name = name_Array[i].toLowerCase();
                String roll = String.valueOf(roll_Array[i]);
                if (name.contains(searchQuery) || roll.equals(searchQuery)) {
                    id_Array = new long[]{id_Array[i]};
                    roll_Array = new int[]{roll_Array[i]};
                    name_Array = new String[]{name_Array[i]};
                    matchFound = true;
                    break;
                }
            }
            if (!matchFound) {
                Toast.makeText(context, "No student found", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        int DAY_IN_MONTH = getDayInMonth(month);
        TableRow[] rows = new TableRow[id_Array.length + 1];
        TextView[][] cells = new TextView[rows.length][DAY_IN_MONTH + 4];

        int[] totalPresent = new int[DAY_IN_MONTH + 1];
        int[] totalAbsent = new int[DAY_IN_MONTH + 1];


        for (int i = 0; i < rows.length; i++) {
            rows[i] = new TableRow(context);
            for (int j = 0; j < DAY_IN_MONTH + 4; j++) {
                cells[i][j] = new TextView(context);
                cells[i][j].setTextColor(Color.WHITE);
                cells[i][j].setPadding(4, 4, 4, 4);
                rows[i].addView(cells[i][j]);
            }
            tableLayout.addView(rows[i]);
        }

        cells[0][0].setText("Roll");
        cells[0][0].setTextColor(Color.WHITE);
        cells[0][0].setPadding(20, 0, 0, 0);
        cells[0][1].setText("Name");
        cells[0][1].setTextColor(Color.WHITE);

        for (int j = 1; j <= DAY_IN_MONTH; j++) {
            String dayStr = (j < 10 ? "0" : "") + j + "-" + month;
            String label = String.valueOf(j);
            if (isPastSunday(dayStr)) {
                label += "";
            }
            cells[0][j + 1].setText(label);
            if (label.contains("S")) {
                cells[0][j + 1].setTextColor(Color.RED);
            }
        }

        cells[0][DAY_IN_MONTH + 2].setText("Present");
        cells[0][DAY_IN_MONTH + 2].setTextColor(Color.WHITE);
        cells[0][DAY_IN_MONTH + 3].setText("Absent");
        cells[0][DAY_IN_MONTH + 3].setTextColor(Color.WHITE);

        for (int i = 0; i < id_Array.length; i++) {
            int present = 0, absent = 0;
            cells[i + 1][0].setText(String.valueOf(roll_Array[i]));
            cells[i + 1][0].setPadding(40, 0, 0, 0);
            cells[i + 1][0].setTextColor(Color.WHITE);
            cells[i + 1][1].setText(name_Array[i]);
            cells[i + 1][1].setTextColor(Color.WHITE);

            for (int j = 1; j <= DAY_IN_MONTH; j++) {
                String day = (j < 10 ? "0" : "") + j + "-" + month;

                String status = dbHelper.getStatus(id_Array[i], day);

                if ("H".equalsIgnoreCase(status)) {
                    cells[i + 1][j + 1].setText("H");
                    cells[i + 1][j + 1].setTextColor(Color.YELLOW);
                    continue;
                } else if (isPastSunday(day)) {
                    cells[i + 1][j + 1].setText("S");
                    cells[i + 1][j + 1].setTextColor(Color.RED);
                    continue;
                }

                cells[i + 1][j + 1].setText(status);
                cells[i + 1][j + 1].setTextColor(Color.WHITE);

                if ("P".equalsIgnoreCase(status)) {
                    present++;
                    totalPresent[j]++;
                } else if ("A".equalsIgnoreCase(status)) {
                    absent++;
                    totalAbsent[j]++;
                }
            }

            cells[i + 1][DAY_IN_MONTH + 2].setText(String.valueOf(present));
            cells[i + 1][DAY_IN_MONTH + 2].setTextColor(Color.WHITE);
            cells[i + 1][DAY_IN_MONTH + 3].setText(String.valueOf(absent));
            cells[i + 1][DAY_IN_MONTH + 3].setTextColor(Color.WHITE);
            cells[i + 1][DAY_IN_MONTH + 2].setGravity(Gravity.CENTER);
            cells[i + 1][DAY_IN_MONTH + 3].setGravity(Gravity.CENTER);
        }

        if (includeTotals) {
            TableRow totalRowP = new TableRow(context);
            TextView totalLabelP = new TextView(context);
            totalLabelP.setText("Total Present");
            totalLabelP.setTextColor(Color.WHITE);
            totalLabelP.setTypeface(null, Typeface.BOLD);
            totalLabelP.setPadding(8, 8, 8, 8);
            totalRowP.addView(totalLabelP);
            totalRowP.addView(new TextView(context));
            for (int j = 1; j <= DAY_IN_MONTH; j++) {
                TextView tv = new TextView(context);
                tv.setText(String.valueOf(totalPresent[j]));
                tv.setTextColor(Color.WHITE);
                tv.setPadding(8, 8, 8, 8);
                totalRowP.addView(tv);
            }
            totalRowP.addView(new TextView(context));
            totalRowP.addView(new TextView(context));
            tableLayout.addView(totalRowP);

            TableRow totalRowA = new TableRow(context);
            TextView totalLabelA = new TextView(context);
            totalLabelA.setText("Total Absent");
            totalLabelA.setTextColor(Color.WHITE);
            totalLabelA.setTypeface(null, Typeface.BOLD);
            totalLabelA.setPadding(8, 8, 8, 8);
            totalRowA.addView(totalLabelA);
            totalRowA.addView(new TextView(context));
            for (int j = 1; j <= DAY_IN_MONTH; j++) {
                TextView tv = new TextView(context);
                tv.setText(String.valueOf(totalAbsent[j]));
                tv.setTextColor(Color.WHITE);
                tv.setPadding(8, 8, 8, 8);
                totalRowA.addView(tv);
            }
            totalRowA.addView(new TextView(context));
            totalRowA.addView(new TextView(context));
            tableLayout.addView(totalRowA);
        }

        tableLayout.setShowDividers(TableLayout.SHOW_DIVIDER_MIDDLE);
    }

//    public void showHolidayDialog(long currentClassId) {
//        Calendar calendar = Calendar.getInstance();
//        DatePickerDialog datePickerDialog = new DatePickerDialog(context, (view, year, month, dayOfMonth) -> {
//            String selectedDate = String.format("%02d-%02d-%04d", dayOfMonth, month + 1, year);
//
//            long[] studentIds = dbHelper.getAllStudentIdsByClass(currentClassId);
//            for (long sid : studentIds) {
//                dbHelper.insertStatus(sid, currentClassId, selectedDate, "H");
//            }
//
//            Toast.makeText(context, "Holiday marked on " + selectedDate, Toast.LENGTH_SHORT).show();
//            ((SheetActivity) context).showTable();
//        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
//
//        datePickerDialog.show();
//    }



}




//    holiday ka code

//    public void showHolidayDialog(long[] idArray) {
//        Calendar calendar = Calendar.getInstance();
//        DatePickerDialog datePickerDialog = new DatePickerDialog(context, (view, year, month, dayOfMonth) -> {
//            String selectedDate = String.format("%02d-%02d-%04d", dayOfMonth, month + 1, year);
//            for (long studentId : idArray) {
//                dbHelper.insertStatus(studentId, selectedDate, "H");
//            }
//            Toast.makeText(context, "Holiday marked on " + selectedDate, Toast.LENGTH_SHORT).show();
//            ((SheetActivity) context).showTable();
//        },
//                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
//
//        datePickerDialog.show();
//    }






//Original code

//package com.example.attendance_system;
//
//import android.app.DatePickerDialog;
//import android.content.Context;
//import android.graphics.Color;
//import android.graphics.Typeface;
//import android.view.Gravity;
//import android.widget.DatePicker;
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
//                cells[i][j].setTextColor(Color.WHITE);
//                cells[i][j].setPadding(4, 8, 8, 8);
//                rows[i].addView(cells[i][j]);
//            }
//            tableLayout.addView(rows[i]);
//        }
//
//        cells[0][0].setText("Roll");
//        cells[0][0].setTextColor(Color.WHITE);  //
//        cells[0][1].setText("Name");
//        cells[0][1].setTextColor(Color.WHITE);  //
//        for (int j = 1; j <= DAY_IN_MONTH; j++) {
//            String dayStr = (j < 10 ? "0" : "") + j + "-" + month;
//            String label = String.valueOf(j);
//            if (isPastSunday(dayStr)) {
//                label += "\n";
//            }
//            cells[0][j + 1].setText(label);
//            if (label.contains("S")) {
//                cells[0][j + 1].setTextColor(Color.RED);
//            }
//        }
//        cells[0][DAY_IN_MONTH + 2].setText("Present");
//        cells[0][DAY_IN_MONTH + 2].setTextColor(Color.WHITE);  //
//        cells[0][DAY_IN_MONTH + 3].setText("Absent");
//        cells[0][DAY_IN_MONTH + 3].setTextColor(Color.WHITE);  //
//
//        for (int i = 0; i < id_Array.length; i++) {
//            int present = 0, absent = 0;
//            cells[i + 1][0].setText(String.valueOf(roll_Array[i]));
//            cells[i + 1][0].setTextColor(Color.WHITE); //
//            cells[i + 1][1].setText(name_Array[i]);
//            cells[i + 1][1].setTextColor(Color.WHITE);  //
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
//                cells[i+1][j+1].setTextColor(Color.WHITE);  //
//                if ("P".equalsIgnoreCase(status)) {
//                    present++;
//                    totalPresent[j]++;
//                } else if ("A".equalsIgnoreCase(status)) {
//                    absent++;
//                    totalAbsent[j]++;
//                }
//            }
//            cells[i + 1][DAY_IN_MONTH + 2].setText(String.valueOf(present));
//            cells[i+1][DAY_IN_MONTH + 2].setTextColor(Color.WHITE);
//            cells[i + 1][DAY_IN_MONTH + 3].setText(String.valueOf(absent));
//            cells[i+1][DAY_IN_MONTH + 3].setTextColor(Color.WHITE);
//            cells[i + 1][DAY_IN_MONTH + 2].setGravity(Gravity.CENTER);
//            cells[i + 1][DAY_IN_MONTH + 3].setGravity(Gravity.CENTER);
//
//        }
//
//        if (includeTotals) {
//            TableRow totalRowP = new TableRow(context);
//            TextView totalLabelP = new TextView(context);
//            totalLabelP.setText("Total Present");
//            totalLabelP.setTextColor(Color.WHITE);  //
//            totalLabelP.setTypeface(null, Typeface.BOLD);
//            totalLabelP.setPadding(8, 8, 8, 8);
//            totalRowP.addView(totalLabelP);
//            totalRowP.addView(new TextView(context));
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                TextView tv = new TextView(context);
//                tv.setText(String.valueOf(totalPresent[j]));
//                tv.setTextColor(Color.WHITE);
//                tv.setPadding(8, 8, 8, 8);
//                totalRowP.addView(tv);
//            }
//            totalRowP.addView(new TextView(context));
//            totalRowP.addView(new TextView(context));
//            tableLayout.addView(totalRowP);
//
//            TableRow totalRowA = new TableRow(context);
//            TextView totalLabelA = new TextView(context);
//            totalLabelA.setText("Total Absent");
//            totalLabelA.setTextColor(Color.WHITE); //
//            totalLabelA.setTypeface(null, Typeface.BOLD);
//            totalLabelA.setPadding(8, 8, 8, 8);
//            totalRowA.addView(totalLabelA);
//            totalRowA.addView(new TextView(context));
//            for (int j = 1; j <= DAY_IN_MONTH; j++) {
//                TextView tv = new TextView(context);
//                tv.setText(String.valueOf(totalAbsent[j]));
//                tv.setTextColor(Color.WHITE);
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

//    holiday ka code

//    public void showHolidayDialog(long[] idArray) {
//        Calendar calendar = Calendar.getInstance();
//        DatePickerDialog datePickerDialog = new DatePickerDialog(context, (view, year, month, dayOfMonth) -> {
//            String selectedDate = String.format("%02d-%02d-%04d", dayOfMonth, month + 1, year);
//            for (long studentId : idArray) {
//                dbHelper.insertStatus(studentId, selectedDate, "H");
//            }
//            Toast.makeText(context, "Holiday marked on " + selectedDate, Toast.LENGTH_SHORT).show();
//            ((SheetActivity) context).showTable();
//        },
//                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
//
//        datePickerDialog.show();
//    }
//}
