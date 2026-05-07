package com.example.studentrecord;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_db.sqlite";
    private static final int DATABASE_VERSION = 6;

    public static final String TABLE_STUDENTS  = "students";
    public static final String COL_ID          = "id";
    public static final String COL_NAME        = "name";
    public static final String COL_ROLL_NO     = "roll_no";
    public static final String COL_COURSE      = "course";
    public static final String COL_DEPARTMENT  = "department";
    public static final String COL_CONTACT     = "contact";
    public static final String COL_EMAIL       = "email";
    public static final String COL_IMAGE_URI   = "image_uri";
    public static final String COL_SYLLABUS_URI = "syllabus_uri";

    public static final String TABLE_DOCUMENTS = "student_documents";
    public static final String COL_DOC_ID      = "doc_id";
    public static final String COL_STUDENT_ID  = "student_id";
    public static final String COL_DOC_URI     = "doc_uri";

    public static final String TABLE_NOTICES   = "notices";
    public static final String COL_NOTICE_ID   = "id";
    public static final String COL_CATEGORY    = "category";
    public static final String COL_TITLE       = "title";
    public static final String COL_DESC        = "description";
    public static final String COL_DATE        = "date";

    private static final String CREATE_TABLE =
        "CREATE TABLE " + TABLE_STUDENTS + " (" +
        COL_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COL_NAME    + " TEXT NOT NULL, " +
        COL_ROLL_NO + " TEXT UNIQUE NOT NULL, " +
        COL_COURSE  + " TEXT NOT NULL, " +
        COL_DEPARTMENT + " TEXT NOT NULL, " +
        COL_CONTACT + " TEXT NOT NULL, " +
        COL_EMAIL   + " TEXT NOT NULL, " +
        COL_IMAGE_URI + " TEXT, " +
        COL_SYLLABUS_URI + " TEXT" +
        ");";

    private static final String CREATE_DOCS_TABLE =
        "CREATE TABLE " + TABLE_DOCUMENTS + " (" +
        COL_DOC_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COL_STUDENT_ID  + " INTEGER NOT NULL, " +
        COL_DOC_URI     + " TEXT NOT NULL, " +
        "FOREIGN KEY(" + COL_STUDENT_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COL_ID + ") ON DELETE CASCADE" +
        ");";

    private static final String CREATE_NOTICES_TABLE =
        "CREATE TABLE " + TABLE_NOTICES + " (" +
        COL_NOTICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COL_CATEGORY  + " TEXT NOT NULL, " +
        COL_TITLE     + " TEXT NOT NULL, " +
        COL_DESC      + " TEXT, " +
        COL_DATE      + " TEXT NOT NULL" +
        ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        db.execSQL(CREATE_DOCS_TABLE);
        db.execSQL(CREATE_NOTICES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_STUDENTS + " ADD COLUMN " + COL_DEPARTMENT + " TEXT DEFAULT 'General'");
            db.execSQL("ALTER TABLE " + TABLE_STUDENTS + " ADD COLUMN " + COL_IMAGE_URI + " TEXT");
        }
        if (oldVersion < 3) {
            db.execSQL(CREATE_DOCS_TABLE);
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_STUDENTS + " ADD COLUMN " + COL_SYLLABUS_URI + " TEXT");
        }
        if (oldVersion < 5) {
            db.execSQL(CREATE_NOTICES_TABLE);
        }
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE " + TABLE_NOTICES + " ADD COLUMN " + COL_DESC + " TEXT");
        }
    }

    public long insertStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,    student.getName());
        cv.put(COL_ROLL_NO, student.getRollNo());
        cv.put(COL_COURSE,  student.getCourse());
        cv.put(COL_DEPARTMENT, student.getDepartment());
        cv.put(COL_CONTACT, student.getContact());
        cv.put(COL_EMAIL,   student.getEmail());
        cv.put(COL_IMAGE_URI, student.getImageUri());
        cv.put(COL_SYLLABUS_URI, student.getSyllabusUri());
        return db.insert(TABLE_STUDENTS, null, cv);
    }

    public long insertDocument(int studentId, String uri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_STUDENT_ID, studentId);
        cv.put(COL_DOC_URI, uri);
        return db.insert(TABLE_DOCUMENTS, null, cv);
    }

    public List<String> getStudentDocuments(int studentId) {
        List<String> uris = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DOCUMENTS, new String[]{COL_DOC_URI}, COL_STUDENT_ID + "=?",
                new String[]{String.valueOf(studentId)}, null, null, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        uris.add(cursor.getString(0));
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return uris;
    }

    public long insertNotice(Notice notice) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CATEGORY, notice.getCategory());
        cv.put(COL_TITLE,    notice.getTitle());
        cv.put(COL_DESC,     notice.getDescription());
        cv.put(COL_DATE,     notice.getDate());
        return db.insert(TABLE_NOTICES, null, cv);
    }

    public List<Notice> getAllNotices() {
        List<Notice> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTICES, null, null, null, null, null, COL_NOTICE_ID + " DESC");
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        list.add(new Notice(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTICE_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
                        ));
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return list;
    }

    public void deleteNotice(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTICES, COL_NOTICE_ID + "=?", new String[]{String.valueOf(id)});
    }

    public java.util.Map<String, Integer> getStudentCountByDepartment() {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_DEPARTMENT + ", COUNT(*) FROM " + TABLE_STUDENTS + " GROUP BY " + COL_DEPARTMENT;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        map.put(cursor.getString(0), cursor.getInt(1));
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return map;
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS, null, null, null, null, null, COL_ID + " ASC");
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        list.add(cursorToStudent(cursor));
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return list;
    }

    public Student getStudentById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) return cursorToStudent(cursor);
            } finally {
                cursor.close();
            }
        }
        return null;
    }

    public List<Student> searchStudents(String query) {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_NAME + " LIKE ? OR " + COL_ROLL_NO + " LIKE ?";
        String[] args = { "%" + query + "%", "%" + query + "%" };
        Cursor cursor = db.query(TABLE_STUDENTS, null, selection, args, null, null, COL_ID + " ASC");
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do { list.add(cursorToStudent(cursor)); } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return list;
    }

    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,    student.getName());
        cv.put(COL_ROLL_NO, student.getRollNo());
        cv.put(COL_COURSE,  student.getCourse());
        cv.put(COL_DEPARTMENT, student.getDepartment());
        cv.put(COL_CONTACT, student.getContact());
        cv.put(COL_EMAIL,   student.getEmail());
        cv.put(COL_IMAGE_URI, student.getImageUri());
        cv.put(COL_SYLLABUS_URI, student.getSyllabusUri());
        return db.update(TABLE_STUDENTS, cv, COL_ID + "=?",
                new String[]{String.valueOf(student.getId())});
    }

    public void deleteStudent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENTS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public boolean isRollNoExists(String rollNo, int excludeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_ROLL_NO + "=? AND " + COL_ID + "!=?";
        Cursor cursor = db.query(TABLE_STUDENTS, new String[]{COL_ID},
                selection, new String[]{rollNo, String.valueOf(excludeId)}, null, null, null);
        if (cursor != null) {
            try {
                return cursor.getCount() > 0;
            } finally {
                cursor.close();
            }
        }
        return false;
    }

    private Student cursorToStudent(Cursor cursor) {
        return new Student(
            cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
            cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
            cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLL_NO)),
            cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE)),
            cursor.getString(cursor.getColumnIndexOrThrow(COL_DEPARTMENT)),
            cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT)),
            cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
            cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_URI)),
            cursor.getString(cursor.getColumnIndexOrThrow(COL_SYLLABUS_URI))
        );
    }
}
