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

## Publicação e atualizações

A versão **1.0.1** foi publicada com sucesso no [GitHub Actions](https://github.com/LucasVlrs/design-system/actions/runs/52288748432).

- Repositório Maven: `https://maven.pkg.github.com/lucasvlrs/design-system`
- Dependência: `dev.designsystem:designsystem:1.0.1`
- Workflow: `.github/workflows/publish.yml`

### Publicar a próxima versão

Após alterar o código, execute no PowerShell, na pasta do projeto. O exemplo publica a versão `1.0.2`.

```powershell
git status
git add .
git commit -m "Descreva as alterações"
git push origin HEAD
git tag v1.0.2
git push origin v1.0.2
```

Confira **GitHub → Actions → Publish Android library**. Quando a execução terminar com sucesso, a versão estará disponível em Packages.

Para as próximas versões, substitua `1.0.2` por uma versão ainda não utilizada. Use `1.0.3` para correções, `1.1.0` para novos recursos compatíveis e `2.0.0` para mudanças incompatíveis. Consulte as tags existentes com `git tag --list`.

### Configurar outro projeto Android

No `settings.gradle.kts` do projeto consumidor, adicione o repositório dentro de `dependencyResolutionManagement.repositories`, mantendo `google()` e `mavenCentral()`.

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/lucasvlrs/design-system")
    credentials {
        username = System.getenv("GITHUB_ACTOR")
        password = System.getenv("GITHUB_TOKEN")
    }
}
```

Disponibilize `GITHUB_ACTOR` com seu usuário GitHub e `GITHUB_TOKEN` com um token clássico com acesso de leitura ao pacote (`read:packages`) ao processo do Gradle/Android Studio. Não inclua o token no repositório. Veja a [documentação do GitHub Packages](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry).

No `app/build.gradle.kts` do consumidor, adicione a versão publicada.

```kotlin
dependencies {
    implementation("dev.designsystem:designsystem:1.0.1")
}
```

Clique em **Sync Now** no Android Studio.

### Atualizar o projeto consumidor

Após publicar `1.0.2`, altere a dependência no consumidor e sincronize o Gradle.

```kotlin
implementation("dev.designsystem:designsystem:1.0.2")
```

A atualização da versão no consumidor é manual. O workflow publica a biblioteca quando uma nova tag é enviada.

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
