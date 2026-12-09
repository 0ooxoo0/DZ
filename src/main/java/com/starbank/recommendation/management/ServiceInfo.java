
package com.starbank.recommendation.management;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Информация о сервисе для общего списка сервисов банка.
 */
public record ServiceInfo(
        @JsonProperty("name") String name,
        @JsonProperty("version") String version) {
}
