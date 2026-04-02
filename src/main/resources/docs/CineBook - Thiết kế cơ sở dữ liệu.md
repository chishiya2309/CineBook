# CineBook — Thiết kế Cơ sở dữ liệu

> **Database**: PostgreSQL | **ORM**: Spring Data JPA / Hibernate
> **Nguyên tắc**: Normalize chuẩn 3NF, index theo query pattern, constraint bảo vệ data integrity.

---

## 1. Sơ đồ ERD (Entity Relationship Diagram)

```mermaid
erDiagram
    roles ||--o{ users : "has"
    users ||--o{ bookings : "places"
    users ||--o{ notifications : "receives"
    users ||--o{ refresh_tokens : "owns"
    users ||--o{ password_reset_tokens : "requests"

    screen_rooms ||--o{ seats : "contains"
    screen_rooms ||--o{ showtimes : "hosts"
    seat_types ||--o{ seats : "categorizes"

    movies ||--o{ showtimes : "scheduled_in"
    movies }o--o{ genres : "movie_genres"

    showtimes ||--o{ bookings : "booked_for"
    bookings ||--o{ booking_seats : "includes"
    bookings ||--o{ payments : "paid_by"
    seats ||--o{ booking_seats : "reserved_in"

    roles {
        bigint id PK
        varchar code UK "CUSTOMER, STAFF, ADMIN"
        varchar name
    }

    users {
        bigint id PK
        varchar email UK
        varchar password "nullable (OAuth2)"
        varchar full_name
        varchar phone
        date date_of_birth
        varchar avatar_url
        varchar provider "LOCAL | GOOGLE"
        varchar provider_id "Google sub ID"
        bigint role_id FK
        boolean is_active "default TRUE"
        boolean email_verified "default FALSE"
        timestamp created_at
        timestamp updated_at
    }

    screen_rooms {
        bigint id PK
        varchar name "Phong 1, Phong 2"
        varchar room_type "2D | 3D"
        int total_seats
        int total_rows
        int seats_per_row
        boolean is_active "default TRUE"
        timestamp created_at
        timestamp updated_at
    }

    seat_types {
        bigint id PK
        varchar name UK "Standard | VIP"
        decimal base_price "Gia goc theo loai ghe"
        varchar color_code "Hex color for UI"
        timestamp created_at
        timestamp updated_at
    }

    seats {
        bigint id PK
        bigint screen_room_id FK
        bigint seat_type_id FK
        char row_name "A, B, C..."
        int seat_number "1, 2, 3..."
        varchar label "A1, A2, B3..."
        boolean is_active "default TRUE"
    }

    genres {
        bigint id PK
        varchar name UK "Hanh dong, Kinh di..."
    }

    movies {
        bigint id PK
        varchar title
        text description
        int duration_minutes
        varchar director
        varchar cast_members
        date release_date
        varchar poster_url
        varchar trailer_url
        varchar status "SHOWING | COMING_SOON | HIDDEN"
        timestamp created_at
        timestamp updated_at
    }

    showtimes {
        bigint id PK
        bigint movie_id FK
        bigint screen_room_id FK
        timestamp start_time
        timestamp end_time
        decimal surcharge "Phu thu cuoi tuan, le..."
        varchar status "SCHEDULED | CANCELLED"
        timestamp created_at
        timestamp updated_at
    }

    bookings {
        bigint id PK
        varchar booking_code UK "Ma dat ve (QR)"
        bigint user_id FK "Khach hang"
        bigint staff_id FK "Staff dat ho (nullable)"
        bigint showtime_id FK
        decimal total_amount
        varchar status "PENDING | CONFIRMED | CANCELLED | USED"
        varchar booking_type "ONLINE | COUNTER"
        timestamp expires_at "PENDING + 15 min"
        int version "Optimistic Lock"
        timestamp created_at
        timestamp updated_at
    }

    booking_seats {
        bigint id PK
        bigint booking_id FK
        bigint seat_id FK
        decimal price "Snapshot = base_price + surcharge"
    }

    payments {
        bigint id PK
        bigint booking_id FK
        varchar transaction_code UK
        decimal amount
        varchar payment_method "VNPAY | CASH"
        varchar status "PENDING | SUCCESS | FAILED | REFUNDED"
        varchar vnpay_txn_ref "VNPay order ref"
        varchar vnpay_response_code
        varchar vnpay_bank_code
        timestamp paid_at
        timestamp refunded_at
        timestamp created_at
        timestamp updated_at
    }

    notifications {
        bigint id PK
        bigint user_id FK
        varchar title
        text message
        varchar type "BOOKING_CONFIRMED | CANCELLED | REMINDER | PROMO"
        boolean is_read "default FALSE"
        bigint reference_id "ID entity lien quan"
        varchar reference_type "BOOKING | MOVIE"
        timestamp created_at
    }

    refresh_tokens {
        bigint id PK
        bigint user_id FK
        varchar token UK
        timestamp expires_at
        boolean revoked "default FALSE"
        timestamp created_at
    }

    password_reset_tokens {
        bigint id PK
        bigint user_id FK
        varchar token UK
        timestamp expires_at
        boolean used "default FALSE"
        timestamp created_at
    }
```

---

## 2. Chi tiết bảng dữ liệu

### 2.1. roles — Vai trò người dùng

| Cột  | Kiểu dữ liệu | Ràng buộc            | Mô tả                         |
|------|--------------|----------------------|-------------------------------|
| id   | BIGINT       | PK, AUTO_INCREMENT   | Khóa chính                     |
| code | VARCHAR(20)  | UNIQUE, NOT NULL     | Mã vai trò: CUSTOMER, STAFF, ADMIN |
| name | VARCHAR(50)  | NOT NULL             | Tên hiển thị                   |

> **Seed data**: 3 records (CUSTOMER, STAFF, ADMIN).

---

### 2.2. users — Người dùng

| Cột            | Kiểu dữ liệu  | Ràng buộc          | Mô tả                                     |
|----------------|---------------|--------------------|--------------------------------------------|
| id             | BIGINT        | PK, AUTO_INCREMENT | Khóa chính                                  |
| email          | VARCHAR(255)  | UNIQUE, NOT NULL   | Email đăng nhập                             |
| password       | VARCHAR(255)  | NULLABLE           | Mật khẩu BCrypt. NULL nếu đăng ký OAuth2    |
| full_name      | VARCHAR(100)  | NOT NULL           | Họ tên                                      |
| phone          | VARCHAR(20)   | NULLABLE           | Số điện thoại                               |
| date_of_birth  | DATE          | NULLABLE           | Ngày sinh                                   |
| avatar_url     | VARCHAR(500)  | NULLABLE           | URL ảnh đại diện                            |
| provider       | VARCHAR(20)   | NOT NULL, DEFAULT 'LOCAL' | Nguồn đăng ký: LOCAL hoặc GOOGLE    |
| provider_id    | VARCHAR(255)  | NULLABLE           | ID từ Google OAuth2 (sub claim)              |
| role_id        | BIGINT        | FK → roles(id), NOT NULL | Vai trò                              |
| is_active      | BOOLEAN       | NOT NULL, DEFAULT TRUE | Trạng thái hoạt động                    |
| email_verified | BOOLEAN       | NOT NULL, DEFAULT FALSE | Email đã xác thực chưa                 |
| created_at     | TIMESTAMP     | NOT NULL, DEFAULT NOW() | Thời gian tạo                          |
| updated_at     | TIMESTAMP     | NOT NULL, DEFAULT NOW() | Thời gian cập nhật                     |

> **Business Rule**: Khi `provider = GOOGLE`, `password` có thể NULL. Khi `provider = LOCAL`, `password` bắt buộc.

---

### 2.3. screen_rooms — Phòng chiếu

| Cột           | Kiểu dữ liệu | Ràng buộc          | Mô tả                        |
|---------------|--------------|--------------------|------------------------------ |
| id            | BIGINT       | PK, AUTO_INCREMENT | Khóa chính                     |
| name          | VARCHAR(50)  | UNIQUE, NOT NULL   | Tên phòng: "Phòng 1"          |
| room_type     | VARCHAR(10)  | NOT NULL           | Loại: 2D, 3D                  |
| total_seats   | INT          | NOT NULL, CHECK > 0 | Tổng số ghế                   |
| total_rows    | INT          | NOT NULL, CHECK > 0 | Số hàng ghế                   |
| seats_per_row | INT          | NOT NULL, CHECK > 0 | Số ghế mỗi hàng               |
| is_active     | BOOLEAN      | NOT NULL, DEFAULT TRUE | Đang hoạt động              |
| created_at    | TIMESTAMP    | NOT NULL           |                               |
| updated_at    | TIMESTAMP    | NOT NULL           |                               |

---

### 2.4. seat_types — Loại ghế

| Cột        | Kiểu dữ liệu | Ràng buộc          | Mô tả                        |
|------------|--------------|--------------------|------------------------------ |
| id         | BIGINT       | PK, AUTO_INCREMENT | Khóa chính                     |
| name       | VARCHAR(30)  | UNIQUE, NOT NULL   | Standard, VIP                  |
| base_price | DECIMAL(12,0)| NOT NULL, CHECK ≥ 0 | Giá gốc theo loại ghế (VND)   |
| color_code | VARCHAR(7)   | NULLABLE           | Mã màu hex cho UI (#3B82F6)   |
| created_at | TIMESTAMP    | NOT NULL           |                               |
| updated_at | TIMESTAMP    | NOT NULL           |                               |

> **Ví dụ**: Standard = 65.000đ, VIP = 95.000đ

---

### 2.5. seats — Ghế ngồi (cố định theo phòng)

| Cột            | Kiểu dữ liệu | Ràng buộc                                  | Mô tả              |
|----------------|--------------|--------------------------------------------|--------------------|
| id             | BIGINT       | PK, AUTO_INCREMENT                         | Khóa chính          |
| screen_room_id | BIGINT       | FK → screen_rooms(id), NOT NULL             | Thuộc phòng chiếu   |
| seat_type_id   | BIGINT       | FK → seat_types(id), NOT NULL               | Loại ghế            |
| row_name       | CHAR(1)      | NOT NULL                                    | Hàng: A, B, C...   |
| seat_number    | INT          | NOT NULL, CHECK > 0                         | Số ghế: 1, 2, 3... |
| label          | VARCHAR(5)   | NOT NULL                                    | Nhãn: A1, A2, B3   |
| is_active      | BOOLEAN      | NOT NULL, DEFAULT TRUE                      | Ghế còn sử dụng    |

> **UNIQUE**: `(screen_room_id, row_name, seat_number)` — Không trùng ghế trong cùng phòng.

---

### 2.6. genres — Thể loại phim

| Cột  | Kiểu dữ liệu | Ràng buộc          | Mô tả                           |
|------|--------------|--------------------|---------------------------------|
| id   | BIGINT       | PK, AUTO_INCREMENT | Khóa chính                       |
| name | VARCHAR(50)  | UNIQUE, NOT NULL   | Hành động, Kinh dị, Hài, Tình cảm |

---

### 2.7. movies — Phim

| Cột              | Kiểu dữ liệu  | Ràng buộc          | Mô tả                          |
|------------------|---------------|--------------------|---------------------------------|
| id               | BIGINT        | PK, AUTO_INCREMENT | Khóa chính                       |
| title            | VARCHAR(255)  | NOT NULL           | Tên phim                         |
| description      | TEXT          | NULLABLE           | Mô tả nội dung                   |
| duration_minutes | INT           | NOT NULL, CHECK > 0 | Thời lượng (phút)               |
| director         | VARCHAR(100)  | NULLABLE           | Đạo diễn                         |
| cast_members     | VARCHAR(500)  | NULLABLE           | Diễn viên                        |
| release_date     | DATE          | NOT NULL           | Ngày khởi chiếu                   |
| poster_url       | VARCHAR(500)  | NULLABLE           | URL poster                        |
| trailer_url      | VARCHAR(500)  | NULLABLE           | URL trailer (YouTube)            |
| status           | VARCHAR(20)   | NOT NULL, DEFAULT 'COMING_SOON' | SHOWING, COMING_SOON, HIDDEN |
| created_at       | TIMESTAMP     | NOT NULL           |                                 |
| updated_at       | TIMESTAMP     | NOT NULL           |                                 |

---

### 2.8. movie_genres — Phim ↔ Thể loại (N-N)

| Cột      | Kiểu dữ liệu | Ràng buộc                    | Mô tả    |
|----------|--------------|------------------------------|----------|
| movie_id | BIGINT       | FK → movies(id), NOT NULL    | Phim     |
| genre_id | BIGINT       | FK → genres(id), NOT NULL    | Thể loại |

> **PK**: `(movie_id, genre_id)` — Composite primary key.

---

### 2.9. showtimes — Suất chiếu

| Cột            | Kiểu dữ liệu  | Ràng buộc                          | Mô tả                           |
|----------------|---------------|------------------------------------|---------------------------------|
| id             | BIGINT        | PK, AUTO_INCREMENT                 | Khóa chính                       |
| movie_id       | BIGINT        | FK → movies(id), NOT NULL           | Phim chiếu                       |
| screen_room_id | BIGINT        | FK → screen_rooms(id), NOT NULL     | Phòng chiếu                      |
| start_time     | TIMESTAMP     | NOT NULL                            | Giờ bắt đầu                      |
| end_time       | TIMESTAMP     | NOT NULL                            | Giờ kết thúc (start + duration)  |
| surcharge      | DECIMAL(12,0) | NOT NULL, DEFAULT 0                 | Phụ thu (cuối tuần, lễ...)       |
| status         | VARCHAR(20)   | NOT NULL, DEFAULT 'SCHEDULED'       | SCHEDULED, CANCELLED             |
| created_at     | TIMESTAMP     | NOT NULL                            |                                 |
| updated_at     | TIMESTAMP     | NOT NULL                            |                                 |

> **CHECK**: `end_time > start_time`
> **Business Rule**: Không cho phép 2 suất chiếu trùng thời gian trong cùng phòng (validate ở Service layer).

> **Công thức giá vé**: `final_price = seat_types.base_price + showtimes.surcharge`

---

### 2.10. bookings — Đơn đặt vé

| Cột          | Kiểu dữ liệu  | Ràng buộc                        | Mô tả                                    |
|--------------|---------------|----------------------------------|------------------------------------------|
| id           | BIGINT        | PK, AUTO_INCREMENT               | Khóa chính                                |
| booking_code | VARCHAR(20)   | UNIQUE, NOT NULL                  | Mã đặt vé duy nhất (dùng cho QR code)     |
| user_id      | BIGINT        | FK → users(id), NULLABLE          | Khách hàng (NULL nếu khách vãng lai counter) |
| staff_id     | BIGINT        | FK → users(id), NULLABLE          | Staff đặt hộ (NULL nếu online)             |
| showtime_id  | BIGINT        | FK → showtimes(id), NOT NULL      | Suất chiếu                                |
| total_amount | DECIMAL(12,0) | NOT NULL, CHECK ≥ 0               | Tổng tiền                                 |
| status       | VARCHAR(20)   | NOT NULL, DEFAULT 'PENDING'       | PENDING, CONFIRMED, CANCELLED, USED       |
| booking_type | VARCHAR(10)   | NOT NULL                          | ONLINE, COUNTER                           |
| expires_at   | TIMESTAMP     | NULLABLE                          | Thời hạn giữ chỗ (created_at + 15 min)    |
| version      | INT           | NOT NULL, DEFAULT 0               | `@Version` — Optimistic Lock             |
| created_at   | TIMESTAMP     | NOT NULL                          |                                          |
| updated_at   | TIMESTAMP     | NOT NULL                          |                                          |

> **Trạng thái flow**: `PENDING` → `CONFIRMED` (sau thanh toán) → `USED` (sau khi xem) hoặc `CANCELLED` (hủy vé).
> **@Scheduled**: Quét `status = PENDING AND expires_at < NOW()` → chuyển sang `CANCELLED`.

---

### 2.11. booking_seats — Chi tiết ghế trong đơn đặt vé

| Cột        | Kiểu dữ liệu  | Ràng buộc                            | Mô tả                                |
|------------|---------------|--------------------------------------|--------------------------------------|
| id         | BIGINT        | PK, AUTO_INCREMENT                   | Khóa chính                            |
| booking_id | BIGINT        | FK → bookings(id), ON DELETE CASCADE  | Đơn đặt vé                            |
| seat_id    | BIGINT        | FK → seats(id), NOT NULL              | Ghế                                   |
| price      | DECIMAL(12,0) | NOT NULL, CHECK ≥ 0                   | Giá snapshot = base_price + surcharge |

> **Chống Double Booking**: Khi đặt vé, Service sử dụng `SELECT ... FOR UPDATE` trên các ghế cần đặt để Pessimistic Lock. Trước khi insert, kiểm tra không tồn tại booking_seats nào cho cùng (seat_id, showtime) ở trạng thái PENDING/CONFIRMED.

---

### 2.12. payments — Giao dịch thanh toán

| Cột                 | Kiểu dữ liệu  | Ràng buộc                         | Mô tả                            |
|---------------------|---------------|-----------------------------------|----------------------------------|
| id                  | BIGINT        | PK, AUTO_INCREMENT                | Khóa chính                        |
| booking_id          | BIGINT        | FK → bookings(id), NOT NULL        | Đơn đặt vé                        |
| transaction_code    | VARCHAR(50)   | UNIQUE, NOT NULL                   | Mã giao dịch nội bộ               |
| amount              | DECIMAL(12,0) | NOT NULL, CHECK > 0                | Số tiền                           |
| payment_method      | VARCHAR(20)   | NOT NULL                           | VNPAY, CASH                       |
| status              | VARCHAR(20)   | NOT NULL, DEFAULT 'PENDING'        | PENDING, SUCCESS, FAILED, REFUNDED |
| vnpay_txn_ref       | VARCHAR(50)   | NULLABLE                           | VNPay order reference              |
| vnpay_response_code | VARCHAR(10)   | NULLABLE                           | VNPay response code (00 = success) |
| vnpay_bank_code     | VARCHAR(20)   | NULLABLE                           | Mã ngân hàng                       |
| paid_at             | TIMESTAMP     | NULLABLE                           | Thời gian thanh toán thành công     |
| refunded_at         | TIMESTAMP     | NULLABLE                           | Thời gian hoàn tiền                 |
| created_at          | TIMESTAMP     | NOT NULL                           |                                    |
| updated_at          | TIMESTAMP     | NOT NULL                           |                                    |

---

### 2.13. notifications — Thông báo

| Cột            | Kiểu dữ liệu | Ràng buộc                      | Mô tả                            |
|----------------|--------------|--------------------------------|----------------------------------|
| id             | BIGINT       | PK, AUTO_INCREMENT             | Khóa chính                        |
| user_id        | BIGINT       | FK → users(id), NOT NULL        | Người nhận                         |
| title          | VARCHAR(200) | NOT NULL                        | Tiêu đề thông báo                  |
| message        | TEXT         | NOT NULL                        | Nội dung                           |
| type           | VARCHAR(30)  | NOT NULL                        | BOOKING_CONFIRMED, BOOKING_CANCELLED, SHOWTIME_REMINDER, PROMOTION |
| is_read        | BOOLEAN      | NOT NULL, DEFAULT FALSE          | Đã đọc                            |
| reference_id   | BIGINT       | NULLABLE                        | ID entity liên quan                 |
| reference_type | VARCHAR(20)  | NULLABLE                        | BOOKING, MOVIE                     |
| created_at     | TIMESTAMP    | NOT NULL                        |                                    |

---

### 2.14. refresh_tokens — JWT Refresh Token

| Cột        | Kiểu dữ liệu | Ràng buộc                      | Mô tả               |
|------------|--------------|--------------------------------|---------------------|
| id         | BIGINT       | PK, AUTO_INCREMENT             | Khóa chính            |
| user_id    | BIGINT       | FK → users(id), NOT NULL        | Chủ sở hữu token     |
| token      | VARCHAR(500) | UNIQUE, NOT NULL                | Refresh token value  |
| expires_at | TIMESTAMP    | NOT NULL                        | Thời hạn              |
| revoked    | BOOLEAN      | NOT NULL, DEFAULT FALSE          | Đã thu hồi           |
| created_at | TIMESTAMP    | NOT NULL                        |                     |

---

### 2.15. password_reset_tokens — Token đặt lại mật khẩu

| Cột        | Kiểu dữ liệu | Ràng buộc                      | Mô tả               |
|------------|--------------|--------------------------------|---------------------|
| id         | BIGINT       | PK, AUTO_INCREMENT             | Khóa chính            |
| user_id    | BIGINT       | FK → users(id), NOT NULL        | Người yêu cầu        |
| token      | VARCHAR(255) | UNIQUE, NOT NULL                | Token reset          |
| expires_at | TIMESTAMP    | NOT NULL                        | Hết hạn sau 30 phút  |
| used       | BOOLEAN      | NOT NULL, DEFAULT FALSE          | Đã sử dụng           |
| created_at | TIMESTAMP    | NOT NULL                        |                     |

---

## 3. Indexing Strategy

Indexes thiết kế theo **query patterns** thực tế của hệ thống:

| Bảng             | Index                                          | Loại     | Lý do (Query Pattern)                                     |
|------------------|-------------------------------------------------|----------|------------------------------------------------------------|
| users            | `idx_users_email`                               | UNIQUE   | Đăng nhập bằng email                                        |
| users            | `idx_users_provider_provider_id`                | B-tree   | Tìm user theo OAuth2 provider                               |
| users            | `idx_users_role_id`                             | B-tree   | Lọc user theo vai trò (Admin module)                        |
| seats            | `idx_seats_screen_room_id`                      | B-tree   | Lấy tất cả ghế của 1 phòng                                  |
| movies           | `idx_movies_status`                             | B-tree   | Lọc phim đang chiếu / sắp chiếu                             |
| movies           | `idx_movies_title`                              | B-tree   | Tìm kiếm phim theo tên                                      |
| movies           | `idx_movies_release_date`                       | B-tree   | Sắp xếp phim theo ngày khởi chiếu                           |
| showtimes        | `idx_showtimes_movie_id_start_time`             | Composite| Xem lịch chiếu theo phim, sắp xếp theo giờ                  |
| showtimes        | `idx_showtimes_screen_room_id_start_time`       | Composite| Kiểm tra trùng lịch phòng chiếu                             |
| showtimes        | `idx_showtimes_start_time`                      | B-tree   | Xem lịch chiếu theo ngày                                    |
| bookings         | `idx_bookings_user_id_created_at`               | Composite| Xem lịch sử đặt vé của user, sắp xếp mới nhất              |
| bookings         | `idx_bookings_showtime_id_status`               | Composite| Kiểm tra ghế đã đặt cho 1 suất chiếu (PENDING/CONFIRMED)   |
| bookings         | `idx_bookings_status_expires_at`                | Composite| **@Scheduled**: quét đơn PENDING hết hạn                    |
| booking_seats    | `idx_booking_seats_seat_id`                     | B-tree   | Kiểm tra ghế đã được đặt chưa                                |
| booking_seats    | `idx_booking_seats_booking_id`                  | B-tree   | Lấy danh sách ghế trong 1 đơn                                |
| payments         | `idx_payments_booking_id`                       | B-tree   | Xem payment của 1 booking                                    |
| payments         | `idx_payments_vnpay_txn_ref`                    | B-tree   | VNPay callback tìm giao dịch theo txn_ref                   |
| notifications    | `idx_notifications_user_id_is_read_created_at`  | Composite| Lấy thông báo chưa đọc, mới nhất                           |
| refresh_tokens   | `idx_refresh_tokens_token`                      | UNIQUE   | Validate refresh token                                       |

---

## 4. Concurrency — Chống Double Booking

### Luồng xử lý đặt vé (Pessimistic Lock):

```
1. BEGIN TRANSACTION

2. SELECT s.* FROM seats s
   WHERE s.id IN (:seatIds) AND s.screen_room_id = :roomId
   FOR UPDATE                          ← Pessimistic Lock: khóa các row ghế

3. SELECT bs.seat_id FROM booking_seats bs
   JOIN bookings b ON bs.booking_id = b.id
   WHERE b.showtime_id = :showtimeId
     AND b.status IN ('PENDING', 'CONFIRMED')
     AND bs.seat_id IN (:seatIds)      ← Kiểm tra ghế đã đặt chưa

4. IF có ghế đã đặt → ROLLBACK, throw SeatAlreadyBookedException

5. INSERT INTO bookings (...) VALUES (...)
   INSERT INTO booking_seats (...) VALUES (...)

6. COMMIT
```

> **Tại sao Pessimistic Lock?** Vì booking là write-heavy trên cùng resource (ghế), optimistic lock sẽ gây nhiều retry. Pessimistic lock đảm bảo serialize access, phù hợp hơn cho use case này.

---

## 5. Booking Status Flow

```mermaid
stateDiagram-v2
    [*] --> PENDING : Khách chọn ghế
    PENDING --> CONFIRMED : Thanh toán thành công
    PENDING --> CANCELLED : Hết 15 phút không thanh toán (@Scheduled)
    PENDING --> CANCELLED : Khách tự hủy
    CONFIRMED --> USED : Check-in xem phim
    CONFIRMED --> CANCELLED : Hủy vé (trước 2h)
    CANCELLED --> [*]
    USED --> [*]
```

---

## 6. Payment Status Flow

```mermaid
stateDiagram-v2
    [*] --> PENDING : Tạo giao dịch
    PENDING --> SUCCESS : VNPay callback (00) / Staff xác nhận CASH
    PENDING --> FAILED : VNPay callback (lỗi) / Hết hạn
    SUCCESS --> REFUNDED : Admin duyệt hoàn tiền
    FAILED --> [*]
    REFUNDED --> [*]
    SUCCESS --> [*]
```

---

## 7. Tổng kết

| Tiêu chí              | Giá trị                                     |
|------------------------|---------------------------------------------|
| Tổng số bảng           | **15 bảng**                                  |
| Database               | PostgreSQL                                   |
| Normalization          | 3NF                                          |
| Concurrency Control    | Pessimistic Lock (`SELECT FOR UPDATE`)       |
| Optimistic Lock        | `@Version` trên `bookings` (backup)          |
| Giá vé                 | `seat_types.base_price + showtimes.surcharge` |
| Ghế ngồi               | Cố định theo phòng chiếu                      |
| Mô hình rạp            | 1 rạp, nhiều phòng chiếu                      |
