package com.example.attendance_system;



import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;


import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {
    private static final int VERSION = 23;

    public static final String ATTENDANCE_STATUS = "attendance_status";



    // Table Name
    private static final String TABLE_USERS = "users";
    // Table Columns
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";

    // Create Table SQL Query
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_USERNAME + " TEXT, "
            + COLUMN_PASSWORD + " TEXT"
            + ")";


    private static final String CLASS_TABLE_NAME = "C_TABLE";
    public static final String C_ID = "_CID";
    public static final String CLASS_NAME_KEY = "CLASS_NAME";
    public static final String SUBJECT_NAME_KEY = "SUBJECT_NAME";


    private static final String CREATE_CLASS_TABLE =
            "CREATE TABLE " + CLASS_TABLE_NAME + "( " +
                    C_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                    CLASS_NAME_KEY + " TEXT NOT NULL," +
                    SUBJECT_NAME_KEY + " TEXT NOT NULL," +
                    "USER_ID INTEGER NOT NULL," +  // New column for User ID
                    "FOREIGN KEY(USER_ID) REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")," +
                    "UNIQUE (" + CLASS_NAME_KEY + "," + SUBJECT_NAME_KEY + ", USER_ID)" +
                    ");";




    private static final String DROP_CLASS_TABLE = "DROP TABLE IF EXISTS " + CLASS_TABLE_NAME;
    private static final String SELECT_CLASS_TABLE = " SELECT * FROM " + CLASS_TABLE_NAME;

    //student table

    private static final String STUDENT_TABLE_NAME = "S_TABLE";
    public static final String S_ID = "_SID";
    public static final String STUDENT_NAME_KEY = "STUDENT_NAME";
    public static final String STUDENT_ROLL_KEY = "ROLL_NUMBER";

    private static final String CREATE_STUDENT_TABLE =
            " CREATE TABLE " + STUDENT_TABLE_NAME +
                    "( " +
                    S_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    C_ID + " INTEGER NOT NULL, " +
                    STUDENT_NAME_KEY + " TEXT NOT NULL, " +
                    STUDENT_ROLL_KEY + " INTEGER, " +
                    " FOREIGN KEY ( " + C_ID + ") REFERENCES " + CLASS_TABLE_NAME + "(" + C_ID + ")" +
                    ");";

    private static final String DROP_STUDENT_TABLE = " DROP TABLE IF EXISTS " + STUDENT_TABLE_NAME;
    //    private static final String DROP_STUDENT_TABLE = " DROP TABLE IF EXISTS "+ STUDENT_TABLE_NAME;
    private static final String SELECT_STUDENT_TABLE = " SELECT * FROM " + STUDENT_TABLE_NAME;


    //STATUS TABLE

    private static final String STATUS_TABLE_NAME = "STATUS_TABLE";
    public static final String STATUS_ID = "_STATUS_SID";
    public static final String DATE_KEY = "STATUS_DATE";
    public static final String STATUS_KEY = "STATUS";

    private static final String CREATE_STATUS_TABLE =
            "CREATE TABLE " + STATUS_TABLE_NAME +
                    "(" +
                    STATUS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    S_ID + " INTEGER NOT NULL, " +
                    C_ID + " INTEGER NOT NULL, " +
                    DATE_KEY + " DATE NOT NULL, " +
                    STATUS_KEY + " TEXT NOT NULL, " +
                    " FOREIGN KEY ( " + S_ID + ") REFERENCES " + STUDENT_TABLE_NAME + "( " + S_ID + ")," +
                    " FOREIGN KEY ( " + C_ID + ") REFERENCES " + CLASS_TABLE_NAME + "( " + C_ID + ")" +
                    ");";




    private static final String DROP_STATUS_TABLE = "DROP TABLE IF EXISTS " + STATUS_TABLE_NAME;
    private static final String SELECT_STATUS_TABLE = " SELECT * FROM " + STATUS_TABLE_NAME;






    public DbHelper(@Nullable Context context) {
        super(context, "Attendance.db", null, VERSION);
    }




    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(CREATE_CLASS_TABLE);
        sqLiteDatabase.execSQL(CREATE_STUDENT_TABLE);
        sqLiteDatabase.execSQL(CREATE_STATUS_TABLE);
        sqLiteDatabase.execSQL(CREATE_TABLE_USERS);


//        for holiday
        // Call this in your onCreate(SQLiteDatabase db)
//        String HOLIDAY_TABLE = "CREATE TABLE IF NOT EXISTS holidays(date TEXT PRIMARY KEY, reason TEXT)";
//        sqLiteDatabase.execSQL(HOLIDAY_TABLE);


    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

        try {
            sqLiteDatabase.execSQL(DROP_CLASS_TABLE);
            sqLiteDatabase.execSQL(DROP_STUDENT_TABLE);
            sqLiteDatabase.execSQL(DROP_STATUS_TABLE);
            sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            onCreate(sqLiteDatabase);
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }


//    hoiday
//    public long[] getAllStudentIdsByClass(long classId) {
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor cursor = db.rawQuery("SELECT " + S_ID + " FROM " + STUDENT_TABLE_NAME + " WHERE " + C_ID + " = ?", new String[]{String.valueOf(classId)});
//
//        long[] ids = new long[cursor.getCount()];
//        int i = 0;
//        while (cursor.moveToNext()) {
//            ids[i++] = cursor.getLong(0);
//        }
//
//        cursor.close();
//        db.close();
//        return ids;
//    }


//    public long[] getAllStudentIds() {
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor cursor = db.rawQuery("SELECT " + S_ID + " FROM " + STUDENT_TABLE_NAME, null);
//        long[] ids = new long[cursor.getCount()];
//        int i = 0;
//        while (cursor.moveToNext()) {
//            ids[i++] = cursor.getLong(0);
//        }
//        cursor.close();
//        db.close();
//        return ids;
//    }

    // Method to add a new user
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();

        return result != -1;
    }


    // Method to check if user exists in the database
    public boolean checkUserExists(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_ID};
        String selection = COLUMN_USERNAME + " =? AND " + COLUMN_PASSWORD + " =?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();

        return count > 0;  // returns true if the user exists
    }


    long addClass(String className, String subjectName, long userId) {
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(CLASS_NAME_KEY, className);
        values.put(SUBJECT_NAME_KEY, subjectName);
        values.put("USER_ID", userId);

        return database.insert(CLASS_TABLE_NAME, null, values);
    }





    Cursor getClassTable(long userId) {
        SQLiteDatabase database = this.getReadableDatabase();
        return database.query(CLASS_TABLE_NAME, null, "USER_ID=?", new String[]{String.valueOf(userId)}, null, null, null);
    }



    void deleteClass(long cid) {
        SQLiteDatabase database = this.getReadableDatabase();
        database.delete(CLASS_TABLE_NAME, C_ID + "=?", new String[]{String.valueOf(cid)});
    }

    void updateClass(long cid, String className, String subjectName) {
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(CLASS_NAME_KEY, className);
        values.put(SUBJECT_NAME_KEY, subjectName);
        database.update(CLASS_TABLE_NAME, values, C_ID + "=?", new String[]{String.valueOf(cid)});

    }


    long addStudent(long cid, int roll, String name, long userId) {
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(C_ID, cid);
        values.put(STUDENT_ROLL_KEY, roll);
        values.put(STUDENT_NAME_KEY, name);

        // Ensuring the user has access to this class
        Cursor cursor = database.query(CLASS_TABLE_NAME, null, C_ID + "=? AND USER_ID=?",
                new String[]{String.valueOf(cid), String.valueOf(userId)}, null, null, null);

        if (cursor.getCount() > 0) {
            cursor.close();
            return database.insert(STUDENT_TABLE_NAME, null, values);
        } else {
            cursor.close();
            return -1; // Invalid action: User does not own this class
        }
    }



    Cursor getStudentTable(long cid, long userId) {
        SQLiteDatabase database = this.getReadableDatabase();
        Cursor cursor = database.rawQuery("SELECT S.* FROM " + STUDENT_TABLE_NAME + " S " +
                        "JOIN " + CLASS_TABLE_NAME + " C ON S." + C_ID + " = C." + C_ID +
                        " WHERE C." + C_ID + " = ? AND C.USER_ID = ?",
                new String[]{String.valueOf(cid), String.valueOf(userId)});

        return cursor;
    }


    void deleteStudent(long sid) {
        SQLiteDatabase database = this.getReadableDatabase();
        database.delete(STUDENT_TABLE_NAME, S_ID + "=?", new String[]{String.valueOf(sid)});

    }

    void updateStudent(long sid, String name) {
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(STUDENT_NAME_KEY, name);
        database.update(STUDENT_TABLE_NAME, values, S_ID + "=?", new String[]{String.valueOf(sid)});

    }

    long addStatus(long sid, long cid, String date, String status) {
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(S_ID, sid);
        values.put(C_ID, cid);
        values.put(DATE_KEY, date);
        values.put(STATUS_KEY, status);
        return database.insert(STATUS_TABLE_NAME, null, values);
    }


    long updateStatus(long sid, long cid, String date, String status) {
        SQLiteDatabase database = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(STATUS_KEY, status);

        String whereClause = DATE_KEY + "=? AND " + S_ID + "=? AND " + C_ID + "=?";
        String[] whereArgs = new String[]{date, String.valueOf(sid), String.valueOf(cid)};

        return database.update(STATUS_TABLE_NAME, values, whereClause, whereArgs);
    }



//old code og getStatus
//    @SuppressLint("Range")
//    String getStatus(long sid, String date) {
//        String status = null;
//        SQLiteDatabase database = this.getReadableDatabase();
//
//        String whereClause = DATE_KEY + " = ? AND " + S_ID + " = ?";
//        String[] whereArgs = {date, String.valueOf(sid)}; // Use String.valueOf() for long
//
//        Cursor cursor = database.query(STATUS_TABLE_NAME, null, whereClause, whereArgs, null, null, null);
//
//        if (cursor != null && cursor.getCount() > 0) {
//            if (cursor.moveToFirst()) {
//                status = cursor.getString(cursor.getColumnIndex(STATUS_KEY));
//            }
//        } else {
//            Log.e("DB_ERROR", "No data found for SID: " + sid + " and Date: " + date);
//        }
//
//        if (cursor != null) {
//            cursor.close();
//        }
//        return status;
//    }

    @SuppressLint("Range")
    String getStatus(long sid, String date) {
        String status = ""; // Default empty
        SQLiteDatabase database = this.getReadableDatabase();

        String whereClause = DATE_KEY + " = ? AND " + S_ID + " = ?";
        String[] whereArgs = {date, String.valueOf(sid)};

        Cursor cursor = database.query(
                STATUS_TABLE_NAME,
                new String[]{STATUS_KEY}, // Sirf required column fetch karo
                whereClause,
                whereArgs,
                null, null, null
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                status = cursor.getString(cursor.getColumnIndexOrThrow(STATUS_KEY));
            } else {
                Log.e("DB_ERROR", "No data found for SID: " + sid + " and Date: " + date);
            }
            cursor.close();
        }

        return status; // Null kabhi return nahi hoga
    }



    Cursor getDistinctMonths(long cid) {
        SQLiteDatabase database = this.getReadableDatabase();
        return database.query(STATUS_TABLE_NAME, new String[]{DATE_KEY}, C_ID + "=" + cid, null, "substr(" + DATE_KEY + ",4,7)", null, null); // here 4,7 given means suppose 01.04.2025 here given date 4th index is 0 thats why given 4 and 7 is given because after count 4th index it has 6 index so given 7
    }


//    For delete Attendance

    public void deleteAllAttendanceForDate(long cid, String selectedDate) {

        SQLiteDatabase db = this.getWritableDatabase();

        // Correct WHERE clause
        int rowsDeleted = db.delete(STATUS_TABLE_NAME,
                C_ID + " = ? AND " + DATE_KEY + " = ?",
                new String[]{String.valueOf(cid), selectedDate}); // Corrected values

        db.close();

        // Log the number of deleted rows
        Log.d("DB_DELETE", "Deleted " + rowsDeleted + " rows for Class ID: " + cid + " on " + selectedDate);
    }


    public boolean isStatusExists(long sid, long cid, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + STATUS_TABLE_NAME +
                        " WHERE " + S_ID + "=? AND " + C_ID + "=? AND " + DATE_KEY + "=?",
                new String[]{String.valueOf(sid), String.valueOf(cid), date});

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }



    public long getUserId(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_ID + " FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password});

        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0);
        }
        cursor.close();
        return userId; // Agar user exist karega to uska ID return karega
    }

//    public void insertStatus(long studentId, long classId, String date, String status)
//    {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put(S_ID, studentId);
//        values.put(C_ID, classId); // 👈 ADD THIS LINE
//        values.put(DATE_KEY, date);
//        values.put(STATUS_KEY, status);
//        db.insert(STATUS_TABLE_NAME, null, values);
//
//        db.close();
//        Log.d("DB_INSERT", "Inserting status: SID=" + studentId + ", Date=" + date + ", Status=" + status);
//
//    }


//=========================================================================
    // Insert holiday  code
//    public void insertHoliday(String date, String reason) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put("date", date);
//        values.put("reason", reason);
//        db.insertWithOnConflict("holidays", null, values, SQLiteDatabase.CONFLICT_REPLACE);
//    }

    // Check if date is holiday
//    public String getHolidayReason(String date) {
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor cursor = db.rawQuery("SELECT reason FROM holidays WHERE date=?", new String[]{date});
//        if (cursor.moveToFirst()) {
//            return cursor.getString(0);
//        }
//        return null;
//    }
//
//    public List<String> getAllAttendanceDates() {
//        List<String> dateList = new ArrayList<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor cursor = db.rawQuery("SELECT * FROM STATUS_TABLE ", null);
//
//        if (cursor.moveToFirst()) {
//            do {
//                dateList.add(cursor.getString(0));
//            } while (cursor.moveToNext());
//        }
//
//        cursor.close();
//        return dateList;
//    }

//=========================================================================







}




