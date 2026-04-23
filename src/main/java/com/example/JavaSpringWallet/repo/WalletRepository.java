package com.example.JavaSpringWallet.repo;

import com.example.JavaSpringWallet.domain.Wallet;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class WalletRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public WalletRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Wallet> findById(UUID walletId) {
        String sql = """
                SELECT id, balance
                FROM wallets
                WHERE id = :id
                """;
        List<Wallet> rows = jdbcTemplate.query(sql, new MapSqlParameterSource("id", walletId), this::mapWallet);
        return rows.stream().findFirst();
    }

    public List<Wallet> getAll() {
        String sql = """
                SELECT id, balance
                FROM wallets
                ORDER BY id
                """;
        return jdbcTemplate.query(sql, new MapSqlParameterSource(), this::mapWallet);
    }

    public Optional<Wallet> deposit(UUID walletId, BigDecimal amount) {
        String sql = """
                UPDATE wallets
                SET balance = balance + :amount
                WHERE id = :id
                RETURNING id, balance
                """;
        List<Wallet> rows = jdbcTemplate.query(sql, params(walletId, amount), this::mapWallet);
        return rows.stream().findFirst();
    }

    public Optional<Wallet> withdraw(UUID walletId, BigDecimal amount) {
        String sql = """
                UPDATE wallets
                SET balance = balance - :amount
                WHERE id = :id
                  AND balance >= :amount
                RETURNING id, balance
                """;
        List<Wallet> rows = jdbcTemplate.query(sql, params(walletId, amount), this::mapWallet);
        return rows.stream().findFirst();
    }

    public boolean existsById(UUID walletId) {
        String sql = """
                SELECT EXISTS(
                    SELECT 1
                    FROM wallets
                    WHERE id = :id
                )
                """;
        Boolean exists = jdbcTemplate.queryForObject(sql, new MapSqlParameterSource("id", walletId), Boolean.class);
        return Boolean.TRUE.equals(exists);
    }

    private MapSqlParameterSource params(UUID walletId, BigDecimal amount) {
        return new MapSqlParameterSource()
                .addValue("id", walletId)
                .addValue("amount", amount);
    }

    private Wallet mapWallet(ResultSet rs, int rowNum) throws SQLException {
        return new Wallet(rs.getObject("id", UUID.class), rs.getBigDecimal("balance"));
    }
}
