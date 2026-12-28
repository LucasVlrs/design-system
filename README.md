# Design System Android

Base mínima em Kotlin e XML.

- `designsystem/` contém os componentes reutilizáveis.
- `app/` contém o catálogo de demonstração.
- `designsystem/src/main/res/layout/` contém os layouts com ConstraintLayout.
- `designsystem/src/main/res/values/` contém atributos, cores e dimensões.

## Executar

Abra o projeto no Android Studio e execute o módulo `app`.

```powershell
.\gradlew.bat :app:assembleDebug :designsystem:testDebugUnitTest
```

## Usar um componente

```xml
<dev.designsystem.button.DsButton
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:ds="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    ds:dsButtonText="Continuar" />
```

Em Kotlin, use `button.bind(ButtonModel("Continuar"))` e o listener padrão `setOnClickListener`. A TopBar aceita `ds:dsTopBarTitle` e `bind(TopBarModel(...))`.

## Cores

A paleta Android está em `designsystem/src/main/res/values/colors.xml`. A fonte CSS está em `designsystem/tokens/colors.css`. Após editá-la, execute `./scripts/sync-colors.ps1` para atualizar os recursos Android.

## Publicar e atualizar em outros projetos

O pacote Android é `dev.designsystem:designsystem`. Cada tag `vX.Y.Z` publica a versão `X.Y.Z` no GitHub Packages. O workflow compila e executa os testes da biblioteca antes de publicar.

### Primeira publicação

Com as alterações já commitadas na branch atual, execute no PowerShell:

```powershell
git push origin HEAD
git tag v1.0.1
git push origin v1.0.1
```

No GitHub, abra **Actions → Publish Android library** e confira se a execução terminou com sucesso. O pacote aparece em **Packages** após a publicação.

### Configurar o projeto consumidor

No `settings.gradle.kts`, adicione este repositório dentro de `dependencyResolutionManagement.repositories`, mantendo `google()` e `mavenCentral()`:

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/lucasvlrs/design-system")
    credentials {
        username = System.getenv("GITHUB_ACTOR")
        password = System.getenv("GITHUB_TOKEN")
    }
}
```

Configure `GITHUB_ACTOR` com seu usuário GitHub e `GITHUB_TOKEN` com um token clássico que tenha acesso de leitura ao pacote (`read:packages`). Disponibilize essas variáveis ao processo do Gradle/Android Studio. Não grave o token no repositório. Consulte a [documentação do GitHub Packages](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry).

No `build.gradle.kts` do app consumidor:

```kotlin
dependencies {
    implementation("dev.designsystem:designsystem:1.0.1")
}
```

Faça **Sync Now** no Android Studio.

### Publicar uma atualização

Depois de alterar a biblioteca e criar o commit, publique uma nova tag, por exemplo:

```powershell
git push origin HEAD
git tag v1.0.2
git push origin v1.0.2
```

Quando o workflow terminar, altere a dependência do projeto consumidor para `1.0.2` e sincronize o Gradle. Cada versão publicada deve ter uma tag nova.

Para gerar o AAR localmente, execute `.\gradlew.bat :designsystem:assembleRelease`.
## Button

```xml
<dev.designsystem.button.DsButton
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:ds="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:enabled="true"
    ds:dsButtonText="Continuar"
    ds:dsButtonType="primary"
    ds:dsButtonSize="medium"
    ds:dsButtonIconRight="@drawable/ic_arrow_right" />
```

Tipos disponíveis são `primary` e `secondary`. Tamanhos são `small`, `medium` e `large`. Use no máximo um entre `dsButtonIconLeft` e `dsButtonIconRight`. Sem ícone, o texto é obrigatório. Para um botão apenas com ícone, informe `dsButtonDescription` para acessibilidade.

Em Kotlin, use `button.bind(ButtonModel(...))` e `setOnClickListener`. O estado desabilitado usa `android:enabled="false"` ou `ButtonModel(enabled = false)`.

## TopBar

```xml
<dev.designsystem.topbar.DsTopBar
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:ds="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    ds:dsTopBarTitle="Página inicial"
    ds:dsTopBarShowBack="true"
    ds:dsTopBarActionIcon="@drawable/ic_more"
    ds:dsTopBarActionDescription="Mais opções" />
```

A seta aparece por padrão e volta pela Activity. Use `setOnBackClickListener` para personalizar. O ícone direito é opcional e recebe seu próprio `setOnActionClickListener`. A barra tem 56dp de altura e o título é limitado a uma linha.

## Campo de texto

`DsTextField` aceita `text`, `numeric`, `dropdown` e `special`. O tipo numérico aceita dígitos inteiros. O dropdown recebe um `string-array`.

```xml
<dev.designsystem.textfield.DsTextField
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:ds="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="CPF"
    ds:dsTextFieldType="special"
    ds:dsTextFieldMask="000.000.000-00" />
```

Nas máscaras, `0` aceita um dígito e `X` aceita uma letra. Os demais caracteres são literais. Exemplos `(00)0000-0000`, `000.000.000-00` e `XX/XX`. Para usar `0` ou `X` literalmente, escape com barra invertida. Em XML, use `\\` para representar a barra.

```kotlin
field.bind(TextFieldModel(
    type = TextFieldType.SPECIAL,
    hint = "Telefone",
    mask = "(00)0000-0000"
))
field.setOnValueChangedListener { formatted -> /* valor formatado */ }
val raw = field.rawValue
```

Para dropdown, use `ds:dsTextFieldOptions="@array/opcoes"` ou forneça `options` no modelo Kotlin. O catálogo inclui exemplos dos quatro tipos.
