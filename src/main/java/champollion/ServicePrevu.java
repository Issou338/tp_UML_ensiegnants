package champollion;

public class ServicePrevu {
	// TODO : implémenter cette classe
	private final UE ue;
	private int volumeCM;
	private int volumeTD;
	private int volumeTP;

	public ServicePrevu(UE ue) {
		this.ue = ue;
	}

	public UE getUe() {
		return ue;
	}

	public int getVolumeCM() {
		return volumeCM;
	}

	public int getVolumeTD() {
		return volumeTD;
	}

	public int getVolumeTP() {
		return volumeTP;
	}

	/**
	 * Ajoute des heures à ce service prévu
	 */
	public void ajouteHeures(int cm, int td, int tp) {
		volumeCM = volumeCM + cm;
		volumeTD = volumeTD + td;
		volumeTP = volumeTP + tp;
	}
}
