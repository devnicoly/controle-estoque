package com.nicoly.controleestoque.repository;

import com.nicoly.controleestoque.model.Produto;
import java.util.ArrayList;
import java.util.List;

public class ProdutoRepositorio {

    private static final List<Produto> produtos = new ArrayList<>();

    static {
        produtos.add(new Produto(1, "Teclado", 10, 89.90));
        produtos.add(new Produto(2, "Mouse", 25, 39.90));
        produtos.add(new Produto(3, "Monitor", 5, 749.00));
    }

    public static List<Produto> listar() {
        return new ArrayList<>(produtos);
    }
}