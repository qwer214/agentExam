package com.example.onlineexam.service;

import com.example.onlineexam.dto.PageResponse;
import com.example.onlineexam.dto.PaperGenerationRequest;
import com.example.onlineexam.dto.PaperManualCreateRequest;
import com.example.onlineexam.dto.PaperResponse;
import com.example.onlineexam.entity.*;
import com.example.onlineexam.exception.BusinessException;
import com.example.onlineexam.exception.ErrorCode;
import com.example.onlineexam.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 试卷生成服务
 */
@Service
@RequiredArgsConstructor
public class PaperGenerationService {
    
    private final PaperRepository paperRepository;
    private final QuestionRepository questionRepository;
    private final ClassRepository classRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    /**
     * 手动创建试卷（核心方法）
     */
    @Transactional
    public PaperResponse createPaperManual(PaperManualCreateRequest request, Long teacherId) {
        // 1. 基础校验
        // 验证课程是否存在
        courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND, "课程不存在"));

        // 验证班级（如果传入）
        if (request.getClassId() != null) {
            classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND, "班级不存在"));
        }

        // 验证题目列表非空且顺序唯一
        List<PaperManualCreateRequest.PaperManualQuestion> manualQuestions = request.getQuestions();
        if (manualQuestions.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请至少选择一道题目");
        }

        // 验证题目顺序唯一性
        Set<Integer> orderSet = new HashSet<>();
        for (PaperManualCreateRequest.PaperManualQuestion manualQ : manualQuestions) {
            if (!orderSet.add(manualQ.getQuestionOrder())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "题目顺序不能重复");
            }
        }

        // 验证总分与题目分值总和一致
        int sumPoints = manualQuestions.stream()
                .mapToInt(PaperManualCreateRequest.PaperManualQuestion::getPoints)
                .sum();
        if (sumPoints != request.getTotalPoints()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "题目分值总和与总分不一致（当前总和：" + sumPoints + "，设置总分：" + request.getTotalPoints() + "）");
        }

        // 2. 验证所有题目存在且属于当前课程、状态有效
        List<Long> questionIds = manualQuestions.stream()
                .map(PaperManualCreateRequest.PaperManualQuestion::getQuestionId)
                .collect(Collectors.toList());

        List<Question> dbQuestions = questionRepository.findAllById(questionIds);
        if (dbQuestions.size() != questionIds.size()) {
            throw new BusinessException(ErrorCode.QUESTION_NOT_FOUND, "部分题目不存在或已被删除");
        }

        // 验证题目所属课程和状态
        //for (Question question : dbQuestions) {
        //    if (!question.getCourseId().equals(request.getCourseId())) {
        //        throw new BusinessException(ErrorCode.PARAM_ERROR, "题目[" + question.getTitle() + "]不属于当前课程");
        //    }
        //    if (!question.getIsActive()) {
        //        throw new BusinessException(ErrorCode.PARAM_ERROR, "题目[" + question.getTitle() + "]已失效");
        //    }
        //}

        // 3. 创建试卷主记录
        Paper paper = new Paper();
        paper.setPaperCode(generatePaperCode());
        paper.setPaperName(request.getPaperName());
        paper.setDescription(request.getDescription());
        paper.setClassId(request.getClassId());
        paper.setCourseId(request.getCourseId());
        paper.setTeacherId(teacherId);
        paper.setDurationMinutes(request.getDurationMinutes());
        paper.setTotalQuestions(manualQuestions.size());
        paper.setTotalPoints(request.getTotalPoints());

        // 构建题型分布（自动统计）
        Map<String, Integer> typeDistribution = dbQuestions.stream()
                .collect(Collectors.groupingBy(q -> q.getType().name(), Collectors.counting()))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().intValue()));
        paper.setQuestionTypeDistribution(convertMapToJson(typeDistribution));

        // 构建难度分布（自动统计）
        Map<String, Integer> difficultyDistribution = dbQuestions.stream()
                .collect(Collectors.groupingBy(q -> q.getDifficulty().name(), Collectors.counting()))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().intValue()));
        paper.setDifficultyDistribution(convertMapToJson(difficultyDistribution));

        paper.setIsActive(true);
        paper.setCreatedAt(LocalDateTime.now());

        Paper savedPaper = paperRepository.save(paper);

        // 4. 保存试卷-题目关联关系（复用现有逻辑，存储到paper.questions字段）
        List<Map<String, Object>> questionList = manualQuestions.stream()
                .map(manualQ -> {
                    Map<String, Object> questionData = new HashMap<>();
                    questionData.put("questionId", manualQ.getQuestionId());
                    questionData.put("questionOrder", manualQ.getQuestionOrder());
                    questionData.put("points", manualQ.getPoints());
                    return questionData;
                })
                .collect(Collectors.toList());

        savedPaper.setQuestions(questionList);
        paperRepository.save(savedPaper);

        // 5. 返回结果
        return convertToResponse(savedPaper);
    }


    /**
     * 生成试卷
     */
    @Transactional
    public PaperResponse generatePaper(PaperGenerationRequest request, Long teacherId) {
        // 验证课程是否存在
        courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND, "课程不存在"));
        
        // 如果提供了班级ID，验证班级是否存在
        if (request.getClassId() != null) {
            classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND, "班级不存在"));
        }
        
        // 创建试卷前，校验组卷参数，避免“超配后随机丢弃”
        validateGenerationStrategy(request);

        // 创建试卷
        Paper paper = new Paper();
        paper.setPaperCode(generatePaperCode());
        paper.setPaperName(request.getPaperName());
        paper.setDescription(request.getDescription());
        paper.setClassId(request.getClassId()); // 可以为null，试卷可以被多个班级使用
        paper.setCourseId(request.getCourseId());
        paper.setTeacherId(teacherId);
        paper.setDurationMinutes(request.getDurationMinutes());
        paper.setTotalQuestions(request.getTotalQuestions());
        paper.setTotalPoints(request.getTotalPoints());
        paper.setDifficultyDistribution(convertMapToJson(request.getDifficultyDistribution()));
        paper.setQuestionTypeDistribution(convertMapToJson(request.getQuestionTypeDistribution()));
        paper.setIsActive(true);
        paper.setCreatedAt(LocalDateTime.now());
        
        Paper savedPaper = paperRepository.save(paper);
        
        // 智能选题
        List<Question> selectedQuestions = selectQuestions(request);
        
        // 保存试卷题目关联
        savePaperQuestions(savedPaper.getId(), selectedQuestions, request);
        
        // 更新试卷统计信息
        updatePaperStatistics(savedPaper.getId());
        
        return convertToResponse(savedPaper);
    }

    private void validateGenerationStrategy(PaperGenerationRequest request) {
        Integer totalQuestions = request.getTotalQuestions();
        Integer totalPoints = request.getTotalPoints();

        if (totalQuestions == null || totalQuestions <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "总题目数不能为空");
        }
        if (totalPoints == null || totalPoints <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "总分不能为空");
        }

        // 题型数量之和必须等于总题数
        if (request.getQuestionTypeDistribution() != null && !request.getQuestionTypeDistribution().isEmpty()) {
            int typeSum = request.getQuestionTypeDistribution().values().stream()
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();
            if (typeSum != totalQuestions) {
                throw new BusinessException(ErrorCode.PARAM_ERROR,
                        String.format("题型数量之和必须等于总题目数：题型合计%d，总题目数%d", typeSum, totalQuestions));
            }
        }

        // 难度数量之和必须等于总题数
        if (request.getDifficultyDistribution() != null && !request.getDifficultyDistribution().isEmpty()) {
            int diffSum = request.getDifficultyDistribution().values().stream()
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();
            if (diffSum != totalQuestions) {
                throw new BusinessException(ErrorCode.PARAM_ERROR,
                        String.format("难度数量之和必须等于总题目数：难度合计%d，总题目数%d", diffSum, totalQuestions));
            }
        }

        // 若提供了题型单题分值，则校验题型总分是否与总分一致
        if (request.getQuestionTypePoints() != null && !request.getQuestionTypePoints().isEmpty()) {
            if (request.getQuestionTypeDistribution() == null || request.getQuestionTypeDistribution().isEmpty()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "设置了题型分值时，必须同时设置题型数量");
            }

            int calculatedTotal = 0;
            for (Map.Entry<String, Integer> entry : request.getQuestionTypeDistribution().entrySet()) {
                String type = entry.getKey();
                int count = entry.getValue() != null ? entry.getValue() : 0;
                if (count <= 0) continue;

                Integer pointsPerQuestion = request.getQuestionTypePoints().get(type);
                if (pointsPerQuestion == null || pointsPerQuestion <= 0) {
                    throw new BusinessException(ErrorCode.PARAM_ERROR,
                            String.format("题型[%s]数量为%d题，请设置该题型的单题分值", type, count));
                }
                calculatedTotal += count * pointsPerQuestion;
            }

            if (calculatedTotal != totalPoints) {
                throw new BusinessException(ErrorCode.PARAM_ERROR,
                        String.format("题型分值计算的总分为%d，与设置的总分%d不一致", calculatedTotal, totalPoints));
            }
        }
    }
    
    /**
     * 智能选题算法 - 按题型顺序组织试卷
     */
    private List<Question> selectQuestions(PaperGenerationRequest request) {
        List<Question> allQuestions = questionRepository.findByCourseIdAndIsActiveTrue(request.getCourseId());
        if (allQuestions == null) allQuestions = new ArrayList<>();

        Map<String, Integer> typeDistribution = request.getQuestionTypeDistribution();
        Map<String, Integer> difficultyDistribution = request.getDifficultyDistribution();

        // 题型顺序：单选 → 多选 → 判断 → 填空 → 主观 → 程序
        String[] questionTypeOrder = {
                "SINGLE_CHOICE",
                "MULTIPLE_CHOICE",
                "TRUE_FALSE",
                "FILL_BLANK",
                "SUBJECTIVE",
                "PROGRAMMING"
        };

        // 允许的难度（由 difficultyDistribution 的 key 决定）
        Map<Question.DifficultyLevel, Integer> remainingDifficultyQuota = new EnumMap<>(Question.DifficultyLevel.class);
        if (difficultyDistribution != null && !difficultyDistribution.isEmpty()) {
            for (Map.Entry<String, Integer> entry : difficultyDistribution.entrySet()) {
                try {
                    Question.DifficultyLevel level = Question.DifficultyLevel.valueOf(entry.getKey());
                    remainingDifficultyQuota.put(level, Math.max(0, entry.getValue() != null ? entry.getValue() : 0));
                } catch (IllegalArgumentException ignored) {
                    // 忽略非法难度
                }
            }
        }

        // 预分组：type -> difficulty -> List<Question>
        Map<Question.QuestionType, Map<Question.DifficultyLevel, List<Question>>> pool = allQuestions.stream()
                .filter(q -> q.getType() != null && q.getDifficulty() != null)
                .collect(Collectors.groupingBy(
                        Question::getType,
                        Collectors.groupingBy(Question::getDifficulty)
                ));

        // 打散每个小池子的顺序
        for (Map<Question.DifficultyLevel, List<Question>> byDiff : pool.values()) {
            for (List<Question> list : byDiff.values()) {
                Collections.shuffle(list);
            }
        }

        List<Question> selected = new ArrayList<>();
        Set<Long> selectedIds = new HashSet<>();

        // 如果指定了题型分布：严格按题型数量选
        if (typeDistribution != null && !typeDistribution.isEmpty()) {
            for (String typeKey : questionTypeOrder) {
                Integer need = typeDistribution.get(typeKey);
                if (need == null || need <= 0) continue;

                Question.QuestionType type;
                try {
                    type = Question.QuestionType.valueOf(typeKey);
                } catch (IllegalArgumentException e) {
                    continue;
                }

                for (int i = 0; i < need; i++) {
                    Question picked = pickOneQuestionWithDifficultyQuota(type, pool, remainingDifficultyQuota, selectedIds);
                    if (picked == null) {
                        throw new BusinessException(
                                ErrorCode.PARAM_ERROR,
                                buildInsufficientMessage(type, need, pool, remainingDifficultyQuota)
                        );
                    }
                    selected.add(picked);
                    selectedIds.add(picked.getId());
                }
            }
        } else {
            // 未指定题型分布：只按难度配额（若有）随机选 totalQuestions
            int need = request.getTotalQuestions();
            for (int i = 0; i < need; i++) {
                Question picked = pickOneAnyTypeWithDifficultyQuota(pool, remainingDifficultyQuota, selectedIds);
                if (picked == null) {
                    throw new BusinessException(
                            ErrorCode.PARAM_ERROR,
                            "题库题目不足，无法满足你设置的难度数量要求"
                    );
                }
                selected.add(picked);
                selectedIds.add(picked.getId());
            }
        }

        // 最终数量保障（validate 已保证总数一致）
        return selected.stream().limit(request.getTotalQuestions()).collect(Collectors.toList());
    }

    private Question pickOneQuestionWithDifficultyQuota(
            Question.QuestionType type,
            Map<Question.QuestionType, Map<Question.DifficultyLevel, List<Question>>> pool,
            Map<Question.DifficultyLevel, Integer> remainingDifficultyQuota,
            Set<Long> selectedIds
    ) {
        Map<Question.DifficultyLevel, List<Question>> byDiff = pool.getOrDefault(type, Collections.emptyMap());

        // 有难度配额就按配额挑；没有配额就随便挑
        if (remainingDifficultyQuota != null && !remainingDifficultyQuota.isEmpty()) {
            for (Map.Entry<Question.DifficultyLevel, Integer> entry : remainingDifficultyQuota.entrySet()) {
                if (entry.getValue() == null || entry.getValue() <= 0) continue;
                Question.DifficultyLevel level = entry.getKey();
                List<Question> candidates = byDiff.getOrDefault(level, Collections.emptyList());
                Question q = popFirstNotSelected(candidates, selectedIds);
                if (q != null) {
                    remainingDifficultyQuota.put(level, entry.getValue() - 1);
                    return q;
                }
            }
            return null;
        }

        // 无难度约束：从各难度池随便拿一个
        for (List<Question> candidates : byDiff.values()) {
            Question q = popFirstNotSelected(candidates, selectedIds);
            if (q != null) return q;
        }
        return null;
    }

    private Question pickOneAnyTypeWithDifficultyQuota(
            Map<Question.QuestionType, Map<Question.DifficultyLevel, List<Question>>> pool,
            Map<Question.DifficultyLevel, Integer> remainingDifficultyQuota,
            Set<Long> selectedIds
    ) {
        if (remainingDifficultyQuota != null && !remainingDifficultyQuota.isEmpty()) {
            for (Map.Entry<Question.DifficultyLevel, Integer> entry : remainingDifficultyQuota.entrySet()) {
                if (entry.getValue() == null || entry.getValue() <= 0) continue;
                Question.DifficultyLevel level = entry.getKey();

                // 从所有题型里找一个该难度的
                for (Map<Question.DifficultyLevel, List<Question>> byDiff : pool.values()) {
                    List<Question> candidates = byDiff.getOrDefault(level, Collections.emptyList());
                    Question q = popFirstNotSelected(candidates, selectedIds);
                    if (q != null) {
                        remainingDifficultyQuota.put(level, entry.getValue() - 1);
                        return q;
                    }
                }
            }
            return null;
        }

        // 无难度约束：任意题型任意难度取
        for (Map<Question.DifficultyLevel, List<Question>> byDiff : pool.values()) {
            for (List<Question> candidates : byDiff.values()) {
                Question q = popFirstNotSelected(candidates, selectedIds);
                if (q != null) return q;
            }
        }
        return null;
    }

    private Question popFirstNotSelected(List<Question> candidates, Set<Long> selectedIds) {
        if (candidates == null || candidates.isEmpty()) return null;
        for (Question q : candidates) {
            if (q != null && q.getId() != null && !selectedIds.contains(q.getId())) {
                selectedIds.add(q.getId());
                return q;
            }
        }
        return null;
    }

    private String buildInsufficientMessage(
            Question.QuestionType type,
            int needCount,
            Map<Question.QuestionType, Map<Question.DifficultyLevel, List<Question>>> pool,
            Map<Question.DifficultyLevel, Integer> remainingDifficultyQuota
    ) {
        Map<Question.DifficultyLevel, List<Question>> byDiff = pool.getOrDefault(type, Collections.emptyMap());

        StringBuilder sb = new StringBuilder();
        sb.append("题库不足，无法满足组卷配置：题型[")
                .append(type.name())
                .append("]数量需求为")
                .append(needCount)
                .append("题。");

        if (remainingDifficultyQuota != null && !remainingDifficultyQuota.isEmpty()) {
            sb.append(" 当前仍需难度配额：");
            List<String> remain = new ArrayList<>();
            for (Map.Entry<Question.DifficultyLevel, Integer> e : remainingDifficultyQuota.entrySet()) {
                int v = e.getValue() != null ? e.getValue() : 0;
                if (v > 0) remain.add(e.getKey().name() + "=" + v);
            }
            sb.append(remain.isEmpty() ? "无" : String.join(", ", remain));

            sb.append("。该题型在各难度可用题数：");
            List<String> avail = new ArrayList<>();
            for (Question.DifficultyLevel level : Question.DifficultyLevel.values()) {
                int size = byDiff.getOrDefault(level, Collections.emptyList()).size();
                avail.add(level.name() + "=" + size);
            }
            sb.append(String.join(", ", avail));
        }

        return sb.toString();
    }
    
    // 旧版按题型/随机补题逻辑已废弃（改为“题型×难度配额”强约束选题），避免不足时“凑数”导致题型混入
    
    /**
     * 根据难度分布筛选题目
     */
    // 旧的“按难度过滤（带降级补齐）”逻辑已废弃：
    // 新算法会严格按 difficultyDistribution 的数量配额选题，不再进行降级补齐。
    /**
     * 保存试卷题目关联 - 新版本：存储到Paper的questions字段
     */
    private void savePaperQuestions(Long paperId, List<Question> questions, PaperGenerationRequest request) {
        int totalPoints = request.getTotalPoints();
        int questionCount = questions.size();
        
        // 防止除零错误
        if (questionCount == 0) {
            return;
        }
        
        // 获取试卷
        Paper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAPER_NOT_FOUND, "试卷不存在"));
        
        // 构建题目列表
        List<Map<String, Object>> questionList = new ArrayList<>();
        Map<String, Integer> typePoints = request.getQuestionTypePoints();
        int basePoints = totalPoints / questionCount;
        int remainingPoints = totalPoints % questionCount;
        
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            Map<String, Object> questionData = new HashMap<>();
            questionData.put("questionId", question.getId());
            questionData.put("questionOrder", i + 1);
            
            int points;
            if (typePoints != null && !typePoints.isEmpty() && question.getType() != null) {
                points = typePoints.getOrDefault(question.getType().name(), basePoints);
            } else {
                // 兼容旧逻辑：按总分平均分配
                points = basePoints + (i < remainingPoints ? 1 : 0);
            }
            questionData.put("points", points);
            
            questionList.add(questionData);
        }
        
        // 保存到Paper的questions字段
        paper.setQuestions(questionList);
        paperRepository.save(paper);
    }
    
    /**
     * 更新试卷统计信息 - 新版本：从Paper的questions字段计算
     */
    private void updatePaperStatistics(Long paperId) {
        Paper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAPER_NOT_FOUND, "试卷不存在"));
        
        List<Map<String, Object>> questions = paper.getQuestions();
        
        if (questions != null && !questions.isEmpty()) {
            long questionCount = questions.size();
            int totalPoints = questions.stream()
                    .mapToInt(q -> (Integer) q.getOrDefault("points", 0))
                    .sum();
            
            paper.setTotalQuestions((int) questionCount);
            paper.setTotalPoints(totalPoints);
            paperRepository.save(paper);
        }
    }
    
    /**
     * 分页获取教师的试卷
     */
    public PageResponse<PaperResponse> getPapersWithPagination(Long teacherId, int page, int size, String keyword) {
        // 这里需要实现分页查询逻辑
        // 暂时返回空结果
        return PageResponse.of(new ArrayList<>(), page, size, 0L);
    }
    
    /**
     * 分页获取所有试卷
     */
    public PageResponse<PaperResponse> getAllPapersWithPagination(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<Paper> paperPage;
        
        System.out.println("Getting papers with page=" + page + ", size=" + size + ", keyword=" + keyword);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            paperPage = paperRepository.findByKeyword(keyword, pageable);
        } else {
            paperPage = paperRepository.findByIsActiveTrue(pageable);
        }
        
        System.out.println("Found " + paperPage.getTotalElements() + " papers, " + paperPage.getContent().size() + " in current page");
        
        List<PaperResponse> responses = paperPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        System.out.println("Converted to " + responses.size() + " responses");
        
        return PageResponse.of(responses, page, size, paperPage.getTotalElements());
    }
    
    /**
     * 根据ID获取试卷详情
     */
    public PaperResponse getPaperById(Long paperId) {
        Paper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAPER_NOT_FOUND, "试卷不存在"));
        return convertToResponse(paper);
    }
    
    /**
     * 删除试卷
     */
    @Transactional
    public void deletePaper(Long paperId) {
        Paper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAPER_NOT_FOUND, "试卷不存在"));
        
        // 软删除试卷（题目信息存储在papers.questions字段中，会自动删除）
        paper.setIsActive(false);
        paperRepository.save(paper);
    }
    
    /**
     * 转换为响应DTO
     */
    private PaperResponse convertToResponse(Paper paper) {
        PaperResponse response = new PaperResponse();
        BeanUtils.copyProperties(paper, response);
        
        // 设置班级名称（如果试卷绑定了班级）
        if (paper.getClassId() != null) {
            classRepository.findById(paper.getClassId())
                    .ifPresent(clazz -> response.setClassName(clazz.getClassName()));
        }
        
        // 设置课程信息
        courseRepository.findById(paper.getCourseId())
                .ifPresent(course -> {
                    response.setCourseName(course.getCourseName());
                    response.setCourseCode(course.getCourseCode());
                });
        
        // 设置教师名称
        userRepository.findById(paper.getTeacherId())
                .ifPresent(teacher -> response.setTeacherName(teacher.getUsername()));
        
        // 解析JSON字段
        response.setDifficultyDistribution(parseJsonToMap(paper.getDifficultyDistribution()));
        response.setQuestionTypeDistribution(parseJsonToMap(paper.getQuestionTypeDistribution()));
        
        // 设置试卷题目详情
        response.setQuestions(getPaperQuestions(paper.getId()));
        
        return response;
    }
    
    /**
     * 获取试卷题目详情 - 新版本：从Paper的questions字段读取
     */
    private List<PaperResponse.PaperQuestionResponse> getPaperQuestions(Long paperId) {
        Paper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAPER_NOT_FOUND, "试卷不存在"));
        
        List<Map<String, Object>> questionList = paper.getQuestions();
        if (questionList == null || questionList.isEmpty()) {
            return new ArrayList<>();
        }
        
        return questionList.stream().map(q -> {
            Long questionId = ((Number) q.get("questionId")).longValue();
            Question question = questionRepository.findById(questionId).orElse(null);
            if (question == null) {
                return null;
            }
            
            PaperResponse.PaperQuestionResponse questionResponse = new PaperResponse.PaperQuestionResponse();
            questionResponse.setQuestionId(question.getId());
            questionResponse.setQuestionTitle(question.getTitle());
            questionResponse.setQuestionContent(question.getContent());
            questionResponse.setQuestionType(question.getType().name());
            questionResponse.setDifficulty(question.getDifficulty().name());
            questionResponse.setPoints((Integer) q.get("points"));
            questionResponse.setQuestionOrder((Integer) q.get("questionOrder"));
            questionResponse.setTags(question.getTags());
            questionResponse.setExplanation(question.getExplanation());
            // 设置编程语言（仅程序题）
            if (question.getType() == Question.QuestionType.PROGRAMMING) {
                String programmingLanguage = question.getProgrammingLanguage();
                if (programmingLanguage == null || programmingLanguage.isEmpty()) {
                    programmingLanguage = "JAVA"; // 默认值
                }
                questionResponse.setProgrammingLanguage(programmingLanguage);
            }
            
            // 从Question的JSON字段读取选项数据（新方式）
            if (question.getOptions() != null && !question.getOptions().isEmpty()) {
                List<PaperResponse.PaperQuestionResponse.QuestionOptionResponse> optionResponses = question.getOptions().stream()
                    .map(optionMap -> {
                        PaperResponse.PaperQuestionResponse.QuestionOptionResponse optionResponse = 
                                new PaperResponse.PaperQuestionResponse.QuestionOptionResponse();
                        optionResponse.setOptionKey(String.valueOf(optionMap.get("key")));
                        optionResponse.setOptionContent(String.valueOf(optionMap.get("content")));
                        optionResponse.setIsCorrect(Boolean.valueOf(String.valueOf(optionMap.get("correct"))));
                        // 注意：新结构中id和sortOrder不存在，设为null
                        optionResponse.setId(null);
                        optionResponse.setSortOrder(null);
                        return optionResponse;
                    })
                    .collect(Collectors.toList());
                questionResponse.setOptions(optionResponses);
            }
            
            // 从Question的TEXT字段读取答案数据（新方式）
            if (question.getCorrectAnswer() != null && !question.getCorrectAnswer().isEmpty()) {
                List<PaperResponse.PaperQuestionResponse.QuestionAnswerResponse> answerResponses = new ArrayList<>();
                PaperResponse.PaperQuestionResponse.QuestionAnswerResponse answerResponse = 
                        new PaperResponse.PaperQuestionResponse.QuestionAnswerResponse();
                answerResponse.setAnswerContent(question.getCorrectAnswer());
                answerResponse.setAnswerType("STANDARD"); // 默认类型
                answerResponse.setIsPrimary(true);
                // 注意：新结构中id和sortOrder不存在，设为null
                answerResponse.setId(null);
                answerResponse.setSortOrder(null);
                answerResponses.add(answerResponse);
                questionResponse.setAnswers(answerResponses);
            }
            
            return questionResponse;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }
    
    /**
     * 生成试卷代码
     */
    private String generatePaperCode() {
        return "PAPER_" + System.currentTimeMillis();
    }
    
    /**
     * 将Map转换为JSON字符串
     */
    private String convertMapToJson(Map<String, Integer> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        
        // 手动构建JSON字符串
        StringBuilder json = new StringBuilder();
        json.append("{");
        
        boolean first = true;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
            first = false;
        }
        
        json.append("}");
        return json.toString();
    }
    
    /**
     * 解析JSON字符串为Map
     */
    private Map<String, Integer> parseJsonToMap(String json) {
        Map<String, Integer> result = new HashMap<>();
        
        if (json == null || json.trim().isEmpty() || "{}".equals(json.trim())) {
            return result;
        }
        
        try {
            // 简单的JSON解析，移除大括号
            String content = json.trim();
            if (content.startsWith("{") && content.endsWith("}")) {
                content = content.substring(1, content.length() - 1);
            }
            
            if (content.isEmpty()) {
                return result;
            }
            
            // 分割键值对
            String[] pairs = content.split(",");
            for (String pair : pairs) {
                String[] keyValue = pair.split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replace("\"", "");
                    String value = keyValue[1].trim();
                    try {
                        result.put(key, Integer.parseInt(value));
                    } catch (NumberFormatException e) {
                        // 忽略无效的数字
                    }
                }
            }
        } catch (Exception e) {
            // 解析失败，返回空Map
        }
        
        return result;
    }
}