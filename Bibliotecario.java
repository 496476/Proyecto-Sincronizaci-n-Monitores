public class Bibliotecario extends Thread {

    private Biblioteca biblioteca;

    public Bibliotecario(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
    }

    public void run() {
        try {
            while (true) {
                biblioteca.esperarTrabajo();
    
                if (biblioteca.debeTerminarBibliotecario()) {
                    break;
                }
    
                if (biblioteca.hayCazadoresListos()) {
                    biblioteca.procesarLibros();
                } else {
                    biblioteca.darLibro();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}