const API_URL = "http://localhost:8080/darija-translator/api/translate";
const AUTH_HEADER = "Basic " + btoa("student:darija123");

document.getElementById("translateBtn").addEventListener("click", async () => {
    const text = document.getElementById("inputText").value.trim();
    const sourceLang = document.getElementById("sourceLang").value;
    const resultDiv = document.getElementById("result");

    if (!text) {
        resultDiv.textContent = "Please enter text to translate.";
        return;
    }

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
});