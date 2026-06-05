# Simulador de Sistema de Arquivos

## Resumo
Este trabalho propõe o desenvolvimento de um simulador para compreender um sistema de arquivos, demonstrando como os dados são organizados, manipulados e protegidos por meio de técnicas de segurança e integridade estrutural.

## Introdução
O gerenciamento eficiente de arquivos é crucial para o funcionamento dos sistemas operacionais. Para isso, entender como é montado e organizado um sistema é a base para a compreensão do comportamento da máquina no armazenamento e recuperação de dados. Este simulador abstrai a complexidade do hardware e foca na lógica de manipulação.

## Objetivo
Desenvolver um simulador de sistema de arquivos em Java que implemente funcionalidades básicas de manipulação de arquivos e diretórios, com suporte a Journaling para garantir a integridade dos dados. O simulador permite realizar operações como copiar, apagar, renomear arquivos e diretórios, bem como listar o conteúdo de um diretório através de chamadas de métodos estruturadas.

## Metodologia
O simulador foi desenvolvido em linguagem de programação Java, operando primariamente em memória RAM para fins de simulação didática. Ele recebe chamadas de métodos com os devidos parâmetros correspondentes aos comandos de um Sistema Operacional. O programa executa cada funcionalidade de forma interativa via console e exibe os resultados e logs na tela em tempo real.

---

## Parte 1: Introdução ao Sistema de Arquivos com Journaling

**Descrição do sistema de arquivos:**
Um sistema de arquivos é um conjunto de estruturas lógicas e rotinas que permitem ao sistema operacional controlar como as informações são armazenadas e recuperadas em um meio de armazenamento. Ele organiza os dados em arquivos e diretórios, gerenciando metadados (como nome, tamanho e permissões).

**Journaling:**
O Journaling é uma técnica de recuperação de falhas. Antes de executar uma modificação na estrutura do sistema (como criar ou excluir um arquivo), a intenção dessa operação é registrada em uma área reservada chamada *log* ou *journal*. Se o sistema sofrer uma falha abrupta (queda de energia), ao reiniciar, ele lê o *journal* para saber quais operações estavam em andamento e pode refazê-las ou revertê-las, mantendo o sistema consistente. Neste projeto, utilizamos a abstração de log sequencial para simular o rastreio de operações.

## Parte 2: Arquitetura do Simulador

**Estrutura de Dados:**
A arquitetura baseia-se em uma árvore n-ária em memória, onde o nó raiz representa o diretório principal.
* **SimNode:** Classe abstrata/interface que generaliza qualquer elemento (arquivo ou diretório).
* **SimFile:** Representa um arquivo contendo apenas metadados básicos.
* **SimDirectory:** Representa um diretório, contendo uma lista de objetos `SimNode` filhos.

**Journaling:**
Implementado através da classe `Journal`, que mantém uma lista cronológica (log) das operações solicitadas. Antes de cada método de manipulação de arquivo/diretório alterar a árvore em memória, o comando é registrado pelo `Journal`, simulando o *write-ahead logging*.

## Parte 3: Implementação em Java

* **FileSystemSimulator:** Classe principal que gerencia a árvore de diretórios, a navegação, as chamadas de métodos das operações exigidas (criar, copiar, deletar, renomear, listar) e a interface de console em loop (Modo Shell).
* **SimFile e SimDirectory:** Estruturas que estendem a base comum, permitindo o polimorfismo na listagem de diretórios.
* **Journal:** Classe que encapsula a gravação de logs de intenção antes da execução real dos comandos.

## Parte 4: Instalação e Funcionamento

**Recursos Usados:**
* Java Development Kit (JDK) 11 ou superior.
* IDE de sua preferência (Eclipse, IntelliJ IDEA) ou apenas o terminal.

**Passo a passo de execução:**
1. Clone este repositório em sua máquina local.
2. Compile o arquivo principal: `javac FileSystemSimulator.java`
3. Execute o simulador: `java FileSystemSimulator`
4. O console exibirá um *prompt* interativo (`root>`).
5. Digite os comandos (ex: `mkdir pasta1`, `touch arq.txt`, `ls`, `rm arq.txt`, `exit`) para interagir com o sistema.