const API_BASE_URL = "http://121.196.216.104:8080";
const WS_BASE_URL = "ws://121.196.216.104:8080/ws/note";
const LOGIN_ENDPOINT = `${API_BASE_URL}/auth/login`;
const REGISTER_ENDPOINT = `${API_BASE_URL}/auth/register`;
const CHANGE_PASSWORD_ENDPOINT = `${API_BASE_URL}/auth/change-password`;
const NOTE_ENDPOINT = `${API_BASE_URL}/note`;
const SESSION_KEY = "ababNoteSession";

const loginPanel = document.getElementById("loginPanel");
const notePanel = document.getElementById("notePanel");
const accountPanel = document.getElementById("accountPanel");
const userNameInput = document.getElementById("userName");
const passwordInput = document.getElementById("password");
const loginButton = document.getElementById("loginButton");
const registerButton = document.getElementById("registerButton");
const accountButton = document.getElementById("accountButton");
const logoutButton = document.getElementById("logoutButton");
const oldPasswordInput = document.getElementById("oldPassword");
const newPasswordInput = document.getElementById("newPassword");
const confirmPasswordInput = document.getElementById("confirmPassword");
const changePasswordButton = document.getElementById("changePasswordButton");
const noteContent = document.getElementById("noteContent");
const saveButton = document.getElementById("saveButton");
const reloadButton = document.getElementById("reloadButton");
const statusText = document.getElementById("statusText");
const updatedAtText = document.getElementById("updatedAtText");
const userInfoText = document.getElementById("userInfoText");
const accountUserText = document.getElementById("accountUserText");

let session = loadSession();
let accountPanelVisible = false;
let socket = null;

async function login() {
    const userName = userNameInput.value.trim();
    const userPassword = passwordInput.value;
    if (!userName || !userPassword) {
        setStatus("请输入用户名和密码");
        return;
    }

    setStatus("正在登录...");
    loginButton.disabled = true;

    try {
        const response = await fetch(LOGIN_ENDPOINT, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ userName, userPassword })
        });

        if (!response.ok) {
            throw new Error(await extractError(response));
        }

        session = await response.json();
        localStorage.setItem(SESSION_KEY, JSON.stringify(session));
        passwordInput.value = "";
        renderSession();
        connectWebSocket();
        await loadNote();
    } catch (error) {
        setStatus(`登录失败：${error.message}`);
    } finally {
        loginButton.disabled = false;
    }
}

async function register() {
    const userName = userNameInput.value.trim();
    const userPassword = passwordInput.value;
    if (!userName || !userPassword) {
        setStatus("请输入用户名和密码");
        return;
    }

    setStatus("正在注册...");
    loginButton.disabled = true;
    registerButton.disabled = true;

    try {
        const response = await fetch(REGISTER_ENDPOINT, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ userName, userPassword })
        });

        if (!response.ok) {
            throw new Error(await extractError(response));
        }

        const message = await response.text();
        setStatus(message || "注册成功，请登录");
    } catch (error) {
        setStatus(`注册失败：${error.message}`);
    } finally {
        loginButton.disabled = false;
        registerButton.disabled = false;
    }
}

async function loadNote() {
    if (!session?.token) {
        renderSession();
        return;
    }

    setStatus("正在读取便签...");
    try {
        const authorizedResponse = await fetch(NOTE_ENDPOINT, {
            headers: {
                "Authorization": `Bearer ${session.token}`
            }
        });
        if (!authorizedResponse.ok) {
            throw new Error(await extractError(authorizedResponse));
        }

        const data = await authorizedResponse.text();
        noteContent.value = data ?? "";
        updatedAtText.textContent = "已读取当前内容";
        setStatus("已读取");
    } catch (error) {
        handleRequestError("读取失败", error);
    }
}

async function saveNote() {
    if (!session?.token) {
        renderSession();
        return;
    }

    setStatus("正在保存...");
    saveButton.disabled = true;

    try {
        const response = await fetch(NOTE_ENDPOINT, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${session.token}`
            },
            body: JSON.stringify({
                note: noteContent.value
            })
        });

        if (!response.ok) {
            throw new Error(await extractError(response));
        }

        await response.text();
        updatedAtText.textContent = `保存于 ${new Date().toLocaleString("zh-CN", {
            hour12: false
        })}`;
        setStatus("保存成功");
    } catch (error) {
        handleRequestError("保存失败", error);
    } finally {
        saveButton.disabled = false;
    }
}

async function changePassword() {
    if (!session?.token) {
        renderSession();
        return;
    }

    const oldPassword = oldPasswordInput.value;
    const newPassword = newPasswordInput.value;
    const confirmPassword = confirmPasswordInput.value;
    if (!oldPassword || !newPassword) {
        setStatus("请输入旧密码和新密码");
        return;
    }
    if (newPassword !== confirmPassword) {
        setStatus("两次输入的新密码不一致");
        return;
    }

    setStatus("正在修改密码...");
    changePasswordButton.disabled = true;

    try {
        const response = await fetch(CHANGE_PASSWORD_ENDPOINT, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${session.token}`
            },
            body: JSON.stringify({ oldPassword, newPassword })
        });

        if (!response.ok) {
            throw new Error(await extractError(response));
        }

        const message = await response.text();
        logout();
        setStatus(message || "密码修改成功，请重新登录");
    } catch (error) {
        handleRequestError("修改密码失败", error);
    } finally {
        changePasswordButton.disabled = false;
    }
}

function logout() {
    disconnectWebSocket();
    session = null;
    accountPanelVisible = false;
    localStorage.removeItem(SESSION_KEY);
    noteContent.value = "";
    updatedAtText.textContent = "未同步";
    oldPasswordInput.value = "";
    newPasswordInput.value = "";
    confirmPasswordInput.value = "";
    setStatus("请先登录");
    renderSession();
}

function toggleAccountPanel() {
    accountPanelVisible = !accountPanelVisible;
    renderSession();
}

function connectWebSocket() {
    if (!session?.token) {
        return;
    }

    disconnectWebSocket(false);
    socket = new WebSocket(`${WS_BASE_URL}?token=${encodeURIComponent(session.token)}`);

    socket.onmessage = (event) => {
        try {
            const payload = JSON.parse(event.data);
            if (payload.type === "note_updated") {
                noteContent.value = payload.note ?? "";
                updatedAtText.textContent = "已实时同步";
                setStatus("已同步");
            }
        } catch (error) {
            setStatus("实时同步消息解析失败");
        }
    };

    socket.onclose = () => {
        socket = null;
        if (session?.token) {
            setTimeout(() => {
                if (session?.token && !socket) {
                    connectWebSocket();
                }
            }, 3000);
        }
    };
}

function disconnectWebSocket(clearReference = true) {
    if (socket) {
        try {
            socket.onclose = null;
            socket.close();
        } catch (error) {
        }
    }
    if (clearReference) {
        socket = null;
    }
}

function renderSession() {
    const loggedIn = Boolean(session?.token);
    loginPanel.classList.toggle("hidden", loggedIn);
    notePanel.classList.toggle("hidden", !loggedIn);
    accountButton.classList.toggle("hidden", !loggedIn);
    logoutButton.classList.toggle("hidden", !loggedIn);
    accountPanel.classList.toggle("hidden", !loggedIn || !accountPanelVisible);
    userInfoText.textContent = loggedIn ? `当前用户：${session.userName}` : "";
    accountUserText.textContent = loggedIn ? `账户：${session.userName}` : "";
    accountButton.textContent = accountPanelVisible ? "收起" : "账户";

    if (!loggedIn) {
        setStatus("请先登录");
    }
}

function loadSession() {
    try {
        const raw = localStorage.getItem(SESSION_KEY);
        return raw ? JSON.parse(raw) : null;
    } catch (error) {
        return null;
    }
}

async function extractError(response) {
    try {
        const payload = await response.json();
        return payload.message || `HTTP ${response.status}`;
    } catch (error) {
        return `HTTP ${response.status}`;
    }
}

function handleRequestError(prefix, error) {
    if (String(error.message).includes("失效") || String(error.message).includes("未登录")) {
        logout();
    }
    setStatus(`${prefix}：${error.message}`);
}

function setStatus(text) {
    statusText.textContent = text;
}

loginButton.addEventListener("click", login);
registerButton.addEventListener("click", register);
accountButton.addEventListener("click", toggleAccountPanel);
logoutButton.addEventListener("click", logout);
changePasswordButton.addEventListener("click", changePassword);
saveButton.addEventListener("click", saveNote);
reloadButton.addEventListener("click", loadNote);
passwordInput.addEventListener("keydown", (event) => {
    if (event.key === "Enter") {
        login();
    }
});
confirmPasswordInput.addEventListener("keydown", (event) => {
    if (event.key === "Enter") {
        changePassword();
    }
});

renderSession();
if (session?.token) {
    connectWebSocket();
    loadNote();
}
