package com.example.onlineexam.controller;

import com.example.onlineexam.common.ApiResponse;
import com.example.onlineexam.config.CozeConfig;
import com.example.onlineexam.dto.FaceVerifyWorkflowRequest;
import com.example.onlineexam.entity.User;
import com.example.onlineexam.service.CozeService;
import com.example.onlineexam.util.R2StorageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 学生端人脸认证：经本服务上传截图得到公网 URL，再与 name、coze_tunnel_url 一并传入 Coze work1（/v1/workflow/run）
 */
@RestController
@RequestMapping("/api/student/face-verify")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "人脸认证", description = "考前人脸工作流（Coze work1）")
public class StudentFaceVerifyController {

    private static final String FACE_R2_DIRECTORY = "face-verify";

    private final CozeService cozeService;
    private final CozeConfig cozeConfig;
    private final R2StorageUtil r2StorageUtil;

    @Operation(summary = "执行人脸认证工作流", description = "将数据库 name、人脸图公网 URL、coze_tunnel_url 作为 parameters 传入 work1")
    @PostMapping("/workflow")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<String> runFaceWorkflow(@RequestBody FaceVerifyWorkflowRequest request) {
        if (request == null || !StringUtils.hasText(request.getCozeTunnelUrl())) {
            return ApiResponse.error("缺少 coze_tunnel_url");
        }
        if (!StringUtils.hasText(request.getImage())) {
            return ApiResponse.error("缺少 image（摄像头截图 base64 或图片 http(s) 地址）");
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            return ApiResponse.error(401, "未登录");
        }

        if (!StringUtils.hasText(user.getName())) {
            return ApiResponse.error(400, "账号未维护真实姓名（数据库字段 name），无法提交人脸核验");
        }
        String name = user.getName().trim();

        String rawImage = request.getImage().trim();
        String faceImageUrl;
        try {
            faceImageUrl = resolveFaceImagePublicUrl(rawImage);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("人脸截图上传或解析失败", e);
            return ApiResponse.error(500, "人脸截图处理失败: " + e.getMessage());
        }

        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("name", name);
        parameters.put("face_image_url", faceImageUrl);
        parameters.put("coze_tunnel_url", request.getCozeTunnelUrl().trim());

        String workflowId = cozeConfig.getFaceVerifyWorkflowId();
        log.info("人脸 work1 Coze 请求: workflowId={}, spaceId={}, userId={}, name={}, face_image_url len={}, coze_tunnel_url len={}",
                workflowId, cozeConfig.getSpaceId(), user.getId(), name,
                faceImageUrl.length(), request.getCozeTunnelUrl().trim().length());

        try {
            String raw = cozeService.runWorkflowRun(workflowId, parameters);
            return ApiResponse.success("工作流执行完成", raw != null ? raw : "");
        } catch (Exception e) {
            log.error("人脸认证工作流调用失败", e);
            return ApiResponse.error("人脸认证工作流调用失败: " + e.getMessage());
        }
    }

    /**
     * 若已是 http(s) 则视为公网图片 URL；否则按 data URL / base64 解码后上传 R2 得到 URL。
     */
    private String resolveFaceImagePublicUrl(String rawImage) throws Exception {
        if (rawImage.startsWith("http://") || rawImage.startsWith("https://")) {
            return rawImage;
        }
        if (!r2StorageUtil.isEnabled()) {
            throw new IllegalStateException(
                    "人脸图片需公网可访问的 URL：请启用 R2（r2.enabled=true）以便上传截图，或前端改为传入已托管的图片 http(s) 地址");
        }
        byte[] jpegBytes = decodeBase64Image(rawImage);
        return r2StorageUtil.uploadJpegBytes(jpegBytes, FACE_R2_DIRECTORY);
    }

    private static byte[] decodeBase64Image(String image) {
        String s = image.trim();
        int comma = s.indexOf(',');
        if (s.startsWith("data:") && comma >= 0) {
            s = s.substring(comma + 1).trim();
        }
        try {
            return Base64.getDecoder().decode(s);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("图片 Base64 无效", e);
        }
    }
}
