package guru.qa.niffler.data.mapper;

import guru.qa.niffler.data.entity.spend.CategoryEntity;
import guru.qa.niffler.data.entity.spend.SpendEntity;
import guru.qa.niffler.model.CurrencyValues;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class SpendEntityRowMapper implements RowMapper<SpendEntity> {

    public static final SpendEntityRowMapper instance = new SpendEntityRowMapper();

    private SpendEntityRowMapper() {
    }


    @Override
    public SpendEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        SpendEntity result = new SpendEntity();
        result.setId(rs.getObject("s_id", UUID.class));
        result.setUsername(rs.getString("s_username"));
        result.setSpendDate(rs.getDate("s_spend_date"));
        result.setCurrency(CurrencyValues.valueOf(rs.getString("s_currency")));
        result.setAmount(rs.getDouble("s_amount"));
        result.setDescription(rs.getString("s_description"));

        final UUID categoryId = rs.getObject("s_category_id", UUID.class);
        if (categoryId != null) {
            CategoryEntity ce = new CategoryEntity();
            ce.setId(rs.getObject("c_id", UUID.class));
            ce.setName(rs.getString("c_name"));
            ce.setUsername(rs.getString("c_username"));
            ce.setArchived(rs.getBoolean("c_archived"));
            result.setCategory(ce);
        } else {
            result.setCategory(null);
        }

        return result;
    }
}
