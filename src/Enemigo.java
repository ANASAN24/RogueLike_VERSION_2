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
}
