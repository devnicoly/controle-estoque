<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="editando" value="${not empty codigo}"/>
<!DOCTYPE html>
<html lang="pt-BR">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${editando ? 'Editar produto' : 'Novo produto'}</title>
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
            <section class="cartao cartao-estreito">
                <h1>${editando ? 'Editar produto' : 'Novo produto'}</h1>

                <c:if test="${editando}">
                    <p class="subtitulo">Código do produto: <c:out value="${codigo}"/></p>
                </c:if>
                <c:if test="${not editando}">
                    <p class="subtitulo">Preencha os dados do produto.</p>
                </c:if>

                <c:if test="${not empty erro}">
                    <p class="erro"><c:out value="${erro}"/></p>
                </c:if>

                <form action="${pageContext.request.contextPath}/produtos" method="post">
                    <c:if test="${editando}">
                        <input type="hidden" name="codigo" value="<c:out value='${codigo}'/>">
                    </c:if>

                    <label for="nome">Nome</label>
                    <input class="campo" type="text" id="nome" name="nome" maxlength="150"
                           value="<c:out value='${nome}'/>" required>

                    <label for="quantidade">Quantidade</label>
                    <input class="campo" type="number" id="quantidade" name="quantidade" min="0" step="1"
                           value="<c:out value='${quantidade}'/>" required>

                    <label for="preco">Preço (R$)</label>
                    <input class="campo" type="text" id="preco" name="preco" inputmode="decimal"
                           placeholder="Ex.: 89,90" value="<c:out value='${preco}'/>" required>

                    <div class="botoes">
                        <button type="submit" class="botao">Salvar</button>
                        <a class="botao botao-secundario" href="${pageContext.request.contextPath}/produtos">Cancelar</a>
                    </div>
                </form>
            </section>
        </main>
    </body>
</html>