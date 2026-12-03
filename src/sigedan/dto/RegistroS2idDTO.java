package sigedan.dto;

import java.time.LocalDate;

/**
 * Uma linha do arquivo CSV do S2iD (Sistema Integrado de Informações sobre
 * Desastres), antes de ser transformada em ocorrência.
 */
public class RegistroS2idDTO {

	private String uf;
	private String municipio;
	private int codigoIbge;
	private String cobrade;
	private LocalDate data;
	private int mortos;
	private String status;
	private String protocolo;

	public String getUf() {
		return uf;
	}

	public void setUf(String uf) {
		this.uf = uf;
	}

	public String getMunicipio() {
		return municipio;
	}

	public void setMunicipio(String municipio) {
		this.municipio = municipio;
	}

	public int getCodigoIbge() {
		return codigoIbge;
	}

	public void setCodigoIbge(int codigoIbge) {
		this.codigoIbge = codigoIbge;
	}

	public String getCobrade() {
		return cobrade;
	}

	public void setCobrade(String cobrade) {
		this.cobrade = cobrade;
	}

	public LocalDate getData() {
		return data;
	}

	public void setData(LocalDate data) {
		this.data = data;
	}

	public int getMortos() {
		return mortos;
	}

	public void setMortos(int mortos) {
		this.mortos = mortos;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getProtocolo() {
		return protocolo;
	}

	public void setProtocolo(String protocolo) {
		this.protocolo = protocolo;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("RegistroS2idDTO [uf=");
		builder.append(uf);
		builder.append(", municipio=");
		builder.append(municipio);
		builder.append(", codigoIbge=");
		builder.append(codigoIbge);
		builder.append(", cobrade=");
		builder.append(cobrade);
		builder.append(", data=");
		builder.append(data);
		builder.append(", mortos=");
		builder.append(mortos);
		builder.append(", status=");
		builder.append(status);
		builder.append("]");
		return builder.toString();
	}

}
