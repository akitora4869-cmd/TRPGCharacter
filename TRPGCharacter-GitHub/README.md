# TRPGCharacter

Paper 1.20.1 / Java 17 向けの CoC第6版キャラクターシートプラグインです。

## 主な機能

- `/status` で探索者シートを本として開く
- `/status give` で右クリック可能な探索者シート本を受け取る
- STR / CON / POW / DEX / APP / SIZ / INT / EDU をクリックして変更
- 能力値は `[判定]` から「能力値×5」の 1d100 判定
- HP / MP / SAN初期値 / アイデア / 幸運 / 知識を自動計算
- 戦闘技能を除いたCoC第6版の技能を広く収録
- 技能名・初期値・分類を `skills.yml` から変更可能
- 技能値をクリックして変更・1d100判定
- プレイヤーごとに `players.yml` へ保存
- `/roll 1d100`、`/roll 2d6` などの通常ダイス
- GitHub ActionsでJARを自動ビルド

## コマンド

- `/status` : 探索者シートを開く
- `/status give` : 探索者シート本を受け取る
- `/status reload` : config.yml / skills.yml / players.yml を再読み込み（OP）
- `/roll <XdY>` : ダイスを振る

## skills.yml の編集

例:

```yaml
skills:
  spot_hidden:
    name: "目星"
    default: 25
    category: "探索"
```

能力値式も使えます。

```yaml
  own_language:
    name: "母国語"
    default: "EDU*5"
    category: "言語"
```

独自技能を追加する場合:

```yaml
  drone:
    name: "ドローン操作"
    default: 1
    category: "技術"
```

保存後、サーバー内で `/status reload` を実行してください。

## GitHubでJARを作る

このZIPを解凍し、中身をGitHubリポジトリの**ルート**へアップロードしてください。

正しい配置:

```text
リポジトリ/
├─ .github/
│  └─ workflows/
│     └─ build.yml
├─ pom.xml
├─ README.md
└─ src/
```

GitHubの `Actions` → `Build TRPGCharacter` から実行できます。
成功後、Artifacts の `TRPGCharacter-Paper-1.20.1` からJARを取得できます。

## サーバーへの導入

1. Paper 1.20.1 / Java 17 サーバーを停止
2. JARを `plugins` フォルダへ入れる
3. サーバー起動
4. `/status` で動作確認

初回起動時に以下が生成されます。

```text
plugins/TRPGCharacter/
├─ config.yml
├─ skills.yml
└─ players.yml
```

## 注意

現在の `SAN` 表示は「POW×5で求めた初期SAN値」です。
セッション中に増減する「現在SAN値」の管理は次版で追加可能です。
