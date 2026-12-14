
public class Torre {

	private int ColaMagos; // Magos que hay en la cola
	private int magosAscensor; // Magos dentro del ascensor
	private int magosRestantes; // Magos que quedan por llegar a la cola
	private int tamañoGrupoMagos; // Variable para controlar la cantidad de magos en el viaje

	private boolean grupoListo; // Grupo completo para subir
	private boolean entradaAscensor; // Moist deja entrar al grupo al ascensor.
	private boolean salidaAscensor; // Moist llega arriba y deja salir.

	private int rafaga; // Para evitar inanición y que no se quede un tipo sin entrar en la torre.
	private int magosDentro; // Dentro de la torre.
	private int brujasDentro;
	private int magosEsperandoTorre; // Magos que quieren subir a la torre
	private int brujasEsperandoTorre; // Brujas que quieren subir a la torre
	private TipoTorre tipoTorre; // Para el enum.
	private int magosConPlaza; // Magos con permiso para entrar a la torre.
	private int brujasConPlaza;

	public enum TipoTorre {
		VACIA,
		MAGOS,
		BRUJAS
	}

	public Torre() {

		this.magosRestantes = Constantes.TOTAL_WIZARDS; // El número total de magos
		this.tipoTorre = TipoTorre.VACIA;
	}

	// Método al que llaman los magos desde su clase para subir
	public synchronized void subirAscensor(int id) throws InterruptedException {

		boolean esperandoAscensor = false;
		System.out.println("Mago " + id + " quiere entrar a la Torre");

		while (grupoListo) {

			wait();
		}
		ColaMagos++;
		magosRestantes--;

		if (ColaMagos == Constantes.MAX_WIZARDS_ELEVATOR || magosRestantes == 0) {
			// Subimos el ascensor si ya no quedan más magos por llegar o si la cola ha
			// llegado al máximo
			tamañoGrupoMagos = ColaMagos;
			grupoListo = true;

			System.out.println("Mago " + id
					+ " es el que cierra el grupo del ascensor. Grupo creado. Tamaño del grupo: " + tamañoGrupoMagos);

			notifyAll(); // Despertamos a Moist

		} else {
			// Parte del if para seguir añadiendo magos
			System.out.println("Mago" + id + " forma parte del grupo. Personas en el grupo: " + ColaMagos
					+ " .Número de magos restantes: " + magosRestantes);
		}

		while (!entradaAscensor || magosAscensor == tamañoGrupoMagos) {
			if (!esperandoAscensor) {
				System.out.println("Mago " + id + " esperando por el ascensor");
				esperandoAscensor = true;
			}

			wait(); // Si Moist no ha abierto la entrada del ascenso o ya han entrado todos los
					// magos del grupo, esperamos.
		}

		ColaMagos--;
		magosAscensor++;

		System.out.println("Mago " + id + " entra al ascensor");

		notifyAll();

		while (!salidaAscensor) {
			wait(); // Si Moist no nos deja salir, esperamos
		}

		magoEntraTorre(id);

		magosAscensor--;
		notifyAll();

		System.out.println(
				"Mago " + id + " ha salido del ascensor y está en la cima de la Torre. Yendo hacia la Biblioteca.");

	}

	public synchronized void controlAscensor() throws InterruptedException {

		while (true) {

			System.out.println("******Moist está preparado para manejar el ascensor.");

			while (!grupoListo && !(magosRestantes == 0 && ColaMagos == 0 && magosAscensor == 0)) {
				wait();
			} // Esperando a que se llene el ascensor de la capacidad máxima, lo gestiona el
				// método subirAscensor

			if (!grupoListo && magosRestantes == 0 && ColaMagos == 0 && magosAscensor == 0) {
				break;
			}

			int viajeros = tamañoGrupoMagos;

			// Deja entrar al grupo entero
			entradaAscensor = true;
			notifyAll();

			// Moist espera a que entren todos los magos
			while (magosAscensor < viajeros) {
				wait();
			}

			// Ya no entran más
			entradaAscensor = false;

			// Ascensor sube
			wait(Constantes.ELEVATOR_TRIP_TIME);

			System.out.println("******Moist ha llegado arriba con el ascensor. Baja el ascensor ahora.");

			// Llega arriba el ascensor y empiezan a salir todos
			salidaAscensor = true;
			notifyAll();

			// Espera Moist a que salgan todos
			while (magosAscensor > 0) {
				wait();
			}

			// Estan todos fuera cerramos la salida y avisamos
			salidaAscensor = false;
			tamañoGrupoMagos = 0;
			grupoListo = false;
			notifyAll();

			if (magosRestantes == 0 && ColaMagos == 0 && magosAscensor == 0) {
				break;
			}

			// Ascensor baja
			wait(Constantes.ELEVATOR_TRIP_TIME);
		}
	}

	// Con synchronized hacemos que solo un hilo pueda entrar a la vez (mutex())
	public synchronized void magoEntraTorre(int id) throws InterruptedException {

		magosEsperandoTorre++; // Lo incrementamos antes del while porque ya cuenta como que quiere entrar y
								// luego ya mira si entra directamente o si tiene que esperar.
		while (brujasDentro > 0
				|| (magosDentro + brujasDentro >= Constantes.MAX_PERSONS_TOWER)
				|| (tipoTorre == TipoTorre.BRUJAS && magosConPlaza == 0)
				|| (tipoTorre == TipoTorre.MAGOS && rafaga >= Constantes.MAX_RAFAGA && brujasEsperandoTorre > 0)) {

			wait(); // Si no puede entrar, se duerme (adquire())
		}

		magosEsperandoTorre--; // Si al comprobar el while puede entrar, lo quito de la cola
		magosDentro++; // Aumento los magosDentro de la torre, porque ha podido entrar

		if (magosConPlaza > 0) {
			magosConPlaza--;
		}

		if (tipoTorre != TipoTorre.MAGOS) {
			tipoTorre = TipoTorre.MAGOS;
			rafaga = 1;
		} else {
			rafaga++;
		}

		System.out.println("Mago " + id + " entra en la torre. Magos dentro: " + magosDentro);

		if (magosConPlaza > 0) {
			notifyAll();
		}
		// No despertamos a nadie porque no se ha liberado el monitor, nadie ha salido
		// de la torre. (release())
	}

	public synchronized void brujaEntraTorre(int id) throws InterruptedException {

		brujasEsperandoTorre++;
		while (magosDentro > 0
				|| (magosDentro + brujasDentro >= Constantes.MAX_PERSONS_TOWER)
				|| (tipoTorre == TipoTorre.MAGOS && brujasConPlaza == 0)
				|| (tipoTorre == TipoTorre.BRUJAS && rafaga >= Constantes.MAX_RAFAGA && magosEsperandoTorre > 0)) {

			wait();
		}

		brujasEsperandoTorre--;
		brujasDentro++;

		if (brujasConPlaza > 0) {
			brujasConPlaza--;
		}

		if (tipoTorre != TipoTorre.BRUJAS) {
			tipoTorre = TipoTorre.BRUJAS;
			rafaga = 1;
		} else {
			rafaga++;
		}

		System.out.println("Bruja " + id + " entra en la torre. Brujas dentro: " + brujasDentro);

		if (brujasConPlaza > 0) {
			notifyAll();
		}
	}

	public synchronized void magoSaleTorre(int id) {

		magosDentro--;
		System.out.println("Mago " + id + " sale de la torre");

		if (magosDentro == 0) {
			tipoTorre = TipoTorre.VACIA;
			rafaga = 0;
			magosConPlaza = 0;
			brujasConPlaza = 0;

			if (brujasEsperandoTorre > 0) {
				tipoTorre = TipoTorre.BRUJAS;
				brujasConPlaza = brujasEsperandoTorre;
			

			} else if (magosEsperandoTorre > 0) {
				tipoTorre = TipoTorre.MAGOS;
				magosConPlaza = magosEsperandoTorre;
				
			}

		}

		notifyAll();

	}

	public synchronized void brujaSaleTorre(int id) {

		brujasDentro--;
		System.out.println("Bruja " + id + " sale de la torre");

		if (brujasDentro == 0) {
			tipoTorre = TipoTorre.VACIA;
			rafaga = 0;
			magosConPlaza = 0;
			brujasConPlaza = 0;

			if (magosEsperandoTorre > 0) {
				tipoTorre = TipoTorre.MAGOS;
				magosConPlaza = magosEsperandoTorre;
				
			} else if (brujasEsperandoTorre > 0) {
				tipoTorre = TipoTorre.BRUJAS;
				brujasConPlaza = brujasEsperandoTorre;
				
			}

		}

		notifyAll();

	}
}
