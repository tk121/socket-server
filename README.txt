Socket Server Sample
====================

概要:
- 常駐 Java プロセスとして TCP ソケットを待ち受けします。
- 起動引数でポート番号を受け取ります。
- 1行JSONを受信し、1行JSONで応答します。

リクエスト例:
{"command":"PLAY","timestamp":"20260101 12:34:56"}

レスポンス例:
{"status":"OK","message":"received","command":"PLAY","timestamp":"20260101 12:34:56"}

ビルド:
  mvn package

起動:
  java -jar target/socket-server-1.0.0.jar 5000

タイムアウト指定あり:
  java -jar target/socket-server-1.0.0.jar 5000 30000

PowerShell送信例:
  $client = New-Object System.Net.Sockets.TcpClient("127.0.0.1", 5000)
  $stream = $client.GetStream()
  $writer = New-Object System.IO.StreamWriter($stream, [System.Text.Encoding]::UTF8)
  $reader = New-Object System.IO.StreamReader($stream, [System.Text.Encoding]::UTF8)
  $writer.AutoFlush = $true
  $writer.WriteLine('{"command":"PLAY","timestamp":"20260101 12:34:56"}')
  $response = $reader.ReadLine()
  Write-Host $response
  $reader.Close()
  $writer.Close()
  $stream.Close()
  $client.Close()

確認方法:
- サーバログに生受信文字列を出力しています。
- パース後の command / timestamp もログ出力します。
- 受信した command / timestamp をレスポンスにそのまま返します。
