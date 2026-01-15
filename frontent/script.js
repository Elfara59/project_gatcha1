const AUTH_API = 'http://localhost:8081/auth';
const PLAYER_API = 'http://localhost:8082/players';
const MONSTER_API = 'http://localhost:8083/monsters';
const SUMMON_API = 'http://localhost:8084/summon';
const COMBAT_API = 'http://localhost:8085/combat';

let authToken = null;
let currentUsername = null;
let monsterIdToDelete = null; 
let monsterIdToRename = null;

function login() {
    const usernameInput = document.getElementById('username').value;
    const passwordInput = document.getElementById('password').value;
    const messageEl = document.getElementById('login-message');

    if(!usernameInput || !passwordInput) {
        messageEl.textContent = "Please enter username and password.";
        messageEl.style.color = 'red';
        return;
    }

    fetch(`${AUTH_API}/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username: usernameInput, password: passwordInput })
    })
    .then(response => {
        if (!response.ok) throw new Error('Login failed');
        return response.json();
    })
    .then(data => {
        authToken = data.token;
        currentUsername = usernameInput;
        showSummonSection();
    })
    .catch(err => {
        messageEl.textContent = "Login failed. Check credentials.";
        messageEl.style.color = 'red';
        console.error(err);
    });
}

function register() {
    const usernameInput = document.getElementById('username').value;
    const passwordInput = document.getElementById('password').value;
    const messageEl = document.getElementById('login-message');

    if(!usernameInput || !passwordInput) {
        messageEl.textContent = "Please enter username and password.";
        messageEl.style.color = 'red';
        return;
    }

    messageEl.textContent = "Registering...";
    messageEl.style.color = 'yellow';

    fetch(`${AUTH_API}/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username: usernameInput, password: passwordInput })
    })
    .then(response => {
        if (response.status === 409) throw new Error('Username already exists');
        if (!response.ok) throw new Error('Registration failed');
        return response.json();
    })
    .then(user => {
        return fetch(PLAYER_API, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: usernameInput })
        });
    })
    .then(response => {
        if (!response.ok && response.status !== 409) {
            throw new Error('Failed to create player profile');
        }
        messageEl.textContent = "Registration successful! You can now login.";
        messageEl.style.color = '#2ecc71';
    })
    .catch(err => {
        messageEl.textContent = err.message;
        messageEl.style.color = 'red';
        console.error(err);
    });
}

function showSummonSection() {
    document.getElementById('login-section').style.display = 'none';
    document.getElementById('summon-section').style.display = 'block';
    document.getElementById('display-username').textContent = currentUsername;
    hideCombatUI();
    document.getElementById('result-area').innerHTML = '<p>Click a button to start!</p>';
    fetchPlayerStats();
}

function fetchPlayerStats() {
    if (!authToken || !currentUsername) return;

    fetch(`${PLAYER_API}/${currentUsername}`, {
        method: 'GET',
        headers: { 'Authorization': authToken }
    })
    .then(response => response.json())
    .then(player => {
        updateXpUI(player);
    })
    .catch(console.error);
}

function updateXpUI(player) {
    document.getElementById('level-indicator').textContent = `Lvl ${player.level}`;
    const requiredXp = 50 * Math.pow(1.1, player.level - 1);
    const percentage = Math.min(100, (player.experience / requiredXp) * 100);
    document.getElementById('xp-bar-fill').style.width = `${percentage}%`;
    document.getElementById('xp-text').textContent = `${Math.floor(player.experience)} / ${Math.floor(requiredXp)} XP`;
}

function addXp() {
    if (!authToken || !currentUsername) return;

    fetch(`${PLAYER_API}/${currentUsername}/xp`, {
        method: 'POST',
        headers: { 
            'Authorization': authToken,
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ amount: 10 })
    })
    .then(response => response.json())
    .then(player => {
        updateXpUI(player);
    })
    .catch(console.error);
}

function hideCombatUI() {
    document.getElementById('combat-ui').style.display = 'none';
    document.getElementById('result-area').style.display = 'block';
}

function logout() {
    authToken = null;
    currentUsername = null;
    document.getElementById('login-section').style.display = 'block';
    document.getElementById('summon-section').style.display = 'none';
    hideCombatUI();
    document.getElementById('result-area').innerHTML = '';
    document.getElementById('username').value = 'testuser';
    document.getElementById('password').value = 'password123';
}

function summonMonster() {
    if (!authToken) return;
    hideCombatUI();
    const resultArea = document.getElementById('result-area');
    resultArea.innerHTML = '<p>Summoning...</p>';

    fetch(SUMMON_API, {
        method: 'POST',
        headers: { 'Authorization': authToken }
    })
    .then(response => {
        if (response.status === 403) throw new Error('Inventory Full! Level up to summon more.');
        if (!response.ok) throw new Error('Summoning failed');
        return response.json();
    })
    .then(monster => {
        resultArea.innerHTML = '<h3>You Summoned:</h3>';
        const card = createMonsterCard(monster);
        resultArea.appendChild(card);
        fetchPlayerStats();
    })
    .catch(err => {
        resultArea.innerHTML = `<p style="color:red">${err.message}</p>`;
        console.error(err);
    });
}

function fetchInventory() {
    if (!authToken || !currentUsername) return;
    hideCombatUI();

    const resultArea = document.getElementById('result-area');
    resultArea.innerHTML = '<p>Loading Inventory...</p>';

    fetch(`${PLAYER_API}/${currentUsername}/monsters`, {
        method: 'GET',
        headers: { 'Authorization': authToken }
    })
    .then(response => {
        if (!response.ok) throw new Error('Failed to fetch inventory');
        return response.json();
    })
    .then(monsters => {
        if (monsters.length === 0) {
            resultArea.innerHTML = '<p>Your inventory is empty. Summon some monsters!</p>';
            return;
        }

        resultArea.innerHTML = `<h3>My Inventory (${monsters.length})</h3>`;
        const grid = document.createElement('div');
        grid.className = 'inventory-grid';

        monsters.forEach(monster => {
            const card = createMonsterCard(monster, true);
            grid.appendChild(card);
        });

        resultArea.appendChild(grid);
    })
    .catch(err => {
        resultArea.innerHTML = '<p style="color:red">Failed to load inventory.</p>';
        console.error(err);
    });
}

function createMonsterCard(monster, showActions = false) {
    const div = document.createElement('div');
    div.className = 'monster-card';
    
    let elementClass = 'neutral';
    if (monster.element) elementClass = monster.element.toLowerCase();

    const imageId = monster.baseMonsterId || monster._id || 1; 
    const monsterName = monster.name || monster.element; // Default name

    let actionsHtml = '';
    if (showActions) {
        actionsHtml = `
            <button class="card-btn delete-btn" onclick="deleteMonster('${monster.id}')" title="Delete">X</button>
            <button class="card-btn rename-btn" onclick="renameMonster('${monster.id}')" title="Rename">✎</button>
        `;
    }

    div.innerHTML = `
        ${actionsHtml}
        <img src="images/${imageId}.png" alt="${monsterName}" class="monster-img" onerror="this.src='images/1.png'">
        <h3 class="monster-element ${elementClass}">${monsterName}</h3>
        <div class="stats">
            <p><strong>Lvl:</strong> ${monster.level || 1}</p>
            <p><strong>HP:</strong> ${monster.hp}</p>
            <p><strong>ATK:</strong> ${monster.atk}</p>
            <p><strong>DEF:</strong> ${monster.def}</p>
            <p><strong>VIT:</strong> ${monster.vit}</p>
        </div>
    `;
    return div;
}

// Modal Logic - Delete
function deleteMonster(monsterId) {
    monsterIdToDelete = monsterId;
    document.getElementById('confirm-modal').style.display = 'flex';
}

function cancelDelete() {
    monsterIdToDelete = null;
    document.getElementById('confirm-modal').style.display = 'none';
}

function confirmDelete() {
    if (!monsterIdToDelete) return;

    fetch(`${PLAYER_API}/${currentUsername}/monsters/${monsterIdToDelete}`, {
        method: 'DELETE',
        headers: { 'Authorization': authToken }
    })
    .then(response => {
        if (response.ok) {
            fetchInventory();
        } else {
            alert("Failed to delete monster.");
        }
        cancelDelete();
    })
    .catch(err => {
        console.error(err);
        cancelDelete();
    });
}

// Modal Logic - Rename
function renameMonster(monsterId) {
    monsterIdToRename = monsterId;
    document.getElementById('new-monster-name').value = ''; // Clear previous input
    document.getElementById('rename-modal').style.display = 'flex';
}

function cancelRename() {
    monsterIdToRename = null;
    document.getElementById('rename-modal').style.display = 'none';
}

function confirmRename() {
    const newName = document.getElementById('new-monster-name').value;
    if (!monsterIdToRename || !newName.trim()) {
        alert("Please enter a valid name.");
        return;
    }

    fetch(`${MONSTER_API}/${monsterIdToRename}`, {
        method: 'PATCH',
        headers: { 
            'Authorization': authToken,
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ name: newName })
    })
    .then(response => {
        if (response.ok) {
            fetchInventory();
        } else {
            alert("Failed to rename monster.");
        }
        cancelRename();
    })
    .catch(err => {
        console.error(err);
        cancelRename();
    });
}

function showCombatUI() {
    if (!authToken || !currentUsername) return;

    fetch(`${PLAYER_API}/${currentUsername}/monsters`, {
        method: 'GET',
        headers: { 'Authorization': authToken }
    })
    .then(response => response.json())
    .then(monsters => {
        if (monsters.length < 2) {
            alert("You need at least 2 monsters to start a combat! Summon more monsters.");
            return;
        }

        document.getElementById('result-area').style.display = 'none';
        document.getElementById('combat-ui').style.display = 'block';
        document.getElementById('combat-logs').style.display = 'none';
        document.getElementById('combat-logs').innerHTML = '';

        const select1 = document.getElementById('monster1-select');
        const select2 = document.getElementById('monster2-select');
        select1.innerHTML = '<option value="">Select Monster 1</option>';
        select2.innerHTML = '<option value="">Select Monster 2</option>';

        monsters.forEach((m) => {
            const name = m.name || m.element + " Monster";
            const label = `${name} (HP: ${m.hp}, Lvl: ${m.level})`;
            
            const option1 = document.createElement('option');
            option1.value = m.id;
            option1.textContent = label;
            
            const option2 = document.createElement('option');
            option2.value = m.id;
            option2.textContent = label;

            select1.appendChild(option1);
            select2.appendChild(option2);
        });
    })
    .catch(err => {
        console.error(err);
        alert("Failed to prepare combat.");
    });
}

function startCombat() {
    const m1Id = document.getElementById('monster1-select').value;
    const m2Id = document.getElementById('monster2-select').value;

    if (!m1Id || !m2Id) {
        alert("Please select two monsters.");
        return;
    }
    if (m1Id === m2Id) {
        alert("A monster cannot fight itself!");
        return;
    }

    const logsContainer = document.getElementById('combat-logs');
    logsContainer.style.display = 'block';
    logsContainer.innerHTML = '<p>Fighting...</p>';

    fetch(COMBAT_API, {
        method: 'POST',
        headers: { 
            'Authorization': authToken,
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ monster1Id: m1Id, monster2Id: m2Id })
    })
    .then(response => {
        if (!response.ok) throw new Error('Combat failed to start');
        return response.json();
    })
    .then(session => {
        displayCombatLogs(session);
        fetchPlayerStats(); // Just in case XP gain updates player (though currently it updates monster)
    })
    .catch(err => {
        logsContainer.innerHTML = '<p style="color:red">Combat error!</p>';
        console.error(err);
    });
}

function displayCombatLogs(session) {
    const container = document.getElementById('combat-logs');
    container.innerHTML = '';

    const header = document.createElement('div');
    header.style.color = 'gold';
    header.style.fontWeight = 'bold';
    header.style.marginBottom = '10px';
    header.textContent = `Combat ID: ${session.id} | Date: ${session.date}`;
    container.appendChild(header);

    if (session.logs && session.logs.length > 0) {
        session.logs.forEach(log => {
            const entry = document.createElement('div');
            entry.className = 'log-entry';
            entry.textContent = log;
            container.appendChild(entry);
        });
    }

    const footer = document.createElement('div');
    footer.style.marginTop = '15px';
    footer.style.color = '#2ecc71';
    footer.style.fontWeight = 'bold';
    footer.innerHTML = `🏆 Winner ID: ${session.winnerId}`;
    container.appendChild(footer);
}