package com.example.onlineexam.service;

import com.example.onlineexam.entity.IpAccessRule;
import com.example.onlineexam.entity.StudentExam;
import com.example.onlineexam.exception.BusinessException;
import com.example.onlineexam.exception.ErrorCode;
import com.example.onlineexam.repository.IpAccessRuleRepository;
import com.example.onlineexam.util.IpAddressUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 考试 IP 白名单/黑名单与会话绑定校验
 */
@Service
public class IpAccessRuleService {

    @Autowired
    private IpAccessRuleRepository ipAccessRuleRepository;

    /**
     * 校验客户端 IP 是否允许参与考试相关操作（白名单优先，再黑名单）
     */
    public void assertAllowedClientIp(String clientIp) {
        if (clientIp == null || clientIp.isEmpty()
                || "unknown".equalsIgnoreCase(clientIp)
                || "用户IP异常".equals(clientIp)) {
            throw new BusinessException(ErrorCode.IP_ACCESS_DENIED, "无法获取有效的客户端 IP，请从学校指定网络环境访问");
        }

        List<IpAccessRule> whites = ipAccessRuleRepository
                .findByRuleTypeAndEnabledTrueOrderBySortOrderAscIdAsc(IpAccessRule.RuleType.WHITELIST);
        if (!whites.isEmpty()) {
            boolean ok = whites.stream()
                    .anyMatch(r -> IpAddressUtil.matches(r.getCidrOrIp(), clientIp));
            if (!ok) {
                throw new BusinessException(ErrorCode.IP_ACCESS_DENIED,
                        "当前访问 IP 不在允许的考试网络范围内，请在指定机房或校园网环境下参加考试");
            }
        }

        List<IpAccessRule> blacks = ipAccessRuleRepository
                .findByRuleTypeAndEnabledTrueOrderBySortOrderAscIdAsc(IpAccessRule.RuleType.BLACKLIST);
        for (IpAccessRule r : blacks) {
            if (IpAddressUtil.matches(r.getCidrOrIp(), clientIp)) {
                throw new BusinessException(ErrorCode.IP_ACCESS_DENIED,
                        "当前访问 IP 已被禁止参与考试");
            }
        }
    }

    /**
     * 考试中：客户端 IP 需与首次开考时一致（防止机房代开、异地续考）
     */
    public void assertSameSessionIp(StudentExam studentExam, String currentIp) {
        if (studentExam == null || studentExam.getStatus() != StudentExam.StudentExamStatus.IN_PROGRESS) {
            return;
        }
        String bound = studentExam.getExamStartClientIp();
        if (bound == null || bound.isEmpty()) {
            return;
        }
        if (currentIp == null || currentIp.isEmpty()) {
            throw new BusinessException(ErrorCode.IP_ACCESS_DENIED, "无法校验网络环境，请重新连接后重试");
        }
        if (!bound.equals(currentIp)) {
            throw new BusinessException(ErrorCode.IP_ACCESS_DENIED,
                    "检测到网络环境与开始考试时不一致，考试会话已锁定。请使用与开考时相同的网络继续答题，或联系监考老师处理");
        }
    }

    @Transactional(readOnly = true)
    public List<IpAccessRule> listAll() {
        return ipAccessRuleRepository.findAll();
    }

    @Transactional
    public IpAccessRule create(IpAccessRule rule) {
        return ipAccessRuleRepository.save(rule);
    }

    @Transactional
    public IpAccessRule update(Long id, IpAccessRule patch) {
        IpAccessRule e = ipAccessRuleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PARAM_ERROR, "规则不存在"));
        if (patch.getRuleType() != null) {
            e.setRuleType(patch.getRuleType());
        }
        if (patch.getCidrOrIp() != null) {
            e.setCidrOrIp(patch.getCidrOrIp().trim());
        }
        if (patch.getDescription() != null) {
            e.setDescription(patch.getDescription());
        }
        if (patch.getEnabled() != null) {
            e.setEnabled(patch.getEnabled());
        }
        if (patch.getSortOrder() != null) {
            e.setSortOrder(patch.getSortOrder());
        }
        return ipAccessRuleRepository.save(e);
    }

    @Transactional
    public void delete(Long id) {
        ipAccessRuleRepository.deleteById(id);
    }
}
