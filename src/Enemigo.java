
import java.util.ArrayList;

public class Enemigo extends Personaje {

    //constructor heredado
    public Enemigo(int x, int y, int vida) {
        super(x, y, vida);
    }

    //metodo de atacar
    @Override
    public void atacar(Personaje otro) {
        int daño = (int)(Math.random() * 8) + 1;
        otro.vida -= daño;
        System.out.println("Enemigo ataca con " + daño);
    }

    //metodo de mover
    public void moverHaciaHeroe(int WIDTH, int HEIGTH, ArrayList<Heroe> heroes){

            if (heroes.isEmpty()) return;

                // elegir heroe al azar
                int indice = (int)(Math.random() * heroes.size());
                Heroe objetivo = heroes.get(indice);

            // IA para que el enemigo se acerque a veces al personaje
                if (Math.random() < 0.7) {

                    if (x < objetivo.x) {
                        x++;
                    } else if (x > objetivo.x) {
                        x--;
                    }

                    if (y < objetivo.y) {
                        y++;
                    } else if (y > objetivo.y) {
                        y--;
                    }

                 // Evitar que el enemigo se salga del mapa
                if (x < 0) x = 0;
                if (x >= WIDTH) x = WIDTH - 1;
                if (y < 0) y = 0;
                if (y >= HEIGTH) y = HEIGTH - 1;

            } else {
                // Si no, se mueve aleatorio normal
                mover(WIDTH, HEIGTH);
            }
    }
}
