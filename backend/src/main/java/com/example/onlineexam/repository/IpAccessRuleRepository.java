package com.example.onlineexam.repository;

import com.example.onlineexam.entity.IpAccessRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * IP 访问规则数据访问层，查询考试相关的白名单与黑名单规则。
 */
public interface IpAccessRuleRepository extends JpaRepository<IpAccessRule, Long> {

    List<IpAccessRule> findByRuleTypeAndEnabledTrueOrderBySortOrderAscIdAsc(IpAccessRule.RuleType ruleType);
}
