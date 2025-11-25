package guru.qa.niffler.test.web;

import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.model.CurrencyValues;
import guru.qa.niffler.model.SpendJson;
import guru.qa.niffler.model.UserJson;
import guru.qa.niffler.service.SpendDbClient;
import guru.qa.niffler.service.UsersDbClient;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Date;

@Disabled
public class JdbcTest {

  @Test
  void txTest() {
    SpendDbClient spendDbClient = new SpendDbClient();

    SpendJson spend = spendDbClient.createSpend(
        new SpendJson(
            null,
            new Date(),
            new CategoryJson(
                null,
                "cat-name-tx-2",
                "duck",
                false
            ),
            CurrencyValues.RUB,
            1000.0,
            "spend-name-tx",
            null
        )
    );

    System.out.println(spend);
  }

  @Test
  void createUserChainedSpringTest() {
    UsersDbClient usersDbClient = new UsersDbClient();
    UserJson user = usersDbClient.createUserSpringChained(
        new UserJson(
            null,
            null,
            null,
            null,
            null,
            CurrencyValues.RUB,
            null,
            null,
            null
        )
    );
    System.out.println(user);
  }

/* при userId = null (AuthorityEntity) отсутствует вставка информации о пользователе в таблицы auth.user, auth.authority, userdata.user
*  при userName = null (UdUserEntity) отсутствует вставка информации о пользователе в таблицы auth.user, auth.authority, userdata.user */

  @Test
  void createUserChainedJdbcTest() {
    UsersDbClient usersDbClient = new UsersDbClient();
    UserJson user = usersDbClient.createUserJdbcChained(
            new UserJson(
                    null,
                    null,
                    null,
                    null,
                    null,
                    CurrencyValues.RUB,
                    null,
                    null,
                    null
            )
    );
    System.out.println(user);
  }

  /* при userId = null (AuthorityEntity) в таблицу auth.user произошла вставка информации о пользователе,
  в таблицы auth.authority, userdata.user вставка не произошла
  при userName = null (UdUserEntity) в таблицы auth.user и auth.authority произошла вставка информации о пользователе,
  в таблицу userdata.user вставка не произошла */
}
