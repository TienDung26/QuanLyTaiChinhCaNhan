
# ỨNG DỤNG QUẢN LÝ TÀI CHÍNH CÁ NHÂN

## 1. Giới thiệu dự án

**Tên đề tài:** Xây dựng ứng dụng quản lý tài chính cá nhân.

**Loại dự án:** Bài tập lớn môn học.

**Số lượng thành viên:** 4.

### 1.1. Mô tả dự án

Ứng dụng quản lý tài chính cá nhân được xây dựng nhằm hỗ trợ người dùng theo dõi, quản lý và kiểm soát tình hình tài chính của bản thân.

Ứng dụng cung cấp các chức năng quản lý tài khoản, thu nhập, chi tiêu, ví tiền, danh mục, ngân sách, thống kê tài chính và lập kế hoạch chi tiêu dài hạn.

Thông qua các biểu đồ và báo cáo trực quan, người dùng có thể đánh giá tình hình tài chính, kiểm soát chi tiêu và xây dựng kế hoạch sử dụng tiền hợp lý.

### 1.2. Mục tiêu dự án

- Xây dựng ứng dụng quản lý tài chính cá nhân.
- Quản lý thông tin tài khoản người dùng.
- Theo dõi các khoản thu nhập và chi tiêu.
- Quản lý nhiều ví tiền.
- Phân loại giao dịch theo danh mục.
- Thiết lập và theo dõi ngân sách.
- Thống kê tình hình tài chính bằng biểu đồ.
- Xuất báo cáo dưới dạng PDF và Excel.
- Hỗ trợ lập kế hoạch chi tiêu dài hạn.
- Cung cấp giao diện dễ sử dụng.

---

## 2. Thành viên và phân công công việc

Nhóm thực hiện gồm 4 thành viên.

| STT | Họ và tên | Phân công | Nhánh GitHub |
|---|---|---|---|
| 1 | Lê Quang Bảo | Quản lý tài khoản và hồ sơ | `feature-account` |
| 2 | Nguyễn Viết Hưng | Quản lý giao dịch và ví | `feature-wallet` |
| 3 | Hồ Minh Đức | Quản lý danh mục và ngân sách | `feature-budget` |
| 4 | Vũ Tiến Dũng | Thống kê, kế hoạch và cài đặt | `feature-report` |

---

## 3. Các chức năng chính của hệ thống

### 3.1. Quản lý tài khoản và hồ sơ

**Thành viên phụ trách:** Lê Quang Bảo.

**Nhánh làm việc:** `feature-account`

Các chức năng:

- Xây dựng màn hình khởi động.
- Xây dựng màn hình đăng nhập.
- Đăng ký tài khoản người dùng.
- Thiết lập thông tin ban đầu.
- Xác thực tài khoản bằng vân tay.
- Quản lý phiên đăng nhập.
- Xem thông tin cá nhân.
- Chỉnh sửa thông tin cá nhân.
- Đổi mật khẩu tài khoản.
- Kết nối và xử lý dữ liệu tài khoản.

### 3.2. Quản lý giao dịch và ví

**Thành viên phụ trách:** Nguyễn Viết Hưng.

**Nhánh làm việc:** `feature-wallet`

Các chức năng:

- Xây dựng trang chủ hiển thị tổng số dư.
- Hiển thị danh sách các giao dịch.
- Lọc giao dịch theo Thu / Chi / Tất cả.
- Thêm giao dịch mới.
- Chỉnh sửa giao dịch.
- Xóa giao dịch.
- Chỉnh sửa số dư.
- Chọn ví lưu trữ cho từng giao dịch.
- Quản lý danh sách ví.
- Quản lý số dư của từng ví.
- Chuyển tiền giữa các ví.

### 3.3. Quản lý danh mục và ngân sách

**Thành viên phụ trách:** Hồ Minh Đức.

**Nhánh làm việc:** `feature-budget`

Các chức năng:

- Thêm danh mục.
- Chỉnh sửa danh mục.
- Xóa danh mục.
- Tìm kiếm danh mục.
- Lọc danh mục theo Thu / Chi.
- Ẩn hoặc hiện danh mục.
- Xem các giao dịch theo danh mục.
- Xem tổng số tiền của từng danh mục.
- Lọc giao dịch theo khoảng thời gian.
- Thống kê chi tiêu theo danh mục.
- Thiết lập ngân sách chi tiêu.
- Cảnh báo khi chi tiêu vượt ngân sách.

### 3.4. Thống kê, kế hoạch và cài đặt

**Thành viên phụ trách:** Vũ Tiến Dũng.

**Nhánh làm việc:** `feature-report`

Các chức năng:

- Thống kê tổng quan tình hình thu nhập.
- Thống kê tổng quan tình hình chi tiêu.
- Xây dựng biểu đồ tròn.
- Xây dựng biểu đồ cột.
- Phân tích cơ cấu thu nhập và chi tiêu.
- Theo dõi xu hướng thu chi.
- Xuất báo cáo dưới dạng PDF.
- Xuất báo cáo dưới dạng Excel.
- Lập kế hoạch chi tiêu dài hạn.
- Theo dõi tiến độ thực hiện kế hoạch.
- Đánh giá mức độ hoàn thành kế hoạch.
- Xây dựng chức năng cài đặt ứng dụng.
- Xây dựng màn hình giới thiệu ứng dụng.

---

## 4. Thiết kế hệ thống

Hệ thống được phân tích và thiết kế thông qua các mô hình sau:

### 4.1. Use Case Diagram

Mô tả các chức năng và sự tương tác giữa người dùng với hệ thống.

Các nhóm Use Case:

- Quản lý tài khoản và hồ sơ.
- Quản lý giao dịch và ví.
- Quản lý danh mục và ngân sách.
- Thống kê và báo cáo chi tiêu.
- Lập kế hoạch chi tiêu dài hạn.

### 4.2. Data Flow Diagram (DFD)

Mô tả quá trình trao đổi và xử lý dữ liệu trong hệ thống.

Bao gồm:

- DFD mức khung cảnh.
- DFD mức đỉnh.

### 4.3. Entity Relationship Diagram (ERD)

Mô tả các thực thể dữ liệu, thuộc tính và mối quan hệ giữa các thực thể trong hệ thống.

### 4.4. Sitemap

Mô tả cấu trúc các màn hình và cách điều hướng giữa các chức năng của ứng dụng.

### 4.5. Wireframe

Thiết kế giao diện sơ bộ cho các màn hình:

- Màn hình khởi động.
- Màn hình đăng nhập.
- Màn hình đăng ký.
- Màn hình hồ sơ cá nhân.
- Màn hình trang chủ.
- Màn hình giao dịch.
- Màn hình quản lý ví.
- Màn hình quản lý danh mục.
- Màn hình quản lý ngân sách.
- Màn hình thống kê.
- Màn hình xuất báo cáo.
- Màn hình lập kế hoạch.
- Màn hình cài đặt.
- Màn hình giới thiệu ứng dụng.

---

## 5. Quản lý mã nguồn bằng GitHub

Dự án sử dụng Git và GitHub để quản lý mã nguồn, theo dõi lịch sử thay đổi và hỗ trợ các thành viên làm việc nhóm.

### 5.1. Các nhánh của dự án

| Nhánh | Chức năng | Người phụ trách |
|---|---|---|
| `main` | Mã nguồn chính của dự án | Cả nhóm |
| `feature-account` | Tài khoản và hồ sơ | Lê Quang Bảo |
| `feature-wallet` | Giao dịch và ví | Nguyễn Viết Hưng |
| `feature-budget` | Danh mục và ngân sách | Hồ Minh Đức |
| `feature-report` | Thống kê, kế hoạch và cài đặt | Vũ Tiến Dũng |

### 5.2. Quy tắc làm việc

1. Mỗi thành viên làm việc trên nhánh được phân công.
2. Không trực tiếp chỉnh sửa mã nguồn trên nhánh `main`.
3. Không tự ý thay đổi chức năng của thành viên khác.
4. Thường xuyên cập nhật mã nguồn.
5. Commit sau khi hoàn thành một chức năng.
6. Push mã nguồn lên nhánh cá nhân.
7. Tạo Pull Request khi muốn gộp mã nguồn.
8. Kiểm tra mã nguồn trước khi merge.
9. Giải quyết xung đột trước khi tích hợp.
10. Đảm bảo ứng dụng hoạt động sau khi merge.

### 5.3. Quy trình làm việc

Quy trình cơ bản:

1. Clone repository về máy.
2. Chuyển sang nhánh được phân công.
3. Thực hiện lập trình chức năng.
4. Kiểm tra chức năng đã xây dựng.
5. Commit các thay đổi.
6. Push lên GitHub.
7. Tạo Pull Request.
8. Kiểm tra và merge vào `main`.

### 5.4. Các lệnh Git cơ bản

**Clone repository:**

```bash
git clone <repository-url>
```

**Xem nhánh hiện tại:**

```bash
git branch
```

**Chuyển nhánh:**

```bash
git switch feature-report
```

**Kiểm tra thay đổi:**

```bash
git status
```

**Thêm các file thay đổi:**

```bash
git add .
```

**Commit thay đổi:**

```bash
git commit -m "Hoan thanh chuc nang"
```

**Đẩy code lên GitHub:**

```bash
git push origin feature-report
```

**Cập nhật code từ nhánh hiện tại:**

```bash
git pull
```

---

## 6. Quy ước Commit

Để dễ dàng theo dõi lịch sử phát triển, nhóm thống nhất sử dụng các tiền tố commit:

| Tiền tố | Ý nghĩa |
|---|---|
| `feat` | Thêm chức năng mới |
| `fix` | Sửa lỗi |
| `docs` | Cập nhật tài liệu |
| `style` | Chỉnh sửa giao diện hoặc định dạng |
| `refactor` | Cải thiện cấu trúc code |
| `test` | Thêm hoặc chỉnh sửa kiểm thử |
| `chore` | Công việc cấu hình, bảo trì |

Ví dụ:

```bash
git commit -m "feat: Them man hinh dang nhap"
```

```bash
git commit -m "feat: Them bieu do thong ke"
```

```bash
git commit -m "fix: Sua loi tinh tong so du"
```

```bash
git commit -m "docs: Cap nhat README"
```

---

## 7. Tiến độ thực hiện dự án

### Giai đoạn 1: Phân tích yêu cầu

- [x] Xác định đề tài.
- [x] Xác định mục tiêu dự án.
- [x] Phân chia công việc nhóm.
- [x] Xác định các chức năng hệ thống.

### Giai đoạn 2: Thiết kế hệ thống

- [x] Thiết kế Use Case Diagram.
- [x] Thiết kế DFD mức khung cảnh.
- [x] Thiết kế DFD mức đỉnh.
- [x] Thiết kế ERD.
- [x] Thiết kế Sitemap.
- [x] Thiết kế Wireframe.

### Giai đoạn 3: Xây dựng ứng dụng

- [ ] Khởi tạo mã nguồn dự án.
- [ ] Xây dựng chức năng tài khoản.
- [ ] Xây dựng chức năng giao dịch và ví.
- [ ] Xây dựng chức năng danh mục.
- [ ] Xây dựng chức năng ngân sách.
- [ ] Xây dựng chức năng thống kê.
- [ ] Xây dựng chức năng xuất báo cáo.
- [ ] Xây dựng chức năng lập kế hoạch.
- [ ] Xây dựng chức năng cài đặt.

### Giai đoạn 4: Tích hợp và kiểm thử

- [ ] Tích hợp các chức năng.
- [ ] Kiểm tra giao diện.
- [ ] Kiểm tra xử lý dữ liệu.
- [ ] Kiểm tra các chức năng chính.
- [ ] Sửa lỗi phát sinh.
- [ ] Hoàn thiện ứng dụng.

### Giai đoạn 5: Hoàn thiện bài tập lớn

- [ ] Hoàn thiện báo cáo.
- [ ] Chuẩn bị nội dung thuyết trình.
- [ ] Chuẩn bị demo ứng dụng.
- [ ] Kiểm tra sản phẩm cuối cùng.
- [ ] Hoàn thành bài tập lớn.

---

## 8. Tài liệu dự án

Các tài liệu phục vụ quá trình xây dựng ứng dụng:

- Báo cáo phân tích yêu cầu.
- Báo cáo thiết kế ứng dụng.
- Sơ đồ Use Case.
- Sơ đồ DFD.
- Sơ đồ ERD.
- Sitemap.
- Wireframe.
- Tài liệu hướng dẫn sử dụng.

---

## 9. Định hướng phát triển

Một số hướng phát triển có thể xem xét trong tương lai:

- Cải thiện trải nghiệm người dùng.
- Tối ưu hiệu năng ứng dụng.
- Nâng cao khả năng bảo mật dữ liệu.
- Bổ sung các phương pháp thống kê tài chính.
- Cải thiện khả năng theo dõi ngân sách.
- Phát triển thêm các chức năng hỗ trợ quản lý tài chính.

---

## 10. Ghi chú

Dự án được xây dựng phục vụ mục đích học tập và nghiên cứu trong khuôn khổ bài tập lớn.

Mã nguồn được phát triển và quản lý bởi nhóm 4 thành viên.

Các chức năng và nội dung dự án có thể được cập nhật trong quá trình phát triển.

---

**NHÓM THỰC HIỆN**

- Lê Quang Bảo
- Nguyễn Viết Hưng
- Hồ Minh Đức
- Vũ Tiến Dũng

**ĐỀ TÀI: XÂY DỰNG ỨNG DỤNG QUẢN LÝ TÀI CHÍNH CÁ NHÂN**
