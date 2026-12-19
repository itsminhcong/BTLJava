-- Chuy?n m?t kh?u 3 t?i kho?n m?u sang d?ng b?m PBKDF2 (ch?y 1 l?n tr?n database coffeeshop).
-- M?t kh?u ??ng nh?p gi? nguy?n nh? file coffe.sql c?; ch? c?ch L?U trong DB l? kh?c.
USE `coffeeshop`;

UPDATE `taikhoan` SET `MatKhau` = 'pbkdf2$120000$kx78WDgz6U+Oc9+XIZ40Yg==$0PNnbhlRqaHo+WEuMzsMf/1mqewz/LgFMlV/WiItfMs=' WHERE `MaTaiKhoan` = 'TK001';
UPDATE `taikhoan` SET `MatKhau` = 'pbkdf2$120000$AfT8MK8FGXZISbYFVpnWLA==$BKPRv+zcFn6nuSBoM1h8FDAZRG5C7zB1GCCgYE9bG6Q=' WHERE `MaTaiKhoan` = 'TK002';
UPDATE `taikhoan` SET `MatKhau` = 'pbkdf2$120000$4Q+iujkBrvBPkQaSlb3iBg==$PJrIYspUkBeHkisL6i/zkgEKg3BUOhyPN/JXmAmFS3c=' WHERE `MaTaiKhoan` = 'TK003';
