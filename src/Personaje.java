public class Personaje {

    protected int x;
    protected int y;
    protected int vida;


    //constructor del personaje
    public Personaje(int x, int y, int vida) {
        this.x = x;
        this.y = y;
        this.vida = vida;
    }


    //metodo para moverse
public void mover(int width, int height) {

    //para moverse en -1, 0 o 1 por el mapa e ir de uno en uno
    int unoX = (int)(Math.random() * 3) - 1;
    int unoY = (int)(Math.random() * 3) - 1;

    x = x + unoX;
    y = y + unoY;

    // para evitar salir del mapa en X
    if (x < 0) {
        x = 0;
    }
    if (x >= width) {
        x = width - 1;
    }

    // para evitar salir del mapa en Y
    if (y < 0) {
        y = 0;
    }
    if (y >= height) {
        y = height - 1;
    }
}

    //metodo para atacar un daño aleatorio
    public void atacar(Personaje otro) {
        int daño = (int)(Math.random() * 10) + 1;
        otro.vida -= daño;
        System.out.println("Ataque de " + daño);
    }
}
