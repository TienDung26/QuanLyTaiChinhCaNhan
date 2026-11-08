
package com.example.quanlytaichinhcanhan.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "quan_ly_tai_chinh.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Mo CSDL de doc va ghi
    public SQLiteDatabase openDatabase() {
        return getWritableDatabase();
    }

    // Bat kiem tra khoa ngoai
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Tu dong tao 9 bang khi CSDL chua ton tai
    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. NGUOI_DUNG
        db.execSQL(
                "CREATE TABLE NGUOI_DUNG (" +
                        "nguoi_dung_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "email TEXT NOT NULL COLLATE NOCASE UNIQUE, " +
                        "mat_khau_hash TEXT NOT NULL, " +
                        "ho_ten TEXT NOT NULL DEFAULT '', " +
                        "so_dien_thoai TEXT, " +
                        "ngay_sinh TEXT, " +
                        "anh_dai_dien TEXT, " +
                        "ngay_tao TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                        ")"
        );

        // 2. VI
        db.execSQL(
                "CREATE TABLE VI (" +
                        "vi_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nguoi_dung_id INTEGER NOT NULL, " +
                        "ten_vi TEXT NOT NULL, " +
                        "loai_vi TEXT NOT NULL DEFAULT 'TIEN_MAT' " +
                        "CHECK(loai_vi IN ('TIEN_MAT','NGAN_HANG','KHAC')), " +
                        "so_du_ban_dau INTEGER NOT NULL DEFAULT 0, " +
                        "da_an INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK(da_an IN (0,1)), " +
                        "ngay_tao TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY(nguoi_dung_id) " +
                        "REFERENCES NGUOI_DUNG(nguoi_dung_id), " +
                        "UNIQUE(nguoi_dung_id,vi_id)" +
                        ")"
        );

        // 3. DANH_MUC
        db.execSQL(
                "CREATE TABLE DANH_MUC (" +
                        "danh_muc_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nguoi_dung_id INTEGER NOT NULL, " +
                        "danh_muc_cha_id INTEGER, " +
                        "ten_danh_muc TEXT NOT NULL, " +
                        "loai_danh_muc TEXT NOT NULL " +
                        "CHECK(loai_danh_muc IN ('THU','CHI')), " +
                        "bieu_tuong TEXT, " +
                        "mau_sac TEXT, " +
                        "da_an INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK(da_an IN (0,1)), " +
                        "FOREIGN KEY(nguoi_dung_id) " +
                        "REFERENCES NGUOI_DUNG(nguoi_dung_id), " +
                        "FOREIGN KEY(nguoi_dung_id,danh_muc_cha_id) " +
                        "REFERENCES DANH_MUC(nguoi_dung_id,danh_muc_id), " +
                        "UNIQUE(nguoi_dung_id,danh_muc_id), " +
                        "CHECK(danh_muc_cha_id IS NULL " +
                        "OR danh_muc_cha_id <> danh_muc_id)" +
                        ")"
        );

        // 4. GIAO_DICH
        db.execSQL(
                "CREATE TABLE GIAO_DICH (" +
                        "giao_dich_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nguoi_dung_id INTEGER NOT NULL, " +
                        "vi_id INTEGER NOT NULL, " +
                        "vi_dich_id INTEGER, " +
                        "danh_muc_id INTEGER, " +
                        "loai_giao_dich TEXT NOT NULL " +
                        "CHECK(loai_giao_dich IN ('THU','CHI','CHUYEN')), " +
                        "so_tien INTEGER NOT NULL CHECK(so_tien > 0), " +
                        "phi_giao_dich INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK(phi_giao_dich >= 0), " +
                        "ngay_giao_dich TEXT NOT NULL, " +
                        "tieu_de TEXT, " +
                        "ghi_chu TEXT, " +
                        "ngay_tao TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY(nguoi_dung_id) " +
                        "REFERENCES NGUOI_DUNG(nguoi_dung_id), " +
                        "FOREIGN KEY(nguoi_dung_id,vi_id) " +
                        "REFERENCES VI(nguoi_dung_id,vi_id), " +
                        "FOREIGN KEY(nguoi_dung_id,vi_dich_id) " +
                        "REFERENCES VI(nguoi_dung_id,vi_id), " +
                        "FOREIGN KEY(nguoi_dung_id,danh_muc_id) " +
                        "REFERENCES DANH_MUC(nguoi_dung_id,danh_muc_id), " +
                        "CHECK((" +
                        "loai_giao_dich='CHUYEN' " +
                        "AND vi_dich_id IS NOT NULL " +
                        "AND vi_dich_id<>vi_id " +
                        "AND danh_muc_id IS NULL" +
                        ") OR (" +
                        "loai_giao_dich IN ('THU','CHI') " +
                        "AND vi_dich_id IS NULL " +
                        "AND danh_muc_id IS NOT NULL" +
                        "))" +
                        ")"
        );

        // 5. NGAN_SACH
        db.execSQL(
                "CREATE TABLE NGAN_SACH (" +
                        "ngan_sach_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nguoi_dung_id INTEGER NOT NULL, " +
                        "danh_muc_id INTEGER NOT NULL, " +
                        "tu_ngay TEXT NOT NULL, " +
                        "den_ngay TEXT NOT NULL, " +
                        "han_muc INTEGER NOT NULL CHECK(han_muc > 0), " +
                        "nguong_canh_bao INTEGER NOT NULL DEFAULT 80 " +
                        "CHECK(nguong_canh_bao BETWEEN 1 AND 100), " +
                        "bat_canh_bao INTEGER NOT NULL DEFAULT 1 " +
                        "CHECK(bat_canh_bao IN (0,1)), " +
                        "FOREIGN KEY(nguoi_dung_id) " +
                        "REFERENCES NGUOI_DUNG(nguoi_dung_id), " +
                        "FOREIGN KEY(nguoi_dung_id,danh_muc_id) " +
                        "REFERENCES DANH_MUC(nguoi_dung_id,danh_muc_id), " +
                        "UNIQUE(nguoi_dung_id,ngan_sach_id), " +
                        "CHECK(den_ngay >= tu_ngay)" +
                        ")"
        );

        // 6. MUC_TIEU
        db.execSQL(
                "CREATE TABLE MUC_TIEU (" +
                        "muc_tieu_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nguoi_dung_id INTEGER NOT NULL, " +
                        "ten_muc_tieu TEXT NOT NULL, " +
                        "so_tien_can INTEGER NOT NULL CHECK(so_tien_can > 0), " +
                        "so_tien_ban_dau INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK(so_tien_ban_dau >= 0), " +
                        "ngay_bat_dau TEXT NOT NULL, " +
                        "han_hoan_thanh TEXT, " +
                        "ghi_chu TEXT, " +
                        "bieu_tuong TEXT, " +
                        "trang_thai TEXT NOT NULL DEFAULT 'DANG_THUC_HIEN' " +
                        "CHECK(trang_thai IN " +
                        "('DANG_THUC_HIEN','HOAN_THANH','TAM_DUNG')), " +
                        "FOREIGN KEY(nguoi_dung_id) " +
                        "REFERENCES NGUOI_DUNG(nguoi_dung_id), " +
                        "UNIQUE(nguoi_dung_id,muc_tieu_id), " +
                        "CHECK(han_hoan_thanh IS NULL " +
                        "OR han_hoan_thanh >= ngay_bat_dau)" +
                        ")"
        );

        // 7. DONG_GOP_MUC_TIEU
        db.execSQL(
                "CREATE TABLE DONG_GOP_MUC_TIEU (" +
                        "dong_gop_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "muc_tieu_id INTEGER NOT NULL, " +
                        "so_tien INTEGER NOT NULL CHECK(so_tien > 0), " +
                        "ngay_dong_gop TEXT NOT NULL, " +
                        "ghi_chu TEXT, " +
                        "FOREIGN KEY(muc_tieu_id) " +
                        "REFERENCES MUC_TIEU(muc_tieu_id) " +
                        "ON DELETE CASCADE" +
                        ")"
        );

        // 8. THONG_BAO
        db.execSQL(
                "CREATE TABLE THONG_BAO (" +
                        "thong_bao_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nguoi_dung_id INTEGER NOT NULL, " +
                        "ngan_sach_id INTEGER, " +
                        "muc_tieu_id INTEGER, " +
                        "loai_thong_bao TEXT NOT NULL, " +
                        "tieu_de TEXT NOT NULL, " +
                        "noi_dung TEXT, " +
                        "da_doc INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK(da_doc IN (0,1)), " +
                        "ngay_tao TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY(nguoi_dung_id) " +
                        "REFERENCES NGUOI_DUNG(nguoi_dung_id), " +
                        "FOREIGN KEY(nguoi_dung_id,ngan_sach_id) " +
                        "REFERENCES NGAN_SACH(nguoi_dung_id,ngan_sach_id), " +
                        "FOREIGN KEY(nguoi_dung_id,muc_tieu_id) " +
                        "REFERENCES MUC_TIEU(nguoi_dung_id,muc_tieu_id)" +
                        ")"
        );

        // 9. CAI_DAT
        db.execSQL(
                "CREATE TABLE CAI_DAT (" +
                        "nguoi_dung_id INTEGER NOT NULL, " +
                        "ten_cai_dat TEXT NOT NULL, " +
                        "gia_tri TEXT, " +
                        "PRIMARY KEY(nguoi_dung_id,ten_cai_dat), " +
                        "FOREIGN KEY(nguoi_dung_id) " +
                        "REFERENCES NGUOI_DUNG(nguoi_dung_id) " +
                        "ON DELETE CASCADE" +
                        ")"
        );

        // INDEX: Tang toc truy van
        db.execSQL(
                "CREATE INDEX idx_vi_user " +
                        "ON VI(nguoi_dung_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_danh_muc_user " +
                        "ON DANH_MUC(nguoi_dung_id,loai_danh_muc)"
        );

        db.execSQL(
                "CREATE INDEX idx_danh_muc_cha " +
                        "ON DANH_MUC(nguoi_dung_id,danh_muc_cha_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_giao_dich_ngay " +
                        "ON GIAO_DICH(nguoi_dung_id,ngay_giao_dich)"
        );

        db.execSQL(
                "CREATE INDEX idx_giao_dich_vi " +
                        "ON GIAO_DICH(nguoi_dung_id,vi_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_giao_dich_vi_dich " +
                        "ON GIAO_DICH(nguoi_dung_id,vi_dich_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_giao_dich_danh_muc " +
                        "ON GIAO_DICH(nguoi_dung_id,danh_muc_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_ngan_sach_danh_muc " +
                        "ON NGAN_SACH(nguoi_dung_id,danh_muc_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_muc_tieu_user " +
                        "ON MUC_TIEU(nguoi_dung_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_dong_gop_muc_tieu " +
                        "ON DONG_GOP_MUC_TIEU(muc_tieu_id,ngay_dong_gop)"
        );

        db.execSQL(
                "CREATE INDEX idx_thong_bao_user " +
                        "ON THONG_BAO(nguoi_dung_id,da_doc)"
        );

        db.execSQL(
                "CREATE INDEX idx_thong_bao_ngan_sach " +
                        "ON THONG_BAO(nguoi_dung_id,ngan_sach_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_thong_bao_muc_tieu " +
                        "ON THONG_BAO(nguoi_dung_id,muc_tieu_id)"
        );
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        // Chua co migration o phien ban 1.
        // Khi nang cap can viet lenh giu du lieu.
        // Tuyet doi khong DROP TABLE tuy tien.
        throw new IllegalStateException(
                "Chua ho tro nang cap database tu " +
                        oldVersion + " len " + newVersion
        );
    }

    public void insertSampleData() {
        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();
        try {
            // Chi them khi database chua co tai khoan
            try (android.database.Cursor cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM NGUOI_DUNG", null)) {
                if (cursor.moveToFirst() && cursor.getInt(0) > 0) {
                    db.setTransactionSuccessful();
                    return;
                }
            }

            // Tai khoan mau (khong dung de dang nhap that)
            db.execSQL(
                    "INSERT INTO NGUOI_DUNG " +
                            "(nguoi_dung_id,email,mat_khau_hash,ho_ten) VALUES " +
                            "(1,'demo@example.com','DEMO_ONLY','Tai khoan demo')"
            );

            // Hai vi
            db.execSQL(
                    "INSERT INTO VI " +
                            "(vi_id,nguoi_dung_id,ten_vi,loai_vi,so_du_ban_dau) VALUES " +
                            "(1,1,'Tien mat','TIEN_MAT',2450000)," +
                            "(2,1,'Ngan hang','NGAN_HANG',5730000)"
            );

            // Danh muc
            db.execSQL(
                    "INSERT INTO DANH_MUC " +
                            "(danh_muc_id,nguoi_dung_id,ten_danh_muc,loai_danh_muc) VALUES " +
                            "(1,1,'Luong','THU')," +
                            "(2,1,'Thu nhap khac','THU')," +
                            "(3,1,'An uong','CHI')," +
                            "(4,1,'Mua sam','CHI')," +
                            "(5,1,'Di lai','CHI')," +
                            "(6,1,'Tien nha','CHI')"
            );

            // Thu nhap
            db.execSQL(
                    "INSERT INTO GIAO_DICH " +
                            "(nguoi_dung_id,vi_id,danh_muc_id,loai_giao_dich," +
                            "so_tien,ngay_giao_dich,tieu_de) VALUES " +
                            "(1,2,1,'THU',6000000,'2026-11-01','Luong')," +
                            "(1,1,2,'THU',500000,'2026-11-03','Lam them')," +
                            "(1,1,2,'THU',300000,'2026-11-05','Ban do')," +
                            "(1,1,2,'THU',400000,'2026-11-08','Thu nhap khac')," +
                            "(1,1,2,'THU',350000,'2026-11-12','Thu nhap khac')," +
                            "(1,1,2,'THU',250000,'2026-11-15','Thu nhap khac')," +
                            "(1,1,2,'THU',400000,'2026-11-20','Thu nhap khac')," +
                            "(1,1,2,'THU',300000,'2026-11-25','Thu nhap khac')"
            );

            // Chi tieu
            db.execSQL(
                    "INSERT INTO GIAO_DICH " +
                            "(nguoi_dung_id,vi_id,danh_muc_id,loai_giao_dich," +
                            "so_tien,ngay_giao_dich,tieu_de) VALUES " +
                            "(1,2,6,'CHI',1500000,'2026-11-02','Tien nha')," +
                            "(1,1,3,'CHI',180000,'2026-11-04','An uong')," +
                            "(1,1,3,'CHI',120000,'2026-11-06','An uong')," +
                            "(1,1,5,'CHI',200000,'2026-11-09','Di lai')," +
                            "(1,1,4,'CHI',350000,'2026-11-11','Mua sam')," +
                            "(1,1,3,'CHI',150000,'2026-11-14','An uong')," +
                            "(1,1,3,'CHI',130000,'2026-11-17','An uong')," +
                            "(1,1,4,'CHI',400000,'2026-11-21','Mua sam')," +
                            "(1,1,5,'CHI',250000,'2026-11-23','Di lai')," +
                            "(1,1,3,'CHI',950000,'2026-11-27','Chi tieu khac')"
            );

            db.setTransactionSuccessful();

        } finally {
            db.endTransaction();
        }
    }

}
