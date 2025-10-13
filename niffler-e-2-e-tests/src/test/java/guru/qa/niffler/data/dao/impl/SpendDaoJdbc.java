package guru.qa.niffler.data.dao.impl;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.Databases;
import guru.qa.niffler.data.dao.SpendDao;
import guru.qa.niffler.data.entity.spend.CategoryEntity;
import guru.qa.niffler.data.entity.spend.SpendEntity;
import guru.qa.niffler.model.CurrencyValues;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SpendDaoJdbc implements SpendDao {

  private static final Config CFG = Config.getInstance();

  @Override
  public SpendEntity create(SpendEntity spend) {
    try (Connection connection = Databases.connection(CFG.spendJdbcUrl())) {
      try (PreparedStatement ps = connection.prepareStatement(
          "INSERT INTO spend (username, spend_date, currency, amount, description, category_id) " +
              "VALUES ( ?, ?, ?, ?, ?, ?)",
          Statement.RETURN_GENERATED_KEYS
      )) {
        ps.setString(1, spend.getUsername());
        ps.setDate(2, spend.getSpendDate());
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
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public Optional<SpendEntity> findSpendById(UUID id) {
    try (Connection connection = Databases.connection(CFG.spendJdbcUrl())) {
      try (PreparedStatement ps = connection.prepareStatement(
              "SELECT s.id AS s_id, s.username AS s_username, s.spend_date AS s_spend_date," +
                      "s.currency AS s_currency, s.amount AS s_amount, s.description AS s_description," +
                      "s.category_id AS s_category_id, c.id AS c_id, c.username AS c_username," +
                      "c.name AS c_name, c.archived AS c_archived " +
                      "FROM spend s LEFT JOIN category c ON c.id = s.category_id WHERE s.id = ? "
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
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public List<SpendEntity> findAllByUsername(String username) {
    try (Connection connection = Databases.connection(CFG.spendJdbcUrl())) {
      try (PreparedStatement ps = connection.prepareStatement(
              "SELECT s.id AS s_id, s.username AS s_username, s.spend_date AS s_spend_date," +
                      "s.currency AS s_currency, s.amount AS s_amount, s.description AS s_description," +
                      "s.category_id AS s_category_id, c.id AS c_id, c.username AS c_username," +
                      "c.name AS c_name, c.archived AS c_archived " +
                      "FROM spend s LEFT JOIN category c ON c.id = s.category_id WHERE s.username = ? "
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
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void deleteSpend(SpendEntity spend) {
    try (Connection connection = Databases.connection(CFG.spendJdbcUrl())) {
      try (PreparedStatement ps = connection.prepareStatement(
              "DELETE FROM spend WHERE id = ? "
      )) {
        ps.setObject(1, spend.getId());
        ps.executeUpdate();
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  private SpendEntity mapSpend(ResultSet rs) throws SQLException {
      SpendEntity se = new SpendEntity();
      se.setId(rs.getObject("s_id", UUID.class));
      se.setUsername(rs.getString("s_username"));
      se.setSpendDate(rs.getDate("s_spend_date"));
      se.setCurrency(CurrencyValues.valueOf(rs.getString("s_currency")));
      se.setAmount(rs.getDouble("s_amount"));
      se.setDescription(rs.getString("s_description"));

      final UUID categoryId = rs.getObject("s_category_id", UUID.class);
      if (categoryId != null) {
        CategoryEntity ce = new CategoryEntity();
        ce.setId(rs.getObject("c_id", UUID.class));
        ce.setName(rs.getString("c_name"));
        ce.setUsername(rs.getString("c_username"));
        ce.setArchived(rs.getBoolean("c_archived"));
        se.setCategory(ce);
      } else {
        se.setCategory(null);
      }

      return se;
  }
}
