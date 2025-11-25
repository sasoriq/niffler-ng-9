package guru.qa.niffler.data.dao.impl;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.dao.AuthAuthorityDao;
import guru.qa.niffler.data.entity.auth.AuthorityEntity;
import guru.qa.niffler.model.Authority;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static guru.qa.niffler.data.tpl.Connections.holder;

public class AuthAuthorityDaoJdbc implements AuthAuthorityDao {

    private static final Config CFG = Config.getInstance();

    @Override
    public void create(AuthorityEntity[] authorities) {
        try (PreparedStatement ps = holder(CFG.authJdbcUrl()).connection().prepareStatement(
                "INSERT INTO \"authority\" (user_id, authority)"
                + "VALUES (?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS
        )) {
            for (AuthorityEntity authority : authorities) {
                ps.setObject(1, authority.getUserId());
                ps.setString(2, authority.getAuthority().name());
                ps.addBatch();
            }

            ps.executeBatch();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.isBeforeFirst()) {
                    throw new SQLException("Can`t find id in ResultSet");
                }
                int i = 0;
                while (rs.next()) {
                    authorities[i].setId(rs.getObject("id", UUID.class));
                    i++;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<AuthorityEntity> findAll() {
        try (PreparedStatement ps = holder(CFG.authJdbcUrl()).connection().prepareStatement(
                "SELECT * from \"authority\""
        )) {
        ps.execute();
        List<AuthorityEntity> result = new ArrayList<>();
        try (ResultSet rs = ps.getResultSet()) {
            while (rs.next()) {
                AuthorityEntity ae = new AuthorityEntity();
                ae.setId(rs.getObject("id", UUID.class));
                ae.setUserId(rs.getObject("user_id", UUID.class));
                ae.setAuthority(Authority.valueOf(rs.getString("authority")));
                result.add(ae);
            }
        }
        return result;
        } catch (SQLException e) {
                throw new RuntimeException(e);
          }
    }
}
