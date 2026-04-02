HỆ THỐNG ĐẶT VÉ XEM PHIM TRỰC TUYẾN

CINEBOOK

# Mục đích tài liệu

Tài liệu này cung cấp một cái nhìn tổng quan về hệ thống đặt vé xem phim trực tuyến CineBook, bằng việc mô tả các yêu cầu chức năng, phi chức năng và các yêu cầu liên quan đến hệ thống. Tài liệu phục vụ làm cơ sở cho việc thiết kế, phát triển và kiểm thử hệ thống.

# Mô tả sơ bộ

Trong bối cảnh ngành giải trí số phát triển mạnh mẽ, nhu cầu đặt vé xem phim trực tuyến ngày càng tăng cao. Người dùng mong muốn có thể chọn phim, chọn suất chiếu, chọn ghế ngồi và thanh toán mọi lúc mọi nơi mà không cần xếp hàng tại quầy. Tuy nhiên, việc đặt vé trực tuyến đặt ra nhiều thách thức kỹ thuật quan trọng: xử lý đồng thời khi nhiều người cùng chọn một ghế (Double Booking), đảm bảo tính nhất quán dữ liệu trong quá trình thanh toán, và cung cấp trải nghiệm mượt mà theo thời gian thực.

CineBook được xây dựng nhằm giải quyết các thách thức trên, cung cấp một hệ thống đặt vé xem phim hoàn chỉnh với các tính năng: quản lý phim và suất chiếu, đặt vé với cơ chế giữ chỗ tạm thời, thanh toán trực tuyến qua VNPay, thông báo real-time qua WebSocket, và tự động hủy đơn chưa thanh toán. Hệ thống tập trung thể hiện các kỹ năng backend cốt lõi: xử lý đồng thời (Concurrency), xử lý bất đồng bộ (Asynchronous Processing), và lập lịch tự động (Task Scheduling).

# Đối tượng sử dụng hệ thống

| Mã đối tượng | Tên                       | Mô tả                                                                                                                                                                                                       |
| ------------ | ------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| US-01        | Customer (Khách hàng)     | Là đối tượng mặc định khi đăng ký tài khoản. Có thể tìm kiếm phim, đặt vé trực tuyến, thanh toán qua VNPay, xem lịch sử đặt vé và nhận thông báo.                                                           |
| US-02        | Staff (Nhân viên quầy vé) | Là đối tượng được tạo bởi Admin. Có thể hỗ trợ bán vé tại quầy, tra cứu thông tin đặt vé, xác nhận thanh toán tiền mặt và hỗ trợ hủy vé cho khách hàng.                                                     |
| US-03        | Admin (Quản trị viên)     | Là đối tượng gốc có toàn quyền quản lý hệ thống. Quản lý phim, suất chiếu, phòng chiếu, tài khoản người dùng, nhân viên, xem báo cáo thống kê doanh thu và xử lý hoàn tiền. Đối tượng này không thể bị xóa. |

# Mô tả chức năng

## Yêu cầu chức năng

### Phân nhóm chức năng

| Mã nhóm chức năng | Tên nhóm chức năng  | Mô tả                                                                                                                                                                                                                          |
| ----------------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| FC-01             | User Module         | Quản lý tất cả thông tin người dùng từ đăng ký, đăng nhập (bao gồm OAuth2 Google), đăng xuất đến cập nhật thông tin cá nhân và đổi mật khẩu. Module cung cấp chức năng theo quyền của từng đối tượng.                          |
| FC-02             | Movie Module        | Quản lý toàn bộ thông tin phim: thêm mới, cập nhật, ẩn/xóa phim, và cung cấp chức năng xem danh sách, chi tiết, tìm kiếm và lọc phim cho người dùng.                                                                           |
| FC-03             | Showtime Module     | Quản lý suất chiếu, phòng chiếu và sơ đồ ghế ngồi. Cho phép Admin tạo, cập nhật, hủy suất chiếu và người dùng xem lịch chiếu theo phim hoặc theo ngày.                                                                         |
| FC-04             | Booking Module      | Module trung tâm của hệ thống. Xử lý toàn bộ quy trình đặt vé: chọn ghế, giữ chỗ tạm thời (15 phút), xác nhận đặt vé, hủy vé. Áp dụng cơ chế Locking để chống Double Booking và @Scheduled để tự động hủy đơn chưa thanh toán. |
| FC-05             | Payment Module      | Xử lý thanh toán trực tuyến qua cổng VNPay và thanh toán tiền mặt tại quầy. Bao gồm xác nhận thanh toán (callback), hoàn tiền và quản lý lịch sử giao dịch.                                                                    |
| FC-06             | Admin Module        | Cung cấp các chức năng quản trị hệ thống: quản lý tài khoản, quản lý nhân viên, quản lý rạp và phòng chiếu, xem dashboard thống kê doanh thu và báo cáo.                                                                       |
| FC-07             | Notification Module | Phụ trách gửi thông báo đến người dùng qua hai kênh: Email (gửi bất đồng bộ bằng @Async hoặc RabbitMQ) và Push Notification real-time qua WebSocket (STOMP).                                                                   |

### Chi tiết chức năng

| Mã nhóm | Mã chức năng | Mã đối tượng        | Tên chức năng                        | Mô tả                                                                                                                                                                               |
| ------- | ------------ | ------------------- | ------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| FC-01   | FC-01-01     | US-01               | Đăng ký tài khoản                    | Khách hàng tạo tài khoản mới bằng email, mật khẩu và họ tên. Hệ thống gửi email xác thực tài khoản.                                                                                 |
|         | FC-01-02     | US-01, US-02, US-03 | Đăng nhập                            | Đăng nhập bằng email/mật khẩu hoặc đăng nhập nhanh qua OAuth2 Google. Hệ thống trả về JWT token.                                                                                    |
|         | FC-01-03     | US-01, US-02, US-03 | Đăng xuất                            | Đăng xuất khỏi hệ thống, vô hiệu hóa JWT token hiện tại.                                                                                                                            |
|         | FC-01-04     | US-01, US-02, US-03 | Cập nhật thông tin cá nhân           | Cập nhật họ tên, số điện thoại, ngày sinh, ảnh đại diện.                                                                                                                            |
|         | FC-01-05     | US-01, US-02, US-03 | Đổi mật khẩu                         | Thay đổi mật khẩu hiện tại. Yêu cầu nhập mật khẩu cũ để xác thực.                                                                                                                   |
|         | FC-01-06     | US-01, US-02        | Quên mật khẩu                        | Gửi link đặt lại mật khẩu qua email đã đăng ký. Link có thời hạn 30 phút.                                                                                                           |
| FC-02   | FC-02-01     | US-03               | Thêm phim mới                        | Admin thêm phim với thông tin: tên phim, mô tả, thể loại, thời lượng, đạo diễn, diễn viên, ngày khởi chiếu, poster và trailer.                                                      |
|         | FC-02-02     | US-03               | Cập nhật thông tin phim              | Admin chỉnh sửa thông tin phim đã tạo.                                                                                                                                              |
|         | FC-02-03     | US-03               | Ẩn / Xóa phim                        | Admin ẩn phim khỏi danh sách hiển thị hoặc xóa phim không còn suất chiếu.                                                                                                           |
|         | FC-02-04     | US-01, US-02, US-03 | Xem danh sách phim                   | Xem danh sách phim đang chiếu và sắp chiếu, phân trang và sắp xếp theo ngày khởi chiếu.                                                                                             |
|         | FC-02-05     | US-01, US-02, US-03 | Xem chi tiết phim                    | Xem thông tin chi tiết phim bao gồm mô tả, trailer, thể loại, thời lượng, đánh giá và các suất chiếu hiện có.                                                                       |
|         | FC-02-06     | US-01, US-02        | Tìm kiếm & lọc phim                  | Tìm kiếm phim theo tên, lọc theo thể loại, trạng thái (đang chiếu / sắp chiếu) và ngày chiếu.                                                                                       |
| FC-03   | FC-03-01     | US-03               | Tạo suất chiếu                       | Admin tạo suất chiếu mới: chọn phim, phòng chiếu, ngày giờ bắt đầu, giá vé. Hệ thống kiểm tra trùng lịch phòng chiếu.                                                               |
|         | FC-03-02     | US-03               | Cập nhật suất chiếu                  | Admin cập nhật thông tin suất chiếu (giờ chiếu, giá vé). Không cho phép cập nhật nếu đã có vé được đặt.                                                                             |
|         | FC-03-03     | US-03               | Hủy suất chiếu                       | Admin hủy suất chiếu. Nếu đã có vé đặt, hệ thống tự động hoàn tiền cho khách hàng và gửi thông báo.                                                                                 |
|         | FC-03-04     | US-01, US-02, US-03 | Xem lịch chiếu                       | Xem lịch chiếu theo phim hoặc theo ngày. Hiển thị các suất chiếu còn ghế trống.                                                                                                     |
|         | FC-03-05     | US-03               | Quản lý phòng chiếu & ghế            | Admin quản lý danh sách phòng chiếu (tên, loại phòng 2D/3D, sức chứa) và cấu hình sơ đồ ghế ngồi (Standard, VIP).                                                                   |
| FC-04   | FC-04-01     | US-01               | Đặt vé trực tuyến                    | Khách hàng chọn suất chiếu, chọn ghế trên sơ đồ, xác nhận và tiến hành thanh toán. Ghế được giữ tạm 15 phút.                                                                        |
|         | FC-04-02     | US-02               | Đặt vé tại quầy                      | Staff chọn suất chiếu, chọn ghế và xác nhận thanh toán tiền mặt cho khách hàng tại quầy.                                                                                            |
|         | FC-04-03     | Hệ thống            | Giữ chỗ tạm thời                     | Khi khách chọn ghế, hệ thống khóa ghế trong 15 phút. Sử dụng Pessimistic Lock để đảm bảo không có hai người cùng chọn một ghế.                                                      |
|         | FC-04-04     | US-01, US-02, US-03 | Hủy vé đã đặt                        | Hủy vé đã đặt. Khách hàng chỉ được hủy trước giờ chiếu tối thiểu 2 giờ. Admin/Staff có thể hủy bất kỳ lúc nào.                                                                      |
|         | FC-04-05     | US-01, US-02        | Xem lịch sử đặt vé                   | Xem danh sách các vé đã đặt với trạng thái: Đang giữ chỗ, Đã thanh toán, Đã hủy, Đã xem.                                                                                            |
|         | FC-04-06     | Hệ thống            | Tự động hủy đơn chưa thanh toán      | Sử dụng @Scheduled chạy mỗi phút, tự động hủy các đơn đặt vé ở trạng thái "Đang giữ chỗ" quá 15 phút mà chưa thanh toán, trả ghế về trạng thái trống.                               |
|         | FC-04-07     | Hệ thống            | Chống đặt trùng (Double Booking)     | Sử dụng cơ chế Pessimistic Lock (SELECT FOR UPDATE) hoặc Optimistic Lock (@Version) trong Spring Data JPA để đảm bảo mỗi ghế chỉ được đặt bởi một người duy nhất tại một thời điểm. |
| FC-05   | FC-05-01     | US-01               | Thanh toán qua VNPay                 | Khách hàng thanh toán đơn đặt vé qua cổng VNPay. Hệ thống tạo URL thanh toán, redirect sang VNPay và xử lý kết quả trả về.                                                          |
|         | FC-05-02     | US-02               | Thanh toán tại quầy                  | Staff xác nhận thanh toán tiền mặt tại quầy, cập nhật trạng thái đơn hàng thành "Đã thanh toán".                                                                                    |
|         | FC-05-03     | Hệ thống            | Xác nhận thanh toán (VNPay Callback) | Hệ thống tiếp nhận callback từ VNPay (IPN URL), xác thực chữ ký số (checksum), cập nhật trạng thái thanh toán và gửi email xác nhận.                                                |
|         | FC-05-04     | US-01               | Yêu cầu hoàn tiền                    | Khách hàng gửi yêu cầu hoàn tiền khi hủy vé (trước giờ chiếu tối thiểu 2 giờ).                                                                                                      |
|         | FC-05-05     | US-03               | Xử lý hoàn tiền                      | Admin duyệt yêu cầu hoàn tiền, thực hiện hoàn tiền qua VNPay Refund API và cập nhật trạng thái giao dịch.                                                                           |
|         | FC-05-06     | US-01, US-02, US-03 | Xem lịch sử giao dịch                | Xem danh sách giao dịch với trạng thái: Chờ thanh toán, Thành công, Thất bại, Đã hoàn tiền.                                                                                         |
| FC-06   | FC-06-01     | US-03               | Quản lý tài khoản người dùng         | Admin xem, khóa, mở khóa tài khoản khách hàng. Tìm kiếm theo email, tên, trạng thái.                                                                                                |
|         | FC-06-02     | US-03               | Quản lý nhân viên                    | Admin tạo, cập nhật, vô hiệu hóa tài khoản nhân viên quầy vé.                                                                                                                       |
|         | FC-06-03     | US-03               | Dashboard thống kê                   | Hiển thị thống kê doanh thu theo ngày/tuần/tháng, phim doanh thu cao nhất, tỷ lệ lấp đầy phòng chiếu, số vé bán ra.                                                                 |
|         | FC-06-04     | US-03               | Quản lý rạp & phòng chiếu            | Admin quản lý thông tin rạp phim (tên, địa chỉ) và danh sách phòng chiếu.                                                                                                           |
|         | FC-06-05     | US-03               | Xem báo cáo đặt vé                   | Xem báo cáo chi tiết về tình hình đặt vé: số vé đặt, số vé hủy, tỷ lệ hủy, doanh thu theo suất chiếu.                                                                               |
| FC-07   | FC-07-01     | Hệ thống            | Gửi email xác nhận đặt vé            | Sau khi thanh toán thành công, gửi email xác nhận bất đồng bộ bằng @Async hoặc RabbitMQ, bao gồm mã vé (QR code), thông tin phim, suất chiếu và ghế.                                |
|         | FC-07-02     | Hệ thống            | Gửi email hủy vé / hoàn tiền         | Gửi email thông báo khi vé bị hủy hoặc hoàn tiền thành công. Xử lý bất đồng bộ qua message queue.                                                                                   |
|         | FC-07-03     | Hệ thống            | Push notification real-time          | Sử dụng WebSocket (STOMP protocol) để gửi thông báo real-time đến client: cập nhật trạng thái ghế, xác nhận thanh toán, nhắc nhở suất chiếu.                                        |
|         | FC-07-04     | Hệ thống            | Nhắc nhở suất chiếu                  | Sử dụng @Scheduled để gửi thông báo nhắc nhở khách hàng trước giờ chiếu 1 giờ qua email và push notification.                                                                       |
|         | FC-07-05     | Hệ thống            | Thông báo phim mới / khuyến mãi      | Gửi thông báo đến khách hàng khi có phim mới ra mắt hoặc chương trình khuyến mãi.                                                                                                   |

### Yêu cầu phi chức năng

- **Hiệu năng**
  - Hệ thống phải xử lý ít nhất 200 yêu cầu đồng thời mà không ảnh hưởng tốc độ phản hồi.
  - Thời gian phản hồi API trung bình không quá 500ms cho các thao tác CRUD thông thường.
  - Thời gian xử lý đặt vé (bao gồm kiểm tra ghế trống và khóa ghế) không quá 1 giây.

- **Đồng thời (Concurrency)**
  - Hệ thống phải đảm bảo không xảy ra tình trạng Double Booking: khi nhiều người cùng chọn một ghế tại cùng một thời điểm, chỉ một người được đặt thành công.
  - Sử dụng cơ chế Database Locking (Pessimistic Lock hoặc Optimistic Lock) trong Spring Data JPA.

- **Xử lý bất đồng bộ (Asynchronous)**
  - Các tác vụ không cần phản hồi ngay (gửi email, push notification) phải được xử lý bất đồng bộ bằng @Async hoặc Message Queue (RabbitMQ).
  - Luồng API chính không bị nghẽn bởi việc gửi email hay thông báo.

- **Lập lịch tự động (Scheduling)**
  - Hệ thống tự động hủy các đơn đặt vé ở trạng thái "Đang giữ chỗ" sau 15 phút không thanh toán.
  - Tự động gửi email nhắc nhở trước giờ chiếu 1 giờ.

- **Bảo mật**
  - Xác thực người dùng bằng JWT (JSON Web Token) với thời hạn access token 30 phút và refresh token 7 ngày.
  - Hỗ trợ đăng nhập qua OAuth2 Google.
  - Phân quyền theo vai trò (RBAC): Customer, Staff, Admin.
  - Mật khẩu được mã hóa bằng BCrypt.
  - API thanh toán VNPay phải xác thực chữ ký số (HMAC SHA512) để chống giả mạo.

- **Khả năng mở rộng**
  - Kiến trúc hệ thống phải cho phép tích hợp thêm các cổng thanh toán khác (Momo, ZaloPay) trong tương lai.
  - Cho phép mở rộng thêm các module mới (quản lý combo bắp nước, chương trình khách hàng thân thiết) mà không ảnh hưởng module hiện tại.

- **Khả năng bảo trì**
  - Mã nguồn tuân theo kiến trúc phân lớp rõ ràng (Controller → Service → Repository).
  - Sử dụng DTO pattern để tách biệt entity và dữ liệu trả về API.
  - Xử lý ngoại lệ tập trung bằng @ControllerAdvice.
  - Tài liệu API được tạo tự động bằng Swagger/OpenAPI.

- **Giao diện người dùng**
  - Giao diện responsive, hỗ trợ desktop và mobile.
  - Sơ đồ ghế ngồi trực quan, cập nhật real-time trạng thái ghế.
  - Hỗ trợ ngôn ngữ tiếng Việt.

# Yêu cầu tổng thể

- **Kiến trúc hệ thống**
  - Hệ thống CineBook triển khai theo kiến trúc Client-Server, phân lớp rõ ràng: Frontend (React.js), Backend (Spring Boot), Database (PostgreSQL).
  - Backend được thiết kế theo kiến trúc 3 lớp: Controller Layer → Service Layer → Repository Layer.
  - Giao tiếp giữa Frontend và Backend thông qua RESTful API, giao tiếp real-time qua WebSocket (STOMP).

- **Công nghệ Backend**
  - **Framework**: Spring Boot 3.x (Java 17+).
  - **Security**: Spring Security + JWT + OAuth2 Client (Google).
  - **ORM**: Spring Data JPA / Hibernate với hỗ trợ Pessimistic Lock và Optimistic Lock (@Version).
  - **Async**: Spring @Async hoặc RabbitMQ cho xử lý bất đồng bộ (gửi email, thông báo).
  - **Scheduling**: Spring @Scheduled cho tác vụ định kỳ (tự động hủy đơn, nhắc nhở).
  - **WebSocket**: Spring WebSocket với STOMP protocol cho push notification real-time.
  - **Validation**: Spring Validation (@Valid, @NotBlank, custom validator).
  - **API Docs**: SpringDoc OpenAPI (Swagger UI).
  - **Email**: Spring Mail (JavaMailSender) với template Thymeleaf.

- **Công nghệ Frontend**
  - Sử dụng React.js để phát triển giao diện người dùng (SPA - Single Page Application).
  - Tích hợp SockJS + STOMP.js để kết nối WebSocket.
  - Giao tiếp với Backend thông qua RESTful API (Axios/Fetch).

- **Cơ sở dữ liệu**
  - Sử dụng PostgreSQL làm cơ sở dữ liệu chính.
  - Flyway hoặc Liquibase để quản lý migration schema.
  - Đánh index trên các cột tìm kiếm thường xuyên (movie_name, showtime_date, seat_status).

- **Thanh toán**
  - Tích hợp cổng thanh toán VNPay (VNPay Sandbox cho môi trường development).
  - Hỗ trợ VNPay Payment URL, Return URL, và IPN (Instant Payment Notification) callback.
  - Xác thực giao dịch bằng HMAC SHA512 checksum.

- **Bảo mật hệ thống**
  - Mã hóa lưu lượng bằng HTTPS (SSL/TLS).
  - CORS configuration cho phép Frontend truy cập API.
  - Rate limiting trên các API nhạy cảm (đăng nhập, đặt vé).
  - Input validation và SQL injection prevention thông qua JPA Parameterized Query.

- **Triển khai**
  - Containerize ứng dụng bằng Docker (Dockerfile + docker-compose).
  - Backend triển khai trên VPS hoặc AWS EC2.
  - Frontend triển khai trên Vercel hoặc Netlify.
  - Database triển khai trên AWS RDS hoặc VPS.
  - Sử dụng Nginx làm reverse proxy và xử lý SSL termination.

- **Giám sát và Logging**
  - SLF4J + Logback cho logging ứng dụng.
  - Spring Boot Actuator cho health check và monitoring endpoints.
  - Ghi log đầy đủ cho các giao dịch thanh toán và đặt vé.

- **Gửi Email**
  - Sử dụng Spring Mail (JavaMailSender) kết hợp Thymeleaf template engine để tạo email HTML.
  - Gửi email bất đồng bộ bằng @Async (cấu hình ThreadPoolTaskExecutor) hoặc đẩy vào RabbitMQ queue.
  - Các loại email: xác thực tài khoản, xác nhận đặt vé, hủy vé, hoàn tiền, nhắc nhở suất chiếu, quên mật khẩu.

- **Thông báo Real-time**
  - Sử dụng WebSocket (STOMP over SockJS) để push notification đến client.
  - Các kênh thông báo: cập nhật trạng thái ghế real-time (/topic/showtime/{id}/seats), thông báo cá nhân (/user/queue/notifications).
  - Tích hợp Spring Security với WebSocket để xác thực kết nối.

# Yêu cầu chất lượng ứng dụng

| Yêu cầu chất lượng          | Chuẩn chất lượng tham chiếu      | Mục tiêu                                                                                                                                                                                         | Phương thức                                                                                                                          |
| --------------------------- | -------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------ |
| Độ tin cậy                  | ISO/IEC 25010 (Reliability)      | Đảm bảo hệ thống hoạt động liên tục với uptime ≥ 99.5%. Không xảy ra mất dữ liệu giao dịch khi hệ thống gặp sự cố. MTBF ≥ 500 giờ.                                                               | Kiểm tra stress testing với nhiều người dùng đồng thời đặt vé. Kiểm tra khả năng chịu lỗi khi database hoặc message queue gặp sự cố. |
| Tính chính xác và nhất quán | ISO/IEC 25012 (Data Quality)     | Dữ liệu đặt vé và giao dịch thanh toán phải đạt độ chính xác 100%. Không xảy ra Double Booking (hai người đặt cùng một ghế). Trạng thái ghế phải nhất quán giữa database và giao diện real-time. | Kiểm tra đồng thời (concurrency testing) với nhiều request cùng đặt một ghế. So sánh dữ liệu giữa đơn đặt vé và giao dịch VNPay.     |
| Khả năng sử dụng            | ISO 9241-11 (Usability)          | Giao diện đặt vé dễ sử dụng, user có thể hoàn thành flow đặt vé trong vòng 3 phút. Sơ đồ ghế trực quan, phân biệt rõ ghế trống/đã đặt/đang giữ. Usability Score ≥ 80%.                           | Kiểm tra trải nghiệm người dùng (UX testing). Thu thập phản hồi từ nhóm thử nghiệm về flow đặt vé.                                   |
| Hiệu năng                   | ISO/IEC 25010 (Performance)      | API response time ≤ 500ms cho thao tác thông thường, ≤ 1s cho thao tác đặt vé có lock. Hệ thống xử lý ≥ 200 concurrent requests. Thời gian tải trang ≤ 2s.                                       | Load testing bằng JMeter hoặc k6. Performance profiling với Spring Boot Actuator. Đo Core Web Vitals cho frontend.                   |
| Bảo mật                     | ISO/IEC 27001, OWASP Top 10      | Xác thực JWT + OAuth2 Google. Phân quyền RBAC chặt chẽ. Mã hóa mật khẩu BCrypt. Xác thực checksum VNPay bằng HMAC SHA512. Chống SQL Injection, XSS, CSRF.                                        | Kiểm tra bảo mật API (Penetration Testing). Đánh giá theo OWASP Top 10. Kiểm tra xác thực và phân quyền trên tất cả endpoint.        |
| Khả năng phục hồi           | ISO/IEC 27040 (Storage Security) | Sao lưu database định kỳ hàng ngày. RPO (Recovery Point Objective) ≤ 24 giờ. RTO (Recovery Time Objective) ≤ 2 giờ.                                                                              | Kiểm tra khôi phục dữ liệu từ bản sao lưu. Mô phỏng sự cố và đo thời gian phục hồi.                                                  |

# Điểm nhấn kỹ thuật (Technical Highlights)

Các tính năng kỹ thuật cốt lõi thể hiện năng lực Backend Developer:

| STT | Kỹ thuật                    | Vấn đề giải quyết                                                              | Giải pháp trong CineBook                                                                                                                                                  |
| --- | --------------------------- | ------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | **Concurrency Handling**    | Nhiều người cùng đặt một ghế tại cùng thời điểm (Double Booking)               | Pessimistic Lock: `@Lock(LockModeType.PESSIMISTIC_WRITE)` trên query lấy ghế. Hoặc Optimistic Lock: `@Version` trên entity Seat. Database-level: `SELECT ... FOR UPDATE`. |
| 2   | **Asynchronous Processing** | Gửi email xác nhận đặt vé làm nghẽn luồng API chính, tăng response time        | `@Async` với `ThreadPoolTaskExecutor` để gửi email trên thread riêng. Hoặc đẩy message vào RabbitMQ queue, consumer xử lý gửi email độc lập.                              |
| 3   | **Task Scheduling**         | Đơn đặt vé giữ chỗ mà không thanh toán chiếm ghế vô thời hạn                   | `@Scheduled(fixedRate = 60000)` quét database mỗi phút, hủy các booking có trạng thái PENDING và `created_at + 15 phút < now()`, trả ghế về AVAILABLE.                    |
| 4   | **VNPay Integration**       | Tích hợp cổng thanh toán thực tế                                               | Tạo VNPay Payment URL với checksum HMAC SHA512. Xử lý Return URL (redirect) và IPN URL (callback) để xác nhận giao dịch.                                                  |
| 5   | **WebSocket Real-time**     | Trạng thái ghế cần cập nhật real-time cho tất cả user đang xem cùng suất chiếu | WebSocket STOMP: Khi ghế bị chọn/hủy, broadcast message đến topic `/topic/showtime/{id}/seats` để cập nhật sơ đồ ghế cho tất cả client.                                   |
| 6   | **OAuth2 Social Login**     | Đơn giản hóa đăng ký/đăng nhập                                                 | Spring Security OAuth2 Client: Đăng nhập qua Google, tự động tạo tài khoản nếu lần đầu, liên kết với tài khoản hiện có nếu email trùng.                                   |

# Tiêu chí chấp nhận ứng dụng

- Hoàn thành tất cả yêu cầu chức năng đã mô tả với số lỗi phát sinh dưới 5%.
- Không xảy ra lỗi Double Booking khi test đồng thời tối thiểu 50 request cùng đặt một ghế.
- Flow đặt vé - thanh toán VNPay - nhận email hoạt động end-to-end hoàn chỉnh.
- Đơn chưa thanh toán tự động hủy đúng sau 15 phút.
- Email xác nhận được gửi bất đồng bộ, không ảnh hưởng response time API đặt vé.
- WebSocket push notification cập nhật trạng thái ghế real-time cho các client.
- OAuth2 Google login hoạt động chính xác, tạo/liên kết tài khoản đúng logic.
- API response time ≤ 500ms cho thao tác thông thường.
- Hệ thống triển khai thành công trên Docker.
- Tài liệu API (Swagger) đầy đủ và chính xác.
- Code tuân thủ Clean Code, có unit test coverage ≥ 70% cho Service layer.
