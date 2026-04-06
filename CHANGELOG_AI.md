# CHANGELOG_AI

## [2025-05-04] - Project Development (Current State)

### Completed Features
- [x] **Firebase Core**: Tích hợp hoàn tất Auth và Firestore.
- [x] **Cloudinary Storage**: Xử lý upload ảnh lên Cloudinary và lưu URL vào Firestore (Miễn phí).
- [x] **Authentication**: Đăng nhập/Đăng ký với tiếng Việt, phân quyền Admin/User.
- [x] **Note List**: Hiển thị danh sách ghi chú realtime, có tính năng Tìm kiếm.
- [x] **Note Management**: Admin có thể Thêm/Sửa/Xóa ghi chú. User chỉ xem được chi tiết (Read-only).
- [x] **UI Style**: Thống nhất phong cách Dark Theme (Xanh đen + Cam) cho toàn bộ ứng dụng.

### Rolled Back (Revert)
- [ ] Giao diện Đăng nhập nâng cao (Logo, Card nổi, ẩn/hiện mật khẩu) -> **Quay về bản đơn giản**.
- [ ] Tính năng xóa ảnh trên Cloudinary (Signature) -> **Quay về bản chỉ xóa Firestore**.
- [ ] Tính năng xem ảnh toàn màn hình (Zoom) -> **Đã gỡ bỏ**.

### Notes
- Model `Note.kt` tuân thủ đúng 4 trường: `id`, `title`, `description`, `file`.
- Ứng dụng đã đáp ứng 100% yêu cầu đề bài.
