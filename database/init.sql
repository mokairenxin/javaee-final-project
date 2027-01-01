-- MySQL 8.0.16+，请在空库中执行。本脚本不删除已有数据。
CREATE DATABASE IF NOT EXISTS campus_kit CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE campus_kit;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(24) NOT NULL UNIQUE,
    password VARCHAR(60) NOT NULL COMMENT 'BCrypt 哈希',
    name VARCHAR(30) NOT NULL,
    role TINYINT NOT NULL DEFAULT 0 CHECK (role IN (0,1)),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    avatar_url VARCHAR(128),
    token_version INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(150) NOT NULL DEFAULT ''
);

CREATE TABLE equipment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(60) NOT NULL,
    total INT NOT NULL CHECK (total BETWEEN 1 AND 9999),
    available INT NOT NULL,
    location VARCHAR(60) NOT NULL,
    description VARCHAR(500) NOT NULL DEFAULT '',
    cover_url VARCHAR(128),
    CHECK (available BETWEEN 0 AND total),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE loans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    quantity INT NOT NULL CHECK (quantity BETWEEN 1 AND 9999),
    due_date DATE NOT NULL,
    purpose VARCHAR(200) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    remark VARCHAR(200) NOT NULL DEFAULT '',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CHECK (status IN ('PENDING','CANCELLED','BORROWED','REJECTED','RETURNING','RETURNED')),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    INDEX idx_borrower (user_id, status, id),
    INDEX idx_progress (status, due_date)
);

CREATE TABLE attachments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    loan_id BIGINT NOT NULL,
    name VARCHAR(128) NOT NULL,
    storage_key VARCHAR(64) NOT NULL UNIQUE,
    FOREIGN KEY (loan_id) REFERENCES loans(id) ON DELETE CASCADE
);

-- 以下是隔离演示环境的测试数据。
INSERT INTO users (id,username,password,name,role) VALUES
(1,'admin','$2a$10$Y1oIlt1UCRPWjj47owM.SetQCCVB4NHzF2toapFlN46Lhk6jSfmhW','器材管理员',1),
(2,'student','$2a$10$fRVv93/cjw9vz9xOfidIOuisxSaDVSOz1ieuOlaOwLt6tO7iGYQ0.','林小满',0),
(3,'student2','$2a$10$itRXKJT0vyKRiRq5gbg35eUMsy60r9FexCf4EnuDeQHNIzqWZhIFm','周一鸣',0);

INSERT INTO categories (id,name,description) VALUES
(1,'影像摄影','拍摄、记录和稳定设备'),(2,'音频录制','访谈、讲座与现场收音'),
(3,'演示教学','课堂展示与社团培训'),(4,'运动户外','球类运动与户外活动');

INSERT INTO equipment (id,category_id,code,name,total,available,location,description) VALUES
(1,1,'CAM-01','全画幅微单相机',4,3,'传媒楼 A103','含标准变焦镜头、电池两块和充电器。请自备存储卡。'),
(2,1,'CAM-02','便携三脚架',6,6,'传媒楼 A103','含快装板和收纳包，最高可升至 1.6 米。'),
(3,1,'CAM-03','手持稳定器',3,3,'传媒楼 A103','三轴增稳，借用时请现场确认配件。'),
(4,2,'MIC-01','无线领夹麦克风',5,5,'传媒楼 A105','双发一收，配充电盒及防风罩。'),
(5,2,'MIC-02','便携录音笔',8,8,'传媒楼 A105','归还前请备份并清除个人录音。'),
(6,3,'EDU-01','便携投影仪',2,2,'教学楼 B201','附 HDMI 线、电源适配器和遥控器。'),
(7,3,'EDU-02','无线翻页笔',9,9,'教学楼 B201','配套 USB 接收器收纳于笔尾。'),
(8,3,'EDU-03','数位板',4,4,'教学楼 B201','含压感笔和连接线。'),
(9,4,'SP-01','训练篮球',12,12,'体育馆东门','七号标准篮球，可在室外球场使用。'),
(10,4,'SP-02','羽毛球拍',16,16,'体育馆东门','按副出借，含两支球拍。'),
(11,4,'SP-03','露营帐篷',3,3,'体育馆西门','双人款，含帐杆、地钉和防风绳。'),
(12,4,'SP-04','排球',8,8,'体育馆东门','五号软式训练排球。');

-- 只有已出借、待验收的借单占用库存。此处已出借一台相机。
INSERT INTO loans (user_id,equipment_id,quantity,due_date,purpose,status,remark) VALUES
(2,1,1,CURRENT_DATE + INTERVAL 5 DAY,'校园摄影展采风','BORROWED','已核对镜头与电池'),
(3,6,1,CURRENT_DATE + INTERVAL 3 DAY,'社团招新展示','PENDING',''),
(2,4,1,CURRENT_DATE + INTERVAL 7 DAY,'校友访谈收音','PENDING',''),
(3,9,2,CURRENT_DATE - INTERVAL 1 DAY,'班级友谊赛','RETURNED','验收完好');
