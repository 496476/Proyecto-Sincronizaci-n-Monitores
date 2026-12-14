public class Cazadores extends Thread {

    private String nombreCazador;
    private Biblioteca biblioteca;

    public Cazadores(String nombreCazador, Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        this.nombreCazador = nombreCazador;
    }

    public void run() {
        try {
            for(int i = 0; i < Constantes.NUMBER_OF_HUNTS; i++) {
                System.out.println("++ " + nombreCazador + " ha salido a la caza de libros");
                Thread.sleep(1000);
                biblioteca.llegaCazador(nombreCazador);
            } 
    } catch (InterruptedException e){
        e.printStackTrace();
    } 
}
} 

