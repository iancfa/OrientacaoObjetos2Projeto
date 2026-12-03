# Sistema de Gestão de Oficina Mecânica

**UTFPR - Campus Ponta Grossa** | ADS - 3º Período | Orientação a Objetos 2

---

## 1. Pré-requisitos

- **Java JDK 17** ou superior
- **Apache Maven 3.8+** (ou IDE com suporte integrado a Maven, como IntelliJ IDEA, Eclipse ou NetBeans)
- **XAMPP** (Apache + MySQL/MariaDB) ativo na porta padrão `3306`

## 2. Configuração do Banco de Dados (MySQL / XAMPP)

1. Inicie os serviços **Apache** e **MySQL** no XAMPP.
2. Acesse o phpMyAdmin em: `http://localhost/phpmyadmin`
3. Clique na aba **Importar** (ou **SQL**) e execute o script `database/oficina_mecanica.sql`.
4. Confirme que o banco `oficina_mecanica` foi criado com as **11 tabelas**.
5. Caso o seu MySQL utilize usuário ou senha diferentes do padrão do XAMPP (usuário `root` e senha vazia), edite o arquivo `resources/database.properties`.

## 3. Dependências (Maven - `pom.xml`)

| Dependência | Versão | Finalidade |
| :--- | :--- | :--- |
| `mysql-connector-j` | `8.4.0` | Conexão JDBC com MySQL/MariaDB |
| `org.apache.poi:poi` | `5.2.5` | Exportação de relatórios em formato `.xls` (HU 20) |
| `com.formdev:flatlaf` | `3.5.4` | Tema escuro moderno para Java Swing |

## 4. Como Executar o Sistema

1. Abra a pasta do projeto (ou o arquivo `pom.xml`) na sua IDE como projeto **Maven**.
2. Aguarde o download das dependências do Maven (*Reload Maven Project*).
3. Execute a classe principal com interface gráfica (`JFrame`): `src/main/java/gui/PrincipalWindow.java`.

## 5. Arquitetura em Camadas (Padrão da Disciplina)

| Pacote | Responsabilidade |
| :--- | :--- |
| `gui/` | Interface gráfica Java Swing (`*Window.java` + `TemaOficina`) |
| `service/` | Regras de negócio e validações das 23 Histórias de Usuário |
| `dao/` | Interface genérica `DAO<T, K>`, `BancoDados` (`database.properties`), implementações DAO com `Connection` via construtor, `LogDAO` (HU 23) e
