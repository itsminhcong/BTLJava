CREATE DATABASE  IF NOT EXISTS `coffeeshop` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `coffeeshop`;
-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: localhost    Database: coffeeshop
-- ------------------------------------------------------
-- Server version	8.0.43

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `ban`
--

DROP TABLE IF EXISTS `ban`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ban` (
  `MaBan` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenBan` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `SucChua` int NOT NULL,
  `TrangThai` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaBan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ban`
--

LOCK TABLES `ban` WRITE;
/*!40000 ALTER TABLE `ban` DISABLE KEYS */;
INSERT INTO `ban` VALUES ('B01','Bàn 01',2,'Trống'),('B02','Bàn 02',2,'Đang sử dụng'),('B03','Bàn 03',4,'Trống'),('B04','Bàn 04',4,'Trống'),('B05','Bàn 05',4,'Trống'),('B06','Bàn 06',4,'Trống'),('B07','Bàn 07',6,'Trống'),('B08','Bàn 08',6,'Trống'),('B09','Bàn 09',2,'Trống'),('B10','Bàn 10',2,'Trống');
/*!40000 ALTER TABLE `ban` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'Cà phê','2026-12-11 08:28:41'),(2,'Trà','2026-12-11 08:28:41'),(3,'Đồ uống khác','2026-12-11 08:28:41');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chitiet_donhang`
--

DROP TABLE IF EXISTS `chitiet_donhang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chitiet_donhang` (
  `MaCTDH` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaDonHang` int NOT NULL,
  `MaSanPham` int NOT NULL,
  `SoLuong` int NOT NULL,
  `DonGia` decimal(12,2) NOT NULL,
  `ThanhTien` decimal(12,2) NOT NULL,
  PRIMARY KEY (`MaCTDH`),
  KEY `FK_CTDH_DONHANG` (`MaDonHang`),
  KEY `FK_CTDH_SANPHAM` (`MaSanPham`),
  CONSTRAINT `FK_CTDH_DONHANG` FOREIGN KEY (`MaDonHang`) REFERENCES `donhang` (`MaDonHang`),
  CONSTRAINT `FK_CTDH_SANPHAM` FOREIGN KEY (`MaSanPham`) REFERENCES `sanpham` (`MaSanPham`),
  CONSTRAINT `CK_CTDH_SoLuong` CHECK ((`SoLuong` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chitiet_donhang`
--

LOCK TABLES `chitiet_donhang` WRITE;
/*!40000 ALTER TABLE `chitiet_donhang` DISABLE KEYS */;
INSERT INTO `chitiet_donhang` VALUES ('CT001',1,1,2,25000.00,50000.00),('CT002',1,5,1,39000.00,39000.00),('CT003',2,2,1,29000.00,29000.00),('CT004',2,9,2,35000.00,70000.00),('CT005',3,3,2,32000.00,64000.00),('CT006',3,7,1,25000.00,25000.00);
/*!40000 ALTER TABLE `chitiet_donhang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `danhmuc`
--

DROP TABLE IF EXISTS `danhmuc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `danhmuc` (
  `MaDanhMuc` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenDanhMuc` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MoTa` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaDanhMuc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `danhmuc`
--

LOCK TABLES `danhmuc` WRITE;
/*!40000 ALTER TABLE `danhmuc` DISABLE KEYS */;
INSERT INTO `danhmuc` VALUES ('DM01','Cà phê','Các loại cà phê'),('DM02','Trà trái cây','Các loại trà trái cây'),('DM03','Trà sữa','Các loại trà sữa'),('DM04','Đá xay','Các loại đồ uống đá xay'),('DM05','Nước ép','Các loại nước ép trái cây');
/*!40000 ALTER TABLE `danhmuc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donhang`
--

DROP TABLE IF EXISTS `donhang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `donhang` (
  `MaDonHang` int NOT NULL AUTO_INCREMENT,
  `MaNhanVien` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaBan` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NgayTao` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `TrangThai` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GhiChu` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaDonHang`),
  KEY `FK_DONHANG_NHANVIEN` (`MaNhanVien`),
  KEY `FK_DONHANG_BAN` (`MaBan`),
  CONSTRAINT `FK_DONHANG_BAN` FOREIGN KEY (`MaBan`) REFERENCES `ban` (`MaBan`),
  CONSTRAINT `FK_DONHANG_NHANVIEN` FOREIGN KEY (`MaNhanVien`) REFERENCES `nhanvien` (`MaNhanVien`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donhang`
--

LOCK TABLES `donhang` WRITE;
/*!40000 ALTER TABLE `donhang` DISABLE KEYS */;
INSERT INTO `donhang` VALUES (1,'NV002','B01','2026-12-09 00:14:19','Đã thanh toán','Đơn hàng mẫu đã hoàn tất'),(2,'NV002','B02','2026-12-10 00:14:19','Chờ thanh toán','Khách đang sử dụng tại bàn'),(3,'NV003','B03','2026-12-09 22:14:19','Đang xử lý','Đơn hàng mẫu thứ ba');
/*!40000 ALTER TABLE `donhang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hoadon`
--

DROP TABLE IF EXISTS `hoadon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hoadon` (
  `MaHoaDon` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaDonHang` int NOT NULL,
  `MaPhuongThuc` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TongTien` decimal(12,2) NOT NULL,
  `TrangThai` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaHoaDon`),
  UNIQUE KEY `MaDonHang` (`MaDonHang`),
  KEY `FK_HOADON_PHUONGTHUC` (`MaPhuongThuc`),
  CONSTRAINT `FK_HOADON_DONHANG` FOREIGN KEY (`MaDonHang`) REFERENCES `donhang` (`MaDonHang`),
  CONSTRAINT `FK_HOADON_PHUONGTHUC` FOREIGN KEY (`MaPhuongThuc`) REFERENCES `phuongthucthanhtoan` (`MaPhuongThuc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hoadon`
--

LOCK TABLES `hoadon` WRITE;
/*!40000 ALTER TABLE `hoadon` DISABLE KEYS */;
INSERT INTO `hoadon` VALUES ('HD001',1,'PT01',89000.00,'Đã thanh toán');
/*!40000 ALTER TABLE `hoadon` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kho`
--

DROP TABLE IF EXISTS `kho`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kho` (
  `MaKho` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaSanPham` int NOT NULL,
  `SoLuongTon` int NOT NULL DEFAULT '0',
  `NgayCapNhat` date NOT NULL,
  PRIMARY KEY (`MaKho`),
  UNIQUE KEY `MaSanPham` (`MaSanPham`),
  CONSTRAINT `FK_KHO_SANPHAM` FOREIGN KEY (`MaSanPham`) REFERENCES `sanpham` (`MaSanPham`),
  CONSTRAINT `CK_KHO_SoLuongTon` CHECK ((`SoLuongTon` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kho`
--

LOCK TABLES `kho` WRITE;
/*!40000 ALTER TABLE `kho` DISABLE KEYS */;
INSERT INTO `kho` VALUES ('KHO001',1,100,'2026-12-10'),('KHO002',2,100,'2026-12-10'),('KHO003',3,80,'2026-12-10'),('KHO004',4,60,'2026-12-10'),('KHO005',5,80,'2026-12-10'),('KHO006',6,80,'2026-12-10'),('KHO007',7,100,'2026-12-10'),('KHO008',8,70,'2026-12-10'),('KHO009',9,80,'2026-12-10'),('KHO010',10,60,'2026-12-10'),('KHO011',11,60,'2026-12-10'),('KHO012',12,50,'2026-12-10'),('KHO013',13,50,'2026-12-10'),('KHO014',14,70,'2026-12-10'),('KHO015',15,70,'2026-12-10');
/*!40000 ALTER TABLE `kho` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nhanvien`
--

DROP TABLE IF EXISTS `nhanvien`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nhanvien` (
  `MaNhanVien` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaTaiKhoan` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `HoTen` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GioiTinh` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NgaySinh` date DEFAULT NULL,
  `SDT` varchar(15) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `DiaChi` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `NgayVaoLam` date NOT NULL,
  `TrangThai` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaNhanVien`),
  UNIQUE KEY `MaTaiKhoan` (`MaTaiKhoan`),
  CONSTRAINT `FK_NHANVIEN_TAIKHOAN` FOREIGN KEY (`MaTaiKhoan`) REFERENCES `taikhoan` (`MaTaiKhoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nhanvien`
--

LOCK TABLES `nhanvien` WRITE;
/*!40000 ALTER TABLE `nhanvien` DISABLE KEYS */;
INSERT INTO `nhanvien` VALUES ('NV001','TK001','Nguyễn Minh Anh','Nữ','1995-04-12','0901000001','Hà Nội','2023-01-10','Đang làm'),('NV002','TK002','Trần Quốc Bảo','Nam','2001-08-20','0901000002','Hà Nội','2024-03-15','Đang làm'),('NV003','TK003','Lê Thu Hà','Nữ','2000-11-05','0901000003','Hà Nội','2024-06-01','Đang làm');
/*!40000 ALTER TABLE `nhanvien` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `phuongthucthanhtoan`
--

DROP TABLE IF EXISTS `phuongthucthanhtoan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `phuongthucthanhtoan` (
  `MaPhuongThuc` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenPhuongThuc` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MoTa` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaPhuongThuc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `phuongthucthanhtoan`
--

LOCK TABLES `phuongthucthanhtoan` WRITE;
/*!40000 ALTER TABLE `phuongthucthanhtoan` DISABLE KEYS */;
INSERT INTO `phuongthucthanhtoan` VALUES ('PT01','Tiền mặt','Thanh toán trực tiếp bằng tiền mặt'),('PT02','Chuyển khoản','Thanh toán qua ngân hàng');
/*!40000 ALTER TABLE `phuongthucthanhtoan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(160) COLLATE utf8mb4_unicode_ci NOT NULL,
  `price` decimal(12,2) NOT NULL,
  `category_id` bigint NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_products_category` (`category_id`),
  CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sanpham`
--

DROP TABLE IF EXISTS `sanpham`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sanpham` (
  `MaSanPham` int NOT NULL AUTO_INCREMENT,
  `MaDanhMuc` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenSanPham` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DonGia` decimal(12,2) NOT NULL,
  `TrangThai` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MoTa` text COLLATE utf8mb4_unicode_ci,
  `HinhAnh` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaSanPham`),
  KEY `FK_SANPHAM_DANHMUC` (`MaDanhMuc`),
  CONSTRAINT `FK_SANPHAM_DANHMUC` FOREIGN KEY (`MaDanhMuc`) REFERENCES `danhmuc` (`MaDanhMuc`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sanpham`
--

LOCK TABLES `sanpham` WRITE;
/*!40000 ALTER TABLE `sanpham` DISABLE KEYS */;
INSERT INTO `sanpham` VALUES (1,'DM01','Cà phê đen',25000.00,'Đang bán','Cà phê đen truyền thống',NULL),(2,'DM01','Cà phê sữa',29000.00,'Đang bán','Cà phê pha cùng sữa đặc',NULL),(3,'DM01','Bạc xỉu',32000.00,'Đang bán','Cà phê sữa nhiều sữa',NULL),(4,'DM01','Americano',35000.00,'Đang bán','Cà phê Espresso pha nước',NULL),(5,'DM02','Trà đào cam sả',39000.00,'Đang bán','Trà đào cam sả',NULL),(6,'DM02','Trà vải',35000.00,'Đang bán','Trà vải thanh mát',NULL),(7,'DM02','Trà chanh',25000.00,'Đang bán','Trà chanh truyền thống',NULL),(8,'DM02','Trà dâu',37000.00,'Đang bán','Trà dâu tươi',NULL),(9,'DM03','Trà sữa truyền thống',35000.00,'Đang bán','Trà sữa truyền thống',NULL),(10,'DM03','Trà sữa matcha',39000.00,'Đang bán','Trà sữa matcha',NULL),(11,'DM03','Trà sữa socola',39000.00,'Đang bán','Trà sữa socola',NULL),(12,'DM04','Matcha đá xay',45000.00,'Đang bán','Matcha đá xay',NULL),(13,'DM04','Cookies đá xay',49000.00,'Đang bán','Cookies đá xay',NULL),(14,'DM05','Nước ép cam',35000.00,'Đang bán','Nước cam ép tươi',NULL),(15,'DM05','Nước ép dưa hấu',32000.00,'Đang bán','Nước ép dưa hấu',NULL);
/*!40000 ALTER TABLE `sanpham` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `taikhoan`
--

DROP TABLE IF EXISTS `taikhoan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `taikhoan` (
  `MaTaiKhoan` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaVaiTro` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenTaiKhoan` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MatKhau` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TrangThai` smallint NOT NULL DEFAULT '1',
  PRIMARY KEY (`MaTaiKhoan`),
  UNIQUE KEY `TenTaiKhoan` (`TenTaiKhoan`),
  KEY `FK_TAIKHOAN_VAITRO` (`MaVaiTro`),
  CONSTRAINT `FK_TAIKHOAN_VAITRO` FOREIGN KEY (`MaVaiTro`) REFERENCES `vaitro` (`MaVaiTro`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `taikhoan`
--

LOCK TABLES `taikhoan` WRITE;
/*!40000 ALTER TABLE `taikhoan` DISABLE KEYS */;
INSERT INTO `taikhoan` VALUES ('TK001','VT01','quanly','QuanLy@123',1),('TK002','VT02','nhanvien','NhanVien@123',1),('TK003','VT02','nhanvien2','NhanVien2@123',1);
/*!40000 ALTER TABLE `taikhoan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'STAFF',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','pbkdf2$120000$PNYxV3nCuEw6oqTFIH29yw==$xVXqLlcpPVOqYbcD0fFibEh2SGCZl8JgJ6yqvxWH5hE=','ADMIN','2026-12-11 08:28:41');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `vaitro`
--

DROP TABLE IF EXISTS `vaitro`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vaitro` (
  `MaVaiTro` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenVaiTro` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MoTa` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaVaiTro`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vaitro`
--

LOCK TABLES `vaitro` WRITE;
/*!40000 ALTER TABLE `vaitro` DISABLE KEYS */;
INSERT INTO `vaitro` VALUES ('VT01','Quản lý','Quản lý toàn bộ hệ thống'),('VT02','Nhân viên','Nhân viên phục vụ và bán hàng');
/*!40000 ALTER TABLE `vaitro` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-12  1:03:07
