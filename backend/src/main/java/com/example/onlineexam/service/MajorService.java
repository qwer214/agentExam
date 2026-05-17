package com.example.onlineexam.service;

import com.example.onlineexam.dto.PageResponse;
import com.example.onlineexam.dto.MajorRequest;
import com.example.onlineexam.dto.MajorResponse;
import com.example.onlineexam.entity.Major;
import com.example.onlineexam.exception.BusinessException;
import com.example.onlineexam.exception.ErrorCode;
import com.example.onlineexam.repository.ClassRepository;
import com.example.onlineexam.repository.MajorRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 专业管理服务
 */
@Service
@Transactional
public class MajorService {
    
    @Autowired
    private MajorRepository majorRepository;

    @Autowired
    private ClassRepository classRepository;
    
    /**
     * 创建专业
     */
    public MajorResponse createMajor(MajorRequest request) {
        // 检查专业代码是否已存在
        if (majorRepository.existsByMajorCode(request.getMajorCode())) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_EXISTS, "专业代码已存在");
        }
        
        Major major = new Major();
        BeanUtils.copyProperties(request, major);
        major.setIsActive(true);
        major.setCreatedAt(LocalDateTime.now());
        major.setUpdatedAt(LocalDateTime.now());
        
        Major savedMajor = majorRepository.save(major);
        return convertToResponse(savedMajor);
    }
    
    /**
     * 更新专业
     */
    public MajorResponse updateMajor(Long id, MajorRequest request) {
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MAJOR_NOT_FOUND, "专业不存在"));
        
        // 检查专业代码是否被其他专业使用
        if (!major.getMajorCode().equals(request.getMajorCode()) && 
            majorRepository.existsByMajorCode(request.getMajorCode())) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_EXISTS, "专业代码已存在");
        }
        
        BeanUtils.copyProperties(request, major);
        major.setUpdatedAt(LocalDateTime.now());
        
        Major savedMajor = majorRepository.save(major);
        return convertToResponse(savedMajor);
    }
    
    /**
     * 物理删除专业（删除前校验外键关联）
     */
    public void deleteMajor(Long id) {
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MAJOR_NOT_FOUND, "专业不存在"));
        assertMajorDeletable(major);
        majorRepository.deleteById(id);
    }
    
    /**
     * 批量物理删除专业
     */
    public void batchDeleteMajors(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_OPERATION, "请选择要删除的专业");
        }
        List<Major> majors = majorRepository.findAllById(ids);
        if (majors.size() != ids.size()) {
            throw new BusinessException(ErrorCode.MAJOR_NOT_FOUND, "部分专业不存在");
        }
        List<String> blockReasons = new ArrayList<>();
        for (Major major : majors) {
            String reason = collectDeleteBlockReason(major);
            if (reason != null) {
                blockReasons.add(reason);
            }
        }
        if (!blockReasons.isEmpty()) {
            throw new BusinessException(ErrorCode.MAJOR_DELETE_BLOCKED,
                    "无法删除所选专业：\n" + String.join("\n", blockReasons));
        }
        majorRepository.deleteAllById(ids);
    }

    private void assertMajorDeletable(Major major) {
        String reason = collectDeleteBlockReason(major);
        if (reason != null) {
            throw new BusinessException(ErrorCode.MAJOR_DELETE_BLOCKED, reason);
        }
    }

    private String collectDeleteBlockReason(Major major) {
        long classCount = classRepository.countByMajorId(major.getId());
        if (classCount <= 0) {
            return null;
        }
        return String.format("无法删除专业「%s」：仍有 %d 个班级关联此专业，请先删除或调整相关班级",
                major.getMajorName(), classCount);
    }
    
    /**
     * 根据ID获取专业
     */
    @Transactional(readOnly = true)
    public MajorResponse getMajorById(Long id) {
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MAJOR_NOT_FOUND, "专业不存在"));
        return convertToResponse(major);
    }
    
    /**
     * 获取所有专业
     */
    @Transactional(readOnly = true)
    public List<MajorResponse> getAllMajors() {
        List<Major> majors = majorRepository.findByIsActiveTrue();
        return majors.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 分页获取专业
     */
    @Transactional(readOnly = true)
    public PageResponse<MajorResponse> getMajorsWithPagination(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        Page<Major> majorPage;
        if (keyword != null && !keyword.trim().isEmpty()) {
            majorPage = majorRepository.findByMajorNameContaining(keyword.trim(), pageable);
        } else {
            majorPage = majorRepository.findByIsActiveTrue(pageable);
        }
        
        List<MajorResponse> responses = majorPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        return PageResponse.<MajorResponse>builder()
                .content(responses)
                .total(majorPage.getTotalElements())
                .page(page)
                .size(size)
                .totalPages(majorPage.getTotalPages())
                .first(page == 1)
                .last(page == majorPage.getTotalPages())
                .hasNext(page < majorPage.getTotalPages())
                .hasPrevious(page > 1)
                .build();
    }
    
    /**
     * 转换为响应对象
     */
    private MajorResponse convertToResponse(Major major) {
        MajorResponse response = new MajorResponse();
        BeanUtils.copyProperties(major, response);
        return response;
    }
}
