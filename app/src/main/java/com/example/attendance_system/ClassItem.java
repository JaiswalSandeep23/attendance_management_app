package com.example.attendance_system;

public class ClassItem {
    private long cid;
   private String classname;
   private String sub_name;

    public ClassItem(String classname, String sub_name) {
        this.classname = classname;
        this.sub_name = sub_name;
    }


    public ClassItem(long cid, String classname, String sub_name) {
        this.cid = cid;
        this.classname = classname;
        this.sub_name = sub_name;
    }

    public String getClassname() {
        return classname;
    }

    public void setClassname(String classname) {
        this.classname = classname;
    }

    public String getSub_name() {
        return sub_name;
    }

    public void setSub_name(String sub_name) {
        this.sub_name = sub_name;
    }

    public long getCid() {
        return cid;
    }

    public void setCid(int cid) {
        this.cid = cid;
    }
}
