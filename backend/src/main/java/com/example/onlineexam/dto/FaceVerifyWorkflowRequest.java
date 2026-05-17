package com.example.onlineexam.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 学生端人脸认证：前端提交隧道与截图；真实姓名 name 由服务端从用户表读取并写入 Coze parameters。
 */
@Data
public class FaceVerifyWorkflowRequest {

    @JsonProperty("coze_tunnel_url")
    private String cozeTunnelUrl;

    /**
     * 摄像头截图：推荐 data:image/jpeg;base64,...；若已是公网 http(s) 图片地址则直接作为 face_image_url 传入 work1。
     */
    private String image;
}
