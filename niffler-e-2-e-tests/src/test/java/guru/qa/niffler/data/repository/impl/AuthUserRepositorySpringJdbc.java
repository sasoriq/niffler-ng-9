package guru.qa.niffler.data.repository.impl;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.entity.auth.AuthUserEntity;
import guru.qa.niffler.data.entity.auth.AuthorityEntity;
import guru.qa.niffler.data.mapper.AuthUserEntityRowMapper;
import guru.qa.niffler.data.repository.AuthUserRepository;
import guru.qa.niffler.data.tpl.DataSources;
import guru.qa.niffler.model.Authority;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AuthUserRepositorySpringJdbc implements AuthUserRepository {

  private static final Config CFG = Config.getInstance();

  @Override
  public AuthUserEntity create(AuthUserEntity user) {
    JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(CFG.authJdbcUrl()));
    KeyHolder kh = new GeneratedKeyHolder();
    jdbcTemplate.update(con -> {
      PreparedStatement ps = con.prepareStatement(
          "INSERT INTO \"user\" (username, password, enabled, account_non_expired, account_non_locked, credentials_non_expired) " +
              "VALUES (?,?,?,?,?,?)",
          Statement.RETURN_GENERATED_KEYS
      );
      ps.setString(1, user.getUsername());
      ps.setString(2, user.getPassword());
      ps.setBoolean(3, user.getEnabled());
      ps.setBoolean(4, user.getAccountNonExpired());
      ps.setBoolean(5, user.getAccountNonLocked());
      ps.setBoolean(6, user.getCredentialsNonExpired());
      return ps;
    }, kh);

    final UUID generatedKey = (UUID) Objects.requireNonNull(kh.getKeys()).get("id");
    user.setId(generatedKey);

    jdbcTemplate.batchUpdate(
      "INSERT INTO \"authority\" (user_id, authority) VALUES (? , ?)",
            new BatchPreparedStatementSetter() {
              @Override
              public void setValues(PreparedStatement ps, int i) throws SQLException {
                AuthorityEntity a = user.getAuthorities().get(i);
                ps.setObject(1, generatedKey);
                ps.setString(2, a.getAuthority().name());
              }

              @Override
              public int getBatchSize() {
                return user.getAuthorities().size();
              }
            }
    );
    return user;
  }

    @Override
    public AuthUserEntity update(AuthUserEntity user) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(CFG.authJdbcUrl()));
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
            "UPDATE \"user\" SET enabled = ?, account_non_expired = ?, account_non_locked = ?, credentials_non_expired = ? WHERE id = ?"
            );
            ps.setBoolean(1, user.getEnabled());
            ps.setBoolean(2, user.getAccountNonExpired());
            ps.setBoolean(3, user.getAccountNonLocked());
            ps.setBoolean(4, user.getCredentialsNonExpired());
            ps.setObject(5, user.getId());
            return ps;
        });
        return user;
    }

    @Override
    public Optional<AuthUserEntity> findById(UUID id) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(CFG.authJdbcUrl()));
        return Optional.ofNullable(
            jdbcTemplate.query(
                "SELECT a.id AS authority_id," +
                        "a.authority," +
                        "u.id AS id," +
                        "u.username," +
                        "u.password," +
                        "u.enabled," +
                        "u.account_non_expired," +
                        "u.account_non_locked," +
                        "u.credentials_non_expired " +
                        "FROM \"user\" u LEFT JOIN \"authority\" a ON u.id = a.user_id WHERE u.id = ?",
                    extractData(),
                id
            )
        );
    }

    @Override
    public Optional<AuthUserEntity> findByUsername(String username) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(CFG.authJdbcUrl()));
        return Optional.ofNullable(
                jdbcTemplate.query(
                        "SELECT a.id AS authority_id," +
                                "a.authority," +
                                "u.id AS id," +
                                "u.username," +
                                "u.password," +
                                "u.enabled," +
                                "u.account_non_expired," +
                                "u.account_non_locked," +
                                "u.credentials_non_expired " +
                                "FROM \"user\" u LEFT JOIN \"authority\" a ON u.id = a.user_id WHERE u.username = ?",
                        extractData(),
                        username
                )
        );
    }

    @Override
    public void removeUser(AuthUserEntity user) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(CFG.authJdbcUrl()));
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM \"user\" WHERE id = ?"
            );
            ps.setObject(1, user.getId());
            // TODO: узнать, настроен ли FK
            return ps;
        });
    }

    private ResultSetExtractor<AuthUserEntity> extractData() throws DataAccessException {
        return rs -> {
            Map<UUID, AuthUserEntity> userMap = new ConcurrentHashMap<>();

        UUID userId = null;

        while (rs.next()) {
            userId = rs.getObject("id", UUID.class);
            AuthUserEntity user = userMap.get(userId);
            if (user == null) {
                user = AuthUserEntityRowMapper.instance.mapRow(rs, 0);
                assert user != null;
                user.setAuthorities(new ArrayList<>());
                userMap.put(userId, user);
            }

            AuthorityEntity authority = new AuthorityEntity();
            authority.setId(rs.getObject("authority_id", UUID.class));
            authority.setAuthority(Authority.valueOf(rs.getString("authority")));
            user.getAuthorities().add(authority);
        }
        return userMap.get(userId);
        };
    }
}