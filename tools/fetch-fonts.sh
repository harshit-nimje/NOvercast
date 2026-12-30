#!/usr/bin/env bash
# Downloads the OFL fonts (pinned commit, checksum verified). Run before building.
set -euo pipefail
cd "$(dirname "$0")/.."
curl -sfL 'https://raw.githubusercontent.com/google/fonts/d50d12f162efc7bde4ce60f64b03949c56c9f317/ofl/doto/Doto%5BROND,wght%5D.ttf' -o app/src/main/res/font/doto.ttf
echo '6f4fe7d37853b91df3698daa84cde2dbe1c9695d88c986e6510134910337d426  app/src/main/res/font/doto.ttf' | sha256sum -c -
curl -sfL 'https://raw.githubusercontent.com/google/fonts/d50d12f162efc7bde4ce60f64b03949c56c9f317/ofl/geist/Geist%5Bwght%5D.ttf' -o app/src/main/res/font/geist.ttf
echo '73894e0448cae90a92b6c2f8732b7bb9acb7b94c418bff559dad4a18e1de9659  app/src/main/res/font/geist.ttf' | sha256sum -c -
curl -sfL 'https://raw.githubusercontent.com/google/fonts/d50d12f162efc7bde4ce60f64b03949c56c9f317/ofl/geistmono/GeistMono%5Bwght%5D.ttf' -o app/src/main/res/font/geist_mono.ttf
echo 'd00e590b8eb3a59acc329b2d044fd143ae935090b7da33199ebee27cc7de8196  app/src/main/res/font/geist_mono.ttf' | sha256sum -c -
