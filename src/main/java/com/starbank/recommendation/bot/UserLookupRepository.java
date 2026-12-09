
package com.starbank.recommendation.bot;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Поиск пользователя банка по имени и фамилии для телеграм-бота.
 * <p>
 * Основная база только читается, поэтому здесь обычный select через {@link JdbcTemplate}.
 */
@Repository
public class UserLookupRepository {

    private static final String FIND_BY_FULL_NAME = """
            SELECT id, first_name, last_name
            FROM users
            WHERE lower(first_name) = lower(?)
              AND lower(last_name) = lower(?)
            """;

    private final JdbcTemplate jdbcTemplate;

    /**
     * Создаёт репозиторий поиска пользователей.
     *
     * @param jdbcTemplate Шаблон запросов к базе банка
     */
    public UserLookupRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Ищет пользователей по имени и фамилии без учёта регистра.
     *
     * @param firstName Имя
     * @param lastName Фамилия
     * @return Найденные пользователи
     */
    public List<BankUser> findByFullName(String firstName, String lastName) {
        return jdbcTemplate.query(FIND_BY_FULL_NAME,
                (rs, rowNum) -> new BankUser(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("first_name"),
                        rs.getString("last_name")),
                firstName, lastName);
    }

    /** Пользователь банка: идентификатор и полное имя. */
    public record BankUser(UUID id, String firstName, String lastName) {

        public String fullName() {
            return firstName + " " + lastName;
        }
    }
}
