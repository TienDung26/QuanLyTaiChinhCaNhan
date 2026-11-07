
package com.example.quanlytaichinhcanhan.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME =
            "quan_ly_tai_chinh.db";

    private static final int DB_VERSION = 1;

    private static final String ASSET_PATH =
            "database/" + DB_NAME;

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context.getApplicationContext();
    }

    // Sao chep CSDL tu assets trong lan dau tien
    public synchronized void initializeDatabase()
            throws IOException {

        File dbFile = context.getDatabasePath(DB_NAME);

        // Da co CSDL thi khong ghi de
        if (dbFile.exists()) {
            return;
        }

        File parent = dbFile.getParentFile();

        if (parent == null ||
                (!parent.exists() && !parent.mkdirs())) {
            throw new IOException(
                    "Khong tao duoc thu muc database"
            );
        }

        File tempFile = new File(parent, DB_NAME + ".tmp");

        try (InputStream input =
                     context.getAssets().open(ASSET_PATH);
             FileOutputStream output =
                     new FileOutputStream(tempFile)) {

            byte[] buffer = new byte[8192];
            int length;

            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }

            output.flush();
        } catch (IOException e) {
            tempFile.delete();
            throw e;
        }

        if (!tempFile.renameTo(dbFile)) {
            tempFile.delete();
            throw new IOException(
                    "Khong the sao chep database"
            );
        }
    }

    // Mo database de doc va ghi
    public SQLiteDatabase openDatabase()
            throws IOException {

        initializeDatabase();

        return getWritableDatabase();
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // CSDL da duoc tao trong DBeaver.
        // Khong tao lai bang tai day.
        throw new SQLiteException(
                "Khong tim thay schema SQLite trong file DB"
        );
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        // Sau nay se bo sung migration.
        // Khong DROP TABLE vi se mat du lieu.
        throw new SQLiteException(
                "Chua ho tro nang cap database tu "
                        + oldVersion + " len " + newVersion
        );
    }
}
