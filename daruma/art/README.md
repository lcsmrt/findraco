# Arte do daruma

Os sprites que o app serve ficam em `web/public/sprites/<animal>-<humor>.svg`. São pixel art
32×32 numa área de 40×40, desenhada como `<rect>`s, e o LibreSprite não abre SVG. Esta pasta
é onde a arte é editada.

```
art/
  src/      .ase do LibreSprite: a fonte de verdade, versionada
  export/   PNGs intermediários, gerados (fora do git)
  tools/    sprites.py: a conversão SVG <-> PNG
```

## Editar um sprite

Só os `.ase` em `src/` são editados à mão, no LibreSprite. O resto é gerado (a partir de `daruma/`):

- `python3 art/tools/sprites.py build [nome...]`: `.ase` → PNG (LibreSprite em modo batch) → SVG
  em `web/public/sprites/`. É o comando depois de cada edição.
- `python3 art/tools/sprites.py init [nome...]`: cria o `.ase` a partir do SVG atual. Não
  sobrescreve um `.ase` que já existe.
- `svg2png` / `png2svg`: as etapas soltas, com `export/` como pasta de troca.

Sem nome, os comandos convertem todos os sprites.

## Regras do desenho

- 40×40, sem redimensionar a tela.
- Cada pixel é opaco ou vazio: semitransparência é recusada.
- Um frame só: animação ainda não tem saída (vai virar spritesheet).
- O `png2svg` mantém o cabeçalho e a `<desc>` do SVG que já existe (a `<desc>` é o texto
  alternativo). Num sprite novo, ajuste a `<desc>` à mão depois de gerar.

## Conferir

`python3 art/tools/sprites.py check` confere que todo SVG sobrevive à ida e volta sem mudar
um byte.
