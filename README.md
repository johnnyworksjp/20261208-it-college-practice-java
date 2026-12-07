# DM送付対象を選ぶJava演習

## このプロジェクトについて

ITスクールでJavaを学ぶ生徒向けの演習です。CSVから読み込まれた顧客一覧を使い、ダイレクトメール（DM）の送付対象となる顧客のIDを返す処理を実装します。Javaのリストから必要なデータを取り出し、入力データを使って自分の実装結果をコンソールで確認できるようになることが目標です。CSVの読み込みと結果の表示は用意されています。

## 1. Pleiades日本語版Eclipseに取り込む

Java 17に対応したPleiades日本語版EclipseとJDK 17以降を使います。

1. Eclipseを起動し、演習に使うワークスペースを開きます。
2. メニューバーの **ファイル → インポート** を選びます。
3. **一般** を展開して **既存プロジェクトをワークスペースへ** を選び、**次へ** を押します。
4. **ルート・ディレクトリーの選択** の横にある **参照** を押し、このREADMEと `.project` が入っているフォルダーを選びます。
5. **プロジェクト** 欄に `orderservice` が表示され、チェックが入っていることを確認します。元のフォルダーで作業する場合は **プロジェクトをワークスペースにコピー** のチェックを外します。
6. **完了** を押し、左側の **パッケージ・エクスプローラー** に `orderservice` が表示されることを確認します。

## 2. 初回の動作を確認する

1. メニューバーの **実行 → 実行の構成** を開きます。
2. 左側の **Java アプリケーション** を展開し、**DM Target Exercise** を選びます。
3. 右下の **実行** ボタンを押します。付属の [customer_list.csv](data/customer_list.csv) が読み込まれます。
4. 画面下部の **コンソール** に、出力が次の1行だけ表示されれば初回の動作確認は完了です。

   ```text
   customerId
   ```

   `customerId` は結果欄の見出しです。配布時点では顧客IDの行は表示されません。コンソール上部の「<終了>」は実行が終わったことを示します。

## 3. 演習ファイルを編集して再実行する

1. **パッケージ・エクスプローラー** で **orderservice → src → jp.co.example.sales.logic** を開きます。
2. [TargetSelector.java](src/jp/co/example/sales/logic/TargetSelector.java) をダブルクリックし、`selectTargets` メソッドの `TODO` を実装します。
3. `Ctrl+S` で保存します。
4. ツールバーの緑色の **実行** ボタン右側の **▼** から **DM Target Exercise** を選び、**コンソール** で結果を確認します。メニューの **実行 → 実行の構成** からも同じ設定で再実行できます。

## Excelで編集したCSVを使う

1. 日本語環境のWindows版Excelで **データ → テキスト/CSVから** を選び、`data/customer_list.csv` を取り込みます。元のファイルの文字コードは **65001（UTF-8）**、区切り記号は **コンマ** を選びます。Shift_JISのファイルを開く場合は **932（日本語 Shift-JIS）** を選びます。
2. 顧客IDと郵便番号は、先頭の `0` を保持するために取り込み時にテキスト型にします。生年月日と最終購入日もテキスト型にすると、元の表記のまま編集できます。 [Excelで先頭のゼロを保持する方法](https://support.microsoft.com/ja-jp/excel/keeping-leading-zeros-and-large-numbers)
3. **名前を付けて保存** で、編集したデータを `data/my-customers.csv` として保存します。日本語環境のWindows版Excelでは **CSV（コンマ区切り） (*.csv)** でShift_JIS（CP932）として保存できます。パーサーはサンプルと同じBOM付きUTF-8にも対応します。 [ExcelのCSV保存手順](https://support.microsoft.com/ja-jp/excel/save-a-workbook-to-text-format-txt-or-csv)
4. Eclipseの **実行 → 実行の構成 → Java アプリケーション → DM Target Exercise** を開きます。**引数** タブの **プログラム引数** に `data/my-customers.csv` を入力し、**実行** を押します。空白を含むパスは `"data/my customers.csv"` のように二重引用符で囲みます。サンプルに戻すときは `data/customer_list.csv` を指定します。

CSVの1行目には、サンプルと同じ列名を同じ順番で残します。

## 実行時に困ったとき

- **`DM Target Exercise` が表示されない。** パッケージ・エクスプローラーで **orderservice → src → jp.co.example.sales → DirectMailApp.java** を右クリックし、**実行 → Java アプリケーション** を選びます。引数なしでサンプルCSVを読み込みます。
- **ビルド・パスに `JavaSE-17` のエラーが出る。** **ウィンドウ → 設定 → Java → インストール済みの JRE** でJDKを追加し、**実行環境** の `JavaSE-17` に使用するJDKを設定します。
- **CSVを読み込めない。** コンソールのエラーを確認し、引数のファイルパス、保存時の文字コード（CP932またはBOM付きUTF-8）、ヘッダーの列名と列順を確認します。エラーにレコード番号が出た場合は、ヘッダーを1番として数えます。

## オプション：PowerShellから実行する

プロジェクトのフォルダーで実行します。`java` と `javac` が使える環境では、コマンドがJavaソースをコンパイルしてから実行します。

```powershell
.\run.cmd
.\run.cmd '.\data\my-customers.csv'
```

引数なしでは `data/customer_list.csv` を読み込みます。
