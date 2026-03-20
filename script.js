const WIDTH = 20;
const HEIGHT = 10;

const board = document.getElementById("board");
const textoEstado = document.getElementById("status");
const btnStartMusic = document.getElementById("btnStartMusic");
const btnStopMusic = document.getElementById("btnStopMusic");
const btnVelocidad = document.getElementById("btnVelocidad");
const resultBox = document.getElementById("resultBox");
const resultMessage = document.getElementById("resultMessage");
const btnRestart = document.getElementById("btnRestart");

// Datos base para reiniciar partida rapido
const baseHeroes = [
  { x: 5, y: 5, vida: 100, icono: "🐰" },
  { x: 6, y: 5, vida: 100, icono: "🐰" },
  { x: 8, y: 3, vida: 100, icono: "🐰" }
];

const baseEnemies = [
  { x: 10, y: 5, vida: 180, icono: "🦖" },
  { x: 15, y: 5, vida: 80, icono: "🦖" },
  { x: 12, y: 2, vida: 80, icono: "🦖" }
];

let buenos = [];
let malos = [];
let pocion = { x: 3, y: 3, heal: 20, active: true };

let finJuego = false;
let ctxAudio = null;
let oscMusica = null;
let volumenMusica = null;
let intervaloMusica = null;
let intervaloJuego = null;
let velocidadMs = 500;
let modoVelocidad = 0; // 0 normal, 1 rapido, 2 lento
let indiceNota = 0;
const notasKawaii = [329.63, 392.0, 440.0, 523.25, 440.0, 392.0, 349.23, 392.0];

function cloneArray(arr) {
  return JSON.parse(JSON.stringify(arr));
}

function sitioOcupado(x, y) {
  for (let i = 0; i < buenos.length; i++) {
    if (buenos[i].x === x && buenos[i].y === y) return true;
  }
  for (let i = 0; i < malos.length; i++) {
    if (malos[i].x === x && malos[i].y === y) return true;
  }
  return false;
}

function ponerPocionRandom() {
  // buscamos una casilla libre para la pocion
  let x = 0;
  let y = 0;
  do {
    x = randomInt(0, WIDTH - 1);
    y = randomInt(0, HEIGHT - 1);
  } while (sitioOcupado(x, y));

  pocion = { x, y, heal: 20, active: true };
}

function reiniciarJuego() {
  // Copiamos todo para arrancar como nueva partida
  buenos = cloneArray(baseHeroes);
  malos = cloneArray(baseEnemies);
  ponerPocionRandom();
  finJuego = false;
  resultBox.classList.add("hidden");
  dibujarTablero();
}

function randomInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function isInsideMap(x, y) {
  return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
}

function ocupadoPorBueno(x, y, ignoreIndex = -1) {
  for (let i = 0; i < buenos.length; i++) {
    if (i === ignoreIndex) continue;
    if (buenos[i].x === x && buenos[i].y === y) return true;
  }
  return false;
}

function ocupadoPorMalo(x, y, ignoreIndex = -1) {
  for (let i = 0; i < malos.length; i++) {
    if (i === ignoreIndex) continue;
    if (malos[i].x === x && malos[i].y === y) return true;
  }
  return false;
}

function sonidoPaso() {
  if (!ctxAudio) return;
  const pitido = ctxAudio.createOscillator();
  const vol = ctxAudio.createGain();
  pitido.type = "triangle";
  pitido.frequency.value = randomInt(620, 760);
  vol.gain.value = 0.015;
  pitido.connect(vol);
  vol.connect(ctxAudio.destination);
  pitido.start();
  pitido.stop(ctxAudio.currentTime + 0.04);
}

function moverBueno(index, dx, dy) {
  const h = buenos[index];
  const newX = h.x + dx;
  const newY = h.y + dy;

  // Si no se puede mover, no se mueve
  if (!isInsideMap(newX, newY)) return;
  if (ocupadoPorBueno(newX, newY, index)) return;
  if (ocupadoPorMalo(newX, newY)) return;

  h.x = newX;
  h.y = newY;
  sonidoPaso();
}

function moverMalo(index, target) {
  const e = malos[index];
  let dx = 0;
  let dy = 0;

  // Casi siempre sigue a un heroe, a veces va random
  if (Math.random() < 0.9) {
    if (e.x < target.x) dx = 1;
    else if (e.x > target.x) dx = -1;

    if (e.y < target.y) dy = 1;
    else if (e.y > target.y) dy = -1;
  } else {
    dx = randomInt(-1, 1);
    dy = randomInt(-1, 1);
  }

  const newX = e.x + dx;
  const newY = e.y + dy;

  // Bloqueo para no pisar otra ficha
  if (!isInsideMap(newX, newY)) return;
  if (ocupadoPorMalo(newX, newY, index)) return;
  if (ocupadoPorBueno(newX, newY)) return;

  e.x = newX;
  e.y = newY;
  sonidoPaso();
}

function atacarHeroe(hero, enemy) {
  const dano = randomInt(5, 14);
  enemy.vida -= dano;
}

function atacarEnemigo(enemy, hero) {
  const dano = randomInt(1, 8);
  hero.vida -= dano;
}

function estanAlLado(a, b) {
  return (
    (a.x + 1 === b.x && a.y === b.y) ||
    (a.x - 1 === b.x && a.y === b.y) ||
    (a.y + 1 === b.y && a.x === b.x) ||
    (a.y - 1 === b.y && a.x === b.x)
  );
}

function actualizarJuego() {
  if (finJuego) return;

  // Mueven heroes
  for (let i = 0; i < buenos.length; i++) {
    const dx = randomInt(-1, 1);
    const dy = randomInt(-1, 1);
    moverBueno(i, dx, dy);
  }

  // Mueven enemigos
  for (let i = 0; i < malos.length; i++) {
    if (buenos.length === 0) break;
    const target = buenos[randomInt(0, buenos.length - 1)];
    moverMalo(i, target);
  }

  // Pelean si estan al lado
  for (let i = 0; i < buenos.length; i++) {
    for (let j = 0; j < malos.length; j++) {
      if (estanAlLado(buenos[i], malos[j])) {
        atacarHeroe(buenos[i], malos[j]);
        atacarEnemigo(malos[j], buenos[i]);
      }
    }
  }

  // Borramos muertos
  for (let i = malos.length - 1; i >= 0; i--) {
    if (malos[i].vida <= 0) malos.splice(i, 1);
  }

  for (let i = buenos.length - 1; i >= 0; i--) {
    if (buenos[i].vida <= 0) buenos.splice(i, 1);
  }

  if (pocion.active) {
    for (let i = 0; i < buenos.length; i++) {
      if (buenos[i].x === pocion.x && buenos[i].y === pocion.y) {
        buenos[i].vida += pocion.heal;
        pocion.active = false;
      }
    }
  }

  dibujarTablero();

  if (buenos.length === 0 || malos.length === 0) {
    finJuego = true;
    if (buenos.length === 0) {
      textoEstado.textContent = "GANAN LOS ENEMIGOS";
      resultMessage.textContent = "HAN GANADO LOS ENEMIGOS";
    } else {
      textoEstado.textContent = "GANAN LOS HEROES";
      resultMessage.textContent = "HAN GANADO LOS HEROES";
    }
    resultBox.classList.remove("hidden");
  }
}

function dibujarTablero() {
  board.innerHTML = "";
  const map = [];

  for (let y = 0; y < HEIGHT; y++) {
    map[y] = [];
    for (let x = 0; x < WIDTH; x++) {
      map[y][x] = { type: "empty", icon: "" };
    }
  }

  if (pocion.active) {
    map[pocion.y][pocion.x] = { type: "potion", icon: "🧪" };
  }

  for (let i = 0; i < buenos.length; i++) {
    map[buenos[i].y][buenos[i].x] = { type: "hero", icon: buenos[i].icono };
  }

  for (let i = 0; i < malos.length; i++) {
    map[malos[i].y][malos[i].x] = { type: "enemy", icon: malos[i].icono };
  }

  for (let y = 0; y < HEIGHT; y++) {
    for (let x = 0; x < WIDTH; x++) {
      const cell = document.createElement("div");
      cell.className = "cell";
      if (map[y][x].type === "hero") cell.classList.add("hero");
      if (map[y][x].type === "enemy") cell.classList.add("enemy");
      if (map[y][x].type === "potion") cell.classList.add("potion");
      cell.textContent = map[y][x].icon;
      board.appendChild(cell);
    }
  }

  let text = "";
  for (let i = 0; i < buenos.length; i++) {
    text += "Heroe " + i + ": " + buenos[i].vida + "   ";
  }
  for (let i = 0; i < malos.length; i++) {
    text += "Enemigo " + i + ": " + malos[i].vida + "   ";
  }
  if (!finJuego) textoEstado.textContent = text;
}

function aplicarVelocidad() {
  if (intervaloJuego) clearInterval(intervaloJuego);
  intervaloJuego = setInterval(actualizarJuego, velocidadMs);
}

function cambiarVelocidad() {
  // Esto hace de "sleep" version web (menos ms = mas rapido)
  modoVelocidad++;
  if (modoVelocidad > 2) modoVelocidad = 0;

  if (modoVelocidad === 0) {
    velocidadMs = 500;
    btnVelocidad.textContent = "Velocidad: Normal";
  } else if (modoVelocidad === 1) {
    velocidadMs = 250;
    btnVelocidad.textContent = "Velocidad: Rapido";
  } else {
    velocidadMs = 800;
    btnVelocidad.textContent = "Velocidad: Lento";
  }

  aplicarVelocidad();
}

function empezarMusica() {
  if (!ctxAudio) ctxAudio = new (window.AudioContext || window.webkitAudioContext)();
  if (oscMusica) return;

  oscMusica = ctxAudio.createOscillator();
  volumenMusica = ctxAudio.createGain();
  oscMusica.type = "triangle";
  oscMusica.frequency.value = notasKawaii[0];
  volumenMusica.gain.value = 0.03;
  oscMusica.connect(volumenMusica);
  volumenMusica.connect(ctxAudio.destination);
  oscMusica.start();

  // Musica kawaii animada y simple
  indiceNota = 0;
  intervaloMusica = setInterval(() => {
    if (!oscMusica) return;
    indiceNota++;
    if (indiceNota >= notasKawaii.length) indiceNota = 0;
    oscMusica.frequency.setValueAtTime(notasKawaii[indiceNota], ctxAudio.currentTime);
  }, 260);
}

function pararMusica() {
  if (intervaloMusica) {
    clearInterval(intervaloMusica);
    intervaloMusica = null;
  }
  if (oscMusica) {
    oscMusica.stop();
    oscMusica.disconnect();
    volumenMusica.disconnect();
    oscMusica = null;
    volumenMusica = null;
  }
}

btnStartMusic.addEventListener("click", empezarMusica);
btnStopMusic.addEventListener("click", pararMusica);
btnRestart.addEventListener("click", reiniciarJuego);
btnVelocidad.addEventListener("click", cambiarVelocidad);

reiniciarJuego();
aplicarVelocidad();
