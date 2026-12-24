# Quản lý schema database

Schema hiện tại (24/12/2026) được chụp lại làm **baseline**. Lịch sử thay đổi trước thời điểm này không còn lưu. Từ đây, mọi thay đổi schema đều được ghi thành script.

## Cấu trúc thư mục

- `baseline/V1__baseline.sql`: cấu trúc 16 bảng tại thời điểm baseline (không có dữ liệu).
- `seed/roles.sql`: dữ liệu tối thiểu để app chạy (3 vai trò).
- `migrations/`: các thay đổi từ sau baseline, đặt tên `V2__mo_ta.sql`, `V3__mo_ta.sql`, ...

## Dựng DB mới từ đầu

```sql
CREATE DATABASE restaurants_management CHARACTER SET utf8mb4;
USE restaurants_management;
SOURCE baseline/V1__baseline.sql;
SOURCE seed/roles.sql;
-- sau đó chạy lần lượt các file trong migrations/ theo số thứ tự
```

## Quy tắc khi đổi schema

1. Viết script `V<số tiếp theo>__mo_ta.sql` trong `migrations/`, chạy nó vào DB.
2. Sửa entity cho khớp, rồi commit script và entity **cùng một lần**.
3. Không sửa file đã commit. Cần chỉnh thì viết thêm script mới.
4. Một script làm một việc. Nếu có backfill dữ liệu cũ thì ghi rõ trong comment đầu file.

## Khi chuyển sang Flyway

Đặt các file vào `src/main/resources/db/migration`, cấu hình `baseline-on-migrate=true` và `baseline-version=1`.