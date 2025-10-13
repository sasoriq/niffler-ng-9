package guru.qa.niffler.jupiter.extension;

import guru.qa.niffler.api.SpendApiClient;
import guru.qa.niffler.jupiter.annotation.Spending;
import guru.qa.niffler.jupiter.annotation.User;
import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.model.SpendJson;
import guru.qa.niffler.service.SpendDbClient;
import org.junit.jupiter.api.extension.*;
import org.junit.platform.commons.support.AnnotationSupport;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static guru.qa.niffler.jupiter.extension.TestMethodContextExtension.context;
import static utils.RandomDataUtils.randomCategoryName;

public class SpendingExtension implements BeforeEachCallback, ParameterResolver {

  public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(SpendingExtension.class);

  private final SpendDbClient spendDbClient = new SpendDbClient();

  @Override
  public void beforeEach(ExtensionContext context) {
    AnnotationSupport.findAnnotation(
        context.getRequiredTestMethod(),
        User.class
    ).ifPresent(
        user -> {
            Spending[] spendings = user.spendings();
            if (spendings.length == 0) return;

            CategoryJson categoryJson = context.getStore(CategoryExtension.NAMESPACE)
                    .get(context.getUniqueId(), CategoryJson.class);

            if (categoryJson == null) {
                String categoryName = spendings[0].category().isBlank()
                        ? randomCategoryName()
                        : spendings[0].category();

                categoryJson = new CategoryJson(
                        null,
                        categoryName,
                        user.username(),
                        false
                );
            }
            List<SpendJson> spends = new ArrayList<>();
            for (Spending spendAnno : spendings) {
                SpendJson spendJson = new SpendJson(
                        null,
                        new Date(),
                        categoryJson,
                        spendAnno.currency(),
                        spendAnno.amount(),
                        spendAnno.description(),
                        user.username()
                );
                spends.add(spendDbClient.createSpend(spendJson));
            }

          context.getStore(NAMESPACE).put(
              context.getUniqueId(),
              spends
          );
        }
    );
  }

  @Override
  public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
      return parameterContext.getParameter().getType().isAssignableFrom(List.class);
  }

  @Override
  public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
      return createdSpendings();
  }

  @SuppressWarnings("unchecked")
  public static List<SpendJson> createdSpendings() {
    final ExtensionContext methodContext = context();
    return (List<SpendJson>) methodContext.getStore(NAMESPACE)
        .get(methodContext.getUniqueId(), List.class);
  }
}
