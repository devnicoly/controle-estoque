package com.nicoly.controleestoque.repository;

import com.nicoly.controleestoque.model.Produto;
import com.nicoly.controleestoque.util.Conexao;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoRepositorio {

    private static Produto criarProduto(ResultSet rs) throws SQLException {
        return new Produto(
                rs.getInt("codigo"),
                rs.getString("nome"),
                rs.getInt("quantidade"),
                rs.getDouble("preco"));
    }

    public static List<Produto> listar() {
        String sql = "SELECT codigo, nome, quantidade, preco FROM produtos ORDER BY codigo";
        List<Produto> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(criarProduto(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar produtos.", e);
        }
        return lista;
    }

    public static void adicionar(String nome, int quantidade, double preco) {
        String sql = "INSERT INTO produtos (nome, quantidade, preco) VALUES (?, ?, ?)";
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setInt(2, quantidade);
            ps.setBigDecimal(3, BigDecimal.valueOf(preco));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao adicionar produto.", e);
        }
    }

    public static Produto buscarPorCodigo(int codigo) {
        String sql = "SELECT codigo, nome, quantidade, preco FROM produtos WHERE codigo = ?";
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return criarProduto(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar produto.", e);
        }
    }

    public static boolean atualizar(int codigo, String nome, int quantidade, double preco) {
        String sql = "UPDATE produtos SET nome = ?, quantidade = ?, preco = ? WHERE codigo = ?";
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setInt(2, quantidade);
            ps.setBigDecimal(3, BigDecimal.valueOf(preco));
            ps.setInt(4, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao atualizar produto.", e);
        }
    }

    public static boolean remover(int codigo) {
        String sql = "DELETE FROM produtos WHERE codigo = ?";
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao remover produto.", e);
        }
    }
}