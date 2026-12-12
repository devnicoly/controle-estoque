<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="editando" value="${not empty codigo}"/>
<!DOCTYPE html>
<html lang="pt-BR">
    <head>
        <meta charset="UTF-8">
        <title>${editando ? 'Editar produto' : 'Novo produto'}</title>
        <style>
            body { font-family: Arial, sans-serif; margin: 40px; }
            form { max-width: 400px; }
            label { display: block; margin-top: 12px; font-weight: bold; }
            input[type=text], input[type=number] { width: 100%; padding: 8px; margin-top: 4px; box-sizing: border-box; }
            .botoes { margin-top: 20px; }
            button { padding: 8px 16px; background-color: #1F3A5F; color: white; border: none; cursor: pointer; }
            a { margin-left: 12px; }
            .erro { color: #b00020; font-weight: bold; }
        </style>
    </head>
    <body>
        <h1>${editando ? 'Editar produto' : 'Novo produto'}</h1>

        <c:if test="${editando}">
            <p>Código do produto: <c:out value="${codigo}"/></p>
        </c:if>

        <c:if test="${not empty erro}">
            <p class="erro"><c:out value="${erro}"/></p>
        </c:if>

        <form action="${pageContext.request.contextPath}/produtos" method="post">
            <c:if test="${editando}">
                <input type="hidden" name="codigo" value="<c:out value='${codigo}'/>">
            </c:if>

            <label for="nome">Nome</label>
            <input type="text" id="nome" name="nome" maxlength="150" value="<c:out value='${nome}'/>" required>

            <label for="quantidade">Quantidade</label>
            <input type="number" id="quantidade" name="quantidade" min="0" step="1" value="<c:out value='${quantidade}'/>" required>

            <label for="preco">Preço (R$)</label>
            <input type="text" id="preco" name="preco" inputmode="decimal" placeholder="Ex.: 89,90" value="<c:out value='${preco}'/>" required>

            <div class="botoes">
                <button type="submit">Salvar</button>
                <a href="${pageContext.request.contextPath}/produtos">Cancelar</a>
            </div>
        </form>
    </body>
</html>