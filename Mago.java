public class Mago extends Thread{

	private int id;
	private Torre torre; //Necesitamos pasarle la clase ascensor para poder llamar a los métodos
  private Biblioteca biblioteca; //para que los magos entren en la biblioteca

	public Mago (int id, Torre torre, Biblioteca biblioteca) {
		this.id = id;
		this.torre = torre;
    this.biblioteca = biblioteca;
  }

	public void run() {
        try{
          torre.subirAscensor(id);
          
          biblioteca.pedirLibro(id);
          biblioteca.magoAtendido();
          System.out.println("Mago " + id + " está en la torre");
          Thread.sleep(1000);

          torre.magoSaleTorre(id);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
  }

}
