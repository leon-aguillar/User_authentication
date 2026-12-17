<div align="center">

<img src="docs/icone.svg" alt="Ícone do aplicativo: um usuário dentro de um escudo" width="120">

# User Authentication · Cadastro e login seguros para Android

Cadastro com **validação matemática de CPF**, senhas protegidas com **BCrypt** e sessão que continua ativa ao reabrir o aplicativo.<br>
Feito em **Java**, com arquitetura **MVVM**, banco local **Room** e testes automatizados.

![Java](https://img.shields.io/badge/Java-11-ED8B00?logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Material Design 3](https://img.shields.io/badge/Material%20Design-3-757575?logo=materialdesign&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?logo=sqlite&logoColor=white)
![BCrypt](https://img.shields.io/badge/Senhas-BCrypt-8AB4F8)
[![Testes](https://github.com/leon-aguillar/User_authentication/actions/workflows/android.yml/badge.svg)](https://github.com/leon-aguillar/User_authentication/actions/workflows/android.yml)

</div>

Este projeto começou como um validador de CPF em uma única tela e cresceu até virar um fluxo completo de autenticação. A ideia foi resolver bem um problema que parece simples: **receber os dados de uma pessoa, conferir se fazem sentido e guardá-los com segurança**. Este README mostra como o aplicativo funciona por dentro, com atenção especial ao [cálculo do CPF](#como-funciona-a-validação-do-cpf) e ao [hash das senhas](#como-funciona-o-hash-da-senha).

---

## Baixe e teste

Para usar o aplicativo não é preciso compilar nada. Basta um celular com **Android 7.0 ou superior**:

### [⬇️ Baixar o APK](https://github.com/leon-aguillar/User_authentication/releases/latest/download/UserAuthentication.apk)

1. Abra o link no celular e baixe o arquivo `UserAuthentication.apk`.
2. Toque no arquivo. Se o Android pedir, permita a instalação de aplicativos dessa origem.
3. Abra o **User Authentication** e crie uma conta.

Prefere compilar? Com o Android SDK instalado e um celular conectado:

```bash
git clone https://github.com/leon-aguillar/User_authentication.git
cd User_authentication
./gradlew installDebug
```

### Dados para testar

| Campo | Valor | Observação |
|---|---|---|
| **CPF** | `52998224725` ou `11144477735` | Números fictícios, muito usados em exemplos. Passam no cálculo. |
| **Email** | `teste@email.com` | Qualquer endereço com formato válido. |
| **Senha** | `abcd1234` | No mínimo 8 caracteres, com letras e números. |

Não é preciso usar dados reais: tudo fica **apenas no seu aparelho**, e o aplicativo não acessa a internet.

---

## Resumo do que foi entregue

| Área | Como foi feito |
|---|---|
| **Cadastro** | CPF, email e senha validados antes de salvar, com o erro exibido embaixo do campo certo. Email e CPF não se repetem. |
| **Login** | Busca pelo email e conferência da senha pelo hash. A mensagem de erro não revela quais emails têm conta. |
| **Sessão** | O usuário continua conectado ao fechar o aplicativo. Somente o número da conta é guardado, nunca a senha. |
| **Tela principal** | Exibe o email e o CPF parcialmente oculto, com menu lateral. |
| **Configurações** | Tema claro ou escuro, com a escolha salva. |
| **Segurança** | Hash BCrypt com salt, consultas com parâmetros e dados fora do backup do Google. |
| **Arquitetura** | MVVM com repositório. As telas não conhecem o banco, e o banco nunca trava a tela. |
| **Qualidade** | 48 testes unitários e 1 teste de migração do banco, executados no GitHub Actions. |

### Navegação entre as telas

```mermaid
flowchart LR
    A(["Abrir o aplicativo"]) --> S{"Há sessão<br/>ativa?"}
    S -- "Não" --> W["Tela inicial"]
    S -- "Sim" --> H["Tela principal"]
    W --> R["Cadastro"]
    W --> L["Login"]
    R -- "dados válidos" --> H
    L -- "senha correta" --> H
    H --> M["Menu lateral"]
    M --> C["Configurações"]
    M -- "Sair" --> W

    classDef tela fill:#8AB4F8,stroke:#121212,color:#121212
    classDef decisao fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    class W,R,L,H,M,C tela
    class A,S decisao
```

---

## Como funciona a validação do CPF

Um CPF não é um número qualquer. Ele tem 11 números, mas só os **9 primeiros** identificam a pessoa. Os **2 últimos são dígitos verificadores**: o resultado de uma conta feita com os anteriores. Quem refaz a conta descobre se o número foi digitado errado, sem internet e sem consultar nenhum serviço.

```mermaid
flowchart LR
    N["<b>529 982 247</b><br/>9 números de base"] --> D1["<b>2</b><br/>1º dígito verificador"]
    N --> D2["<b>5</b><br/>2º dígito verificador"]
    D1 -- "também entra na conta" --> D2

    classDef base fill:#8AB4F8,stroke:#121212,color:#121212
    classDef digito fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    class N base
    class D1,D2 digito
```

### O algoritmo

```mermaid
flowchart TD
    I(["CPF digitado"]) --> T{"São exatamente<br/>11 números?"}
    T -- "Não" --> X["CPF inválido"]
    T -- "Sim" --> G{"Todos os números<br/>são iguais?"}
    G -- "Sim" --> X
    G -- "Não" --> P1["Calcula o 1º dígito<br/>9 números, pesos 10 a 2"]
    P1 --> P2["Calcula o 2º dígito<br/>10 números, pesos 11 a 2"]
    P2 --> C{"Os dois dígitos<br/>conferem?"}
    C -- "Não" --> X
    C -- "Sim" --> V["CPF válido"]

    classDef passo fill:#8AB4F8,stroke:#121212,color:#121212
    classDef decisao fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    classDef ok fill:#A8DAB5,stroke:#121212,color:#121212
    classDef erro fill:#F6AEA9,stroke:#121212,color:#121212
    class P1,P2 passo
    class I,T,G,C decisao
    class V ok
    class X erro
```

Cada dígito sai da mesma receita:

1. Multiplique cada número pelo seu peso e some tudo.
2. Divida a soma por 11 e guarde o **resto**.
3. O dígito é **11 menos o resto**. Se der 10 ou 11, o dígito é **0**.

### Exemplo completo: 529.982.247-25

**Primeiro dígito**, com pesos de 10 a 2:

| Número | 5 | 2 | 9 | 9 | 8 | 2 | 2 | 4 | 7 | Soma |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| **Peso** | 10 | 9 | 8 | 7 | 6 | 5 | 4 | 3 | 2 | |
| **Resultado** | 50 | 18 | 72 | 63 | 48 | 10 | 8 | 12 | 14 | **295** |

`295 ÷ 11` deixa resto `9`, e `11 − 9 =` **2** ✅

**Segundo dígito**, com pesos de 11 a 2 e já incluindo o 2 que acabou de ser calculado:

| Número | 5 | 2 | 9 | 9 | 8 | 2 | 2 | 4 | 7 | 2 | Soma |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| **Peso** | 11 | 10 | 9 | 8 | 7 | 6 | 5 | 4 | 3 | 2 | |
| **Resultado** | 55 | 20 | 81 | 72 | 56 | 12 | 10 | 16 | 21 | 4 | **347** |

`347 ÷ 11` deixa resto `6`, e `11 − 6 =` **5** ✅

Os dígitos calculados são `2` e `5`, iguais aos do CPF informado. O número é válido.

### No código

Como a receita é a mesma nos dois casos, um único método resolve. Só muda a quantidade de números usada:

```java
private static int calculateDigit(String cpf, int length) {

    int sum = 0;

    for (int i = 0; i < length; i++) {
        int number = Character.getNumericValue(cpf.charAt(i));
        sum += number * (length + 1 - i);
    }

    int digit = 11 - (sum % 11);

    // Resultado 10 ou 11 vira 0
    return digit > 9 ? 0 : digit;
}
```

**Por que recusar números repetidos?** Sequências como `111.111.111-11` passam no cálculo por coincidência matemática, mas não são CPFs reais. Por isso são barradas antes da conta.

**O que a validação não faz:** ela confirma que o número é bem formado, e não que ele pertence a alguém. Essa segunda resposta depende da Receita Federal.

O código completo está em [`CpfValidator.java`](app/src/main/java/com/leonaguillar/userauth/validation/CpfValidator.java), com 7 testes em [`CpfValidatorTest.java`](app/src/test/java/com/leonaguillar/userauth/validation/CpfValidatorTest.java).

---

## Como funciona o hash da senha

Guardar a senha como ela foi digitada é o erro mais grave que um sistema de login pode cometer: quem abrir o banco vê tudo. Aqui a senha **nunca é salva**. O que fica guardado é o **hash**, um código calculado a partir dela.

A diferença para a criptografia está na volta. O que foi criptografado pode ser aberto com uma chave. O hash **não tem volta**: não existe chave, nem para o próprio aplicativo.

```mermaid
flowchart LR
    S["Senha<br/><b>abcd1234</b>"] --> B["BCrypt<br/>custo 12"]
    R["Salt aleatório<br/>16 bytes"] --> B
    B --> H["Hash<br/><b>$2a$12$cbjR42fx...</b>"]
    H --> D[("Banco<br/>de dados")]
    H -. "não há caminho de volta" .-x S

    classDef dado fill:#8AB4F8,stroke:#121212,color:#121212
    classDef motor fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    class S,R,H dado
    class B,D motor
```

### O que existe dentro de um hash

Este é um hash real, gerado pelo código deste projeto para a senha `abcd1234`. São 60 caracteres, divididos em quatro partes:

```mermaid
flowchart LR
    V["<b>$2a$</b><br/>versão do BCrypt"] --- C["<b>12$</b><br/>custo do cálculo"] --- S["<b>cbjR42fxoWn6IGqpLxDx0e</b><br/>salt, com 22 caracteres"] --- H["<b>pH1pnLX1ihjYtex.cXZ4K2KwdCJjK8.</b><br/>resultado, com 31 caracteres"]

    classDef claro fill:#8AB4F8,stroke:#121212,color:#121212
    classDef escuro fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    class V,S claro
    class C,H escuro
```

### Salt: senhas iguais, hashes diferentes

O **salt** é um valor aleatório sorteado para cada conta e misturado à senha antes do cálculo. Veja a mesma senha processada duas vezes:

| Senha | Hash gerado |
|---|---|
| `abcd1234` | `$2a$12$cbjR42fxoWn6IGqpLxDx0epH1pnLX1ihjYtex.cXZ4K2KwdCJjK8.` |
| `abcd1234` | `$2a$12$1KePalur9ZQJZ.troQOMIufWP25W6t8.T1NT3Jlg4r2Jxflj7NUIy` |

Assim, ninguém descobre que duas pessoas usam a mesma senha, e tabelas prontas com hashes de senhas comuns deixam de funcionar. O salt não é segredo. Ele fica dentro do próprio hash porque é necessário na hora de conferir.

### Custo: lento de propósito

Um login demora uma fração de segundo, e ninguém percebe. Para quem tenta adivinhar milhões de senhas, essa fração vira anos. O **custo** controla essa demora, e **cada ponto a mais dobra o trabalho**:

| Custo | Repetições | Tempo aproximado por tentativa |
|:-:|:-:|:-:|
| 4 | 16 | 1 ms |
| 8 | 256 | 15 ms |
| **12** (usado aqui) | **4.096** | **240 ms** |

<sub>Tempos medidos em um computador, apenas para comparação. Em um celular os valores mudam, mas a proporção é a mesma.</sub>

### Como conferir uma senha que não foi guardada

O aplicativo não desfaz o hash. Ele **repete o cálculo** com a senha digitada, usando o mesmo salt e o mesmo custo, e compara os resultados:

```mermaid
flowchart TD
    E(["Senha digitada no login"]) --> R["Repete o BCrypt"]
    G[("Hash guardado")] --> X["Extrai o salt e o custo"]
    X --> R
    R --> N["Novo hash"]
    N --> C{"É igual ao<br/>hash guardado?"}
    G --> C
    C -- "Sim" --> OK["Acesso liberado"]
    C -- "Não" --> NO["Email ou senha incorretos"]

    classDef passo fill:#8AB4F8,stroke:#121212,color:#121212
    classDef decisao fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    classDef ok fill:#A8DAB5,stroke:#121212,color:#121212
    classDef erro fill:#F6AEA9,stroke:#121212,color:#121212
    class X,R,N passo
    class E,G,C decisao
    class OK ok
    class NO erro
```

**Um detalhe do algoritmo:** o BCrypt considera no máximo 72 bytes. Para que nenhuma parte de uma senha longa seja ignorada, senhas com 72 bytes ou mais passam antes por SHA-512.

O código está em [`PasswordHasher.java`](app/src/main/java/com/leonaguillar/userauth/security/PasswordHasher.java), com 5 testes em [`PasswordHasherTest.java`](app/src/test/java/com/leonaguillar/userauth/security/PasswordHasherTest.java).

---

## Arquitetura

O projeto segue o padrão **MVVM** (Model, View, ViewModel). Cada camada tem uma responsabilidade e só conversa com a vizinha:

```mermaid
flowchart TB
    subgraph view["View · telas"]
        A["Activity + XML<br/>mostra dados e recebe toques"]
    end
    subgraph viewmodel["ViewModel · decisões"]
        VM["LoginViewModel<br/>RegisterViewModel<br/>HomeViewModel"]
        VAL["Validadores<br/>CPF, email e senha"]
    end
    subgraph model["Model · dados"]
        REP["UserRepository<br/>ponto único de acesso"]
        HASH["PasswordHasher<br/>BCrypt"]
        DAO["UserDao<br/>Room"]
        SES["SessionStorage<br/>preferências"]
    end
    DB[("user_auth.db<br/>SQLite")]

    A -- "ação do usuário" --> VM
    VM -. "LiveData" .-> A
    VM --> VAL
    VM --> REP
    REP -. "callback" .-> VM
    REP --> HASH
    REP --> DAO
    REP --> SES
    DAO --> DB

    classDef claro fill:#8AB4F8,stroke:#121212,color:#121212
    classDef escuro fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    class A,REP,DAO claro
    class VM,VAL,HASH,SES,DB escuro
    style view fill:transparent,stroke:#8AB4F8
    style viewmodel fill:transparent,stroke:#8AB4F8
    style model fill:transparent,stroke:#8AB4F8
```

Na prática, isso traz três ganhos: a regra pode ser testada **sem celular**, girar a tela **não perde** o que estava em andamento, e trocar o banco não exige mexer nas telas.

### Arquitetura de pastas

```mermaid
flowchart LR
    ROOT["com.leonaguillar.userauth"] --> DATA["data"]
    ROOT --> SEC["security"]
    ROOT --> VALI["validation"]
    ROOT --> UI["ui"]

    DATA --> LOCAL["local<br/>banco Room"]
    DATA --> REPO["repository<br/>acesso aos dados"]
    DATA --> SESS["session<br/>usuário conectado"]
    DATA --> SETT["settings<br/>tema salvo"]

    UI --> COMMON["common<br/>código compartilhado"]
    UI --> WEL["welcome<br/>tela inicial"]
    UI --> REG["register<br/>cadastro"]
    UI --> LOG["login<br/>entrada na conta"]
    UI --> HOM["home<br/>tela principal"]
    UI --> CFG["settings<br/>configurações"]

    classDef raiz fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    classDef camada fill:#8AB4F8,stroke:#121212,color:#121212
    classDef folha fill:#FAF9F6,stroke:#8AB4F8,color:#121212
    class ROOT raiz
    class DATA,SEC,VALI,UI camada
    class LOCAL,REPO,SESS,SETT,COMMON,WEL,REG,LOG,HOM,CFG folha
```

```text
.
├── app/
│   ├── schemas/                  # estrutura de cada versão do banco
│   └── src/
│       ├── main/
│       │   ├── java/com/leonaguillar/userauth/
│       │   │   ├── data/
│       │   │   │   ├── local/        # tabela, consultas e migração (Room)
│       │   │   │   ├── repository/   # regras de cadastro, login e sessão
│       │   │   │   ├── session/      # lembra quem está conectado
│       │   │   │   └── settings/     # lembra o tema escolhido
│       │   │   ├── security/         # hash de senha (BCrypt)
│       │   │   ├── validation/       # CPF, email e senha
│       │   │   └── ui/               # uma pasta por tela
│       │   └── res/                  # layouts, textos, cores e ícones
│       ├── test/                 # 48 testes unitários
│       └── androidTest/          # teste de migração, em um Android real
├── docs/                         # ícone usado neste README
├── gradle/libs.versions.toml     # versões de todas as dependências
└── .github/workflows/            # testes automáticos e publicação do APK
```

### Diagrama de classes: regras e dados

```mermaid
%%{init: {'themeVariables': {'primaryColor': '#8AB4F8', 'mainBkg': '#8AB4F8', 'primaryBorderColor': '#121212', 'nodeBorder': '#121212', 'classText': '#121212', 'primaryTextColor': '#121212'}}}%%
classDiagram
    direction LR

    class UserRepository {
        -UserDao userDao
        -PasswordHasher passwordHasher
        -SessionStorage sessionStorage
        +register(cpf, email, password, callback) void
        +login(email, password, callback) void
        +isLoggedIn() boolean
        +getLoggedInUser(callback) void
        +logout() void
    }
    class RepositoryCallback~T~ {
        <<interface>>
        +onSuccess(T result) void
        +onError(Exception exception) void
    }
    class RegisterResult {
        <<enumeration>>
        SUCCESS
        EMAIL_ALREADY_USED
        CPF_ALREADY_USED
    }
    class PasswordHasher {
        -int cost
        +hash(String password) String
        +verify(String password, String passwordHash) boolean
    }
    class SessionStorage {
        <<interface>>
        +getUserId() int
        +saveUserId(int userId) void
        +clear() void
    }
    class PreferencesSessionStorage {
        -SharedPreferences preferences
    }
    class UserDao {
        <<interface>>
        +findByEmail(String email) User
        +findById(int id) User
        +existsByEmail(String email) boolean
        +existsByCpf(String cpf) boolean
        +insert(User user) long
    }

    UserRepository --> UserDao : consulta
    UserRepository --> PasswordHasher : protege a senha
    UserRepository --> SessionStorage : guarda a sessão
    UserRepository ..> RepositoryCallback : responde por
    UserRepository ..> RegisterResult : devolve
    PreferencesSessionStorage ..|> SessionStorage
```

### Diagrama de classes: telas e ViewModels

```mermaid
%%{init: {'themeVariables': {'primaryColor': '#8AB4F8', 'mainBkg': '#8AB4F8', 'primaryBorderColor': '#121212', 'nodeBorder': '#121212', 'classText': '#121212', 'primaryTextColor': '#121212'}}}%%
classDiagram
    direction TB

    class AuthActivity {
        <<abstract>>
        #observe(viewModel, submitButton, fields) void
        #observeError(field, editText, error, clearError) void
    }
    class AuthViewModel {
        <<abstract>>
        +isLoading() LiveData
        +getMessage() LiveData
        +getEmailError() LiveData
        +getPasswordError() LiveData
        #validateEmail(String email) Integer
    }
    class LoginActivity
    class RegisterActivity
    class HomeActivity
    class LoginViewModel {
        +login(String email, String password) void
    }
    class RegisterViewModel {
        +getCpfError() LiveData
        +register(String cpf, String email, String password) void
    }
    class HomeViewModel {
        +getEmail() LiveData
        +getMaskedCpf() LiveData
        +logout() void
    }
    class UserRepository

    AuthActivity <|-- LoginActivity
    AuthActivity <|-- RegisterActivity
    AuthViewModel <|-- LoginViewModel
    AuthViewModel <|-- RegisterViewModel
    LoginActivity --> LoginViewModel
    RegisterActivity --> RegisterViewModel
    HomeActivity --> HomeViewModel
    LoginViewModel --> UserRepository
    RegisterViewModel --> UserRepository
    HomeViewModel --> UserRepository
```

---

## Banco de dados

O banco é um SQLite local, acessado pelo **Room**. O Room transforma a classe `User` na tabela `users` e confere as consultas SQL já na compilação.

### Diagrama UML da persistência

```mermaid
%%{init: {'themeVariables': {'primaryColor': '#8AB4F8', 'mainBkg': '#8AB4F8', 'primaryBorderColor': '#121212', 'nodeBorder': '#121212', 'classText': '#121212', 'primaryTextColor': '#121212'}}}%%
classDiagram
    direction LR

    class AppDatabase {
        <<Database, versão 2>>
        -AppDatabase instance$
        +getInstance(Context context)$ AppDatabase
        +userDao() UserDao
    }
    class UserDao {
        <<Dao>>
        +findByEmail(String email) User
        +findById(int id) User
        +existsByEmail(String email) boolean
        +existsByCpf(String cpf) boolean
        +insert(User user) long
    }
    class User {
        <<Entity, tabela users>>
        +int id
        +String email
        +String cpf
        +String passwordHash
    }
    class HashPasswordsMigration {
        <<Migration, versão 1 para 2>>
        +migrate(SupportSQLiteDatabase database) void
    }

    AppDatabase *-- UserDao : fornece
    AppDatabase "1" o-- "0..*" User : armazena
    UserDao ..> User : lê e grava
    AppDatabase ..> HashPasswordsMigration : atualiza com
```

### Modelo de dados

A tabela `users` fica no banco. A sessão e o tema ficam nas preferências do aplicativo, e a sessão aponta para o usuário conectado.

```mermaid
erDiagram
    users ||--o| session : "está conectado em"

    users {
        INTEGER id PK "gerado automaticamente"
        TEXT email UK "minúsculas, obrigatório"
        TEXT cpf UK "11 números, obrigatório"
        TEXT password_hash "BCrypt, 60 caracteres"
    }
    session {
        int user_id FK "somente o número da conta"
    }
    settings {
        int night_mode "claro, escuro ou igual ao celular"
    }
```

Os índices únicos em `email` e `cpf` são a garantia final contra repetição: mesmo que uma regra falhe no código, o banco recusa.

### Migração das senhas antigas

A primeira versão do projeto guardava a senha em texto puro. Corrigir só os cadastros novos deixaria os antigos expostos. A migração converte as contas existentes, sem exigir que ninguém troque a senha:

```mermaid
flowchart TD
    V1[("Versão 1<br/>senha em texto puro")] --> N["Cria a tabela nova<br/>com email e CPF únicos"]
    N --> L["Lê as contas,<br/>começando pela mais nova"]
    L --> H["Troca cada senha<br/>pelo hash BCrypt"]
    H --> I{"Email ou CPF<br/>já copiado?"}
    I -- "Sim" --> J["Ignora a conta repetida"]
    I -- "Não" --> K["Copia a conta"]
    J --> D["Apaga a tabela antiga"]
    K --> D
    D --> V2[("Versão 2<br/>somente hashes")]

    classDef passo fill:#8AB4F8,stroke:#121212,color:#121212
    classDef banco fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    class N,L,H,J,K,D passo
    class V1,V2,I banco
```

---

## Fluxos principais

### Cadastro

```mermaid
%%{init: {'themeVariables': {'actorBkg': '#8AB4F8', 'actorBorder': '#121212', 'actorTextColor': '#121212', 'noteBkgColor': '#121212', 'noteTextColor': '#FAF9F6', 'noteBorderColor': '#8AB4F8'}}}%%
sequenceDiagram
    participant U as Usuário
    participant T as RegisterActivity
    participant V as RegisterViewModel
    participant R as UserRepository
    participant B as Banco

    U->>T: preenche e toca em Cadastrar
    T->>V: register(cpf, email, senha)
    V->>V: valida os três campos
    alt algum campo inválido
        V-->>T: erro de cada campo
        T-->>U: mensagem embaixo do campo
    else tudo válido
        V->>R: register(...)
        Note over R,B: em segundo plano, sem travar a tela
        R->>B: email ou CPF já existe?
        alt já existe
            R-->>V: EMAIL_ALREADY_USED ou CPF_ALREADY_USED
            V-->>T: erro no campo repetido
        else dados novos
            R->>R: calcula o hash da senha
            R->>B: grava o usuário
            R->>R: inicia a sessão
            R-->>V: SUCCESS
            V-->>T: abre a tela principal
        end
    end
```

### Login

```mermaid
%%{init: {'themeVariables': {'actorBkg': '#8AB4F8', 'actorBorder': '#121212', 'actorTextColor': '#121212', 'noteBkgColor': '#121212', 'noteTextColor': '#FAF9F6', 'noteBorderColor': '#8AB4F8'}}}%%
sequenceDiagram
    participant U as Usuário
    participant T as LoginActivity
    participant V as LoginViewModel
    participant R as UserRepository
    participant P as PasswordHasher

    U->>T: informa email e senha
    T->>V: login(email, senha)
    V->>R: login(...)
    R->>R: busca a conta pelo email
    opt a conta existe
        R->>P: verify(senha, hash guardado)
        P-->>R: confere ou não confere
    end
    alt a senha confere
        R->>R: inicia a sessão
        R-->>V: usuário
        V-->>T: abre a tela principal
    else senha errada ou conta inexistente
        R-->>V: nenhum usuário
        V-->>T: "Email ou senha incorretos."
    end
```

### Ciclo da sessão

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Desconectado
    Desconectado --> Conectado : cadastro ou login
    Conectado --> Conectado : fechar e abrir o aplicativo
    Conectado --> Desconectado : sair
    Conectado --> Desconectado : conta não encontrada

    classDef claro fill:#8AB4F8,stroke:#121212,color:#121212
    classDef escuro fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    class Conectado claro
    class Desconectado escuro
```

---

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 11 |
| Interface | XML · Material Design 3 · ConstraintLayout · ViewBinding |
| Estado das telas | ViewModel · LiveData |
| Banco de dados | Room 2.8 sobre SQLite |
| Segurança | BCrypt ([`at.favre.lib:bcrypt`](https://github.com/patrickfav/bcrypt)) |
| Testes | JUnit 4 · AndroidX Test · Room Testing |
| Compilação | Gradle 8.13 com catálogo de versões · GitHub Actions |
| Compatibilidade | Android 7.0 (API 24) até Android 16 (API 36) |

---

## Testes

```bash
./gradlew testDebugUnitTest            # testes unitários, não precisa de celular
./gradlew connectedDebugAndroidTest    # teste de migração, precisa de um Android conectado
```

> Use um emulador ou um aparelho de testes no segundo comando. Ele pode desinstalar o aplicativo ao terminar, o que apaga as contas cadastradas.

| O que é testado | Testes | Exemplos |
|---|:-:|---|
| CPF | 7 | dígito errado, números repetidos, letras, campo vazio |
| Email | 6 | pontos seguidos, espaços, extensões longas |
| Senha | 6 | curta, só letras, só números |
| Hash | 5 | salt diferente a cada vez, senha errada, senha muito longa |
| Repositório | 9 | email repetido, maiúsculas e minúsculas, sessão, falha no banco |
| ViewModels | 15 | erro no campo certo, carregamento, logout, nova tentativa |
| Migração do banco | 1 | senhas convertidas e contas preservadas |

Os testes unitários trocam o banco e as preferências por versões falsas em memória. Por isso rodam em segundos, sem emulador.

### Automação

Cada envio ao GitHub passa pelos testes. Quando uma versão é marcada com uma tag, o APK é compilado e publicado automaticamente:

```mermaid
flowchart LR
    P(["Envio ao GitHub"]) --> U["Testes unitários"]
    P --> M["Teste de migração<br/>em um emulador"]
    U --> B["Compila o APK"]
    M --> T
    B --> T{"É uma tag<br/>de versão?"}
    T -- "Sim" --> R["Publica o APK<br/>em Releases"]
    T -- "Não" --> F(["Fim"])

    classDef passo fill:#8AB4F8,stroke:#121212,color:#121212
    classDef decisao fill:#121212,stroke:#8AB4F8,color:#FAF9F6
    class U,M,B,R passo
    class P,T,F decisao
```

---

## Compilando o projeto

| O que precisa | Como conferir |
|---|---|
| Git | `git --version` |
| Android Studio recente, compatível com o Android Gradle Plugin 8.11 | Menu **Help > About** |
| Android SDK 36 | O Android Studio oferece a instalação ao abrir o projeto |
| Celular com depuração USB ou um emulador | Aparece na lista de aparelhos do Android Studio |

1. Clone o repositório e abra a pasta no Android Studio.
2. Aguarde a sincronização do Gradle, que baixa todas as dependências.
3. Escolha o aparelho e clique em **Run**.

Nenhuma chave, senha ou arquivo de configuração é necessário.

---

## Decisões técnicas

| Decisão | Por quê | Custo ou alternativa |
|---|---|---|
| **BCrypt** para as senhas | Tem salt próprio e custo ajustável, e é amplamente conhecido e testado. | Argon2 é mais moderno, mas exige código nativo no Android. |
| **Custo 12** | Boa proteção com uma espera que o usuário quase não nota. | Cada ponto a mais dobraria o tempo de login. |
| **MVVM com repositório** | Separa tela, regra e dados, e permite testar sem celular. | Mais arquivos do que concentrar tudo na tela. |
| **Java, sem Kotlin** | Mantém o foco nos fundamentos da linguagem e da plataforma. | Kotlin deixaria parte do código mais curta. |
| **Injeção de dependências manual** | O projeto é pequeno, e uma fábrica de ViewModels resolve. | Em um projeto maior, usaria Hilt. |
| **Mensagem única no erro de login** | Não revela quais emails têm conta. | É menos específica para quem errou a digitação. |
| **Regra de senha só no cadastro** | Contas criadas com a regra antiga continuam entrando. | Senhas antigas podem ser mais fracas. |
| **Backup desativado** | Os dados pessoais não saem do aparelho. | Trocar de celular exige criar a conta de novo. |

### Limites conhecidos e próximos passos

Este é um projeto de estudo, com todos os dados no próprio aparelho. Em um produto real, os próximos passos seriam:

- autenticação em um servidor, com recuperação de senha por email;
- limite de tentativas de login;
- criptografia do CPF no banco, que hoje depende da proteção da área privada do aplicativo.

---

## Problemas comuns

| Sintoma | Causa e solução |
|---|---|
| O Android bloqueia a instalação do APK | O arquivo não veio da Play Store. Permita a instalação dessa origem quando o aviso aparecer. |
| "App não instalado" ao atualizar | A versão instalada foi assinada com outra chave. Desinstale e instale de novo. As contas do aparelho são apagadas. |
| `SDK location not found` ao compilar | Abra o projeto uma vez no Android Studio, que cria o arquivo `local.properties`. |
| `Permission denied` ao rodar `./gradlew` | No Linux ou no macOS, execute `chmod +x gradlew`. No PowerShell, use `.\gradlew.bat`. |
| O login demora um instante | É esperado: o BCrypt é lento de propósito. Veja [Custo](#custo-lento-de-propósito). |

---

## Autor

**Leon Aguillar** · [github.com/leon-aguillar](https://github.com/leon-aguillar)

Estudante de Análise e Desenvolvimento de Sistemas na USCS, com foco em desenvolvimento FullStack.

Repositório: https://github.com/leon-aguillar/User_authentication
