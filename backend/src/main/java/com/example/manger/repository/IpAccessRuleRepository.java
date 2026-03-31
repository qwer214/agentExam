package com.example.manger.repository;

import com.example.manger.entity.IpAccessRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IpAccessRuleRepository extends JpaRepository<IpAccessRule, Long> {

    List<IpAccessRule> findByRuleTypeAndEnabledTrueOrderBySortOrderAscIdAsc(IpAccessRule.RuleType ruleType);
}
