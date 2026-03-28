# Ứng Dụng Quản Lý Vé Sự Kiện

Ứng dụng web Node.js + Express quản lý vé sự kiện với DynamoDB và S3.

## Cài Đặt

```bash
cd eventtickets
npm install
```

## Cấu Hình

Chỉnh sửa file `.env` với AWS credentials của bạn:
```
AWS_REGION=us-east-1
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
S3_BUCKET_NAME=your-bucket-name
DYNAMODB_TABLE=EventTickets
PORT=3000
```

## Chạy

```bash
npm start
```

Mở browser vào `http://localhost:3000`

## Chức Năng

✅ **Quản lý vé:**
- Thêm vé mới (với upload ảnh lên S3)
- Sửa thông tin vé
- Xóa vé

✅ **Tìm kiếm & Lọc:**
- Tìm kiếm theo tên sự kiện
- Lọc theo trạng thái (Upcoming/Sold/Cancelled)

✅ **Validation:**
- Kiểm tra dữ liệu nhập từ phía client và server
- Tính toán giảm giá theo loại vé

✅ **API:**
- GET `/api/ticket/:id` - Lấy chi tiết vé với tính toán giảm giá

## Cấu Trúc Project

```
eventtickets/
├── app.js
├── package.json
├── .env
├── config/
│   └── aws.js
├── models/
│   └── ticketModel.js
├── controllers/
│   └── ticketController.js
├── routes/
│   └── ticketRoutes.js
├── middlewares/
│   └── upload.js
├── utils/
│   ├── s3Upload.js
│   └── validation.js
├── views/
│   ├── index.ejs
│   ├── add.ejs
│   ├── edit.ejs
│   └── error.ejs
└── public/
    └── css/
        └── style.css
```

## API Endpoints

| Phương thức | URL | Mô tả |
|-----------|-----|-------|
| GET | / | Hiển thị tất cả vé |
| GET | /add | Form thêm vé |
| POST | /add | Thêm vé mới |
| GET | /edit/:id | Form sửa vé |
| POST | /edit/:id | Cập nhật vé |
| POST | /delete/:id | Xóa vé |
| GET | /search?q=keyword | Tìm kiếm vé |
| GET | /filter?status=status | Lọc theo trạng thái |
| GET | /api/ticket/:id | Lấy chi tiết vé (JSON) |

## Tính Năng Nâng Cao

- **Discount Logic**: VIP giảm 10% nếu mua ≥4 vé, VVIP giảm 15% nếu mua ≥2 vé
- **Image Upload**: Upload ảnh lên S3, lưu URL vào DynamoDB
- **Validation**: Kiểm tra dữ liệu ở form và API
- **Status Tracking**: Theo dõi trạng thái vé (Upcoming/Sold/Cancelled)
