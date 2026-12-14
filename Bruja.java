public class Bruja extends Thread{

	private int id;
  private Torre torre;

	public Bruja (int id, Torre torre) {
		this.id = id;
		this.torre = torre;
  }

	public void run() {
        try{
          for (int i = 0; i < 3; i++) {  //Hacemos que las brujas entren en la torre tres veces
          torre.brujaEntraTorre(id);
          System.out.println("Bruja " + id + " está en la torre");
          Thread.sleep(1000);

          torre.brujaSaleTorre(id);
          } 
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
  }

}
