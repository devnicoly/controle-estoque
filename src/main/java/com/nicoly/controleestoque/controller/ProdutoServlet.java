package com.nicoly.controleestoque.controller;

import com.nicoly.controleestoque.model.Produto;
import com.nicoly.controleestoque.repository.ProdutoRepositorio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/produtos")
public class ProdutoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String acao = request.getParameter("acao");

        if ("novo".equals(acao)) {
            request.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(request, response);
            return;
        }

        List<Produto> produtos = ProdutoRepositorio.listar();
        request.setAttribute("produtos", produtos);
        request.getRequestDispatcher("/WEB-INF/views/lista.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String nome = request.getParameter("nome");
        String quantidadeTexto = request.getParameter("quantidade");
        String precoTexto = request.getParameter("preco");

        String erro = null;
        int quantidade = 0;
        double preco = 0;

        if (nome == null || nome.isBlank()) {
            erro = "Informe o nome do produto.";
        } else {
            try {
                quantidade = Integer.parseInt(quantidadeTexto.trim());
                preco = Double.parseDouble(precoTexto.trim().replace(",", "."));
                if (quantidade < 0 || preco < 0 || Double.isNaN(preco) || Double.isInfinite(preco)) {
                    erro = "Quantidade e preço devem ser valores válidos e não negativos.";
                }
            } catch (NumberFormatException | NullPointerException e) {
                erro = "A quantidade deve ser um número inteiro e o preço deve ser um número válido.";
            }
        }

        if (erro != null) {
            request.setAttribute("erro", erro);
            request.setAttribute("nome", nome);
            request.setAttribute("quantidade", quantidadeTexto);
            request.setAttribute("preco", precoTexto);
            request.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(request, response);
            return;
        }

        ProdutoRepositorio.adicionar(nome.trim(), quantidade, preco);
        response.sendRedirect(request.getContextPath() + "/produtos");
    }
}