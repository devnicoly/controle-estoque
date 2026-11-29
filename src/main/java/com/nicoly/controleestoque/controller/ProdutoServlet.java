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
        List<Produto> produtos = ProdutoRepositorio.listar();
        request.setAttribute("produtos", produtos);
        request.getRequestDispatcher("/WEB-INF/views/lista.jsp").forward(request, response);
    }
}