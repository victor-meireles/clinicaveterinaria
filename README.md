# Clínica Veterinária

Aplicação desktop em Java para gerenciamento de tutores e pets de uma clínica veterinária, utilizando **JavaFX** para a interface gráfica e **JPA / Hibernate** para persistência em banco de dados **MySQL / MariaDB**.

## Funcionalidades

- **Tela Principal** (`telaprincipal.fxml`): menu inicial com acesso às telas de gerenciamento de **Pets** e **Tutores**.
- **Gerenciamento de Tutores** (`teladetutor.fxml` / `TutorController`):
  - Cadastro e edição de tutores (`nome`, `telefone`, `cpf`).
  - Listagem ordenada alfabeticamente por nome em `TableView`.
  - Exclusão de tutor selecionado e limpeza do formulário.
  - Validação de campos obrigatórios e controle de habilitação dos botões.
- **Gerenciamento de Pets** (`teladepet.fxml` / `PetController`):
  - Cadastro e edição de pets (`nome`, `peso`, `especie`, `dono` / tutor e `data` de nascimento).
  - Seleção de espécie pré-definida (`Cachorro`, `Gato`, `Ave`, `Roedor`) e vínculo com um `Tutor` cadastrado (`ManyToOne`).
  - Pesquisa de pets por nome utilizando JPA Criteria API (`LIKE`).
  - Exclusão de pet selecionado e listagem completa em `TableView`.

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
    │   ├── application.css       # Folha de estilos da aplicação
    │   ├── telaprincipal.fxml    # Layout da tela inicial
    │   ├── teladetutor.fxml      # Layout da tela de tutores
    │   └── teladepet.fxml        # Layout da tela de pets
    ├── controller/
    │   ├── TelaPrincipalController.java
    │   ├── TutorController.java
    │   └── PetController.java
    ├── dao/
    │   ├── TutorDAO.java
    │   └── PetDAO.java
    └── model/
        ├── Tutor.java
        └── Pet.java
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

A persistência está configurada em `src/META-INF/persistence.xml` na unidade `clinicaveterinaria-pu`:

- **URL JDBC:** `jdbc:mysql://localhost:3306/clinicaveterinariadb`
- **Usuário:** `<seu_usuario>`
- **Senha:** `<sua_senha>`
- **Driver:** `com.mysql.cj.jdbc.Driver`
- **Dialeto Hibernate:** `org.hibernate.dialect.MariaDBDialect`
- **Geração de schema:** `update` (`jakarta.persistence.schema-generation.database.action`)

Antes de executar o projeto:

1. Certifique-se de que o servidor MySQL ou MariaDB esteja em execução na porta `3306`.
2. Crie o banco de dados:
   ```sql
   CREATE DATABASE clinicaveterinariadb;
   ```
3. Configure seu usuário e senha nas propriedades `jakarta.persistence.jdbc.user` e `jakarta.persistence.jdbc.password` em `src/META-INF/persistence.xml`.

## Como Executar

1. **Pré-requisitos:**
   - JDK 21
   - JavaFX SDK 21
   - MySQL ou MariaDB rodando localmente
   - Bibliotecas da pasta `lib/` adicionadas ao classpath do projeto (o diretório `lib/` está listado no `.gitignore`)
2. **Importando no Eclipse:**
   - Importe o projeto existente (`Existing Projects into Workspace`).
   - Ajuste no *Build Path* a biblioteca do **JavaFX SDK 21** conforme o caminho instalado na sua máquina (no `.classpath` atual há referências ao SDK em `C:/JavaFX/javafx-21_windows-x64_bin-sdk/javafx-sdk-21.0.12/lib/`).
   - Execute a classe `application.Main` informando os argumentos de VM do JavaFX (por exemplo, `--module-path <caminho-para-javafx-lib> --add-modules javafx.controls,javafx.fxml`) caso necessário no seu ambiente.
