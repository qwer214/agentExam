/*
SQLyog Community v13.2.0 (64 bit)
MySQL - 8.1.0 : Database - exam_system
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`exam_system` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `exam_system`;

/*Table structure for table `class_courses` */

DROP TABLE IF EXISTS `class_courses`;

CREATE TABLE `class_courses` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `class_id` bigint NOT NULL COMMENT '班级ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `semester` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '开课学期',
  `academic_year` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '开课学年',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否有效',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_class_course` (`class_id`,`course_id`) USING BTREE,
  KEY `idx_class_id` (`class_id`) USING BTREE,
  KEY `idx_course_id` (`course_id`) USING BTREE,
  CONSTRAINT `class_courses_ibfk_1` FOREIGN KEY (`class_id`) REFERENCES `classes` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `class_courses_ibfk_2` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='班级课程关联表';



/*Table structure for table `classes` */

DROP TABLE IF EXISTS `classes`;

CREATE TABLE `classes` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '班级ID',
  `class_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '班级代码',
  `class_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '班级名称',
  `grade` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '年级（如：2022）',
  `major_id` bigint NOT NULL COMMENT '专业ID',
  `class_number` int NOT NULL COMMENT '班级序号（如：1班、2班）',
  `teacher_id` bigint NOT NULL COMMENT '班主任ID',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '班级描述',
  `max_students` int DEFAULT '50' COMMENT '最大学生数',
  `current_students` int DEFAULT '0' COMMENT '当前学生数',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_class_code` (`class_code`) USING BTREE,
  UNIQUE KEY `uk_grade_major_class` (`grade`,`major_id`,`class_number`) USING BTREE,
  KEY `idx_major_id` (`major_id`) USING BTREE,
  KEY `idx_teacher_id` (`teacher_id`) USING BTREE,
  KEY `idx_grade` (`grade`) USING BTREE,
  CONSTRAINT `classes_ibfk_1` FOREIGN KEY (`major_id`) REFERENCES `majors` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `classes_ibfk_2` FOREIGN KEY (`teacher_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='班级表';



/*Table structure for table `courses` */

DROP TABLE IF EXISTS `courses`;

CREATE TABLE `courses` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '课程ID',
  `course_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '课程代码',
  `course_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '课程名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '课程描述',
  `teacher_id` bigint NOT NULL COMMENT '授课教师ID',
  `semester` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学期',
  `academic_year` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学年',
  `credits` int DEFAULT '3' COMMENT '学分',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_course_code` (`course_code`) USING BTREE,
  KEY `idx_teacher_id` (`teacher_id`) USING BTREE,
  KEY `idx_semester` (`semester`) USING BTREE,
  KEY `idx_academic_year` (`academic_year`) USING BTREE,
  CONSTRAINT `courses_ibfk_1` FOREIGN KEY (`teacher_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='课程表';



/*Table structure for table `exams` */

DROP TABLE IF EXISTS `exams`;

CREATE TABLE `exams` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '考试ID',
  `exam_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试代码',
  `exam_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '考试描述',
  `paper_id` bigint NOT NULL COMMENT '试卷ID',
  `class_id` bigint NOT NULL COMMENT '班级ID',
  `teacher_id` bigint NOT NULL COMMENT '创建教师ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `start_time` timestamp NOT NULL COMMENT '开始时间',
  `end_time` timestamp NOT NULL COMMENT '结束时间',
  `duration_minutes` int NOT NULL COMMENT '考试时长(分钟)',
  `max_attempts` int DEFAULT '1' COMMENT '最大尝试次数',
  `is_random_order` tinyint(1) DEFAULT '1' COMMENT '是否随机题目顺序',
  `is_random_options` tinyint(1) DEFAULT '1' COMMENT '是否随机选项顺序',
  `allow_review` tinyint(1) DEFAULT '1' COMMENT '是否允许查看答案',
  `status` enum('DRAFT','SCHEDULED','ONGOING','COMPLETED','CANCELLED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'DRAFT' COMMENT '考试状态',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `student_count` int DEFAULT '0' COMMENT '应考人数（班级学生总数）',
  `participated_count` int DEFAULT '0' COMMENT '实考人数（实际参加考试的学生数）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_exam_code` (`exam_code`) USING BTREE,
  KEY `idx_paper_id` (`paper_id`) USING BTREE,
  KEY `idx_class_id` (`class_id`) USING BTREE,
  KEY `idx_teacher_id` (`teacher_id`) USING BTREE,
  KEY `idx_start_time` (`start_time`) USING BTREE,
  KEY `idx_exam_course_id` (`course_id`) USING BTREE,
  KEY `idx_exam_class_course` (`class_id`,`course_id`) USING BTREE,
  CONSTRAINT `exams_ibfk_1` FOREIGN KEY (`paper_id`) REFERENCES `papers` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `exams_ibfk_2` FOREIGN KEY (`class_id`) REFERENCES `classes` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `exams_ibfk_3` FOREIGN KEY (`teacher_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='考试表';



/*Table structure for table `grading_results` */

DROP TABLE IF EXISTS `grading_results`;

CREATE TABLE `grading_results` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `exam_id` bigint NOT NULL COMMENT '考试ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `student_exam_id` bigint NOT NULL COMMENT '学生考试记录ID',
  `exam_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试名称',
  `student_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '学生姓名',
  `exam_start_time` datetime NOT NULL COMMENT '考试开始时间',
  `grading_data` json NOT NULL COMMENT '判卷结果数据，包含所有题目的分数和判分状态',
  `total_score` decimal(5,2) DEFAULT '0.00' COMMENT '总分',
  `is_grading_completed` tinyint(1) DEFAULT '0' COMMENT '是否判卷完成',
  `graded_at` datetime DEFAULT NULL COMMENT '判卷完成时间',
  `graded_by` bigint DEFAULT NULL COMMENT '判卷人ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_exam_student` (`exam_id`,`student_id`) USING BTREE,
  KEY `idx_exam_id` (`exam_id`) USING BTREE,
  KEY `idx_student_id` (`student_id`) USING BTREE,
  KEY `idx_graded_by` (`graded_by`) USING BTREE,
  KEY `idx_grading_completed` (`is_grading_completed`) USING BTREE,
  KEY `student_exam_id` (`student_exam_id`) USING BTREE,
  CONSTRAINT `grading_results_ibfk_1` FOREIGN KEY (`exam_id`) REFERENCES `exams` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `grading_results_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `grading_results_ibfk_3` FOREIGN KEY (`student_exam_id`) REFERENCES `student_exams` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `grading_results_ibfk_4` FOREIGN KEY (`graded_by`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=124 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='判卷结果表';



/*Table structure for table `knowledge_points` */

DROP TABLE IF EXISTS `knowledge_points`;

CREATE TABLE `knowledge_points` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '知识点名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '知识点描述',
  `parent_id` bigint DEFAULT NULL COMMENT '父知识点ID',
  `level` int DEFAULT '1' COMMENT '知识点层级',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_parent_id` (`parent_id`) USING BTREE,
  KEY `idx_level` (`level`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=65 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='知识点表';



/*Table structure for table `majors` */

DROP TABLE IF EXISTS `majors`;

CREATE TABLE `majors` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '专业ID',
  `major_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '专业代码',
  `major_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '专业名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '专业描述',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_major_code` (`major_code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='专业表';



/*Table structure for table `menus` */

DROP TABLE IF EXISTS `menus`;

CREATE TABLE `menus` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `menu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称',
  `menu_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单代码',
  `parent_id` bigint DEFAULT NULL COMMENT '父菜单ID',
  `menu_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'menu' COMMENT '菜单类型：menu-菜单，button-按钮',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '路由路径',
  `component` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '组件路径',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '图标',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `is_active` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_menu_code` (`menu_code`) USING BTREE,
  KEY `idx_parent_id` (`parent_id`) USING BTREE,
  KEY `idx_is_active` (`is_active`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='菜单表';



/*Table structure for table `papers` */

DROP TABLE IF EXISTS `papers`;

CREATE TABLE `papers` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '试卷ID',
  `paper_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '试卷代码',
  `paper_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '试卷名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '试卷描述',
  `class_id` bigint DEFAULT NULL COMMENT '班级ID（可选，试卷可被多个班级使用）',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `questions` json DEFAULT NULL,
  `teacher_id` bigint NOT NULL COMMENT '创建教师ID',
  `total_questions` int NOT NULL DEFAULT '0' COMMENT '总题目数',
  `total_points` int NOT NULL DEFAULT '0' COMMENT '总分',
  `duration_minutes` int NOT NULL DEFAULT '120' COMMENT '考试时长(分钟)',
  `difficulty_distribution` json DEFAULT NULL COMMENT '难度分布配置',
  `question_type_distribution` json DEFAULT NULL COMMENT '题型分布配置',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_paper_code` (`paper_code`) USING BTREE,
  KEY `idx_class_id` (`class_id`) USING BTREE,
  KEY `idx_course_id` (`course_id`) USING BTREE,
  KEY `idx_teacher_id` (`teacher_id`) USING BTREE,
  CONSTRAINT `papers_ibfk_1` FOREIGN KEY (`class_id`) REFERENCES `classes` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `papers_ibfk_2` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `papers_ibfk_3` FOREIGN KEY (`teacher_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=52 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='试卷表';



/*Table structure for table `permissions` */

DROP TABLE IF EXISTS `permissions`;

CREATE TABLE `permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `permission_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限名称',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限代码',
  `resource_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '资源类型',
  `action` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '操作类型',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '权限描述',
  `is_active` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `permission_code` (`permission_code`) USING BTREE,
  KEY `idx_permissions_permission_code` (`permission_code`) USING BTREE,
  KEY `idx_permissions_resource_type` (`resource_type`) USING BTREE,
  KEY `idx_permissions_is_active` (`is_active`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='权限表';



/*Table structure for table `question_courses` */

DROP TABLE IF EXISTS `question_courses`;

CREATE TABLE `question_courses` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_question_course` (`question_id`,`course_id`) USING BTREE,
  KEY `idx_question_id` (`question_id`) USING BTREE,
  KEY `idx_course_id` (`course_id`) USING BTREE,
  CONSTRAINT `question_courses_ibfk_1` FOREIGN KEY (`question_id`) REFERENCES `questions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `question_courses_ibfk_2` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=4013 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='题目课程关联表';



/*Table structure for table `question_knowledge_points` */

DROP TABLE IF EXISTS `question_knowledge_points`;

CREATE TABLE `question_knowledge_points` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `knowledge_point_id` bigint NOT NULL COMMENT '知识点ID',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_question_knowledge_point` (`question_id`,`knowledge_point_id`) USING BTREE,
  KEY `idx_question_id` (`question_id`) USING BTREE,
  KEY `idx_knowledge_point_id` (`knowledge_point_id`) USING BTREE,
  CONSTRAINT `fk_qkp_knowledge_point` FOREIGN KEY (`knowledge_point_id`) REFERENCES `knowledge_points` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_qkp_question` FOREIGN KEY (`question_id`) REFERENCES `questions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='题目知识点关联表';



/*Table structure for table `question_tags` */

DROP TABLE IF EXISTS `question_tags`;

CREATE TABLE `question_tags` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标签名称',
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '#409EFF' COMMENT '标签颜色',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标签描述',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_name` (`name`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='题目标签表';



/*Table structure for table `questions` */

DROP TABLE IF EXISTS `questions`;

CREATE TABLE `questions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '题目标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '题目内容',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '题目图片路径，多个路径用分号(;)分隔',
  `type` enum('SINGLE_CHOICE','MULTIPLE_CHOICE','TRUE_FALSE','FILL_BLANK','SUBJECTIVE','PROGRAMMING') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '题目类型',
  `difficulty` enum('EASY','MEDIUM','HARD') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'MEDIUM' COMMENT '难度等级',
  `points` int DEFAULT '1' COMMENT '题目分值',
  `options` json DEFAULT NULL COMMENT '题目选项JSON',
  `correct_answer` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `programming_language` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '编程语言（仅程序题使用）：JAVA, PYTHON, CPP',
  `test_cases` json DEFAULT NULL COMMENT '测试用例（仅程序题使用，JSON格式存储输入输出对）',
  `tags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标签，多个用逗号分隔',
  `explanation` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '题目解析',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_by` bigint NOT NULL COMMENT '创建人ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_type` (`type`) USING BTREE,
  KEY `idx_difficulty` (`difficulty`) USING BTREE,
  KEY `idx_created_by` (`created_by`) USING BTREE,
  CONSTRAINT `questions_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=4223 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='题目表';



/*Table structure for table `role_menus` */

DROP TABLE IF EXISTS `role_menus`;

CREATE TABLE `role_menus` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_role_menu` (`role_id`,`menu_id`) USING BTREE,
  KEY `idx_role_id` (`role_id`) USING BTREE,
  KEY `idx_menu_id` (`menu_id`) USING BTREE,
  CONSTRAINT `fk_role_menus_menu` FOREIGN KEY (`menu_id`) REFERENCES `menus` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_role_menus_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='角色菜单关联表';



/*Table structure for table `role_permissions` */

DROP TABLE IF EXISTS `role_permissions`;

CREATE TABLE `role_permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`) USING BTREE,
  KEY `idx_role_permissions_role_id` (`role_id`) USING BTREE,
  KEY `idx_role_permissions_permission_id` (`permission_id`) USING BTREE,
  CONSTRAINT `role_permissions_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `role_permissions_ibfk_2` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=189 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='角色权限关联表';



/*Table structure for table `roles` */

DROP TABLE IF EXISTS `roles`;

CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色代码',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '角色描述',
  `is_active` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `role_code` (`role_code`) USING BTREE,
  KEY `idx_roles_role_code` (`role_code`) USING BTREE,
  KEY `idx_roles_is_active` (`is_active`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='角色表';



/*Table structure for table `sms_codes` */

DROP TABLE IF EXISTS `sms_codes`;

CREATE TABLE `sms_codes` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机号',
  `code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '验证码',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '验证码类型：register-注册, login-登录',
  `is_used` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已使用',
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `used_time` datetime DEFAULT NULL COMMENT '使用时间',
  `ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户代理',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_phone_type` (`phone`,`type`) USING BTREE,
  KEY `idx_expire_time` (`expire_time`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='短信验证码表';



/*Table structure for table `student_answers` */

DROP TABLE IF EXISTS `student_answers`;

CREATE TABLE `student_answers` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `student_exam_id` bigint NOT NULL COMMENT '学生考试记录ID',
  `answer_content` json DEFAULT NULL COMMENT '学生整张试卷的答案(JSON格式)',
  `paper_content` json DEFAULT NULL COMMENT '学生答题时的试卷内容（包含题目和选项顺序）',
  `ip_address` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生作答时的IP地址',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `total_score` decimal(5,2) DEFAULT NULL COMMENT '总分',
  `is_graded` tinyint(1) DEFAULT '0' COMMENT '是否已评分',
  `graded_at` timestamp NULL DEFAULT NULL COMMENT '评分时间',
  `graded_by` bigint DEFAULT NULL COMMENT '评分人ID',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_student_exam_id` (`student_exam_id`) USING BTREE,
  CONSTRAINT `student_answers_ibfk_1` FOREIGN KEY (`student_exam_id`) REFERENCES `student_exams` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=261 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='学生答题记录表(整张试卷)';



/*Table structure for table `student_classes` */

DROP TABLE IF EXISTS `student_classes`;

CREATE TABLE `student_classes` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `class_id` bigint NOT NULL COMMENT '班级ID',
  `enrolled_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否有效',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_student_class` (`student_id`,`class_id`) USING BTREE,
  KEY `idx_student_id` (`student_id`) USING BTREE,
  KEY `idx_class_id` (`class_id`) USING BTREE,
  CONSTRAINT `student_classes_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `student_classes_ibfk_2` FOREIGN KEY (`class_id`) REFERENCES `classes` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=746 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='学生班级关联表';



/*Table structure for table `ip_access_rules` */

DROP TABLE IF EXISTS `ip_access_rules`;

CREATE TABLE `ip_access_rules` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rule_type` varchar(20) NOT NULL COMMENT 'WHITELIST / BLACKLIST',
  `cidr_or_ip` varchar(64) NOT NULL COMMENT '单 IPv4 或 CIDR',
  `description` varchar(500) DEFAULT NULL,
  `enabled` tinyint(1) DEFAULT '1',
  `sort_order` int DEFAULT '0',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_rule_type_enabled` (`rule_type`,`enabled`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='考试IP访问规则';

/*Table structure for table `student_exams` */

DROP TABLE IF EXISTS `student_exams`;

CREATE TABLE `student_exams` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `exam_id` bigint NOT NULL COMMENT '考试ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `attempt_number` int NOT NULL DEFAULT '1' COMMENT '尝试次数',
  `start_time` timestamp NULL DEFAULT NULL COMMENT '开始答题时间',
  `submit_time` timestamp NULL DEFAULT NULL COMMENT '提交时间',
  `total_score` decimal(5,2) DEFAULT NULL COMMENT '总分',
  `status` enum('NOT_STARTED','IN_PROGRESS','SUBMITTED','GRADED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'NOT_STARTED' COMMENT '答题状态',
  `time_spent_minutes` int DEFAULT NULL COMMENT '用时(分钟)',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否有效',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_graded` tinyint(1) DEFAULT '0' COMMENT '是否已判卷',
  `graded_at` timestamp NULL DEFAULT NULL COMMENT '判卷时间',
  `exam_start_client_ip` varchar(64) DEFAULT NULL COMMENT '开考时客户端IP（会话绑定）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_exam_student_attempt` (`exam_id`,`student_id`,`attempt_number`) USING BTREE,
  KEY `idx_exam_id` (`exam_id`) USING BTREE,
  KEY `idx_student_id` (`student_id`) USING BTREE,
  CONSTRAINT `student_exams_ibfk_1` FOREIGN KEY (`exam_id`) REFERENCES `exams` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `student_exams_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=160 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='学生考试记录表';



/*Table structure for table `teacher_courses` */

DROP TABLE IF EXISTS `teacher_courses`;

CREATE TABLE `teacher_courses` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `teacher_id` bigint NOT NULL COMMENT '教师ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_teacher_course` (`teacher_id`,`course_id`) USING BTREE,
  KEY `idx_teacher_id` (`teacher_id`) USING BTREE,
  KEY `idx_course_id` (`course_id`) USING BTREE,
  CONSTRAINT `fk_tc_course` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_tc_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='教师课程关联表';



/*Table structure for table `user_roles` */

DROP TABLE IF EXISTS `user_roles`;

CREATE TABLE `user_roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`) USING BTREE,
  KEY `idx_user_roles_user_id` (`user_id`) USING BTREE,
  KEY `idx_user_roles_role_id` (`role_id`) USING BTREE,
  CONSTRAINT `user_roles_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_roles_ibfk_2` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=1543 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='用户角色关联表';



/*Table structure for table `user_sessions` */

DROP TABLE IF EXISTS `user_sessions`;

CREATE TABLE `user_sessions` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `session_token` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话令牌',
  `refresh_token` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '刷新令牌',
  `ip_address` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户代理',
  `is_active` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否激活',
  `expires_at` datetime NOT NULL COMMENT '过期时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_session_token` (`session_token`(255)) USING BTREE,
  KEY `idx_refresh_token` (`refresh_token`(255)) USING BTREE,
  KEY `idx_expires_at` (`expires_at`) USING BTREE,
  KEY `idx_is_active` (`is_active`) USING BTREE,
  CONSTRAINT `user_sessions_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=294 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='用户会话表';



/*Table structure for table `users` */

DROP TABLE IF EXISTS `users`;

CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户姓名',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '加密后的密码',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '邮箱',
  `salt` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码盐值',
  `is_active` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否激活',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `class_id` bigint DEFAULT NULL COMMENT '班级ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `username` (`username`) USING BTREE,
  UNIQUE KEY `email` (`email`) USING BTREE,
  UNIQUE KEY `phone` (`phone`) USING BTREE,
  KEY `idx_username` (`username`) USING BTREE,
  KEY `idx_email` (`email`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE,
  KEY `idx_users_class_id` (`class_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1523 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='用户表';




/*
  data3 测试数据：各表 3～10 条；登录密码均为 123456（与 PasswordUtil：SHA-256(salt_utf8 + password_utf8) 后 Base64）
  盐值: Data3TestSalt_32bytes___________
*/

/*Data for the table `majors` */

insert  into `majors`(`id`,`major_code`,`major_name`,`description`,`is_active`,`created_at`,`updated_at`) values 
(1,'TEST-SE','测试-软件工程','测试专业数据',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,'TEST-CS','测试-计算机科学','测试专业数据',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,'TEST-AI','测试-人工智能','测试专业数据',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(4,'TEST-IS','测试-信息安全','测试专业数据',1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `users` */

insert  into `users`(`id`,`name`,`username`,`password`,`email`,`salt`,`is_active`,`last_login_time`,`create_time`,`update_time`,`phone`,`class_id`) values 
(1,'测试管理员','admin1','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','admin1@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00',NULL,NULL),
(2,'测试教师','teacher1','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','teacher1@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00',NULL,NULL),
(3,'测试学生一','student1','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','student1@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00','13800138001',1),
(4,'测试学生二','student2','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','student2@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00','13800138002',1),
(5,'测试学生三','student3','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','student3@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00','13800138003',1),
(6,'测试学生四','student4','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','student4@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00','13800138004',1),
(7,'测试学生五','student5','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','student5@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00','13800138005',1),
(8,'测试学生六','student6','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','student6@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00','13800138006',1),
(9,'测试学生七','student7','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','student7@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00','13800138007',1),
(10,'测试学生八','student8','5bTGjpEAHZN5yHsgiAA4c/oUAN9xbtF3oZLBNFKHBbg=','student8@test.local','Data3TestSalt_32bytes___________',1,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00','13800138008',1);

/*Data for the table `roles` */

insert  into `roles`(`id`,`role_name`,`role_code`,`description`,`is_active`,`create_time`,`update_time`) values 
(1,'超级管理员','SUPER_ADMIN','测试角色',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(6,'普通用户','USER','测试角色',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(7,'教师','TEACHER','测试角色',1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `classes` */

insert  into `classes`(`id`,`class_code`,`class_name`,`grade`,`major_id`,`class_number`,`teacher_id`,`description`,`max_students`,`current_students`,`is_active`,`created_at`,`updated_at`) values 
(1,'TEST-CLS-01','测试1班','2022',1,1,2,'测试班级',50,8,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,'TEST-CLS-02','测试2班','2022',1,2,2,'测试班级',50,0,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,'TEST-CLS-AI','测试人工智能班','2024',3,1,2,'测试班级',50,0,1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `courses` */

insert  into `courses`(`id`,`course_code`,`course_name`,`description`,`teacher_id`,`semester`,`academic_year`,`credits`,`is_active`,`created_at`,`updated_at`) values 
(1,'TEST-C01','测试课程-程序设计基础','测试课程描述',2,'2026春季','2025-2026',3,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,'TEST-C02','测试课程-数据结构','测试课程描述',2,'2026春季','2025-2026',4,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,'TEST-C03','测试课程-数据库','测试课程描述',2,'2026春季','2025-2026',3,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(4,'TEST-C04','测试课程-网络','测试课程描述',2,'2026春季','2025-2026',3,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(5,'TEST-C05','测试课程-机器学习导论','测试课程描述',2,'2026春季','2025-2026',4,1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `menus` */

insert  into `menus`(`id`,`menu_name`,`menu_code`,`parent_id`,`menu_type`,`path`,`component`,`icon`,`sort_order`,`is_active`,`description`,`create_time`,`update_time`) values 
(1,'系统管理','system',NULL,'menu','/admin',NULL,'Setting',1,1,'测试菜单','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,'仪表盘','dashboard',1,'menu','/admin/dashboard','admin/Dashboard','House',1,1,'测试菜单','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(4,'用户管理','user_management',1,'menu','/admin/users','admin/UserManagement','User',2,1,'测试菜单','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(5,'角色管理','role_management',1,'menu','/admin/roles','admin/RoleManagement','UserFilled',3,1,'测试菜单','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(6,'权限管理','permission_management',1,'menu','/admin/permissions','admin/PermissionManagement','Lock',4,1,'测试菜单','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(7,'菜单管理','menu_management',1,'menu','/admin/menus','admin/MenuManagement','Menu',5,1,'测试菜单','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(10,'个人资料','user_profile',1,'menu','/user/profile','user/Profile','User',6,1,'测试菜单','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(11,'新增用户','user:create',4,'button',NULL,NULL,NULL,1,1,'测试按钮','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(12,'编辑用户','user:edit',4,'button',NULL,NULL,NULL,2,1,'测试按钮','2026-04-12 10:00:00','2026-04-12 10:00:00'),
(13,'删除用户','user:delete',4,'button',NULL,NULL,NULL,3,1,'测试按钮','2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `permissions` */

insert  into `permissions`(`id`,`permission_name`,`permission_code`,`resource_type`,`action`,`description`,`is_active`,`create_time`) values 
(1,'查看系统配置','system:config:read','system','read','测试权限',1,'2026-04-12 10:00:00'),
(2,'修改系统配置','system:config:update','system','update','测试权限',1,'2026-04-12 10:00:00'),
(3,'查看系统日志','system:log:read','system','read','测试权限',1,'2026-04-12 10:00:00'),
(4,'创建用户','user:create','user','create','测试权限',1,'2026-04-12 10:00:00'),
(5,'查看用户','user:read','user','read','测试权限',1,'2026-04-12 10:00:00'),
(6,'修改用户','user:update','user','update','测试权限',1,'2026-04-12 10:00:00'),
(7,'删除用户','user:delete','user','delete','测试权限',1,'2026-04-12 10:00:00'),
(8,'分配角色','user:role:assign','user','update','测试权限',1,'2026-04-12 10:00:00'),
(9,'重置密码','user:password:reset','user','update','测试权限',1,'2026-04-12 10:00:00'),
(10,'创建角色','role:create','role','create','测试权限',1,'2026-04-12 10:00:00');

/*Data for the table `role_menus` */

insert  into `role_menus`(`id`,`role_id`,`menu_id`,`create_time`) values 
(1,1,1,'2026-04-12 10:00:00'),
(2,1,3,'2026-04-12 10:00:00'),
(3,1,4,'2026-04-12 10:00:00'),
(4,1,5,'2026-04-12 10:00:00'),
(5,1,6,'2026-04-12 10:00:00'),
(6,1,7,'2026-04-12 10:00:00'),
(7,1,10,'2026-04-12 10:00:00'),
(8,1,11,'2026-04-12 10:00:00'),
(9,1,12,'2026-04-12 10:00:00'),
(10,1,13,'2026-04-12 10:00:00');

/*Data for the table `role_permissions` */

insert  into `role_permissions`(`id`,`role_id`,`permission_id`,`create_time`) values 
(1,1,1,'2026-04-12 10:00:00'),
(2,1,2,'2026-04-12 10:00:00'),
(3,1,3,'2026-04-12 10:00:00'),
(4,1,4,'2026-04-12 10:00:00'),
(5,1,5,'2026-04-12 10:00:00'),
(6,1,6,'2026-04-12 10:00:00'),
(7,1,7,'2026-04-12 10:00:00'),
(8,1,8,'2026-04-12 10:00:00'),
(9,1,9,'2026-04-12 10:00:00'),
(10,1,10,'2026-04-12 10:00:00');

/*Data for the table `question_tags` */

insert  into `question_tags`(`id`,`name`,`color`,`description`,`is_active`,`created_at`,`updated_at`) values 
(23,'基础题','#67C23A','测试标签',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(24,'重点题','#E6A23C','测试标签',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(25,'难点题','#F56C6C','测试标签',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(26,'综合题','#909399','测试标签',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(27,'真题','#409EFF','测试标签',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(28,'模拟题','#9C27B0','测试标签',1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `knowledge_points` */

insert  into `knowledge_points`(`id`,`name`,`description`,`parent_id`,`level`,`sort_order`,`is_active`,`created_at`,`updated_at`) values 
(50,'计算机基础','测试知识点',NULL,1,1,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(51,'编程语言','测试知识点',NULL,1,2,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(52,'数据结构','测试知识点',NULL,1,3,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(53,'数据库','测试知识点',NULL,1,4,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(54,'网络技术','测试知识点',NULL,1,5,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(55,'软件工程','测试知识点',NULL,1,6,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(56,'Java基础','测试知识点',51,2,1,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(57,'Python基础','测试知识点',51,2,2,1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `questions` */

insert  into `questions`(`id`,`title`,`content`,`images`,`type`,`difficulty`,`points`,`options`,`correct_answer`,`programming_language`,`test_cases`,`tags`,`explanation`,`is_active`,`created_by`,`created_at`,`updated_at`) values 
(1,'测试单选题','下列哪项是 Java 关键字？',NULL,'SINGLE_CHOICE','EASY',2,'[{\"key\":\"A\",\"content\":\"class\",\"correct\":1},{\"key\":\"B\",\"content\":\"ClassName\",\"correct\":0}]','class',NULL,NULL,'基础题','测试解析',1,2,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,'测试多选题','下列哪些是线性结构？',NULL,'MULTIPLE_CHOICE','MEDIUM',3,'[{\"key\":\"A\",\"content\":\"数组\",\"correct\":1},{\"key\":\"B\",\"content\":\"链表\",\"correct\":1},{\"key\":\"C\",\"content\":\"图\",\"correct\":0}]','数组;链表',NULL,NULL,'重点题','测试解析',1,2,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,'测试判断题','数据库事务具有 ACID 特性。',NULL,'TRUE_FALSE','EASY',1,'[{\"key\":\"A\",\"content\":\"对\",\"correct\":1},{\"key\":\"B\",\"content\":\"错\",\"correct\":0}]','对',NULL,NULL,'基础题','测试解析',1,2,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(4,'测试主观题','简述时间复杂度含义。',NULL,'SUBJECTIVE','MEDIUM',5,NULL,'',NULL,NULL,'综合题','测试解析',1,2,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(5,'测试填空题','Java 中声明常量的关键字是____。',NULL,'FILL_BLANK','EASY',2,NULL,'final',NULL,NULL,'基础题','测试解析',1,2,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `question_knowledge_points` */

insert  into `question_knowledge_points`(`id`,`question_id`,`knowledge_point_id`,`is_active`,`created_at`,`updated_at`) values 
(1,1,56,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,2,52,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,3,53,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(4,4,52,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(5,5,56,1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `question_courses` */

insert  into `question_courses`(`id`,`question_id`,`course_id`,`is_active`,`created_at`,`updated_at`) values 
(1,1,1,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,2,1,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,3,1,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(4,4,1,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(5,5,1,1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `papers` */

insert  into `papers`(`id`,`paper_code`,`paper_name`,`description`,`class_id`,`course_id`,`questions`,`teacher_id`,`total_questions`,`total_points`,`duration_minutes`,`difficulty_distribution`,`question_type_distribution`,`is_active`,`created_at`,`updated_at`) values 
(1,'TEST-PAPER-001','测试试卷A','测试试卷',1,1,'[{\"points\":2,\"questionId\":1,\"questionOrder\":1},{\"points\":3,\"questionId\":2,\"questionOrder\":2},{\"points\":1,\"questionId\":3,\"questionOrder\":3},{\"points\":5,\"questionId\":4,\"questionOrder\":4},{\"points\":2,\"questionId\":5,\"questionOrder\":5}]',2,5,13,60,'{\"EASY\":2,\"MEDIUM\":2,\"HARD\":1}','{\"SINGLE_CHOICE\":1,\"MULTIPLE_CHOICE\":1,\"TRUE_FALSE\":1,\"SUBJECTIVE\":1,\"FILL_BLANK\":1}',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,'TEST-PAPER-002','测试试卷B','测试试卷',2,2,'[{\"points\":2,\"questionId\":1,\"questionOrder\":1},{\"points\":3,\"questionId\":2,\"questionOrder\":2},{\"points\":1,\"questionId\":3,\"questionOrder\":3}]',2,3,6,60,'{\"EASY\":2,\"MEDIUM\":1}','{\"SINGLE_CHOICE\":1,\"MULTIPLE_CHOICE\":1,\"TRUE_FALSE\":1}',1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,'TEST-PAPER-003','测试试卷C','测试试卷',3,5,'[{\"points\":2,\"questionId\":1,\"questionOrder\":1},{\"points\":5,\"questionId\":4,\"questionOrder\":2}]',2,2,7,45,'{\"EASY\":1,\"MEDIUM\":1}','{\"SINGLE_CHOICE\":1,\"SUBJECTIVE\":1}',1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `class_courses` */

insert  into `class_courses`(`id`,`class_id`,`course_id`,`semester`,`academic_year`,`is_active`,`created_at`) values 
(1,1,1,'2026春季','2025-2026',1,'2026-04-12 10:00:00'),
(2,1,2,'2026春季','2025-2026',1,'2026-04-12 10:00:00'),
(3,2,1,'2026春季','2025-2026',1,'2026-04-12 10:00:00'),
(4,2,3,'2026春季','2025-2026',1,'2026-04-12 10:00:00'),
(5,3,5,'2026春季','2025-2026',1,'2026-04-12 10:00:00');

/*Data for the table `teacher_courses` */

insert  into `teacher_courses`(`id`,`teacher_id`,`course_id`,`is_active`,`created_at`,`updated_at`) values 
(1,2,1,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,2,2,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,2,3,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(4,2,4,1,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(5,2,5,1,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `exams` */

insert  into `exams`(`id`,`exam_code`,`exam_name`,`description`,`paper_id`,`class_id`,`teacher_id`,`course_id`,`start_time`,`end_time`,`duration_minutes`,`max_attempts`,`is_random_order`,`is_random_options`,`allow_review`,`status`,`is_active`,`created_at`,`updated_at`,`student_count`,`participated_count`) values 
(1,'TEST-EXAM-001','测试考试-期中A','测试考试',1,1,2,1,'2026-04-20 09:00:00','2026-04-20 11:00:00',120,1,1,1,1,'SCHEDULED',1,'2026-04-12 10:00:00','2026-04-12 10:00:00',8,0),
(2,'TEST-EXAM-002','测试考试-期中B','测试考试',2,2,2,2,'2026-04-21 09:00:00','2026-04-21 11:00:00',90,1,1,1,1,'DRAFT',1,'2026-04-12 10:00:00','2026-04-12 10:00:00',0,0),
(3,'TEST-EXAM-003','测试考试-随堂C','测试考试',3,3,2,5,'2026-04-22 14:00:00','2026-04-22 15:30:00',90,1,1,1,1,'DRAFT',1,'2026-04-12 10:00:00','2026-04-12 10:00:00',0,0);

/*Data for the table `student_classes` */

insert  into `student_classes`(`id`,`student_id`,`class_id`,`enrolled_at`,`is_active`,`created_at`) values 
(1,3,1,'2026-04-12 10:00:00',1,'2026-04-12 10:00:00'),
(2,4,1,'2026-04-12 10:00:00',1,'2026-04-12 10:00:00'),
(3,5,1,'2026-04-12 10:00:00',1,'2026-04-12 10:00:00'),
(4,6,1,'2026-04-12 10:00:00',1,'2026-04-12 10:00:00'),
(5,7,1,'2026-04-12 10:00:00',1,'2026-04-12 10:00:00'),
(6,8,1,'2026-04-12 10:00:00',1,'2026-04-12 10:00:00'),
(7,9,1,'2026-04-12 10:00:00',1,'2026-04-12 10:00:00'),
(8,10,1,'2026-04-12 10:00:00',1,'2026-04-12 10:00:00');

/*Data for the table `user_roles` */

insert  into `user_roles`(`id`,`user_id`,`role_id`,`create_time`) values 
(1,1,1,'2026-04-12 10:00:00'),
(2,2,7,'2026-04-12 10:00:00'),
(3,3,6,'2026-04-12 10:00:00'),
(4,4,6,'2026-04-12 10:00:00'),
(5,5,6,'2026-04-12 10:00:00'),
(6,6,6,'2026-04-12 10:00:00'),
(7,7,6,'2026-04-12 10:00:00'),
(8,8,6,'2026-04-12 10:00:00'),
(9,9,6,'2026-04-12 10:00:00'),
(10,10,6,'2026-04-12 10:00:00');

/*Data for the table `sms_codes` */

insert  into `sms_codes`(`id`,`phone`,`code`,`type`,`is_used`,`expire_time`,`create_time`,`used_time`,`ip_address`,`user_agent`) values 
(1,'13800138901','123456','register',0,'2026-04-13 10:00:00','2026-04-12 10:00:00',NULL,'127.0.0.1','test'),
(2,'13800138902','234567','login',0,'2026-04-13 10:00:00','2026-04-12 10:00:00',NULL,'127.0.0.1','test'),
(3,'13800138903','345678','register',0,'2026-04-13 10:00:00','2026-04-12 10:00:00',NULL,'127.0.0.1','test');

/*Data for the table `student_exams` */

insert  into `student_exams`(`id`,`exam_id`,`student_id`,`attempt_number`,`start_time`,`submit_time`,`total_score`,`status`,`time_spent_minutes`,`is_active`,`created_at`,`updated_at`,`is_graded`,`graded_at`,`exam_start_client_ip`) values 
(1,1,3,1,NULL,NULL,NULL,'NOT_STARTED',NULL,1,'2026-04-12 10:00:00','2026-04-12 10:00:00',0,NULL,NULL),
(2,1,4,1,NULL,NULL,NULL,'NOT_STARTED',NULL,1,'2026-04-12 10:00:00','2026-04-12 10:00:00',0,NULL,NULL),
(3,1,5,1,NULL,NULL,NULL,'NOT_STARTED',NULL,1,'2026-04-12 10:00:00','2026-04-12 10:00:00',0,NULL,NULL);

/*Data for the table `student_answers` */

insert  into `student_answers`(`id`,`student_exam_id`,`answer_content`,`paper_content`,`ip_address`,`created_at`,`updated_at`,`total_score`,`is_graded`,`graded_at`) values 
(1,1,'{}',NULL,'127.0.0.1','2026-04-12 10:00:00','2026-04-12 10:00:00',NULL,0,NULL),
(2,2,'{}',NULL,'127.0.0.1','2026-04-12 10:00:00','2026-04-12 10:00:00',NULL,0,NULL),
(3,3,'{}',NULL,'127.0.0.1','2026-04-12 10:00:00','2026-04-12 10:00:00',NULL,0,NULL);

/*Data for the table `grading_results` */

insert  into `grading_results`(`id`,`exam_id`,`student_id`,`student_exam_id`,`exam_name`,`student_name`,`exam_start_time`,`grading_data`,`total_score`,`is_grading_completed`,`graded_at`,`graded_by`,`created_at`,`updated_at`) values 
(1,1,3,1,'测试考试-期中A','测试学生一','2026-04-20 09:00:00','{}',0.00,0,NULL,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(2,1,4,2,'测试考试-期中A','测试学生二','2026-04-20 09:00:00','{}',0.00,0,NULL,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00'),
(3,1,5,3,'测试考试-期中A','测试学生三','2026-04-20 09:00:00','{}',0.00,0,NULL,NULL,'2026-04-12 10:00:00','2026-04-12 10:00:00');

/*Data for the table `user_sessions` */

insert  into `user_sessions`(`id`,`user_id`,`session_token`,`refresh_token`,`ip_address`,`user_agent`,`is_active`,`expires_at`,`create_time`) values 
(1,1,'test-session-token-admin-1','test-refresh-1','127.0.0.1','test-agent',0,'2026-05-12 10:00:00','2026-04-12 10:00:00'),
(2,2,'test-session-token-teacher-1','test-refresh-2','127.0.0.1','test-agent',0,'2026-05-12 10:00:00','2026-04-12 10:00:00'),
(3,3,'test-session-token-student-1','test-refresh-3','127.0.0.1','test-agent',0,'2026-05-12 10:00:00','2026-04-12 10:00:00');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
