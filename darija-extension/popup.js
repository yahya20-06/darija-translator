const API_URL = "http://localhost:8080/darija-translator/api/translate";
const AUTH_HEADER = "Basic " + btoa("student:darija123");

async function translateText(text, sourceLang) {
    const resultDiv = document.getElementById("result");
    resultDiv.textContent = "Translating...";

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": AUTH_HEADER
            },
            body: JSON.stringify({ text, sourceLang })
        });

        const data = await response.json();
        if (!response.ok) {
            resultDiv.textContent = "Error (" + response.status + "): " + (data.error || "Request failed");
            return;
        }

        resultDiv.textContent = data.darijaTranslation || JSON.stringify(data);
    } catch (err) {
        resultDiv.textContent = "Network/CORS error: " + err.message;
    }
}

async function loadSelectedText() {
    const inputEl = document.getElementById("inputText");
    const sourceLangEl = document.getElementById("sourceLang");

    try {
        const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
        if (!tab || !tab.id || !tab.url || tab.url.startsWith("chrome://")) {
            return;
        }

        const results = await chrome.scripting.executeScript({
            target: { tabId: tab.id },
            func: () => window.getSelection ? window.getSelection().toString() : ""
        });

        const selectedText = results?.[0]?.result?.trim();
        if (selectedText) {
            inputEl.value = selectedText;
            navigator.clipboard?.writeText(selectedText).catch(() => {});
            await translateText(selectedText, sourceLangEl.value);
        }
    } catch (err) {
        console.warn("Could not read selected text:", err);
    }
}

document.addEventListener("DOMContentLoaded", loadSelectedText);

document.getElementById("translateBtn").addEventListener("click", async () => {
    const text = document.getElementById("inputText").value.trim();
    const sourceLang = document.getElementById("sourceLang").value;
    const resultDiv = document.getElementById("result");

    if (!text) {
        resultDiv.textContent = "Please enter text to translate.";
        return;
    }

    await translateText(text, sourceLang);
});
