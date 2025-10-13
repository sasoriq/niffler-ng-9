package guru.qa.niffler.data.dao.impl;

import guru.qa.niffler.data.dao.SpendDao;
import guru.qa.niffler.data.entity.spend.SpendEntity;
import guru.qa.niffler.data.mapper.SpendEntityRowMapper;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class SpendDaoSpringJdbc implements SpendDao {

    private final DataSource dataSource;

    public SpendDaoSpringJdbc(DataSource dataSource) {
        this.dataSource = dataSource;    }


    @Override
    public SpendEntity create(SpendEntity spend) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO \"spend\" (username, spend_date, currency, amount, description, category_id) " +
                            "VALUES ( ?, ?, ?, ?, ?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, spend.getUsername());
            ps.setDate(2, spend.getSpendDate());
            ps.setString(3, spend.getCurrency().name());
            ps.setDouble(4, spend.getAmount());
            ps.setString(5, spend.getDescription());
            ps.setObject(6, spend.getCategory().getId());
            return ps;
        }, kh);

        final UUID generatedKey = (UUID) Objects.requireNonNull(kh.getKeys()).get("id");
        spend.setId(generatedKey);
        return spend;
    }

    @Override
    public Optional<SpendEntity> findSpendById(UUID id) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        try {
            return Optional.ofNullable(
                    jdbcTemplate.queryForObject(
                            "SELECT s.id AS s_id, s.username AS s_username, s.spend_date AS s_spend_date," +
                                    "s.currency AS s_currency, s.amount AS s_amount, s.description AS s_description," +
                                    "s.category_id AS s_category_id, c.id AS c_id, c.username AS c_username," +
                                    "c.name AS c_name, c.archived AS c_archived " +
                                    "FROM spend s LEFT JOIN category c ON c.id = s.category_id WHERE s.id = ? ",
                            SpendEntityRowMapper.instance,
                            id
                    )
            );
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<SpendEntity> findAllByUsername(String username) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        return jdbcTemplate.query(
                        "SELECT s.id AS s_id, s.username AS s_username, s.spend_date AS s_spend_date," +
                                "s.currency AS s_currency, s.amount AS s_amount, s.description AS s_description," +
                                "s.category_id AS s_category_id, c.id AS c_id, c.username AS c_username," +
                                "c.name AS c_name, c.archived AS c_archived " +
                                "FROM spend s LEFT JOIN category c ON c.id = s.category_id WHERE s.username = ? ",
                        SpendEntityRowMapper.instance,
                        username
                );
    }

    @Override
    public List<SpendEntity> findAll() {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        return jdbcTemplate.query(
                "SELECT * FROM \"spend\"",
                SpendEntityRowMapper.instance
        );
    }

    @Override
    public void deleteSpend(SpendEntity spend) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.update(con -> {
           PreparedStatement ps = con.prepareStatement(
                   "DELETE FROM \"spend\" WHERE id = ? "
           );
           ps.setObject(1, spend.getId());
           return ps;
        });
    }
}
