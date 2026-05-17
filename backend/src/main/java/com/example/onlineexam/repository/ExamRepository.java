package com.example.onlineexam.repository;

import com.example.onlineexam.entity.Exam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 考试Repository
 */
@Repository
public interface ExamRepository extends JpaRepository<Exam, Long>, JpaSpecificationExecutor<Exam> {
    // 新增：按班级ID列表 + 课程ID列表查询考试（无筛选时使用）
    List<Exam> findByClassIdInAndCourseIdInAndIsActiveTrueOrderByStartTimeDesc(List<Long> classIds, Set<Long> courseIds);

    // 新增：按班级ID列表 + 单个课程ID查询考试（有筛选时使用）
    List<Exam> findByClassIdInAndCourseIdAndIsActiveTrueOrderByStartTimeDesc(List<Long> classIds, Long courseId);
    // 原关键词查询（增加status参数）
    Page<Exam> findByTeacherIdAndIsActiveTrueAndStatusAndExamNameContainingIgnoreCase(
            Long teacherId, Exam.ExamStatus status, String keyword, Pageable pageable);

    // 原关键词查询（无status参数，保持兼容）
    Page<Exam> findByTeacherIdAndIsActiveTrueAndExamNameContainingIgnoreCase(
            Long teacherId, String keyword, Pageable pageable);

    // 无关键词但有status的查询
    Page<Exam> findByTeacherIdAndIsActiveTrueAndStatus(
            Long teacherId, Exam.ExamStatus status, Pageable pageable);

    /**
     * 根据教师ID分页查询考试
     */
    Page<Exam> findByTeacherIdAndIsActiveTrueOrderByCreatedAtDesc(Long teacherId, Pageable pageable);
    
    /**
     * 根据班级ID查询考试
     */
    List<Exam> findByClassIdAndIsActiveTrueOrderByCreatedAtDesc(Long classId);
    
    /**
     * 根据考试代码查询
     */
    Optional<Exam> findByExamCodeAndIsActiveTrue(String examCode);
    
    /**
     * 根据状态查询考试
     */
    List<Exam> findByStatusAndIsActiveTrueOrderByStartTimeAsc(Exam.ExamStatus status);
    
    /**
     * 查询即将开始的考试
     */
    @Query("SELECT e FROM Exam e WHERE e.status = 'SCHEDULED' AND e.startTime <= :currentTime AND e.isActive = true")
    List<Exam> findExamsToStart(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 查询已结束的考试
     */
    @Query("SELECT e FROM Exam e WHERE e.status = 'ONGOING' AND e.endTime <= :currentTime AND e.isActive = true")
    List<Exam> findExamsToEnd(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根据关键词搜索考试
     */
    @Query("SELECT e FROM Exam e WHERE e.teacherId = :teacherId AND e.isActive = true " +
           "AND (e.examName LIKE %:keyword% OR e.examCode LIKE %:keyword%) " +
           "ORDER BY e.createdAt DESC")
    Page<Exam> findByKeyword(@Param("teacherId") Long teacherId, @Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 统计教师创建的考试数量
     */
    long countByTeacherIdAndIsActiveTrue(Long teacherId);
    
    /**
     * 统计班级的考试数量
     */
    long countByClassIdAndIsActiveTrue(Long classId);

    /**
     * 统计班级关联的考试总数（含已停用，用于删除前校验）
     */
    long countByClassId(Long classId);
    
    /**
     * 根据班级ID列表查询考试
     */
    List<Exam> findByClassIdInAndIsActiveTrueOrderByStartTimeDesc(List<Long> classIds);
    
    /**
     * 根据状态统计考试数量
     */
    long countByStatusAndIsActiveTrue(Exam.ExamStatus status);
    
    /**
     * 根据教师ID查询考试
     */
    List<Exam> findByTeacherIdAndIsActiveTrue(Long teacherId);
    
    /**
     * 根据教师ID查询考试（按创建时间降序）
     */
    List<Exam> findByTeacherIdAndIsActiveTrueOrderByCreatedAtDesc(Long teacherId);

    /**
     * 按课程 ID 查询全部考试（含已停用），用于删除课程时级联清理
     */
    List<Exam> findByCourseId(Long courseId);

    /**
     * 是否存在指定课程下、仍处于激活且「进行中」的考试（删除课程前用于拦截）
     */
    boolean existsByCourseIdAndStatusAndIsActiveTrue(Long courseId, Exam.ExamStatus status);
}
