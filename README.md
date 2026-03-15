# Box Integration API - Hệ Thống Quản Lý File Box

Dự án này cung cấp một dịch vụ RESTful API hoàn chỉnh để tương tác với **Box API**. Ứng dụng được xây dựng bằng **Spring Boot 3** kết hợp thư viện chính thức **Box Java SDK v10+**, hỗ trợ các quy trình quản lý tệp tin tự động trên Box Storage.

---

## 🚀 Tính Năng (Features)

Hệ thống cung cấp các Endpoint API sau (Swagger có sẵn tại `/swagger-ui.html` nếu bạn đã cài OpenAPI):

1. **Upload File** (`POST /api/box/upload`): Tải tệp tin lên Box.
   - Hỗ trợ truyền MultipartFile và định tuyến vào một đường dẫn `path` cụ thể (Ví dụ: `documents/2026/jan`).
   - Tự động tạo cây thư mục trên Box nếu đường dẫn chưa tồn tại.
   - **Xử lý trùng tên:** Nếu file tải lên bị trùng tên với file đã có, ứng dụng tự động thêm hậu tố `copy`, `copy 1`, `copy 2`... để đảm bảo file luôn tải lên thành công.
2. **Download File** (`GET /api/box/download/{fileId}`): Tải tài liệu về máy qua InputStream trực tiếp.
3. **Delete File** (`DELETE /api/box/delete/{fileId}`): Xóa vĩnh viễn tệp tin bằng file ID.
4. **Update File / Rename** (`PUT /api/box/update/{fileId}`): Đổi tên tệp tin thông qua tham số `newName`. Nếu tên mới bỏ quên phần mở rộng (`.png`, `.pdf`), hệ thống sẽ tự động ghép phần mở rộng của tệp cũ vào để bảo toàn định dạng!
5. **Get File Link** (`GET /api/box/link/{fileId}`): Lấy đường link URL định tuyến trực tiếp để chia sẻ việc tải xuống tệp.

---

## 🛠️ Yêu Cầu Cài Đặt (Prerequisites)

- Java 17 trở lên.
- Maven (để dùng các lệnh `./mvnw`).
- Kênh truy cập trực tiếp ra ngoài Internet tới các URL của `api.box.com`.
- **Tài khoản Box Developer** và bạn đã tạo một Application (App) tại [Box Developer Console](https://account.box.com/developers/console).

---

## ⚙️ Hướng Dẫn Cấu Hình (Configuration)

Mở tệp `src/main/resources/application.properties` (hoặc cấu hình qua biến môi trường) để thiết lập thông số kết nối Box. Hiện tại nền tảng ưu tiên cơ chế **Developer Token** giúp kết nối và test nhanh chóng:

```properties
# ==========================================
# CÁCH LẤY THÔNG TIN CẤU HÌNH TỪ BOX CONSOLE:
# ==========================================

# 1. Truy cập https://account.box.com/developers/console và chọn App của bạn.
# 2. Ở menu bên trái, chọn tab "Configuration".
# 3. Kéo xuống phần "OAuth 2.0 Credentials".
#    - Copy "Client ID" dán vào box.client-id
#    - Copy "Client Secret" dán vào box.client-secret
box.client-id=YOUR_CLIENT_ID
box.client-secret=YOUR_CLIENT_SECRET

# 4. Để lấy User ID, ở menu bên trái chọn tab "General Settings".
# 5. Kéo xuống phần "App Authorization", bạn sẽ thấy "App User ID".
box.user-id=YOUR_USER_ID

# 6. Quay lại tab "Configuration" ở menu bên trái.
# 7. Kéo xuống phần "Developer Token", bấm nút "Generate Developer Token".
# [QUAN TRỌNG] Token này chỉ tồn tại trong 60 phút, hết hạn phải vào bấm lấy lại.
box.developer-token=YOUR_DEVELOPER_TOKEN

# Folder ID gốc làm nơi chứa mọi thao tác tải lên.
# "0" mặc định là thư mục chứa mọi thứ của tài khoản App (Thư mục gốc).
# Nếu bạn muốn ném vào một Folder cụ thể, mở Folder đó trên Web Box và chép chuỗi số ở URL.
box.root-folder-id=0
```

> **Lưu ý:** Box SDK v10 sử dụng một filter tên là `nullablePropertyFilter` trên các model (JSON) của họ. Cấu hình Jackson tuỳ chỉnh trong `BoxConfig.java` đã được thiết lập mặc định để ngăn cản lỗi `Type definition error` khi Spring trả về dữ liệu Json.

---

## 💻 Cách Hoạt Động Cốt Lõi (Architecture)

- **`BoxConfig.java`**: Thiết lập `BoxClient` bean chính của ứng dụng bằng phương thức `BoxDeveloperTokenAuth`. Ở đây cũng chứa Jackson builder để fix Serialization.
- **`BoxController.java`**: Điểm tiếp nhận API Controller. Quản lý việc ánh xạ các Router. Chứa song ngữ Javadocs chuẩn Anh/Việt.
- **`BoxServiceImpl.java`**: Tầng logic nghiệp vụ gọi sang Box Client tương ứng như `getFolders`, `getFiles`, `getUploads`.
- **`BoxFolderHelper.java`**: Cơ chế thông minh duyệt đệ quy kiểm tra danh sách Folder. Nếu chưa tồn tại -> gọi lệnh Create. Xử lý triệt để lỗi HTTP 409 Conflict của Box khi tạo 2 Folder cùng tên.

---

## ▶️ Cách Chạy (How to run)

1. Tải ứng dụng về hoặc Pull code mới nhất.
2. Compile dự án bằng lệnh Maven:
   ```bash
   ./mvnw clean compile
   ```
3. Chạy Server bằng lệnh Spring Boot:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Truy cập Postman / Swagger hoặc cURL vào địa chỉ: `http://localhost:8080/api/box/...` để test mọi tính năng.
