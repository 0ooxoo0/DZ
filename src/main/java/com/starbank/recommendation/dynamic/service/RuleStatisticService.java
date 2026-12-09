
package com.starbank.recommendation.dynamic.service;

import com.starbank.recommendation.dynamic.dto.RuleStatisticDto;
import com.starbank.recommendation.dynamic.dto.RuleStatsResponse;
import com.starbank.recommendation.dynamic.entity.DynamicRule;
import com.starbank.recommendation.dynamic.entity.RuleStatistic;
import com.starbank.recommendation.dynamic.repository.DynamicRuleRepository;
import com.starbank.recommendation.dynamic.repository.RuleStatisticRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Статистика срабатываний динамических правил.
 * <p>
 * Счётчик увеличивается атомарным SQL-запросом update ... set count = count + 1,
 * поэтому одновременные запросы не теряют срабатывания.
 */
@Service
public class RuleStatisticService {

    private final RuleStatisticRepository statisticRepository;
    private final DynamicRuleRepository ruleRepository;

    /**
     * Создаёт сервис статистики.
     *
     * @param statisticRepository Репозиторий статистики
     * @param ruleRepository Репозиторий правил
     */
    public RuleStatisticService(RuleStatisticRepository statisticRepository,
                                DynamicRuleRepository ruleRepository) {
        this.statisticRepository = statisticRepository;
        this.ruleRepository = ruleRepository;
    }

    /** Создаёт запись статистики с нулевым счётчиком при сохранении правила. */
    /**
     * Создаёт запись статистики с нулевым счётчиком.
     *
     * @param rule Правило
     */
    public void registerRule(DynamicRule rule) {
        RuleStatistic statistic = new RuleStatistic();
        statistic.setRule(rule);
        statistic.setCount(0L);
        statisticRepository.save(statistic);
    }

    /**
     * Увеличивает счётчик срабатываний правила на единицу.
     * <p>
     * Если записи статистики ещё нет (правило создано до появления счётчиков),
     * она создаётся здесь же. Конфликт вставки при гонке игнорируется: второй поток
     * просто повторит инкремент.
     */
    @Transactional
    public void increment(UUID ruleId) {
        int updated = statisticRepository.incrementByRuleId(ruleId);
        if (updated > 0) {
            return;
        }
        DynamicRule rule = ruleRepository.findById(ruleId).orElse(null);
        if (rule == null) {
            return;
        }
        try {
            RuleStatistic statistic = new RuleStatistic();
            statistic.setRule(rule);
            statistic.setCount(1L);
            statisticRepository.saveAndFlush(statistic);
        } catch (DataIntegrityViolationException e) {
            statisticRepository.incrementByRuleId(ruleId);
        }
    }

    @Transactional
    /**
     * Удаляет статистику правила.
     *
     * @param ruleId Идентификатор правила
     */
    public void deleteByRuleId(UUID ruleId) {
        statisticRepository.deleteByRuleId(ruleId);
    }

    /**
     * Возвращает статистику по всем правилам. Правила без единого срабатывания
     * попадают в ответ со значением 0.
     */
    @Transactional(readOnly = true)
    public RuleStatsResponse getStatistics() {
        List<DynamicRule> rules = ruleRepository.findAll();
        Map<UUID, Long> counters = new HashMap<>();
        statisticRepository.findAll().forEach(statistic ->
                counters.put(statistic.getRule().getId(), statistic.getCount()));

        List<RuleStatisticDto> stats = new ArrayList<>();
        for (DynamicRule rule : rules) {
            long count = counters.getOrDefault(rule.getId(), 0L);
            stats.add(new RuleStatisticDto(rule.getId().toString(), Long.toString(count)));
        }
        return new RuleStatsResponse(stats);
    }
}
