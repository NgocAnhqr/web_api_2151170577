# Hướng Dẫn Chạy Flutter Client App

## 1. Yêu cầu Hệ Thống
- Đã cài đặt [Flutter SDK](https://docs.flutter.dev/get-started/install/windows).
- Đã cài đặt Android Studio (để chạy Emulator) hoặc kết nối thiết bị thật.

## 2. Cài Đặt
1. Copy thư mục `client_app_2161170577` ra môi trường có Flutter.
2. Mở terminal tại thư mục đó.
3. Chạy lệnh cài đặt thư viện:
   ```bash
   flutter pub get
   ```

## 3. Cấu Hình
- File cấu hình API tại: `lib/services/api_service.dart`.
- Mặc định đang trỏ tới `http://10.0.2.2:8080/api` (Dành cho Android Emulator).
- Nếu chạy trên Web hoặc iOS, hãy đổi thành `http://localhost:8080/api`.

## 4. Chạy Ứng Dụng
```bash
flutter run
```

## 5. Tài Khoản Test (Bệnh Nhân)
- Email: `patient1@gmail.com`
- Password: `123456`

## 6. Chức Năng
1. **Đăng nhập**: Sử dụng tài khoản bệnh nhân để đăng nhập.
2. **Xem Bác Sĩ**: Tab "Doctors" hiển thị danh sách bác sĩ. Bấm "Book" để đặt lịch.
3. **Đặt Lịch**: Chọn ngày (YYYY-MM-DD), giờ (HH:mm) và nhập lý do.
   - Lưu ý: Giờ phải nằm trong khung giờ làm việc của bác sĩ (thường là 08:00 - 17:00).
4. **Lịch Của Tôi**: Tab "My Appointments" hiển thị danh sách lịch đã đặt.
