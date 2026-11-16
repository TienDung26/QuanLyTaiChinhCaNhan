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

    public SQLiteDatabase openDatabase() {
        return getWritableDatabase();
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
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

        insertSampleData(db);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {
        throw new IllegalStateException(
                "Chua ho tro nang cap database tu " +
                        oldVersion + " len " + newVersion
        );
    }

    private void insertSampleData(SQLiteDatabase db) {
        db.execSQL(
                "INSERT INTO NGUOI_DUNG " +
                        "(nguoi_dung_id,email,mat_khau_hash,ho_ten) VALUES " +
                        "(1,'demo@example.com','123456','Tài khoản dùng thử')"
        );

        db.execSQL(
                "INSERT INTO VI " +
                        "(vi_id,nguoi_dung_id,ten_vi,loai_vi,so_du_ban_dau) VALUES " +
                        "(1,1,'Tiền mặt','TIEN_MAT',2500000)," +
                        "(2,1,'Ngân hàng','NGAN_HANG',8000000)," +
                        "(3,1,'Ví điện tử','KHAC',1000000)"
        );

        db.execSQL(
                "INSERT INTO DANH_MUC " +
                        "(danh_muc_id,nguoi_dung_id,ten_danh_muc,loai_danh_muc) VALUES " +
                        "(1,1,'Lương','THU')," +
                        "(2,1,'Thưởng','THU')," +
                        "(3,1,'Ăn uống','CHI')," +
                        "(4,1,'Thực phẩm','CHI')," +
                        "(5,1,'Đi lại','CHI')," +
                        "(6,1,'Mua sắm','CHI')," +
                        "(7,1,'Tiền nhà','CHI')," +
                        "(8,1,'Giải trí','CHI')"
        );

        db.execSQL(
                "INSERT INTO GIAO_DICH " +
                        "(nguoi_dung_id,vi_id,danh_muc_id,loai_giao_dich," +
                        "so_tien,ngay_giao_dich,tieu_de) VALUES " +
                        "(1,2,1,'THU',8000000,date('now','localtime','start of month'),'Lương')," +
                        "(1,2,2,'THU',1000000,date('now','localtime','-5 days'),'Thưởng')," +
                        "(1,1,2,'THU',500000,date('now','localtime'),'Làm thêm')," +
                        "(1,1,3,'CHI',120000,date('now','localtime','-1 day'),'Ăn trưa')," +
                        "(1,1,3,'CHI',180000,date('now','localtime','-6 days'),'Ăn tối')," +
                        "(1,1,4,'CHI',250000,date('now','localtime','-2 days'),'Đi chợ')," +
                        "(1,3,5,'CHI',150000,date('now','localtime','-3 days'),'Di chuyển')," +
                        "(1,2,6,'CHI',500000,date('now','localtime','-7 days'),'Mua quần áo')," +
                        "(1,2,7,'CHI',2000000,date('now','localtime','start of month'),'Tiền thuê nhà')," +
                        "(1,1,8,'CHI',300000,date('now','localtime'),'Xem phim')," +
                        "(1,2,1,'THU',7000000,date('now','localtime','start of month','-10 days'),'Lương tháng trước')," +
                        "(1,1,3,'CHI',200000,date('now','localtime','start of month','-5 days'),'Ăn uống tháng trước')"
        );

        db.execSQL(
                "INSERT INTO GIAO_DICH " +
                        "(nguoi_dung_id,vi_id,vi_dich_id,loai_giao_dich," +
                        "so_tien,ngay_giao_dich,tieu_de) VALUES " +
                        "(1,2,1,'CHUYEN',600000,date('now','localtime'),'Chuyển sang tiền mặt')"
        );

        db.execSQL(
                "INSERT INTO NGAN_SACH " +
                        "(nguoi_dung_id,danh_muc_id,tu_ngay,den_ngay,han_muc) VALUES " +
                        "(1,3,date('now','localtime','start of month')," +
                        "date('now','localtime','start of month','+1 month','-1 day'),2000000)," +
                        "(1,6,date('now','localtime','start of month')," +
                        "date('now','localtime','start of month','+1 month','-1 day'),1500000)"
        );

        db.execSQL(
                "INSERT INTO MUC_TIEU " +
                        "(muc_tieu_id,nguoi_dung_id,ten_muc_tieu,so_tien_can," +
                        "so_tien_ban_dau,ngay_bat_dau,han_hoan_thanh,trang_thai) VALUES " +
                        "(1,1,'Mua laptop',15000000,2000000," +
                        "date('now','localtime','-10 days')," +
                        "date('now','localtime','+6 months'),'DANG_THUC_HIEN')," +
                        "(2,1,'Du lịch',5000000,5000000," +
                        "date('now','localtime','-30 days')," +
                        "date('now','localtime','+1 month'),'HOAN_THANH')," +
                        "(3,1,'Quỹ dự phòng',10000000,500000," +
                        "date('now','localtime','-20 days')," +
                        "date('now','localtime','+1 year'),'TAM_DUNG')"
        );

        db.execSQL(
                "INSERT INTO DONG_GOP_MUC_TIEU " +
                        "(muc_tieu_id,so_tien,ngay_dong_gop,ghi_chu) VALUES " +
                        "(1,500000,date('now','localtime','-5 days'),'Tiết kiệm tuần trước')," +
                        "(1,1000000,date('now','localtime'),'Tiết kiệm hôm nay')"
        );

        db.execSQL(
                "INSERT INTO THONG_BAO " +
                        "(nguoi_dung_id,ngan_sach_id,loai_thong_bao,tieu_de,noi_dung) VALUES " +
                        "(1,1,'NGAN_SACH','Ngân sách ăn uống','Theo dõi chi tiêu tháng này')"
        );

        db.execSQL(
                "INSERT INTO THONG_BAO " +
                        "(nguoi_dung_id,muc_tieu_id,loai_thong_bao,tieu_de,noi_dung) VALUES " +
                        "(1,1,'MUC_TIEU','Mục tiêu mua laptop','Đã có khoản đóng góp mới')"
        );

        db.execSQL(
                "INSERT INTO CAI_DAT " +
                        "(nguoi_dung_id,ten_cai_dat,gia_tri) VALUES " +
                        "(1,'tien_te','VND')"
        );
    }
}