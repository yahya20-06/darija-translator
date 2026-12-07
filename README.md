# Moroccan Darija Translator

A student project built to translate text into natural Moroccan Darija using a Jakarta EE 8 / WildFly 23 REST API backed by the Google Gemini API, paired with a Manifest V3 Chrome extension and a PHP client tested on XAMPP.

## Project Architecture

The project follows a decoupled client-server REST architecture so different clients can send HTTP/JSON requests to the same backend:

* **Clients:** Chrome Extension (Manifest V3), PHP client (`index.php` on XAMPP/Apache), and API testing tools like Postman or cURL
* **Backend (`WildFly 23` / Maven):** JAX-RS REST endpoint protected by HTTP Basic Authentication and CORS handling, calling the Google Gemini API to generate Darija translations
* **External LLM:** Google Gemini API (`generateContent`) for translating source text into Moroccan Darija

## Main Project Files

* **`BasicAuthFilter.java`** — Intercepts incoming requests to verify HTTP Basic Authentication credentials (and lets `OPTIONS` preflight requests through).
* **`CorsFilter.java`** — Adds CORS response headers so browser-based clients like the Chrome extension can talk to `localhost:8080`.
* **`TranslatorResource.java`** — Exposes the `/api/translate` REST endpoint, reads the JSON request (`text` and `sourceLang`), and returns the translation response.
* **`LlmTranslationService.java`** — Builds the Darija translation prompt, sends the request to the Gemini API, and extracts the translated text from the JSON response.
* **Chrome Extension (`manifest.json`, `popup.html`, `styles.css`, `popup.js`)** — Provides a popup UI with external CSS styling that sends `POST` requests with Basic Auth to the WildFly backend.
* **PHP Client (`test.php`)** — A lightweight web form using PHP `cURL` to test the REST API from XAMPP.

## Setup & Running Locally

### 1. Backend (WildFly 23 in IntelliJ IDEA)
1. Add your Gemini API key in `LlmTranslationService.java` (do not commit real API keys to GitHub).
2. Build the WAR artifact in IntelliJ IDEA and deploy it to WildFly 23 (`http://localhost:8080/darija-translator/api/translate`).

### 2. Chrome Extension
1. Open `chrome://extensions` and enable **Developer mode**.
2. Click **Load unpacked** and select the extension folder containing `manifest.json`, `popup.html`, `styles.css`, and `popup.js`.
3. Click the extension icon in the toolbar to translate text.

### 3. PHP Client (XAMPP)
1. Copy `test.php` into your XAMPP `htdocs` folder (for example, `C:\xampp\htdocs\darija-client\index.php`).
2. Start **Apache** in the XAMPP Control Panel while WildFly is running.
3. Open `http://localhost/darija-client/` in your browser to test translations.
