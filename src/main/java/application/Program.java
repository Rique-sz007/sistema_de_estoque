
package application;

import database.DB;
import dao.StockMovementDAO;
import entities.Category;
import entities.MovementType;
import entities.Product;
import entities.StockMovement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Program {

    public static void main(String[] args) {

        int produtoId = 7;

        try {
            // Consulta o estoque antes do teste
            int estoqueAntes;

            try (Connection connection = DB.getConexao()) {
                String sql = "SELECT estoque FROM produto WHERE id = ?";

                try (PreparedStatement pst = connection.prepareStatement(sql)) {
                    pst.setInt(1, produtoId);

                    try (ResultSet rs = pst.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Produto não encontrado!");
                        }

                        estoqueAntes = rs.getInt("estoque");
                    }
                }
            }

            System.out.println("Estoque antes: " + estoqueAntes);

            // Cria uma movimentação normal
            Product produto = new Product(
                    produtoId,
                    "TESTE",
                    "Produto de teste",
                    100.0,
                    estoqueAntes,
                    new Category(1, "Acessórios")
            );

            StockMovement movement = new StockMovement(
                    produto,
                    MovementType.ENTRADA,
                    5
            );

            // Provoca uma falha no INSERT do histórico
            try (Connection connection = DB.getConexao()) {

                String sql = """
                    ALTER TABLE movimentacao_estoque
                    MODIFY tipo VARCHAR(30)
                    NOT NULL
                    CHECK (tipo IN ('ENTRADA', 'SAIDA'))
                    """;

                try (PreparedStatement pst = connection.prepareStatement(sql)) {
                    pst.executeUpdate();
                }
            }

            // Tenta registrar a movimentação
            try {
                new StockMovementDAO().registrarMovimentacao(movement);
                System.out.println("Movimentação registrada!");

            } catch (SQLException e) {
                System.out.println("Falha esperada: " + e.getMessage());
            }

            // Consulta o estoque depois do teste
            try (Connection connection = DB.getConexao()) {
                String sql = "SELECT estoque FROM produto WHERE id = ?";

                try (PreparedStatement pst = connection.prepareStatement(sql)) {
                    pst.setInt(1, produtoId);

                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            int estoqueDepois = rs.getInt("estoque");

                            System.out.println("Estoque depois: " + estoqueDepois);

                            if (estoqueAntes == estoqueDepois) {
                                System.out.println("TESTE APROVADO: rollback funcionou!");
                            } else {
                                System.out.println("TESTE FALHOU: estoque foi alterado!");
                            }
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
