package guru.qa.niffler.test.web;

import guru.qa.niffler.model.*;
import guru.qa.niffler.service.AuthUserDbClient;
import guru.qa.niffler.service.SpendDbClient;
import org.junit.jupiter.api.Test;

import java.util.Date;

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
                "cat-name-tx-" + System.currentTimeMillis(),
                "duck",
                false
            ),
            CurrencyValues.RUB,
            1000.0,
            "spend-name-tx",
            "duck"
        )
    );

    System.out.println(spend);
  }

  @Test
    void userTest() {
      AuthUserDbClient authUserDbClient = new AuthUserDbClient();

      UserJson user = authUserDbClient.createUser(
              new UserJson(
                     null,
                     "duck_" + System.currentTimeMillis(),
                      "cat-user",
                      "catovich",
                      "catov",
                      CurrencyValues.RUB,
                      null,
                      null,
                      FriendshipStatus.FRIEND
              )
      );

      System.out.println(user);
  }

  @Test
  void springJdbcTest() {
    AuthUserDbClient usersDbClient = new AuthUserDbClient();
    UserJson user = usersDbClient.createUser(
        new UserJson(
            null,
            "valentin-5",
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
}
