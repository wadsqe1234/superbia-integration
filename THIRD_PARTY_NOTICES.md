# Third-party notices

## pinyin-data (mozillazg)

The bundled pinyin dictionary `src/main/resources/assets/superbia_integration/pinyin/mandarin.tsv`
(a copy of its license is also shipped as
`assets/superbia_integration/pinyin/LICENSE-pinyin-data.txt`) is generated from the merged
`pinyin.txt` of the **pinyin-data** project:

- Source: https://github.com/mozillazg/pinyin-data (file `pinyin.txt`, retrieved via
  `https://cdn.jsdelivr.net/gh/mozillazg/pinyin-data@master/pinyin.txt` on 2026-12-22;
  985,564 bytes, SHA-256 `5242bb4fb1efe352a9eeda8276c00cb6a503560f2c4a579382e9e2691e9846dc`)
- License: MIT (verified from the repository `LICENSE` file, copyright (c) 2016 mozillazg)

Changes made for this add-on: tone marks were removed, `ü` was mapped to `v`, readings were
lowercased and deduplicated, and the data was restricted to CJK Unified Ideographs
(U+3400–U+4DBF, U+4E00–U+9FFF) plus U+3007, emitted as one line per character:
`<char>\t<reading>[,<reading>...]`. The merged `pinyin.txt` itself combines data derived from
Unicode's Unihan database (kMandarin, kHanyuPinyin, kXHC1983, kHanyuPinlu, kTGHZ2013) and
other sources described in the pinyin-data README; the upstream MIT license covers the
`pinyin-data` project's merged file.

```
The MIT License (MIT)

Copyright (c) 2016 mozillazg

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
