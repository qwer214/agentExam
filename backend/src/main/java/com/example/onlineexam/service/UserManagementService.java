package com.example.onlineexam.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.read.listener.ReadListener;
import com.example.onlineexam.dto.*;
import com.example.onlineexam.entity.Class;
import com.example.onlineexam.entity.Course;
import com.example.onlineexam.entity.Exam;
import com.example.onlineexam.entity.Paper;
import com.example.onlineexam.entity.Question;
import com.example.onlineexam.entity.Role;
import com.example.onlineexam.entity.StudentClass;
import com.example.onlineexam.entity.StudentExam;
import com.example.onlineexam.entity.TeacherCourse;
import com.example.onlineexam.entity.User;
import com.example.onlineexam.exception.BusinessException;
import com.example.onlineexam.exception.ErrorCode;
import com.example.onlineexam.repository.ClassCourseRepository;
import com.example.onlineexam.repository.ClassRepository;
import com.example.onlineexam.repository.CourseRepository;
import com.example.onlineexam.repository.ExamRepository;
import com.example.onlineexam.repository.MajorRepository;
import com.example.onlineexam.repository.PaperRepository;
import com.example.onlineexam.repository.QuestionCourseRepository;
import com.example.onlineexam.repository.QuestionRepository;
import com.example.onlineexam.repository.RoleRepository;
import com.example.onlineexam.repository.StudentClassRepository;
import com.example.onlineexam.repository.StudentExamRepository;
import com.example.onlineexam.repository.TeacherCourseRepository;
import com.example.onlineexam.repository.UserRepository;
import com.example.onlineexam.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户管理服务，提供管理员侧用户的增删改查、角色分配及 Excel 批量导入。
 */
@Service
@RequiredArgsConstructor
public class UserManagementService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ClassRepository classRepository;
    private final ClassCourseRepository classCourseRepository;
    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final PaperRepository paperRepository;
    private final QuestionRepository questionRepository;
    private final QuestionCourseRepository questionCourseRepository;
    private final MajorRepository majorRepository;
    private final StudentClassRepository studentClassRepository;
    private final StudentExamRepository studentExamRepository;
    private final TeacherCourseRepository teacherCourseRepository;
    private final PasswordUtil passwordUtil;
    
    /**
     * 创建用户
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }

        String phone = normalizePhone(request.getPhone());
        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new BusinessException(ErrorCode.PHONE_EXISTS, "手机号已存在");
        }
        
        User user = new User();
        user.setName(request.getName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(phone);
        
        // 加密密码
        String salt = passwordUtil.generateSalt();
        String hashedPassword = passwordUtil.hashPassword(request.getPassword(), salt);
        user.setPassword(hashedPassword);
        user.setSalt(salt);
        
        // 分配角色
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            List<Role> roles = roleRepository.findAllById(request.getRoleIds());
            user.setRoles(roles.stream().collect(Collectors.toSet()));
        }
        
        User savedUser = userRepository.save(user);
        return convertToResponse(savedUser);
    }
    
    /**
     * 更新用户
     */
    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 检查用户名是否已被其他用户使用
        if (request.getUsername() != null && 
            !request.getUsername().equals(user.getUsername()) &&
            userRepository.existsByUsernameAndIdNot(request.getUsername(), userId)) {
            throw new RuntimeException("用户名已被其他用户使用");
        }
        
        // 检查邮箱是否已被其他用户使用
        if (request.getEmail() != null && 
            !request.getEmail().equals(user.getEmail()) &&
            userRepository.existsByEmailAndIdNot(request.getEmail(), userId)) {
            throw new RuntimeException("邮箱已被其他用户使用");
        }

        if (request.getPhone() != null) {
            String phone = normalizePhone(request.getPhone());
            if (phone != null
                    && !phone.equals(user.getPhone())
                    && userRepository.existsByPhoneAndIdNot(phone, userId)) {
                throw new BusinessException(ErrorCode.PHONE_EXISTS, "手机号已被其他用户使用");
            }
            user.setPhone(phone);
        }

        // 更新基本信息
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        // 更新基本信息
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }
        
        // 更新角色
        if (request.getRoleIds() != null) {
            List<Role> roles = roleRepository.findAllById(request.getRoleIds());
            user.setRoles(roles.stream().collect(Collectors.toSet()));
        }
        
        User savedUser = userRepository.save(user);
        return convertToResponse(savedUser);
    }
    
    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(Long userId) {
        deleteUser(userId, false);
    }

    /**
     * 删除用户（可选先清理关联）
     */
    @Transactional
    public void deleteUser(Long userId, boolean cleanupAssociations) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("用户不存在");
        }

        if (!cleanupAssociations && studentClassRepository.countByStudentIdAndIsActiveTrue(userId) > 0) {
            throw new RuntimeException("该学生与班级存在关联，请先删除关联后再删除");
        }

        if (cleanupAssociations) {
            List<StudentClass> associations = studentClassRepository.findByStudentIdAndIsActiveTrue(userId);
            studentClassRepository.deleteByStudentId(userId);
            for (StudentClass association : associations) {
                classRepository.findById(association.getClassId()).ifPresent(classEntity -> {
                    long activeCount = studentClassRepository.countByClassIdAndIsActiveTrue(classEntity.getId());
                    classEntity.setCurrentStudents((int) activeCount);
                    classRepository.save(classEntity);
                });
            }
            userRepository.findById(userId).ifPresent(user -> {
                user.setClassId(null);
                user.setUpdateTime(LocalDateTime.now());
                userRepository.save(user);
            });
        }

        // 必须先删除学生考试记录，否则 MySQL 会因 student_exams.student_id -> users(id) RESTRICT 拒绝删除用户；
        // grading_results / student_answers 相对 student_exams 一般为 ON DELETE CASCADE，会一并清理。
        studentExamRepository.deleteByStudentId(userId);

        userRepository.deleteById(userId);
    }
    
    /**
     * 批量删除用户
     */
    @Transactional
    public void batchDeleteUsers(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            throw new RuntimeException("用户ID列表不能为空");
        }
        
        // 检查所有用户是否存在
        List<User> users = userRepository.findAllById(userIds);
        if (users.size() != userIds.size()) {
            throw new RuntimeException("部分用户不存在");
        }

        for (Long userId : userIds) {
            studentExamRepository.deleteByStudentId(userId);
        }

        userRepository.deleteAllById(userIds);
    }
    
    /**
     * 获取用户详情
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return convertToResponse(user);
    }
    
    /**
     * 获取所有用户
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAllWithRoles();
        return users.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据条件搜索用户
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(String username, String email, Boolean isActive, String role) {
        List<User> users;
        
        // 如果指定了角色，使用按角色查询的方法
        if (role != null && !role.isEmpty()) {
            users = userRepository.findByRolesRoleCodeAndIsActiveTrue(role);
        } else {
            users = userRepository.findAllWithRoles();
        }
        
        // 应用搜索过滤条件
        return users.stream()
                .filter(user -> username == null || user.getUsername().contains(username))
                .filter(user -> email == null || user.getEmail().contains(email))
                .filter(user -> isActive == null || user.getIsActive().equals(isActive))
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 分页查询用户
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsersWithPagination(String name,String username, String email, Boolean isActive,
                                                           Integer page, Integer size, String sortBy, String sortOrder) {
        // 构建查询条件
        Pageable pageable = PageRequest.of(page - 1, size);
        
        // 如果有排序字段，添加排序
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC;
            pageable = PageRequest.of(page - 1, size, Sort.by(direction, sortBy));
        }
        
        // 执行分页查询
        Page<User> userPage = userRepository.findAllWithRoles(pageable);
        
        // 应用搜索过滤条件
        List<UserResponse> filteredUsers = userPage.getContent().stream()
                .filter(user -> name == null || user.getName().contains(name))
                .filter(user -> username == null || user.getUsername().contains(username))
                .filter(user -> email == null || user.getEmail().contains(email))
                .filter(user -> isActive == null || user.getIsActive().equals(isActive))
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        return PageResponse.of(filteredUsers, page, size, userPage.getTotalElements());
    }
    
    /**
     * 获取启用的用户
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getActiveUsers() {
        List<User> users = userRepository.findByIsActiveTrue();
        return users.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 启用/禁用用户
     */
    @Transactional
    public UserResponse toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setIsActive(!user.getIsActive());
        User savedUser = userRepository.save(user);
        return convertToResponse(savedUser);
    }
    
    /**
     * 为用户分配角色
     */
    @Transactional
    public UserResponse assignRolesToUser(Long userId, AssignRolesRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        List<Role> roles = roleRepository.findAllById(request.getRoleIds());
        user.setRoles(roles.stream().collect(Collectors.toSet()));
        
        User savedUser = userRepository.save(user);
        return convertToResponse(savedUser);
    }
    
    /**
     * 从用户移除角色
     */
    @Transactional
    public UserResponse removeRolesFromUser(Long userId, Set<Long> roleIds) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Set<Role> roles = user.getRoles();
        roles.removeIf(role -> roleIds.contains(role.getId()));
        user.setRoles(roles);
        
        User savedUser = userRepository.save(user);
        return convertToResponse(savedUser);
    }
    
    /**
     * 重置用户密码
     */
    @Transactional
    public void resetUserPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        String salt = passwordUtil.generateSalt();
        String hashedPassword = passwordUtil.hashPassword(newPassword, salt);
        user.setPassword(hashedPassword);
        user.setSalt(salt);
        
        userRepository.save(user);
    }
    
    /** 空字符串转为 null，便于可选手机号字段 */
    private String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }
        String trimmed = phone.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * 转换为响应DTO
     */
    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setIsActive(user.getIsActive());
        response.setLastLoginTime(user.getLastLoginTime());
        response.setCreateTime(user.getCreateTime());
        response.setUpdateTime(user.getUpdateTime());
        
        // 转换角色信息
        if (user.getRoles() != null) {
            Set<RoleResponse> roleResponses = user.getRoles().stream()
                    .map(this::convertRoleToResponse)
                    .collect(Collectors.toSet());
            response.setRoles(roleResponses);
        }
        
        return response;
    }
    
    /**
     * 获取所有学生（普通用户）
     */
    public List<UserResponse> getStudents() {
        // 查找所有普通用户（假设普通用户的角色代码是"USER"）
        List<User> students = userRepository.findByRolesRoleCodeAndIsActiveTrue("USER");
        return students.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 分页获取学生列表（带班级信息）
     *
     * @param teacherId 非空时仅返回该教师担任班主任的班级范围内的学生；管理员传 null
     */
    public PageResponse<UserResponse> getStudentsWithPagination(int page, int size, String keyword,
                                                               Long classId, String status, Long teacherId) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Specification<User> spec = buildStudentListSpecification(keyword, classId, status, teacherId);
        
        Page<User> userPage = userRepository.findAll(spec, pageable);
        
        // 转换为响应DTO
        List<UserResponse> userResponses = userPage.getContent().stream()
                .map(this::convertUserToResponseWithClassInfo)
                .collect(Collectors.toList());
        
        return PageResponse.of(
                userResponses,
                page,
                size,
                userPage.getTotalElements()
        );
    }
    
    private Specification<User> buildStudentListSpecification(String keyword, Long classId,
                                                              String status, Long teacherId) {
        return (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.join("roles").get("roleCode"), "USER"));
            predicates.add(cb.equal(root.get("isActive"), true));

            if (keyword != null && !keyword.trim().isEmpty()) {
                String keywordPattern = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("username"), keywordPattern),
                        cb.like(root.get("email"), keywordPattern)
                ));
            }

            if (status != null && !status.trim().isEmpty()) {
                if ("assigned".equals(status)) {
                    predicates.add(cb.isNotNull(root.get("classId")));
                } else if ("unassigned".equals(status)) {
                    predicates.add(cb.isNull(root.get("classId")));
                }
            }

            if (teacherId != null) {
                List<Long> teacherClassIds = classRepository.findByTeacherIdAndIsActiveTrue(teacherId).stream()
                        .map(Class::getId)
                        .collect(Collectors.toList());
                if (teacherClassIds.isEmpty()) {
                    return cb.disjunction();
                }
                if (classId != null) {
                    if (!teacherClassIds.contains(classId)) {
                        return cb.disjunction();
                    }
                    predicates.add(buildClassMembershipPredicate(root, query, cb, classId));
                } else {
                    predicates.add(buildClassesMembershipPredicate(root, query, cb, teacherClassIds));
                }
            } else if (classId != null) {
                predicates.add(buildClassMembershipPredicate(root, query, cb, classId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /** 学生属于指定班级：users.class_id 或 student_classes 关联 */
    private Predicate buildClassMembershipPredicate(Root<User> root, CriteriaQuery<?> query,
                                                    CriteriaBuilder cb, Long classId) {
        Predicate byUserClassId = cb.equal(root.get("classId"), classId);
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<StudentClass> scRoot = subquery.from(StudentClass.class);
        subquery.select(scRoot.get("studentId")).where(
                cb.and(
                        cb.equal(scRoot.get("classId"), classId),
                        cb.equal(scRoot.get("isActive"), true)
                )
        );
        return cb.or(byUserClassId, root.get("id").in(subquery));
    }

    /** 学生属于多个班级之一 */
    private Predicate buildClassesMembershipPredicate(Root<User> root, CriteriaQuery<?> query,
                                                      CriteriaBuilder cb, List<Long> classIds) {
        Predicate byUserClassId = root.get("classId").in(classIds);
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<StudentClass> scRoot = subquery.from(StudentClass.class);
        subquery.select(scRoot.get("studentId")).where(
                cb.and(
                        scRoot.get("classId").in(classIds),
                        cb.equal(scRoot.get("isActive"), true)
                )
        );
        return cb.or(byUserClassId, root.get("id").in(subquery));
    }

    /**
     * 分配学生到班级
     */
    @Transactional
    public void assignStudentToClass(Long studentId, Long classId) {
        // 验证学生是否存在
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "学生不存在"));
        
        // 验证学生是否为普通用户
        boolean isStudent = student.getRoles().stream()
                .anyMatch(role -> "USER".equals(role.getRoleCode()));
        if (!isStudent) {
            throw new BusinessException(ErrorCode.INVALID_OPERATION, "只能分配普通用户到班级");
        }
        
        // 验证班级是否存在
        Class classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND, "班级不存在"));
        
        // 如果学生已经在同一个班级，无需操作
        if (student.getClassId() != null && student.getClassId().equals(classId)) {
            return; // 学生已经在目标班级中，无需重复分配
        }
        
        // 如果学生之前在其他班级，先删除旧的关联记录并更新旧班级人数
        if (student.getClassId() != null) {
            Long oldClassId = student.getClassId();
            studentClassRepository.deleteByClassIdAndStudentId(oldClassId, studentId);
            
            // 更新旧班级的学生人数
            Class oldClass = classRepository.findById(oldClassId).orElse(null);
            if (oldClass != null) {
                oldClass.setCurrentStudents(Math.max(0, oldClass.getCurrentStudents() - 1));
                classRepository.save(oldClass);
            }
        }
        
        // 分配学生到班级
        student.setClassId(classId);
        student.setUpdateTime(LocalDateTime.now());
        userRepository.save(student);
        
        // 创建学生班级关联记录
        StudentClass studentClass = new StudentClass();
        studentClass.setStudentId(studentId);
        studentClass.setClassId(classId);
        studentClass.setIsActive(true);
        studentClass.setCreatedAt(LocalDateTime.now());
        studentClassRepository.save(studentClass);
        
        // 更新新班级的学生人数
        classEntity.setCurrentStudents(classEntity.getCurrentStudents() + 1);
        classRepository.save(classEntity);
    }
    
    /**
     * 批量分配学生到班级
     */
    @Transactional
    public void batchAssignStudentsToClass(List<Long> studentIds, Long classId) {
        for (Long studentId : studentIds) {
            assignStudentToClass(studentId, classId);
        }
    }
    
    /**
     * 将学生移出班级
     */
    @Transactional
    public void removeStudentFromClass(Long studentId) {
        // 验证学生是否存在
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "学生不存在"));
        
        if (student.getClassId() == null) {
            throw new BusinessException(ErrorCode.INVALID_OPERATION, "学生未分配班级");
        }
        
        // 保存班级ID，因为之后会设置为null
        Long classId = student.getClassId();
        
        // 移除学生班级关联
        student.setClassId(null);
        student.setUpdateTime(LocalDateTime.now());
        userRepository.save(student);
        
        // 软删除学生班级关联记录
        studentClassRepository.deleteByClassIdAndStudentId(classId, studentId);
        
        // 更新班级的学生人数
        Class classEntity = classRepository.findById(classId).orElse(null);
        if (classEntity != null) {
            classEntity.setCurrentStudents(Math.max(0, classEntity.getCurrentStudents() - 1));
            classRepository.save(classEntity);
        }
    }
    
    /**
     * 批量将学生移出班级
     */
    @Transactional
    public void batchRemoveStudentsFromClass(List<Long> studentIds) {
        for (Long studentId : studentIds) {
            removeStudentFromClass(studentId);
        }
    }
    
    /**
     * 转换用户为响应DTO
     */
    private UserResponse convertUserToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setIsActive(user.getIsActive());
        response.setLastLoginTime(user.getLastLoginTime());
        response.setCreateTime(user.getCreateTime());
        response.setUpdateTime(user.getUpdateTime());
        // 设置角色信息
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            response.setRoles(user.getRoles().stream()
                    .map(this::convertRoleToResponse)
                    .collect(Collectors.toSet()));
            
            // 设置主要角色信息
            Role primaryRole = user.getRoles().iterator().next();
            response.setRole(primaryRole.getRoleCode());
            response.setRoleName(primaryRole.getRoleName());
        }
        
        return response;
    }
    
    /**
     * 转换用户为响应DTO（带班级信息）
     */
    private UserResponse convertUserToResponseWithClassInfo(User user) {
        UserResponse response = convertUserToResponse(user);
        
        // 设置班级信息
        if (user.getClassId() != null) {
            classRepository.findById(user.getClassId()).ifPresent(classEntity -> {
                response.setClassName(classEntity.getClassName());
                response.setClassId(classEntity.getId());
                response.setGrade(classEntity.getGrade());

                // 设置专业信息
                if (classEntity.getMajorId() != null) {
                    majorRepository.findById(classEntity.getMajorId()).ifPresent(major -> {
                        response.setMajorName(major.getMajorName());
                        response.setMajorId(major.getId());
                    });
                }
            });
        }
        
        return response;
    }
    
    /**
     * 转换角色为响应DTO
     */
    private RoleResponse convertRoleToResponse(Role role) {
        RoleResponse response = new RoleResponse();
        response.setId(role.getId());
        response.setRoleName(role.getRoleName());
        response.setRoleCode(role.getRoleCode());
        response.setDescription(role.getDescription());
        response.setIsActive(role.getIsActive());
        response.setCreateTime(role.getCreateTime());
        response.setUpdateTime(role.getUpdateTime());
        return response;
    }

    /**
     * 从 Excel 导入用户
     */
    @Transactional
    public Map<String, Object> importUsersFromExcel(MultipartFile file) {

        List<ExcelUserRow> rows;
        try {
            rows = EasyExcel.read(file.getInputStream(), ExcelUserRow.class, null)
                    .sheet()
                    .headRowNumber(1)
                    .doReadSync();
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "Excel 文件读取失败: " + e.getMessage());
        }

        int success = 0;
        List<Map<String, Object>> failedRecords = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            ExcelUserRow row = rows.get(i);
            int rowIndex = i + 2; // Excel 第二行开始
            try {
                // 基础校验
                if (row.getName() == null || row.getName().isBlank()) {
                    throw new BusinessException(ErrorCode.INVALID_OPERATION, "用户姓名不能为空");
                }
                if (row.getUsername() == null || row.getUsername().isBlank()) {
                    throw new BusinessException(ErrorCode.INVALID_OPERATION, "用户名不能为空");
                }
                if (userRepository.existsByUsername(row.getUsername())) {
                    throw new BusinessException(ErrorCode.USERNAME_EXISTS, "用户名已存在");
                }
                if (row.getPassword() == null || row.getPassword().isBlank()) {
                    throw new BusinessException(ErrorCode.PASSWORD_BLANK, "密码不能为空");
                }
                if (row.getEmail() != null && userRepository.existsByEmail(row.getEmail())) {
                    throw new BusinessException(ErrorCode.EMAIL_EXISTS, "邮箱已存在");
                }
                if (row.getPhone() != null && userRepository.existsByPhone(row.getPhone())) {
                    throw new BusinessException(ErrorCode.PHONE_EXISTS, "手机号已存在");
                }
                if (row.getRoleName() == null || row.getRoleName().isBlank()) {
                    throw new BusinessException(ErrorCode.ROLE_BLANK, "用户角色不能为空");
                }

                // 创建用户
                User user = new User();
                user.setName(row.getName());
                user.setUsername(row.getUsername());
                // 邮箱不能为空，如果Excel中为空，使用用户名+时间戳+默认域名确保唯一性
                if (row.getEmail() == null || row.getEmail().isBlank()) {
                    String username = row.getUsername();
                    String defaultEmail = username + "_" + System.currentTimeMillis() + "@example.com";
                    // 检查默认邮箱是否已存在，如果存在则继续添加随机数
                    int attempt = 0;
                    while (userRepository.existsByEmail(defaultEmail) && attempt < 100) {
                        defaultEmail = username + "_" + System.currentTimeMillis() + "_" + attempt + "@example.com";
                        attempt++;
                    }
                    user.setEmail(defaultEmail);
                } else {
                    user.setEmail(row.getEmail());
                }
                user.setPhone(row.getPhone());
                user.setIsActive(true);
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                String password = row.getPassword();
                // 密码加盐加密
                String salt = passwordUtil.generateSalt();
                user.setSalt(salt);
                user.setPassword(passwordUtil.hashPassword(password, salt));

                // 班级处理
                if (row.getClassId() != null) {
                    classRepository.findById(row.getClassId())
                            .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND, "班级不存在"));
                    user.setClassId(row.getClassId());
                }

                // 获取角色
                String roleNameInput = row.getRoleName();
                if (roleNameInput == null || roleNameInput.isBlank()) {
                    throw new BusinessException(ErrorCode.ROLE_BLANK, "用户角色不能为空");
                }
                // 去除前后空格
                final String roleName = roleNameInput.trim();
                Role defaultRole = roleRepository.findByRoleName(roleName)
                        .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND, 
                                "角色不存在，角色名称: \"" + roleName + "\"。请使用：\"超级管理员\"、\"教师\"或\"普通用户\""));


                // 分配角色
                user.setRoles(Set.of(defaultRole));

                // 保存用户
                userRepository.save(user);
                
                // 如果用户是学生且有班级ID，创建学生班级关联
                if (row.getClassId() != null && "USER".equals(defaultRole.getRoleCode())) {
                    // 验证班级是否存在（之前已验证，这里再次确认）
                    Class classEntity = classRepository.findById(row.getClassId())
                            .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND, "班级不存在"));
                    
                    // 检查是否已存在关联（防止重复）
                    if (!studentClassRepository.existsByClassIdAndStudentId(row.getClassId(), user.getId())) {
                        // 创建学生班级关联记录
                        StudentClass studentClass = new StudentClass();
                        studentClass.setStudentId(user.getId());
                        studentClass.setClassId(row.getClassId());
                        studentClass.setIsActive(true);
                        studentClass.setEnrolledAt(LocalDateTime.now());
                        studentClass.setCreatedAt(LocalDateTime.now());
                        studentClassRepository.save(studentClass);
                        
                        // 更新班级的学生人数
                        classEntity.setCurrentStudents(
                                classEntity.getCurrentStudents() != null ? 
                                classEntity.getCurrentStudents() + 1 : 1
                        );
                        classRepository.save(classEntity);
                    }
                }
                
                success++;

            } catch (Exception e) {
                // 收集失败记录
                Map<String, Object> failedRecord = new HashMap<>();
                failedRecord.put("row", rowIndex);
                failedRecord.put("name", row.getName());
                failedRecord.put("username", row.getUsername());
                failedRecord.put("email", row.getEmail());
                failedRecord.put("phone", row.getPhone());
                failedRecord.put("classId", row.getClassId());
                failedRecord.put("roleName", row.getRoleName());
                failedRecord.put("error", e.getMessage());
                failedRecords.add(failedRecord);
            }
        }

        return Map.of(
                "success", success,
                "fail", failedRecords.size(),
                "failedRecords", failedRecords
        );
    }

}
