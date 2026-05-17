package com.example.onlineexam.repository;

import com.example.onlineexam.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * 题目数据访问层，提供题目的持久化、筛选与统计查询。
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    long countByIsActiveTrue();

    /**
     * 批量筛选题型+难度的题目总数（用于分页总数计算）
     */
    @Query("SELECT COUNT(q) FROM Question q WHERE q.isActive = true " +
            "AND (:types IS NULL OR q.type IN :types) " +
            "AND (:difficulties IS NULL OR q.difficulty IN :difficulties) " +
            "AND (:keyword IS NULL OR q.title LIKE %:keyword% OR q.content LIKE %:keyword%) " +
            "AND (:questionIds IS NULL OR q.id IN :questionIds)")
    long countByBatchFilters(
            @Param("types") List<Question.QuestionType> types,
            @Param("difficulties") List<Question.DifficultyLevel> difficulties,
            @Param("keyword") String keyword,
            @Param("questionIds") Set<Long> questionIds);

    /**
     * 批量筛选题型+难度的题目分页查询（用于获取当前页数据）
     */
    @Query("SELECT q FROM Question q WHERE q.isActive = true " +
            "AND (:types IS NULL OR q.type IN :types) " +
            "AND (:difficulties IS NULL OR q.difficulty IN :difficulties) " +
            "AND (:keyword IS NULL OR q.title LIKE %:keyword% OR q.content LIKE %:keyword%) " +
            "AND (:questionIds IS NULL OR q.id IN :questionIds)")
    Page<Question> findByBatchFilters(
            @Param("types") List<Question.QuestionType> types,
            @Param("difficulties") List<Question.DifficultyLevel> difficulties,
            @Param("keyword") String keyword,
            @Param("questionIds") Set<Long> questionIds,
            Pageable pageable);

    // 按题目ID列表统计总数
    long countByIdIn(Set<Long> questionIds);

    // 按题目ID列表和类型统计数量
    long countByIdInAndType(Set<Long> questionIds, Question.QuestionType type);

    /**
     * 统计符合基础过滤条件（类型、难度、关键词）的题目总数
     */
    @Query("SELECT COUNT(q) FROM Question q " +
            "WHERE q.isActive = true AND " +
            "(:type IS NULL OR q.type = :type) AND " +
            "(:difficulty IS NULL OR q.difficulty = :difficulty) AND " +
            "(:keyword IS NULL OR q.title LIKE %:keyword% OR q.content LIKE %:keyword% OR q.tags LIKE %:keyword%)")
    long countByFilters(@Param("type") Question.QuestionType type,
                        @Param("difficulty") Question.DifficultyLevel difficulty,
                        @Param("keyword") String keyword);

    /**
     * 统计符合基础过滤条件且属于指定ID列表（课程关联题目ID）的题目总数
     */
    @Query("SELECT COUNT(q) FROM Question q " +
            "WHERE q.isActive = true AND " +
            "(:type IS NULL OR q.type = :type) AND " +
            "(:difficulty IS NULL OR q.difficulty = :difficulty) AND " +
            "(:keyword IS NULL OR q.title LIKE %:keyword% OR q.content LIKE %:keyword% OR q.tags LIKE %:keyword%) AND " +
            "q.id IN :questionIds")
    long countByFiltersAndIds(@Param("type") Question.QuestionType type,
                              @Param("difficulty") Question.DifficultyLevel difficulty,
                              @Param("keyword") String keyword,
                              @Param("questionIds") Set<Long> questionIds);

    /**
     * 同时满足基础条件和课程关联的分页查询
     */
    @Query("SELECT q FROM Question q " +
            "WHERE q.isActive = true AND " +
            "(:type IS NULL OR q.type = :type) AND " +
            "(:difficulty IS NULL OR q.difficulty = :difficulty) AND " +
            "(:keyword IS NULL OR q.title LIKE %:keyword% OR q.content LIKE %:keyword% OR q.tags LIKE %:keyword%) AND " +
            "q.id IN :questionIds") // 课程关联的题目ID
    Page<Question> findByFiltersAndIds(
            @Param("type") Question.QuestionType type,
            @Param("difficulty") Question.DifficultyLevel difficulty,
            @Param("keyword") String keyword,
            @Param("questionIds") Set<Long> questionIds,
            Pageable pageable); // 分页参数
    Page<Question> findByIsActiveTrue(Pageable pageable);
    
    @Query("SELECT q FROM Question q WHERE q.isActive = true AND " +
           "(q.title LIKE %:keyword% OR q.content LIKE %:keyword% OR q.tags LIKE %:keyword%)")
    Page<Question> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT q FROM Question q WHERE q.isActive = true AND q.type = :type")
    Page<Question> findByType(@Param("type") Question.QuestionType type, Pageable pageable);
    
    @Query("SELECT q FROM Question q WHERE q.isActive = true AND q.difficulty = :difficulty")
    Page<Question> findByDifficulty(@Param("difficulty") Question.DifficultyLevel difficulty, Pageable pageable);
    
    // knowledge_point_id 字段已删除，改用 question_knowledge_points 关联表
    // @Query("SELECT q FROM Question q WHERE q.isActive = true AND q.knowledgePointId = :knowledgePointId")
    // Page<Question> findByKnowledgePointId(@Param("knowledgePointId") Long knowledgePointId, Pageable pageable);
    
    @Query("SELECT q FROM Question q " +
           "WHERE q.isActive = true AND q.createdBy = :createdBy")
    Page<Question> findByCreatedBy(@Param("createdBy") Long createdBy, Pageable pageable);
    
    @Query("SELECT q FROM Question q " +
           "WHERE q.isActive = true AND " +
           "(:type IS NULL OR q.type = :type) AND " +
           "(:difficulty IS NULL OR q.difficulty = :difficulty) AND " +
           "(:keyword IS NULL OR q.title LIKE %:keyword% OR q.content LIKE %:keyword% OR q.tags LIKE %:keyword%)")
    Page<Question> findByFilters(@Param("type") Question.QuestionType type,
                                @Param("difficulty") Question.DifficultyLevel difficulty,
                                @Param("keyword") String keyword,
                                Pageable pageable);
    
    @Query("SELECT COUNT(q) FROM Question q WHERE q.isActive = true AND q.type = :type")
    long countByType(@Param("type") Question.QuestionType type);
    
    @Query("SELECT COUNT(q) FROM Question q WHERE q.isActive = true AND q.difficulty = :difficulty")
    long countByDifficulty(@Param("difficulty") Question.DifficultyLevel difficulty);
    
    @Query("SELECT COUNT(q) FROM Question q WHERE q.isActive = true AND q.createdBy = :createdBy")
    long countByCreatedBy(@Param("createdBy") Long createdBy);
    
    /**
     * 根据题型和课程ID查询题目（通过关联表）
     */
    @Query("SELECT q FROM Question q JOIN QuestionCourse qc ON q.id = qc.questionId WHERE q.isActive = true AND q.type = :type AND qc.courseId = :courseId AND qc.isActive = true")
    List<Question> findByTypeAndCourseIdAndIsActiveTrue(@Param("type") Question.QuestionType type, @Param("courseId") Long courseId);
    
    /**
     * 根据课程ID查询题目（通过关联表）
     */
    @Query("SELECT q FROM Question q JOIN QuestionCourse qc ON q.id = qc.questionId WHERE q.isActive = true AND qc.courseId = :courseId AND qc.isActive = true")
    List<Question> findByCourseIdAndIsActiveTrue(@Param("courseId") Long courseId);
    
    /**
     * 根据课程ID和难度查询题目（通过关联表）
     */
    @Query("SELECT q FROM Question q JOIN QuestionCourse qc ON q.id = qc.questionId WHERE q.isActive = true AND qc.courseId = :courseId AND q.difficulty = :difficulty AND qc.isActive = true")
    List<Question> findByCourseIdAndDifficultyAndIsActiveTrue(@Param("courseId") Long courseId, @Param("difficulty") Question.DifficultyLevel difficulty);
    
    /**
     * 根据课程ID、题型和难度查询题目（通过关联表）
     */
    @Query("SELECT q FROM Question q JOIN QuestionCourse qc ON q.id = qc.questionId WHERE q.isActive = true AND qc.courseId = :courseId AND q.type = :type AND q.difficulty = :difficulty AND qc.isActive = true")
    List<Question> findByCourseIdAndTypeAndDifficultyAndIsActiveTrue(@Param("courseId") Long courseId, @Param("type") Question.QuestionType type, @Param("difficulty") Question.DifficultyLevel difficulty);
    
    /**
     * 根据题目ID列表查询题目
     */
    List<Question> findByIdIn(List<Long> questionIds);
}
