# Smart Finance Tracker (AI-Powered)

Ứng dụng quản lý tài chính cá nhân thông minh trên Android, tự động theo dõi chi tiêu từ tin nhắn SMS ngân hàng và sử dụng AI Gemini để tư vấn tài chính.

## ✨ Tính năng nổi bật

*   **Tự động theo dõi SMS:** Tự động đọc và phân tích tin nhắn biến động số dư từ các ngân hàng (VCB, Techcombank, TPBank, v.v.).
*   **Trợ lý AI Gemini:** Tích hợp Google Gemini AI để phân tích thói quen chi tiêu và đưa ra lời khuyên tiết kiệm cá nhân hóa.
*   **Biểu đồ trực quan:** Hiển thị phân bổ chi tiêu thông qua biểu đồ cột (Bar Chart) được vẽ bằng Jetpack Compose Canvas.
*   **Quản lý giao dịch:** Lưu trữ lịch sử giao dịch ngoại tuyến bằng Room Database.
*   **Giao diện hiện đại:** Xây dựng hoàn toàn bằng Jetpack Compose với Material Design 3.

## 🛠 Công nghệ sử dụng

*   **Language:** Kotlin
*   **UI Framework:** Jetpack Compose
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Database:** Room Persistence Library
*   **AI:** Google AI SDK (Gemini Flash)
*   **Dependency Injection:** (Tùy chọn nâng cấp: Hilt/Koin)

## 🚀 Cài đặt và Sử dụng

1.  **Clone project:**
    ```bash
    git clone https://github.com/username/your-repo-name.git
    ```
2.  **Cấu hình Firebase:**
    *   Tạo một dự án trên [Firebase Console](https://console.firebase.google.com/).
    *   Thêm ứng dụng Android với package name `com.example.myapplication`.
    *   Tải file `google-services.json` và đặt vào thư mục `app/`.
    *   Bật **Vertex AI for Firebase** trong console.
3.  **Chạy ứng dụng:**
    *   Mở dự án bằng Android Studio (Koala hoặc mới hơn).
    *   Build và chạy trên thiết bị thực hoặc máy ảo.
    *   Cấp quyền đọc SMS khi được yêu cầu.

## 📸 Screenshots

*(Thêm hình ảnh ứng dụng tại đây)*

## 📄 Giấy phép

Dự án này được phát hành dưới giấy phép MIT. Xem file [LICENSE](LICENSE) để biết thêm chi tiết.
