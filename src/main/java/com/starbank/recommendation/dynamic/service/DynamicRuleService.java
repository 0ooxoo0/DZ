
package com.starbank.recommendation.dynamic.service;

import com.starbank.recommendation.dynamic.dto.DynamicRuleQueryDto;
import com.starbank.recommendation.dynamic.dto.DynamicRuleRequest;
import com.starbank.recommendation.dynamic.dto.DynamicRuleResponse;
import com.starbank.recommendation.dynamic.entity.DynamicRule;
import com.starbank.recommendation.dynamic.entity.DynamicRuleQuery;
import com.starbank.recommendation.dynamic.exception.RuleNotFoundException;
import com.starbank.recommendation.dynamic.query.QueryType;
import com.starbank.recommendation.dynamic.repository.DynamicRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Сохранение, удаление и выдача динамических правил.
 * <p>
 * Вместе с правилом создаётся и удаляется его статистика срабатываний.
 */
@Service
@Transactional
public class DynamicRuleService {

    private final DynamicRuleRepository repository;
    private final RuleStatisticService ruleStatisticService;
    private final DynamicRuleValidator validator;

    /**
     * Создаёт сервис динамических правил.
     *
     * @param repository Репозиторий правил
     * @param ruleStatisticService Сервис статистики срабатываний
     * @param validator Валидатор входных данных
     */
    public DynamicRuleService(DynamicRuleRepository repository,
                              RuleStatisticService ruleStatisticService,
                              DynamicRuleValidator validator) {
        this.repository = repository;
        this.ruleStatisticService = ruleStatisticService;
        this.validator = validator;
    }

    /**
     * Проверяет и сохраняет новое правило, создавая запись статистики.
     *
     * @param request Тело запроса
     * @return Сохранённое правило
     */
    public DynamicRuleResponse create(DynamicRuleRequest request) {
        validator.validate(request);
        DynamicRule rule = repository.save(toEntity(request));

        // правило сразу попадает в статистику, даже если ещё ни разу не срабатывало
        ruleStatisticService.registerRule(rule);

        return DynamicRuleResponse.from(rule);
    }

    /**
     * Возвращает все правила.
     *
     * @return Список правил
     */
    @Transactional(readOnly = true)
    public List<DynamicRuleResponse> findAll() {
        return repository.findAll().stream()
                .map(DynamicRuleResponse::from)
                .toList();
    }

    /**
     * Удаляет правило по его id. Если правила с таким id нет, ищем правило
     * по product_id: в задании путь удаления описан через продукт.
     * <p>
     * Статистика удаляется до правила в той же транзакции, поэтому счётчиков
     * без правила не остаётся.
     */
    public void delete(UUID idOrProductId) {
        if (repository.existsById(idOrProductId)) {
            ruleStatisticService.deleteByRuleId(idOrProductId);
            repository.deleteById(idOrProductId);
            return;
        }
        List<DynamicRule> rules = repository.findByProductId(idOrProductId);
        if (rules.isEmpty()) {
            throw new RuleNotFoundException(idOrProductId);
        }
        for (DynamicRule rule : rules) {
            ruleStatisticService.deleteByRuleId(rule.getId());
        }
        repository.deleteAll(rules);
    }

    private DynamicRule toEntity(DynamicRuleRequest request) {
        DynamicRule rule = new DynamicRule();
        rule.setProductName(request.productName());
        rule.setProductId(request.productId());
        rule.setProductText(request.productText());

        List<DynamicRuleQuery> queries = new ArrayList<>();
        List<DynamicRuleQueryDto> queryDtos = request.rule();
        for (int i = 0; i < queryDtos.size(); i++) {
            DynamicRuleQueryDto dto = queryDtos.get(i);
            DynamicRuleQuery query = new DynamicRuleQuery();
            query.setRule(rule);
            query.setQueryType(QueryType.valueOf(dto.query()));
            query.setNegate(Boolean.TRUE.equals(dto.negate()));
            query.setQueryOrder(i);
            query.setArguments(new ArrayList<>(dto.arguments()));
            queries.add(query);
        }
        rule.setQueries(queries);
        return rule;
    }
}
