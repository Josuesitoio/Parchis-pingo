/**
 * =========================================================
 * PARCHÍS PIN-GO - MOTOR WEB DEL CLIENTE
 * Single Page Application con Canvas 2D y Sincronización REST
 * =========================================================
 */

(() => {
    // ESTADO GLOBAL DE LA APLICACIÓN
    const state = {
        currentUser: null,
        currentRoom: null,
        currentPartida: null,
        isHost: false,
        myJugador: null,
        pollingTimer: null,
        soundEnabled: true,
        isRollingDice: false,
        isMoving: false,
        confirmCountdownInterval: null,
        // CU6: detección de cambios que llegan del servidor
        lastTotalEventos: 0,
        lastTotalTiros: 0,
        logRendered: -1,
        freshLog: 0,
        winnerShown: false,
        demoValue: 0
    };

    // MAPEO DE COLORES
    const COLOR_HEX = {
        'Rojo': '#ef4444',
        'Azul': '#3b82f6',
        'Amarillo': '#f59e0b',
        'Verde': '#10b981'
    };

    const AVATAR_EMOJIS = {
        'Zorro': '🦊',
        'Buho': '🦉',
        'Gato': '🐱',
        'Panda': '🐼',
        'Leon': '🦁',
        'Oso': '🐻'
    };

    // SINTETIZADOR DE AUDIO (Web Audio API)
    const AudioEngine = {
        ctx: null,
        init() {
            if (!this.ctx) {
                const AudioCtx = window.AudioContext || window.webkitAudioContext;
                if (AudioCtx) this.ctx = new AudioCtx();
            }
        },
        playTone(freq, type, duration, gainVal = 0.1) {
            if (!state.soundEnabled) return;
            try {
                this.init();
                if (!this.ctx) return;
                const osc = this.ctx.createOscillator();
                const gain = this.ctx.createGain();
                osc.type = type;
                osc.frequency.setValueAtTime(freq, this.ctx.currentTime);
                gain.gain.setValueAtTime(gainVal, this.ctx.currentTime);
                gain.gain.exponentialRampToValueAtTime(0.001, this.ctx.currentTime + duration);
                osc.connect(gain);
                gain.connect(this.ctx.destination);
                osc.start();
                osc.stop(this.ctx.currentTime + duration);
            } catch (e) {
                // Audio no disponible
            }
        },
        click() { this.playTone(600, 'sine', 0.08, 0.05); },
        diceRoll() {
            if (!state.soundEnabled) return;
            for (let i = 0; i < 5; i++) {
                setTimeout(() => {
                    this.playTone(200 + Math.random() * 300, 'triangle', 0.06, 0.08);
                }, i * 90);
            }
        },
        movePawn() {
            this.playTone(440, 'triangle', 0.12, 0.1);
            setTimeout(() => this.playTone(554, 'triangle', 0.12, 0.1), 80);
        },
        gameStart() {
            [523.25, 659.25, 783.99, 1046.50].forEach((freq, idx) => {
                setTimeout(() => this.playTone(freq, 'sine', 0.25, 0.15), idx * 120);
            });
        },
        // CU6
        sequence(notes, type, step, duration, gain) {
            notes.forEach((freq, idx) => setTimeout(() => this.playTone(freq, type, duration, gain), idx * step));
        },
        step() { this.playTone(900, 'square', 0.03, 0.025); },
        capture() { this.sequence([620, 440, 260, 160], 'sawtooth', 70, 0.12, 0.07); },
        meta() { this.sequence([523.25, 659.25, 783.99, 1046.5, 1318.5], 'triangle', 90, 0.2, 0.12); },
        barrier() { this.sequence([150, 150], 'square', 110, 0.12, 0.08); },
        extra() { this.sequence([880, 1174.7], 'sine', 90, 0.15, 0.1); },
        yourTurn() { this.sequence([660, 990], 'sine', 120, 0.18, 0.12); },
        fail() { this.sequence([330, 247, 165], 'sawtooth', 140, 0.2, 0.07); },
        gameOver() { this.sequence([523.25, 440, 349.2, 261.6], 'triangle', 180, 0.3, 0.1); },
        win() {
            this.sequence([523.25, 523.25, 523.25, 698.5, 880, 1046.5, 880, 1046.5], 'triangle', 130, 0.25, 0.14);
        }
    };

    // SELECTORES DEL DOM
    const views = {
        auth: document.getElementById('view-auth'),
        lobby: document.getElementById('view-lobby'),
        config: document.getElementById('view-config'),
        join: document.getElementById('view-join'),
        waiting: document.getElementById('view-waiting'),
        game: document.getElementById('view-game')
    };

    const canvas = document.getElementById('parchis-board');
    const ctx = canvas.getContext('2d');

    // INICIALIZACIÓN
    document.addEventListener('DOMContentLoaded', () => {
        setupTabs();
        setupEvents();
        setupBoardEvents();
        setupCanvasDpi();
        restoreUserSession();
    });

    function setupCanvasDpi() {
        const dpr = window.devicePixelRatio || 1;
        const size = 750;
        canvas.width = size * dpr;
        canvas.height = size * dpr;
        canvas.style.width = size + 'px';
        canvas.style.height = size + 'px';
        ctx.scale(dpr, dpr);
    }

    // GESTIÓN DE VISTAS (SPA)
    function showView(viewName) {
        Object.keys(views).forEach(key => {
            if (views[key]) views[key].classList.remove('active');
        });
        if (views[viewName]) {
            views[viewName].classList.add('active');
        }

        // Si salimos de la sala de espera o juego, cancelar polling
        if (viewName !== 'waiting' && viewName !== 'game') {
            stopPolling();
        }

        // Si entramos al juego, repintar tablero
        if (viewName === 'game') {
            setTimeout(drawBoard, 50);
        }
    }

    function setupTabs() {
        document.querySelectorAll('.tab-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                AudioEngine.click();
                const target = btn.dataset.target;
                document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
                document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));
                btn.classList.add('active');
                const pane = document.getElementById(target);
                if (pane) pane.classList.add('active');
            });
        });
    }

    // CONFIGURACIÓN DE EVENTOS
    function setupEvents() {
        // Sonido
        document.getElementById('btn-toggle-sound').addEventListener('click', () => {
            state.soundEnabled = !state.soundEnabled;
            document.getElementById('sound-icon').textContent = state.soundEnabled ? '🔊' : '🔇';
            showToast(state.soundEnabled ? 'Sonido activado' : 'Sonido silenciado', 'info');
        });

        // Nueva ventana para probar multijugador
        document.getElementById('btn-nueva-ventana').addEventListener('click', () => {
            AudioEngine.click();
            // El navegador copia la sesión a la pestaña abierta; el parámetro hace que empiece sin cuenta.
            window.open(`${window.location.pathname}?nuevaSesion=1`, '_blank');
        });

        // Clic en logo para volver
        document.getElementById('brand-home-btn').addEventListener('click', () => {
            if (state.currentUser && !state.currentRoom) {
                showView('lobby');
            }
        });

        // Demo User Chips
        document.querySelectorAll('.chip-demo').forEach(chip => {
            chip.addEventListener('click', async () => {
                document.getElementById('login-email').value = chip.dataset.email;
                document.getElementById('login-password').value = chip.dataset.pass;
                AudioEngine.click();
                await login(chip.dataset.email, chip.dataset.pass);
            });
        });

        // Formulario Login
        document.getElementById('form-login').addEventListener('submit', async (e) => {
            e.preventDefault();
            AudioEngine.click();
            const email = document.getElementById('login-email').value.trim();
            const pass = document.getElementById('login-password').value.trim();
            await login(email, pass);
        });

        // Formulario Registro
        document.getElementById('form-register').addEventListener('submit', async (e) => {
            e.preventDefault();
            AudioEngine.click();
            const nombre = document.getElementById('reg-name').value.trim();
            const email = document.getElementById('reg-email').value.trim();
            const pass = document.getElementById('reg-password').value.trim();
            const avatar = document.querySelector('input[name="avatar"]:checked')?.value || 'Zorro';
            await register(nombre, email, pass, avatar);
        });

        // Selector de Avatar interactivo
        document.querySelectorAll('#reg-avatar-group .avatar-opt').forEach(opt => {
            opt.addEventListener('click', () => {
                document.querySelectorAll('#reg-avatar-group .avatar-opt').forEach(o => o.classList.remove('active'));
                opt.classList.add('active');
            });
        });

        // Recuperar Contraseña
        document.getElementById('btn-send-code').addEventListener('click', async () => {
            AudioEngine.click();
            const email = document.getElementById('rec-email').value.trim();
            if (!email) return showToast('Ingresa tu correo.', 'error');
            try {
                const res = await fetch('/api/auth/recuperar', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ email })
                });
                const data = await res.json();
                if (data.success) {
                    showToast(`Código generado: ${data.codigoSimulado}`, 'success');
                    document.getElementById('box-reset-fields').classList.remove('hidden');
                    document.getElementById('rec-code').value = data.codigoSimulado;
                } else {
                    showToast(data.error || 'Error al generar código', 'error');
                }
            } catch (err) {
                showToast('Error de conexión', 'error');
            }
        });

        document.getElementById('form-recover').addEventListener('submit', async (e) => {
            e.preventDefault();
            AudioEngine.click();
            const email = document.getElementById('rec-email').value.trim();
            const codigo = document.getElementById('rec-code').value.trim();
            const nuevaPassword = document.getElementById('rec-newpass').value.trim();
            try {
                const res = await fetch('/api/auth/restablecer', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ email, codigo, nuevaPassword })
                });
                const data = await res.json();
                if (data.success) {
                    showToast('Contraseña restablecida. Ahora inicia sesión.', 'success');
                    document.querySelector('.tab-btn[data-target="tab-login"]').click();
                } else {
                    showToast(data.error, 'error');
                }
            } catch (err) {
                showToast('Error al conectar con el servidor', 'error');
            }
        });

        // Logout
        document.getElementById('btn-logout').addEventListener('click', logout);

        // Navegación Lobby
        document.getElementById('btn-go-create').addEventListener('click', () => {
            AudioEngine.click();
            showView('config');
        });
        document.getElementById('btn-go-join').addEventListener('click', () => {
            AudioEngine.click();
            showView('join');
        });
        document.querySelectorAll('.btn-back-lobby').forEach(btn => {
            btn.addEventListener('click', () => {
                AudioEngine.click();
                showView('lobby');
            });
        });

        // Quick join en Lobby
        document.getElementById('btn-quick-join').addEventListener('click', async () => {
            const code = document.getElementById('lobby-quick-code').value.trim().toUpperCase();
            if (!code || code.length < 3) return showToast('Ingresa un código válido.', 'error');
            AudioEngine.click();
            await joinRoom(code, 'Azul');
        });

        // Configuración de Sala (Chips interactivos)
        setupChipSelectors();

        // Submit Crear Sala (CU1)
        document.getElementById('form-create-room').addEventListener('submit', async (e) => {
            e.preventDefault();
            AudioEngine.click();
            const numJugadores = document.querySelector('input[name="numJugadores"]:checked')?.value || 4;
            const color = document.querySelector('input[name="colorInicial"]:checked')?.value || 'Rojo';
            const modoJuego = document.getElementById('cfg-modo').value;
            const reglasBarrera = document.getElementById('cfg-barrera').checked;
            const reglasCaptura = document.getElementById('cfg-captura').checked;
            const apuesta = document.getElementById('cfg-apuesta').value || 0;
            await createRoom({ numJugadores, color, modoJuego, reglasBarrera, reglasCaptura, apuesta });
        });

        // Submit Unirse a Sala (CU4)
        document.getElementById('form-join-room').addEventListener('submit', async (e) => {
            e.preventDefault();
            AudioEngine.click();
            const code = document.getElementById('join-code').value.trim().toUpperCase();
            const color = document.querySelector('input[name="joinColor"]:checked')?.value || 'Azul';
            if (!code) return showToast('Ingresa el código.', 'error');
            await joinRoom(code, color);
        });

        // Copiar Código de Sala
        document.getElementById('btn-copy-code').addEventListener('click', () => {
            if (!state.currentRoom) return;
            navigator.clipboard.writeText(state.currentRoom.codigoSala);
            AudioEngine.click();
            showToast('¡Código copiado al portapapeles!', 'success');
        });

        // Salir de la Sala
        document.getElementById('btn-leave-room').addEventListener('click', () => leaveRoom());
        document.getElementById('btn-exit-game').addEventListener('click', () => leaveRoom());

        // Toggle Listo en Sala de Espera
        document.getElementById('btn-toggle-ready').addEventListener('click', toggleReady);

        // Solicitar Inicio (Host - CU5)
        document.getElementById('btn-request-start').addEventListener('click', requestStartGame);

        // Respuestas Modal CU5
        document.getElementById('btn-modal-accept').addEventListener('click', () => respondStartRequest(true));
        document.getElementById('btn-modal-decline').addEventListener('click', () => respondStartRequest(false));

        // Cerrar modal alerta
        document.getElementById('btn-close-alert').addEventListener('click', () => {
            document.getElementById('modal-alert').classList.add('hidden');
        });

        // Lanzar Dado en Partida (CU6)
        document.getElementById('btn-roll-dice').addEventListener('click', rollDice);
    }

    function setupChipSelectors() {
        document.querySelectorAll('#cfg-players-selector .seg-chip').forEach(chip => {
            chip.addEventListener('click', () => {
                document.querySelectorAll('#cfg-players-selector .seg-chip').forEach(c => c.classList.remove('active'));
                chip.classList.add('active');
            });
        });
        document.querySelectorAll('#cfg-color-selector .color-chip').forEach(chip => {
            chip.addEventListener('click', () => {
                document.querySelectorAll('#cfg-color-selector .color-chip').forEach(c => c.classList.remove('active'));
                chip.classList.add('active');
            });
        });
        document.querySelectorAll('#join-color-selector .color-chip').forEach(chip => {
            chip.addEventListener('click', () => {
                document.querySelectorAll('#join-color-selector .color-chip').forEach(c => c.classList.remove('active'));
                chip.classList.add('active');
            });
        });
    }

    // ==========================================
    // AUTENTICACIÓN
    // ==========================================

    async function login(email, password) {
        try {
            const res = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });
            const data = await res.json();
            if (data.success) {
                setUserSession(data.usuario);
                showToast(`¡Bienvenido, ${data.usuario.nombreUsuario}!`, 'success');
            } else {
                showToast(data.error || 'Credenciales inválidas', 'error');
            }
        } catch (err) {
            showToast('Error al conectar con el servidor', 'error');
        }
    }

    async function register(nombreUsuario, email, password, avatar) {
        try {
            const res = await fetch('/api/auth/registro', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ nombreUsuario, email, password, avatar })
            });
            const data = await res.json();
            if (data.success) {
                setUserSession(data.usuario);
                showToast(`Cuenta creada. ¡Bienvenido, ${data.usuario.nombreUsuario}!`, 'success');
            } else {
                showToast(data.error || 'Error al registrar', 'error');
            }
        } catch (err) {
            showToast('Error de red', 'error');
        }
    }

    function setUserSession(user) {
        state.currentUser = user;
        sessionStorage.setItem('parchis_user', JSON.stringify(user));
        updateUserHeader();
        showView('lobby');
    }

    function restoreUserSession() {
        const params = new URLSearchParams(window.location.search);
        if (params.has('nuevaSesion')) {
            // Pestaña de "Nueva Pestaña Jugador": otro jugador, empieza sin la cuenta copiada.
            sessionStorage.removeItem('parchis_user');
            history.replaceState(null, '', window.location.pathname);
        }
        const stored = sessionStorage.getItem('parchis_user');
        if (stored) {
            try {
                state.currentUser = JSON.parse(stored);
                updateUserHeader();
                showView('lobby');
            } catch (e) {
                showView('auth');
            }
        } else {
            showView('auth');
        }
    }

    function updateUserHeader() {
        const chip = document.getElementById('user-chip');
        if (!state.currentUser) {
            chip.classList.add('hidden');
            return;
        }
        chip.classList.remove('hidden');
        const emoji = AVATAR_EMOJIS[state.currentUser.avatar] || '🦊';
        document.getElementById('user-avatar-preview').textContent = emoji;
        document.getElementById('user-display-name').textContent = state.currentUser.nombreUsuario;
        document.getElementById('user-display-email').textContent = state.currentUser.email;

        // Actualizar datos del lobby
        document.getElementById('lobby-avatar').textContent = emoji;
        document.getElementById('lobby-username').textContent = state.currentUser.nombreUsuario;
    }

    function logout() {
        AudioEngine.click();
        stopPolling();
        state.currentUser = null;
        state.currentRoom = null;
        state.currentPartida = null;
        sessionStorage.removeItem('parchis_user');
        updateUserHeader();
        showView('auth');
        showToast('Sesión cerrada', 'info');
    }

    // ==========================================
    // GESTIÓN DE SALAS (CU1, CU4, CU5)
    // ==========================================

    async function createRoom(config) {
        try {
            const res = await fetch('/api/salas', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    hostEmail: state.currentUser.email,
                    color: config.color,
                    numJugadores: config.numJugadores,
                    modoJuego: config.modoJuego,
                    reglasBarrera: config.reglasBarrera,
                    reglasCaptura: config.reglasCaptura,
                    apuesta: config.apuesta
                })
            });
            const data = await res.json();
            if (data.success) {
                state.currentRoom = data.sala;
                state.isHost = true;
                identifyMyJugador();
                showToast(`¡Sala creada! Código: ${data.codigoSala}`, 'success');
                enterWaitingRoom();
            } else {
                showToast(data.error || 'Error al crear la sala', 'error');
            }
        } catch (err) {
            showToast('Error al conectar con el backend', 'error');
        }
    }

    async function joinRoom(code, color) {
        try {
            const res = await fetch(`/api/salas/${code}/unirse`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    email: state.currentUser.email,
                    color: color
                })
            });
            const data = await res.json();
            if (data.success) {
                state.currentRoom = data.sala;
                state.isHost = false;
                identifyMyJugador();
                if (data.reconectado) {
                    showToast(`Ya estabas en la sala ${code} con la cuenta ${state.currentUser.nombreUsuario}. `
                        + 'Para sumar otro jugador entra con una cuenta distinta (Beto, Carla o Dani).', 'info');
                } else {
                    showToast(`Te has unido a la sala ${code}`, 'success');
                }
                enterWaitingRoom();
            } else {
                showToast(data.error || 'No se pudo unir a la sala', 'error');
            }
        } catch (err) {
            showToast('Error de conexión', 'error');
        }
    }

    function identifyMyJugador() {
        if (!state.currentRoom || !state.currentUser) return;
        state.myJugador = state.currentRoom.jugadores.find(
            j => j.idJugador === state.currentUser.idUsuario
        );
        state.isHost = state.myJugador ? state.myJugador.esHost : false;
    }

    function enterWaitingRoom() {
        showView('waiting');
        renderWaitingRoom();
        startPolling();
    }

    function renderWaitingRoom() {
        if (!state.currentRoom) return;
        const room = state.currentRoom;
        document.getElementById('room-display-code').textContent = room.codigoSala;
        document.getElementById('room-capacity-badge').textContent = `${room.jugadores.length}/${room.capacidad} Jugadores`;
        document.getElementById('room-mode-badge').textContent = room.configuracion ? room.configuracion.modoJuego : 'Clásico';

        // Slots de jugadores
        const container = document.getElementById('players-container');
        container.innerHTML = '';

        for (let i = 0; i < room.capacidad; i++) {
            const jugador = room.jugadores[i];
            const slot = document.createElement('div');
            slot.className = `player-slot-card glass-panel ${jugador ? 'occupied' : 'empty'}`;

            if (jugador) {
                const emoji = AVATAR_EMOJIS[jugador.avatar] || '🦊';
                const colorClass = jugador.color.toLowerCase();
                const isMe = state.myJugador && jugador.idJugador === state.myJugador.idJugador;

                slot.innerHTML = `
                    <div class="slot-avatar ${colorClass}">${emoji}</div>
                    <span class="slot-name">${jugador.nombreUsuario} ${isMe ? '(Tú)' : ''}</span>
                    <span class="slot-role ${jugador.esHost ? 'host' : 'guest'}">${jugador.esHost ? '👑 HOST' : 'JUGADOR'}</span>
                    <span class="slot-status-pill ${jugador.listo ? 'ready' : 'waiting'}">
                        ${jugador.listo ? '✔ ¡LISTO!' : '⏳ Esperando...'}
                    </span>
                `;
            } else {
                slot.innerHTML = `
                    <div class="slot-avatar" style="border-color: rgba(255,255,255,0.1);">👤</div>
                    <span class="slot-name">Espacio Libre</span>
                    <span class="slot-role guest">VACÍO</span>
                    <span class="slot-status-pill waiting">Esperando jugador</span>
                `;
            }
            container.appendChild(slot);
        }

        // Botón toggle listo
        identifyMyJugador();
        const toggleBtn = document.getElementById('btn-toggle-ready');
        if (state.myJugador) {
            if (state.myJugador.listo) {
                document.getElementById('ready-toggle-icon').textContent = '✔';
                document.getElementById('ready-toggle-text').textContent = 'Estás Listo (Haz clic para desmarcar)';
                toggleBtn.className = 'btn btn-success btn-lg';
            } else {
                document.getElementById('ready-toggle-icon').textContent = '⏳';
                document.getElementById('ready-toggle-text').textContent = 'Marcar como ¡Listo!';
                toggleBtn.className = 'btn btn-secondary btn-lg';
            }
        }

        // Botón solicitar inicio (Solo Host)
        const hostBtn = document.getElementById('btn-request-start');
        if (state.isHost) {
            hostBtn.classList.remove('hidden');
            const canStart = room.jugadores.length >= 2 && room.estanTodosListos;
            hostBtn.disabled = !canStart;
            document.getElementById('waiting-status-msg').textContent = canStart
                ? '¡Todos los jugadores están listos! Puedes solicitar iniciar la partida.'
                : 'Se requieren al menos 2 jugadores y que todos marquen "Listo".';
        } else {
            hostBtn.classList.add('hidden');
            document.getElementById('waiting-status-msg').textContent = 'Esperando a que el anfitrión inicie la partida...';
        }

        // Verificar si hay solicitud activa (CU5)
        handleSolicitudInicio(room.solicitudInicio);

        // Si la partida ya fue creada y está en juego, cambiar a vista tablero (CU3)
        if (room.partidaIniciada && room.partida) {
            AudioEngine.gameStart();
            showView('game');
            applyPartida(room.partida);
        }
    }

    async function toggleReady() {
        if (!state.currentRoom || !state.myJugador) return;
        AudioEngine.click();
        try {
            const res = await fetch(`/api/salas/${state.currentRoom.codigoSala}/toggle-listo`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ idJugador: state.myJugador.idJugador })
            });
            const data = await res.json();
            if (data.success) {
                state.currentRoom = data.sala;
                renderWaitingRoom();
            }
        } catch (e) {
            showToast('Error al actualizar estado', 'error');
        }
    }

    async function requestStartGame() {
        if (!state.currentRoom || !state.isHost) return;
        AudioEngine.click();
        try {
            const res = await fetch(`/api/salas/${state.currentRoom.codigoSala}/solicitar-inicio`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ idJugador: state.myJugador.idJugador })
            });
            const data = await res.json();
            if (data.success) {
                state.currentRoom = data.sala;
                renderWaitingRoom();
                showToast('Solicitud enviada a todos los participantes.', 'info');
            } else {
                showToast(data.error, 'error');
            }
        } catch (e) {
            showToast('Error de red', 'error');
        }
    }

    // CU5: MANEJO DEL MODAL DE CONFIRMACIÓN CON CUENTA REGRESIVA
    function handleSolicitudInicio(solicitud) {
        const modal = document.getElementById('modal-confirm-start');
        if (!solicitud || solicitud.haExpirado) {
            modal.classList.add('hidden');
            if (state.confirmCountdownInterval) clearInterval(state.confirmCountdownInterval);
            return;
        }

        modal.classList.remove('hidden');
        document.getElementById('confirm-timer-val').textContent = solicitud.segundosRestantes;

        // Renderizar respuestas
        const list = document.getElementById('confirm-players-list');
        list.innerHTML = '';
        state.currentRoom.jugadores.forEach(j => {
            const resp = solicitud.estados ? solicitud.estados[j.idJugador] : 'PENDIENTE';
            const item = document.createElement('div');
            item.className = 'confirm-player-item';
            item.innerHTML = `
                <span>${j.nombreUsuario}</span>
                <span style="font-weight:700; color:${resp === 'LISTO' ? '#34d399' : '#fbbf24'}">
                    ${resp === 'LISTO' ? '✔ LISTO' : '⏳ PENDIENTE'}
                </span>
            `;
            list.appendChild(item);
        });

        // Si todos aceptaron y soy el host, iniciar partida automáticamente (CU3)
        if (solicitud.estaTotalmenteAceptada && state.isHost && !state.currentRoom.partidaIniciada) {
            modal.classList.add('hidden');
            launchGame();
        }
    }

    async function respondStartRequest(acepto) {
        if (!state.currentRoom || !state.myJugador) return;
        AudioEngine.click();
        try {
            const res = await fetch(`/api/salas/${state.currentRoom.codigoSala}/responder-solicitud`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    idJugador: state.myJugador.idJugador,
                    acepto: acepto
                })
            });
            const data = await res.json();
            if (data.success) {
                state.currentRoom = data.sala;
                renderWaitingRoom();
            }
        } catch (e) {
            showToast('Error al responder solicitud', 'error');
        }
    }

    async function launchGame() {
        if (!state.currentRoom || !state.isHost) return;
        try {
            const res = await fetch(`/api/salas/${state.currentRoom.codigoSala}/iniciar-partida`, {
                method: 'POST'
            });
            const data = await res.json();
            if (data.success) {
                state.currentRoom = data.sala;
                AudioEngine.gameStart();
                showToast('¡Partida iniciada!', 'success');
                showView('game');
                applyPartida(data.partida);
            } else {
                showToast(data.error || 'No se pudo iniciar la partida', 'error');
            }
        } catch (e) {
            showToast('Error de inicio de partida', 'error');
        }
    }

    async function leaveRoom(opts = {}) {
        if (!state.currentRoom) return;
        const jugando = state.currentPartida && state.currentPartida.estado === 'EN_CURSO';
        if (jugando && !opts.force
                && !window.confirm('¿Seguro que quieres abandonar la partida? Tus fichas saldrán del tablero.')) {
            return;
        }
        AudioEngine.click();
        document.getElementById('modal-winner').classList.add('hidden');
        board.fichas = {};
        try {
            await fetch(`/api/salas/${state.currentRoom.codigoSala}/salir`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ idJugador: state.myJugador?.idJugador })
            });
        } catch (e) {}
        state.currentRoom = null;
        state.currentPartida = null;
        state.myJugador = null;
        stopPolling();
        showView('lobby');
        showToast('Saliste de la sala', 'info');
    }

    // POLLING EN TIEMPO REAL
    function startPolling() {
        stopPolling();
        state.pollingTimer = setInterval(async () => {
            if (!state.currentRoom) return;
            try {
                const res = await fetch(`/api/salas/${state.currentRoom.codigoSala}`);
                if (res.status === 404) {
                    showToast('La sala ha sido cerrada.', 'info');
                    leaveRoom({ force: true });
                    return;
                }
                const data = await res.json();
                if (data.success && state.currentRoom) {
                    state.currentRoom = data.sala;
                    identifyMyJugador();

                    const isGameView = views.game.classList.contains('active');
                    if (data.sala.partidaIniciada && data.sala.partida) {
                        if (!isGameView) {
                            AudioEngine.gameStart();
                            showView('game');
                        }
                        applyPartida(data.sala.partida);
                    } else {
                        renderWaitingRoom();
                    }
                }
            } catch (err) {
                // Falla de red transitoria
            }
        }, 800);
    }

    function stopPolling() {
        if (state.pollingTimer) {
            clearInterval(state.pollingTimer);
            state.pollingTimer = null;
        }
    }

    // ==========================================
    // VISTA TABLERO Y JUEGO (CU3 & CU6)
    // ==========================================

    // Geometría del tablero: la misma del modelo (52 casillas en sentido horario,
    // salidas Rojo 1, Verde 14, Amarillo 27 y Azul 40, pasillo de 5 y meta).
    const BOARD_PX = 750;
    const CELL = BOARD_PX / 15;
    const TOTAL_CASILLAS = 52;
    const ULTIMO_RECORRIDO = 50;
    const PROGRESO_META = 56;
    const COLORES_HORARIO = ['Rojo', 'Verde', 'Amarillo', 'Azul'];
    const ESQUINA = { Rojo: [0, 0], Verde: [0, 9], Amarillo: [9, 9], Azul: [9, 0] };
    const LUGAR_BASE = [[2, 2], [4, 2], [2, 4], [4, 4]];
    const PASILLO = {
        Rojo: k => [7, 1 + k],
        Verde: k => [1 + k, 7],
        Amarillo: k => [7, 13 - k],
        Azul: k => [13 - k, 7]
    };
    const META_CENTRO = { Rojo: [7.5, 6.55], Verde: [6.55, 7.5], Amarillo: [7.5, 8.45], Azul: [8.45, 7.5] };
    const ANGULO_ENTRADA = { Rojo: 0, Verde: Math.PI / 2, Amarillo: Math.PI, Azul: -Math.PI / 2 };
    const COLOR_CLASS = { Rojo: 'red', Azul: 'blue', Amarillo: 'yellow', Verde: 'green' };
    const RECORRIDO = (() => {
        const c = [];
        for (let col = 1; col <= 5; col++) c.push([6, col]);      // salida Rojo (casilla 1)
        for (let fil = 5; fil >= 0; fil--) c.push([fil, 6]);
        c.push([0, 7]);
        for (let fil = 0; fil <= 5; fil++) c.push([fil, 8]);      // salida Verde (14)
        for (let col = 9; col <= 14; col++) c.push([6, col]);
        c.push([7, 14]);
        for (let col = 14; col >= 9; col--) c.push([8, col]);     // salida Amarillo (27)
        for (let fil = 9; fil <= 14; fil++) c.push([fil, 8]);
        c.push([14, 7]);
        for (let fil = 14; fil >= 9; fil--) c.push([fil, 6]);     // salida Azul (40)
        for (let col = 5; col >= 0; col--) c.push([8, col]);
        c.push([7, 0]);
        c.push([6, 0]);
        return c;
    })();
    const PASO_MS = 130;

    const casillaSalida = color => COLORES_HORARIO.indexOf(color) * 13 + 1;
    const casillaAbsoluta = (color, p) => ((casillaSalida(color) - 1 + p) % TOTAL_CASILLAS) + 1;
    const esSalida = n => (n - 1) % 13 === 0;
    const esSeguro = n => esSalida(n) || (n - 1) % 13 === 8;
    const claveFicha = f => `${f.color}-${f.idFicha}`;

    /** Centro (en px del canvas) de una ficha según su progreso. */
    function centroFicha(color, idFicha, p) {
        if (p < 0) {
            const [fila, col] = ESQUINA[color];
            const [dx, dy] = LUGAR_BASE[(idFicha - 1) % 4];
            return { x: (col + dx) * CELL, y: (fila + dy) * CELL };
        }
        let rc;
        if (p <= ULTIMO_RECORRIDO) {
            rc = RECORRIDO[casillaAbsoluta(color, p) - 1];
        } else if (p < PROGRESO_META) {
            rc = PASILLO[color](p - ULTIMO_RECORRIDO - 1);
        } else {
            const [f, c] = META_CENTRO[color];
            return { x: c * CELL, y: f * CELL };
        }
        return { x: rc[1] * CELL + CELL / 2, y: rc[0] * CELL + CELL / 2 };
    }

    /** Las fichas con la misma clave se dibujan juntas en la misma celda. */
    function claveCelda(color, idFicha, p) {
        if (p < 0) return `B${color}${idFicha}`;
        if (p <= ULTIMO_RECORRIDO) return `R${casillaAbsoluta(color, p)}`;
        return (p >= PROGRESO_META ? 'M' : `P${p}`) + color;
    }

    // Estado del tablero en pantalla (animaciones e interacción)
    const board = {
        fichas: {},   // clave -> { p, x, y, fromX, fromY, toX, toY, start, dur, moving, hop }
        hits: [],     // zonas clicables de las fichas dibujadas
        hover: null,  // ficha bajo el cursor
        loop: false
    };

    function escapeHtml(texto) {
        return String(texto ?? '').replace(/[&<>"']/g, c => (
            { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
    }

    function todasLasFichas(partida = state.currentPartida) {
        const lista = [];
        (partida?.jugadores || []).forEach(j => (j.fichas || []).forEach(f => lista.push(f)));
        return lista;
    }

    function esMiTurno(partida = state.currentPartida) {
        return !!(partida && state.myJugador && partida.estado === 'EN_CURSO'
            && partida.turno?.jugadorEnTurno?.idJugador === state.myJugador.idJugador);
    }

    /** Ids de mis fichas que pueden usar el tiro pendiente. */
    function misFichasMovibles(partida = state.currentPartida) {
        if (!esMiTurno(partida) || !(partida.turno.valorDado > 0)) return [];
        return partida.turno.movibles || [];
    }

    /**
     * Aplica un estado de la partida que llegó del servidor (respuesta propia o
     * polling): detecta tiros y eventos nuevos, anima y repinta.
     */
    function applyPartida(partida) {
        if (!partida) return;
        const prev = state.currentPartida;
        const nueva = !prev || prev.idPartida !== partida.idPartida;
        if (!nueva && partida.totalEventos < prev.totalEventos) return; // respuesta atrasada

        if (nueva) {
            board.fichas = {};
            board.hover = null;
            state.lastTotalEventos = partida.totalEventos;
            state.lastTotalTiros = partida.totalTiros;
            state.logRendered = -1;
            state.winnerShown = false;
            state.demoValue = 0;
            document.querySelectorAll('.demo-chip').forEach(c => c.classList.toggle('active', c.dataset.val === '0'));
        } else {
            procesarEventosNuevos(partida);
        }
        if (partida.totalTiros !== state.lastTotalTiros) {
            state.lastTotalTiros = partida.totalTiros;
            animarDado(partida.ultimoValorDado);
        }
        state.currentPartida = partida;
        renderGameView();
        if (partida.estado === 'FINALIZADA') {
            mostrarGanador(partida);
        }
    }

    /** Sonidos y avisos de lo que pasó desde la última actualización. */
    function procesarEventosNuevos(partida) {
        const nuevos = Math.min(partida.totalEventos - (state.lastTotalEventos || 0), partida.eventos.length);
        state.lastTotalEventos = partida.totalEventos;
        if (nuevos <= 0) return;
        state.freshLog = nuevos;
        const yo = state.myJugador?.nombreUsuario;
        partida.eventos.slice(-nuevos).forEach(ev => {
            if (ev.includes('se comió')) {
                AudioEngine.capture();
                showToast(ev, 'error');
            } else if (ev.includes('META')) {
                AudioEngine.meta();
                showToast(ev, 'success');
            } else if (ev.includes('bloqueo')) {
                AudioEngine.barrier();
                showToast(ev, 'info');
            } else if (ev.includes('pierde el turno')) {
                AudioEngine.fail();
                showToast(ev, 'error');
            } else if (ev.includes('abandonó')) {
                showToast(ev, 'info');
            } else if (yo && ev.includes(`${yo} sacó`) && ev.includes('no puede mover')) {
                showToast(ev.includes('Tira otra vez')
                    ? 'Sacaste 6 pero no puedes mover: ¡tira otra vez!'
                    : 'Ninguna de tus fichas puede moverse con ese número.', 'info');
            } else if (yo && ev.startsWith('👉') && ev.includes(`Turno de ${yo}.`)) {
                AudioEngine.yourTurn();
                showToast('¡Es tu turno! Lanza el dado 🎲', 'success');
            }
            if (ev.includes('¡Tira otra vez!') && yo && ev.includes(yo)) {
                setTimeout(() => AudioEngine.extra(), 250);
            }
        });
    }

    function renderGameView() {
        const partida = state.currentPartida;
        if (!partida) return;
        const turno = partida.turno;
        const enTurno = turno ? turno.jugadorEnTurno : null;
        const enCurso = partida.estado === 'EN_CURSO';
        const miTurno = esMiTurno(partida);
        const pendiente = !!turno && turno.valorDado > 0;

        // Turno actual
        const turnCard = document.getElementById('turn-card');
        if (enTurno) {
            const colorHex = COLOR_HEX[enTurno.color] || '#6366f1';
            document.getElementById('turn-avatar').textContent = AVATAR_EMOJIS[enTurno.avatar] || '🦊';
            document.getElementById('turn-player-name').textContent = enTurno.nombreUsuario + (miTurno ? ' (Tú)' : '');
            document.getElementById('turn-player-color').textContent =
                `Color ${enTurno.color} · Turno #${turno.numeroTurno}`;
            turnCard.style.borderColor = colorHex;
            turnCard.style.setProperty('--glow', colorHex + '99');
            turnCard.style.boxShadow = `0 0 16px ${colorHex}55`;
        }
        turnCard.classList.toggle('my-turn', miTurno);

        // Dado
        const rollBtn = document.getElementById('btn-roll-dice');
        rollBtn.disabled = !miTurno || pendiente || state.isRollingDice;
        rollBtn.querySelector('span').textContent = miTurno && turno.tiroExtra ? '🔥 ¡Lanza otra vez!' : '🎲 Lanzar Dado';
        rollBtn.classList.toggle('btn-pulse', !rollBtn.disabled);
        let hint;
        if (!enCurso) hint = 'La partida terminó.';
        else if (!miTurno) hint = enTurno ? `Esperando a ${enTurno.nombreUsuario}...` : 'Esperando...';
        else if (state.isRollingDice) hint = 'Lanzando...';
        else if (pendiente) hint = `Sacaste ${turno.valorDado}: haz clic en una ficha resaltada ✨`;
        else if (turno.tiroExtra) hint = '¡Sacaste 6! Lanza otra vez (Espacio)';
        else hint = '¡Es tu turno! Lanza el dado (Espacio)';
        document.getElementById('dice-turn-hint').textContent = hint;
        if (!state.isRollingDice) {
            document.getElementById('dice-last-val').textContent = partida.ultimoValorDado || '-';
        }
        const seises = enCurso && turno ? turno.tirosSeguidos : 0;
        document.getElementById('dice-streak').textContent =
            seises > 0 ? `${'🔥'.repeat(seises)} ${seises} seis${seises > 1 ? 'es' : ''} seguido${seises > 1 ? 's' : ''}` : '';
        document.getElementById('demo-dice').classList.toggle('hidden', !partida.modoDemo || !enCurso);

        // Sorteo de primer turno (CU3)
        const sorteoContainer = document.getElementById('sorteo-list');
        sorteoContainer.innerHTML = Object.entries(partida.resultadosSorteo || {})
            .map(([nombre, val]) => `<div class="sorteo-row"><span>${escapeHtml(nombre)}</span><b>🎲 ${val}</b></div>`)
            .join('');

        renderTokenButtons();
        renderPlayersList(partida);
        renderLog(partida);

        document.getElementById('rule-captura').classList.toggle('hidden', partida.reglasCaptura === false);
        document.getElementById('rule-barrera').classList.toggle('hidden', partida.reglasBarrera === false);

        syncBoard();
    }

    function renderTokenButtons() {
        const grid = document.getElementById('token-btns-grid');
        const partida = state.currentPartida;
        const myJ = partida && state.myJugador
            ? partida.jugadores.find(j => j.idJugador === state.myJugador.idJugador) : null;
        if (!myJ || !myJ.fichas || myJ.fichas.length === 0) {
            grid.innerHTML = '<span class="hint-small">No tienes fichas en esta partida.</span>';
            return;
        }
        const movibles = misFichasMovibles();
        grid.innerHTML = '';
        myJ.fichas.forEach(f => {
            const btn = document.createElement('button');
            const movible = movibles.includes(f.idFicha);
            btn.className = `token-btn ${movible ? 'movable' : ''}`;
            btn.disabled = !movible;
            btn.title = movible ? `Mover ficha ${f.idFicha} (tecla ${f.idFicha})` : '';
            btn.innerHTML = `
                <span class="token-badge ${COLOR_CLASS[f.color] || ''}">${f.idFicha}</span>
                <span>${describirFicha(f)}</span>
            `;
            btn.addEventListener('click', () => {
                AudioEngine.click();
                moveFicha(f.idFicha);
            });
            btn.addEventListener('mouseenter', () => { board.hover = f; redibujar(); });
            btn.addEventListener('mouseleave', () => { board.hover = null; redibujar(); });
            grid.appendChild(btn);
        });
    }

    function describirFicha(f) {
        if (f.estado === 'BASE') return 'En casa';
        if (f.estado === 'META') return '¡Meta! 🏁';
        if (f.estado === 'PASILLO') return `Pasillo ${f.progreso - ULTIMO_RECORRIDO}/5`;
        return `Casilla ${f.posicion}`;
    }

    function renderPlayersList(partida) {
        const enTurnoId = partida.turno?.jugadorEnTurno?.idJugador;
        const porId = Object.fromEntries(partida.jugadores.map(j => [j.idJugador, j]));
        const orden = (partida.turno?.orden || partida.jugadores.map(j => j.idJugador)).map(id => porId[id]).filter(Boolean);
        document.getElementById('game-players-list').innerHTML = orden.map(j => {
            const hex = COLOR_HEX[j.color] || '#fff';
            const enTurno = j.idJugador === enTurnoId && partida.estado === 'EN_CURSO';
            const soyYo = state.myJugador && j.idJugador === state.myJugador.idJugador;
            const puntos = [0, 1, 2, 3].map(i => `<span class="meta-dot ${i < j.fichasEnMeta ? 'on' : ''}"></span>`).join('');
            return `
                <div class="player-score-row ${enTurno ? 'active-turn' : ''} ${j.conectado ? '' : 'left'}" style="--c:${hex}">
                    <span class="psr-name">
                        <span class="psr-avatar">${AVATAR_EMOJIS[j.avatar] || '🦊'}</span>
                        <span>${escapeHtml(j.nombreUsuario)}${soyYo ? ' <small>(Tú)</small>' : ''}
                        ${j.conectado ? '' : ' <small class="text-danger">abandonó</small>'}</span>
                    </span>
                    <span class="meta-dots" title="Fichas en meta: ${j.fichasEnMeta}/4">${puntos}</span>
                </div>`;
        }).join('');
    }

    function renderLog(partida) {
        if (state.logRendered === partida.totalEventos) return;
        state.logRendered = partida.totalEventos;
        const frescos = state.freshLog || 0;
        state.freshLog = 0;
        const eventos = [...(partida.eventos || [])].reverse();
        document.getElementById('game-log').innerHTML = eventos
            .map((ev, i) => `<div class="log-entry ${i < frescos ? 'fresh' : ''}">${escapeHtml(ev)}</div>`)
            .join('');
    }

    function animarDado(valor) {
        const cube = document.getElementById('dice-3d');
        cube.className = 'dice-cube rolling';
        AudioEngine.diceRoll();
        setTimeout(() => {
            cube.className = `dice-cube val-${valor || 1}`;
            document.getElementById('dice-last-val').textContent = valor || '-';
        }, 600);
    }

    async function rollDice() {
        const partida = state.currentPartida;
        if (!state.currentRoom || !esMiTurno(partida) || partida.turno.valorDado > 0 || state.isRollingDice) return;
        state.isRollingDice = true;
        renderGameView();
        AudioEngine.diceRoll();
        const cube = document.getElementById('dice-3d');
        cube.className = 'dice-cube rolling';
        const inicio = performance.now();

        let data = null;
        try {
            const body = { idJugador: state.myJugador.idJugador };
            if (state.demoValue) body.valorDemo = state.demoValue;
            const res = await fetch(`/api/salas/${state.currentRoom.codigoSala}/lanzar-dado`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
            data = await res.json();
        } catch (e) {
            data = { success: false, error: 'Error al tirar el dado' };
        }

        setTimeout(() => {
            state.isRollingDice = false;
            if (data.success) {
                cube.className = `dice-cube val-${data.valorDado}`;
                document.getElementById('dice-last-val').textContent = data.valorDado;
                state.lastTotalTiros = data.partida.totalTiros; // tiro propio: ya se animó
                applyPartida(data.partida);
                if (data.movibles.length > 0) {
                    showToast(`¡Sacaste ${data.valorDado}! Elige una ficha resaltada`, 'info');
                }
            } else {
                cube.className = `dice-cube val-${state.currentPartida?.ultimoValorDado || 1}`;
                showToast(data.error || 'No se pudo lanzar el dado', 'error');
                renderGameView();
            }
        }, Math.max(0, 650 - (performance.now() - inicio)));
    }

    async function moveFicha(idFicha) {
        if (!state.currentRoom || state.isMoving || !misFichasMovibles().includes(idFicha)) return;
        state.isMoving = true;
        board.hover = null;
        try {
            const res = await fetch(`/api/salas/${state.currentRoom.codigoSala}/mover-ficha`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ idJugador: state.myJugador.idJugador, idFicha })
            });
            const data = await res.json();
            if (data.success) {
                AudioEngine.movePawn();
                applyPartida(data.partida);
            } else {
                showToast(data.error, 'error');
            }
        } catch (e) {
            showToast('Error al mover la ficha', 'error');
        } finally {
            state.isMoving = false;
        }
    }

    /** CU6: fin de la partida con el ranking final. */
    function mostrarGanador(partida) {
        if (state.winnerShown) return;
        state.winnerShown = true;
        const g = partida.ganador;
        const gane = g && state.myJugador && g.idJugador === state.myJugador.idJugador;
        setTimeout(() => {
            document.getElementById('winner-icon').textContent = gane ? '🏆' : g ? '🎉' : '🏁';
            document.getElementById('winner-title').textContent =
                gane ? '¡Ganaste la partida!' : g ? `¡${g.nombreUsuario} gana la partida!` : 'Partida terminada';
            document.getElementById('winner-message').textContent = gane
                ? 'Metiste tus 4 fichas a la meta. ¡Pasado de lanza!'
                : g ? `${g.nombreUsuario} (${g.color}) metió todas sus fichas a la meta.` : 'Todos abandonaron la partida.';
            const avance = j => (j.fichas || []).reduce((s, f) => s + Math.max(0, f.progreso + 1), 0);
            const ranking = [...partida.jugadores].sort((a, b) =>
                (g && b.idJugador === g.idJugador) - (g && a.idJugador === g.idJugador)
                || b.fichasEnMeta - a.fichasEnMeta || avance(b) - avance(a));
            const medallas = ['🥇', '🥈', '🥉', '4️⃣'];
            document.getElementById('winner-ranking').innerHTML = ranking.map((j, i) => `
                <div class="confirm-player-item">
                    <span>${medallas[i] || ''} <b style="color:${COLOR_HEX[j.color]}">●</b> ${escapeHtml(j.nombreUsuario)}</span>
                    <span>${j.fichasEnMeta}/4 en meta</span>
                </div>`).join('');
            document.getElementById('modal-winner').classList.remove('hidden');
            if (gane) {
                AudioEngine.win();
                lanzarConfeti();
            } else {
                AudioEngine.gameOver();
            }
        }, 1200);
    }

    function lanzarConfeti() {
        const lienzo = document.createElement('canvas');
        lienzo.id = 'confetti-canvas';
        document.body.appendChild(lienzo);
        const c = lienzo.getContext('2d');
        lienzo.width = window.innerWidth;
        lienzo.height = window.innerHeight;
        const colores = Object.values(COLOR_HEX).concat('#fbbf24', '#ffffff');
        const piezas = Array.from({ length: 180 }, () => ({
            x: Math.random() * lienzo.width,
            y: -20 - Math.random() * lienzo.height * 0.5,
            vx: (Math.random() - 0.5) * 4,
            vy: 2 + Math.random() * 4,
            rot: Math.random() * Math.PI,
            vr: (Math.random() - 0.5) * 0.3,
            w: 6 + Math.random() * 6,
            h: 8 + Math.random() * 8,
            color: colores[Math.floor(Math.random() * colores.length)]
        }));
        const inicio = performance.now();
        (function cuadro(ahora) {
            c.clearRect(0, 0, lienzo.width, lienzo.height);
            piezas.forEach(p => {
                p.x += p.vx;
                p.y += p.vy;
                p.vy += 0.05;
                p.rot += p.vr;
                c.save();
                c.translate(p.x, p.y);
                c.rotate(p.rot);
                c.fillStyle = p.color;
                c.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
                c.restore();
            });
            if (ahora - inicio < 4500) requestAnimationFrame(cuadro);
            else lienzo.remove();
        })(inicio);
    }

    // ---------- Interacción con el tablero ----------

    function puntoCanvas(e) {
        const rect = canvas.getBoundingClientRect();
        return {
            x: (e.clientX - rect.left) * (BOARD_PX / rect.width),
            y: (e.clientY - rect.top) * (BOARD_PX / rect.height)
        };
    }

    function fichaEn(p, soloMovibles) {
        const movibles = misFichasMovibles();
        let encontrada = null;
        for (let i = board.hits.length - 1; i >= 0; i--) {
            const h = board.hits[i];
            if (Math.hypot(p.x - h.x, p.y - h.y) <= h.r + 4) {
                if (h.movible) return h.ficha;
                if (!encontrada) encontrada = h.ficha;
            }
        }
        return soloMovibles ? null : encontrada;
    }

    function setupBoardEvents() {
        canvas.addEventListener('mousemove', e => {
            const f = fichaEn(puntoCanvas(e), true);
            if ((f && claveFicha(f)) !== (board.hover && claveFicha(board.hover))) {
                board.hover = f;
                canvas.style.cursor = f ? 'pointer' : 'default';
                redibujar();
            }
        });
        canvas.addEventListener('mouseleave', () => {
            board.hover = null;
            canvas.style.cursor = 'default';
            redibujar();
        });
        canvas.addEventListener('click', e => {
            const f = fichaEn(puntoCanvas(e), true);
            if (f) moveFicha(f.idFicha);
        });

        // Atajos: Espacio lanza el dado, 1-4 mueve esa ficha.
        document.addEventListener('keydown', e => {
            const objetivo = e.target instanceof Element ? e.target : null;
            if (!views.game.classList.contains('active') || objetivo?.closest('input, textarea, select')) return;
            if (e.code === 'Space' || e.key === 'Enter') {
                e.preventDefault();
                if (objetivo?.closest('button')) objetivo.blur(); // que no se "presione" el botón enfocado
                rollDice();
            } else if (/^[1-4]$/.test(e.key)) {
                moveFicha(Number(e.key));
            }
        });

        document.querySelectorAll('.demo-chip').forEach(chip => {
            chip.addEventListener('click', () => {
                state.demoValue = Number(chip.dataset.val);
                document.querySelectorAll('.demo-chip').forEach(c => c.classList.toggle('active', c === chip));
            });
        });

        document.getElementById('btn-winner-lobby').addEventListener('click', () => leaveRoom({ force: true }));
        document.getElementById('btn-winner-board').addEventListener('click', () => {
            document.getElementById('modal-winner').classList.add('hidden');
        });
    }

    // ---------- Animación ----------

    /** Crea las fichas nuevas en pantalla y arranca la animación si alguna cambió de lugar. */
    function syncBoard() {
        let cambios = false;
        todasLasFichas().forEach(f => {
            const a = board.fichas[claveFicha(f)];
            if (!a) {
                const c = centroFicha(f.color, f.idFicha, f.progreso);
                board.fichas[claveFicha(f)] = { p: f.progreso, x: c.x, y: c.y, moving: false };
            } else if (a.p !== f.progreso || a.moving) {
                cambios = true;
            }
        });
        if (cambios || misFichasMovibles().length) iniciarLoop();
        else redibujar();
    }

    function redibujar() {
        if (!board.loop) drawBoard();
    }

    function iniciarLoop() {
        if (board.loop) return;
        board.loop = true;
        requestAnimationFrame(cuadro);
    }

    function cuadro(ahora) {
        const animando = pasoAnimacion(ahora);
        drawBoard(ahora);
        const latiendo = misFichasMovibles().length > 0 && views.game.classList.contains('active');
        if (animando || latiendo) requestAnimationFrame(cuadro);
        else board.loop = false;
    }

    function moverTween(a, f, p, ahora, dur, salto) {
        const c = centroFicha(f.color, f.idFicha, p);
        Object.assign(a, { fromX: a.x, fromY: a.y, toX: c.x, toY: c.y, start: ahora, dur, moving: true, hop: salto, p });
    }

    /** Las fichas avanzan casilla por casilla; las capturadas regresan a casa al final. */
    function pasoAnimacion(ahora) {
        const fichas = todasLasFichas();
        let activo = false;
        let avanzando = false;
        fichas.forEach(f => {
            const a = board.fichas[claveFicha(f)];
            if (!a || !a.moving) return;
            const t = Math.min(1, (ahora - a.start) / a.dur);
            const e = t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
            a.x = a.fromX + (a.toX - a.fromX) * e;
            a.y = a.fromY + (a.toY - a.fromY) * e - (a.hop ? Math.sin(Math.PI * t) * CELL * 0.35 : 0);
            if (t >= 1) {
                a.moving = false;
                a.x = a.toX;
                a.y = a.toY;
                if (a.hop) AudioEngine.step();
            }
            activo = true;
            if (a.p >= 0) avanzando = true;
        });
        fichas.forEach(f => {
            const a = board.fichas[claveFicha(f)];
            if (!a || a.moving || f.progreso < 0 || a.p === f.progreso) return;
            const sig = a.p < 0 ? 0 : a.p < f.progreso ? a.p + 1 : f.progreso;
            moverTween(a, f, sig, ahora, PASO_MS, true);
            activo = avanzando = true;
        });
        if (!avanzando) {
            fichas.forEach(f => {
                const a = board.fichas[claveFicha(f)];
                if (!a || a.moving || a.p === f.progreso) return;
                moverTween(a, f, f.progreso, ahora, 450, false);
                activo = true;
            });
        }
        return activo;
    }

    // ==========================================
    // RENDERIZADOR CANVAS 2D DE PARCHÍS (15x15)
    // ==========================================

    function drawBoard(ahora = performance.now()) {
        ctx.clearRect(0, 0, BOARD_PX, BOARD_PX);
        ctx.fillStyle = '#0f172a';
        ctx.fillRect(0, 0, BOARD_PX, BOARD_PX);

        const partida = state.currentPartida;
        const duenos = {};
        (partida?.jugadores || []).forEach(j => { duenos[j.color] = j; });
        const colorEnTurno = partida?.estado === 'EN_CURSO' ? partida.turno?.jugadorEnTurno?.color : null;

        COLORES_HORARIO.forEach(color => drawCornerHouse(color, duenos[color], color === colorEnTurno, ahora));
        COLORES_HORARIO.forEach(color => {
            for (let k = 0; k < 5; k++) {
                const [fila, col] = PASILLO[color](k);
                drawCell(fila, col, (duenos[color] ? COLOR_HEX[color] : '#64748b') + '55');
            }
        });
        for (let n = 1; n <= TOTAL_CASILLAS; n++) drawTrackCell(n, duenos);
        drawGoalCenter(duenos);
        drawBloqueos();
        drawTokensOnBoard(ahora);
    }

    function drawCornerHouse(color, dueno, activo, ahora) {
        const [fila, col] = ESQUINA[color];
        const x = col * CELL, y = fila * CELL, size = CELL * 6;
        const hex = dueno ? COLOR_HEX[color] : '#475569';

        ctx.fillStyle = hex + '22';
        ctx.fillRect(x, y, size, size);
        ctx.save();
        if (activo) {
            ctx.shadowColor = hex;
            ctx.shadowBlur = 18 + 8 * Math.sin(ahora / 260);
        }
        ctx.strokeStyle = hex;
        ctx.lineWidth = activo ? 5 : 3;
        ctx.strokeRect(x + 3, y + 3, size - 6, size - 6);
        ctx.restore();

        const cx = x + size / 2, cy = y + size / 2, radio = size * 0.38;
        ctx.beginPath();
        ctx.arc(cx, cy, radio, 0, Math.PI * 2);
        ctx.fillStyle = '#1e293b';
        ctx.fill();
        ctx.strokeStyle = hex;
        ctx.lineWidth = 2.5;
        ctx.stroke();

        LUGAR_BASE.forEach(([dx, dy]) => {
            ctx.beginPath();
            ctx.arc(x + dx * CELL, y + dy * CELL, 17, 0, Math.PI * 2);
            ctx.fillStyle = hex + '33';
            ctx.fill();
            ctx.strokeStyle = hex;
            ctx.lineWidth = 1.5;
            ctx.stroke();
        });

        ctx.fillStyle = dueno ? '#ffffff' : '#64748b';
        ctx.font = 'bold 13px Outfit, sans-serif';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        const etiqueta = dueno ? `${AVATAR_EMOJIS[dueno.avatar] || ''} ${dueno.nombreUsuario}` : `${color} (libre)`;
        ctx.fillText(etiqueta, cx, y + 18);
    }

    function drawCell(fila, col, fondo) {
        const x = col * CELL, y = fila * CELL;
        ctx.fillStyle = fondo;
        ctx.fillRect(x + 1, y + 1, CELL - 2, CELL - 2);
        ctx.strokeStyle = 'rgba(255, 255, 255, 0.12)';
        ctx.lineWidth = 1;
        ctx.strokeRect(x + 1, y + 1, CELL - 2, CELL - 2);
    }

    function drawTrackCell(n, duenos) {
        const [fila, col] = RECORRIDO[n - 1];
        const colorSalida = COLORES_HORARIO[Math.floor((n - 1) / 13)];
        drawCell(fila, col, esSalida(n) ? COLOR_HEX[colorSalida] + 'aa' : '#1e293b');
        const cx = col * CELL + CELL / 2, cy = fila * CELL + CELL / 2;
        if (esSeguro(n)) {
            ctx.fillStyle = esSalida(n) ? '#ffffff' : '#fbbf24';
            ctx.font = '16px Inter, sans-serif';
            ctx.textAlign = 'center';
            ctx.textBaseline = 'middle';
            ctx.fillText('★', cx, cy + 1);
        }
        // Flecha de entrada al pasillo de cada color
        COLORES_HORARIO.forEach(color => {
            if (casillaAbsoluta(color, ULTIMO_RECORRIDO) !== n) return;
            ctx.save();
            ctx.translate(cx, cy);
            ctx.rotate(ANGULO_ENTRADA[color]);
            ctx.beginPath();
            ctx.moveTo(10, 0);
            ctx.lineTo(-6, -8);
            ctx.lineTo(-6, 8);
            ctx.closePath();
            ctx.fillStyle = (duenos[color] ? COLOR_HEX[color] : '#64748b') + 'cc';
            ctx.fill();
            ctx.restore();
        });
    }

    function drawGoalCenter(duenos) {
        const x = CELL * 6, y = CELL * 6, size = CELL * 3;
        const cx = x + size / 2, cy = y + size / 2;
        const tono = color => duenos[color] ? COLOR_HEX[color] : '#475569';
        drawTriangle(x, y, x, y + size, cx, cy, tono('Rojo'));
        drawTriangle(x, y, x + size, y, cx, cy, tono('Verde'));
        drawTriangle(x + size, y, x + size, y + size, cx, cy, tono('Amarillo'));
        drawTriangle(x, y + size, x + size, y + size, cx, cy, tono('Azul'));

        ctx.beginPath();
        ctx.arc(cx, cy, 15, 0, Math.PI * 2);
        ctx.fillStyle = '#0f172a';
        ctx.fill();
        ctx.strokeStyle = '#fbbf24';
        ctx.lineWidth = 3;
        ctx.stroke();
        ctx.fillStyle = '#fbbf24';
        ctx.font = 'bold 15px Outfit, sans-serif';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText('★', cx, cy + 1);
    }

    function drawTriangle(x1, y1, x2, y2, x3, y3, color) {
        ctx.beginPath();
        ctx.moveTo(x1, y1);
        ctx.lineTo(x2, y2);
        ctx.lineTo(x3, y3);
        ctx.closePath();
        ctx.fillStyle = color + 'dd';
        ctx.fill();
        ctx.strokeStyle = '#0f172a';
        ctx.lineWidth = 2;
        ctx.stroke();
    }

    /** Marco brillante en las casillas con dos fichas del mismo color (bloqueo). */
    function drawBloqueos() {
        if (state.currentPartida?.reglasBarrera === false) return;
        const porCasilla = {};
        todasLasFichas().forEach(f => {
            const a = board.fichas[claveFicha(f)];
            if (!a || a.moving || a.p < 0 || a.p > ULTIMO_RECORRIDO) return;
            const n = casillaAbsoluta(f.color, a.p);
            (porCasilla[n] = porCasilla[n] || []).push(f.color);
        });
        Object.entries(porCasilla).forEach(([n, colores]) => {
            if (colores.length < 2 || colores.some(c => c !== colores[0])) return;
            const [fila, col] = RECORRIDO[n - 1];
            ctx.save();
            ctx.shadowColor = COLOR_HEX[colores[0]];
            ctx.shadowBlur = 12;
            ctx.strokeStyle = '#ffffff';
            ctx.lineWidth = 3;
            ctx.strokeRect(col * CELL + 2, fila * CELL + 2, CELL - 4, CELL - 4);
            ctx.restore();
        });
    }

    function drawTokensOnBoard(ahora) {
        board.hits = [];
        const partida = state.currentPartida;
        if (!partida) return;
        const movibles = misFichasMovibles();
        const grupos = new Map();
        const enMovimiento = [];
        todasLasFichas().forEach(f => {
            const a = board.fichas[claveFicha(f)];
            if (!a) return;
            if (a.moving) {
                enMovimiento.push([f, a]);
                return;
            }
            const clave = claveCelda(f.color, f.idFicha, a.p);
            if (!grupos.has(clave)) grupos.set(clave, []);
            grupos.get(clave).push([f, a]);
        });

        grupos.forEach(lista => {
            const n = lista.length;
            lista.forEach(([f, a], i) => {
                let dx = 0, dy = 0;
                const r = n === 1 ? 16 : n === 2 ? 13 : 10.5;
                if (n === 2) {
                    dx = (i === 0 ? -1 : 1) * CELL * 0.2;
                } else if (n > 2) {
                    dx = (i % 2 ? 1 : -1) * CELL * 0.22;
                    dy = (i < 2 ? -1 : 1) * CELL * 0.22;
                }
                const movible = f.color === state.myJugador?.color && movibles.includes(f.idFicha);
                drawPawnToken(f, a.x + dx, a.y + dy, r, movible, ahora);
            });
        });
        enMovimiento.forEach(([f, a]) => drawPawnToken(f, a.x, a.y, 17, false, ahora));

        // Vista previa del destino de la ficha bajo el cursor
        const h = board.hover;
        const valor = partida.turno?.valorDado;
        if (h && valor > 0 && movibles.includes(h.idFicha) && h.color === state.myJugador?.color) {
            const destino = h.progreso < 0 ? 0 : h.progreso + valor;
            const d = centroFicha(h.color, h.idFicha, destino);
            ctx.save();
            ctx.beginPath();
            ctx.arc(d.x, d.y, 15, 0, Math.PI * 2);
            ctx.fillStyle = COLOR_HEX[h.color] + '55';
            ctx.fill();
            ctx.setLineDash([5, 4]);
            ctx.lineWidth = 2.5;
            ctx.strokeStyle = '#ffffff';
            ctx.stroke();
            ctx.restore();
        }
    }

    function drawPawnToken(f, x, y, r, movible, ahora) {
        const color = COLOR_HEX[f.color] || '#ffffff';
        const hover = board.hover && claveFicha(board.hover) === claveFicha(f) && movible;
        const radio = hover ? r + 2 : r;
        ctx.save();
        if (movible) {
            const extra = 5 + 3 * Math.sin(ahora / 140);
            ctx.beginPath();
            ctx.arc(x, y, radio + extra, 0, Math.PI * 2);
            ctx.strokeStyle = '#fbbf24';
            ctx.lineWidth = 3;
            ctx.shadowColor = '#fbbf24';
            ctx.shadowBlur = 12;
            ctx.stroke();
            ctx.shadowBlur = 0;
        }
        ctx.shadowColor = 'rgba(0, 0, 0, 0.6)';
        ctx.shadowBlur = 8;
        ctx.shadowOffsetY = 4;
        ctx.beginPath();
        ctx.arc(x, y, radio, 0, Math.PI * 2);
        ctx.fillStyle = color;
        ctx.fill();
        ctx.shadowColor = 'transparent';
        ctx.strokeStyle = '#ffffff';
        ctx.lineWidth = 2.5;
        ctx.stroke();

        ctx.beginPath();
        ctx.arc(x - radio * 0.3, y - radio * 0.3, radio * 0.28, 0, Math.PI * 2);
        ctx.fillStyle = 'rgba(255, 255, 255, 0.4)';
        ctx.fill();

        ctx.fillStyle = '#ffffff';
        ctx.font = `bold ${Math.round(radio * 0.8)}px Outfit, sans-serif`;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(f.idFicha, x, y + 1);
        ctx.restore();

        board.hits.push({ x, y, r: radio, ficha: f, movible });
    }

    // ==========================================
    // NOTIFICACIONES TOAST
    // ==========================================

    function showToast(message, type = 'info') {
        const container = document.getElementById('toast-container');
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;

        const icon = type === 'success' ? '✔' : type === 'error' ? '⚠️' : 'ℹ️';
        toast.innerHTML = `<span>${icon}</span><span>${message}</span>`;
        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(20px)';
            toast.style.transition = 'all 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, 3200);
    }

})();
