chrome.runtime.onInstalled.addListener(() => {
    chrome.contextMenus.create({
        id: "translate-to-darija",
        title: "Translate to Darija",
        contexts: ["selection"]
    });
});

chrome.contextMenus.onClicked.addListener((info, tab) => {
    if (info.menuItemId === "translate-to-darija" && info.selectionText) {
        chrome.storage.local.set({ selectedText: info.selectionText });
        if (tab && typeof tab.windowId === "number") {
            chrome.sidePanel.open({ windowId: tab.windowId });
        }
    }
});