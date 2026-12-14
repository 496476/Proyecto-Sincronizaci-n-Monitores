public class Moist extends Thread {

	private Torre torre;

    public Moist(Torre torre){
		this.torre = torre;
    }

     public void run() {
		
        try{
          torre.controlAscensor();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
  }
}
