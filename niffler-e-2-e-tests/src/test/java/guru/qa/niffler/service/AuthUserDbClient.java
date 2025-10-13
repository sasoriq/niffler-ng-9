package guru.qa.niffler.service;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.Databases;
import guru.qa.niffler.data.dao.impl.AuthAuthorityDaoJdbc;
import guru.qa.niffler.data.dao.impl.AuthUserDaoJdbc;
import guru.qa.niffler.data.dao.impl.UserdataUserDaoJdbc;
import guru.qa.niffler.data.entity.auth.UserEntity;
import guru.qa.niffler.data.entity.auth.AuthorityEntity;
import guru.qa.niffler.model.Authority;
import guru.qa.niffler.model.UserJson;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;

import static guru.qa.niffler.data.Databases.xaTransaction;

public class AuthUserDbClient {

    private static final Config CFG = Config.getInstance();

    private static final PasswordEncoder pe = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    public UserJson createUser(UserJson user) {
        return UserJson.fromEntity(
                xaTransaction(
                    new Databases.XaFunction<>(
                            connection -> {
                                UserEntity authUserEntity = new UserEntity();
                                authUserEntity.setUsername(user.username());
                                authUserEntity.setPassword(pe.encode("12345"));
                                authUserEntity.setEnabled(true);
                                authUserEntity.setAccountNonExpired(true);
                                authUserEntity.setAccountNonLocked(true);
                                authUserEntity.setCredentialsNonExpired(true);

                                new AuthUserDaoJdbc(connection).create(authUserEntity);

                                new AuthAuthorityDaoJdbc(connection).create(
                                        Arrays.stream(Authority.values()).map(
                                                authority -> {
                                                    AuthorityEntity authorityEntity = new AuthorityEntity();
                                                    authorityEntity.setUserId(authUserEntity.getId());
                                                    authorityEntity.setAuthority(authority);
                                                    return authorityEntity;
                                                }
                                        ).toArray(AuthorityEntity[]::new));
                                return null;
                            },
                            CFG.authJdbcUrl()
                    ),
                    new Databases.XaFunction<>(
                            connection -> {
                                guru.qa.niffler.data.entity.userdata.UserEntity userEntity = new guru.qa.niffler.data.entity.userdata.UserEntity();
                                userEntity.setUsername(user.username());
                                userEntity.setCurrency(user.currency());
                                userEntity.setFirstname(user.firstname());
                                userEntity.setSurname(user.surname());

                                new UserdataUserDaoJdbc(connection).create(userEntity);
                                return userEntity;
                                },
                                CFG.userdataJdbcUrl()
                    )
                ), null
        );
    }
}
