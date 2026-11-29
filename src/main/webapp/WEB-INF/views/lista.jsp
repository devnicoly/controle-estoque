<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">
    <head>
        <meta charset="UTF-8">
        <title>Controle de Estoque</title>
        <style>
            body { font-family: Arial, sans-serif; margin: 40px; }
            table { border-collapse: collapse; width: 100%; max-width: 700px; }
            th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
            th { background-color: #1F3A5F; color: white; }
            .novo { display: inline-block; margin-bottom: 16px; padding: 8px 16px;
                    background-color: #1F3A5F; color: white; text-decoration: none; }
        </style>
    </head>
    <body>
        <h1>Produtos em estoque</h1>

        <a class="novo" href="${pageContext.request.contextPath}/produtos?acao=novo">Novo produto</a>

        <c:if test="${empty produtos}">
            <p>Nenhum produto cadastrado.</p>
        </c:if>

        <c:if test="${not empty produtos}">
            <table>
                <tr>
                    <th>Código</th>
                    <th>Nome</th>
                    <th>Quantidade</th>
                    <th>Preço</th>
                </tr>
                <c:forEach var="p" items="${produtos}">
                    <tr>
                        <td>${p.codigo}</td>
                        <td><c:out value="${p.nome}"/></td>
                        <td>${p.quantidade}</td>
                        <td>R$ <fmt:formatNumber value="${p.preco}" pattern="#,##0.00"/></td>
                    </tr>
                </c:forEach>
            </table>
        </c:if>
    </body>
</html>