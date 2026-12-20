# Controle de Estoque

[ Português ](#português) | [ English ](#english)

---

<a name="português"></a>
## Português

Projeto pessoal desenvolvido com Java, Servlets, JSP e PostgreSQL para controlar o estoque de uma pequena loja. O usuário pode cadastrar, listar, editar e remover produtos pelo navegador, e todos os dados ficam guardados em um banco de dados, continuando disponíveis mesmo depois de o servidor ser reiniciado.

---

### Telas

Listagem de produtos, com os botões de editar e remover em cada linha:

![Tela de listagem de produtos](docs/imagens/tela_estoque.png)

Formulário de cadastro, usado também para editar um produto existente:

![Tela de cadastro de produto](docs/imagens/cadastro_produto.png)

---

### Funcionalidades

- Listagem de produtos em tabela, com código, nome, quantidade e preço formatado em reais, ordenada por código.
- Cadastro de produtos por meio de um formulário, com o código gerado automaticamente pelo banco de dados.
- Edição de produtos: o mesmo formulário abre preenchido com os dados do produto escolhido.
- Remoção de produtos com caixa de confirmação antes de apagar.
- Persistência dos dados no PostgreSQL.
- Validação dos dados em duas camadas:
  - **No navegador**: campos obrigatórios, quantidade numérica e limite de caracteres no nome.
  - **No servidor**: todas as regras são conferidas novamente, e o formulário volta preenchido com uma mensagem clara quando há erro.
- Segurança aplicada ao longo do projeto:
  - Comandos SQL com `PreparedStatement`, que protegem contra SQL Injection.
  - Textos digitados exibidos com `c:out`, que protegem contra XSS.
  - Usuário e senha do banco guardados fora do código e do repositório.
  - Remoção feita por POST, e não por um link.
  - Redirecionamento depois de salvar, para que atualizar a página não duplique o cadastro.
  - Páginas JSP dentro de `WEB-INF`, acessíveis apenas por meio do Servlet.
- Layout moderno com paleta em tons de verde suave, cantos arredondados, sombras leves e fonte Nunito Sans.
- Efeitos de interação: leve zoom nos botões ao passar o mouse e leve aumento dos campos ao clicar para digitar.
- Respeito à preferência do sistema por menos animações.
- Interface responsiva para desktop e dispositivos móveis.

---

### Estrutura do projeto

O projeto segue o padrão MVC e é composto pelos seguintes arquivos:

- **pom.xml**: Configuração do Maven, com as dependências do projeto (Jakarta EE, JSTL e driver do PostgreSQL).
- **Produto.java** (`model`): Classe que representa um produto, com código, nome, quantidade e preço.
- **ProdutoRepositorio.java** (`repository`): Único ponto do sistema que conversa com o banco de dados, com os comandos de listar, adicionar, buscar, atualizar e remover.
- **Conexao.java** (`util`): Abre a conexão com o PostgreSQL, lendo usuário e senha de variáveis de ambiente ou de um arquivo fora do projeto.
- **ProdutoServlet.java** (`controller`): Recebe os pedidos do navegador, valida os dados e decide qual página exibir.
- **OlaServlet.java** (`controller`): Servlet simples de teste, usado para confirmar que o ambiente está funcionando.
- **lista.jsp** (`WEB-INF/views`): Página que exibe a tabela de produtos.
- **form.jsp** (`WEB-INF/views`): Página do formulário de cadastro e edição.
- **estilo.css** (`webapp/css`): Estilização da interface, incluindo paleta, layout, efeitos e responsividade.
- **docs/imagens**: Capturas de tela usadas neste README.

```
ControleEstoque
├── pom.xml
├── README.md
├── docs
│   └── imagens
└── src/main
    ├── java/com/nicoly/controleestoque
    │   ├── model            Produto
    │   ├── repository       ProdutoRepositorio
    │   ├── controller       ProdutoServlet, OlaServlet
    │   └── util             Conexao
    └── webapp
        ├── css              estilo.css
        └── WEB-INF/views    lista.jsp, form.jsp
```

---

### Como funciona

1. O usuário abre a aplicação no navegador, no endereço terminado em `/produtos`.
2. O `ProdutoServlet` pede a lista de produtos ao `ProdutoRepositorio`, que consulta o PostgreSQL, e entrega o resultado à página `lista.jsp`, que monta a tabela.
3. Ao clicar em **Novo produto**, o Servlet abre o formulário vazio (`form.jsp`).
4. Ao clicar em **Salvar**, o navegador envia os dados por POST, e o Servlet:
   - Confere o nome, a quantidade e o preço.
   - Se houver erro, devolve o formulário preenchido com uma mensagem explicando o problema.
   - Se estiver tudo certo, grava o produto no banco e redireciona o navegador para a listagem.
5. Ao clicar em **Editar**, o formulário abre preenchido com os dados do produto, e ao salvar o produto existente é atualizado.
6. Ao clicar em **Remover**, uma caixa de confirmação é exibida, e só depois de confirmada a remoção o produto é apagado do banco.

---

### Regras de validação

- **Nome**:
  - Obrigatório, sem contar espaços nas pontas.
  - No máximo 150 caracteres.
- **Quantidade**:
  - Número inteiro maior ou igual a zero.
  - No máximo 2.147.483.647.
- **Preço**:
  - Número maior ou igual a zero, com vírgula ou ponto como separador decimal (ex: `89,90`).
  - No máximo R$ 9.999.999.999,99.
  - Não aceita ponto de milhar: para mil e duzentos e trinta e quatro reais e cinquenta centavos, digite `1234,50`.
  - Valores com mais de duas casas decimais são arredondados para duas pelo banco de dados.
- O banco de dados reforça essas regras com restrições na própria tabela, como uma segunda camada de proteção.

---

### Como executar

#### Pré-requisitos

- JDK 11 ou superior (recomendado 17).
- Apache Tomcat 10.1 (a série 10 usa o pacote `jakarta.servlet`; versões anteriores não funcionam).
- PostgreSQL 14 ou superior.
- Maven e um IDE com suporte a projetos web, como o Apache NetBeans.

#### Passo a passo

1. Clone o repositório:

```bash
git clone https://github.com/devnicoly/controle-estoque.git
```

2. Entre na pasta do projeto:

```bash
cd controle-estoque
```

3. Crie o usuário e o banco de dados. No Linux, entre no PostgreSQL com `sudo -u postgres psql` e execute, trocando `sua_senha_aqui` por uma senha de sua escolha:

```sql
CREATE USER estoque_user WITH PASSWORD 'sua_senha_aqui';
CREATE DATABASE controle_estoque OWNER estoque_user ENCODING 'UTF8';
```

4. Conecte-se ao banco criado (`psql -h localhost -U estoque_user -d controle_estoque`) e crie a tabela:

```sql
CREATE TABLE produtos (
    codigo SERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    quantidade INTEGER NOT NULL CHECK (quantidade >= 0),
    preco NUMERIC(12,2) NOT NULL CHECK (preco >= 0)
);
```

5. Se quiser começar com alguns produtos de exemplo:

```sql
INSERT INTO produtos (nome, quantidade, preco) VALUES
    ('Teclado', 10, 89.90),
    ('Mouse', 25, 39.90),
    ('Monitor', 5, 749.00);
```

6. Configure o acesso ao banco. A senha não fica no código: a classe `Conexao` procura as configurações primeiro nas variáveis de ambiente e depois em um arquivo na pasta pessoal do usuário. No Linux, crie o arquivo `~/.controle-estoque.properties`:

```properties
DB_USER=estoque_user
DB_PASSWORD=sua_senha_aqui
```

7. Restrinja a leitura do arquivo ao seu usuário:

```bash
chmod 600 ~/.controle-estoque.properties
```

As configurações aceitas são:

| Variável | Descrição | Valor padrão |
| --- | --- | --- |
| `DB_URL` | Endereço JDBC do banco. | `jdbc:postgresql://localhost:5432/controle_estoque` |
| `DB_USER` | Usuário do banco. | nenhum (obrigatório) |
| `DB_PASSWORD` | Senha do banco. | nenhum (obrigatório) |

8. Abra o projeto no NetBeans (File > Open Project), cadastre o Tomcat 10.1 em Services > Servers e clique em **Run**. A aplicação abre no navegador, e a listagem fica no endereço terminado em `/produtos`.

Se preferir gerar o pacote manualmente:

```bash
mvn clean package
```

O comando cria o arquivo `target/ControleEstoque-1.0-SNAPSHOT.war`, que pode ser copiado para a pasta `webapps` do Tomcat.

---

### Exemplo de uso

#### Cadastrar um produto

1. Na listagem, clique em **Novo produto**.
2. Preencha os campos, por exemplo:
   - **Nome**: Webcam
   - **Quantidade**: 8
   - **Preço (R$)**: 129,90
3. Clique em **Salvar**.
4. Você volta para a listagem, e o produto aparece na tabela com o próximo código disponível.

#### Editar um produto

1. Na linha do produto, clique em **Editar**.
2. Altere os dados no formulário, que já abre preenchido, por exemplo mudando o preço para `119,90`.
3. Clique em **Salvar**. O código do produto não muda.

#### Remover um produto

1. Na linha do produto, clique em **Remover**.
2. Confirme na caixa que aparece. Se cancelar, nada é apagado.

---

### Explicação do código

#### Produto.java

Representa um produto do estoque:

- Atributos privados: `codigo`, `nome`, `quantidade` e `preco`.
- Um construtor que recebe os quatro valores.
- Métodos `get` para ler os dados e métodos `set` para nome, quantidade e preço.
- Os métodos `setQuantidade` e `setPreco` recusam valores negativos.
- Não há `setCodigo`, porque o código não deve mudar depois de criado.
- O método `toString()` mostra o produto em formato de texto.

#### ProdutoRepositorio.java

Contém todas as operações com o banco de dados:

- O método `listar()` executa `SELECT ... ORDER BY codigo` e devolve a lista de produtos.
- O método `adicionar(...)` executa `INSERT`, e o código é gerado pelo banco (`SERIAL`).
- O método `buscarPorCodigo(...)` executa `SELECT ... WHERE codigo = ?` e devolve o produto ou `null`.
- O método `atualizar(...)` executa `UPDATE` e devolve `true` se algum produto foi alterado.
- O método `remover(...)` executa `DELETE` e devolve `true` se algum produto foi apagado.
- Todos os comandos usam `PreparedStatement` com `?`, e conexões e resultados são fechados automaticamente com `try` com recursos.
- Os preços são enviados ao banco como `BigDecimal`, para evitar distorções de arredondamento.

#### Conexao.java

Responsável por abrir a conexão com o PostgreSQL:

- Procura `DB_URL`, `DB_USER` e `DB_PASSWORD` nas variáveis de ambiente e, se não encontrar, no arquivo `~/.controle-estoque.properties`.
- Usa uma URL padrão para o banco local quando `DB_URL` não é informada.
- Mostra uma mensagem clara quando o usuário ou a senha não estão configurados.

#### ProdutoServlet.java

É o controlador do sistema, mapeado no endereço `/produtos`:

- O método `doGet`:
  - Abre o formulário vazio quando recebe `acao=novo`.
  - Abre o formulário preenchido quando recebe `acao=editar` com o código do produto.
  - Nos demais casos, busca os produtos e exibe a listagem.
- O método `doPost`:
  - Remove o produto quando recebe `acao=remover`.
  - Distingue edição de cadastro pela presença do campo oculto `codigo`.
  - Valida nome, quantidade e preço, respeitando os limites do banco.
  - Devolve o formulário com a mensagem de erro e os valores digitados quando algo está inválido.
  - Redireciona para a listagem depois de salvar.
- O método auxiliar `lerCodigo` converte o código com segurança, devolvendo `null` quando ele é inválido.

#### OlaServlet.java

Servlet mínimo, mapeado em `/ola`, que exibe uma mensagem simples. Serve apenas para confirmar que o servidor e o projeto estão funcionando.

#### lista.jsp

Página da listagem:

- Usa a biblioteca JSTL: `c:if` mostra a mensagem de lista vazia ou a tabela, e `c:forEach` gera uma linha para cada produto.
- Formata o preço com `fmt:formatNumber`.
- Exibe os nomes com `c:out`, para proteger contra XSS.
- Cada linha tem o link **Editar** (GET) e um pequeno formulário **Remover** (POST) com confirmação em JavaScript.

#### form.jsp

Página do formulário de cadastro e edição:

- Descobre se está editando verificando se existe o atributo `codigo`, e ajusta o título conforme o modo.
- Inclui um campo oculto com o código quando está editando.
- Mostra a mensagem de erro, quando existir, e devolve os campos preenchidos com o que foi digitado.
- Usa `required`, `type="number"`, `min` e `maxlength` para a primeira camada de validação.

#### estilo.css

Responsável pela aparência:

- Fundo em verde muito claro (`#F3F8F5`), cabeçalho em verde escuro (`#2F4A3F`) e botões em verde suave (`#3F6B58`).
- Cartões brancos com cantos arredondados, bordas delicadas e sombras leves.
- Fonte Nunito Sans, carregada do Google Fonts por meio dos `link` das páginas, com fontes de reserva do sistema.
- Botões com `transition` e `transform: scale(1.05)` no hover, e leve encolhimento ao clicar.
- Campos com `transform: scale(1.02)`, borda verde e anel suave no foco.
- Botão de remover em vermelho discreto, e mensagens de erro em destaque suave.
- Tabela dentro de uma caixa com rolagem lateral em telas estreitas e números alinhados à direita.
- Regras para telas pequenas e para quem prefere menos movimento (`prefers-reduced-motion`).

---

### Tecnologias utilizadas

- Java
- Jakarta EE 10 (Servlets e JSP)
- JSTL
- Apache Tomcat 10.1
- PostgreSQL
- JDBC (driver do PostgreSQL)
- Maven
- HTML5
- CSS3
- Google Fonts (Nunito Sans)
- Git e GitHub

---

### Autora

Desenvolvido por Nicoly Alves dos Santos.

LinkedIn: https://www.linkedin.com/in/devnicoly  
GitHub: https://github.com/devnicoly

---

### Licença

Este projeto está sob a licença MIT. Sinta-se livre para usar, estudar e modificar.

---

<a name="english"></a>
## English

Personal project developed with Java, Servlets, JSP, and PostgreSQL to control the inventory of a small store. The user can create, list, edit, and delete products in the browser, and all data is stored in a database, remaining available even after the server restarts.

---

### Screenshots

Product list, with edit and delete buttons on each row:

![Product list screen](docs/imagens/tela_estoque.png)

Registration form, also used to edit an existing product:

![Product registration screen](docs/imagens/cadastro_produto.png)

---

### Features

- Product list in a table, with code, name, quantity, and price formatted in Brazilian reais, ordered by code.
- Product registration through a form, with the code automatically generated by the database.
- Product editing: the same form opens pre-filled with the data of the chosen product.
- Product deletion with a confirmation dialog before removing.
- Data persistence in PostgreSQL.
- Data validation in two layers:
  - **In the browser**: required fields, numeric quantity, and a character limit on the name.
  - **On the server**: every rule is checked again, and the form returns pre-filled with a clear message when there is an error.
- Security applied throughout the project:
  - SQL commands with `PreparedStatement`, which protect against SQL Injection.
  - User-typed text displayed with `c:out`, which protects against XSS.
  - Database user and password kept outside the code and the repository.
  - Deletion done through POST, not through a link.
  - Redirect after saving, so refreshing the page does not duplicate the registration.
  - JSP pages inside `WEB-INF`, reachable only through the Servlet.
- Modern layout with a soft green color palette, rounded corners, light shadows, and the Nunito Sans font.
- Interaction effects: slight zoom on buttons on hover and a slight enlargement of fields when clicked for typing.
- Respect for the system preference for reduced motion.
- Responsive interface for desktop and mobile devices.

---

### Project structure

The project follows the MVC pattern and consists of the following files:

- **pom.xml**: Maven configuration, with the project dependencies (Jakarta EE, JSTL, and the PostgreSQL driver).
- **Produto.java** (`model`): Class that represents a product, with code, name, quantity, and price.
- **ProdutoRepositorio.java** (`repository`): The only place in the system that talks to the database, with the list, add, find, update, and delete operations.
- **Conexao.java** (`util`): Opens the connection to PostgreSQL, reading the user and password from environment variables or from a file outside the project.
- **ProdutoServlet.java** (`controller`): Receives browser requests, validates the data, and decides which page to display.
- **OlaServlet.java** (`controller`): Simple test Servlet, used to confirm that the environment is working.
- **lista.jsp** (`WEB-INF/views`): Page that displays the product table.
- **form.jsp** (`WEB-INF/views`): Page with the registration and editing form.
- **estilo.css** (`webapp/css`): Interface styling, including palette, layout, effects, and responsiveness.
- **docs/imagens**: Screenshots used in this README.

```
ControleEstoque
├── pom.xml
├── README.md
├── docs
│   └── imagens
└── src/main
    ├── java/com/nicoly/controleestoque
    │   ├── model            Produto
    │   ├── repository       ProdutoRepositorio
    │   ├── controller       ProdutoServlet, OlaServlet
    │   └── util             Conexao
    └── webapp
        ├── css              estilo.css
        └── WEB-INF/views    lista.jsp, form.jsp
```

---

### How it works

1. The user opens the application in the browser, at the address ending in `/produtos`.
2. The `ProdutoServlet` asks the `ProdutoRepositorio` for the product list, which queries PostgreSQL, and hands the result to the `lista.jsp` page, which builds the table.
3. When clicking **Novo produto** (new product), the Servlet opens the empty form (`form.jsp`).
4. When clicking **Salvar** (save), the browser sends the data through POST, and the Servlet:
   - Checks the name, quantity, and price.
   - If there is an error, returns the pre-filled form with a message explaining the problem.
   - If everything is correct, saves the product in the database and redirects the browser to the list.
5. When clicking **Editar** (edit), the form opens pre-filled with the product data, and saving updates the existing product.
6. When clicking **Remover** (delete), a confirmation dialog is shown, and only after confirming is the product removed from the database.

---

### Validation rules

- **Name**:
  - Required, ignoring spaces at the ends.
  - At most 150 characters.
- **Quantity**:
  - Integer greater than or equal to zero.
  - At most 2,147,483,647.
- **Price**:
  - Number greater than or equal to zero, with a comma or a dot as the decimal separator (e.g., `89,90`).
  - At most R$ 9,999,999,999.99.
  - Thousands separators are not accepted: for one thousand two hundred thirty-four reais and fifty cents, type `1234,50`.
  - Values with more than two decimal places are rounded to two by the database.
- The database reinforces these rules with constraints on the table itself, as a second layer of protection.

---

### How to run

#### Requirements

- JDK 11 or higher (17 recommended).
- Apache Tomcat 10.1 (the 10 series uses the `jakarta.servlet` package; earlier versions do not work).
- PostgreSQL 14 or higher.
- Maven and an IDE with web project support, such as Apache NetBeans.

#### Step by step

1. Clone the repository:

```bash
git clone https://github.com/devnicoly/controle-estoque.git
```

2. Enter the project folder:

```bash
cd controle-estoque
```

3. Create the database user and the database. On Linux, enter PostgreSQL with `sudo -u postgres psql` and run the commands below, replacing `sua_senha_aqui` with a password of your choice:

```sql
CREATE USER estoque_user WITH PASSWORD 'sua_senha_aqui';
CREATE DATABASE controle_estoque OWNER estoque_user ENCODING 'UTF8';
```

4. Connect to the created database (`psql -h localhost -U estoque_user -d controle_estoque`) and create the table:

```sql
CREATE TABLE produtos (
    codigo SERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    quantidade INTEGER NOT NULL CHECK (quantidade >= 0),
    preco NUMERIC(12,2) NOT NULL CHECK (preco >= 0)
);
```

5. If you want to start with a few sample products:

```sql
INSERT INTO produtos (nome, quantidade, preco) VALUES
    ('Teclado', 10, 89.90),
    ('Mouse', 25, 39.90),
    ('Monitor', 5, 749.00);
```

6. Configure the database access. The password is not in the code: the `Conexao` class looks for the settings first in environment variables and then in a file in the user's home folder. On Linux, create the file `~/.controle-estoque.properties`:

```properties
DB_USER=estoque_user
DB_PASSWORD=sua_senha_aqui
```

7. Restrict the file so only your user can read it:

```bash
chmod 600 ~/.controle-estoque.properties
```

The accepted settings are:

| Variable | Description | Default value |
| --- | --- | --- |
| `DB_URL` | JDBC address of the database. | `jdbc:postgresql://localhost:5432/controle_estoque` |
| `DB_USER` | Database user. | none (required) |
| `DB_PASSWORD` | Database password. | none (required) |

8. Open the project in NetBeans (File > Open Project), register Tomcat 10.1 in Services > Servers, and click **Run**. The application opens in the browser, and the list is at the address ending in `/produtos`.

If you prefer to build the package manually:

```bash
mvn clean package
```

The command creates the file `target/ControleEstoque-1.0-SNAPSHOT.war`, which can be copied to Tomcat's `webapps` folder.

---

### Usage example

#### Creating a product

1. On the list, click **Novo produto**.
2. Fill in the fields, for example:
   - **Nome** (name): Webcam
   - **Quantidade** (quantity): 8
   - **Preço (R$)** (price): 129,90
3. Click **Salvar**.
4. You return to the list, and the product appears in the table with the next available code.

#### Editing a product

1. On the product row, click **Editar**.
2. Change the data in the form, which opens pre-filled, for example changing the price to `119,90`.
3. Click **Salvar**. The product code does not change.

#### Deleting a product

1. On the product row, click **Remover**.
2. Confirm in the dialog that appears. If you cancel, nothing is deleted.

---

### Code explanation

#### Produto.java

Represents a product in the inventory:

- Private attributes: `codigo`, `nome`, `quantidade`, and `preco`.
- A constructor that receives the four values.
- `get` methods to read the data and `set` methods for name, quantity, and price.
- The `setQuantidade` and `setPreco` methods reject negative values.
- There is no `setCodigo`, because the code should not change after creation.
- The `toString()` method shows the product as text.

#### ProdutoRepositorio.java

Contains all the database operations:

- The `listar()` method runs `SELECT ... ORDER BY codigo` and returns the list of products.
- The `adicionar(...)` method runs `INSERT`, and the code is generated by the database (`SERIAL`).
- The `buscarPorCodigo(...)` method runs `SELECT ... WHERE codigo = ?` and returns the product or `null`.
- The `atualizar(...)` method runs `UPDATE` and returns `true` if a product was changed.
- The `remover(...)` method runs `DELETE` and returns `true` if a product was deleted.
- All commands use `PreparedStatement` with `?`, and connections and results are closed automatically with try-with-resources.
- Prices are sent to the database as `BigDecimal`, to avoid rounding distortions.

#### Conexao.java

Responsible for opening the connection to PostgreSQL:

- Looks for `DB_URL`, `DB_USER`, and `DB_PASSWORD` in environment variables and, if not found, in the `~/.controle-estoque.properties` file.
- Uses a default URL for the local database when `DB_URL` is not provided.
- Shows a clear message when the user or password is not configured.

#### ProdutoServlet.java

It is the controller of the system, mapped to the `/produtos` address:

- The `doGet` method:
  - Opens the empty form when it receives `acao=novo`.
  - Opens the pre-filled form when it receives `acao=editar` with the product code.
  - In all other cases, fetches the products and displays the list.
- The `doPost` method:
  - Deletes the product when it receives `acao=remover`.
  - Distinguishes editing from creating by the presence of the hidden `codigo` field.
  - Validates name, quantity, and price, respecting the database limits.
  - Returns the form with the error message and the typed values when something is invalid.
  - Redirects to the list after saving.
- The helper method `lerCodigo` converts the code safely, returning `null` when it is invalid.

#### OlaServlet.java

Minimal Servlet, mapped to `/ola`, that displays a simple message. It only serves to confirm that the server and the project are working.

#### lista.jsp

List page:

- Uses the JSTL library: `c:if` shows the empty-list message or the table, and `c:forEach` generates one row for each product.
- Formats the price with `fmt:formatNumber`.
- Displays names with `c:out`, to protect against XSS.
- Each row has the **Editar** link (GET) and a small **Remover** form (POST) with JavaScript confirmation.

#### form.jsp

Registration and editing form page:

- Finds out whether it is editing by checking whether the `codigo` attribute exists, and adjusts the title according to the mode.
- Includes a hidden field with the code when editing.
- Shows the error message, when there is one, and returns the fields filled with what was typed.
- Uses `required`, `type="number"`, `min`, and `maxlength` for the first layer of validation.

#### estilo.css

Responsible for the appearance:

- Very light green background (`#F3F8F5`), dark green header (`#2F4A3F`), and soft green buttons (`#3F6B58`).
- White cards with rounded corners, delicate borders, and light shadows.
- Nunito Sans font, loaded from Google Fonts through the pages' `link` tags, with system fallback fonts.
- Buttons with `transition` and `transform: scale(1.05)` on hover, and a slight shrink on click.
- Fields with `transform: scale(1.02)`, green border, and a soft ring on focus.
- Delete button in a discreet red, and error messages with a soft highlight.
- Table inside a box with horizontal scrolling on narrow screens and right-aligned numbers.
- Rules for small screens and for users who prefer less motion (`prefers-reduced-motion`).

---

### Technologies used

- Java
- Jakarta EE 10 (Servlets and JSP)
- JSTL
- Apache Tomcat 10.1
- PostgreSQL
- JDBC (PostgreSQL driver)
- Maven
- HTML5
- CSS3
- Google Fonts (Nunito Sans)
- Git and GitHub

---

### Author

Developed by Nicoly Alves dos Santos.

LinkedIn: https://www.linkedin.com/in/devnicoly  
GitHub: https://github.com/devnicoly

---

### License

This project is licensed under the MIT License. Feel free to use, study, and modify it.
