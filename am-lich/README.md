# Âm Lịch Việt

Ứng dụng lịch âm Việt Nam cho Android (không hiển thị dương lịch).

- Lịch tháng theo âm lịch (múi giờ UTC+7), có tháng nhuận, tên năm Can Chi
- Đánh dấu và nhắc sự kiện theo ngày/tháng âm lịch (hằng năm hoặc riêng một năm)
- Nhắc đúng ngày hoặc trước 1/3/7 ngày, giờ nhắc tùy chọn
- APK build tự động bằng GitHub Actions: `.github/workflows/build-apk.yml`

Lưu ý: sự kiện hằng năm gắn với tháng thường, không áp dụng cho tháng nhuận.
Ngày 30 âm lịch chỉ nhắc ở những năm tháng đó có 30 ngày.
