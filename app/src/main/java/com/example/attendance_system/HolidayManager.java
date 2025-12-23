//package com.example.attendance_system;
//
//import android.content.Context;
//import android.content.SharedPreferences;
//
//import java.util.HashSet;
//import java.util.Set;
//
//public class HolidayManager {
//    private static final String PREF_NAME = "holidays_pref";
//    private static final String KEY_HOLIDAYS = "holidays";
//    private SharedPreferences prefs;
//
//    public HolidayManager(Context context) {
//        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
//    }
//
//    // Holiday add karo
//    public void addHoliday(String date) {
//        Set<String> holidays = getHolidays();
//        holidays.add(date);
//        prefs.edit().putStringSet(KEY_HOLIDAYS, holidays).apply();
//    }
//
//    // Holiday list get karo
//    public Set<String> getHolidays() {
//        return new HashSet<>(prefs.getStringSet(KEY_HOLIDAYS, new HashSet<>()));
//    }
//
//    // Check karo holiday hai ya nahi
//    public boolean isHoliday(String date) {
//        return getHolidays().contains(date);
//    }
//}
//
