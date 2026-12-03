package sigedan.dto;

import java.time.LocalDate;

/**
 * Medição meteorológica diária de um município (chuva e, quando existir, nível do rio).
 */
public class DadoClimaticoDTO {

	private int id;
	private MunicipioDTO municipio;
	private LocalDate data;
	private Double precipitacaoMm;
	private Double nivelRioM;
	private FonteDadosDTO fonte;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public MunicipioDTO getMunicipio() {
		return municipio;
	}

	public void setMunicipio(MunicipioDTO municipio) {
		this.municipio = municipio;
	}

	public LocalDate getData() {
		return data;
	}

	public void setData(LocalDate data) {
		this.data = data;
	}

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

	public FonteDadosDTO getFonte() {
		return fonte;
	}

	public void setFonte(FonteDadosDTO fonte) {
		this.fonte = fonte;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("DadoClimaticoDTO [id=");
		builder.append(id);
		builder.append(", municipio=");
		builder.append(municipio == null ? null : municipio.getNome());
		builder.append(", data=");
		builder.append(data);
		builder.append(", precipitacaoMm=");
		builder.append(precipitacaoMm);
		builder.append(", nivelRioM=");
		builder.append(nivelRioM);
		builder.append("]");
		return builder.toString();
	}

}
