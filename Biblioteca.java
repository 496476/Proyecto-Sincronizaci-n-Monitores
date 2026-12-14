public class Biblioteca {

    private int cazadoresPuerta; // Cazadores esperando a que se forme el grupo en la puerta
    private boolean grupoCazadores; // Los 3 cazadores están listos
    private int cazadoresSaliendo; // Cazadores que han salido con los libros
    private int librosDisponibles;
    private int rondasRestantes; // Lleva la cuenta de rondas que le quedan a los cazadores (repiten el proceso 3
                                 // veces)
    private int magosEsperandoLibro; // Magos que estan esperando para pedir un libro en ese momento
    private int magosRestantes; // Magos que quedan por pasar a la biblioteca antes de que el bibliotecario
                                // termine su trabajo.
    private int librosPrestados; // Libro que entrega el bibliotecario pero todavía no lo han recogido los magos
                                 // (equivalente al semáforo LibrosDisponiblesMagos)
    private boolean librosProcesados; //Varibale para ver cuando se han procesado los libros
    private boolean finBibliotecario; //Variable que cuando esté a true indica que puede terminar ya
    private boolean peticionCazadores;

    public Biblioteca() {

        this.librosDisponibles = Constantes.N_BOOKS_LIBRARY; // Empieza con los libros que haya en la biblioteca
        this.rondasRestantes = Constantes.NUMBER_OF_HUNTS; // Empezamos con rondasRestantes = 3
        this.magosRestantes = Constantes.TOTAL_WIZARDS; // Para saber los magos que quedan.
    }

    public synchronized void llegaCazador(String nombreCazador) throws InterruptedException {

        cazadoresPuerta++;

        System.out.println("Cazador: " + nombreCazador
                + " ha llegado cargado de libros. Número de cazadores que han llegado: " + cazadoresPuerta);

        if (cazadoresPuerta == 3) {
            grupoCazadores = true;
            peticionCazadores = true;
            librosProcesados = false;
            cazadoresSaliendo = 3;
       

            System.out.println(nombreCazador + ". Todos los cazadores han llegado. Se crea grupo");

            notifyAll(); // Despierta al bibliotecario y a los otros cazadores
        } else {
            while (!grupoCazadores) {
                wait();
            }
        }

        while (!librosProcesados) {  //Cuando el bibliotecario pone a true la variable librosProcesados se ddespiertan los cazadores
            wait(); // Esperan a que el bibliotecario procese los libros
        }

        cazadoresSaliendo--;

        System.out.println("Cazador: " + nombreCazador
                + " se marcha. Número de cazadores restantes: " + cazadoresSaliendo + "/3");

        if (cazadoresSaliendo == 0) {
            cazadoresPuerta = 0;
            grupoCazadores = false;
            librosProcesados = false;
            notifyAll();
        }
    }

    public synchronized void procesarLibros() throws InterruptedException {

        int librosCazadores = Constantes.BOOKS_PER_HUNT * Constantes.NUM_HUNTERS; // Los libros que traen los cazadores
                                                                                  // en una ronda
        int hueco = Constantes.MAX_BOOKS_LIBRARY - librosDisponibles;

        if (hueco >= librosCazadores) { // Comprobamos si los libros que traen los cazadores caben o no
            librosDisponibles += librosCazadores;
        } else {
            librosDisponibles += hueco;
        }

        rondasRestantes--;
        peticionCazadores = false;
        librosProcesados = true;
       

        System.out.println("BIBLIOTECARIO Libros procesados. Libros disponibles: " + librosDisponibles
                + " .Rondas restantes: " + rondasRestantes);

        notifyAll(); // Despertamos a los cazadores, que estaban esperando a que se proesasen los
                     // libros
    }

    public synchronized void pedirLibro(int id) throws InterruptedException {

        magosEsperandoLibro++; // Llega un mago que quiere pedir un libro
       
        System.out.println("Mago: " + id + " ha pedido un libro prestado");
        notifyAll(); // Despertamos al bibliotecario porque ha llegado alguien

        while (librosPrestados == 0) { // Los magos esperan a que esté disponible el libro
            wait();
        }

        librosPrestados--;

        System.out.println("Mago: " + id + " ha obtenido un libro");
    }

    public synchronized void darLibro() throws InterruptedException {

        if (magosEsperandoLibro > 0 && librosDisponibles > 0) {
            magosEsperandoLibro--;
            librosDisponibles--;
            librosPrestados++;

            System.out.println("El Bibliotecario ha dejado un libro. Quedan: " + librosDisponibles);
            notifyAll();
        }

    }

    public synchronized void esperarTrabajo() throws InterruptedException {
        // Espera a que alguien le despierte y tenga que hacer algo
        while (!finBibliotecario && !peticionCazadores && magosEsperandoLibro == 0) {
            wait();
        }
    }

    public synchronized boolean hayCazadoresListos() {
        return peticionCazadores; // Solo ve si están los 3 cazadores listos
    }

    public synchronized void magoAtendido(){
        magosRestantes--;
        notifyAll();
    }

    public synchronized boolean haTerminado() {
        return rondasRestantes == 0 && magosRestantes == 0;
    }

    public synchronized void despertarBibliotecario() {
        finBibliotecario = true;
        notifyAll();
    }

    public synchronized boolean debeTerminarBibliotecario() {
        return finBibliotecario && !grupoCazadores && magosEsperandoLibro == 0;
    }

}