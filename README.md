# ATV5 - Microservicos RESTful com JWT

## Entrega

Esta entrega e autonoma. O codigo da ATV5 nao depende do repositorio AV4 para compilar, executar ou testar.

Abra a pasta `ATV5-MICROSERVICOS` na IDE e importe o projeto Maven da raiz. O `pom.xml` da raiz e apenas agregador e reconhece os modulos:

- `auth-service`
- `empresas-service`
- `usuarios-service`
- `catalogo-service`
- `vendas-service`
- `veiculos-service`

Cada microservico continua isolado, com seu proprio `pom.xml`, sua propria classe `Application` e sua propria base MySQL.

## Pre-requisitos

- Java 17 instalado
- MySQL 8 instalado e em execucao
- Insomnia instalado
- Terminal no Windows

Nao e necessario instalar Maven separadamente para rodar os servicos. Cada modulo usa `mvnw.cmd`.

## Estrutura e portas

- `auth-service` - porta `8081`
- `empresas-service` - porta `8082`
- `usuarios-service` - porta `8083`
- `catalogo-service` - porta `8084`
- `vendas-service` - porta `8085`
- `veiculos-service` - porta `8086`

Classes principais Spring Boot:

- `AuthServiceApplication`
- `EmpresasServiceApplication`
- `UsuariosServiceApplication`
- `CatalogoServiceApplication`
- `VendasServiceApplication`
- `VeiculosServiceApplication`

Source roots esperados em todos os modulos:

- `src/main/java`
- `src/test/java`

## Bancos MySQL

Crie os bancos abaixo antes de subir os servicos:

- `atv5_auth`
- `atv5_empresas`
- `atv5_usuarios`
- `atv5_catalogo`
- `atv5_vendas`
- `atv5_veiculos`

Arquivo pronto para isso:

- `create-databases.sql`

## Onde alterar o MySQL

Se o ambiente do professor usar outro host, porta, usuario ou senha, basta alterar os arquivos abaixo:

- `auth-service/src/main/resources/application-mysql.properties`
- `empresas-service/src/main/resources/application-mysql.properties`
- `usuarios-service/src/main/resources/application-mysql.properties`
- `catalogo-service/src/main/resources/application-mysql.properties`
- `vendas-service/src/main/resources/application-mysql.properties`
- `veiculos-service/src/main/resources/application-mysql.properties`

Cada arquivo deixa explicitos:

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`
- `spring.datasource.driver-class-name`
- `spring.jpa.hibernate.ddl-auto`
- `server.port`

No `auth-service`, o `ddl-auto` esta definido como `none` apenas para manter a configuracao do profile `mysql` centralizada, porque esse servico usa JDBC em vez de JPA.

## Como rodar

Entre em cada microservico e execute:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Ordem sugerida:

1. `auth-service`
2. `empresas-service`
3. `usuarios-service`
4. `catalogo-service`
5. `vendas-service`
6. `veiculos-service`

O projeto ja esta configurado para usar o profile `mysql` por padrao.

Se for executar pela IDE, o fluxo principal e clicar no Play da respectiva classe `Application` de cada microservico:

- `AuthServiceApplication`
- `EmpresasServiceApplication`
- `UsuariosServiceApplication`
- `CatalogoServiceApplication`
- `VendasServiceApplication`
- `VeiculosServiceApplication`

Ao subir pelo Play da classe `Application`, o log deve indicar `The following 1 profile is active: "mysql"`.

Se preferir, tambem e possivel executar pela aba Run and Debug do VS Code ou pelo terminal com `mvnw.cmd`.

## Seed automatico na inicializacao

Ao subir os seis microservicos com o profile `mysql` em um banco vazio, os dados academicos base sao criados automaticamente na inicializacao pelos `CommandLineRunner` dos servicos de dominio.

Esse seed nao depende de caminho local, arquivo externo da maquina ou POST manual previo. Basta:

1. Criar os seis bancos com `create-databases.sql`.
2. Ajustar usuario, senha, host e porta do MySQL nos arquivos `application-mysql.properties` de cada modulo.
3. Rodar cada microservico pelo Play da classe `Application`, pela aba Run and Debug ou manualmente pelo terminal.

Cobertura do seed inicial:

- `empresas-service`: cria empresas academicas, incluindo a empresa base com `id=1`
- `usuarios-service`: cria usuarios da empresa `1`, incluindo `admin / 123456`, `gerente / 123456`, `vendedor / 123456` e `cliente / 123456`
- `catalogo-service`: cria mercadorias e servicos da empresa `1`
- `veiculos-service`: cria veiculos da empresa `1`
- `vendas-service`: cria venda academica da empresa `1`, com itens e servicos, datada no momento da inicializacao
- `auth-service`: nao possui seed proprio de negocio; o login funciona porque a autenticacao consulta o `usuarios-service`, que ja sobe com as credenciais seed acima

Com isso, os endpoints principais podem ser testados imediatamente usando `empresaId=1`.

## Login padrao de teste

Usuarios seed:

- `admin / 123456`
- `gerente / 123456`
- `vendedor / 123456`
- `cliente / 123456`

Codigos de barra seed:

- `100001`
- `100002`
- `100003`
- `100004`

Observacao: o usuario `admin` seed pertence a `empresaId=1` e permite testar o fluxo completo sem cadastro manual previo.

## Endpoints principais para testar

Autenticacao:

- `POST /auth/login`
- `POST /auth/validate`
- `POST /auth/refresh`

CRUD principal:

- `POST /empresas`
- `GET /empresas`
- `POST /usuarios`
- `GET /usuarios?empresaId=1`
- `POST /mercadorias`
- `GET /mercadorias?empresaId=1`
- `POST /servicos`
- `GET /servicos?empresaId=1`
- `POST /veiculos`
- `GET /veiculos?empresaId=1`
- `POST /vendas`
- `GET /vendas?empresaId=1`

Para o endpoint por periodo de vendas, use um intervalo que contenha a data atual da inicializacao do servico, por exemplo:

- `GET /empresas/1/vendas?inicio=2026-01-01&fim=2026-12-31`

Endpoints obrigatorios por empresa:

- `GET /empresas/{empresaId}/clientes`
- `GET /empresas/{empresaId}/funcionarios`
- `GET /empresas/{empresaId}/mercadorias`
- `GET /empresas/{empresaId}/servicos`
- `GET /empresas/{empresaId}/vendas?inicio=yyyy-MM-dd&fim=yyyy-MM-dd`
- `GET /empresas/{empresaId}/veiculos`

## Colecoes para testes

Arquivos entregues:

- `ATV5-MICROSERVICOS.insomnia_collection.json`

### Insomnia

Importe `ATV5-MICROSERVICOS.insomnia_collection.json`.

Variaveis principais da collection:

- `auth_url=http://localhost:8081`
- `empresas_url=http://localhost:8082`
- `usuarios_url=http://localhost:8083`
- `catalogo_url=http://localhost:8084`
- `vendas_url=http://localhost:8085`
- `veiculos_url=http://localhost:8086`
- `token=`

Environment base sugerido para avaliacao:

```json
{
	"auth_url": "http://localhost:8081",
	"empresas_url": "http://localhost:8082",
	"usuarios_url": "http://localhost:8083",
	"catalogo_url": "http://localhost:8084",
	"vendas_url": "http://localhost:8085",
	"veiculos_url": "http://localhost:8086",
	"token": "",
	"inicio_periodo": "2026-01-01",
	"fim_periodo": "2026-12-31",
	"empresa_seed_id": "1",
	"empresa_id": "1",
	"cliente_seed_id": "4",
	"funcionario_seed_id": "3",
	"usuario_id": "4",
	"usuario_cliente_id": "4",
	"usuario_funcionario_id": "3",
	"veiculo_seed_id": "1",
	"veiculo_id": "1",
	"venda_id": "1",
	"mercadoria_id": "1",
	"servico_id": "1"
}
```

Observacoes importantes sobre as variaveis:

- `empresa_seed_id=1` deve ser mantido para os 6 GETs principais por empresa, porque esse seed foi validado na aplicacao.
- `empresa_id`, `usuario_id`, `veiculo_id` e `venda_id` podem apontar para seeds para leitura inicial, mas o ideal em CRUD e substituir essas variaveis pelos IDs retornados pelos requests de criacao.
- `usuario_cliente_id=4` e `usuario_funcionario_id=3` ja ficam preenchidos para reduzir erro de teste manual.

Passo a passo recomendado no Insomnia:

1. Importe `ATV5-MICROSERVICOS.insomnia_collection.json`.
2. Abra `Base Environment` e confira ou ajuste as URLs conforme o ambiente.
3. Rode `Auth > Login` com `admin / 123456`.
4. Copie o `accessToken` da resposta e cole em `token` no environment.
5. Execute os 6 GETs principais da atividade.
6. Se quiser testar todos os endpoints da collection, siga a ordem correta dos CRUDs descrita abaixo.

Os 6 GETs principais da atividade na collection sao:

- `GET /empresas/1/clientes`
- `GET /empresas/1/funcionarios`
- `GET /empresas/1/mercadorias`
- `GET /empresas/1/servicos`
- `GET /empresas/1/vendas?inicio=2026-01-01&fim=2026-12-31`
- `GET /empresas/1/veiculos`

Aviso sobre CRUDs da collection:

- Nao remova registros seed antes de validar os endpoints principais.
- Para requests de `GET by ID`, `PUT` e `DELETE`, crie primeiro o recurso correspondente ou use um ID existente valido.
- Se executar um `DELETE`, nao reutilize depois o mesmo ID para `GET by ID` ou `PUT`.
- Os exemplos de veiculo usam placas diferentes das seedadas para evitar erro de unicidade.

#### Testando todos os endpoints da collection

Os 6 GETs principais podem ser executados logo apos o login, porque usam dados seedados ja criados na inicializacao. Se o avaliador quiser testar todos os endpoints de CRUD da collection, o fluxo recomendado e:

1. Executar primeiro os `POSTs`.
2. Copiar o `id` retornado na resposta.
3. Atualizar a variavel correspondente no `Base Environment`, como `empresa_id`, `usuario_id`, `veiculo_id` ou `venda_id`.
4. So depois executar `GET by ID`, `PUT` ou `DELETE`.
5. Depois de `DELETE`, nao reutilizar o mesmo `ID` para `GET by ID` ou `PUT`.

Os registros seed nao devem ser removidos antes da validacao dos 6 GETs obrigatorios.

## Build e testes

Se houver Maven instalado globalmente, a raiz agregadora permite:

```powershell
mvn clean test
```

Sem Maven global, rode por servico com o wrapper:

```powershell
.\mvnw.cmd clean test
```

## Validacao opcional

O script `validate-mysql.ps1` e opcional. Ele nao e necessario para usar a entrega, mas pode ser executado depois que os seis servicos estiverem rodando com profile `mysql`.

```powershell
.\validate-mysql.ps1
```

Esse script usa apenas caminhos relativos e gera um relatorio local opcional na raiz do projeto.

Ele tambem assume o seed automatico ativo e valida o fluxo principal com `admin / 123456` e `empresaId=1`.

## Observacoes finais

- O AV4 foi usado apenas como referencia de dominio.
- Nao ha dependencia Maven para AV4.
- Nao ha import ou package `com.autobots` na ATV5.
- A entrega principal esta preparada para MySQL.
- A entrega principal esta configurada para iniciar com o profile `mysql` por padrao. O H2 nao e necessario para a avaliacao desta atividade.

### Como importar no Insomnia

1. Importar `ATV5-MICROSERVICOS.insomnia_collection.json`.
2. Abrir `Base Environment` e conferir ou ajustar as URLs.
3. Executar `Auth > Login` com `admin / 123456`.
4. Copiar o `accessToken` da resposta para `token`.
5. Executar os 6 GETs principais da atividade.
6. Para testar todos os endpoints da collection, seguir a ordem correta dos CRUDs descrita na subsecao correspondente.

## Scripts auxiliares

- `validate-mysql.ps1`: executa a matriz completa de validacao contra os servicos rodando no MySQL e grava `mysql-validation-report.json`

## Limitacoes conhecidas

- Nao ha service discovery, API gateway ou mensageria; a atividade ficou propositalmente em REST direto entre servicos.
- `spring.jpa.hibernate.ddl-auto=update` foi mantido por simplicidade academica.
- O `auth-service` nao possui agregado proprio de negocio; ele usa datasource apenas para garantir profile MySQL consistente na entrega.