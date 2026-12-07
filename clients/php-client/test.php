<?php
$translation = "";
$error = "";
$inputText = $_POST["text"] ?? "How much does this cost?";
$sourceLang = $_POST["sourceLang"] ?? "English";

if ($_SERVER["REQUEST_METHOD"] === "POST") {
    $url = "http://localhost:8080/darija-translator/api/translate";
    $username = "student";
    $password = "darija123";

    $payload = json_encode([
        "text" => $inputText,
        "sourceLang" => $sourceLang
    ]);

    $ch = curl_init($url);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_POST, true);
    curl_setopt($ch, CURLOPT_POSTFIELDS, $payload);
    curl_setopt($ch, CURLOPT_HTTPAUTH, CURLAUTH_BASIC);
    curl_setopt($ch, CURLOPT_USERPWD, "$username:$password");
    curl_setopt($ch, CURLOPT_HTTPHEADER, [
        "Content-Type: application/json",
        "Accept: application/json"
    ]);

    $response = curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);

    if (curl_errno($ch)) {
        $error = "cURL Error: " . curl_error($ch);
    } else {
        $data = json_decode($response, true);
        if ($httpCode >= 200 && $httpCode < 300) {
            $translation = $data["darijaTranslation"] ?? $response;
        } else {
            $error = "HTTP $httpCode: " . ($data["error"] ?? $response);
        }
    }
    curl_close($ch);
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Darija PHP Client</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 500px; margin: 40px auto; }
        textarea, select, button { width: 100%; margin-top: 8px; padding: 8px; box-sizing: border-box; }
        .box { margin-top: 16px; padding: 12px; background: #f4f4f4; border-radius: 6px; }
        .err { background: #fee2e2; color: #991b1b; }
    </style>
</head>
<body>
<h2>PHP Client — Darija Translator</h2>
<form method="POST">
    <label>Source Language</label>
    <select name="sourceLang">
        <option value="English" <?= $sourceLang === "English" ? "selected" : "" ?>>English</option>
        <option value="French" <?= $sourceLang === "French" ? "selected" : "" ?>>French</option>
        <option value="Arabic" <?= $sourceLang === "Arabic" ? "selected" : "" ?>>Arabic</option>
    </select>

    <label>Text to Translate</label>
    <textarea name="text" rows="4"><?= htmlspecialchars($inputText) ?></textarea>

    <button type="submit">Translate</button>
</form>

<?php if ($translation): ?>
    <div class="box"><strong>Darija:</strong><br><?= nl2br(htmlspecialchars($translation)) ?></div>
<?php endif; ?>

<?php if ($error): ?>
    <div class="box err"><?= htmlspecialchars($error) ?></div>
<?php endif; ?>
</body>
</html>