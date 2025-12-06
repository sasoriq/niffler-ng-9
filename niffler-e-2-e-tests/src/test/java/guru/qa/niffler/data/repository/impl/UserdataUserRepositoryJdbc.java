package guru.qa.niffler.data.repository.impl;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.entity.userdata.FriendshipStatus;
import guru.qa.niffler.data.entity.userdata.UdUserEntity;
import guru.qa.niffler.data.repository.UserdataUserRepository;
import guru.qa.niffler.model.CurrencyValues;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static guru.qa.niffler.data.tpl.Connections.holder;

public class UserdataUserRepositoryJdbc implements UserdataUserRepository {

  private static final Config CFG = Config.getInstance();

  @Override
  public UdUserEntity create(UdUserEntity user) {
    try (PreparedStatement ps = holder(CFG.userdataJdbcUrl()).connection().prepareStatement(
        "INSERT INTO \"user\" (username, currency) VALUES (?, ?)",
      PreparedStatement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, user.getUsername());
      ps.setString(2, user.getCurrency().name());
      ps.setString(3, user.getFirstname());
      ps.setString(4, user.getSurname());
      ps.setBytes(5, user.getPhoto());
      ps.setBytes(6, user.getPhotoSmall());
      ps.setString(7, user.getFullName());
      ps.executeUpdate();
      final UUID generatedUserId;
      try (ResultSet rs = ps.getGeneratedKeys()) {
        if (rs.next()) {
          generatedUserId = rs.getObject("id", UUID.class);
        } else {
          throw new IllegalStateException("Can`t find id in ResultSet");
        }
      }
      user.setId(generatedUserId);
      return user;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

    @Override
    public UdUserEntity update(UdUserEntity user) {
      try (PreparedStatement ps = holder(CFG.userdataJdbcUrl()).connection().prepareStatement(
              "UPDATE \"user\" SET currency = ?, firstname = ?, surname = ?, photo = ?, photo_small = ?, full_name = ? WHERE id = ?"
      )) {
          ps.setString(1, user.getCurrency().name());
          ps.setString(2, user.getFirstname());
          ps.setString(3, user.getSurname());
          ps.setBytes(4, user.getPhoto());
          ps.setBytes(5, user.getPhotoSmall());
          ps.setString(6, user.getFullName());
          ps.setObject(7, user.getId());
          ps.executeUpdate();
          return user;

      } catch (SQLException e) {
          throw new RuntimeException(e);
      }
    }

    @Override
  public Optional<UdUserEntity> findById(UUID id) {
    try (PreparedStatement ps = holder(CFG.userdataJdbcUrl()).connection().prepareStatement("SELECT * FROM \"user\" WHERE id = ? ")) {
      ps.setObject(1, id);

            ps.execute();
            try (ResultSet rs = ps.getResultSet()) {
                if (rs.next()) {
                    UdUserEntity ue = mapUser(rs);
                    return Optional.of(ue);
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<UdUserEntity> findAll() {
        try (PreparedStatement ps = holder(CFG.userdataJdbcUrl()).connection().prepareStatement(
                "SELECT * from \"user\""
        )) {
            ps.execute();
            List<UdUserEntity> result = new ArrayList<>();
            try (ResultSet rs = ps.getResultSet()) {
                while (rs.next()) {
                    UdUserEntity aue = mapUser(rs);
                    result.add(aue);
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<UdUserEntity> findByUsername(String username) {
      try (PreparedStatement ps = holder(CFG.userdataJdbcUrl()).connection().prepareStatement(
              "SELECT * FROM \"user\" WHERE username = ?"
      )) {
          ps.setObject(1, username);
          ps.execute();

          try (ResultSet rs = ps.getResultSet()) {
              if (rs.next()) {
                  UdUserEntity ue = mapUser(rs);
                  return Optional.of(ue);
              } else {
                  return Optional.empty();
              }
          }
      } catch (SQLException e) {
          throw new RuntimeException(e);
      }
    }

    @Override
    public void sendInvitation(UdUserEntity requester, UdUserEntity addressee) {
        try (PreparedStatement ps = holder(CFG.userdataJdbcUrl()).connection().prepareStatement(
                "INSERT INTO \"friendship\" (requester_id, addressee_id, status, created_date) VALUES (?, ?, ?)"))
        {
            ps.setObject(1, requester.getId());
            ps.setObject(2, addressee.getId());
            ps.setString(3, FriendshipStatus.PENDING.name());
            ps.setDate(4, new Date(System.currentTimeMillis()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addFriend(UdUserEntity requester, UdUserEntity addressee) {
        try (PreparedStatement reqPs = holder(CFG.userdataJdbcUrl()).connection().prepareStatement(
                "INSERT INTO \"friendship\" (requester_id, addressee_id, status) VALUES (?, ?, ?)"
        ); PreparedStatement statusPs = holder(CFG.userdataJdbcUrl()).connection().prepareStatement(
                "UPDATE \"friendship\" SET status = ? WHERE requester_id = ? AND addressee_id = ?"
        )) {
            reqPs.setObject(1, addressee.getId());
            reqPs.setObject(2, requester.getId());
            reqPs.setString(3, FriendshipStatus.ACCEPTED.name());
            reqPs.setDate(4, new Date(System.currentTimeMillis()));
            reqPs.executeUpdate();

            statusPs.setString(1, FriendshipStatus.ACCEPTED.name());
            statusPs.setObject(2, requester.getId());
            statusPs.setObject(3, addressee.getId());
            statusPs.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void removeUser(UdUserEntity user) {
        try (PreparedStatement ps = holder(CFG.userdataJdbcUrl()).connection().prepareStatement(
                "DELETE FROM \"user\" WHERE id = ?"
        )) {
            ps.setObject(1, user.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private UdUserEntity mapUser(ResultSet rs) throws SQLException {
        UdUserEntity ue = new UdUserEntity();
        ue.setId(rs.getObject("id", UUID.class));
        ue.setUsername(rs.getString("username"));
        ue.setCurrency(rs.getObject("currency", CurrencyValues.class));
        ue.setFirstname(rs.getString("firstname"));
        ue.setSurname(rs.getString("surname"));
        ue.setPhoto(rs.getObject("photo", byte[].class));
        ue.setPhotoSmall(rs.getObject("photo_small", byte[].class));
        ue.setFullName(rs.getString("full_name"));
        return ue;
    }
}