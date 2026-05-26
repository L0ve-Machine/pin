# High-Speed BruteForce Tester

## 概要

このツールは**教育目的専用**の高速パターンテストツールです。
Selenium WebDriverとJavaを使用して、6文字のアルファベットパターンを効率的にテストします。

**警告**: このツールは認可されたセキュリティテスト、CTF競技、または教育環境でのみ使用してください。

## 主要機能

- **並列処理**: 最大8スレッドで同時実行
- **JavaScript注入**: 高速な値設定
- **インクリメンタル入力**: Del/Backspaceキーで差分更新
- **色変化検出**: ボタンの色変化を自動検出
- **進捗モニタリング**: リアルタイムで進捗表示

## パフォーマンス

| 実装方式 | 予想処理速度 | 全パターン完了時間 |
|---------|------------|-----------------|
| 基本実装 | 10,000/秒 | 8.5時間 |
| 最適化版 | 100,000/秒 | 51分 |
| 4スレッド並列 | 400,000/秒 | 13分 |
| 8スレッド + JS注入 | 850,000/秒 | 6分 |

## セットアップ

### 必要要件

- Java 11以上
- Maven 3.6以上
- Chrome ブラウザ
- ChromeDriver（自動ダウンロード対応）

### インストール

1. リポジトリをクローン:
```bash
git clone <repository-url>
cd pin
```

2. 依存関係をインストール:
```bash
mvn clean install
```

3. ChromeDriverを自動ダウンロード:
```bash
mvn exec:java -Dexec.mainClass="io.github.bonigarcia.wdm.WebDriverManager" -Dexec.args="chromedriver"
```

## 使用方法

### 1. 設定ファイルの編集

`config.properties`を編集して対象サイトの設定を行います：

```properties
# ターゲットサイトの設定
target.url=https://your-target-site.com
input.selector=#password-field
button.selector=#submit-button

# パフォーマンス設定
thread.count=4
batch.size=100
```

### 2. 実行

#### コマンドライン実行:
```bash
mvn exec:java -Dexec.mainClass="com.bruteforce.BruteForceTester"
```

#### JARファイルから実行:
```bash
mvn package
java -jar target/bruteforce-tester-1.0.0-jar-with-dependencies.jar
```

#### パラメータ指定実行:
```bash
java -jar target/bruteforce-tester-1.0.0.jar \
  -url "https://example.com" \
  -threads 8 \
  -headless true
```

## 設定オプション

### 基本設定

| 設定項目 | 説明 | デフォルト値 |
|---------|-----|------------|
| target.url | テスト対象URL | https://example.com |
| input.selector | 入力フィールドのCSSセレクタ | #password |
| button.selector | ボタンのCSSセレクタ | #submit |
| thread.count | 並列スレッド数 | 4 |

### 高度な設定

| 設定項目 | 説明 | デフォルト値 |
|---------|-----|------------|
| use.javascript.injection | JS注入を使用 | true |
| use.incremental.input | インクリメンタル入力 | true |
| browser.headless | ヘッドレスモード | true |
| color.check.method | 色検出方法 | javascript |

## アーキテクチャ

```
BruteForceTester (Main)
    ├── PatternGenerator (パターン生成)
    │   ├── インクリメンタル生成
    │   └── バッチ処理
    ├── BrowserWorker (ブラウザ制御)
    │   ├── JavaScript注入
    │   ├── インクリメンタル入力
    │   └── 色変化検出
    └── ConfigLoader (設定管理)
```

## 最適化技術

1. **JavaScript直接注入**
   - DOM操作を回避し、値を直接設定

2. **インクリメンタル入力**
   - 前のパターンとの差分のみ更新

3. **並列処理**
   - 複数ブラウザインスタンスで範囲分割

4. **バッチ処理**
   - 複数パターンを一度にテスト

## トラブルシューティング

### ChromeDriverエラー
```bash
# 手動でドライバーをダウンロード
mvn dependency:get -Dartifact=org.seleniumhq.selenium:selenium-chrome-driver:4.15.0
```

### メモリ不足エラー
```bash
# ヒープサイズを増やして実行
java -Xmx4G -jar target/bruteforce-tester-1.0.0.jar
```

### タイムアウトエラー
```properties
# config.propertiesで調整
timeout.seconds=30
max.retries=5
```

## 開発

### ビルド
```bash
mvn clean compile
```

### テスト実行
```bash
mvn test
```

### パッケージング
```bash
mvn package
```

## セキュリティ上の注意

- このツールは教育目的のみで使用してください
- 対象サイトの利用規約を必ず確認してください
- 認可されていないサイトへの使用は違法です
- レート制限を守り、サーバーに負荷をかけないでください

## ライセンス

教育目的限定ライセンス - 商用利用禁止

## 免責事項

このツールの不正使用による一切の責任を負いません。
使用者は自己の責任において使用してください。