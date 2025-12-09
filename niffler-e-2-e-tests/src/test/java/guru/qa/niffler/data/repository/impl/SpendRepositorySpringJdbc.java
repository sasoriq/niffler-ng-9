package guru.qa.niffler.data.repository.impl;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.dao.SpendDao;
import guru.qa.niffler.data.entity.spend.CategoryEntity;
import guru.qa.niffler.data.entity.spend.SpendEntity;
import guru.qa.niffler.data.mapper.CategoryEntityRowMapper;
import guru.qa.niffler.data.mapper.SpendEntityRowMapper;
import guru.qa.niffler.data.repository.SpendRepository;
import guru.qa.niffler.data.tpl.DataSources;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class SpendRepositorySpringJdbc implements SpendRepository {

  private static final Config CFG = Config.getInstance();
  private static final String URL = CFG.spendJdbcUrl();

  @Override
  public SpendEntity create(SpendEntity spend) {
    JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
    KeyHolder kh = new GeneratedKeyHolder();
    jdbcTemplate.update(con -> {
      PreparedStatement ps = con.prepareStatement(
          "INSERT INTO spend (username, spend_date, currency, amount, description, category_id) " +
              "VALUES ( ?, ?, ?, ?, ?, ?)",
          Statement.RETURN_GENERATED_KEYS
      );
      ps.setString(1, spend.getUsername());
      ps.setDate(2, new java.sql.Date(spend.getSpendDate().getTime()));
      ps.setString(3, spend.getCurrency().name());
      ps.setDouble(4, spend.getAmount());
      ps.setString(5, spend.getDescription());
      ps.setObject(6, spend.getCategory().getId());
      return ps;
    }, kh);

    final UUID generatedKey = (UUID) kh.getKeys().get("id");
    spend.setId(generatedKey);
    return spend;
  }

    @Override
    public SpendEntity updateSpend(SpendEntity spend) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE \"spend\" SET currency = ?, amount = ?, description = ?"
            );
            ps.setString(1, spend.getCurrency().name());
            ps.setDouble(2, spend.getAmount());
            ps.setString(3, spend.getDescription());
            return ps;
        });
        return spend;
    }

    @Override
    public CategoryEntity create(CategoryEntity category) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO \"category\" (username, name, archived) " +
                            "VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, category.getUsername());
            ps.setString(2, category.getName());
            ps.setBoolean(3, category.isArchived());
            return ps;
        }, kh);

        final UUID generatedKey = (UUID) Objects.requireNonNull(kh.getKeys()).get("id");
        category.setId(generatedKey);
        return category;
    }

    @Override
    public Optional<CategoryEntity> findCategoryById(UUID id) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
        return Optional.ofNullable(
                jdbcTemplate.queryForObject(
                        "SELECT * FROM \"category\" WHERE id = ?",
                        CategoryEntityRowMapper.instance,
                        id
                )
        );
    }

    @Override
    public Optional<CategoryEntity> findCategoryByUsernameAndSpendName(String username, String name) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
        return Optional.ofNullable(
                jdbcTemplate.queryForObject(
                "SELECT c.id AS c_id, c.username AS c_username," +
                        "c.name AS c_name, c.archived AS c_archived " +
                        "FROM spend s LEFT JOIN category c ON c_id = s.category_id WHERE s.username = ? ",
                CategoryEntityRowMapper.instance,
                username, name
                )
        );
    }

    @Override
    public Optional<SpendEntity> findSpendById(UUID id) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
        try {
            return Optional.ofNullable(
                    jdbcTemplate.queryForObject(
                            "SELECT s.id AS s_id, s.username AS s_username, s.spend_date AS s_spend_date," +
                                    "s.currency AS s_currency, s.amount AS s_amount, s.description AS s_description," +
                                    "s.category_id AS s_category_id " +
                                    "FROM spend s LEFT JOIN category c ON c.id = s_category_id WHERE s_id = ? ",
                            SpendEntityRowMapper.instance,
                            id
                    )
            );
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<SpendEntity> findSpendByUsernameAndSpendDescription(String username, String description) {
      JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
      return Optional.ofNullable(
              jdbcTemplate.queryForObject(
                      "SELECT s.id AS s_id, s.username AS s_username, s.spend_date AS s_spend_date," +
                              "s.currency AS s_currency, s.amount AS s_amount, s.description AS s_description," +
                              "s.category_id AS s_category_id " +
                              "FROM spend s LEFT JOIN category c ON c.id = s.category_id WHERE s_username = ? AND s_description = ? ",
                      SpendEntityRowMapper.instance,
                      username,
                      description
              )
      );
    }

    @Override
    public List<SpendEntity> findAllByUsername(String username) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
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
    public void removeSpend(SpendEntity spend) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM \"spend\" WHERE id = ? "
            );
            ps.setObject(1, spend.getId());
            return ps;
        });
    }

    @Override
    public void removeCategory(CategoryEntity category) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(URL));
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM \"category\" WHERE id = ? "
            );
            ps.setObject(1, category.getId());
            return ps;
        });
    }
}
