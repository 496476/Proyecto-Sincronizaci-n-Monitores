public class Main {
    public static void main(String[] args) throws InterruptedException {

        Torre torre = new Torre();
        Biblioteca biblioteca = new Biblioteca();

        Moist moist = new Moist(torre);
        Bibliotecario bibliotecario = new Bibliotecario(biblioteca);

        Cazadores susan = new Cazadores("Susan Sto Helit", biblioteca);
        Cazadores cohen = new Cazadores("Cohen el Bárbaro", biblioteca);
        Cazadores equipaje = new Cazadores("El Equipaje", biblioteca);

        Mago[] magos = new Mago[Constantes.TOTAL_WIZARDS];
        Bruja[] brujas = new Bruja[Constantes.TOTAL_WITCHES];

        moist.start();
        bibliotecario.start();
        susan.start();
        cohen.start();
        equipaje.start();

        for (int i = 0; i < Constantes.TOTAL_WIZARDS; i++) {
            magos[i] = new Mago(i, torre, biblioteca);
            magos[i].start();
        }

        for (int i = 0; i < Constantes.TOTAL_WITCHES; i++) {
            brujas[i] = new Bruja(i, torre);
            brujas[i].start();
        }

        for (int i = 0; i < Constantes.TOTAL_WIZARDS; i++) {
            magos[i].join();
        }
        System.out.println("Han terminado todos los magos.");

        for (int i = 0; i < Constantes.TOTAL_WITCHES; i++) {
            brujas[i].join();
        }
        System.out.println("Han terminado todas las brujas.");

        moist.join();
        System.out.println("Moist ha terminado.");

        susan.join();
        cohen.join();
        equipaje.join();
        System.out.println("Todos los cazadores han terminado.");

        biblioteca.despertarBibliotecario();
        bibliotecario.join();
        System.out.println("El Bibliotecario ha terminado (OOK).");

        System.out.println("Simulación terminada, dice HEX.");
    }
}