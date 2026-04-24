-- =============================================
-- 蚁睿课排系统数据库建表脚本
-- 更新时间: 2026-04-23
-- 说明: 各表字段名与实体类属性严格对齐，MyBatis 默认映射 snake_case 列名到驼峰属性
-- =============================================

#教室信息表
CREATE TABLE classroom (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '教室ID',
    classroom_name VARCHAR(100) NOT NULL COMMENT '教室名称',
    capacity INT NOT NULL COMMENT '教室容量',
    classroom_type INT NOT NULL COMMENT '教室类型 0:普通教室 1:机房 2:物理实验教室 3:智慧教室 4:数电教室',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '教室信息表';

INSERT INTO classroom (classroom_name, capacity, classroom_type, status) VALUES
    ('知行楼-C202', 43, 0, 1),
    ('知行楼-C301', 42, 0, 1),
    ('知行楼-C302', 40, 0, 1),
    ('知行楼-C401', 40, 0, 1),
    ('知行楼-C402', 40, 0, 1),
    ('思源楼-323', 218, 0, 1),
    ('思源楼-324', 218, 0, 1),
    ('思源楼-332', 159, 0, 1),
    ('思源楼-334', 159, 0, 1),
    ('思源楼-129', 109, 0, 1),
    ('思源楼-130', 109, 0, 1),
    ('思源楼-201-智慧教室', 79, 3, 1),
    ('思源楼-204-智慧教室', 79, 3, 1),
    ('思源楼-211-智慧教室', 109, 3, 1),
    ('第一实验楼-A102大学物理实验本部', 40, 2, 1),
    ('第一实验楼-A103大学物理实验本部', 40, 2, 1),
    ('第一实验楼-B205大学物理实验本部', 40, 2, 1),
    ('第一实验楼-B206大学物理实验本部', 40, 2, 1),
    ('第一实验楼-C101电路分析基础本部', 40, 2, 1),
    ('第一实验楼-C202-203电路分析本部', 40, 2, 1),
    ('第一实验楼-C303-304数字电子本部', 40, 2, 1),
    ('第二实验楼-402-403计算机组本部', 40, 2, 1),
    ('第二实验楼-404-405物联网工本部', 40, 2, 1),
    ('第二实验楼-412-413WEB技术本部', 80, 2, 1),
    ('第二实验楼-414网络工程实本部', 20, 2, 1);


#学院信息表
CREATE TABLE colleges (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学院ID',
    college_name VARCHAR(100) NOT NULL COMMENT '学院名称',
    dean VARCHAR(50) COMMENT '院长姓名',
    description TEXT COMMENT '学院简介',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '学院信息表';

INSERT INTO colleges (college_name, dean, description) VALUES
    ('经济管理学院', '王院长', '经济管理学院致力于培养具备现代经济管理理论和实践能力的高素质人才，开设有工商管理、经济学等专业'),
    ('计算机与信息技术学院', '李院长', '计算机与信息技术学院专注于计算机科学与技术、软件工程、网络工程等领域的教学与研究'),
    ('轨道交通学院', '张院长', '轨道交通学院聚焦于轨道交通工程、交通运输等专业的培养，服务国家交通强国战略'),
    ('电子与电气工程学院', '赵院长', '电子与电气工程学院涵盖电子信息工程、电气工程及其自动化等专业，注重实践创新能力培养'),
    ('土木建筑工程学院', '刘院长', '土木建筑工程学院设有土木工程、建筑学等专业，致力于培养建筑行业专业技术人才'),
    ('机械与动力工程学院', '陈院长', '机械与动力工程学院开设机械设计制造及其自动化、能源与动力工程等专业'),
    ('艺术学院', '孙院长', '艺术学院包含音乐、美术、设计等专业，培养具有艺术素养和创新能力的艺术人才'),
    ('外国语学院', '周院长', '外国语学院提供英语、日语、法语等多语种教学，培养国际化语言人才'),
    ('化学与制药工程学院', '吴院长', '化学与制药工程学院专注于化学工程与工艺、制药工程等专业的教学与科研'),
    ('通识教育学院', '郑院长', '通识教育学院负责全校公共基础课程教学，提升学生综合素质和人文素养');


#专业信息表
CREATE TABLE majors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '专业ID',
    major_name VARCHAR(100) NOT NULL COMMENT '专业名称',
    major_code VARCHAR(50) UNIQUE NOT NULL COMMENT '专业代码',
    college_id BIGINT COMMENT '所属学院ID',
    study_duration INT COMMENT '学制年限',
    description TEXT COMMENT '专业描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '专业信息表';

INSERT INTO majors (major_name, major_code, college_id, study_duration, description) VALUES
    ('计算机科学与技术', '0101', 2, 4, '计算机科学与技术专业培养具备计算机系统设计、开发和应用能力的高级工程技术人才'),
    ('软件工程', '0102', 2, 4, '软件工程专业注重软件开发方法、过程和工具的教学，培养软件开发与项目管理能力'),
    ('物联网工程', '0103', 2, 4, '物联网工程专业培养掌握物联网系统设计、开发和应用的复合型人才'),
    ('电子商务', '0104', 2, 4, '电子商务专业培养具备现代商务知识和信息技术能力的复合型人才'),
    ('数据科学与大数据技术', '0105', 2, 4, '数据科学与大数据技术专业培养具备数据处理、分析和挖掘能力的高级技术人才');


#用户权限表（管理员/辅导员登录，映射 Employee 实体）
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    user_type INT COMMENT '用户类型 1:管理员 2:辅导员',
    real_name VARCHAR(50) COMMENT '真实姓名',
    college_id INT COMMENT '所属学院ID',
    status INT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '用户权限表（管理员/辅导员）';

INSERT INTO users (username, password, user_type, real_name, college_id, status) VALUES
    ('admin', '123456', 1, '管理员', NULL, 1);


#教师信息表（映射 Teacher 实体）
CREATE TABLE teachers_details (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '教师ID',
    user_id BIGINT COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '教师姓名',
    gender INT COMMENT '性别 0:男 1:女',
    college_id BIGINT COMMENT '学院ID',
    major_id BIGINT COMMENT '专业ID',
    title VARCHAR(50) COMMENT '职称',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '电子邮箱',
    is_instructor TINYINT DEFAULT 0 COMMENT '是否辅导员 0:否 1:是',
    status INT DEFAULT 1 COMMENT '状态 0:离职 1:在职',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '教师信息表';

INSERT INTO teachers_details (user_id, name, gender, college_id, major_id, title, phone, email, status, is_instructor) VALUES
    (NULL, '张老师', 0, 2, 1, '讲师', '13800000001', 'teacher01@example.com', 1, 0),
    (NULL, '李老师', 0, 2, 1, '讲师', '13800000002', 'teacher02@example.com', 1, 0),
    (NULL, '王老师', 0, 2, 1, '讲师', '13800000003', 'teacher03@example.com', 1, 0),
    (NULL, '刘老师', 1, 2, 1, '讲师', '13800000004', 'teacher04@example.com', 1, 0),
    (NULL, '陈老师', 0, 2, 1, '讲师', '13800000005', 'teacher05@example.com', 1, 0),
    (NULL, '赵老师', 1, 2, 1, '讲师', '13800000006', 'teacher06@example.com', 1, 0),
    (NULL, '孙老师', 0, 2, 1, '讲师', '13800000007', 'teacher07@example.com', 1, 0),
    (NULL, '周老师', 0, 2, 1, '讲师', '13800000008', 'teacher08@example.com', 1, 0),
    (NULL, '吴老师', 1, 2, 1, '讲师', '13800000009', 'teacher09@example.com', 1, 0),
    (NULL, '郑老师', 0, 2, 1, '讲师', '13800000010', 'teacher10@example.com', 1, 0),
    (NULL, '黄老师', 0, 2, 1, '讲师', '13800000011', 'teacher11@example.com', 1, 0),
    (NULL, '辅导员王', 0, 2, 1, '讲师', '13800000012', 'counselor01@example.com', 1, 1);


#微信用户表（映射 User 实体）
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    openid VARCHAR(100) COMMENT '微信用户唯一标识',
    name VARCHAR(50) COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    sex VARCHAR(10) COMMENT '性别 0:女 1:男',
    id_number VARCHAR(20) COMMENT '身份证号',
    avatar VARCHAR(255) COMMENT '头像',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间'
) COMMENT '微信用户表';


#班级信息表（映射 Classes 实体，字段服务于蚁群排课算法）
CREATE TABLE classes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '班级ID',
    class_name VARCHAR(100) NOT NULL COMMENT '班级名称（课程名）',
    teacher_id INT COMMENT '任课教师ID',
    weekly_sessions INT DEFAULT 2 COMMENT '每周课时数',
    start_week INT DEFAULT 1 COMMENT '课程起始周',
    end_week INT DEFAULT 16 COMMENT '课程结束周',
    class_room_type INT DEFAULT 0 COMMENT '所需教室类型 0:普通 1:机房 2:物理实验 3:智慧教室 4:数电',
    test_type TINYINT DEFAULT 0 COMMENT '是否考查课 0:考试 1:考查',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '班级信息表';


#课程信息表（映射 Course 实体）
CREATE TABLE course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    indexs INT COMMENT '课程序号',
    class_name VARCHAR(100) COMMENT '班级名称',
    teacher_name VARCHAR(50) COMMENT '任课教师姓名',
    section_end INT COMMENT '结束节次',
    start_week INT COMMENT '开始周',
    end_week INT COMMENT '结束周',
    week_type INT DEFAULT 0 COMMENT '周类型 0:每周 1:单周 2:双周',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '课程信息表';


#课程表明细表（映射 CourseSchedule 实体，排课结果）
CREATE TABLE course_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程明细ID',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    week_day INT NOT NULL COMMENT '星期几(1=周一...7=周日)',
    time_slot INT NOT NULL COMMENT '时间段(1=1-2节, 2=3-4节, 3=5-6节, 4=7-8节, 5=9-10节)',
    classroom_id BIGINT COMMENT '教室ID逻辑外键（实体roomId属性映射到本列）',
    classroom_name VARCHAR(100) COMMENT '教室名称（冗余字段）',
    teacher_id BIGINT COMMENT '教师ID逻辑外键',
    teacher_name VARCHAR(50) COMMENT '教师姓名（冗余字段）',
    assessment_type INT COMMENT '考核形式 0:考查 1:考试',
    start_week INT COMMENT '开始周数',
    end_week INT COMMENT '结束周数',
    weeks_type TINYINT DEFAULT 0 COMMENT '周数类型 0:每周 1:单周 2:双周',
    schedule_record_id BIGINT COMMENT '排课记录ID（实体scheduleRecordId属性映射到本列）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '课程表明细表（排课结果）';


#排课记录表（映射 ScheduleRecord 实体）
CREATE TABLE schedule_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '排课记录ID',
    name VARCHAR(100) COMMENT '任务名称',
    class_time VARCHAR(100) COMMENT '学年学期',
    college_id BIGINT COMMENT '学院ID',
    college_name VARCHAR(100) COMMENT '学院名称（冗余）',
    major_id BIGINT COMMENT '专业ID',
    major_name VARCHAR(100) COMMENT '专业名称（冗余）',
    created_id BIGINT COMMENT '创建人ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '排课记录表';


#班级课程安排关联表（映射 ClassCourseSchedule 实体，两班一个上课班时记录行政班与课程明细的对应关系）
CREATE TABLE class_course_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    course_schedule_id BIGINT NOT NULL COMMENT '课程安排ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '班级课程安排关联表';
