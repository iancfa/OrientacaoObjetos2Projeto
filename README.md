SISTEMA DE GESTAO DE OFICINA MECANICA
UTFPR - Campus Ponta Grossa | ADS - 3o Periodo | Orientacao a Objetos 2

1. PRE-REQUISITOS
   - Java JDK 17 ou superior
   - Apache Maven 3.8+ (ou IDE com suporte integrado a Maven, como IntelliJ IDEA / Eclipse / NetBeans)
   - XAMPP (Apache + MySQL/MariaDB) ativo na porta padrao 3306

2. CONFIGURACAO DO BANCO DE DADOS (MYSQL / XAMPP)
   a) Inicie os servicos Apache e MySQL no XAMPP.
   b) Acesse o phpMyAdmin em: http://localhost/phpmyadmin
   c) Clique na aba "Importar" (ou "SQL") e execute o script:
      database/oficina_mecanica.sql
   d) Confirme que o banco "oficina_mecanica" foi criado com as 11 tabelas.
   e) Caso o seu MySQL utilize usuario ou senha diferentes do padrao do XAMPP
      (usuario "root" e senha vazia), edite o arquivo:
      resources/database.properties

3. DEPENDENCIAS (MAVEN - pom.xml)
   - mysql-connector-j (8.4.0): conexao JDBC com MySQL/MariaDB
   - org.apache.poi:poi (5.2.5): exportacao de relatorios em formato .xls (HU 20)
   - com.formdev:flatlaf (3.5.4): tema escuro moderno para Java Swing

4. COMO EXECUTAR O SISTEMA
   a) Abra a pasta do projeto (ou o arquivo pom.xml) na sua IDE como projeto Maven.
   b) Aguarde o download das dependencias do Maven (Reload Maven Project).
   c) Execute a classe principal com interface grafica (JFrame):
      src/main/java/gui/PrincipalWindow.java

5. ARQUITETURA EM CAMADAS (PADRAO DA DISCIPLINA)
   - gui/       : Interface grafica Java Swing (*Window.java + TemaOficina)
   - service/   : Regras de negocio e validacoes das 23 Historias de Usuario
   - dao/       : Interface generica DAO<T, K>, BancoDados (database.properties),
                  implementacoes DAO com Connection via construtor, LogDAO (HU 23)
                  e ExportadorXlsDAO (HU 20)
   - dto/       : Data Transfer Objects (*DTO.java) com associacao entre entidades
   - enums/     : Enumerations obrigatorias (SituacaoOS, FormaPagamento,
                  SituacaoMecanico, SituacaoServico)
   - threads/   : RelogioThread (HU 21) e MonitoramentoOSThread (HU 22)
   - test/java/ : BancoDadosTeste, ClienteDAOTeste, ServicoDAOTeste, PecaDAOTeste
                  e SistemaOficinaTeste
