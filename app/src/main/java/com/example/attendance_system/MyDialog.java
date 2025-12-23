package com.example.attendance_system;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class MyDialog extends DialogFragment {
//    private int currentRollNo = 1;


    public static final String CLASS_ADD_DIALOG="addClass";
    public static final String CLASS_UPDATE_DIALOG="updateClass";
    public static final String STUDENT_ADD_DIALOG="addStudent";
    public static final String STUDENT_UPDATE_DIALOG = "updateStudent";
    private  int roll;
    private  String name;

//    public static final String STUDENT_ADD_DIALOG="addStudent";

    private OnClickListener listener;

    public MyDialog(int roll, String name) {
        this.roll = roll;
        this.name = name;
    }

    public MyDialog() {

    }



    public interface OnClickListener {
        void OnClick(String text1, String text2);
    }

    public void setListener(OnClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = null;
        if (getTag().equals(CLASS_ADD_DIALOG))dialog=getAddClassDialog();
        if (getTag().equals(STUDENT_ADD_DIALOG))dialog = getAddStudentDialog();
        if (getTag().equals(CLASS_UPDATE_DIALOG))dialog = getUpdateClassDialog();
        if (getTag().equals(STUDENT_UPDATE_DIALOG))dialog = getUpdateStudentDialog();

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        return dialog;
    }




    private Dialog getUpdateStudentDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog,null);
        builder.setView(view);


        TextView title = view.findViewById(R.id.title);
        title.setText("UPDATE STUDENT");

        EditText roll_edt = view.findViewById(R.id.edt01);
        EditText name_edt = view.findViewById(R.id.edt02);

        roll_edt.setHint("Roll");
        name_edt.setHint("Name");

        Button cancel = view.findViewById(R.id.cancel_btn);

        Button add = view.findViewById(R.id.add_btn);
        add.setText("UPDATE");
        roll_edt.setText(roll+"");
        roll_edt.setEnabled(false);
        name_edt.setText(name);
        cancel.setOnClickListener(v-> dismiss());

        add.setOnClickListener(v-> {
            String roll = roll_edt.getText().toString();
            String name = name_edt.getText().toString();
            listener.OnClick(roll,name);
            dismiss();
        });

        return builder.create();

    }


    private Dialog getUpdateClassDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog,null);
        builder.setView(view);


        TextView title = view.findViewById(R.id.title);
        title.setText("UPDATE CLASS");
        EditText class_edt = view.findViewById(R.id.edt01);
        class_edt.setHint("Class Name");

        EditText sub_edt = view.findViewById(R.id.edt02);
        sub_edt.setHint("Subject Name");

//        class_edt.setText(class_edt);


        Button cancel = view.findViewById(R.id.cancel_btn);

        Button add = view.findViewById(R.id.add_btn);

        add.setText("UPDATE");


        cancel.setOnClickListener(v-> dismiss());

        add.setOnClickListener(v-> {
            String ClassName = class_edt.getText().toString();
            String subName = sub_edt.getText().toString();
            listener.OnClick(ClassName,subName);
            dismiss();
        });

        return builder.create();

    }

    private Dialog getAddStudentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog,null);
        builder.setView(view);


        TextView title = view.findViewById(R.id.title);
        title.setText("ADD NEW STUDENT");

        EditText roll_edt = view.findViewById(R.id.edt01);
        EditText name_edt = view.findViewById(R.id.edt02);

        roll_edt.setHint("Roll");
        name_edt.setHint("Name");

        Button cancel = view.findViewById(R.id.cancel_btn);

        Button add = view.findViewById(R.id.add_btn);

//        Button done_edt = view.findViewById(R.id.done_btn);

        cancel.setOnClickListener(v-> dismiss());

//        done_edt.setOnClickListener(v-> dismiss());

        add.setOnClickListener(v-> {
            String roll = roll_edt.getText().toString();
            String name = name_edt.getText().toString();
            roll_edt.setText(String.valueOf(Integer.parseInt(roll)+1));
            name_edt.setText("");
            listener.OnClick(roll,name);
        });

        return builder.create();

    }

//private Dialog getAddStudentDialog() {
//    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
//    View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog, null);
//    builder.setView(view);
//
//    currentRollNo = DbHelper.getLastRollNumber(currentRollNo) + 1;
//    Dialog dialog = getAddStudentDialog();
//    dialog.show();
//
//
//    TextView title = view.findViewById(R.id.title);
//    title.setText("ADD NEW STUDENT");
//
//    EditText roll_edt = view.findViewById(R.id.edt01);
//    EditText name_edt = view.findViewById(R.id.edt02);
//
//    roll_edt.setHint("Roll");
//    name_edt.setHint("Name");
//
//    // Set the current roll number in the EditText when dialog opens
//    roll_edt.setText(String.valueOf(currentRollNo));
//    roll_edt.setEnabled(false); // Optional: prevent editing manually
//
//    Button cancel = view.findViewById(R.id.cancel_btn);
//    Button add = view.findViewById(R.id.add_btn);
//
//    cancel.setOnClickListener(v -> dismiss());
//
//    add.setOnClickListener(v -> {
//        String roll = roll_edt.getText().toString();
//        String name = name_edt.getText().toString();
//
//        if (!name.isEmpty()) {
//            listener.OnClick(roll, name);
//            currentRollNo++;  // Increment only when student is actually added
//        }
//
//        // Reset name only, roll will auto-update next time dialog opens
//        name_edt.setText("");
//        dismiss(); // Optionally dismiss the dialog after adding
//    });
//
//    return builder.create();
//}


    private Dialog getAddClassDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog,null);
        builder.setView(view);


        TextView title = view.findViewById(R.id.title);
        title.setText("ADD NEW CLASS");
        EditText class_edt = view.findViewById(R.id.edt01);
        class_edt.setHint("Class Name");
        EditText sub_edt = view.findViewById(R.id.edt02);
        sub_edt.setHint("Subject Name");

        Button cancel = view.findViewById(R.id.cancel_btn);

        Button add = view.findViewById(R.id.add_btn);

        cancel.setOnClickListener(v-> dismiss());

        add.setOnClickListener(v-> {
            String ClassName = class_edt.getText().toString();
            String subName = sub_edt.getText().toString();
            listener.OnClick(ClassName,subName);
            dismiss();
        });

        return builder.create();
    }
}
