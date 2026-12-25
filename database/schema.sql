-- 校園報修系統：建表與範例資料
-- 依 Java 程式中的 SQL 查詢整理而成，欄位型別與長度為參考值，並非原始資料庫的匯出檔。
-- 範例資料皆為虛構。使用方式：mysql -u root -p < database/schema.sql

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS repair_system CHARACTER SET utf8mb4;
USE repair_system;

CREATE TABLE login (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL              -- maintenance
);

CREATE TABLE location (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL
);

CREATE TABLE categories (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL
);

CREATE TABLE reports (
  id INT AUTO_INCREMENT PRIMARY KEY,
  category_id INT NOT NULL,
  location_id INT NOT NULL,
  description_place VARCHAR(255),
  description_situation TEXT,
  image_path VARCHAR(255),
  status VARCHAR(20) NOT NULL DEFAULT '尚未維修',  -- 尚未維修 / 維修中 / 維修完成
  query_count INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (category_id) REFERENCES categories(id),
  FOREIGN KEY (location_id) REFERENCES location(id)
);

CREATE TABLE accepted_cases (
  id INT AUTO_INCREMENT PRIMARY KEY,
  report_id INT NOT NULL UNIQUE,
  maintenance_id INT NOT NULL,
  accepted_at DATETIME NOT NULL,
  FOREIGN KEY (report_id) REFERENCES reports(id),
  FOREIGN KEY (maintenance_id) REFERENCES login(id)
);

CREATE TABLE Announce (
  ID INT AUTO_INCREMENT PRIMARY KEY,
  Title VARCHAR(100) NOT NULL,
  Content TEXT NOT NULL
);

CREATE TABLE `Q&A` (
  ID INT AUTO_INCREMENT PRIMARY KEY,
  Question VARCHAR(255) NOT NULL,
  Answer TEXT NOT NULL
);

INSERT INTO login (username, password, role) VALUES ('demo', 'demo1234', 'maintenance');
INSERT INTO location (name) VALUES ('教學大樓'), ('圖書館'), ('學生宿舍'), ('體育館'), ('行政大樓');
INSERT INTO categories (name) VALUES ('水電'), ('冷氣空調'), ('門窗家具'), ('網路設備'), ('其他');

INSERT INTO reports (category_id, location_id, description_place, description_situation, status, query_count, created_at) VALUES
  (2, 1, '3 樓 305 教室', '冷氣開啟後只有送風，溫度降不下來。', '維修中', 18, NOW() - INTERVAL 6 DAY),
  (1, 3, 'B 棟 2 樓浴室', '最裡面的洗手台水龍頭持續滴水。', '維修完成', 12, NOW() - INTERVAL 9 DAY),
  (4, 2, '2 樓自習區靠窗座位', '無線網路訊號不穩，約十分鐘會斷線一次。', '尚未維修', 25, NOW() - INTERVAL 3 DAY),
  (3, 1, '1 樓 102 教室後門', '門把鬆脫，從裡面不容易打開。', '尚未維修', 7, NOW() - INTERVAL 2 DAY),
  (1, 4, '羽球場入口', '兩盞燈不亮，晚上視線不佳。', '尚未維修', 4, NOW() - INTERVAL 1 DAY);

INSERT INTO accepted_cases (report_id, maintenance_id, accepted_at) VALUES
  (1, 1, NOW()), (2, 1, NOW() - INTERVAL 3 DAY);

INSERT INTO Announce (Title, Content) VALUES
  ('報修小提醒', '填寫地點時請寫到樓層與教室編號，維修人員會更快找到位置。'),
  ('教學大樓冷氣保養', '本週六上午進行冷氣保養，期間 3 樓教室暫停使用。');

INSERT INTO `Q&A` (Question, Answer) VALUES
  ('報修後多久會處理？', '維修人員接案後會更新進度，可用回報編號在「進度查詢」查看。'),
  ('一定要上傳照片嗎？', '不一定，但附上照片能幫助維修人員先判斷需要的工具與零件。'),
  ('同一個問題已經有人報修了怎麼辦？', '可以先看首頁的熱門進度查詢，確認處理狀態後再決定是否回報。');
