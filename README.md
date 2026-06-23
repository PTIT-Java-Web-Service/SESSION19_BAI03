# BT03: Tối ưu hóa quy trình Refresh Token

## Phần 1 - Phân tích logic

### Cơ chế thu hồi hiện tại
Phương thức cũ chỉ xóa 1 Refresh Token cụ thể khi logout. Khi người dùng đăng nhập trên nhiều thiết bị (điện thoại, máy tính bảng), logout trên điện thoại không ảnh hưởng đến phiên trên máy tính bảng.

### Hạn chế
1. Không thể thu hồi tất cả phiên cùng lúc.
2. Không định danh được thiết bị tạo ra token.
3. Không có cơ chế tự động dọn dẹp token hết hạn → lãng phí tài nguyên.
4. Token cũ tồn tại trong DB tiềm ẩn rủi ro bảo mật.

### Cải tiến
1. **Bổ sung deviceId**: Mỗi Refresh Token gắn với 1 deviceId duy nhất.
2. **Logout từng thiết bị**: `/api/auth/logout` với deviceId chỉ vô hiệu hóa phiên đó.
3. **Logout tất cả thiết bị**: `/api/auth/logoutAllDevices` thu hồi toàn bộ token của user.
4. **Tự động dọn dẹp**: Hàm `cleanupExpiredTokens()` xóa token hết hạn khỏi DB.

## Phần 2 - Thực thi

### RefreshToken Entity
- `id`: khóa chính
- `token`: giá trị Refresh Token
- `userId`: liên kết với người dùng
- `deviceId`: định danh thiết bị
- `expiryDate`: thời gian hết hạn (7 ngày)
- `revoked`: trạng thái thu hồi

### RefreshTokenRepository
- `revokeByUserIdAndDeviceId`: thu hồi token của 1 thiết bị
- `revokeAllByUserId`: thu hồi tất cả token của 1 user
- `deleteExpiredTokens`: xóa token hết hạn

### RefreshTokenService
- `createRefreshToken`: tạo token mới, tự động thu hồi token cũ của thiết bị đó
- `revokeByDevice`: thu hồi token của 1 thiết bị
- `revokeAllForUser`: thu hồi tất cả token của user
- `cleanupExpiredTokens`: dọn dẹp token hết hạn (gọi định kỳ)

### AuthController
- `POST /api/auth/login`: tạo Refresh Token mới
- `POST /api/auth/logout`: logout 1 thiết bị (cần deviceId)
- `POST /api/auth/logoutAllDevices`: logout tất cả thiết bị
- `POST /api/auth/refresh`: làm mới Refresh Token
