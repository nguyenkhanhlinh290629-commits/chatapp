-- ============================================================
--  ChatApp Database Script  –  SQL Server 2017+
--  Chạy file này trong SQL Server Management Studio (SSMS)
-- ============================================================
USE master;
GO

IF EXISTS (SELECT 1 FROM sys.databases WHERE name='ChatAppDB')
    DROP DATABASE ChatAppDB;
GO

CREATE DATABASE ChatAppDB;
GO

USE ChatAppDB;
GO

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE Users (
    user_id     INT IDENTITY(1,1) PRIMARY KEY,
    username    NVARCHAR(50)  NOT NULL UNIQUE,
    password    NVARCHAR(255) NOT NULL,
    full_name   NVARCHAR(100) NOT NULL,
    email       NVARCHAR(100),
    status      NVARCHAR(20) DEFAULT 'offline',
    is_active   BIT DEFAULT 1,
    created_at  DATETIME DEFAULT GETDATE()
);
GO

-- ── Rooms ────────────────────────────────────────────────────
CREATE TABLE Rooms (
    room_id     INT IDENTITY(1,1) PRIMARY KEY,
    room_name   NVARCHAR(100) NOT NULL UNIQUE,
    description NVARCHAR(255),
    created_by  NVARCHAR(50),
    created_at  DATETIME DEFAULT GETDATE()
);
GO

-- ── Messages ─────────────────────────────────────────────────
CREATE TABLE Messages (
    message_id  INT IDENTITY(1,1) PRIMARY KEY,
    sender_id   INT REFERENCES Users(user_id),
    receiver_id INT REFERENCES Users(user_id) NULL,
    room_id     INT REFERENCES Rooms(room_id)  NULL,
    content     NVARCHAR(MAX) NOT NULL,
    msg_type    NVARCHAR(20) DEFAULT 'text',
    is_read     BIT DEFAULT 0,
    is_deleted  BIT DEFAULT 0,
    sent_at     DATETIME DEFAULT GETDATE()
);
GO

-- ── Sample data ──────────────────────────────────────────────
INSERT INTO Users (username, password, full_name, status) VALUES
  ('admin',   'admin123',   N'Quản Trị Viên',       'online'),
  ('alice',   'alice123',   N'Nguyễn Thị Alice',    'online'),
  ('bob',     'bob123',     N'Trần Văn Bob',         'offline'),
  ('charlie', 'charlie123', N'Lê Văn Charlie',       'busy');
GO

INSERT INTO Rooms (room_name, description, created_by) VALUES
  (N'General',   N'Phòng chat chung cho tất cả', 'admin'),
  (N'Tech Talk', N'Thảo luận kỹ thuật Java',     'admin'),
  (N'Học tập',   N'Hỏi đáp bài tập',             'alice');
GO

INSERT INTO Messages (sender_id, room_id, content) VALUES
  (1, 1, N'Chào mừng đến với Chat App! 🎉'),
  (2, 1, N'Xin chào mọi người!'),
  (3, 1, N'Hi all 👋'),
  (1, 2, N'Hôm nay học về Socket TCP!'),
  (2, 2, N'Em đang code, có lỗi anh ơi 😅');
GO

PRINT N'✅ Database ChatAppDB tạo thành công!';
GO
