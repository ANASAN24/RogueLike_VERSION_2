import java.util.ArrayList;

public class App {

    static final String RESET = "\u001B[0m";
    static final String ROJO = "\u001B[31m";
    static final String VERDE = "\u001B[32m";
    static final String AZUL = "\u001B[34m";
    static final String AMARILLO = "\u001B[33m";

    public static void main(String[] args) throws InterruptedException {

        final int WIDTH = 20;
        final int HEIGHT = 10;

        char[][] mapa = new char[HEIGHT][WIDTH];

        ArrayList<Heroe> heroes = new ArrayList<>();
        ArrayList<Enemigo> enemigos = new ArrayList<>();

        Pocion pocion = new Pocion(3, 3, 20);

        heroes.add(new Heroe(5, 5, 100));
        heroes.add(new Heroe(6, 5, 100));
        heroes.add(new Heroe(8, 3, 100));

        enemigos.add(new Enemigo(10, 5, 180));
        enemigos.add(new Enemigo(15, 5, 80));
        enemigos.add(new Enemigo(12, 2, 80));

        while (!heroes.isEmpty() && !enemigos.isEmpty()) {

            // MOVER HEROES
            for (Heroe h : heroes) {
                h.mover(WIDTH, HEIGHT);
            }

            // MOVER ENEMIGOS
            for (Enemigo e : enemigos) {
                e.moverHaciaHeroe(WIDTH, HEIGHT, heroes);
            }

            // COMBATE (CASILLAS PROXIMAS)
            for (Heroe h : heroes) {
                for (Enemigo e : enemigos) {

                    if (h.x + 1 == e.x && h.y == e.y ||
                        h.x - 1 == e.x && h.y == e.y ||
                        h.y + 1 == e.y && h.x == e.x ||
                        h.y - 1 == e.y && h.x == e.x) {

                        h.atacar(e);
                        e.atacar(h);
                    }
                }
            }

            // ELIMINAR ENEMIGOS MUERTOS
            for (int i = 0; i < enemigos.size(); i++) {
                if (enemigos.get(i).vida <= 0) {
                    enemigos.remove(i);
                    i--;
                }
            }

            // ELIMINAR HEROES MUERTOS
            for (int i = 0; i < heroes.size(); i++) {
                if (heroes.get(i).vida <= 0) {
                    heroes.remove(i);
                    i--;
                }
            }

            // CURAR CON POCION
            for (Heroe h : heroes) {
                if (h.x == pocion.x && h.y == pocion.y) {
                    pocion.curar(h);
                    pocion.x = -1;
                    pocion.y = -1;
                }
            }

            // LIMPIAR MAPA
            for (int i = 0; i < HEIGHT; i++) {
                for (int j = 0; j < WIDTH; j++) {
                    mapa[i][j] = '.';
                }
            }

            // COLOCAR PERSONAJES
            for (Heroe h : heroes) {
                if (mapa[h.y][h.x] == '.')
                mapa[h.y][h.x] = 'H';
            }

            for (Enemigo e : enemigos) {
                if (mapa[e.y][e.x] == '.'){
                    mapa[e.y][e.x] = 'E';
            }
        }

            if (pocion.x >= 0)
                mapa[pocion.y][pocion.x] = '+';

            // DIBUJAR MAPA
            for (int i = 0; i < HEIGHT; i++) {
                for (int j = 0; j < WIDTH; j++) {
                    char c = mapa[i][j];
                    switch (c) {
                        case 'H' -> System.out.print(AZUL + "H " + RESET);
                        case 'E' -> System.out.print(ROJO + "E " + RESET);
                        case '+' -> System.out.print(VERDE + "+ " + RESET);
                        default -> System.out.print(". ");
                    }
                }
                System.out.println();
            }

            // MOSTRAR VIDAS
            System.out.println(AMARILLO + "---- VIDAS ----" + RESET);

            for (int i = 0; i < heroes.size(); i++) {
                System.out.println(AZUL + "Heroe " + i + ": " + heroes.get(i).vida + RESET);
            }

            for (int i = 0; i < enemigos.size(); i++) {
                System.out.println(ROJO + "Enemigo " + i + ": " + enemigos.get(i).vida + RESET);
            }

            System.out.println(AMARILLO + "----------------------" + RESET);

            Thread.sleep(500);
        }

        if (heroes.isEmpty()) {
            System.out.println(ROJO + "LOS ENEMIGOS GANAN" + RESET);
        } else {
            System.out.println(AZUL + "LOS HEROES GANAN" + RESET);
        }
    }
}
