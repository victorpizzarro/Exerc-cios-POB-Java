# Guia de Estudo — Resultados SCVM (do zero, para quem vem de React + Spring)

> **Para quem é este documento:** você, dev estagiário fullstack com base em **React + TypeScript** (frontend) e **Java + Spring Boot** (backend). A stack daqui (Flutter/Dart/Riverpod/Supabase) parece alienígena no começo, mas 80% dos conceitos você **já conhece com outro nome**. Este guia traduz cada peça para algo que você já domina.
>
> **Como usar:** leia na ordem. Cada seção tem: *o que é → paralelo com o que você já sabe → onde vive no projeto → o que estudar depois*. Não decore — quando for mexer numa parte, volte na seção dela.
>
> **Documentos irmãos** (já existem no repo, muito bons): [`docs/GLOSSARY.md`](docs/GLOSSARY.md) explica *o que faz cada ferramenta*; [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) explica *como o código está organizado*. Este aqui é o **mapa mental de tradução** entre o seu mundo e este.

---

## Índice

1. [A mudança de mentalidade](#1-a-mudança-de-mentalidade)
2. [Dart para quem sabe TypeScript e Java](#2-dart-para-quem-sabe-typescript-e-java)
3. [Flutter: Widgets são os seus Components](#3-flutter-widgets-são-os-seus-components)
4. [A arquitetura: Clean Architecture = MVC turbinado](#4-a-arquitetura-clean-architecture--mvc-turbinado)
5. [As três camadas na prática (domain / data / presentation)](#5-as-três-camadas-na-prática)
6. [Riverpod: seu Redux + Context + `@Autowired` num só lugar](#6-riverpod-seu-redux--context--autowired-num-só-lugar)
7. [Tratamento de erros: `Either`/`Failure` no lugar de exceptions](#7-tratamento-de-erros-eitherfailure-no-lugar-de-exceptions)
8. [Modelos imutáveis: Freezed = Lombok + interfaces do TS](#8-modelos-imutáveis-freezed--lombok--interfaces-do-ts)
9. [Navegação: GoRouter = React Router](#9-navegação-gorouter--react-router)
10. [Backend e persistência: Supabase e Hive](#10-backend-e-persistência-supabase-e-hive)
11. [Design System: tokens → tema → componentes](#11-design-system-tokens--tema--componentes)
12. [Os princípios: SOLID e Object Calisthenics neste código](#12-os-princípios-solid-e-object-calisthenics-neste-código)
13. [Ciclo de trabalho, comandos e testes](#13-ciclo-de-trabalho-comandos-e-testes)
14. [Roteiro de estudo sugerido (por semana)](#14-roteiro-de-estudo-sugerido)
15. [Glossário de tradução rápida](#15-glossário-de-tradução-rápida)

---

## 1. A mudança de mentalidade

Três verdades que mudam tudo quando você vem do React web:

**a) Não existe HTML/CSS. Tudo é objeto Dart.**
No React você escreve `<div className="card">`. No Flutter você escreve `Container(child: ...)`. Não há folha de estilo separada — o "CSS" vira **parâmetros de construtores** (`padding:`, `color:`, `decoration:`). O Flutter desenha cada pixel na tela; ele não usa componentes nativos do sistema. Pense em **tudo é um `Widget`, e Widgets se aninham como você aninhava JSX**.

**b) A UI é uma função do estado — igualzinho ao React.**
A frase "UI = f(state)" que você conhece do React é *literalmente* a filosofia do Flutter. Muda o estado → o método `build()` (o seu `render`) roda de novo → a tela se redesenha. A diferença é **como** você guarda e observa esse estado (Riverpod em vez de `useState`/Redux).

**c) O frontend fala com o backend por um SDK, não por `fetch`.**
Aqui não existe uma API Spring Boot escrita por você (ainda). O backend é o **Supabase** — um Postgres + Auth + Storage prontos, acessados por um SDK. É como se o seu backend Java já viesse pronto e você só consumisse. Mas note: **a arquitetura em camadas do backend Java (Controller → Service → Repository) foi trazida para dentro do app Flutter**. É isso que a "Clean Architecture" faz aqui.

---

## 2. Dart para quem sabe TypeScript e Java

Dart é **quase uma média entre Java e TypeScript**. Se você lê os dois, lê Dart. Tabela de tradução:

| Conceito | Java | TypeScript | **Dart (aqui)** |
|----------|------|------------|-----------------|
| Declarar variável | `final String x = "a"` | `const x = "a"` | `final x = 'a';` |
| Tipo anulável | `@Nullable String` / `Optional` | `string \| null` | `String?` (o `?`) |
| Interface | `interface Repo {}` | `interface Repo {}` | `abstract interface class Repo {}` |
| Classe imutável | `record` / Lombok `@Value` | `readonly` fields | `final` fields + Freezed |
| Async | `CompletableFuture<T>` | `Promise<T>` | `Future<T>` |
| `await` | — | `await` | `await` (idêntico) |
| Stream de eventos | `Flux<T>` (Reactor) | `Observable` (RxJS) | `Stream<T>` |
| Enum rico | `enum` com métodos | `enum` / union | `enum` com métodos (ver `AccountType`) |
| Named params | — | objeto de opções | `foo({required this.x})` |

### O que mais te pega no começo

**`final` vs `const`:** `final` = valor definido em runtime, não muda depois (como `final` do Java). `const` = constante de **tempo de compilação** (mais forte). Regra prática: use `const` sempre que o valor for fixo — o Flutter reaproveita widgets `const` e ganha performance. Repare como o código está cheio de `const SizedBox(height: 16)`.

**Named parameters com `required`:** em vez de `login(String a, String b)` (posicional, fácil de trocar a ordem), Dart favorece:
```dart
Future<String?> submitNifLogin({
  required AccountType accountType,
  required String personalNif,
  required String password,
  String? companyNif, // opcional
}) async { ... }
```
Isso é o equivalente de você passar um **objeto de props** no React (`<Comp accountType={} personalNif={} />`). Fica auto-documentado e a ordem não importa. É um padrão dominante neste projeto — repare em `login_form_provider.dart:73`.

**`this.x` no construtor:** `const LoginFormState({this.personalNif = ''})` atribui direto ao campo. Economiza o boilerplate do Java (`this.x = x`).

**Cascade `..` e spread `...`:** `...[widgetA, widgetB]` dentro de uma lista de `children` espalha itens (igual ao spread do JS). Veja `login_form.dart:90` (`if (showCompanyNif) ...[...]`).

> **Para estudar:** faça o [tour da linguagem Dart](https://dart.dev/language) (2–3h). Foque em: null safety (`?`, `!`, `??`), `Future`/`async`, `Stream`, e `sealed`/`abstract class`. O resto você pega lendo o código.

---

## 3. Flutter: Widgets são os seus Components

Esta é a tradução mais importante do documento.

### Widget ≈ Component do React

| React | Flutter | Observação |
|-------|---------|------------|
| Function component | `StatelessWidget` | Só renderiza a partir de props |
| Component com `useState` | `StatefulWidget` | Tem estado interno mutável |
| `props` | parâmetros do construtor (campos `final`) | Imutáveis, como props |
| `render() { return <jsx/> }` | `Widget build(context) { return ...; }` | Mesmo papel exato |
| `props.children` | `child:` / `children:` | Composição por aninhamento |
| CSS classes | `padding:`, `decoration:`, `style:` | Estilo é parâmetro |
| `<div>` / `<span>` | `Container` / `Text` | Blocos básicos |
| `<>...</>` (Fragment) | `Column` / `Row` / `Stack` | Layout explícito |

Olhe o `AppButton` ([`shared/components/app_button.dart`](lib/shared/components/app_button.dart)) — é um component "burro" idêntico ao que você faria no React:

```dart
class AppButton extends StatelessWidget {
  const AppButton({
    required this.label,       // props
    required this.onPressed,
    super.key,
    this.isLoading = false,    // prop com default
  });

  final String label;
  final VoidCallback? onPressed;  // = () => void
  final bool isLoading;

  @override
  Widget build(BuildContext context) {   // = render()
    return ElevatedButton(
      onPressed: isLoading ? null : onPressed,
      child: isLoading ? const CircularProgressIndicator(...) : Text(label),
    );
  }
}
```
Compare mentalmente com o React:
```tsx
function AppButton({ label, onPressed, isLoading = false }: Props) {
  return <button onClick={isLoading ? undefined : onPressed}>
    {isLoading ? <Spinner/> : label}
  </button>;
}
```
**É o mesmo conceito.** Props viram campos `final`; `render` vira `build`; JSX aninhado vira construtores aninhados.

### StatelessWidget vs StatefulWidget

- **`StatelessWidget`** = component sem estado. Recebe props, desenha, fim. (`AppButton`, `AppLogo`.)
- **`StatefulWidget`** = component com `useState`/`useRef`. Precisa quando o widget guarda algo mutável que **não** interessa ao resto do app (ex.: um `TextEditingController`, foco, animação).

Veja o `LoginForm` ([`login_form.dart`](lib/features/auth/presentation/widgets/login_form.dart)). Ele é `ConsumerStatefulWidget` (Stateful + acesso ao Riverpod). Repare:

```dart
class LoginFormWidgetState extends ConsumerState<LoginForm> {
  final personalNifController = TextEditingController(); // ~ useRef()

  @override
  void dispose() {                 // ~ cleanup do useEffect
    personalNifController.dispose();
    super.dispose();
  }
```

- `TextEditingController` = o `ref` / valor controlado de um `<input>` no React. **Você tem que fazer `dispose()`** — é o `return () => cleanup` do `useEffect`. Esquecer disso vaza memória. Regra: todo controller criado num State precisa de `dispose`.
- `setState(() {})` = o `setState` de classe do React antigo (dispara re-render **só deste widget**).

### `build()` roda muito — e tudo bem

Assim como o `render` do React, o `build()` pode ser chamado a cada frame. Por isso ele deve ser **puro e barato**: montar widgets, não fazer I/O. Nada de chamar API dentro de `build()` (igual à regra "não faça fetch no render" do React). I/O vai para os controllers/repositories.

### O `BuildContext`

`context` (parâmetro do `build`) é a "posição do widget na árvore". Serve para achar coisas acima dele: tema (`Theme.of(context)`), navegação (`context.go(...)`), traduções (`context.l10n`). Pense nele como um **misto de Context API do React + a posição no DOM**.

> **Para estudar:** o [codelab "Write your first Flutter app"](https://docs.flutter.dev/get-started/codelab) e o conceito de **widget tree**. Instale o **Flutter DevTools** e abra o "Widget Inspector" — é o seu React DevTools.

---

## 4. A arquitetura: Clean Architecture = MVC turbinado

Aqui está o coração. Você já viveu isso no Spring:

```
Spring Boot:   Controller  →  Service  →  Repository  →  Banco (JPA)
```

O projeto traz **essa mesma separação para dentro do app**, com nomes de "Clean Architecture":

```
Flutter aqui:  Page/Widget →  Notifier/Controller  →  Repository  →  Datasource  → Supabase/Hive
   (View)          (~Controller Spring)          (~Repository)     (~JdbcTemplate)   (~Banco)
```

### O paralelo camada a camada

| Sua camada no Spring | Aqui neste projeto | Responsabilidade |
|----------------------|--------------------|--------------------|
| `@RestController` / a View no MVC | **Page + Widgets** (`presentation/pages`, `presentation/widgets`) | Mostrar e captar interação |
| `@Service` | **Notifier / Controller** (`presentation/providers`) | Orquestrar o caso de uso, estado da tela |
| Interface `Repository` (JPA) | **Repository interface** (`domain/repositories`) | Contrato: *o que* dá pra fazer |
| Impl do repositório | **Repository impl** (`data/repositories`) | *Como* faz: chama fonte, trata erro |
| DAO / `JdbcTemplate` / cliente HTTP | **Datasource** (`data/datasources`) | Fala com a fonte concreta (Supabase, Hive) |
| Entity JPA / Domain model | **Entity** (`domain/entities`) | Objeto de negócio puro |
| DTO da API | **DTO** (`data/models`) | Formato de transporte/JSON |

### A regra de ouro (a mesma do Spring bem-feito)

**As dependências apontam para dentro.** `presentation` e `data` conhecem o `domain`; o `domain` **não conhece ninguém** — nada de importar Flutter, Supabase ou Hive lá dentro. No Spring você faz isso quando a camada de serviço depende de uma *interface* de repositório, não da implementação JPA. Aqui é a mesma disciplina, só que explícita em pastas.

Por que isso importa (é o argumento que você usaria numa code review):
- **Testabilidade:** você testa o `Notifier` com um repositório *mockado*, sem subir Supabase — igual a mockar o `@Repository` num teste de `@Service` com Mockito. (Aqui a lib de mock é o **mocktail**.)
- **Trocabilidade:** se amanhã trocar Supabase por uma API REST Spring sua, só muda a camada `data`. A UI e o domínio nem percebem.
- **Organização por feature:** cada fluxo de negócio (`auth`, `account_opening`, `home`) tem sua própria fatia das 3 camadas. É o "package by feature" que a comunidade Java prega em vez de "package by layer".

### Feature-first (organização por pasta)

```
lib/features/auth/
├── domain/          ← regras e contratos (Dart puro)
│   ├── entities/
│   └── repositories/   (interfaces)
├── data/            ← implementação da busca de dados
│   ├── datasources/
│   ├── models/         (DTOs)
│   └── repositories/   (impls)
└── presentation/    ← UI + estado
    ├── pages/
    ├── widgets/
    ├── providers/      (Notifiers/Controllers)
    └── theme/
```

Compare com um módulo Spring bem organizado: `com.empresa.auth.controller / service / repository / domain`. **É o mesmo mapa mental**, só que a camada "presentation" (que no seu backend não existe, pois a UI é o React) agora vive aqui.

---

## 5. As três camadas na prática

Vamos seguir **uma requisição real de login** de ponta a ponta. Isto é o equivalente a rastrear um request do `@RestController` até o banco.

### Passo 1 — Presentation: a Page e o Widget (a "View")

A `LoginPage` monta o layout; o `LoginForm` capta os dados. Igual a um form controlado no React: cada `TextField` tem um controller, e ao digitar chama `onChanged` que atualiza o estado no provider (`login_form_provider.dart`).

### Passo 2 — Presentation: o Controller (o "@Service")

O `LoginController` (`auth_providers.dart:48`) é um `AsyncNotifier`. É a sua camada de serviço / caso de uso:

```dart
class LoginController extends AsyncNotifier<void> {
  Future<String?> submitNifLogin({...}) async {
    state = const AsyncLoading();          // liga o spinner (estado da tela)

    final email = AuthEmailUtils.fromNif(personalNif);
    final result = await ref.read(authRepositoryProvider)   // pega o repo (DI)
        .signInWithEmail(email: email, password: password);

    if (!ref.mounted) return null;         // tela ainda existe? (ver nota abaixo)

    return result.fold(                    // trata sucesso OU falha
      (failure) { state = AsyncError(...); return null; },
      (_)       { /* segue o fluxo pós-login */ },
    );
  }
}
```
Note o que ele **não** faz: não chama Supabase direto, não sabe o que é JSON. Ele orquestra: pede ao repositório e reage. Exatamente o papel de um `@Service` chamando um `@Repository`.

### Passo 3 — Domain: o contrato (a interface do Repository)

`AuthRepository` (`domain/repositories/auth_repository.dart`) é uma **interface pura** — o contrato, sem implementação:

```dart
abstract interface class AuthRepository {
  Future<Either<Failure, UserEntity>> signInWithEmail({
    required String email,
    required String password,
  });
  Future<Either<Failure, void>> signOut();
  // ...
}
```
Isto é **idêntico** a declarar `interface AuthRepository` no seu domínio Java. O Controller depende **desta interface**, não da implementação — princípio da Inversão de Dependência (o "D" do SOLID).

### Passo 4 — Data: a implementação do Repository

`AuthRepositoryImpl` (`data/repositories/auth_repository_impl.dart`) implementa o contrato, chama o datasource e **converte exceção em `Failure`**:

```dart
class AuthRepositoryImpl implements AuthRepository {
  AuthRepositoryImpl({required AuthRemoteDatasource remote, required AuthLocalDatasource local})
      : _remote = remote, _local = local;   // injeção por construtor

  @override
  Future<Either<Failure, UserEntity>> signInWithEmail({...}) async {
    try {
      final dto = await _remote.signInWithEmail(...); // chama a fonte
      await _local.saveUser(dto);                     // cacheia local
      return Right(dto.toEntity());                   // sucesso → Entity
    } catch (e) {
      return Left(mapSupabaseException(e));           // falha → Failure
    }
  }
}
```
Repare em três coisas que você já conhece do Spring:
- **Injeção por construtor** (`required this.remote`) — igual ao construtor injetado do Spring, só que aqui quem "injeta" é o Riverpod (seção 6), não o container do Spring.
- **DTO → Entity** via `dto.toEntity()` — a conversão da borda da rede para o modelo de negócio. Igual ao seu `mapper` de DTO para entidade no Java.
- **`try/catch` que vira `Either`** — em vez de deixar a exception subir, ela é *capturada* e vira um valor de erro tipado. (Detalhes na seção 7.)

### Passo 5 — Data: o Datasource (o "DAO")

`AuthRemoteDatasource` é quem realmente fala o "dialeto" do Supabase (chama `supabase.auth.signInWithPassword`, faz queries). É o equivalente do seu `JdbcTemplate`/DAO/cliente Feign: a única classe que conhece os detalhes da fonte. Há também `AuthLocalDatasource` para o cache no Hive.

### Resumo do fluxo (guarde este diagrama mental)

```
Usuário toca "Entrar"
  → LoginForm capta os campos            (View)
  → LoginController.submitNifLogin()     (Service: orquestra + estado)
  → AuthRepository (interface)           (Domain: contrato)
  → AuthRepositoryImpl                   (Data: try/catch → Either, DTO→Entity)
  → AuthRemoteDatasource                 (DAO: fala com Supabase)
  → Supabase                             (Backend)
```

---

## 6. Riverpod: seu Redux + Context + `@Autowired` num só lugar

Este é o conceito que mais confunde quem chega, porque o Riverpod faz **duas coisas** que no seu mundo eram ferramentas separadas:

1. **Injeção de dependência** (o que o Spring faz com `@Bean` / `@Autowired`).
2. **Gerência de estado** (o que o Redux/Context faz no React).

### Um "provider" é uma receita registrada globalmente

Pense em cada `provider` como um **`@Bean` do Spring**: uma fábrica que sabe criar (e reutilizar) um objeto. Em vez de `new AuthRepositoryImpl(...)` espalhado, você declara uma vez:

```dart
// auth_providers.dart — a "montagem" das dependências (como um @Configuration)
final authRemoteDatasourceProvider = Provider<AuthRemoteDatasource>((ref) {
  return AuthRemoteDatasourceImpl(ref.watch(supabaseClientProvider));
});

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  return AuthRepositoryImpl(
    remote: ref.watch(authRemoteDatasourceProvider),  // depende de outro provider
    local: ref.watch(authLocalDatasourceProvider),
  );
});
```
Isto é **literalmente** o seu grafo de dependências do Spring, escrito à mão de forma explícita:
```
supabaseClientProvider → authRemoteDatasourceProvider → authRepositoryProvider → LoginController
```
`ref.watch(outroProvider)` = "me injete o bean X". O `ProviderScope` no `main.dart` é o **application context** — o container onde todos os beans vivem.

> **Por que não usam `get_it`/`injectable`?** Porque o Riverpod já resolve o grafo. Um provider pede outro com `ref.watch`, e nos testes você **sobrescreve** (`override`) qualquer provider por um mock — é o `@MockBean` do Spring Test.

### Tipos de provider (qual usar quando)

| Provider | Serve para | Paralelo |
|----------|-----------|----------|
| `Provider` | Objeto estável que não muda sozinho (repositório, datasource) | Um `@Bean` singleton |
| `StreamProvider` | Estado que flui continuamente (ex.: sessão de auth) | `Flux`/`Observable` exposto à UI |
| `FutureProvider` | Um valor assíncrono único (ex.: buscar contatos por NIF) | Uma `Promise` cacheada |
| `NotifierProvider` | Estado + métodos que a UI chama, síncrono | Um Redux slice / `useReducer` |
| `AsyncNotifierProvider` | Igual, mas com operações assíncronas (loading/erro) | Redux slice + thunk |

Exemplos reais:
- `authStateProvider` é um `StreamProvider<UserEntity?>` — a tela "escuta" a sessão e reage a login/logout (como um `useSelector` que observa o usuário logado).
- `loginControllerProvider` é `AsyncNotifierProvider` — tem métodos (`submitNifLogin`) e um estado `AsyncValue` (loading/data/error).
- `loginFormProvider` é `NotifierProvider` — o estado do formulário (o seu `useReducer`).

### Estado da UI: o `Notifier` é seu Redux slice

O `LoginFormNotifier` (`login_form_provider.dart`) é o padrão que você reconhece do Redux/`useReducer`:

```dart
class LoginFormNotifier extends Notifier<LoginFormState> {
  @override
  LoginFormState build() => const LoginFormState(); // estado inicial (initialState)

  void setPassword(String value) {
    state = state.copyWith(password: value);  // dispatch → novo estado imutável
  }
}
```
- `state` é o estado atual (imutável). Você **nunca** muta — cria um novo com `copyWith` (o mesmo `{...state, password}` do Redux).
- Cada método (`setPassword`, `setAccountType`) é um "action creator/reducer".
- `LoginFormState.isValid` é um **selector derivado** (como um `reselect`): calcula "o form é válido?" a partir do estado.

### `ref.watch` vs `ref.read` (a pegadinha clássica)

| | Faz | Paralelo React |
|--|-----|----------------|
| `ref.watch(p)` | Lê **e re-renderiza** quando `p` muda | `useSelector` / assinar o store |
| `ref.read(p)` | Lê **uma vez**, sem re-render | Ler o store dentro de um handler (`store.getState()`) |

Regra: **`watch` no `build()`** (você quer reagir a mudanças), **`read` dentro de callbacks** (`onPressed`, `onChanged` — ação pontual). Veja em `login_form.dart`: `ref.watch(loginFormProvider)` no build, `ref.read(loginFormProvider.notifier).setPassword` no `onChanged`. Trocar os dois causa bugs (ou re-render infinito, ou UI que não atualiza) — exatamente como usar `useSelector` errado.

### Duas pegadinhas específicas do Riverpod 3 neste projeto

1. **`if (!ref.mounted) return;` depois de `await`.** Como no React ("não faça `setState` depois do component desmontar"), aqui você checa `ref.mounted` antes de mexer no `state` após um `await`, senão crasha se a tela já saiu. Veja `auth_providers.dart:67`.
2. **Retry automático desligado:** `ProviderScope(retry: (_, __) => null)` no `main.dart`. O Riverpod 3 por padrão tenta re-executar providers que falham; aqui isso foi desativado para os erros serem tratados explicitamente na UI (SnackBar).

> **Para estudar:** a doc oficial do [Riverpod](https://riverpod.dev) — leia "Providers", "Combining providers" e "Passing arguments (`.family`)". Depois releia `auth_providers.dart` inteiro; ele é o melhor exemplo do projeto.

---

## 7. Tratamento de erros: `Either`/`Failure` no lugar de exceptions

No Java/Spring você provavelmente lança exceptions e captura num `@ControllerAdvice`. Aqui o projeto usa **erro como valor** (programação funcional, via lib **fpdart**).

### O conceito

Um repositório retorna `Future<Either<Failure, T>>`. Traduzindo: "uma promessa que resolve em **ou** um `Failure` (erro tipado) **ou** um `T` (sucesso)". É o equivalente do `Result<T, E>` do Rust, ou de um `Either` do Vavr no Java, ou de retornar `{ ok: false, error } | { ok: true, data }` no TypeScript.

- `Right(valor)` = sucesso (por convenção, "right" = "certo").
- `Left(failure)` = erro.

### Como se consome (o `fold`)

```dart
final result = await repository.signInWithEmail(...);
result.fold(
  (failure) => mostrarSnackBar(failure.message),  // caminho do erro
  (user)    => irParaHome(),                       // caminho do sucesso
);
```
`fold` te **obriga** a tratar os dois casos — o compilador não deixa esquecer o erro. Compare com `try/catch`, onde é fácil esquecer de capturar. É o mesmo ganho do `if (err != null)` obrigatório do Go, mas type-safe.

### `Failure` é uma `sealed class` (isto é ouro)

```dart
sealed class Failure {
  const Failure(this.message);
  final String message;
}
final class NetworkFailure extends Failure { ... }
final class AuthFailure extends Failure { ... }
final class CacheFailure extends Failure { ... }
final class UnknownFailure extends Failure { ... }
```
`sealed` = "esta hierarquia é **fechada**; só estas 4 subclasses existem". No Java 17+ é o `sealed interface` que você talvez já tenha visto. Benefício: quando você faz `switch` sobre um `Failure`, o compilador **garante que você cobriu todos os casos** — se alguém adicionar `TimeoutFailure`, o código que faz `switch` para de compilar até você tratar. É exhaustividade, o mesmo que uma *discriminated union* do TypeScript.

### O fluxo completo do erro no projeto

```
Supabase lança exceção
  → AuthRepositoryImpl faz try/catch
  → mapSupabaseException(e) traduz para um Failure tipado   (core/network/supabase_error_mapper.dart)
  → retorna Left(failure)
  → Controller faz result.fold(...) e coloca AsyncError no state
  → a Page observa o AsyncValue e mostra SnackBar com failure.message
```
Isto centraliza a tradução de erro num lugar (o mapper) — o mesmo papel do seu `@ControllerAdvice`/`@ExceptionHandler`, só que sem exceptions cruzando as camadas.

> **Para estudar:** conceito de "railway oriented programming" (busque esse termo — explica `Either` lindamente) e a doc do [fpdart](https://pub.dev/packages/fpdart) sobre `Either`, `fold`, `map`.

---

## 8. Modelos imutáveis: Freezed = Lombok + interfaces do TS

Você tem **dois tipos de "modelo"** neste projeto, e a distinção é a mesma do seu backend Java:

- **Entity** (`domain/entities/`) = seu modelo de **negócio**, puro. Ex.: `UserEntity` — só `id`, `email`, `displayName`. É a sua entidade de domínio.
- **DTO** (`data/models/`) = modelo de **transporte**, casado com o JSON da API. Ex.: `UserDto` com `@JsonKey(name: 'display_name')`. É o seu DTO do Spring anotado com `@JsonProperty`.

### Entity simples: Dart puro

```dart
class UserEntity {
  const UserEntity({required this.id, required this.email, this.displayName});
  final String id;
  final String email;
  final String? displayName;
}
```
Campos `final` = imutável, como um `record` do Java. Nada de framework aqui — o domínio é puro de propósito.

### DTO com Freezed: o code-gen

```dart
@freezed
abstract class UserDto with _$UserDto {
  const UserDto._();

  const factory UserDto({
    required String id,
    required String email,
    @JsonKey(name: 'display_name') String? displayName,
  }) = _UserDto;

  factory UserDto.fromJson(Map<String, dynamic> json) => _$UserDtoFromJson(json);

  UserEntity toEntity() => UserEntity(id: id, email: email, displayName: displayName);
}
```
O que o **Freezed** gera pra você (num arquivo `.freezed.dart`), e que no Java o **Lombok** faria:
- `copyWith(...)` — cópia com campos alterados (o `@With` / builder do Lombok, ou `{...obj, x}` do TS).
- `==` e `hashCode` por valor (o `@EqualsAndHashCode`).
- `toString()`.
- Suporte a `sealed`/unions quando precisa.

O **json_serializable** gera o `fromJson`/`toJson` (o que o Jackson faz automático no Spring). O `@JsonKey(name: 'display_name')` = `@JsonProperty("display_name")`.

**A regra que você não pode esquecer:** arquivos `*.freezed.dart` e `*.g.dart` são **gerados** — nunca edite à mão. Depois de mudar um modelo, rode:
```bash
dart run build_runner build --delete-conflicting-outputs
```
Isso é o seu "recompilar após mudar as anotações do Lombok/MapStruct". No dia a dia, deixe rodando em watch:
```bash
dart run build_runner watch --delete-conflicting-outputs
```

### Por que separar Entity de DTO?

Mesma razão do Spring: a **forma do JSON da API não deve vazar para o negócio**. Se o Supabase renomear `display_name`, você conserta só o DTO e o `toEntity()`; o resto do app (que usa `UserEntity`) nem percebe. É desacoplamento de borda.

---

## 9. Navegação: GoRouter = React Router

Se você usou `react-router`, o **GoRouter** vai parecer familiar: um **mapa declarativo de rotas** com URLs, params e guards. Adeus `Navigator.push` manual (o equivalente ao `history.push` imperativo).

### Rotas declarativas

Tudo em [`core/router/app_router.dart`](lib/core/router/app_router.dart):
```dart
GoRoute(path: '/auth/login', builder: (context, state) => const LoginPage()),
GoRoute(
  path: '/auth/accounts/:beneficiaryId/password',   // param dinâmico
  builder: (context, state) {
    final beneficiaryId = state.pathParameters['beneficiaryId']!;
    return SavedAccountPasswordPage(beneficiaryId: beneficiaryId);
  },
),
```
`:beneficiaryId` = `:id` do React Router; `state.pathParameters['beneficiaryId']` = `useParams()`. Para navegar: `context.go('/home')` (substitui) ou `context.push(...)` (empilha) — o seu `navigate()`/`<Link>`.

### Rotas aninhadas (recuperação de senha)

O fluxo de recuperação de senha usa rotas **aninhadas** (`channel` → `code` → `reset` → `confirmation`), montando URLs como `/auth/password-recovery/channel/code`. É o mesmo aninhamento de `<Route>` dentro de `<Route>` do React Router — a URL reflete a profundidade do fluxo.

### Guards de rota: o `redirect` (seu middleware de auth)

A função `redirect` roda **antes** de cada navegação e decide se deixa passar ou desvia. É o equivalente do seu `ProtectedRoute` no React ou de um `HandlerInterceptor`/filtro de segurança no Spring:

```dart
redirect: (context, state) {
  // não logado tentando entrar em rota protegida → manda pro login/welcome
  if (!isLoggedIn) {
    if (isPublicRoute(location)) return null;   // rota pública: deixa passar
    return landing;                              // senão: redireciona
  }
  // logado em /welcome → manda pra home (ou retomar cadastro)
  ...
}
```
Rotas públicas aqui: `/welcome`, `/auth/*`, `/account-opening/*` (ver `isPublicRoute`). O resto exige sessão. A lógica completa (incluindo "retomar cadastro em andamento") está bem comentada no arquivo — vale ler devagar, é onde mora a regra de acesso do app.

### Shell com abas: `StatefulShellRoute`

A área logada (`/home`, `/notifications`, `/profile`) usa `StatefulShellRoute.indexedStack` + `AppShell`. Isso é a **bottom navigation** que mantém o estado de cada aba (você troca de aba e volta sem perder scroll/estado). O paralelo React seria um layout com `<Outlet/>` e um `<TabBar>` fixo, onde cada aba preserva seu próprio histórico.

> **Erro clássico de estagiário** (está no glossário): `context.pop()` sem ter rota anterior → `GoError: There is nothing to pop`. Acontece quando a tela é a primeira da pilha (ou você abriu a URL direto). Solução: `if (context.canPop()) context.pop(); else context.go('/rota-segura');`.

> **Para estudar:** doc do [go_router](https://pub.dev/packages/go_router) — foque em "Redirection", "Named routes" e "ShellRoute".

---

## 10. Backend e persistência: Supabase e Hive

Você tem **duas fontes de dados**, com papéis bem diferentes — pense em "banco remoto" vs "cache local".

### Supabase — o seu backend pronto

O Supabase é um **Postgres na nuvem + Auth + Storage + Edge Functions** acessado por SDK. É como se alguém já tivesse escrito seu backend Spring: você não escreve `@RestController`, só consome. Mapeamento mental:

| Supabase | Equivalente no seu mundo Spring |
|----------|-------------------------------|
| Auth (JWT, login) | Spring Security + JWT |
| Database (Postgres + RLS) | JPA/Postgres + regras de autorização |
| **Row Level Security (RLS)** | `@PreAuthorize` / regras de acesso por linha, mas no banco |
| Storage | upload de arquivos (S3-like) |
| Edge Functions | endpoints serverless (usados aqui p/ recuperação de senha, contatos ofuscados) |

Detalhe importante: **RLS** é autorização escrita como política **no banco** (ver o SQL no `README.md`: `create policy "Users read own profile" ... using (auth.uid() = id)`). Em vez de checar permissão na camada de serviço Java, o próprio Postgres barra linhas que não são do usuário. É um jeito diferente (e poderoso) de pensar segurança.

O cliente é iniciado em `SupabaseService.initialize()` com credenciais do `.env` (via `flutter_dotenv` — o seu `application.properties`/variáveis de ambiente). Se faltar config, o app mostra tela de erro em vez de quebrar silenciosamente.

**Edge Functions no projeto:** o fluxo de recuperação de senha chama funções serverless (`get-obfuscated-contacts`, envio/verificação de token). Repare em `obfuscatedContactsProvider` (`auth_providers.dart:41`) — um `FutureProvider.family` que recebe o NIF e busca os contatos mascarados. `.family` = "provider que recebe um argumento" (como uma factory parametrizada).

### Hive — o cache local (o seu localStorage/Redis)

O **Hive** é um banco **local**, key-value, no disco do dispositivo. Papel: guardar coisas que você quer ter à mão **sem ir à rede**. Paralelos: `localStorage`/`IndexedDB` no front web, ou um cache tipo Redis no back.

Três "caixas" (boxes) abertas no boot: `user_box`, `settings_box`, `cache_box`. No projeto guarda, por exemplo, **a lista de contas já logadas** (nome, tipo, NIF **ofuscado**) para a tela de "contas salvas".

### Segurança de dados sensíveis: `flutter_secure_storage`

Detalhe que mostra maturidade do projeto (e boa pergunta de code review): o **NIF completo** não vai no Hive em texto claro — vai no **`flutter_secure_storage`** (Keychain no iOS, EncryptedSharedPreferences no Android), enquanto o Hive só guarda a versão mascarada (`•••.544.526-••`). Regra que você deve levar pra vida: **PII sensível → armazenamento encriptado; resto → cache comum.**

> **Para estudar:** o [dashboard do Supabase](https://supabase.com/docs) (crie um projeto de teste grátis, brinque com Auth e Table Editor) e o conceito de **RLS**. Para Hive, a doc do [pacote](https://pub.dev/packages/hive) basta.

---

## 11. Design System: tokens → tema → componentes

Você provavelmente já usou um design system no React (styled-components + theme, Tailwind config, ou tokens do Figma). Aqui a ideia é a mesma, em camadas que espelham o Figma:

```
Tokens (valores brutos)   →  AppColorTokens, AppSpacing, AppRadius, AppTypographyTokens
        ↓
Estilos compostos         →  AppTextStyles (tipografia + cor default)
        ↓
Tema Material             →  AppTheme.light, AppColorScheme, AppTextTheme
        ↓
Tema de feature (opc.)    →  AuthTheme, WelcomeTheme, AccountOpeningTheme
```

- **Tokens** = as *design tokens* do Figma (cores, espaçamentos como `AppSpacing.sizeM`). Equivale ao seu `theme.ts` ou às CSS variables. **Nunca** escreva `Color(0xFF...)` ou `EdgeInsets.all(16)` solto numa tela — use o token. Isso é o "não use hex mágico, use a variável do tema" que você já pratica.
- **Tema Material** (`ThemeData`) = o `<ThemeProvider>` do styled-components: define como `Scaffold`, botões e textos são pintados por padrão em todo o app. Acessível via `Theme.of(context)`.
- **Tema de feature** = exceção local (ex.: a tela de login é escura e tem estilos próprios em `AuthTheme`). Como um `<ThemeProvider>` aninhado só para uma área.
- **`google_fonts`** carrega as fontes (Outfit, Lato) sem baixar `.ttf` manualmente; **`phosphor_flutter`** é o pacote de ícones (o seu `react-icons`/`lucide`).

Componentes visuais reutilizáveis (sem regra de negócio) ficam em [`shared/components/`](lib/shared/components/): `AppButton`, `AppTextField`, `AppLogo`, `AppSelectionBottomSheet`. É a sua pasta `components/ui/` — a base do design system que toda feature reusa.

---

## 12. Os princípios: SOLID e Object Calisthenics neste código

Você pediu para entender os princípios que regem o projeto. Aqui está como cada um **aparece concretamente** — não como teoria, mas apontando o arquivo.

### SOLID (você já viu no Spring — aqui está o mapa)

- **S — Single Responsibility:** cada classe tem *um* motivo para mudar. `NifValidator` só valida NIF; `AuthRemoteDatasource` só fala com o Supabase; `AuthRepositoryImpl` só orquestra e mapeia erro. Repare como não há uma classe "gigante" fazendo tudo — os widgets até são quebrados em peças pequenas (`LoginForm`, `LoginContinueButton`, `LoginBackground`).
- **O — Open/Closed:** o `Failure` é `sealed`; você **estende** com uma nova variante sem alterar as existentes. Widgets são compostos, não modificados.
- **L — Liskov:** `AuthRepositoryImpl` pode substituir `AuthRepository` em qualquer lugar sem quebrar nada — por isso os testes trocam pela versão mock.
- **I — Interface Segregation:** interfaces enxutas e específicas (`AuthRepository`, `SavedAccountsRepository` são separadas, não uma "megainterface").
- **D — Dependency Inversion:** o coração da arquitetura. O `LoginController` depende de `AuthRepository` (**abstração**), não de `AuthRepositoryImpl` (**concreto**). Quem liga os dois é o Riverpod. É o mesmo princípio que faz você injetar interfaces no Spring.

### Object Calisthenics (as "9 regras" — as que este projeto mais segue)

Object Calisthenics é um conjunto de regras que forçam código limpo. As que você vê fortemente aqui:

1. **Não abuse de primitivos — envolva-os em tipos.** Em vez de passar `String` para tudo, o projeto cria tipos com significado: `AccountType` (enum rico), `Failure` (sealed), `AppSelectionOption<T>`. Um NIF não é "uma string qualquer": tem o `NifValidator` guardando sua regra.
2. **Encapsule coleções e lógica em objetos pequenos.** Estado de tela vira uma classe imutável (`LoginFormState`) com um getter de regra (`isValid`), em vez de variáveis soltas.
3. **Uma responsabilidade por classe / mantenha classes pequenas.** Veja a quantidade de widgets minúsculos e focados — cada arquivo faz uma coisa.
4. **Não retorne `null` à toa; modele a ausência.** Uso de `Either<Failure, T>` e de tipos anuláveis explícitos (`String?`) em vez de "null surpresa".
5. **Sem "getters/setters burros" espalhados mutando estado.** O estado muda por métodos com nome de intenção (`setPassword`, `restoreFromProgress`), não por atribuição direta de fora.

> **Como levar isso para o seu dia a dia:** antes de commitar, pergunte-se — "esta classe tem mais de uma razão para mudar?"; "estou passando `String`/`bool` onde caberia um tipo com significado?"; "este método faz I/O e regra de negócio ao mesmo tempo?". Essas três perguntas cobrem 80% das code reviews aqui.

---

## 13. Ciclo de trabalho, comandos e testes

### Comandos do dia a dia

```bash
flutter pub get                 # ~ npm install / mvn dependencies
flutter run                     # roda o app (escolhe device/emulador/web)
flutter test                    # roda os testes unitários
flutter test --coverage         # com cobertura
flutter analyze                 # ~ eslint / linter estático (respeita flutter_lints)

# Code generation (Freezed / json_serializable) — rode após mudar modelos:
dart run build_runner build --delete-conflicting-outputs
dart run build_runner watch --delete-conflicting-outputs   # deixa rodando enquanto desenvolve
```

**Hot reload:** ao rodar `flutter run`, salve o arquivo e aperte `r` → a UI atualiza em ~1s **preservando o estado**. É o hot reload do React levado ao extremo. `R` (maiúsculo) reinicia do zero. Este é o superpoder do Flutter — use muito.

### Testes: mesma filosofia do JUnit + Mockito

A pasta `test/` **espelha** a `lib/`. A lib de mock é **mocktail** (o seu Mockito). O padrão:
- Testa-se `Repository`, `Validator`, `Notifier` — a lógica, sem tocar na rede.
- Datasources e Supabase são **mockados** (nada de rede real nos testes).
- Um helper `createContainer()` monta um `ProviderContainer` com **overrides** (troca providers reais por mocks) — o equivalente do `@MockBean` num `@SpringBootTest`.

Mentalmente: "testar o `Notifier` com repositório mockado" = "testar o `@Service` com `@Repository` mockado no Mockito". Você já sabe fazer isso; só muda a sintaxe.

### Como adicionar uma feature nova (a receita)

Siga a mesma espinha das features existentes (`auth` é a referência):
1. Crie `lib/features/<nome>/` com `domain/`, `data/`, `presentation/`.
2. No `domain`: a `Entity` + a **interface** do repositório.
3. No `data`: o(s) `datasource(s)`, os `DTO`s (Freezed) e o `*_repository_impl.dart`.
4. No `presentation`: os providers (Notifier/Controller), as pages e widgets.
5. Registre a rota em `app_router.dart`.
6. Reuse `shared/components` e o design system; só crie `theme/` local se o Figma exigir.
7. Escreva testes do repositório e do notifier.

Isto é o seu "criar um novo módulo Spring": entidade → repositório → serviço → controller → teste. Mesma sequência mental.

---

## 14. Roteiro de estudo sugerido

Um plano realista para sair do zero a produtivo, aproveitando o que você já sabe:

**Semana 1 — Linguagem e UI**
- Dart tour (null safety, `Future`/`async`, `Stream`, `sealed`). ~3h.
- Codelab "Your first Flutter app". Entenda `StatelessWidget`/`StatefulWidget`, `build`, widget tree.
- Exercício: leia `AppButton` e `LoginForm` linha a linha e mapeie cada parte para o React equivalente.

**Semana 2 — Estado e DI (Riverpod)**
- Doc do Riverpod: Providers, Combining, `.family`, `AsyncValue`.
- Exercício: rastreie a cadeia `supabaseClientProvider → ... → loginControllerProvider` em `auth_providers.dart` e desenhe o grafo (é o seu grafo de beans).

**Semana 3 — Arquitetura e dados**
- Releia [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) com este guia ao lado.
- Exercício: siga o "fluxo de login" da seção 5 abrindo cada arquivo. Depois faça o mesmo com a feature `home` (é menor).
- Estude `Either`/`fold`/`Failure` e o `supabase_error_mapper.dart`.

**Semana 4 — Backend, navegação e testes**
- Crie um projeto Supabase de teste; entenda Auth e RLS.
- Leia `app_router.dart` inteiro, focando no `redirect`.
- Abra a pasta `test/` e leia um teste de repositório e um de notifier; rode `flutter test`.

**Contínuo:** sempre que pegar uma task, releia a seção deste guia que corresponde à camada que vai tocar.

---

## 15. Glossário de tradução rápida

Cole na parede. Da esquerda (o que você já sabe) para a direita (aqui):

| Você já conhece | Aqui é | Onde ver no projeto |
|-----------------|--------|---------------------|
| React component | Widget | `shared/components/`, `features/*/presentation/widgets/` |
| `render()` | `build()` | qualquer widget |
| props | campos `final` do construtor | `AppButton` |
| `useState` (classe) | `StatefulWidget` + `setState` | `login_form.dart` |
| `useRef` p/ input | `TextEditingController` | `login_form.dart` |
| Redux slice / `useReducer` | `Notifier` + `NotifierProvider` | `login_form_provider.dart` |
| Redux thunk (async) | `AsyncNotifier` | `LoginController` em `auth_providers.dart` |
| `useSelector` | `ref.watch(provider)` | em `build()` |
| `store.getState()` em handler | `ref.read(provider)` | em `onPressed`/`onChanged` |
| `@Bean` / `@Autowired` (Spring DI) | `Provider` + `ref.watch` | `auth_providers.dart` |
| Application context | `ProviderScope` | `main.dart` |
| `@Service` | Notifier/Controller | `presentation/providers/` |
| Interface `Repository` | `abstract interface class ...Repository` | `domain/repositories/` |
| Impl JPA do repo | `...RepositoryImpl` | `data/repositories/` |
| DAO / `JdbcTemplate` / Feign client | Datasource | `data/datasources/` |
| DTO (`@JsonProperty`) | DTO Freezed (`@JsonKey`) | `data/models/user_dto.dart` |
| Entity de domínio / `record` | Entity | `domain/entities/user_entity.dart` |
| Lombok (`copyWith`, equals) | Freezed | qualquer `*.freezed.dart` |
| Jackson (fromJson) | json_serializable | qualquer `*.g.dart` |
| `Result<T,E>` / Vavr `Either` | `fpdart` `Either<Failure, T>` | repositórios |
| `sealed interface` (Java 17) | `sealed class` | `failure.dart` |
| `@ControllerAdvice` | `supabase_error_mapper.dart` | `core/network/` |
| React Router | GoRouter | `app_router.dart` |
| `useParams()` | `state.pathParameters` | `app_router.dart` |
| `ProtectedRoute` / interceptor | `redirect` do GoRouter | `app_router.dart` |
| `Promise<T>` | `Future<T>` | onipresente |
| RxJS `Observable` / `Flux` | `Stream<T>` | `authStateChanges()` |
| localStorage / IndexedDB / Redis | Hive | `core/database/hive_service.dart` |
| Keychain / secret store | `flutter_secure_storage` | contas salvas em `auth` |
| Backend Spring Boot | Supabase | `core/network/` |
| `application.properties` | `.env` via `flutter_dotenv` | `core/config/env/` |
| theme.ts / ThemeProvider | tokens + `AppTheme` | `core/design_system/` |
| react-icons / lucide | phosphor_flutter | ícones |
| Mockito | mocktail | `test/` |
| `@MockBean` / TestConfig | provider `override` | `test/helpers/` |
| `npm install` | `flutter pub get` | — |
| eslint | `flutter analyze` + `flutter_lints` | — |

---

### Palavra final do "tech lead"

Três conselhos para acelerar de verdade:

1. **Não tente entender o app inteiro de uma vez.** Escolha *uma* feature (`home` é a menor) e siga o fluxo dela do widget até o Supabase. Quando você "sentir" as 3 camadas uma vez, todas as outras features são a mesma música.
2. **Use o que você já sabe como âncora.** Toda vez que travar, pergunte "o que isso seria no Spring/React?". 90% das vezes a resposta está na tabela acima. A stack é diferente; os *conceitos* (camadas, DI, imutabilidade, erro tratado, rotas protegidas) são os mesmos que você já domina.
3. **Abuse do hot reload e do Widget Inspector.** Mexer e ver na hora é o jeito mais rápido de internalizar a widget tree. É o feedback loop que o React te deu — aqui ele é ainda melhor.

Bons estudos. Quando bater dúvida em algo específico, abra o arquivo citado na seção correspondente — este projeto é bem organizado justamente para ser lido.
