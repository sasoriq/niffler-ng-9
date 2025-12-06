package guru.qa.niffler.data.repository;

import guru.qa.niffler.data.entity.userdata.UdUserEntity;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserdataUserRepository {
    UdUserEntity create(UdUserEntity user);

    UdUserEntity update(UdUserEntity user);

    Optional<UdUserEntity> findById(UUID id);

    List<UdUserEntity> findAll();

    Optional<UdUserEntity> findByUsername(String username);

    void sendInvitation(UdUserEntity requester, UdUserEntity addressee);

    void addFriend(UdUserEntity requester, UdUserEntity addressee);

    void removeUser(UdUserEntity user);
}
