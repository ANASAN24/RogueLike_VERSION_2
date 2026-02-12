public class Heroe extends Personaje {

    //constructor heredado
    public Heroe(int x, int y, int vida) {
        super(x, y, vida);
    }

    //metodo de atacar
    @Override
    public void atacar(Personaje otro) {
        int daño = (int)(Math.random() * 10) + 5;
        otro.vida -= daño;
        System.out.println("Heroe ataca con " + daño);
    }
}
