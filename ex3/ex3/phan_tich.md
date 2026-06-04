# Phân tích bài 3: Tối ưu hóa quy trình Refresh Token

## 1. Vấn đề hiện tại

Hệ thống hiện tại chỉ xóa một Refresh Token cụ thể khi người dùng đăng xuất. Cách làm này chưa đủ an toàn trong trường hợp người dùng đăng nhập trên nhiều thiết bị.

Ví dụ: người dùng đăng nhập trên điện thoại, laptop và máy tính bảng. Khi người dùng đăng xuất khỏi điện thoại, hệ thống chỉ xóa Refresh Token của điện thoại. Các thiết bị còn lại vẫn tiếp tục hoạt động.

Điều này gây rủi ro nếu thiết bị cũ bị mất, bị đánh cắp hoặc người dùng muốn đăng xuất toàn bộ phiên làm việc.

## 2. Hạn chế của cơ chế cũ

- Không phân biệt được Refresh Token thuộc thiết bị nào.
- Không hỗ trợ đăng xuất tất cả thiết bị.
- Không có cơ chế xóa Refresh Token đã hết hạn.
- Dữ liệu token cũ bị tích tụ trong database.
- Nếu Refresh Token bị lộ, kẻ tấn công có thể tiếp tục dùng token đó cho đến khi hết hạn.

## 3. Giải pháp cải tiến

Cần bổ sung trường deviceId vào RefreshToken entity.

deviceId giúp hệ thống xác định Refresh Token được tạo từ thiết bị hoặc phiên làm việc nào.

Khi đăng nhập, hệ thống tạo Refresh Token kèm deviceId. deviceId có thể lấy từ header request hoặc tự sinh bằng UUID.

## 4. Cơ chế logout thiết bị hiện tại

Endpoint:

POST /api/auth/logout

Request body gồm:

- userId
- deviceId

Hệ thống sẽ xóa Refresh Token theo userId và deviceId.

Điều này giúp người dùng chỉ đăng xuất khỏi thiết bị hiện tại, không ảnh hưởng các thiết bị khác.

## 5. Cơ chế logout tất cả thiết bị

Endpoint:

POST /api/auth/logoutAllDevices?userId=1

Hệ thống sẽ xóa toàn bộ Refresh Token thuộc userId đó.

Cơ chế này hữu ích khi người dùng nghi ngờ tài khoản bị lộ, bị mất thiết bị hoặc muốn đăng xuất toàn bộ phiên.

## 6. Cơ chế dọn dẹp Refresh Token hết hạn

Service bổ sung phương thức:

cleanExpiredRefreshTokens()

Logic:

- Lấy thời gian hiện tại bằng Instant.now()
- Xóa toàn bộ Refresh Token có expiryDate nhỏ hơn thời gian hiện tại
- Có thể gọi thủ công hoặc tích hợp @Scheduled trong thực tế

Ví dụ:

refreshTokenRepository.deleteByExpiryDateBefore(Instant.now());

## 7. Vai trò của @Transactional

Các thao tác xóa nhiều bản ghi như:

- deleteByUserId
- deleteByUserIdAndDeviceId
- deleteByExpiryDateBefore

nên dùng @Transactional để đảm bảo dữ liệu được cập nhật toàn vẹn.

## 8. Kết luận

Việc bổ sung deviceId giúp hệ thống quản lý Refresh Token chính xác hơn theo từng thiết bị. Người dùng có thể đăng xuất thiết bị hiện tại hoặc đăng xuất toàn bộ thiết bị. Đồng thời, cơ chế dọn dẹp token hết hạn giúp database gọn hơn và giảm rủi ro bảo mật.