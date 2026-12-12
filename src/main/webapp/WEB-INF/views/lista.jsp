<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Controle de Estoque</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Nunito+Sans:wght@400;600;700&amp;display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
    </head>
    <body>
        <header class="topo">
            <div class="conteudo">
                <a class="marca" href="${pageContext.request.contextPath}/produtos">Controle de Estoque</a>
            </div>
        </header>

        <main class="conteudo">
            <section class="cartao">
                <div class="barra">
                    <div>
                        <h1>Produtos em estoque</h1>
                        <p class="subtitulo">Cadastre, edite e acompanhe os itens do seu estoque.</p>
                    </div>
                    <a class="botao" href="${pageContext.request.contextPath}/produtos?acao=novo">Novo produto</a>
                </div>

                <c:if test="${empty produtos}">
                    <p class="vazio">Nenhum produto cadastrado.</p>
                </c:if>

                <c:if test="${not empty produtos}">
                    <div class="tabela-caixa">
                        <table>
                            <tr>
                                <th>Código</th>
                                <th>Nome</th>
                                <th class="num">Quantidade</th>
                                <th class="num">Preço</th>
                                <th class="num">Ações</th>
                            </tr>
                            <c:forEach var="p" items="${produtos}">
                                <tr>
                                    <td>${p.codigo}</td>
                                    <td><c:out value="${p.nome}"/></td>
                                    <td class="num">${p.quantidade}</td>
                                    <td class="num">R$ <fmt:formatNumber value="${p.preco}" pattern="#,##0.00"/></td>
                                    <td class="acoes">
                                        <a class="botao botao-secundario botao-pequeno"
                                           href="${pageContext.request.contextPath}/produtos?acao=editar&amp;codigo=${p.codigo}">Editar</a>
                                        <form method="post" action="${pageContext.request.contextPath}/produtos"
                                              onsubmit="return confirm('Remover este produto?');">
                                            <input type="hidden" name="acao" value="remover">
                                            <input type="hidden" name="codigo" value="${p.codigo}">
                                            <button type="submit" class="botao botao-perigo botao-pequeno">Remover</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </table>
                    </div>
                </c:if>
            </section>
        </main>
    </body>
</html>