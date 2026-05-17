package com.example.onlineexam.controller;

import com.example.onlineexam.common.ApiResponse;
import com.example.onlineexam.config.CozeConfig;
import com.example.onlineexam.entity.Question;
import com.example.onlineexam.entity.StudentAnswer;
import com.example.onlineexam.entity.StudentExam;
import com.example.onlineexam.repository.*;
import com.example.onlineexam.service.CozeService;
import com.example.onlineexam.service.ExamService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * AI 判题接口控制器，调用 Coze 工作流对主观题进行自动评分。
 */
@Tag(name = "AI判题", description = "调用Coze智能体进行AI自动判题")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Slf4j
public class AIGradingController {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final CozeService cozeService;
    private final CozeConfig cozeConfig;
    private final ExamService examService;
    private final StudentExamRepository studentExamRepository;
    private final QuestionRepository questionRepository;
    private final StudentAnswerRepository studentAnswerRepository;

    @Operation(summary = "AI自动判题", description = "调用Coze智能体自动判分（仅限填空题和简答题）")
    @PostMapping("/grade")
    public ApiResponse<Map<String, Object>> aiGrade(
            @Parameter(description = "考试ID", required = true)
            @RequestParam Long examId,
            @Parameter(description = "学生ID", required = true)
            @RequestParam Long studentId,
            HttpServletRequest request) {

        try {
            StudentExam studentExam = studentExamRepository.findByExamIdAndStudentIdAndIsActiveTrue(examId, studentId)
                    .orElseThrow(() -> new RuntimeException("学生考试记录不存在"));

            Optional<StudentAnswer> studentAnswerOpt = studentAnswerRepository.findByStudentExamId(studentExam.getId());
            if (studentAnswerOpt.isEmpty()) {
                return ApiResponse.error("未找到学生答题记录");
            }

            StudentAnswer studentAnswer = studentAnswerOpt.get();
            Map<String, Object> answerContent = studentAnswer.getAnswerContent();
            Map<String, Object> paperContent = studentAnswer.getPaperContent();

            if (paperContent == null || !paperContent.containsKey("questions")) {
                return ApiResponse.error("试卷内容不存在");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> paperQuestions = (List<Map<String, Object>>) paperContent.get("questions");

            List<Map<String, Object>> fillBlankQuestions = new ArrayList<>();
            List<Map<String, Object>> subjectiveQuestions = new ArrayList<>();

            for (Map<String, Object> paperQuestion : paperQuestions) {
                Long questionId = ((Number) paperQuestion.get("questionId")).longValue();
                Question question = questionRepository.findById(questionId).orElse(null);
                if (question == null) continue;

                String questionType = question.getType().name();
                if (!"FILL_BLANK".equals(questionType) && !"SUBJECTIVE".equals(questionType)) {
                    continue;
                }

                Object studentAnswerObj = answerContent != null ? answerContent.get(questionId.toString()) : null;
                String studentAnswerStr = studentAnswerObj != null ? studentAnswerObj.toString() : "未作答";

                Map<String, Object> q = new HashMap<>();
                q.put("questionId", questionId);
                q.put("questionText", question.getContent());
                q.put("correctAnswer", question.getCorrectAnswer());
                q.put("studentAnswer", studentAnswerStr);
                q.put("points", question.getPoints());

                if ("FILL_BLANK".equals(questionType)) {
                    q.put("explanation", question.getExplanation());
                    fillBlankQuestions.add(q);
                } else {
                    q.put("explanation", question.getExplanation());
                    subjectiveQuestions.add(q);
                }
            }

            if (fillBlankQuestions.isEmpty() && subjectiveQuestions.isEmpty()) {
                return ApiResponse.error("没有找到需要判分的填空题或简答题");
            }

            String jwtAuthorization = request.getHeader("Authorization");
            log.info("AI判题工作流请求: examId={}, studentId={}, 题目数量={}, workflowId={}, spaceId={}",
                    examId, studentId,
                    fillBlankQuestions.size() + subjectiveQuestions.size(),
                    cozeConfig.getWorkflowId(), cozeConfig.getSpaceId());

            String aiResponse = cozeService.runGradingWorkflow(
                    examId,
                    studentId,
                    jwtAuthorization,
                    fillBlankQuestions,
                    subjectiveQuestions);
            log.info("AI判题响应: {}", aiResponse);

            Map<String, Object> result = new HashMap<>();
            result.put("aiResponse", aiResponse);
            result.put("fillBlankCount", fillBlankQuestions.size());
            result.put("subjectiveCount", subjectiveQuestions.size());
            result.put("examId", examId);
            result.put("studentId", studentId);
            result.put("questions", fillBlankQuestions);
            result.put("subjectiveQuestions", subjectiveQuestions);

            return ApiResponse.success("AI判题完成", result);

        } catch (Exception e) {
            log.error("AI判题失败", e);
            return ApiResponse.error("AI判题失败: " + e.getMessage());
        }
    }

    @Operation(summary = "保存AI判卷结果", description = "供Coze工作流HTTP节点回调，将AI打分和解析写入grading_results.ai_grade并更新分数")
    @PostMapping("/grade/result")
    public ApiResponse<String> saveAIGradeResult(@RequestBody Map<String, Object> request) {
        try {
            if (request == null) {
                return ApiResponse.error("请求体不能为空");
            }
            Object examIdObj = request.get("examId");
            Object studentIdObj = request.get("studentId");
            if (examIdObj == null || studentIdObj == null) {
                return ApiResponse.error("缺少examId或studentId");
            }

            Long examId = Long.valueOf(examIdObj.toString());
            Long studentId = Long.valueOf(studentIdObj.toString());

            Map<String, Object> aiGradePayload;
            Object aiGradeObj = request.get("aiGrade");
            if (aiGradeObj instanceof Map<?, ?> map) {
                aiGradePayload = OBJECT_MAPPER.convertValue(map, new TypeReference<Map<String, Object>>() {});
            } else {
                aiGradePayload = new HashMap<>(request);
                aiGradePayload.remove("examId");
                aiGradePayload.remove("studentId");
            }

            examService.saveAiGradeResult(examId, studentId, aiGradePayload);
            return ApiResponse.success("AI判卷结果写入成功", null);
        } catch (Exception e) {
            log.error("保存AI判卷结果失败", e);
            return ApiResponse.error("保存AI判卷结果失败: " + e.getMessage());
        }
    }

    @Operation(summary = "清空AI判卷结果", description = "教师重置主观题时，立即清空该考试该学生的ai_grade")
    @PostMapping("/grade/clear")
    public ApiResponse<String> clearAIGrade(@RequestBody Map<String, Object> request) {
        try {
            if (request == null) {
                return ApiResponse.error("请求体不能为空");
            }
            Object examIdObj = request.get("examId");
            Object studentIdObj = request.get("studentId");
            if (examIdObj == null || studentIdObj == null) {
                return ApiResponse.error("缺少examId或studentId");
            }
            Long examId = Long.valueOf(examIdObj.toString());
            Long studentId = Long.valueOf(studentIdObj.toString());
            examService.clearAiGradeResult(examId, studentId);
            return ApiResponse.success("AI判卷结果已清空", null);
        } catch (Exception e) {
            log.error("清空AI判卷结果失败", e);
            return ApiResponse.error("清空AI判卷结果失败: " + e.getMessage());
        }
    }
}
