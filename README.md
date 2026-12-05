# 🏨 Hotel - Sistema Avançado de Gestão Hoteleira e Tarifação

O **Hotel** é um sistema desktop em Java GUI voltado para a administração de estabelecimentos hoteleiros e resorts.
O objetivo da aplicação é unificar a gestão de usuários, o controle de disponibilidade de acomodações, o fluxo de reservas e o faturamento dinâmico de check-out em uma única plataforma visual.

---

## 🎯 Principais Funcionalidades &amp; Arquitetura

* **Gerenciamento de Usuários (RF01):**
Estrutura de usuários baseada na classe abstrata `Pessoa` com herança para `Hospede`, `Funcionario` e `Gerente`, oferecendo CRUD completo em vetor de objetos e controle de acesso restrito ao perfil de gerente.

* **Acomodações e Tarifação Dinâmica (RF02):**
Hierarquia de acomodações (`QuartoStandard`, `QuartoPremium`, `SuiteMaster` e `ChaleFamiliar`) utilizando polimorfismo para o cálculo de diárias, taxas de serviço, diárias adicionais e contratos via interfaces `Reservavel` e `Taxavel`.

* **Fluxo de Reservas & Check-in/Check-out (RF03):**
Controle completo do ciclo de reservas em vetor com validação de disponibilidade por período, efetivação de check-in/check-out e faturamento consolidado.

* **Interface Gráfica (GUI) (RF04):**
Telas e formulários interativos em Java para operações da recepção e gerência.


## 🛠️ Tecnologias & Conceitos de POO
* **Linguagem:** Java (JDK 17+)
* **Interface Gráfica:** Java Swing
* **Conceitos Orientados a Objetos:** Classes Abstratas, Herança, Polimorfismo, Encapsulamento, Interfaces, Tratamento de Exceções Customizadas e Vetores de Objetos em memória.


## 👥 Equipe de Desenvolvimento (UFC - 2026.2)
* **Arthur de Araujo Custódio** (Líder) — Módulo RF01 (Usuários, Autenticação e Estrutura de Dados)
* **Mateus Araujo de Lima** — Módulo RF02 (Acomodações, Interfaces e Regras Financeiras)
* **Eduardo Melo de Lima** — Módulo RF03 & RF04 (Fluxo de Reservas e Interface Gráfica GUI)

**Orientador:** Prof. Fernando Antonio Mota Trinta

**Instituição:** Universidade Federal do Ceará (UFC)
