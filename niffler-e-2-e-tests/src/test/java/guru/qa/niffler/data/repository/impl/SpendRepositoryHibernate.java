package guru.qa.niffler.data.repository.impl;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.entity.spend.CategoryEntity;
import guru.qa.niffler.data.entity.spend.SpendEntity;
import guru.qa.niffler.data.repository.SpendRepository;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static guru.qa.niffler.data.jpa.EntityManagers.em;

public class SpendRepositoryHibernate implements SpendRepository {

    private static final Config CFG = Config.getInstance();
    private static final EntityManager entityManager = em(CFG.spendJdbcUrl());

    @Override
    public SpendEntity create(SpendEntity spend) {
        entityManager.joinTransaction();
        entityManager.persist(spend);
        return spend;
    }

    @Override
    public SpendEntity updateSpend(SpendEntity spend) {
        return entityManager.merge(spend);
    }

    @Override
    public CategoryEntity create(CategoryEntity category) {
        entityManager.joinTransaction();
        entityManager.persist(category);
        return category;
    }

    @Override
    public Optional<CategoryEntity> findCategoryById(UUID id) {
        return Optional.ofNullable(
                entityManager.find(CategoryEntity.class, id)
        );
    }

    @Override
    public Optional<CategoryEntity> findCategoryByUsernameAndSpendName(String username, String name) {
        return Optional.ofNullable(
                entityManager.createQuery("select c from CategoryEntity c join c.spends s where s.username = :username and s.name = :name", CategoryEntity.class)
                        .setParameter("username", username)
                        .setParameter("name", name)
                        .getSingleResult()
        );
    }

    @Override
    public Optional<SpendEntity> findSpendById(UUID id) {
        return Optional.ofNullable(
                entityManager.find(SpendEntity.class, id)
        );
    }

    @Override
    public Optional<SpendEntity> findSpendByUsernameAndSpendDescription(String username, String description) {
        return Optional.ofNullable(
                entityManager.createQuery("select s from SpendEntity s where s.username = :username and s.description = :description", SpendEntity.class)
                        .setParameter("username", username)
                        .setParameter("description", description)
                        .getSingleResult()
        );
    }

    @Override
    public List<SpendEntity> findAllByUsername(String username) {
        return entityManager.createQuery(
                "select s from SpendEntity s join s.category c where s.username = :username", SpendEntity.class
        )
                .setParameter("username", username)
                .getResultList();
    }

    @Override
    public void removeSpend(SpendEntity spend) {
        entityManager.remove(spend);
    }

    @Override
    public void removeCategory(CategoryEntity category) {
        entityManager.remove(category);
    }
}
