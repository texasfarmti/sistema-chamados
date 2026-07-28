# Sistema de Chamados e Gestão de Pedidos

Sistema web desenvolvido para centralizar operações internas, reunindo atendimento, controle de chamados, separação e embalamento de pedidos, análise de dados e recursos de apoio ao e-commerce.

## Principais funcionalidades

### Módulo de Chamados

- Abertura e acompanhamento de chamados
- Controle de status dos atendimentos
- Histórico de interações
- Organização dos atendimentos internos
- Gestão de usuários, módulos e permissões

### Módulo de Separação de Pedidos

- Cadastro e acompanhamento de separações
- Associação de um ou mais separadores por pedido
- Distribuição percentual entre os separadores
- Controle de início, pausa, retomada e finalização
- Edição e correção de pedidos conforme a permissão do usuário
- Controle do tempo de separação
- Filtros por data, cliente e separador
- Ranking de produtividade
- Exportação de relatórios em Excel

### Módulo de Embalamento de Pedidos

- Cadastro e acompanhamento de embalamentos
- Associação de um ou mais embaladores por pedido
- Identificação do representante responsável pelo pedido
- Distribuição percentual entre os embaladores
- Controle de início, pausa, retomada e finalização
- Edição e correção de pedidos conforme a permissão do usuário
- Controle do tempo de embalamento
- Filtros por data, cliente, embalador e representante
- Ranking de produtividade com filtro por representante
- Exportação de relatórios em Excel

### Módulo de Análise de Dados

- Comparação e processamento de dados operacionais
- Visualização dos resultados
- Exportação dos dados processados

### Módulo de E-commerce

- Cadastro e gerenciamento de vídeos
- Consulta dos conteúdos cadastrados
- Recursos de apoio às operações do e-commerce

## Segurança

O sistema possui controle de acesso baseado em módulos, perfis e permissões específicas. Entre os recursos implementados estão:

- Autenticação com Spring Security
- Verificação em duas etapas (2FA)
- Controle de tentativas de login e bloqueio de acesso
- Restrição de rotas e funcionalidades por autoridade
- Configuração de credenciais e chaves por variáveis de ambiente

Arquivos com credenciais, certificados e chaves privadas não devem ser versionados.

## Tecnologias utilizadas

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- Bootstrap
- Maven
- Apache POI
- Lombok

## Objetivo

Centralizar os processos internos da empresa em uma única plataforma, proporcionando maior controle operacional, rastreabilidade das atividades e acompanhamento de indicadores de desempenho.

## Status do projeto

Projeto em desenvolvimento contínuo, com novas funcionalidades e melhorias implementadas conforme as necessidades operacionais.

## Licença

Projeto desenvolvido para uso interno. A publicação do código-fonte não concede permissão para uso, modificação ou distribuição.
