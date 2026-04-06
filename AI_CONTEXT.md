# PROJECT: NoteApp

## Purpose
Ứng dụng Note cho admin quản lý sản phẩm:
- Thêm, sửa, xóa (Admin)
- Upload file/hình ảnh lên Firebase Storage
- Phân quyền User/Admin (dựa trên Firestore)

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Architecture:** Clean Architecture + MVVM
- **Backend:** Firebase (Auth, Firestore, Storage)
- **Image Loading:** Coil

---

## Folder Structure & Responsibilities
`com.example.noteapp`

- **data/model**: `Note.kt` (id, title, description, file), `User.kt` (uid, email, role)
- **data/repository**: Implementations of repositories (Firebase logic)
- **domain/repository**: Interfaces for repositories (Abstraction layer)
- **presentation/auth**: `LoginScreen`, `AuthViewModel`
- **presentation/note_list**: `NoteListScreen`, `NoteListViewModel`
- **presentation/note_manage**: `NoteManageScreen`, `NoteManageViewModel` (Admin CRUD)
- **presentation/components**: Reusable UI (`NoteItem`, `CustomTextField`, `LoadingDialog`)
- **presentation/navigation**: `NavGraph`, `Screen` (Route definitions)
- **utils**: `Constants` (collection names), `Resource` (UI state wrapper)

---

## Current Progress
- [x] Project Structure Setup
- [x] Firebase Connection & Setup
- [x] Base Components & Navigation
- [x] Auth Implementation (Login + Role check)
- [x] Note CRUD Implementation
- [x] File Upload (Firebase Storage)
- [ ] Role-based UI restriction refinement (Testing & Finalizing)

---

## Rules (IMPORTANT FOR AI)
1. **Fields Restriction:** Tuyệt đối không thêm trường thừa vào `Note.kt`. Chỉ dùng: `id`, `title`, `description`, `file`.
2. **Data Flow:** ViewModel -> Interface -> Repository -> Firebase.
3. **UI State:** Luôn sử dụng `Resource<T>` để quản lý Loading/Success/Error.
4. **Naming:** Tuân thủ camelCase cho biến/hàm và PascalCase cho Composable/Class.

---

## Known Decisions
- Firestore Collections: `notes`, `users`
- Storage Path: `files/{timestamp}`
- Admin Check: `User.role == "admin"`
- Navigation: Sử dụng `composable` với tham số `noteId` nullable cho màn hình Manage.
