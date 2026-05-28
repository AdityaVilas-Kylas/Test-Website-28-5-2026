const API_BASE_URL = "http://localhost:8080";

const createUserForm = document.getElementById("createUserForm");
const updateUserForm = document.getElementById("updateUserForm");
const refreshUsersButton = document.getElementById("refreshUsersButton");
const usersTableBody = document.getElementById("usersTableBody");
const message = document.getElementById("message");

let currentUsers = [];

createUserForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const user = {
        name: document.getElementById("createName").value,
        email: document.getElementById("createEmail").value,
        gender: document.getElementById("createGender").value,
        status: document.getElementById("createStatus").value
    };

    const createdUser = await sendUserRequest("/users", "POST", user, "User created.");

    if (createdUser) {
        currentUsers = [createdUser, ...currentUsers];
        renderUsers(currentUsers);
        createUserForm.reset();
    }
});

updateUserForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const userId = document.getElementById("updateId").value;
    const user = {
        name: document.getElementById("updateName").value,
        email: document.getElementById("updateEmail").value,
        gender: document.getElementById("updateGender").value,
        status: document.getElementById("updateStatus").value
    };

    const updatedUser = await sendUserRequest(`/users/${userId}`, "PUT", user, "User updated.");

    if (updatedUser) {
        currentUsers = currentUsers.map((user) => {
            if (String(user.id) === String(updatedUser.id)) {
                return updatedUser;
            }

            return user;
        });

        renderUsers(currentUsers);
    }
});

refreshUsersButton.addEventListener("click", loadUsers);

async function loadUsers() {
    setMessage("Loading users...");

    try {
        const response = await fetch(`${API_BASE_URL}/users`);
        const users = await response.json();

        if (!response.ok) {
            showApiError(users);
            return;
        }

        currentUsers = users;
        renderUsers(currentUsers);
        setMessage("Users loaded.");
    } catch (error) {
        setMessage("Could not connect to the Java backend.");
    }
}

async function sendUserRequest(path, method, user, successMessage) {
    setMessage("Saving...");

    try {
        const response = await fetch(`${API_BASE_URL}${path}`, {
            method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(user)
        });

        const data = await response.json();

        if (!response.ok) {
            showApiError(data);
            return;
        }

        setMessage(successMessage);
        return data;
    } catch (error) {
        setMessage("Could not connect to the Java backend.");
    }

    return null;
}

function renderUsers(users) {
    usersTableBody.innerHTML = "";

    users.forEach((user) => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${user.id}</td>
            <td>${user.name}</td>
            <td>${user.email}</td>
            <td>${user.gender}</td>
            <td>${user.status}</td>
            <td><button type="button">Edit</button></td>
        `;

        row.querySelector("button").addEventListener("click", () => fillUpdateForm(user));
        usersTableBody.appendChild(row);
    });
}

function fillUpdateForm(user) {
    document.getElementById("updateId").value = user.id;
    document.getElementById("updateName").value = user.name;
    document.getElementById("updateEmail").value = user.email;
    document.getElementById("updateGender").value = user.gender;
    document.getElementById("updateStatus").value = user.status;
}

function showApiError(data) {
    if (Array.isArray(data)) {
        const errors = data.map((error) => `${error.field} ${error.message}`).join(", ");
        setMessage(`API error: ${errors}`);
        return;
    }

    setMessage(data.message || "API request failed.");
}

function setMessage(text) {
    message.textContent = text;
}

loadUsers();
