
#  Phân tích bài toán: Access Token bị lộ – Hậu quả và rủi ro bảo mật

---

## 1. Bối cảnh hệ thống

Hệ thống sử dụng JSON Web Token (JWT) để xác thực người dùng trong ứng dụng giao dịch chứng khoán. Đây là hệ thống yêu cầu mức độ bảo mật cao vì liên quan trực tiếp đến tài sản và các giao dịch tài chính.

Trong quá trình triển khai, hệ thống tồn tại hai sai sót nghiêm trọng liên quan đến cơ chế tạo và quản lý Access Token.

---

## 2. Phân tích đoạn code hiện tại

Class `InsecureTokenService` thực hiện:

* Tạo JWT bằng thuật toán HS256
* Ký token bằng secret key nội bộ
* Gán thời gian hết hạn cho token

Tuy nhiên, thiết kế hiện tại tồn tại lỗ hổng bảo mật nghiêm trọng.

---

## 3. Lỗ hổng bảo mật 1: Hardcoded Secret Key

###  Hiện trạng

Secret key được khai báo trực tiếp trong mã nguồn:

```java id="s3k1"
private static final String HARDCODED_SECRET_KEY = "...";
```

###  Vấn đề

* Secret key nằm trong source code
* Có thể bị lộ qua:

    * Git repository public/private bị leak
    * Decompile file `.jar`
    * Truy cập trái phép vào codebase nội bộ

###  Hậu quả

Nếu attacker có secret key:

* Có thể tự tạo JWT hợp lệ
* Giả mạo bất kỳ user nào (kể cả admin)
* Hoàn toàn bypass authentication system

 Đây là lỗ hổng mức **critical (toàn quyền hệ thống)**

---

## 4. Lỗ hổng bảo mật 2: Access Token sống quá lâu

###  Hiện trạng

```java id="s3k2"
private static final long ACCESS_TOKEN_EXPIRATION_DAYS = 30;
```

###  Vấn đề

* Token có thời gian sống lên tới 30 ngày
* Không có cơ chế revoke tức thời (JWT stateless)

###  Hậu quả

Nếu token bị đánh cắp:

* Attacker có thể sử dụng liên tục trong 30 ngày
* Không cần đăng nhập lại
* Hệ thống không thể phát hiện hoặc thu hồi ngay lập tức

 Điều này làm tăng “cửa sổ tấn công” (attack window) rất lớn

---

## 5. Tổng hợp mức độ rủi ro

| Vấn đề               | Mức độ      | Hậu quả                          |
| -------------------- | ----------- | -------------------------------- |
| Hardcoded secret key |  Critical | Tạo token giả mạo toàn hệ thống  |
| Token sống 30 ngày   |  High     | Lạm dụng token dài hạn khi bị lộ |

---

## 6. Kết luận

Hệ thống đang gặp vấn đề nghiêm trọng về bảo mật JWT, bao gồm việc lộ secret key do hardcode trong mã nguồn và thời gian sống Access Token quá dài.

Hai lỗi này kết hợp với nhau tạo ra nguy cơ rất lớn: kẻ tấn công có thể tạo token giả mạo và sử dụng trong thời gian dài mà không bị phát hiện.

 Cần bắt buộc:

* Di chuyển secret key ra khỏi source code (environment variable hoặc vault)
* Rút ngắn thời gian sống Access Token xuống mức an toàn (15 phút hoặc thấp hơn)

