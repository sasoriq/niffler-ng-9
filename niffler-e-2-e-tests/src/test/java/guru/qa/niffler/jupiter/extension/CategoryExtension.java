package guru.qa.niffler.jupiter.extension;

import com.github.javafaker.Faker;
import com.github.jknack.handlebars.internal.lang3.ArrayUtils;
import guru.qa.niffler.api.SpendApiClient;
import guru.qa.niffler.jupiter.annotation.Category;
import guru.qa.niffler.jupiter.annotation.User;
import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.service.SpendDbClient;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.platform.commons.support.AnnotationSupport;

import static guru.qa.niffler.jupiter.extension.TestMethodContextExtension.context;
import static utils.RandomDataUtils.randomCategoryName;

public class CategoryExtension implements
    BeforeEachCallback,
    AfterTestExecutionCallback,
    ParameterResolver {

  public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(CategoryExtension.class);
  private final SpendDbClient spendDbClient = new SpendDbClient();

  @Override
  public void beforeEach(ExtensionContext context)  {
      AnnotationSupport.findAnnotation(context.getRequiredTestMethod(), User.class)
              .ifPresent(userAnno -> {
                  if (ArrayUtils.isNotEmpty(userAnno.categories())) {
                      Category categoryAnno = userAnno.categories()[0];
                      CategoryJson category = new CategoryJson(
                              null,
                              randomCategoryName(),
                              userAnno.username(),
                              false
                      );

                      CategoryJson created = spendDbClient.createCategory(category);
                      if (categoryAnno.archived()) {
                          CategoryJson archivedCategory = new CategoryJson(
                                  created.id(),
                                  created.name(),
                                  created.username(),
                                  true
                          );
                          spendDbClient.updateCategory(archivedCategory);
                          created = archivedCategory;
                      }

                      context.getStore(NAMESPACE).put(
                              context.getUniqueId(),
                              created
                      );
                  }
              });
  }

  @Override
  public void afterTestExecution(ExtensionContext context) {
    CategoryJson category = context.getStore(NAMESPACE).get(context.getUniqueId(), CategoryJson.class);
    if (!category.archived()) {
      category = new CategoryJson(
          category.id(),
          category.name(),
          category.username(),
          true
      );
      spendDbClient.updateCategory(category);
    }
  }

  @Override
  public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
    return parameterContext.getParameter().getType().isAssignableFrom(CategoryJson.class);
  }

  @Override
  public CategoryJson resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
    return createdCategory();
  }

  public static CategoryJson createdCategory() {
    final ExtensionContext methodContext = context();
    return methodContext.getStore(NAMESPACE)
        .get(methodContext.getUniqueId(), CategoryJson.class);
  }
}
