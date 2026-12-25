# Bundled emoji fonts

The emoji fonts in `feature/ime/src/main/assets/emoji_fonts/` were built for Kiebord with
`tools/emoji/build_font.py`. Each font is a colour bitmap (CBDT) font with AndroidX
EmojiCompat metadata.

| Font | Artwork | Licence |
|---|---|---|
| `emoji_noto.ttf` | Noto Emoji by Google (2D, 128 px) and region-flags (public domain) | SIL Open Font License 1.1 (`Noto-OFL-1.1.txt`) |
| `emoji_noto3d.ttf` | Noto Emoji 3D by Google (128 px) | Apache License 2.0, https://www.apache.org/licenses/LICENSE-2.0 |

The artwork was resized to 128 px and compressed with libimagequant (256-colour palette with
smooth transparency); nothing else was changed.
