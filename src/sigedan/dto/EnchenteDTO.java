package sigedan.dto;

/**
 * Ocorrência de enchente/inundação (tipo HIDROLOGICO). Herda tudo de OcorrenciaDTO
 * e acrescenta os dados próprios de uma cheia: chuva e nível do rio.
 */
public class EnchenteDTO extends OcorrenciaDTO {

	private Double precipitacaoMm; // chuva acumulada do evento (pode ser nula)
	private Double nivelRioM; // nível máximo do rio, em metros (pode ser nulo)

	public Double getPrecipitacaoMm() {
		return precipitacaoMm;
	}

	public void setPrecipitacaoMm(Double precipitacaoMm) {
		this.precipitacaoMm = precipitacaoMm;
	}

	public Double getNivelRioM() {
		return nivelRioM;
	}

	public void setNivelRioM(Double nivelRioM) {
		this.nivelRioM = nivelRioM;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("EnchenteDTO [precipitacaoMm=");
		builder.append(precipitacaoMm);
		builder.append(", nivelRioM=");
		builder.append(nivelRioM);
		builder.append(", ");
		builder.append(super.toString());
		builder.append("]");
		return builder.toString();
	}

}
