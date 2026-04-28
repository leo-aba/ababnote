const API_BASE_URL = "http://192.168.43.11:8080";
const NOTE_ENDPOINT = `${API_BASE_URL}/note`;

const noteContent = document.getElementById("noteContent");
const saveButton = document.getElementById("saveButton");
const reloadButton = document.getElementById("reloadButton");
const statusText = document.getElementById("statusText");
const updatedAtText = document.getElementById("updatedAtText");

async function loadNote() {
    setStatus("正在读取便签...");
    try {
        const response = await fetch(NOTE_ENDPOINT);
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const data = await response.text();
        noteContent.value = data ?? "";
        updatedAtText.textContent = "已读取当前内容";
        setStatus("已读取");
    } catch (error) {
        setStatus(`读取失败：${error.message}`);
    }
}

async function saveNote() {
    setStatus("正在保存...");
    saveButton.disabled = true;

    try {
        const response = await fetch(NOTE_ENDPOINT, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                note: noteContent.value
            })
        });

        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        await response.text();
        updatedAtText.textContent = `保存于 ${new Date().toLocaleString("zh-CN", {
            hour12: false
        })}`;
        setStatus("保存成功");
    } catch (error) {
        setStatus(`保存失败：${error.message}`);
    } finally {
        saveButton.disabled = false;
    }
}

function setStatus(text) {
    statusText.textContent = text;
}

function formatTime(value) {
    if (!value) {
        return "未同步";
    }

    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return value;
    }

    return `更新于 ${date.toLocaleString("zh-CN", {
        hour12: false
    })}`;
}

saveButton.addEventListener("click", saveNote);
reloadButton.addEventListener("click", loadNote);

loadNote();
