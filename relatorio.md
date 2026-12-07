# Relatório Técnico — Projeto de Programação Orientada a Objetos

**Nome do Projeto:** Hotel — Sistema Avançado de Gestão Hoteleira e Tarifação

**Integrantes:**

* Arthur de Araujo Custódio — Matrícula: 604827 / GitHub: ArthurDev-A
* Mateus Araujo de Lima — Matrícula: 607826 / GitHub: MateusLimaHub
* Eduardo Melo de Lima — Matrícula: 599255 / GitHub: EduMeloGit

**Linguagem / Versão:** Java (JDK 25)

**Link do Repositório:** [github.com/HotelPOO/Hotel](https://github.com/HotelPOO/Hotel)

---

## 1. Visão Geral e Arquitetura

### 1.1. Objetivo da Aplicação

> *Descreva em um parágrafo qual problema o sistema resolve e quem são seus usuários principais.*

O **Hotel** é uma aplicação desktop desenvolvida em Java para resolver a descentralização das informações hoteleiras e a complexidade na precificação dinâmica de estadias variadas. O sistema unifica em uma única plataforma visual o controle de cadastro e autenticação de usuários, a gestão da disponibilidade de diferentes categorias de acomodações, o fluxo operacional de reservas e o cálculo automatizado de tarifas, taxas de serviço e impostos no momento do check-out. Seus usuários principais são os **Funcionários da Recepção** (que operam cadastros de hóspedes, consultas de disponibilidade, reservas, check-in e check-out) e os **Gerentes** (que, além das operações de recepção, possuem privilégios administrativos para reajustar tarifas base e remover funcionários).

### 1.2. Organização de Pastas e Pacotes

> *Explique como o código foi dividido (ex: modelos/domínio, serviços/regras de negócio, exceções, interface com usuário) e qual a responsabilidade de cada camada.*

```text
/HotelPOO
├── dados/                          # Diretório para persistência binária (.dat) e arquivos de dados
├── out/                            # Arquivos de Compilação
└── src/
    └── hotel/
        ├── controller/             # Controladores das regras de negócio e CRUD (GerenciadorAcomodacoes, GerenciadorPessoas, GerenciadorReservas)
        ├── exception/              # Exceções personalizadas para validação de regras de negócio e segurança
        ├── interfaces/             # Contratos de comportamento desacoplados da herança (Reservavel, Taxavel)
        ├── main/                   # Ponto de entrada da aplicação (Main.java)
        ├── model/
        │   ├── acomodacao/         # Hierarquia de quartos (Acomodacao, QuartoStandard, QuartoPremium, SuiteMaster, ChaleFamiliar)
        │   ├── pessoa/             # Hierarquia de usuários (Pessoa, Funcionario, Gerente, Hospede)
        │   └── reserva/            # Modelo de reservas (Reserva)
        ├── util/                   # Estruturas auxiliares e segurança (ArrayPessoas, CriptografiaUtil)
        └── view/                   # Telas gráficas, formulários e painéis da GUI
```

---

## 2. Aplicação dos Pilares de POO

### 2.1. Abstração e Principais Classes

**Principais entidades modeladas:**

* **`Pessoa` e subclasses (`Hospede`, `Funcionario`, `Gerente` em `hotel.model.pessoa`):** representam os atores do sistema com seus dados cadastrais e níveis de permissão.
* **`Acomodacao` e subclasses (`QuartoStandard`, `QuartoPremium`, `SuiteMaster`, `ChaleFamiliar` em `hotel.model.acomodacao`):** representam as unidades habitacionais do hotel, suas capacidades e regras próprias de tarifação.
* **`GerenciadorPessoas`, `GerenciadorAcomodacoes` e `GerenciadorReservas` (em `hotel.controller`):** abstraem as operações de gerenciamento, busca, autenticação e persistência sobre os vetores de objetos.
* **`Reserva` (em `hotel.model.reserva`):** vincula um hóspede a uma acomodação por um período determinado, consolidando o ciclo de hospedagem, check-in/check-out e faturamento.

**Justificativa:** Elementos do domínio com ciclo de vida próprio, identidade única e regras de comportamento distintas (como perfis de acesso ou categorias de quartos) foram modelados como classes. Características descritivas ou estados internos — como número do quarto, capacidade máxima, valor base da diária, status de ocupação e credenciais — foram modelados como atributos privados dentro dessas classes.

```java
package hotel.model.acomodacao;

public class QuartoPremium extends Acomodacao {

    public QuartoPremium(int numero, int capacidadeMaxima, double valorBase) {
        super(numero, capacidadeMaxima, valorBase);
    }

    @Override
    public double calcularValorDiaria() {
        return getValorBase() * 1.10;
    }

    @Override
    public String toString() {
        return "[Quarto Premium] " + super.toString();
    }
}
```

### 2.2. Encapsulamento

* **Onde foi aplicado:** `Acomodacao`, `Pessoa`, `GerenciadorAcomodacoes`, `GerenciadorPessoas`, `ArrayPessoas` e `CriptografiaUtil`.
* **Motivação:** Os atributos críticos foram protegidos com modificador `private` para impedir alterações inconsistentes diretamente pela interface gráfica ou por outras classes. O estado de ocupação de uma acomodação só é alterado por métodos controlados (`reservar` e `liberar`), o armazenamento em vetor de pessoas é encapsulado em `ArrayPessoas`, e as senhas são protegidas por `CriptografiaUtil` antes de serem armazenadas ou comparadas.

```java
package hotel.model.acomodacao;

public abstract class Acomodacao implements Reservavel, Taxavel, Serializable {
    private static final long serialVersionUID = 1L;
    private int numero;
    private int capacidadeMaxima;
    private double valorBase;
    private boolean ocupado;
    private int hospedesAtuais;

    // A alteração do estado de ocupação e hóspedes ocorre apenas via métodos controlados (reservar/liberar),
    // impedindo que a GUI marque um quarto como ocupado sem validar capacidade ou disponibilidade.
    public double calcularValorTotalEstadia(int quantidadeDias) {
        double subtotal = calcularValorDiaria() * quantidadeDias;
        double imposto = calcularImposto(quantidadeDias);
        return subtotal + imposto;
    }
}
```

### 2.3. Herança e Classes Abstratas

**Hierarquia criada:**

* Classe abstrata `Acomodacao` (`hotel.model.acomodacao`) estendida por `QuartoStandard`, `QuartoPremium`, `SuiteMaster` e `ChaleFamiliar`.
* Classe abstrata `Pessoa` (`hotel.model.pessoa`) estendida por `Hospede`, `Funcionario` e `Gerente`.

**Motivação:** Tanto as acomodações quanto os usuários compartilham atributos e métodos estruturais, mas não faz sentido instanciar uma "Acomodação genérica" ou uma "Pessoa genérica". As superclasses abstratas reaproveitam o código comum, evitam duplicação e garantem a relação *"é um"*, enquanto obrigam cada subclasse concreta a implementar suas regras específicas.

```java
// Superclasse abstrata (hotel.model.acomodacao.Acomodacao)
public abstract class Acomodacao implements Reservavel, Taxavel, Serializable {
    // Atributos e métodos comuns reaproveitados por todas as categorias...
    public abstract double calcularValorDiaria();
}

// Exemplo de subclasse concreta (hotel.model.acomodacao.SuiteMaster)
public class SuiteMaster extends Acomodacao {
    private double taxaLuxoSpa;

    @Override
    public double calcularValorDiaria() {
        return getValorBase() + this.taxaLuxoSpa;
    }
}
```

### 2.4. Polimorfismo

* **Cenário de uso:** Durante a listagem de quartos, simulação de tarifas e fechamento da conta no check-out (`GerenciadorReservas.realizarCheckOut`), o sistema percorre e manipula referências genéricas de `Acomodacao` tratando todas as categorias de forma uniforme. Ao chamar `calcularValorDiaria()`, a JVM executa em tempo de execução a regra específica de cada subclasse (Standard cobra apenas o valor base; Premium adiciona 10% de room service; Suíte Master soma a taxa fixa de spa; Chalé Familiar adiciona taxa extra multiplicada pelos hóspedes adicionais), dispensando condicionais `if/else` ou `instanceof`.
* **Classe/Método envolvido:** `Acomodacao.calcularValorDiaria()` invocado dentro de `Acomodacao.calcularValorTotalEstadia(int quantidadeDias)` e no fluxo de fechamento de reserva em `GerenciadorReservas.realizarCheckOut(int idReserva)`.

```java
// Dentro de hotel.model.acomodacao.Acomodacao:
public double calcularValorTotalEstadia(int quantidadeDias) {
    // Executa polimorficamente o cálculo de diária e imposto conforme o tipo real do objeto
    double subtotal = calcularValorDiaria() * quantidadeDias;
    double imposto = calcularImposto(quantidadeDias);
    return subtotal + imposto;
}
```

### 2.5. Interfaces (Contratos)

* **Interface(s) criada(s):** `Reservavel` e `Taxavel` (em `hotel.interfaces`).
* **Motivação:** Desacoplar os contratos de controle de ocupação (`Reservavel`: `reservar`, `liberar` e `isDisponivel`) e de obrigação tributária (`Taxavel`: cálculo de imposto hoteleiro sobre a estadia) da árvore principal de herança, padronizando as assinaturas exigidas pelo módulo de reservas e faturamento.

---

## 3. Tratamento de Exceções

> *Liste as exceções personalizadas criadas para proteger as regras de negócio da aplicação.*

| Nome da Exceção | Quando é lançada (Regra de Negócio) | Onde é tratada (`try/catch`) |
| --- | --- | --- |
| `QuartoOcupadoException` | Ao tentar reservar, alterar reserva ou realizar check-in numa acomodação já ocupada ou com conflito de datas. | Na classe `PainelCheckOut` (métodos `confirmarReserva()`, `alterarReservaSelecionada()` e `executarCheckIn()`), exibindo alerta visual via `JOptionPane`. |
| `CapacidadeExcedidaException` | Ao tentar alocar uma quantidade de hóspedes inválida (menor ou igual a 0) ou superior à capacidade máxima da acomodação. | Na classe `PainelCheckOut` (métodos `confirmarReserva()`, `alterarReservaSelecionada()` e `executarCheckIn()`), exibindo alerta visual via `JOptionPane`. |
| `DataInvalidaException` | Ao tentar registrar ou alterar uma reserva com data de check-out anterior ou igual à data de check-in. | Na classe `PainelCheckOut` (métodos `confirmarReserva()` e `alterarReservaSelecionada()`), exibindo alerta visual via `JOptionPane`. |
| `AutenticacaoException` | Lançada por `GerenciadorPessoas.login()` ao tentar efetuar login com campos vazios ou com usuário/senha incorretos. | Na classe `TelaLogin` (método `autenticar()`), além de validação prévia de campos vazios exibindo alerta via `JOptionPane`. |
| `PessoaNaoEncontradaException` | Lançada por `GerenciadorPessoas` ao buscar ou remover um hóspede ou funcionário por CPF, código ou matrícula inexistente. | Na classe `PainelCheckOut` (método `confirmarReserva()`) e na classe `FormularioCRUD` (`criarPainelPessoas()`, evento de `btnRemover`). |
| `PermissaoNegadaException` | Lançada por `GerenciadorPessoas.removerPorCpf()` ao tentar excluir funcionários sem privilégio de `Gerente`. | Na classe `FormularioCRUD` (`criarPainelPessoas()`, evento de `btnRemover`), que também valida o perfil previamente e exibe alerta via `JOptionPane`. |

---

## 4. Desafios Técnicos e Evolução do Código

Durante o desenvolvimento do sistema, um dos principais desafios técnicos foi manter o desacoplamento entre a camada de regras de negócio (`controller`) e a Interface Gráfica (`view`), além de gerenciar manualmente a integridade dos arrays fixos em memória. Para organizar o acesso aos vetores sem deixar posições `null` intermediárias após exclusões, encapsulamos o controle de coleções em estruturas dedicadas (`ArrayPessoas` em `hotel.util` e o deslocamento de índices em `GerenciadorAcomodacoes`), devolvendo apenas arrays compactos para as tabelas da interface.

Além disso, evoluímos o armazenamento originalmente previsto apenas em memória volátil (RAM) para suportar persistência automática em disco utilizando serialização nativa do Java (`Serializable`), gravando e restaurando os estados dos objetos em arquivos binários (`.dat`) sem perder o polimorfismo das subclasses.

---

## 5. Instruções de Execução

### 5.1. Pré-requisitos e Comandos para Rodar

* **Dependências:** Nenhuma biblioteca externa é necessária (apenas o Java Development Kit — JDK instalado com suporte às APIs padrão `java.io`, `java.security` e Java Swing).

**Passo a passo para executar:**

1. Clonar o repositório e acessar a pasta raiz do projeto (`HotelPOO`).
2. Compilar todos os pacotes do código-fonte:

```bash
javac -d out src/hotel/exception/*.java src/hotel/interfaces/*.java src/hotel/model/acomodacao/*.java src/hotel/model/pessoa/*.java src/hotel/model/reserva/*.java src/hotel/util/*.java src/hotel/controller/*.java src/hotel/view/*.java src/hotel/main/Main.java
```

3. Executar a classe principal no pacote `hotel.main`:

```bash
java -cp out hotel.main.Main
```

### 5.2. Roteiro para Validação (Passo a Passo)

**Fluxo Principal (Sucesso):**

1. Iniciar o sistema executando `hotel.main.Main` e realizar login com credenciais de Gerente (ex.: usuário `admin` e senha `1234` na primeira execução).
2. Acessar a área de **Acomodações**: visualizar ou cadastrar quartos de diferentes categorias (`Standard`, `Premium`, `Suíte Master`, `Chalé Familiar`) e testar o reajuste de valor base exclusivo do Gerente.
3. Acessar a área de **Reservas, Check-in & Check-out**: selecionar um hóspede e uma acomodação disponível dentro do limite de capacidade, confirmar a reserva e efetivar o check-in verificando a mudança de status para **Ocupado**.
4. Realizar o **Check-out**: verificar o cálculo polimórfico do valor total (diária específica da categoria + taxas extras + impostos) e a liberação automática da acomodação.

**Fluxo de Exceção (Erro esperado):**

1. Tentar realizar reserva ou check-in em uma acomodação já ocupada ou com conflito de datas e verificar se `QuartoOcupadoException` é capturada e exibida em uma caixa de diálogo de erro sem encerrar o programa.
2. Tentar registrar hospedagem com número de hóspedes acima da capacidade máxima do quarto e verificar a captura e exibição amigável de `CapacidadeExcedidaException`.