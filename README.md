# Design System Android

Biblioteca Android em Kotlin e XML, distribuída pelo [JitPack](https://jitpack.io/#LucasVlrs/design-system).

## Importar

No `settings.gradle.kts`, adicione o JitPack aos repositórios existentes.

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

No `app/build.gradle.kts`, adicione a versão desejada.

```kotlin
dependencies {
    implementation("com.github.LucasVlrs.design-system:designsystem:v0.1.0")
}
```

Clique em **Sync Now**. O JitPack compila a versão na primeira solicitação. O acesso sem token exige um repositório público.

## Contribuir

1. Crie uma branch com o código da tarefa do Trello, por exemplo

```powershell
git switch -c DS-003
```

2. Faça as alterações e execute os testes.

```powershell
.\gradlew.bat :app:assembleDebug :designsystem:testDebugUnitTest
```

3. Faça o commit com a tag da tarefa, um título e uma linha por especificação.

```text
[DS-003] Commit Teste

- Criação de componente X
- Criação de componente Y
```

```powershell
git add .
git commit -m "[DS-003] Commit Teste" -m "- Criação de componente X`n- Criação de componente Y"
git push -u origin HEAD
```

4. Abra um Pull Request da branch para `main` e faça o merge após a revisão.

## Versionamento

A versão inicial é **0.1.0**. Usamos o formato `MAJOR.MINOR.PATCH`.

- **MINOR** aumenta em 1 a cada 10 novos componentes adicionados. A contagem continua entre versões. Exemplo de `0.1.0` para `0.2.0` ao completar 10 novos componentes.
- **PATCH** aumenta em 1 por componente que receber correção de bug ou melhoria visual na versão. Se 3 componentes forem corrigidos, `0.1.0` passa para `0.1.3`. Cada componente conta uma vez por versão.
- **MAJOR** fica reservado para mudanças incompatíveis, definidas ao planejar uma nova versão principal.

Ao aumentar MINOR, reinicie PATCH em zero. Se a versão incluir as duas mudanças, aplique a regra de MINOR e depois conte as correções em PATCH.

## Publicar uma versão

Após o merge, atualize a `main` e crie uma tag inédita com a versão calculada. Exemplo

```powershell
git switch main
git pull origin main
git tag v0.1.1
git push origin v0.1.1
```

Consulte as tags existentes com `git tag --list`. Para atualizar o projeto consumidor, troque a tag na dependência e sincronize o Gradle.