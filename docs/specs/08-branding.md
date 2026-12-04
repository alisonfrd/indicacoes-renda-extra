# 08 — Nome e identidade do app

Branch: `feat/app-branding` · Orçamento: 30 min

## Escopo
- Nome do app nas duas plataformas: **Ton REX**
- Ícone de launcher nas duas plataformas, a partir de `rex-icon-1024.png` (REX em branco + dinossauro verde sobre fundo `#20262A`)

### Android (`androidApp`)
- `res/values/strings.xml`: `app_name` passa de `indicacoes-kmp` para `Ton REX`
- Ícone adaptativo em `mipmap-anydpi-v26`, substituindo o robô padrão:
  - `background`: cor sólida `#20262A` (a arte não tem alfa; usar cor evita depender do recorte)
  - `foreground`: a arte (REX + dino) recortada do fundo e **contida na zona segura**
- PNGs de fallback em `mipmap-{m,h,xh,xxh,xxxh}dpi` para API < 26, incluindo as variantes `_round`

### iOS (`iosApp`)
- `Assets.xcassets/AppIcon.appiconset/app-icon-1024.png`: 1024×1024, **sem canal alfa**,
  reenquadrado — a arte original tem muita margem vertical (o logo é horizontal num quadrado),
  então o logo é ampliado para ~84% da largura sobre o mesmo `#20262A`
- Nome exibido: `INFOPLIST_KEY_CFBundleDisplayName = "Ton REX"` no target (o projeto usa `GENERATE_INFOPLIST_FILE = YES`, então o nome não vem do `Info.plist` versionado)

## Regras
1. **Zona segura no Android:** o ícone adaptativo é recortado por máscaras do sistema (círculo,
   squircle, etc.) e só os 66dp centrais de 108dp são sempre visíveis. A arte é larga ("REX" +
   dino ocupam quase toda a largura), então usá-la em tela cheia corta as letras. O logo entra
   **inscrito no círculo** de 66dp: com proporção ~1,9:1, isso dá largura de ~54% do canvas de
   108dp. Menor do que caberia num ícone quadrado, mas é o que garante não cortar em máscara
   nenhuma.
2. **Sem alfa no ícone do iOS:** a App Store rejeita ícone com transparência. A arte de origem já
   é RGB sem alfa; qualquer reprocessamento deve preservar isso.
3. **Título da tela não muda:** a barra superior continua "Indicações" (`app_title`). "Ton REX" é
   o nome do produto no launcher, não o título da tela.
4. **A arte é a fonte única:** nada de redesenhar o logo em vetor. Os tamanhos saem todos de
   `rex-icon-1024.png` por redução.

## Fora do escopo
Splash screen, ícone monocromático do Android 13 (`<monochrome>`), ícone temático do iOS
(variantes dark/tinted do `Contents.json` seguem sem arquivo próprio), logo dentro da tela,
tema escuro.

## Aceite
- [ ] Launcher do Android mostra "Ton REX" e o ícone novo, sem cortar as letras em máscara circular
- [ ] Launcher do iOS mostra "Ton REX" e o ícone novo
- [ ] `:androidApp:assembleDebug` e `:shared:linkDebugFrameworkIosSimulatorArm64` continuam passando
- [ ] A barra superior do app continua "Indicações"
