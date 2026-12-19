# Clínica Veterinária

Aplicação desktop em Java para gerenciamento de tutores e pets de uma clínica veterinária, utilizando **JavaFX** para a interface gráfica e **JPA / Hibernate** para persistência em banco de dados **MySQL / MariaDB**.

## Funcionalidades

- **Tela Principal** (`telaprincipal.fxml`): menu inicial com acesso às telas de gerenciamento de **Pets** e **Tutores**.
- **Gerenciamento de Tutores** (`teladetutor.fxml` / `TutorController`):
  - Cadastro e edição de tutores (`nome`, `telefone`, `cpf`), com máscaras de telefone/CPF e formatação automática do nome.
  - Listagem ordenada alfabeticamente por nome em `TableView`.
  - Exclusão de tutor selecionado com diálogo de confirmação (e tratamento de vínculo com pets) e limpeza do formulário.
  - Validação de campos obrigatórios e controle de habilitação dos botões.
- **Gerenciamento de Pets** (`teladepet.fxml` / `PetController`):
  - Cadastro e edição de pets (`nome`, `peso`, `especie`, `dono` / tutor e `data` de nascimento).
  - Formatação automática do nome e validação de data no formato `dd/MM/yyyy`, com bloqueio de datas futuras.
  - Seleção de espécie pré-definida (`Cachorro`, `Gato`, `Ave`, `Roedor`) e vínculo com um `Tutor` cadastrado (`ManyToOne`).
  - Pesquisa de pets por nome utilizando JPA Criteria API (`LIKE`).
  - Exclusão de pet selecionado com diálogo de confirmação e listagem completa em `TableView`.

## Tecnologias Utilizadas

- **Java 21** (`JavaSE-21`)
- **JavaFX 21** (FXML e CSS)
- **Jakarta Persistence API 3.1.0** (`jakarta.persistence-api-3.1.0.jar`)
- **Hibernate ORM 6.4.9.Final** (`hibernate-core-6.4.9.Final.jar`)
- **MySQL Connector/J 8.0.26** (`mysql-connector-java-8.0.26.jar`)
- **Eclipse IDE** (configuração de projeto via `.project`, `.classpath` e `build.fxbuild`)

## Estrutura do Projeto

```text
ClinicaVeterinaria/
├── lib/                          # Bibliotecas JAR (Hibernate, Jakarta Persistence, MySQL Connector, etc.)
└── src/
    ├── META-INF/
    │   └── persistence.xml       # Configuração da unidade de persistência (clinicaveterinaria-pu)
    ├── application/
    │   ├── Main.java             # Classe principal JavaFX
    │   ├── application.css       # Folha de estilos legada
    │   ├── telaprincipal.fxml    # Layout legado da tela inicial
    │   ├── teladetutor.fxml      # Layout legado da tela de tutores
    │   └── teladepet.fxml        # Layout legado da tela de pets
    ├── controller/
    │   ├── TelaPrincipalController.java
    │   ├── TutorController.java
    │   └── PetController.java
    ├── dao/
    │   ├── TutorDAO.java
    │   └── PetDAO.java
    ├── model/
    │   ├── Tutor.java
    │   └── Pet.java
    └── view/
        ├── application.css       # Folha de estilos da aplicação
        ├── telaprincipal.fxml    # Layout da tela inicial
        ├── teladetutor.fxml      # Layout da tela de tutores
        └── teladepet.fxml        # Layout da tela de pets
```

## Modelo de Dados

- **Tutor** (`model.Tutor`):
  - `id` (`Long`, chave primária com `GenerationType.IDENTITY`)
  - `nome` (`String`)
  - `telefone` (`String`)
  - `cpf` (`String`)
  - `pets` (`List<Pet>`, relacionamento `@OneToMany(mappedBy = "dono", fetch = FetchType.LAZY)`)
- **Pet** (`model.Pet`):
  - `id` (`Long`, chave primária com `GenerationType.IDENTITY`)
  - `nome` (`String`)
  - `especie` (`String`)
  - `peso` (`Double`)
  - `data` (`LocalDate`)
  - `dono` (`Tutor`, relacionamento `@ManyToOne(fetch = FetchType.EAGER)`, coluna `tutor_id`)

## Configuração do Banco de Dados

A persistência está configurada em `src/META-INF/persistence.xml` na unidade `clinicaveterinaria-pu` (já alinhada com a configuração padrão do **XAMPP**):

- **URL JDBC:** `jdbc:mysql://localhost:3306/clinicaveterinariadb`
- **Usuário:** `root` (padrão do XAMPP)
- **Senha:** vazia `""` (padrão do XAMPP)
- **Driver:** `com.mysql.cj.jdbc.Driver`
- **Dialeto Hibernate:** `org.hibernate.dialect.MariaDBDialect`
- **Geração de schema:** `update` (`jakarta.persistence.schema-generation.database.action` — cria/atualiza as tabelas automaticamente)

Antes de executar o projeto:

1. Inicie o módulo **MySQL** (MariaDB) na porta `3306` — por exemplo, pelo painel de controle do **XAMPP**.
2. Crie o banco de dados pelo **phpMyAdmin** (acessando `http://localhost/phpmyadmin` com o Apache do XAMPP ativo) ou via SQL:
   ```sql
   CREATE DATABASE clinicaveterinariadb;
   ```
3. Caso o seu MySQL/MariaDB não use a configuração padrão do XAMPP, ajuste `jakarta.persistence.jdbc.user` e `jakarta.persistence.jdbc.password` em `src/META-INF/persistence.xml`.

## Como Executar

1. **Pré-requisitos:**
   - JDK 21
   - JavaFX SDK 21
   - MySQL ou MariaDB rodando localmente (por exemplo, via **XAMPP**)
   - As bibliotecas de persistência e driver JDBC já estão incluídas na pasta `lib/` e configuradas no `.classpath`
2. **Importando no Eclipse:**
   - Importe o projeto existente (`File > Import... > General > Existing Projects into Workspace`).
   - Crie uma *User Library* chamada `JavaFX` no Eclipse (`Window > Preferences > Java > Build Path > User Libraries > New...`), adicionando os arquivos `.jar` da pasta `lib/` do seu **JavaFX SDK 21** local.
   - Execute a classe `application.Main` informando os argumentos de VM do JavaFX caso necessário (`Run Configurations > Arguments > VM arguments`):
     ```text
     --module-path "<caminho-para-javafx-sdk-21>/lib" --add-modules javafx.controls,javafx.fxml
     ```
