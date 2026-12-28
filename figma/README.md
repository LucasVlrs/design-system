# Button e TopBar no Figma

O arquivo `code.js` é um gerador local de componentes editáveis para Figma Design.

## Executar

1. Abra o Figma Desktop e crie um arquivo de design.
2. Em **Plugins → Development → New plugin**, crie um plugin de Figma Design e salve-o em uma pasta.
3. Copie este `code.js` para a pasta do plugin, substituindo o arquivo indicado por `main` no `manifest.json`. Se o nome indicado for diferente, use esse nome para a cópia.
4. Execute o plugin em **Plugins → Development**.

O gerador cria uma página nova no arquivo aberto. Cada execução cria outra página.

## Resultado

- **Button** com tipos primary/secondary, tamanhos 36/44/52, estados enabled/disabled e posições de ícone none/left/right.
- Texto editável, opção de ocultar o texto e troca de ícone. Oculte o texto apenas quando houver ícone.
- O estado enabled usa uma transição de 120 ms enquanto o botão é pressionado. Teste no modo Present, segurando o botão.
- **TopBar** branca, altura 56, título em uma linha com reticências e controles independentes de voltar e ação.
- O controle de voltar usa a ação Back. A ação direita abre uma tela de exemplo, que pode ser substituída pela interação desejada.
- Uma página contém os componentes principais, ícones e uma área Preview com instâncias.

O gerador usa Inter e segue a referência visual fornecida. A largura inicial da TopBar é 360; redimensione a instância à largura da tela.
