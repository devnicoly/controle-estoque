package com.nicoly.controleestoque.repository;

import com.nicoly.controleestoque.model.Produto;
import java.util.ArrayList;
import java.util.List;

public class ProdutoRepositorio {

    private static final List<Produto> produtos = new ArrayList<>();
    private static int proximoCodigo = 4;

    static {
        produtos.add(new Produto(1, "Teclado", 10, 89.90));
        produtos.add(new Produto(2, "Mouse", 25, 39.90));
        produtos.add(new Produto(3, "Monitor", 5, 749.00));
    }

    public static synchronized List<Produto> listar() {
        return new ArrayList<>(produtos);
    }

    public static synchronized void adicionar(String nome, int quantidade, double preco) {
        Produto novo = new Produto(proximoCodigo, nome, quantidade, preco);
        produtos.add(novo);
        proximoCodigo++;
    }

    public static synchronized Produto buscarPorCodigo(int codigo) {
        for (Produto p : produtos) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }
        return null;
    }

    public static synchronized boolean atualizar(int codigo, String nome, int quantidade, double preco) {
        Produto p = buscarPorCodigo(codigo);
        if (p == null) {
            return false;
        }
        p.setNome(nome);
        p.setQuantidade(quantidade);
        p.setPreco(preco);
        return true;
    }

    public static synchronized boolean remover(int codigo) {
        return produtos.removeIf(p -> p.getCodigo() == codigo);
    }
}