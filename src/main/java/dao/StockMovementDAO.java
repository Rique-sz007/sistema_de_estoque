
package dao;

import database.DB;
import entities.MovementType;
import entities.StockMovement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StockMovementDAO {

    public void registrarMovimentacao(StockMovement movement) throws SQLException {

        try (Connection connection = DB.getConexao()) {
            connection.setAutoCommit(false);

            try {
                int estoqueAtual;

                String sql = "SELECT estoque FROM produto WHERE id = ? FOR UPDATE";
                try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                    preparedStatement.setInt(1, movement.getProduto().getId());

                    try (ResultSet rs = preparedStatement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Não existe nenhum produto com esse ID!");
                        }
                        estoqueAtual = rs.getInt("estoque");
                    }
                }

                int estoquePosterior;

                if (movement.getTipo() == MovementType.ENTRADA) {
                    estoquePosterior = estoqueAtual + movement.getQuantidade();

                } else if (movement.getTipo() == MovementType.SAIDA) {
                    if (movement.getQuantidade() > estoqueAtual) {
                        throw new SQLException("Estoque insuficiente para realizar essa saída!");
                    }
                    estoquePosterior = estoqueAtual - movement.getQuantidade();

                } else {
                    throw new SQLException("Tipo de movimentação inválido!");
                }



                String sql1 = "UPDATE produto SET estoque = ? WHERE id = ?";
                try (PreparedStatement pst1 = connection.prepareStatement(sql1)) {
                    pst1.setInt(1, estoquePosterior);
                    pst1.setInt(2, movement.getProduto().getId());

                    int linhasAfetada = pst1.executeUpdate();

                    if (linhasAfetada == 0) {
                        throw new SQLException("Não foi possível atualizar o estoque.");
                    }
                }

                String sql2 = "INSERT INTO movimentacao_estoque (produto_id, tipo, quantidade, estoque_anterior, estoque_posterior) VALUES (?,?,?,?,?)";

                try (PreparedStatement pst2 = connection.prepareStatement(sql2)) {
                    pst2.setInt(1, movement.getProduto().getId());
                    pst2.setString(2, movement.getTipo().name());
                    pst2.setInt(3, movement.getQuantidade());
                    pst2.setInt(4, estoqueAtual);
                    pst2.setInt(5, estoquePosterior);

                    int linhaAfetada = pst2.executeUpdate();

                    if (linhaAfetada == 0) {
                        throw new SQLException("Não foi possível registrar a movimentação no histórico.");
                    }
                }

                connection.commit();
                movement.definirEstoques(estoqueAtual, estoquePosterior); // Atualiza os estoques na entidade
            }
            catch (SQLException | RuntimeException e ) {
                try { connection.rollback();
                }
                catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }
        }
    }
}
