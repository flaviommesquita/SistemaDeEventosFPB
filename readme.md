# 📌 Sistema de Eventos

### Disciplina: **Programação de Soluções Computacionais**

### Aluno: **Flávio Mesquita Marinho**

### RA: **1362523232**

---

## 📖 Sobre o Projeto

Este projeto consiste em um **Sistema de Gerenciamento de Eventos via Console**, desenvolvido em **Java**, utilizando:

* Persistência de dados com **SQLite**
* Arquitetura **MVC**
* Controllers para manipulação da lógica
* Views para interação com o usuário (console)
* Banco de dados criado automaticamente na inicialização
* O diagrama de classe está tanto como pdf como uma imagem png

O sistema permite **cadastrar usuários**, **criar eventos**, **listar eventos**, **confirmar participação** e gerenciar toda a interação via terminal.

O objetivo do trabalho é demonstrar:

* Organização de código
* Aplicação prática de classes, objetos e bancos de dados
* Uso de JDBC para persistência
* Boas práticas de organização em Java

---

## 🎯 Funcionalidades Principais

### 👤 Usuários

* Cadastro de usuário (nome, e-mail e telefone)
* Persistência automática no banco
* Busca por e-mail

### 📅 Eventos

* Cadastro de evento com:

  * Nome
  * Endereço
  * Categoria
  * Data/Hora de início
  * Duração (minutos)
  * Descrição
  * E-mail do criador
* Listagem de todos os eventos

### ✔ Participações

* Usuário confirma presença em um evento
* Registro salvo na tabela *participations*
* Impede duplicidade de confirmação

### 💾 Banco de Dados

Criado automaticamente com as tabelas:

* **users**
* **events**
* **participations**

---

## 🧱 Arquitetura do Projeto (MVC)

```
src/eventos
 ├── controllers
 │     ├── DBHelper.java        → Conexão e criação das tabelas
 │     ├── UserController.java  → Gerencia usuários
 │     └── EventController.java → Gerencia eventos e participações
 │
 ├── models
 │     ├── User.java            → Modelo de usuário
 │     └── Event.java           → Modelo de evento
 │
 ├── views
 │     └── ConsoleView.java     → Interface via console
 │
 └── Main.java                  → Ponto de entrada do sistema
```

---

## 🗂️ Diagrama de Classes (Texto para README)

### **`User`**

```
+ id: int
+ name: String
+ email: String
+ phone: String
```

### **`Event`**

```
+ id: int
+ name: String
+ address: String
+ category: String
+ start: LocalDateTime
+ durationMinutes: int
+ description: String
+ creatorEmail: String
```

### **`DBHelper`**

```
- dbUrl: String
- conn: Connection

+ DBHelper(path: String)
+ initialize()
+ getConnection(): Connection
+ close()
```

### **`UserController`**

```
- db: DBHelper

+ createUser(name, email, phone)
+ findByEmail(email): User
+ listUsers(): List<User>
```

### **`EventController`**

```
- db: DBHelper
- userController: UserController

+ createEvent(...)
+ listEvents(): List<Event>
+ confirmParticipation(userEmail, eventId)
```

### **`ConsoleView`**

```
- userController: UserController
- eventController: EventController
- scanner: Scanner

+ start()
+ menu()
+ menus de usuários e eventos
```

### **`Main`**

```
+ main(args)
```

---

## 🧠 Explicação Geral do Funcionamento

1. **A aplicação inicia** chamando o `Main`.
2. O `DBHelper` é carregado:

   * cria a pasta `/data` se não existir
   * cria as tabelas automaticamente (se necessário)
3. Controllers são instanciados.
4. A `ConsoleView` inicia o menu principal.
5. O usuário pode:

   * Cadastrar pessoas
   * Criar eventos
   * Confirmar presença
   * Listar eventos e participantes
6. Todas as informações são persistidas em `data/events.db`.

---

## ▶ Como Executar o Projeto

### **Requisitos**

* Java 17+
* Biblioteca SQLite JDBC (exemplo: `sqlite-jdbc-3.51.0.0.jar`)
* VSCode, IntelliJ ou terminal

### **Executar via terminal**

```sh
javac -cp ".;lib/sqlite-jdbc-3.51.0.0.jar" src/eventos/**/*.java
java  -cp ".;lib/sqlite-jdbc-3.51.0.0.jar" src.eventos.Main
```

---

## 💡 Objetivo Didático

Este projeto demonstra:

* Manipulação de banco de dados com JDBC
* Organização de código com múltiplas classes
* Como estruturar um sistema real seguindo MVC
* Criação de um sistema completo de CRUD
* Uso de relacionamentos (1:N, N:N) entre tabelas
* Programação orientada a objetos aplicada ao mundo real

---

## 📌 Conclusão

O sistema desenvolvido cumpre todos os requisitos da disciplina e demonstra:

* Entendimento de lógica de programação
* Estruturação de projetos em Java
* Uso de banco de dados e persistência
* Pensamento crítico para resolver problemas reais

Se quiser, posso gerar também:
✅ slides para apresentação
✅ script de fala para apresentação oral
✅ versão do README em inglês
✅ diagrama UML em imagem

Só pedir!
