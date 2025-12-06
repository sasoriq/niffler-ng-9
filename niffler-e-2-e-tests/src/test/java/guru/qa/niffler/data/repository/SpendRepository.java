package guru.qa.niffler.data.repository;

import guru.qa.niffler.data.entity.spend.CategoryEntity;
import guru.qa.niffler.data.entity.spend.SpendEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpendRepository {
  SpendEntity create(SpendEntity spend);

  SpendEntity updateSpend(SpendEntity spend);

  CategoryEntity create(CategoryEntity category);

  Optional<CategoryEntity> findCategoryById(UUID id);

  Optional<CategoryEntity> findCategoryByUsernameAndSpendName(String username, String name);

  Optional<SpendEntity> findSpendById(UUID id);

  Optional<SpendEntity> findSpendByUsernameAndSpendDescription(String username, String description);

  List<SpendEntity> findAllByUsername(String username);

  void removeSpend(SpendEntity spend);

  void removeCategory(CategoryEntity category);
}
