package com.mercury.repository;

import com.mercury.model.Category;
import com.mercury.model.Item;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class ItemsRepository {
    private final JdbcTemplate jdbcTemplate;

    ItemsRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    private Item mapItem(ResultSet rs) throws SQLException {
        return Item.builder()
                .id(BigInteger.valueOf(rs.getLong("id")))
                .name(rs.getString("name"))
                .sku(rs.getString("sku"))
                .description(rs.getString("description"))
                .category(Category.valueOf(rs.getString("category")))
                .availableQty(rs.getInt("available_qty"))
                .createdAt(rs.getTimestamp("created_at"))
                .modifiedAt(rs.getTimestamp("modified_at"))
                .unitPrice(rs.getBigDecimal("unit_price"))
                .build();
    }

    public Item getItemById(BigInteger id){
        return jdbcTemplate.queryForObject(
          "SELECT * FROM mercury.items WHERE id=?",
                (rs, rowNum) -> mapItem(rs),
                id
        );
    }

    public Item createItem(Item item){
        String query = """
                INSERT INTO mercury.items
                (name, sku, description, category, available_qty, unit_price)
                VALUES (?, ?, ?, ?, ?, ?);
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(
                conn -> {
                    PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, item.getName());
                    ps.setString(2, item.getSku());
                    ps.setString(3, item.getDescription());
                    ps.setString(4, item.getCategory().name());
                    ps.setInt(5, item.getAvailableQty());
                    ps.setBigDecimal(6, item.getUnitPrice());
                    return ps;
                }, keyHolder
        );

        item.setId(BigInteger.valueOf(keyHolder.getKey().longValue()));
        return item;
    }

    public List<Item> getAllItems(){
        String query = """
                SELECT id, name, description, sku, available_qty, category, unit_price, created_at, modified_at
                FROM mercury.items
                """;
        return jdbcTemplate.query(query, (rs, rowNum) -> mapItem(rs));
    }

    public List<Item> getItemsByCategory(Category category, Integer limit){
        StringBuilder query = new StringBuilder("""
                    SELECT id, name, description, sku, category, unit_price, available_qty, created_at, modified_at
                    FROM mercury.items WHERE category=? ORDER BY id
                """);

        if(limit != null && limit > 0){
            query.append(" LIMIT ?");
            return jdbcTemplate.query(query.toString(), (rs, rowNum) -> mapItem(rs), category.name(), limit);
        }

        return jdbcTemplate.query(query.toString(), (rs, rowNum) -> mapItem(rs), category.name());
    }

    public int updateItemQty(Item item){
        String sql = """
                    UPDATE mercury.items
                    SET available_qty=available_qty+?
                    WHERE id=?;
                """;
        return jdbcTemplate.update(sql, item.getAvailableQty(), item.getId());
    }
}
