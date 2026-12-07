# reloop-api

不要になったアイテムの無償譲渡・物々交換を通じて、地域内でのリユースを促進する Web アプリケーション「ReLoop」のバックエンド API。

## 解決したい課題

引っ越しや買い替えで不要になった品物は、処分に費用や手間がかかることがあります。フリマサービスで売る場合も、価格設定や梱包、発送が必要です。ReLoop は無償譲渡と物々交換を通じて、まだ使える品物を必要とする人に手軽に届けることを目指します。

## 主な機能

- Firebase 認証を利用したアカウント登録とプロフィール管理
- アイテムの出品・編集・検索、画像管理、お気に入り登録、通報
- 無償譲渡・物々交換の申請、承認・拒否・撤回、手渡しや配送での取引管理
- 個別メッセージとお知らせ

## 開発環境

- Java 17
- Maven
- Spring Boot 3.2.5
- Spring Data JPA
- PostgreSQL
- OpenAPI 3
- Knife4j 4.5.0

## ビルド

```bash
mvn clean verify
```

## ローカル起動

新規の PostgreSQL データベースに [テーブル定義](docs/database/schema.sql) を適用し、次の環境変数を設定します。

| 環境変数 | 用途 |
| --- | --- |
| `DATABASE_JDBC_URL` | PostgreSQL の JDBC URL |
| `DATABASE_USER` | PostgreSQL のユーザー名 |
| `DATABASE_PASSWORD` | PostgreSQL のパスワード |
| `FIREBASE_PROJECT_ID` | Firebase プロジェクト ID |
| `PORT` | API の待ち受けポート（既定値は `8081`） |
| `R2_ENDPOINT` | R2 の S3 互換 API エンドポイント |
| `R2_BUCKET_NAME` | 画像を保存するバケット名 |
| `R2_PUBLIC_URL` | 画像配信用のベース URL |
| `R2_ACCESS_KEY_ID` | R2 アクセスキー ID |
| `R2_SECRET_ACCESS_KEY` | R2 シークレットアクセスキー |

```bash
mvn spring-boot:run
```

## API ドキュメント

`local` プロファイルで API ドキュメントを利用できます。

| 用途 | URL |
| --- | --- |
| Knife4j | `http://127.0.0.1:8081/doc.html` |

## ディレクトリ構成

HTTP リクエストは `controller/` で受け付け、業務処理は `service/`、データベースへのアクセスは `repository/` が担当します。API の入出力型は `form/` にまとめます。

```text
reloop-api/
├── src/
│   └── main/
│       └── java/com/reloop/api/
│           ├── common/                       # 共通レスポンス、エラーコード、列挙型
│           ├── config/                       # OpenAPI や Spring MVC の設定
│           ├── controller/                   # REST API のエンドポイント
│           ├── entity/                       # JPA エンティティ
│           ├── form/
│           │   ├── request/                  # API のリクエスト型
│           │   └── response/                 # API のレスポンス型
│           ├── repository/                   # データベースへのアクセス
│           ├── security/                     # Firebase ID トークンの検証と認証情報
│           ├── service/                      # 業務処理
│           └── ReLoopApiApplication.java    # アプリケーションの起動クラス
├── pom.xml                                   # Maven の依存関係とビルド設定
└── README.md
```

---

## Git 運用

機能や修正ごとにコミットし、Conventional Commits を参考に接頭辞を使い分けます。

- `feat` — 新機能の追加
- `fix` — 不具合の修正
- `refactor` — リファクタリング
- `style` — スタイル・表示に関する変更
- `docs` — ドキュメントの変更
- `test` — テストの追加・修正
- `chore` — 設定・依存関係などの変更
- `ci` — CI関連の変更

---

## アプリ画面

![ReLoop のアプリ画面](https://pub-34bffbfe0991467ca4ae6cf5fea8989d.r2.dev/review/2026120803313.png)

## システム構成図

![ReLoop システム構成図](https://pub-34bffbfe0991467ca4ae6cf5fea8989d.r2.dev/review/20261207234908.png)

## 取引フロー図

![無償譲渡・直接手渡しの取引フロー](https://pub-34bffbfe0991467ca4ae6cf5fea8989d.r2.dev/review/20261207234957.png)

![物々交換・直接手渡しの取引フロー](https://pub-34bffbfe0991467ca4ae6cf5fea8989d.r2.dev/review/20261207235018.png)

![無償譲渡・配送の取引フロー](https://pub-34bffbfe0991467ca4ae6cf5fea8989d.r2.dev/review/20261207235038.png)

![物々交換・配送の取引フロー](https://pub-34bffbfe0991467ca4ae6cf5fea8989d.r2.dev/review/20261207235117.png)

## 関連リポジトリ

- [フロントエンド（reloop-web）](https://github.com/RyuApps/reloop-web)
