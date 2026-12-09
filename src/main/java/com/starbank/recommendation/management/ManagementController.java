
package com.starbank.recommendation.management;

import com.starbank.recommendation.repository.RecommendationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Служебные методы управления сервисом.
 */
@RestController
@RequestMapping("/management")
public class ManagementController {

    private final RecommendationRepository recommendationRepository;
    private final ServiceInfoProvider serviceInfoProvider;

    /**
     * Создаёт контроллер управления.
     *
     * @param recommendationRepository Репозиторий с кешами
     * @param serviceInfoProvider Поставщик метаданных сервиса
     */
    public ManagementController(RecommendationRepository recommendationRepository,
                                ServiceInfoProvider serviceInfoProvider) {
        this.recommendationRepository = recommendationRepository;
        this.serviceInfoProvider = serviceInfoProvider;
    }

    /**
     * Очищает все закешированные результаты рекомендаций.
     * POST выбран потому, что на сервере происходят изменения.
     */
    @PostMapping("/clear-caches")
    public ResponseEntity<Void> clearCaches() {
        recommendationRepository.clearCaches();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/info")
    /**
     * Возвращает имя и версию сервиса.
     *
     * @return Метаданные сервиса
     */
    public ServiceInfo info() {
        return serviceInfoProvider.getServiceInfo();
    }
}
