public class Pocion extends Item {

    protected  int cantidad;

    //constructor
    public Pocion(int x, int y, int cantidad) {
        super(x, y);
        this.cantidad = cantidad;
    }

    //metodo para curar al personaje
    public void curar(Personaje p) {
        p.vida += cantidad;
        System.out.println("El héroe se cura " + cantidad);
    }
}