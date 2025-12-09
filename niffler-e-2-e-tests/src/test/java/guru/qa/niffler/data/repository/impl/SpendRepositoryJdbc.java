package guru.qa.niffler.data.repository.impl;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.dao.SpendDao;
import guru.qa.niffler.data.entity.spend.CategoryEntity;
import guru.qa.niffler.data.entity.spend.SpendEntity;
import guru.qa.niffler.data.repository.SpendRepository;
import guru.qa.niffler.model.CurrencyValues;
import org.hibernate.annotations.processing.SQL;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static guru.qa.niffler.data.tpl.Connections.holder;

public class SpendRepositoryJdbc implements SpendRepository {

  private static final Config CFG = Config.getInstance();

  @Override
  public SpendEntity create(SpendEntity spend) {
    try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
        "INSERT INTO \"spend\" (username, spend_date, currency, amount, description, category_id) " +
            "VALUES ( ?, ?, ?, ?, ?, ?)",
        Statement.RETURN_GENERATED_KEYS
    )) {
      ps.setString(1, spend.getUsername());
      ps.setDate(2, new java.sql.Date(spend.getSpendDate().getTime()));
      ps.setString(3, spend.getCurrency().name());
      ps.setDouble(4, spend.getAmount());
      ps.setString(5, spend.getDescription());
      ps.setObject(6, spend.getCategory().getId());

      ps.executeUpdate();

      final UUID generatedKey;
      try (ResultSet rs = ps.getGeneratedKeys()) {
        if (rs.next()) {
          generatedKey = rs.getObject("id", UUID.class);
        } else {
          throw new SQLException("Can`t find id in ResultSet");
        }
      }
      spend.setId(generatedKey);
      return spend;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public SpendEntity updateSpend(SpendEntity spend) {
    try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
            "UPDATE \"spend\" SET currency = ?, amount = ?, description = ?"
    )) {
      ps.setString(1, spend.getCurrency().name());
      ps.setDouble(2, spend.getAmount());
      ps.setString(3, spend.getDescription());
      ps.executeUpdate();
      return spend;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public CategoryEntity create(CategoryEntity category) {
    try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
            "INSERT INTO category (username, name, archived) " +
                    "VALUES (?, ?, ?)",
            Statement.RETURN_GENERATED_KEYS
    )) {
      ps.setString(1, category.getUsername());
      ps.setString(2, category.getName());
      ps.setBoolean(3, category.isArchived());

      ps.executeUpdate();

      final UUID generatedKey;
      try (ResultSet rs = ps.getGeneratedKeys()) {
        if (rs.next()) {
          generatedKey = rs.getObject("id", UUID.class);
        } else {
          throw new SQLException("Can`t find id in ResultSet");
        }
      }
      category.setId(generatedKey);
      return category;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public Optional<CategoryEntity> findCategoryById(UUID id) {
    try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
            "SELECT * FROM \"category\" WHERE id = ? "
    )) {
      ps.setObject(1, id);
      ps.execute();

      try (ResultSet rs = ps.getResultSet()) {
        if (rs.next()) {
          CategoryEntity ce = mapCategory(rs);
          return Optional.of(ce);
        } else {
          return Optional.empty();
        }
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public Optional<CategoryEntity> findCategoryByUsernameAndSpendName(String username, String name) {
    try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
            "SELECT * FROM \"category\" c JOIN \"spend\" ON c.id = s.category_id s WHERE s.username = ? AND s.name = ?"
    )) {
      ps.setString(1, username);
      ps.setString(2, name);
      ps.execute();

      try (ResultSet rs = ps.getResultSet()) {
        if (rs.next()) {
          CategoryEntity ce = mapCategory(rs);
          return Optional.of(ce);
        } else {
          return Optional.empty();
        }
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public Optional<SpendEntity> findSpendById(UUID id) {
      try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
              "SELECT * FROM \"spend\" WHERE id = ? "
      )) {
        ps.setObject(1, id);
        ps.execute();

        try (ResultSet rs = ps.getResultSet()) {
          if (rs.next()) {
            SpendEntity se = mapSpend(rs);
            return Optional.of(se);
          } else {
            return Optional.empty();
          }
        }
      } catch (SQLException e) {
        throw new RuntimeException(e);
      }
  }

  @Override
  public Optional<SpendEntity> findSpendByUsernameAndSpendDescription(String username, String description) {
    try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
            "SELECT * FROM \"category\" c JOIN \"spend\" ON c.id = s.category_id s WHERE s.username = ? AND s.description = ?"
    )) {
      ps.setString(1, username);
      ps.setString(2, description);
      ps.execute();

      try (ResultSet rs = ps.getResultSet()) {
        if (rs.next()) {
          SpendEntity se = mapSpend(rs);
          return Optional.of(se);
        } else {
          return Optional.empty();
        }
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public List<SpendEntity> findAllByUsername(String username) {
      try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
              "SELECT * FROM \"spend\" WHERE username = ? "
      )) {
        ps.setObject(1, username);
        ps.execute();

        try (ResultSet rs = ps.getResultSet()) {
          List<SpendEntity> result = new ArrayList<>();
          while (rs.next()) {
            result.add(mapSpend(rs));
          }
          return result;
        }
      } catch (SQLException e) {
        throw new RuntimeException(e);
    }
  }

  @Override
  public void removeSpend(SpendEntity spend) {
    try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
            "DELETE FROM \"spend\" WHERE id = ? "
    )) {
      ps.setObject(1, spend.getId());
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void removeCategory(CategoryEntity category) {
    try (PreparedStatement ps = holder(CFG.spendJdbcUrl()).connection().prepareStatement(
            "DELETE FROM \"category\" WHERE id = ? "
    )) {
      // TODO: если я удаляю категорию, тогда она должна удалиться и у спендов, в которых она есть, верно?
      // трата целиком должна удалиться получается? насколько это ок? Или мы можем удалять только те категории, трат по которым нет?
      ps.setObject(1, category.getId());
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  private SpendEntity mapSpend(ResultSet rs) throws SQLException {
    SpendEntity se = new SpendEntity();
    se.setId(rs.getObject("id", UUID.class));
    se.setUsername(rs.getString("username"));
    se.setSpendDate(rs.getDate("spend_date"));
    se.setCurrency(CurrencyValues.valueOf(rs.getString("currency")));
    se.setAmount(rs.getDouble("amount"));
    se.setDescription("description");
    return se;
  }

  private CategoryEntity mapCategory(ResultSet rs) throws SQLException {
    CategoryEntity ce = new CategoryEntity();
    ce.setId(rs.getObject("id", UUID.class));
    ce.setUsername(rs.getString("username"));
    ce.setName(rs.getString("name"));
    ce.setArchived(rs.getBoolean("archived"));
    return ce;
  }
}
