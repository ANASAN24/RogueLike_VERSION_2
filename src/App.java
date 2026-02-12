public class App {

        // Colores ANSI
    static final String RESET = "\u001B[0m";
    static final String ROJO = "\u001B[31m";
    static final String VERDE = "\u001B[32m";
    static final String AZUL = "\u001B[34m";
    static final String AMARILLO = "\u001B[33m";

    public static void main(String[] args) throws InterruptedException {
        
        //variables para la anchura y altura del mapa del juego
        final int WIDTH = 20;
        final int HEIGHT = 10;

        //un array bidimensiona de caracteres para usar como mapa del juego
        char[][] mapa = new char[HEIGHT][WIDTH];

        //Se crean los elementos de Héroe, Enemigo y Pocion
        Heroe heroe = new Heroe(5, 5, 100);
        Enemigo enemigo = new Enemigo(10, 5, 180);
        Pocion pocion = new Pocion(3, 3, 20);

        //bucle del juego que solo se acaba si muere el personaje o el enemigo
        while (heroe.vida > 0 && enemigo.vida > 0) {

            // metodos que mueven a los personajes o items
            heroe.mover(WIDTH, HEIGHT);

            // IA para que el enemigo se acerque a veces al personaje
            if (Math.random() < 0.7) {

                // Se mueve en X hacia el heroe
                if (enemigo.x < heroe.x) {
                    enemigo.x++;
                } else if (enemigo.x > heroe.x) {
                    enemigo.x--;
                }
                // Se mueve en Y hacia el heroe
                if (enemigo.y < heroe.y) {
                    enemigo.y++;
                } else if (enemigo.y > heroe.y) {
                    enemigo.y--;
                }

                 // Evitar que el enemigo se salga del mapa
                if (enemigo.x < 0) enemigo.x = 0;
                if (enemigo.x >= WIDTH) enemigo.x = WIDTH - 1;
                if (enemigo.y < 0) enemigo.y = 0;
                if (enemigo.y >= HEIGHT) enemigo.y = HEIGHT - 1;

            } else {
                // Si no, se mueve aleatorio normal
                enemigo.mover(WIDTH, HEIGHT);
            }

            //para que no caigan en la misma casilla
            if (enemigo.x == heroe.x && enemigo.y == heroe.y) {
                enemigo.mover(WIDTH, HEIGHT);
                }

                // generar posición aleatoria para la poción
                pocion.x = (int)(Math.random() * WIDTH);
                pocion.y = (int)(Math.random() * HEIGHT);

                // si coincide con el enemigo, moverla una casilla a la derecha o abajo
                if (pocion.x == enemigo.x && pocion.y == enemigo.y) {
                    if (pocion.x < WIDTH - 1) {
                        pocion.x++; // mover a la derecha
                    } else if (pocion.y < HEIGHT - 1) {
                        pocion.y++; // mover abajo si no hay espacio a la derecha
                    } else {
                        pocion.x--; // si está en esquina inferior derecha, mover a la izquierda
                    }
                }

            // el enemigo y heroe combate si están al lado
            if (heroe.x + 1 == enemigo.x && heroe.y == enemigo.y ||

            // Si están justo a la izquierda
            heroe.x - 1 == enemigo.x && heroe.y == enemigo.y ||

             // Si están justo abajo
             heroe.y + 1 == enemigo.y && heroe.x == enemigo.x ||

            // Si están justo arriba
            heroe.y - 1 == enemigo.y && heroe.x == enemigo.x) {

            heroe.atacar(enemigo);
            enemigo.atacar(heroe);
        }
            // el héroe se cura si toca la poción
            if (heroe.x == pocion.x && heroe.y == pocion.y) {
                pocion.curar(heroe);
            }

            // bucle para limpiar el mapa en cada iteraccion
            for (int i = 0; i < HEIGHT; i++) {
                for (int j = 0; j < WIDTH; j++) {
                    mapa[i][j] = '.';
                }
            }

            // para que el heroe nunca se salga del mapa
                if (heroe.x < 0) heroe.x = 0;
                if (heroe.x >= WIDTH) heroe.x = WIDTH - 1;
                if (heroe.y < 0) heroe.y = 0;
                if (heroe.y >= HEIGHT) heroe.y = HEIGHT - 1;


            // colocar personajes y items
            mapa[heroe.y][heroe.x] = 'H';
            mapa[enemigo.y][enemigo.x] = 'E';
            mapa[pocion.y][pocion.x] = '+';

            // bucle para dibujar las posiciones en cada iteracción de los personajes y items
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

            System.out.println(AZUL + "VIDA HEROE: " + heroe.vida + RESET);
            System.out.println(ROJO + "VIDA ENEMIGO: " + enemigo.vida + RESET);
            System.out.println(AMARILLO + "------------------" + RESET);

            //para que espere 0,8 segundos cada iteraccion de la consola
            Thread.sleep(500);
        }

            if (heroe.vida <= 0) {
                System.out.println(ROJO + "EL ENEMIGO HA GANADO" + RESET);
            } else {
                System.out.println(AZUL + "EL HEROE HA GANADO" + RESET);
            }
    }
}

     
